package nith.daily.videoplayerapp

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import nith.daily.videoplayerapp.data.repository.PlaybackRepository
import nith.daily.videoplayerapp.player.VideoPlayerController
import nith.daily.videoplayerapp.ui.player.PlayerViewModel
import nith.daily.videoplayerapp.data.SubtitleTrack
import nith.daily.videoplayerapp.data.VideoQuality

class PlayerViewModelTest {

    private class FakePlaybackRepository : PlaybackRepository {
        private val resumePositions = MutableStateFlow<Map<String, Long>>(emptyMap())

        override fun observeResumePositions(): Flow<Map<String, Long>> = resumePositions.asStateFlow()

        override suspend fun saveResumePosition(contentId: String, positionMs: Long) {
            resumePositions.value += (contentId to positionMs)
        }
    }

    private class FakeVideoPlayerController : VideoPlayerController {
        override val isPlaying: Boolean = false
        override val isBuffering: Boolean = false
        override val positionMs: Long = 0L
        override val durationMs: Long = 1000L
        override val availableQualities: List<VideoQuality> = emptyList()
        override val availableSubtitles: List<SubtitleTrack> = emptyList()
        override var onError: ((String) -> Unit)? = null

        override fun load(url: String, startMs: Long) {}
        override fun play() {}
        override fun pause() {}
        override fun seekTo(ms: Long) {}
        override fun release() {}
        override fun qualitySet(height: Int) {}
        override fun selectSubtitle(subtitle: SubtitleTrack?) {}
    }

    @Test
    fun testGetCurrentContentResumeMsAndSave() = runTest {
        val repo = FakePlaybackRepository()
        val controller = FakeVideoPlayerController()
        val viewModel = PlayerViewModel(repo, controller)

        val initialResume = viewModel.getCurrentContentResumeMs("vid_1")
        assertEquals(null, initialResume)

        repo.saveResumePosition("vid_1", 5000L)

        val savedResume = viewModel.getCurrentContentResumeMs("vid_1")
        assertEquals(5000L, savedResume)
    }
}
