package nith.daily.videoplayerapp.data.usecase

import kotlinx.coroutines.flow.Flow
import nith.daily.videoplayerapp.data.repository.PlaybackRepository

class ObserveResumePositionsUseCase(
    private val playbackRepository: PlaybackRepository
) {
    operator fun invoke(): Flow<Map<String, Long>> {
        return playbackRepository.observeResumePositions()
    }
}