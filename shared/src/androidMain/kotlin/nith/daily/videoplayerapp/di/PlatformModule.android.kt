package nith.daily.videoplayerapp.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import nith.daily.videoplayerapp.data.local.createDataStore
import nith.daily.videoplayerapp.data.local.db.AppDatabase
import nith.daily.videoplayerapp.data.local.db.createAppDatabase
import nith.daily.videoplayerapp.data.local.db.getDatabaseBuilder
import nith.daily.videoplayerapp.player.AndroidVideoPlayerController
import nith.daily.videoplayerapp.player.VideoPlayerController
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<AppDatabase> {
        createAppDatabase(getDatabaseBuilder(androidContext()))
    }
    single<DataStore<Preferences>> {
        createDataStore {
            androidContext().filesDir.resolve("datastore/playback.preferences_pb").absolutePath
        }
    }
    factory<VideoPlayerController> {
        AndroidVideoPlayerController(androidContext())
    }
}
