package uz.bakhrom.photon.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import uz.bakhrom.photon.PhotonApplication
import uz.bakhrom.photon.domain.model.Difficulty
import uz.bakhrom.photon.presentation.app.AppViewModel
import uz.bakhrom.photon.presentation.feedback.FeedbackViewModel
import uz.bakhrom.photon.presentation.game.GameViewModel
import uz.bakhrom.photon.presentation.levels.LevelsViewModel
import uz.bakhrom.photon.presentation.menu.MenuViewModel
import uz.bakhrom.photon.presentation.records.RecordsViewModel
import uz.bakhrom.photon.presentation.settings.SettingsViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

/** Passes the use cases from the container into the view models. */
class ViewModelFactory(
    private val container: AppContainer,
    private val gameArgs: GameArgs? = null
) : ViewModelProvider.Factory {

    data class GameArgs(val level: Int, val difficulty: Difficulty)

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
        when (modelClass) {
            AppViewModel::class.java -> AppViewModel(
                observeSettings = container.observeSettings,
                updateSettings = container.updateSettings
            )

            MenuViewModel::class.java -> MenuViewModel(
                observeSettings = container.observeSettings,
                observeProgress = container.observeProgress
            )

            LevelsViewModel::class.java -> LevelsViewModel(
                observeSettings = container.observeSettings,
                observeProgress = container.observeProgress,
                updateSettings = container.updateSettings
            )

            RecordsViewModel::class.java -> RecordsViewModel(
                observeSettings = container.observeSettings,
                observeProgress = container.observeProgress,
                updateSettings = container.updateSettings,
                resetRecords = container.resetRecords
            )

            SettingsViewModel::class.java -> SettingsViewModel(
                observeSettings = container.observeSettings,
                updateSettings = container.updateSettings
            )

            FeedbackViewModel::class.java -> FeedbackViewModel(
                sendFeedback = container.sendFeedback,
                supportEmail = container.supportEmail,
                deviceSignature = container.feedbackSignature
            )

            GameViewModel::class.java -> {
                val args = requireNotNull(gameArgs) { "GameViewModel uchun argumentlar kerak" }
                GameViewModel(
                    level = args.level,
                    difficulty = args.difficulty,
                    generateLevel = container.generateLevel,
                    traceBeam = container.traceBeam,
                    rotatePointer = container.rotatePointer,
                    revealHint = container.revealHint,
                    rateLevel = container.rateLevel,
                    saveLevelResult = container.saveLevelResult,
                    trackLevelStart = container.trackLevelStart,
                    observeProgress = container.observeProgress,
                    feedbackPlayer = container.feedbackPlayer
                )
            }

            else -> error("Noma'lum ViewModel: ${modelClass.name}")
        } as T
}

/** Convenient access to the container from inside a composable. */
@Composable
fun rememberAppContainer(): AppContainer {
    val context = LocalContext.current
    return remember(context) {
        (context.applicationContext as PhotonApplication).container
    }
}

@Composable
inline fun <reified VM : ViewModel> photonViewModel(
    key: String? = null,
    gameArgs: ViewModelFactory.GameArgs? = null
): VM {
    val container = rememberAppContainer()
    val owner = checkNotNull(LocalViewModelStoreOwner.current)
    return viewModel(
        viewModelStoreOwner = owner,
        key = key,
        factory = ViewModelFactory(container, gameArgs)
    )
}
