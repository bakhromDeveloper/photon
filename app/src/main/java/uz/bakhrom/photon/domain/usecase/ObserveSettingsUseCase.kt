package uz.bakhrom.photon.domain.usecase

import uz.bakhrom.photon.domain.model.UserSettings
import uz.bakhrom.photon.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveSettingsUseCase(private val repository: SettingsRepository) {
    operator fun invoke(): StateFlow<UserSettings> = repository.settings
}
