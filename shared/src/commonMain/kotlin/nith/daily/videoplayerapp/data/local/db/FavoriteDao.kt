package nith.daily.videoplayerapp.data.local.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface FavouriteDao {
    @Query("SELECT * FROM favourites") fun observeAll(): Flow<List<FavouriteEntity>>
    @Query("SELECT EXISTS(SELECT 1 FROM favourites WHERE vodId = :id)") fun isFavourite(id: String): Flow<Boolean>
    @Upsert
    suspend fun upsert(item: FavouriteEntity)
    @Query("DELETE FROM favourites WHERE vodId = :id") suspend fun delete(id: String)
}
