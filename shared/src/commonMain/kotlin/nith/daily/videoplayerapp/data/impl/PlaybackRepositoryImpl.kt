package nith.daily.videoplayerapp.data.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import nith.daily.videoplayerapp.data.local.pref.PlaybackPrefs
import nith.daily.videoplayerapp.data.repository.PlaybackRepository

class PlaybackRepositoryImpl(private val prefs: PlaybackPrefs) : PlaybackRepository {

    override fun observeResumePositions(): Flow<Map<String, Long>> =
        prefs.getDurationList()

    override suspend fun saveResumePosition(contentId:String, positionMs: Long) {
        prefs.save(contentId, positionMs)
        //
    }
}