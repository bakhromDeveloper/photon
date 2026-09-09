package app.bakhrom.photon.domain.usecase

import app.bakhrom.photon.domain.model.UserSettings
import app.bakhrom.photon.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveSettingsUseCase(private val repository: SettingsRepository) {
    operator fun invoke(): StateFlow<UserSettings> = repository.settings
}
