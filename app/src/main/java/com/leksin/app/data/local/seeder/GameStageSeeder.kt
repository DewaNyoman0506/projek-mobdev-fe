package com.leksin.app.data.local.seeder

import android.content.Context
import androidx.room.withTransaction
import com.google.gson.Gson
import com.leksin.app.data.local.database.LeksinDatabase
import com.leksin.app.data.local.database.entity.GameStageSeedMetadataEntity
import com.leksin.app.data.mapper.GameImageMapper
import com.leksin.app.data.mapper.toEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameStageSeeder @Inject constructor(
    @field:ApplicationContext private val context: Context,
    private val database: LeksinDatabase,
    private val gson: Gson
) {

    private val mutex = Mutex()

    suspend fun seedIfNeeded() {
        mutex.withLock {
            val currentVersion = database.gameStageSeedDao()
                .getVersion()

            val existingStageCount = database.gameStageDao()
                .count()

            if (
                currentVersion != null &&
                currentVersion >= CURRENT_SEED_VERSION &&
                existingStageCount > 0
            ) {
                return
            }

            val seedFile = readSeedFile()

            require(seedFile.version == CURRENT_SEED_VERSION) {
                "Versi seed JSON tidak sesuai dengan versi aplikasi."
            }

            val entities = seedFile.stages.map { it.toEntity() }

            validateStages(entities)

            database.withTransaction {
                val latestVersion = database.gameStageSeedDao()
                    .getVersion()

                val latestStageCount = database.gameStageDao()
                    .count()

                if (
                    latestVersion != null &&
                    latestVersion >= CURRENT_SEED_VERSION &&
                    latestStageCount > 0
                ) {
                    return@withTransaction
                }

                database.gameStageDao().deleteAll()
                database.gameStageDao().insertAll(entities)

                database.gameStageSeedDao().save(
                    GameStageSeedMetadataEntity(
                        version = CURRENT_SEED_VERSION
                    )
                )
            }
        }
    }

    private fun readSeedFile(): GameStageSeedFile {
        val json = context.assets
            .open(SEED_FILE_NAME)
            .bufferedReader()
            .use { it.readText() }

        return gson.fromJson(
            json,
            GameStageSeedFile::class.java
        ) ?: throw IllegalStateException(
            "File $SEED_FILE_NAME tidak dapat dibaca."
        )
    }

    private fun validateStages(
        stages: List<com.leksin.app.data.local.database.entity.GameStageEntity>
    ) {
        require(stages.isNotEmpty()) {
            "File seed tidak memiliki stage."
        }

        require(stages.map { it.id }.distinct().size == stages.size) {
            "Ditemukan stage ID yang duplikat."
        }

        val uniqueLevels = stages.map {
            "${it.gameType}_${it.level}"
        }

        require(uniqueLevels.distinct().size == uniqueLevels.size) {
            "Ditemukan nomor level duplikat dalam game type yang sama."
        }

        stages.forEach { stage ->
            require(
                stage.targetImage == null ||
                        GameImageMapper.isSupported(stage.targetImage)
            ) {
                "Gambar '${stage.targetImage}' tidak tersedia untuk stage ${stage.id}."
            }
        }
    }

    companion object {
        private const val SEED_FILE_NAME = "game_stages.json"
        private const val CURRENT_SEED_VERSION = 1
    }
}