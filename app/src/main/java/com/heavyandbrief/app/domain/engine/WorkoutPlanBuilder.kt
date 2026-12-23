package com.heavyandbrief.app.domain.engine

import com.heavyandbrief.app.domain.model.ExerciseCatalog
import com.heavyandbrief.app.domain.model.ExerciseProgress
import com.heavyandbrief.app.domain.model.SetKind
import com.heavyandbrief.app.domain.model.UserPreferences
import com.heavyandbrief.app.domain.model.WorkoutStep
import com.heavyandbrief.app.domain.model.WorkoutType

/**
 * Builds the exact ordered step sequence for a guided Heavy & Brief session:
 * 1. Four auto-advancing 30s general warm-up drills (2 minutes total)
 * 2. Exercises 1–2: 1 ramp-up set (50% weight, 6–8 reps, 60s rest) + 2 working sets
 * 3. Exercises 3–4 (4 is optional finisher): 2 working sets (no ramp-up)
 * 4. Optional Drop-Set immediately after Set 2 on pressing/rowing movements when enabled
 */
object WorkoutPlanBuilder {

    fun buildSessionSteps(
        workoutType: WorkoutType,
        progressMap: Map<String, ExerciseProgress>,
        prefs: UserPreferences,
        includeGeneralWarmUp: Boolean = true
    ): List<WorkoutStep> {
        val steps = mutableListOf<WorkoutStep>()

        if (includeGeneralWarmUp) {
            val drills = ExerciseCatalog.generalWarmUpDrills
            drills.forEachIndexed { index, drill ->
                steps += WorkoutStep.GeneralWarmUp(
                    drill = drill,
                    drillIndex = index + 1,
                    totalDrills = drills.size
                )
            }
        }

        val exercises = ExerciseCatalog.exercisesFor(workoutType, prefs.includeOptionalFinishers)
        exercises.forEach { exercise ->
            val progress = progressMap[exercise.id]
            val workingWeight = progress?.currentWeightLbs ?: exercise.defaultWorkingWeightLbs
            val leveledUp = progress?.justLeveledUp ?: false

            // 1. Auto-calculated ramp-up set for first two compounds only
            if (exercise.hasWarmUpSet) {
                val warmUpWeight = ProgressionEngine.calculateWarmUpWeight(
                    workingWeightLbs = workingWeight,
                    incrementLbs = prefs.weightIncrementLbs,
                    allowBodyweight = exercise.supportsBodyweight
                )
                steps += WorkoutStep.ExerciseSet(
                    exercise = exercise,
                    setKind = SetKind.WARM_UP,
                    setNumber = 1,
                    totalSetsOfKind = 1,
                    targetWeightLbs = warmUpWeight,
                    targetMinReps = ProgressionEngine.WARM_UP_MIN_REPS,
                    targetMaxReps = ProgressionEngine.WARM_UP_MAX_REPS,
                    restAfterSeconds = ProgressionEngine.WARM_UP_REST_SECONDS,
                    justLeveledUp = false,
                    triggerDropSetImmediately = false
                )
            }

            // 2. Working sets
            val shouldAddDropSet = prefs.dropSetModeEnabled && exercise.supportsDropSet
            for (setNum in 1..exercise.workingSets) {
                val isFinalWorkingSet = setNum == exercise.workingSets
                val immediateDrop = isFinalWorkingSet && shouldAddDropSet
                steps += WorkoutStep.ExerciseSet(
                    exercise = exercise,
                    setKind = SetKind.WORKING,
                    setNumber = setNum,
                    totalSetsOfKind = exercise.workingSets,
                    targetWeightLbs = workingWeight,
                    targetMinReps = exercise.minReps,
                    targetMaxReps = exercise.maxReps,
                    restAfterSeconds = if (immediateDrop) 0 else exercise.restSeconds,
                    justLeveledUp = leveledUp,
                    triggerDropSetImmediately = immediateDrop
                )
            }

            // 3. Optional hypertrophy drop set (-25% weight to failure)
            if (shouldAddDropSet) {
                val dropWeight = ProgressionEngine.calculateDropSetWeight(
                    workingWeightLbs = workingWeight,
                    incrementLbs = prefs.weightIncrementLbs,
                    allowBodyweight = exercise.supportsBodyweight
                )
                steps += WorkoutStep.ExerciseSet(
                    exercise = exercise,
                    setKind = SetKind.DROP_SET,
                    setNumber = 1,
                    totalSetsOfKind = 1,
                    targetWeightLbs = dropWeight,
                    targetMinReps = exercise.minReps,
                    targetMaxReps = exercise.maxReps + 4,
                    restAfterSeconds = exercise.restSeconds,
                    justLeveledUp = false,
                    triggerDropSetImmediately = false
                )
            }
        }

        return steps
    }
}
