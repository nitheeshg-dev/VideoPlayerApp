package nith.daily.videoplayerapp.data.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import nith.daily.videoplayerapp.data.repository.PlaybackRepository

class PlaybackRepositoryImpl : PlaybackRepository {

    override fun observeResumePositions(): Flow<Map<String, Long>> =
        flowOf(emptyMap())

    override suspend fun saveResumePosition(videoId: String, positionMs: Long) {
        //
    }
}