package com.leksin.app.data.mapper

import com.leksin.app.data.local.database.entity.GameStageEntity
import com.leksin.app.data.local.seeder.GameStageSeedData
import com.leksin.app.domain.model.game.GameStage
import com.leksin.app.domain.model.game.GameType
import java.util.Locale

fun GameStageEntity.toDomain(): GameStage {
    return GameStage(
        id = id,
        gameType = GameType.valueOf(gameType),
        level = level,
        label = label,
        targetWord = targetWord,
        targetImage = targetImage,
        instruction = instruction,
        scrambledLetters = scrambledLetters.toList(),
        isActive = isActive
    )
}

fun GameStageSeedData.toEntity(): GameStageEntity {
    val stageId = requireNotNull(id) {
        "Stage ID tidak boleh kosong."
    }

    val type = requireNotNull(gameType) {
        "Game type untuk stage $stageId tidak boleh kosong."
    }

    val word = requireNotNull(targetWord) {
        "Target word untuk stage $stageId tidak boleh kosong."
    }.trim().uppercase(Locale.ROOT)

    val stageLabel = label?.takeIf { it.isNotBlank() }
        ?: level.toString()

    val stageInstruction = instruction?.takeIf { it.isNotBlank() }
        ?: "Selesaikan stage ini."

    val letters = scrambledLetters.map {
        it.trim().uppercase(Locale.ROOT)
    }

    require(stageId.isNotBlank()) {
        "Stage ID tidak boleh kosong."
    }

    require(level > 0) {
        "Level stage $stageId harus lebih besar dari 0."
    }

    require(word.isNotBlank()) {
        "Target word untuk stage $stageId tidak boleh kosong."
    }

    require(letters.all { it.length == 1 }) {
        "Setiap scrambled letter pada stage $stageId harus satu karakter."
    }

    val parsedType = try {
        GameType.valueOf(type)
    } catch (exception: IllegalArgumentException) {
        throw IllegalArgumentException(
            "Game type '$type' tidak dikenal pada stage $stageId."
        )
    }

    if (parsedType == GameType.WORD_SCRAMBLE) {
        require(letters.isNotEmpty()) {
            "Stage $stageId harus memiliki scrambled letters."
        }

        val availableLetters = letters.groupingBy { it }.eachCount()
        val requiredLetters = word.map { it.toString() }
            .groupingBy { it }
            .eachCount()

        require(
            requiredLetters.all { (letter, count) ->
                (availableLetters[letter] ?: 0) >= count
            }
        ) {
            "Scrambled letters stage $stageId tidak memuat semua huruf target."
        }
    }

    if (parsedType == GameType.HANDWRITING) {
        require(word.length == 1) {
            "Stage handwriting $stageId harus memiliki satu target huruf."
        }
    }

    return GameStageEntity(
        id = stageId,
        gameType = parsedType.name,
        level = level,
        label = stageLabel,
        targetWord = word,
        targetImage = targetImage,
        instruction = stageInstruction,
        scrambledLetters = letters.joinToString(""),
        isActive = isActive
    )
}