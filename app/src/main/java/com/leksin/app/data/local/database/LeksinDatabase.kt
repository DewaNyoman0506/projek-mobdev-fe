package com.leksin.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.leksin.app.data.local.database.dao.GameStageDao
import com.leksin.app.data.local.database.dao.GameStageSeedDao
import com.leksin.app.data.local.database.entity.GameStageEntity
import com.leksin.app.data.local.database.entity.GameStageSeedMetadataEntity

@Database(
    entities = [
        GameStageEntity::class,
        GameStageSeedMetadataEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LeksinDatabase : RoomDatabase() {

    abstract fun gameStageDao(): GameStageDao

    abstract fun gameStageSeedDao(): GameStageSeedDao
}