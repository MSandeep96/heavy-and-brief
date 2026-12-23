package com.heavyandbrief.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    @Query("SELECT * FROM exercise_progress")
    fun observeAllProgress(): Flow<List<ExerciseProgressEntity>>

    @Query("SELECT * FROM exercise_progress")
    suspend fun getAllProgress(): List<ExerciseProgressEntity>

    @Query("SELECT * FROM exercise_progress WHERE exerciseId = :exerciseId")
    suspend fun getProgress(exerciseId: String): ExerciseProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: ExerciseProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllProgress(progressList: List<ExerciseProgressEntity>)

    @Insert
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Insert
    suspend fun insertSets(sets: List<CompletedSetEntity>)

    @Transaction
    @Query("SELECT * FROM workout_sessions ORDER BY completedAtMillis DESC")
    fun observeSessionsWithSets(): Flow<List<SessionWithSets>>

    @Query("DELETE FROM workout_sessions")
    suspend fun clearSessions()

    @Query("DELETE FROM exercise_progress")
    suspend fun clearProgress()
}
