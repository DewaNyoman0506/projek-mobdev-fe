package com.leksin.app.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.leksin.app.data.local.database.entity.GameStageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameStageDao {

    @Query("""
    SELECT * FROM game_stages
    WHERE gameType = :gameType
      AND isActive = 1
    ORDER BY level ASC
  """)
    fun observeStages(gameType: String): Flow<List<GameStageEntity>>

    @Query("""
    SELECT * FROM game_stages
    WHERE id = :stageId
    LIMIT 1
  """)
    suspend fun getStage(stageId: String): GameStageEntity?

    @Query("SELECT COUNT(*) FROM game_stages")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stages: List<GameStageEntity>)

    @Query("DELETE FROM game_stages")
    suspend fun deleteAll()
}