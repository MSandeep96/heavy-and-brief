package com.heavyandbrief.app.domain.engine

import com.heavyandbrief.app.domain.model.EffortQuality
import com.heavyandbrief.app.domain.model.ExerciseDefinition
import com.heavyandbrief.app.domain.model.ExerciseProgress
import com.heavyandbrief.app.domain.model.LoggedSetRecord
import com.heavyandbrief.app.domain.model.SetKind
import com.heavyandbrief.app.domain.model.UnlockedProgression
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pure Kotlin auto-progression & weight calculation engine.
 * Implements:
 * - 50% exercise-specific ramp-up rounding (min 5 lbs unless bodyweight)
 * - -25% drop-set weight calculation (min 5 lbs unless bodyweight)
 * - Double progression: bump weight by configured increment ONLY when ALL working sets
 *   hit top of rep range with solid form (not technical failure).
 */
object ProgressionEngine {

    const val MIN_DUMBBELL_LBS = 5.0
    const val WARM_UP_FACTOR = 0.50
    const val DROP_SET_FACTOR = 0.75
    const val WARM_UP_REST_SECONDS = 60
    const val WARM_UP_MIN_REPS = 6
    const val WARM_UP_MAX_REPS = 8

    fun calculateWarmUpWeight(
        workingWeightLbs: Double,
        incrementLbs: Double,
        allowBodyweight: Boolean = false
    ): Double {
        if (workingWeightLbs <= 0.0 && allowBodyweight) return 0.0
        val raw = workingWeightLbs * WARM_UP_FACTOR
        val rounded = roundToIncrement(raw, incrementLbs)
        return max(MIN_DUMBBELL_LBS, rounded)
    }

    fun calculateDropSetWeight(
        workingWeightLbs: Double,
        incrementLbs: Double,
        allowBodyweight: Boolean = false
    ): Double {
        if (workingWeightLbs <= 0.0 && allowBodyweight) return 0.0
        val raw = workingWeightLbs * DROP_SET_FACTOR
        val rounded = roundToIncrement(raw, incrementLbs)
        return max(MIN_DUMBBELL_LBS, rounded)
    }

    fun roundToIncrement(weightLbs: Double, incrementLbs: Double): Double {
        val safeIncrement = if (incrementLbs > 0.0) incrementLbs else 5.0
        val steps = (weightLbs / safeIncrement).roundToInt()
        return steps * safeIncrement
    }

    data class ProgressionOutcome(
        val updatedProgress: ExerciseProgress,
        val unlocked: UnlockedProgression?
    )

    /**
     * Evaluates completed working sets for a single exercise in one session.
     * Rules:
     * - Weight increases ONLY when the user completed all working sets, every working set
     *   reached >= exercise.maxReps, AND none were marked TECH_FAILURE (solid form / clean reps).
     * - On level-up, target reps reset to exercise.minReps and justLeveledUp = true.
     * - Otherwise, weight stays the same, target reps nudge toward the highest clean rep achieved
     *   clamped to [minReps, maxReps], and justLeveledUp is cleared.
     */
    fun evaluateExercise(
        exercise: ExerciseDefinition,
        previous: ExerciseProgress,
        loggedSets: List<LoggedSetRecord>,
        incrementLbs: Double,
        nowMillis: Long
    ): ProgressionOutcome {
        val workingSets = loggedSets.filter {
            it.exerciseId == exercise.id && it.setKind == SetKind.WORKING
        }
        if (workingSets.size < exercise.workingSets) {
            return ProgressionOutcome(
                updatedProgress = previous.copy(lastCompletedAtMillis = nowMillis),
                unlocked = null
            )
        }

        // Use the actual weight lifted on the final working set if the user manually overrode it.
        val effectiveWeight = workingSets.last().weightLbs
        val allHitTop = workingSets.all { it.reps >= exercise.maxReps }
        val allSolidOrClean = workingSets.all { it.effortQuality != EffortQuality.TECH_FAILURE }
        val canLevelUp = allHitTop && allSolidOrClean

        return if (canLevelUp) {
            val newWeight = if (effectiveWeight <= 0.0 && exercise.supportsBodyweight) {
                incrementLbs
            } else {
                effectiveWeight + incrementLbs
            }
            val updated = ExerciseProgress(
                exerciseId = exercise.id,
                currentWeightLbs = newWeight,
                targetReps = exercise.minReps,
                justLeveledUp = true,
                lastCompletedAtMillis = nowMillis
            )
            ProgressionOutcome(
                updatedProgress = updated,
                unlocked = UnlockedProgression(
                    exerciseId = exercise.id,
                    exerciseName = exercise.shortName,
                    oldWeightLbs = effectiveWeight,
                    newWeightLbs = newWeight,
                    newTargetReps = exercise.minReps
                )
            )
        } else {
            val maxCompleted = workingSets.minOf { it.reps }
            val nextTarget = (maxCompleted + 1).coerceIn(exercise.minReps, exercise.maxReps)
            val updated = ExerciseProgress(
                exerciseId = exercise.id,
                currentWeightLbs = effectiveWeight,
                targetReps = nextTarget,
                justLeveledUp = false,
                lastCompletedAtMillis = nowMillis
            )
            ProgressionOutcome(updatedProgress = updated, unlocked = null)
        }
    }

    fun formatWeight(weightLbs: Double, isBodyweightCapable: Boolean = false): String {
        if (weightLbs <= 0.0 && isBodyweightCapable) return "BW"
        return if (weightLbs % 1.0 == 0.0) {
            "${weightLbs.toInt()} lb"
        } else {
            "%.1f lb".format(weightLbs)
        }
    }
}
