package com.heavyandbrief.app.di

import android.content.Context
import androidx.room.Room
import com.heavyandbrief.app.data.local.AppDatabase
import com.heavyandbrief.app.data.local.WorkoutDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "heavy_and_brief.db"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideWorkoutDao(database: AppDatabase): WorkoutDao =
        database.workoutDao()
}
