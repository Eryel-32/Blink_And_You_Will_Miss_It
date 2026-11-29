package data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM game_progress WHERE id = 1")
    fun getProgress(): Flow<Progress?>

    @Upsert
    suspend fun saveProgress(progress: Progress)

    @Query("DELETE FROM game_progress")
    suspend fun deleteProgress()
}