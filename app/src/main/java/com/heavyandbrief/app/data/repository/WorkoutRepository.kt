package com.heavyandbrief.app.data.repository

import com.heavyandbrief.app.data.local.CompletedSetEntity
import com.heavyandbrief.app.data.local.ExerciseProgressEntity
import com.heavyandbrief.app.data.local.SessionWithSets
import com.heavyandbrief.app.data.local.UserPreferencesDataStore
import com.heavyandbrief.app.data.local.WorkoutDao
import com.heavyandbrief.app.data.local.WorkoutSessionEntity
import com.heavyandbrief.app.domain.engine.ProgressionEngine
import com.heavyandbrief.app.domain.model.ExerciseCatalog
import com.heavyandbrief.app.domain.model.ExerciseProgress
import com.heavyandbrief.app.domain.model.LoggedSetRecord
import com.heavyandbrief.app.domain.model.SetKind
import com.heavyandbrief.app.domain.model.UnlockedProgression
import com.heavyandbrief.app.domain.model.UserPreferences
import com.heavyandbrief.app.domain.model.WorkoutSummary
import com.heavyandbrief.app.domain.model.WorkoutType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkoutRepository @Inject constructor(
    private val dao: WorkoutDao,
    private val prefsDataStore: UserPreferencesDataStore
) {
    val preferencesFlow: Flow<UserPreferences> = prefsDataStore.preferencesFlow

    val sessionsHistoryFlow: Flow<List<SessionWithSets>> = dao.observeSessionsWithSets()

    val exerciseProgressMapFlow: Flow<Map<String, ExerciseProgress>> =
        dao.observeAllProgress().map { entities ->
            val stored = entities.associateBy { it.exerciseId }
            ExerciseCatalog.allExercises.associate { def ->
                val entity = stored[def.id]
                def.id to if (entity != null) {
                    ExerciseProgress(
                        exerciseId = entity.exerciseId,
                        currentWeightLbs = entity.currentWeightLbs,
                        targetReps = entity.targetReps,
                        justLeveledUp = entity.justLeveledUp,
                        lastCompletedAtMillis = entity.lastCompletedAtMillis
                    )
                } else {
                    ExerciseProgress(
                        exerciseId = def.id,
                        currentWeightLbs = def.defaultWorkingWeightLbs,
                        targetReps = def.minReps,
                        justLeveledUp = false,
                        lastCompletedAtMillis = null
                    )
                }
            }
        }

    suspend fun ensureSeededDefaults() {
        val existing = dao.getAllProgress().associateBy { it.exerciseId }
        val missing = ExerciseCatalog.allExercises
            .filter { it.id !in existing }
            .map { def ->
                ExerciseProgressEntity(
                    exerciseId = def.id,
                    currentWeightLbs = def.defaultWorkingWeightLbs,
                    targetReps = def.minReps,
                    justLeveledUp = false,
                    lastCompletedAtMillis = null
                )
            }
        if (missing.isNotEmpty()) {
            dao.upsertAllProgress(missing)
        }
    }

    suspend fun overrideExerciseWeight(exerciseId: String, newWeightLbs: Double) {
        val def = ExerciseCatalog.findById(exerciseId) ?: return
        val existing = dao.getProgress(exerciseId)
        val clamped = if (def.supportsBodyweight) {
            newWeightLbs.coerceAtLeast(0.0)
        } else {
            newWeightLbs.coerceAtLeast(ProgressionEngine.MIN_DUMBBELL_LBS)
        }
        dao.upsertProgress(
            ExerciseProgressEntity(
                exerciseId = exerciseId,
                currentWeightLbs = clamped,
                targetReps = existing?.targetReps ?: def.minReps,
                justLeveledUp = false,
                lastCompletedAtMillis = existing?.lastCompletedAtMillis
            )
        )
    }

    suspend fun setNextWorkout(workoutType: WorkoutType) =
        prefsDataStore.setNextWorkout(workoutType)

    suspend fun setWeightIncrement(incrementLbs: Double) =
        prefsDataStore.setWeightIncrement(incrementLbs)

    suspend fun setIncludeFinishers(include: Boolean) =
        prefsDataStore.setIncludeFinishers(include)

    suspend fun setDropSetMode(enabled: Boolean) =
        prefsDataStore.setDropSetMode(enabled)

    suspend fun setSoundAndHaptics(enabled: Boolean) =
        prefsDataStore.setSoundAndHaptics(enabled)

    suspend fun resetAllData() {
        dao.clearSessions()
        dao.clearProgress()
        prefsDataStore.resetAll()
        ensureSeededDefaults()
    }

    /**
     * Persists a completed session, evaluates double progression for every performed exercise,
     * flips Workout A/B alternation in DataStore, and returns the summary for display.
     */
    suspend fun completeAndSaveSession(
        workoutType: WorkoutType,
        startedAtMillis: Long,
        completedAtMillis: Long,
        elapsedSeconds: Int,
        loggedSets: List<LoggedSetRecord>
    ): WorkoutSummary {
        ensureSeededDefaults()
        val prefs = prefsDataStore.preferencesFlow.first()
        val progressMap = exerciseProgressMapFlow.first()

        val performedExerciseIds = loggedSets
            .filter { it.setKind == SetKind.WORKING }
            .map { it.exerciseId }
            .distinct()

        val unlocked = mutableListOf<UnlockedProgression>()
        val progressUpdates = mutableListOf<ExerciseProgressEntity>()

        performedExerciseIds.forEach { exId ->
            val def = ExerciseCatalog.findById(exId) ?: return@forEach
            val prev = progressMap[exId] ?: ExerciseProgress(
                exerciseId = exId,
                currentWeightLbs = def.defaultWorkingWeightLbs,
                targetReps = def.minReps
            )
            val outcome = ProgressionEngine.evaluateExercise(
                exercise = def,
                previous = prev,
                loggedSets = loggedSets,
                incrementLbs = prefs.weightIncrementLbs,
                nowMillis = completedAtMillis
            )
            progressUpdates += ExerciseProgressEntity(
                exerciseId = outcome.updatedProgress.exerciseId,
                currentWeightLbs = outcome.updatedProgress.currentWeightLbs,
                targetReps = outcome.updatedProgress.targetReps,
                justLeveledUp = outcome.updatedProgress.justLeveledUp,
                lastCompletedAtMillis = outcome.updatedProgress.lastCompletedAtMillis
            )
            if (outcome.unlocked != null) {
                unlocked += outcome.unlocked
            }
        }

        if (progressUpdates.isNotEmpty()) {
            dao.upsertAllProgress(progressUpdates)
        }

        val totalVolume = loggedSets.sumOf { it.totalVolumeLbs }
        val workingCount = loggedSets.count { it.setKind == SetKind.WORKING }
        val dropCount = loggedSets.count { it.setKind == SetKind.DROP_SET }
        val unlockedText = unlocked.joinToString(", ") {
            "${it.exerciseName} → ${ProgressionEngine.formatWeight(it.newWeightLbs)}"
        }

        val sessionId = dao.insertSession(
            WorkoutSessionEntity(
                workoutType = workoutType.name,
                startedAtMillis = startedAtMillis,
                completedAtMillis = completedAtMillis,
                elapsedSeconds = elapsedSeconds,
                totalVolumeLbs = totalVolume,
                workingSetsCount = workingCount,
                dropSetsCount = dropCount,
                unlockedSummary = unlockedText
            )
        )

        dao.insertSets(
            loggedSets.map { record ->
                CompletedSetEntity(
                    sessionId = sessionId,
                    exerciseId = record.exerciseId,
                    exerciseName = record.exerciseName,
                    setKind = record.setKind.name,
                    setNumber = record.setNumber,
                    weightLbs = record.weightLbs,
                    reps = record.reps,
                    perSide = record.perSide,
                    effortQuality = record.effortQuality.name,
                    timestampMillis = record.timestampMillis
                )
            }
        )

        prefsDataStore.recordSessionCompleted(workoutType)

        val muscles = performedExerciseIds
            .mapNotNull { ExerciseCatalog.findById(it)?.musclesWorked }
            .flatMap { it.split(",") }
            .map { it.trim().replaceFirstChar { ch -> ch.uppercase() } }
            .distinct()

        return WorkoutSummary(
            sessionId = sessionId,
            workoutType = workoutType,
            elapsedSeconds = elapsedSeconds,
            totalVolumeLbs = totalVolume,
            totalWorkingSets = workingCount,
            totalDropSets = dropCount,
            musclesWorked = muscles,
            unlockedProgressions = unlocked
        )
    }
}
