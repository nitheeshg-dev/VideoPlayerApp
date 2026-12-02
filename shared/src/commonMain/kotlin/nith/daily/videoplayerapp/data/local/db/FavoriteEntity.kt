package nith.daily.videoplayerapp.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favourites")
data class FavouriteEntity(
    @PrimaryKey val vodId: String,
    val title: String = "",
    val posterUrl: String = "",
    val playBackUrl:String = ""
)