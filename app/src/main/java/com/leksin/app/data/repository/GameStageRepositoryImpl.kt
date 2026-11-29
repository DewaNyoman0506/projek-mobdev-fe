package com.leksin.app.data.repository

import com.leksin.app.data.local.database.dao.GameStageDao
import com.leksin.app.data.mapper.toDomain
import com.leksin.app.domain.model.game.GameStage
import com.leksin.app.domain.model.game.GameType
import com.leksin.app.domain.repository.GameStageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GameStageRepositoryImpl @Inject constructor(
    private val gameStageDao: GameStageDao
) : GameStageRepository {

    override fun observeStages(
        gameType: GameType
    ): Flow<List<GameStage>> {
        return gameStageDao.observeStages(gameType.name)
            .map { stages ->
                stages.map { it.toDomain() }
            }
    }

    override suspend fun getStage(
        stageId: String
    ): GameStage? {
        return gameStageDao.getStage(stageId)?.toDomain()
    }
}