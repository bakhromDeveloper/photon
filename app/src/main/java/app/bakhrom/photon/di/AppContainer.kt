package app.bakhrom.photon.di

import android.content.Context
import app.bakhrom.photon.data.feedback.AndroidFeedbackPlayer
import app.bakhrom.photon.data.generator.PathPuzzleGenerator
import app.bakhrom.photon.data.local.PhotonPreferences
import app.bakhrom.photon.data.repository.ProgressRepositoryImpl
import app.bakhrom.photon.data.repository.SettingsRepositoryImpl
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
import app.bakhrom.photon.domain.usecase.TraceBeamUseCase
import app.bakhrom.photon.domain.usecase.TrackLevelStartUseCase
import app.bakhrom.photon.domain.usecase.UpdateSettingsUseCase

/**
 * Qo'lda yig'ilgan bog'liqliklar konteyneri. Ilova kichkina bo'lgani uchun
 * kutubxonasiz DI yetarli: har bir qatlam faqat interfeyslarni ko'radi.
 */
class AppContainer(context: Context) {

    private val preferences = PhotonPreferences(context)

    // Data qatlami
    private val puzzleGenerator: PuzzleGenerator = PathPuzzleGenerator()
    val settingsRepository: SettingsRepository = SettingsRepositoryImpl(preferences)
    val progressRepository: ProgressRepository = ProgressRepositoryImpl(preferences)
    val feedbackPlayer: FeedbackPlayer = AndroidFeedbackPlayer(
        context = context,
        soundEnabled = settingsRepository.settings.value.soundEnabled,
        vibrationEnabled = settingsRepository.settings.value.vibrationEnabled
    )

    // Domain qatlami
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
}
