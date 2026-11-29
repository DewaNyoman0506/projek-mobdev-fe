package com.leksin.app.domain.model.game

data class GameStage(
    val id: String,
    val gameType: GameType,
    val level: Int,
    val label: String,
    val targetWord: String,
    val targetImage: String?,
    val instruction: String,
    val scrambledLetters: List<Char>,
    val isActive: Boolean
)