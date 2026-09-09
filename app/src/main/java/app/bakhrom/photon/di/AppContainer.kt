package app.bakhrom.photon.di

import android.content.Context
import android.os.Build
import app.bakhrom.photon.BuildConfig
import app.bakhrom.photon.data.feedback.AndroidFeedbackPlayer
import app.bakhrom.photon.data.generator.PathPuzzleGenerator
import app.bakhrom.photon.data.local.FeedbackStorage
import app.bakhrom.photon.data.local.PhotonPreferences
import app.bakhrom.photon.data.remote.DeviceInfo
import app.bakhrom.photon.data.remote.TelegramFeedbackGateway
import app.bakhrom.photon.data.repository.ProgressRepositoryImpl
import app.bakhrom.photon.data.repository.SettingsRepositoryImpl
import app.bakhrom.photon.domain.repository.FeedbackGateway
import app.bakhrom.photon.domain.repository.FeedbackPlayer
import app.bakhrom.photon.domain.repository.ProgressRepository
import app.bakhrom.photon.domain.repository.SettingsRepository
import app.bakhrom.photon.domain.service.PuzzleGenerator
import app.bakhrom.photon.domain.usecase.GenerateLevelUseCase
import app.bakhrom.photon.domain.usecase.ObserveProgressUseCase
import app.bakhrom.photon.domain.usecase.ObserveSettingsUseCase
import app.bakhrom.photon.domain.usecase.RateLevelUseCase
import app.bakhrom.photon.domain.usecase.ResetRecordsUseCase
import app.bakhrom.photon.domain.usecase.RevealHintUseCase
import app.bakhrom.photon.domain.usecase.RotatePointerUseCase
import app.bakhrom.photon.domain.usecase.SaveLevelResultUseCase
import app.bakhrom.photon.domain.usecase.SendFeedbackUseCase
import app.bakhrom.photon.domain.usecase.TraceBeamUseCase
import app.bakhrom.photon.domain.usecase.TrackLevelStartUseCase
import app.bakhrom.photon.domain.usecase.UpdateSettingsUseCase

/**
 * Hand-wired dependency container. The app is small enough that DI without a
 * library is plenty: every layer only ever sees interfaces.
 */
class AppContainer(context: Context) {

    private val preferences = PhotonPreferences(context)

    private val appVersion: String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull() ?: BuildConfig.VERSION_NAME

    private val deviceInfo = DeviceInfo(
        appVersion = appVersion,
        model = "${Build.MANUFACTURER} ${Build.MODEL}",
        androidVersion = Build.VERSION.RELEASE
    )

    /** When blank, the e-mail button is not shown. */
    val supportEmail: String = BuildConfig.SUPPORT_EMAIL

    /** Technical details appended to the e-mail body. */
    val feedbackSignature: String =
        "${deviceInfo.model} / Android ${deviceInfo.androidVersion} / v${deviceInfo.appVersion}"

    // Data layer
    private val puzzleGenerator: PuzzleGenerator = PathPuzzleGenerator()
    val settingsRepository: SettingsRepository = SettingsRepositoryImpl(preferences)
    val progressRepository: ProgressRepository = ProgressRepositoryImpl(preferences)
    val feedbackPlayer: FeedbackPlayer = AndroidFeedbackPlayer(
        context = context,
        soundEnabled = settingsRepository.settings.value.soundEnabled,
        vibrationEnabled = settingsRepository.settings.value.vibrationEnabled
    )
    private val feedbackStorage = FeedbackStorage(preferences)
    private val feedbackGateway: FeedbackGateway = TelegramFeedbackGateway(
        botToken = BuildConfig.TELEGRAM_BOT_TOKEN,
        chatId = BuildConfig.TELEGRAM_CHAT_ID,
        deviceInfo = deviceInfo,
        storage = feedbackStorage
    )

    // Domain layer
    val generateLevel = GenerateLevelUseCase(puzzleGenerator)
    val traceBeam = TraceBeamUseCase()
    val rotatePointer = RotatePointerUseCase()
    val revealHint = RevealHintUseCase()
    val rateLevel = RateLevelUseCase()
    val saveLevelResult = SaveLevelResultUseCase(progressRepository)
    val trackLevelStart = TrackLevelStartUseCase(progressRepository)
    val observeProgress = ObserveProgressUseCase(progressRepository)
    val resetRecords = ResetRecordsUseCase(progressRepository)
    val observeSettings = ObserveSettingsUseCase(settingsRepository)
    val updateSettings = UpdateSettingsUseCase(settingsRepository, feedbackPlayer)
    val sendFeedback = SendFeedbackUseCase(feedbackGateway, settingsRepository, feedbackStorage)
}
