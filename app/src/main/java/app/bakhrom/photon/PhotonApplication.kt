package app.bakhrom.photon

import android.app.Application
import app.bakhrom.photon.di.AppContainer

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
