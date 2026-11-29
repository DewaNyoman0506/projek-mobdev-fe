package com.leksin.app.data.local.seeder

data class GameStageSeedFile(
    val version: Int = 0,
    val stages: List<GameStageSeedData> = emptyList()
)

data class GameStageSeedData(
    val id: String? = null,
    val gameType: String? = null,
    val level: Int = 0,
    val label: String? = null,
    val targetWord: String? = null,
    val targetImage: String? = null,
    val instruction: String? = null,
    val scrambledLetters: List<String> = emptyList(),
    val isActive: Boolean = true
)