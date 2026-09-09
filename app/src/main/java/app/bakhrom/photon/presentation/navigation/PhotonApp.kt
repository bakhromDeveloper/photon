package app.bakhrom.photon.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.bakhrom.photon.di.photonViewModel
import app.bakhrom.photon.di.rememberAppContainer
import app.bakhrom.photon.presentation.about.AboutScreen
import app.bakhrom.photon.presentation.app.AppViewModel
import app.bakhrom.photon.presentation.app.LanguageGate
import app.bakhrom.photon.presentation.common.FeedbackHandle
import app.bakhrom.photon.presentation.common.LocalFeedback
import app.bakhrom.photon.presentation.feedback.FeedbackRoute
import app.bakhrom.photon.presentation.game.GameRoute
import app.bakhrom.photon.presentation.levels.LevelsRoute
import app.bakhrom.photon.presentation.menu.MenuRoute
import app.bakhrom.photon.presentation.records.RecordsRoute
import app.bakhrom.photon.presentation.settings.SettingsScreen
import app.bakhrom.photon.presentation.strings.LocalStrings
import app.bakhrom.photon.presentation.strings.stringsFor
import app.bakhrom.photon.presentation.theme.GameColors
import app.bakhrom.photon.presentation.theme.Palettes

@Composable
fun PhotonApp(
    versionName: String,
    resumed: Boolean,
    onFinish: () -> Unit
) {
    val container = rememberAppContainer()
    val appViewModel: AppViewModel = photonViewModel()
    val settings by appViewModel.settings.collectAsState()
    val strings = remember(settings.language) { stringsFor(settings.language) }
    val feedback = remember(container) { FeedbackHandle(container.feedbackPlayer) }

    // Mavzu o'zgarganda global palitra yangilanadi.
    LaunchedEffect(settings.themeId, settings.accentId) {
        GameColors.apply(Palettes.resolve(settings.themeId, settings.accentId))
    }

    val backStack = remember { mutableStateListOf<Destination>(Destination.Menu) }
    var gameToken by remember { mutableIntStateOf(0) }
    var feedbackToken by remember { mutableIntStateOf(0) }
    val current = backStack.last()

    fun pop() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) else onFinish()
    }

    fun popToMenu() {
        while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    fun openGame(level: Int) {
        gameToken++
        backStack.add(Destination.Game(level, gameToken))
    }

    fun openFeedback() {
        feedbackToken++
        backStack.add(Destination.Feedback(feedbackToken))
    }

    BackHandler { pop() }

    CompositionLocalProvider(
        LocalStrings provides strings,
        LocalFeedback provides feedback
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = GameColors.BgTop
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                if (!settings.languageChosen) {
                    LanguageGate(
                        selected = settings.language,
                        onSelect = appViewModel::selectLanguage,
                        onDone = appViewModel::confirmLanguage
                    )
                    return@Box
                }

                when (val destination = current) {
                    Destination.Menu -> MenuRoute(
                        strings = strings,
                        onPlay = { level -> openGame(level) },
                        onLevels = { backStack.add(Destination.Levels) },
                        onRecords = { backStack.add(Destination.Records) },
                        onSettings = { backStack.add(Destination.Settings) },
                        onAbout = { backStack.add(Destination.About) }
                    )

                    Destination.Levels -> LevelsRoute(
                        strings = strings,
                        onBack = { pop() },
                        onPlayLevel = { level -> openGame(level) }
                    )

                    Destination.Records -> RecordsRoute(
                        strings = strings,
                        onBack = { pop() }
                    )

                    Destination.Settings -> SettingsScreen(
                        strings = strings,
                        settings = settings,
                        onBack = { pop() },
                        onLanguage = appViewModel::selectLanguage,
                        onDifficulty = appViewModel::selectDifficulty,
                        onTheme = appViewModel::selectTheme,
                        onAccent = appViewModel::selectAccent,
                        onSound = appViewModel::setSoundEnabled,
                        onVibration = appViewModel::setVibrationEnabled
                    )

                    Destination.About -> AboutScreen(
                        strings = strings,
                        versionName = versionName,
                        onBack = { pop() },
                        onFeedback = { openFeedback() }
                    )

                    is Destination.Feedback -> FeedbackRoute(
                        strings = strings,
                        sessionKey = destination.sessionKey,
                        onBack = { pop() }
                    )

                    is Destination.Game -> GameRoute(
                        strings = strings,
                        level = destination.level,
                        difficulty = settings.difficulty,
                        sessionKey = destination.sessionKey,
                        timerRunning = resumed,
                        onExit = { popToMenu() }
                    )
                }
            }
        }
    }
}
