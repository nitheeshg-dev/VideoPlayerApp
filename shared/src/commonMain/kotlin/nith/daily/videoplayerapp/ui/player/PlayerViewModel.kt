package nith.daily.videoplayerapp.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import nith.daily.videoplayerapp.data.repository.PlaybackRepository
import nith.daily.videoplayerapp.player.VideoPlayerController

class PlayerViewModel(
    private val repo: PlaybackRepository,
    val controller: VideoPlayerController
) : ViewModel() {

    var isLoaded: Boolean = false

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