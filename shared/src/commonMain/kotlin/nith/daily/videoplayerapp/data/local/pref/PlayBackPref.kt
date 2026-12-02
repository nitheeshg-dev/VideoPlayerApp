package nith.daily.videoplayerapp.data.local.pref

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlaybackPrefs(private val store: DataStore<Preferences>) {
    private fun key(id: String) = longPreferencesKey("pos_$id")
    fun getDurationList() :Flow<Map<String, Long>> = store.data.map{preferences ->
        preferences.asMap().filterKeys {preferencesKey ->
            preferencesKey.name.startsWith("pos_")
        }.mapKeys { (key, _) ->
            key.name.removePrefix("pos_")
        }.mapValues { (_, value) ->
            (value as? Long) ?: 0L
        }
    }
    fun position(id: String): Flow<Long> = store.data.map { it[key(id)] ?: 0L }
    suspend fun save(id: String, ms: Long) = store.edit { it[key(id)] = ms }
    suspend fun clear(id: String) = store.edit { it.remove(key(id)) }
}