package com.leksin.app.domain.model.game

data class GameStageDefinition(
    val level: Int,
    val stageId: String,
    val label: String,
    val isUnlocked: Boolean,
    val xOffsetFraction: Float,
    val yFraction: Float,
    val targetWord: String? = null,
    val targetLetter: String? = null,
    val targetImage: String? = null,
    val scrambledChars: List<String> = emptyList(),
)

data class GameStageCatalogConfig(
    val wordScramble: List<GameStageDefinition> = emptyList(),
    val handwriting: List<GameStageDefinition> = emptyList(),
)