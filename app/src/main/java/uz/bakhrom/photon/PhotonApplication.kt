package uz.bakhrom.photon

import android.app.Application
import uz.bakhrom.photon.di.AppContainer

class PhotonApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun onTerminate() {
        container.feedbackPlayer.release()
        super.onTerminate()
    }
}
