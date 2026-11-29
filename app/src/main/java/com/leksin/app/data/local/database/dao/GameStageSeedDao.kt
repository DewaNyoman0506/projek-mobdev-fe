package com.leksin.app.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.leksin.app.data.local.database.entity.GameStageSeedMetadataEntity

@Dao
interface GameStageSeedDao {

    @Query("""
    SELECT version FROM game_stage_seed_metadata
    WHERE id = 1
    LIMIT 1
  """)
    suspend fun getVersion(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(metadata: GameStageSeedMetadataEntity)
}