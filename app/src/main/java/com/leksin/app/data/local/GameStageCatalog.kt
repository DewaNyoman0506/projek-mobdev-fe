package com.leksin.app.data.local

import android.content.Context
import com.google.gson.Gson
import com.leksin.app.domain.model.game.GameStageCatalogConfig
import com.leksin.app.domain.model.game.GameStageDefinition
import com.leksin.app.domain.model.game.GameType
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameStageCatalog @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val gson = Gson()

    private val catalog: GameStageCatalogConfig by lazy {
        context.assets.open(FILE_NAME).bufferedReader().use { reader ->
            gson.fromJson(reader, GameStageCatalogConfig::class.java)
        }
    }

    fun getStages(gameType: GameType): List<GameStageDefinition> {
        return when (gameType) {
            GameType.WORD_SCRAMBLE -> catalog.wordScramble
            GameType.HANDWRITING -> catalog.handwriting
        }
    }

    companion object {
        private const val FILE_NAME = "game_stages.json"
    }
}