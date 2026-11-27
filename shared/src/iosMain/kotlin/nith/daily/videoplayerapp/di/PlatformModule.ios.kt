package nith.daily.videoplayerapp.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import kotlinx.cinterop.ExperimentalForeignApi
import nith.daily.videoplayerapp.data.local.createDataStore
import nith.daily.videoplayerapp.data.local.db.AppDatabase
import nith.daily.videoplayerapp.data.local.db.createAppDatabase
import nith.daily.videoplayerapp.data.local.db.getDatabaseBuilder
import nith.daily.videoplayerapp.player.IosVideoPlayerController
import nith.daily.videoplayerapp.player.VideoPlayerController
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask
import platform.Foundation.NSURL

@OptIn(ExperimentalForeignApi::class)
actual val platformModule: Module = module {
    single<AppDatabase> {
        createAppDatabase(getDatabaseBuilder())
    }
    single<DataStore<Preferences>> {
        createDataStore {
            val docDir: NSURL = NSFileManager.defaultManager.URLForDirectory(
                directory = NSDocumentDirectory,
                inDomain = NSUserDomainMask,
                appropriateForURL = null,
                create = false,
                error = null
            )!!
            "${docDir.path}/playback.preferences_pb"
        }
    }
    factory<VideoPlayerController> {
        IosVideoPlayerController()
    }
}
