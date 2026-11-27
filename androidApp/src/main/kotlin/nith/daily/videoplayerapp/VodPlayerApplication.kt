package nith.daily.videoplayerapp

import android.app.Application
import nith.daily.videoplayerapp.di.initKoin

class VodPlayerApplication: Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(this)
    }
}
