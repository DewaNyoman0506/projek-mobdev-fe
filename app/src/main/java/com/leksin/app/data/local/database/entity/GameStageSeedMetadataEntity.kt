package com.leksin.app.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_stage_seed_metadata")
data class GameStageSeedMetadataEntity(
    @PrimaryKey
    val id: Int = 1,
    val version: Int
)