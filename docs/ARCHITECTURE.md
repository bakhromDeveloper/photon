# Architecture: Clean Architecture + MVI

The app has three layers: `domain` (rules), `data` (storage and network) and
`presentation` (screens). The presentation layer follows the **MVI** pattern.

## The MVI core

`presentation/mvi/Mvi.kt` holds four things:

| Name | Role |
|---|---|
| `MviState` | The entire look of a screen in one immutable object |
| `MviIntent` | A user intent — the only way from a screen into the ViewModel |
| `MviEffect` | A one-off event: navigation, opening another app |
| `MviViewModel<S, I, E>` | `state` (StateFlow), `effects` (Channel), `onIntent`, `reduce`, `emit` |

Data flows in one direction:

```
Screen --onIntent(Intent)--> ViewModel --reduce--> new State --> Screen
                                      \--emit--> Effect --> Route --> navigation
```

Screens without effects pass `Nothing` for `E` — then `emit` cannot be called at
all, so "no effects" is guaranteed by the compiler.

A screen listens for effects with `EffectHandler(viewModel.effects) { ... }`.
The channel is `BUFFERED`, so no event is lost while the screen is briefly not
collecting.

## The shape of every screen

```
presentation/<feature>/
  <Feature>Contract.kt    State + Intent + Effect
  <Feature>ViewModel.kt   extends MviViewModel
  <Feature>Screen.kt      Route (view model + effects) and Screen (pure UI)
```

`Route` takes the ViewModel and wires effects to navigation.
`Screen` only accepts `(strings, state, onIntent)` and never sees the ViewModel,
so any screen can be rendered from a given state in a preview or a test.

| Screen | Effects |
|---|---|
| `app` (root) | none (`Nothing`) — only the language gate |
| `menu` | `OpenGame(level)`, `OpenLevels`, `OpenRecords`, `OpenSettings`, `OpenAbout` |
| `levels` | `OpenGame(level)` |
| `records` | none — the confirm dialog is part of the state (`confirmingReset`) |
| `settings` | none |
| `game` | `Exit` |
| `feedback` | `ComposeEmail(address, body)` |

## Rules

1. **No business state is kept in the screen with `remember { mutableStateOf(...) }`.**
   Whether a dialog is open, whether a button is enabled — all of that lives in
   the state. Only pure UI values such as animations and measurements stay in
   `remember`.
2. **Decisions are made in the ViewModel.** Refusing to open a locked level
   happens inside `LevelsViewModel`; which level "continue" starts from is known
   by `MenuViewModel`.
3. **Navigation goes through effects.** A screen never decides where to go on its
   own — it only sends an intent.
4. **Back (`onBack`) is the deliberate exception.** The system back button
   triggers it too, so it stays in the navigation host (`PhotonApp`) instead of
   travelling through the ViewModel; otherwise one action would take two
   different paths.

## Dependencies

Hand-wired DI, no library: `di/AppContainer.kt` creates every use case and
`di/ViewModelFactory.kt` passes them into the view models. Inside a composable
you call `photonViewModel<XxxViewModel>()`; passing a `key` (for example
`game_3_7` or `feedback_2`) starts a fresh session every time.
