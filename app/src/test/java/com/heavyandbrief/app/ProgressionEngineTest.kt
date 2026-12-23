package com.heavyandbrief.app

import com.heavyandbrief.app.domain.engine.ProgressionEngine
import com.heavyandbrief.app.domain.engine.WorkoutPlanBuilder
import com.heavyandbrief.app.domain.model.EffortQuality
import com.heavyandbrief.app.domain.model.ExerciseCatalog
import com.heavyandbrief.app.domain.model.ExerciseProgress
import com.heavyandbrief.app.domain.model.LoggedSetRecord
import com.heavyandbrief.app.domain.model.SetKind
import com.heavyandbrief.app.domain.model.UserPreferences
import com.heavyandbrief.app.domain.model.WorkoutStep
import com.heavyandbrief.app.domain.model.WorkoutType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionEngineTest {

    @Test
    fun warmUpWeight_roundsToIncrementWithMinimumFivePounds() {
        // 50% of 20 = 10 -> 10
        assertEquals(10.0, ProgressionEngine.calculateWarmUpWeight(20.0, 5.0), 0.001)
        // 50% of 15 = 7.5 -> rounds to 10 for 5 lb increments, 7.5 for 2.5 lb increments
        assertEquals(10.0, ProgressionEngine.calculateWarmUpWeight(15.0, 5.0), 0.001)
        assertEquals(7.5, ProgressionEngine.calculateWarmUpWeight(15.0, 2.5), 0.001)
        // Minimum floor of 5 lbs even when 50% is smaller
        assertEquals(5.0, ProgressionEngine.calculateWarmUpWeight(5.0, 5.0), 0.001)
        // Bodyweight pull-up stays 0.0 when allowed
        assertEquals(0.0, ProgressionEngine.calculateWarmUpWeight(0.0, 5.0, allowBodyweight = true), 0.001)
    }

    @Test
    fun dropSetWeight_isSeventyFivePercentRoundedWithMinFive() {
        assertEquals(15.0, ProgressionEngine.calculateDropSetWeight(20.0, 5.0), 0.001)
        // 25 * 0.75 = 18.75 -> 7.5 steps of 2.5 -> rounds half-up to 8 * 2.5 = 20.0
        assertEquals(20.0, ProgressionEngine.calculateDropSetWeight(25.0, 2.5), 0.001)
        // 30 * 0.75 = 22.5 exact
        assertEquals(22.5, ProgressionEngine.calculateDropSetWeight(30.0, 2.5), 0.001)
        assertEquals(5.0, ProgressionEngine.calculateDropSetWeight(5.0, 5.0), 0.001)
    }

    @Test
    fun doubleProgression_increasesWeightOnlyWhenAllSetsHitTopWithSolidForm() {
        val bench = ExerciseCatalog.findById("incline_db_bench")!!
        val prev = ExerciseProgress(bench.id, currentWeightLbs = 20.0, targetReps = 5)
        val sets = listOf(
            LoggedSetRecord(bench.id, bench.shortName, SetKind.WORKING, 1, 20.0, 8, false, EffortQuality.SOLID_FORM, 1L),
            LoggedSetRecord(bench.id, bench.shortName, SetKind.WORKING, 2, 20.0, 8, false, EffortQuality.SOLID_FORM, 2L)
        )

        val outcome = ProgressionEngine.evaluateExercise(bench, prev, sets, incrementLbs = 5.0, nowMillis = 10L)
        assertNotNull(outcome.unlocked)
        assertEquals(25.0, outcome.updatedProgress.currentWeightLbs, 0.001)
        assertEquals(bench.minReps, outcome.updatedProgress.targetReps)
        assertTrue(outcome.updatedProgress.justLeveledUp)
    }

    @Test
    fun doubleProgression_doesNotIncreaseIfOneSetBelowTopOrTechnicalFailure() {
        val bench = ExerciseCatalog.findById("incline_db_bench")!!
        val prev = ExerciseProgress(bench.id, currentWeightLbs = 20.0, targetReps = 7)

        // One set short of max reps (7 instead of 8)
        val partialSets = listOf(
            LoggedSetRecord(bench.id, bench.shortName, SetKind.WORKING, 1, 20.0, 8, false, EffortQuality.SOLID_FORM, 1L),
            LoggedSetRecord(bench.id, bench.shortName, SetKind.WORKING, 2, 20.0, 7, false, EffortQuality.SOLID_FORM, 2L)
        )
        val partialOutcome = ProgressionEngine.evaluateExercise(bench, prev, partialSets, 5.0, 10L)
        assertNull(partialOutcome.unlocked)
        assertEquals(20.0, partialOutcome.updatedProgress.currentWeightLbs, 0.001)
        assertFalse(partialOutcome.updatedProgress.justLeveledUp)

        // Both hit 8, but Set 2 marked technical failure
        val failureSets = listOf(
            LoggedSetRecord(bench.id, bench.shortName, SetKind.WORKING, 1, 20.0, 8, false, EffortQuality.SOLID_FORM, 1L),
            LoggedSetRecord(bench.id, bench.shortName, SetKind.WORKING, 2, 20.0, 8, false, EffortQuality.TECH_FAILURE, 2L)
        )
        val failureOutcome = ProgressionEngine.evaluateExercise(bench, prev, failureSets, 5.0, 10L)
        assertNull(failureOutcome.unlocked)
        assertEquals(20.0, failureOutcome.updatedProgress.currentWeightLbs, 0.001)
    }

    @Test
    fun workoutPlanBuilder_includesWarmUpsOnlyForFirstTwoCompoundsAndHandlesToggles() {
        val prefs = UserPreferences(
            nextWorkout = WorkoutType.A,
            includeOptionalFinishers = false,
            dropSetModeEnabled = true,
            weightIncrementLbs = 2.5
        )
        val steps = WorkoutPlanBuilder.buildSessionSteps(WorkoutType.A, emptyMap(), prefs)

        // 4 general warm-up drills
        val warmUpDrills = steps.filterIsInstance<WorkoutStep.GeneralWarmUp>()
        assertEquals(4, warmUpDrills.size)

        // 2 ramp-up sets (bench + row only, NOT split squat)
        val rampUps = steps.filterIsInstance<WorkoutStep.ExerciseSet>().filter { it.setKind == SetKind.WARM_UP }
        assertEquals(listOf("incline_db_bench", "single_arm_db_row"), rampUps.map { it.exercise.id })
        assertTrue(rampUps.all { it.restAfterSeconds == 60 })

        // Finisher excluded
        assertFalse(steps.filterIsInstance<WorkoutStep.ExerciseSet>().any { it.exercise.id == "lateral_raise" })

        // Drop sets inserted immediately after Set 2 on pressing/rowing movements
        val dropSets = steps.filterIsInstance<WorkoutStep.ExerciseSet>().filter { it.setKind == SetKind.DROP_SET }
        assertEquals(listOf("incline_db_bench", "single_arm_db_row"), dropSets.map { it.exercise.id })
        assertEquals(15.0, dropSets.first().targetWeightLbs, 0.001) // 75% of 20 lb = 15 lb
    }
}
