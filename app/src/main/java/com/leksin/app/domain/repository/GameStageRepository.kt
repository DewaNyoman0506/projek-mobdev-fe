package com.leksin.app.domain.repository

import com.leksin.app.domain.model.game.GameStage
import com.leksin.app.domain.model.game.GameType
import kotlinx.coroutines.flow.Flow

interface GameStageRepository {

    fun observeStages(
        gameType: GameType
    ): Flow<List<GameStage>>

    suspend fun getStage(
        stageId: String
    ): GameStage?
}