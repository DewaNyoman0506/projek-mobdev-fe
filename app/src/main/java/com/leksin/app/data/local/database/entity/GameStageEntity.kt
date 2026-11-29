package com.leksin.app.data.local.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "game_stages",
    indices = [
        Index(
            value = ["gameType", "level"],
            unique = true
        )
    ]
)
data class GameStageEntity(
    @PrimaryKey
    val id: String,
    val gameType: String,
    val level: Int,
    val label: String,
    val targetWord: String,
    val targetImage: String?,
    val instruction: String,
    val scrambledLetters: String,
    val isActive: Boolean
)