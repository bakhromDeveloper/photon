package app.bakhrom.photon.presentation.mvi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The entire look of a screen held in one immutable object. */
interface MviState

/** A user (or system) intent - the only way from a screen into the ViewModel. */
interface MviIntent

/** A one-off event: navigation, opening another app, and so on. */
interface MviEffect

/**
 * The MVI core shared by every screen.
 *
 * The flow is one-way: onIntent -> recompute the state (reduce) -> new state.
 * One-off events that do not belong in the state go through [emit] into the
 * [effects] channel, and the screen reads each of them exactly once.
 *
 * Screens without effects pass `Nothing` for [E] - then [emit] cannot be
 * called at all, so "no effects" is guaranteed by the compiler.
 */
abstract class MviViewModel<S : MviState, I : MviIntent, E : MviEffect>(
    initialState: S
) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    // BUFFERED: no event is lost while the screen is briefly not collecting.
    private val _effects = Channel<E>(Channel.BUFFERED)
    val effects: Flow<E> = _effects.receiveAsFlow()

    /** Current state - a handy shorthand inside a reduction. */
    protected val currentState: S get() = _state.value

    /** The single entry point of a screen. */
    abstract fun onIntent(intent: I)

    protected fun reduce(block: S.() -> S) = _state.update(block)

    protected fun emit(effect: E) {
        viewModelScope.launch { _effects.send(effect) }
    }
}

/** Wires [MviViewModel.effects] once for the lifetime of the screen. */
@Composable
fun <E : MviEffect> EffectHandler(effects: Flow<E>, onEffect: (E) -> Unit) {
    val handler by rememberUpdatedState(onEffect)
    LaunchedEffect(effects) {
        effects.collect { handler(it) }
    }
}
