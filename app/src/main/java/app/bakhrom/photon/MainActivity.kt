package app.bakhrom.photon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import app.bakhrom.photon.presentation.navigation.PhotonApp
import app.bakhrom.photon.presentation.theme.GameColors
import app.bakhrom.photon.presentation.theme.Palettes
import app.bakhrom.photon.presentation.theme.PhotonTheme

class MainActivity : ComponentActivity() {

    /** Ilova fonga o'tganda vaqt hisoblagichi to'xtashi uchun. */
    private val resumed = mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Saqlangan mavzu birinchi kadrdanoq qo'llanadi.
        val settings = (application as PhotonApplication).container.settingsRepository.settings.value
        GameColors.apply(Palettes.resolve(settings.themeId, settings.accentId))

        val versionName = runCatching {
            packageManager.getPackageInfo(packageName, 0).versionName
        }.getOrNull() ?: "1.0"

        enableEdgeToEdge()
        setContent {
            PhotonTheme {
                PhotonApp(
                    versionName = versionName,
                    resumed = resumed.value,
                    onFinish = { finish() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumed.value = true
    }

    override fun onPause() {
        super.onPause()
        resumed.value = false
    }
}
