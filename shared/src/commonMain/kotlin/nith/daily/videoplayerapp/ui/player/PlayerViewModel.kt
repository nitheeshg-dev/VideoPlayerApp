package nith.daily.videoplayerapp.ui.player

import androidx.lifecycle.ViewModel
import nith.daily.videoplayerapp.data.repository.PlaybackRepository

class PlayerViewModel(private val repo: PlaybackRepository) : ViewModel() {

     suspend fun save(id: String, pos: Long){
        repo.saveResumePosition(contentId = id, positionMs =  pos )
    }
}