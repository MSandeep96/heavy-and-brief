package com.heavyandbrief.app.domain.model

data class UserPreferences(
    val nextWorkout: WorkoutType = WorkoutType.A,
    val weightIncrementLbs: Double = 5.0,
    val includeOptionalFinishers: Boolean = true,
    val dropSetModeEnabled: Boolean = false,
    val soundAndHapticsEnabled: Boolean = true,
    val completedSessionsCount: Int = 0
)

data class ExerciseProgress(
    val exerciseId: String,
    val currentWeightLbs: Double,
    val targetReps: Int,
    val justLeveledUp: Boolean = false,
    val lastCompletedAtMillis: Long? = null
)

data class LoggedSetRecord(
    val exerciseId: String,
    val exerciseName: String,
    val setKind: SetKind,
    val setNumber: Int,
    val weightLbs: Double,
    val reps: Int,
    val perSide: Boolean,
    val effortQuality: EffortQuality,
    val timestampMillis: Long
) {
    /** Total load moved in lbs (x2 for both dumbbells per hand, x2 again for unilateral per-side sets). */
    val totalVolumeLbs: Double
        get() {
            // Single-arm row uses 1 dumbbell x 2 sides = 2; split squat uses 2 dumbbells x 2 legs = 4.
            val effectiveMultiplier = when (exerciseId) {
                "single_arm_db_row" -> 2.0
                "bulgarian_split_squat" -> 4.0
                else -> if (weightLbs <= 0.0) 0.0 else 2.0
            }
            return weightLbs * reps * effectiveMultiplier
        }
}

data class UnlockedProgression(
    val exerciseId: String,
    val exerciseName: String,
    val oldWeightLbs: Double,
    val newWeightLbs: Double,
    val newTargetReps: Int
)

data class WorkoutSummary(
    val sessionId: Long,
    val workoutType: WorkoutType,
    val elapsedSeconds: Int,
    val totalVolumeLbs: Double,
    val totalWorkingSets: Int,
    val totalDropSets: Int,
    val musclesWorked: List<String>,
    val unlockedProgressions: List<UnlockedProgression>
)
