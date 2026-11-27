package nith.daily.videoplayerapp.data.repository

import kotlinx.coroutines.flow.Flow

interface PlaybackRepository {

    fun observeResumePositions(): Flow<Map<String, Long>>

    suspend fun saveResumePosition(
        contentId:String,
        positionMs: Long
    )
}