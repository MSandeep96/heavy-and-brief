package com.heavyandbrief.app.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutType: String,
    val startedAtMillis: Long,
    val completedAtMillis: Long,
    val elapsedSeconds: Int,
    val totalVolumeLbs: Double,
    val workingSetsCount: Int,
    val dropSetsCount: Int,
    val unlockedSummary: String
)

@Entity(
    tableName = "completed_sets",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("exerciseId")]
)
data class CompletedSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: String,
    val exerciseName: String,
    val setKind: String,
    val setNumber: Int,
    val weightLbs: Double,
    val reps: Int,
    val perSide: Boolean,
    val effortQuality: String,
    val timestampMillis: Long
)

@Entity(tableName = "exercise_progress")
data class ExerciseProgressEntity(
    @PrimaryKey val exerciseId: String,
    val currentWeightLbs: Double,
    val targetReps: Int,
    val justLeveledUp: Boolean,
    val lastCompletedAtMillis: Long?
)

data class SessionWithSets(
    @Embedded val session: WorkoutSessionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val sets: List<CompletedSetEntity>
)
