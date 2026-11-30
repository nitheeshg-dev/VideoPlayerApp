package nith.daily.videoplayerapp.ui.player

import androidx.compose.runtime.collectAsState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import nith.daily.videoplayerapp.data.repository.PlaybackRepository
import nith.daily.videoplayerapp.player.VideoPlayerController

class PlayerViewModel(
    private val repo: PlaybackRepository,
    val controller: VideoPlayerController
) : ViewModel() {

    var isLoaded: Boolean = false

    suspend fun getCurrentContentResumeMs(videoId: String): Long? {
        return repo.observeResumePositions()
            .map { it[videoId] }
            .first()
    }

    fun save(id: String, pos: Long) {
        viewModelScope.launch {
            repo.saveResumePosition(contentId = id, positionMs = pos)
        }
    }

    override fun onCleared() {
        super.onCleared()
        controller.release()
    }
}