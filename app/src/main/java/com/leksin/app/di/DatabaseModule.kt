package com.leksin.app.di

import android.content.Context
import androidx.room.Room
import com.leksin.app.data.local.database.LeksinDatabase
import com.leksin.app.data.local.database.dao.GameStageDao
import com.leksin.app.data.local.database.dao.GameStageSeedDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideLeksinDatabase(
        @ApplicationContext context: Context
    ): LeksinDatabase {
        return Room.databaseBuilder(
            context,
            LeksinDatabase::class.java,
            "leksin_database"
        ).build()
    }

    @Provides
    fun provideGameStageDao(
        database: LeksinDatabase
    ): GameStageDao {
        return database.gameStageDao()
    }

    @Provides
    fun provideGameStageSeedDao(
        database: LeksinDatabase
    ): GameStageSeedDao {
        return database.gameStageSeedDao()
    }
}