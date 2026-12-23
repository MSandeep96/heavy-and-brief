package com.heavyandbrief.app.ui.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heavyandbrief.app.audio.WorkoutCuePlayer
import com.heavyandbrief.app.data.repository.WorkoutRepository
import com.heavyandbrief.app.domain.engine.WorkoutPlanBuilder
import com.heavyandbrief.app.domain.model.EffortQuality
import com.heavyandbrief.app.domain.model.LoggedSetRecord
import com.heavyandbrief.app.domain.model.SetKind
import com.heavyandbrief.app.domain.model.WorkoutStep
import com.heavyandbrief.app.domain.model.WorkoutSummary
import com.heavyandbrief.app.domain.model.WorkoutType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface PlayerPhase {
    data object Loading : PlayerPhase
    data class GeneralWarmUp(
        val step: WorkoutStep.GeneralWarmUp,
        val remainingSeconds: Int,
        val isPaused: Boolean
    ) : PlayerPhase

    data class ActiveSet(
        val step: WorkoutStep.ExerciseSet,
        val currentWeightLbs: Double,
        val selectedReps: Int,
        val effortQuality: EffortQuality
    ) : PlayerPhase

    data class Resting(
        val remainingSeconds: Int,
        val totalSeconds: Int,
        val isWarmUpTransition: Boolean,
        val nextStep: WorkoutStep
    ) : PlayerPhase

    data class Completed(val summary: WorkoutSummary) : PlayerPhase
}

data class WorkoutPlayerUiState(
    val workoutType: WorkoutType = WorkoutType.A,
    val steps: List<WorkoutStep> = emptyList(),
    val currentStepIndex: Int = 0,
    val elapsedSeconds: Int = 0,
    val weightIncrementLbs: Double = 5.0,
    val soundAndHapticsEnabled: Boolean = true,
    val phase: PlayerPhase = PlayerPhase.Loading
) {
    val progressFraction: Float
        get() = if (steps.isEmpty()) 0f else (currentStepIndex.toFloat() / steps.size.toFloat()).coerceIn(0f, 1f)
}

@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val repository: WorkoutRepository,
    private val cuePlayer: WorkoutCuePlayer
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkoutPlayerUiState())
    val uiState: StateFlow<WorkoutPlayerUiState> = _uiState.asStateFlow()

    private val loggedSets = mutableListOf<LoggedSetRecord>()
    private var startedAtMillis: Long = 0L
    private var elapsedJob: Job? = null
    private var countdownJob: Job? = null
    private var sessionInitialized = false

    fun initializeSessionIfNeeded() {
        if (sessionInitialized) return
        sessionInitialized = true
        viewModelScope.launch {
            repository.ensureSeededDefaults()
            val prefs = repository.preferencesFlow.first()
            val progressMap = repository.exerciseProgressMapFlow.first()
            val steps = WorkoutPlanBuilder.buildSessionSteps(
                workoutType = prefs.nextWorkout,
                progressMap = progressMap,
                prefs = prefs,
                includeGeneralWarmUp = true
            )
            startedAtMillis = System.currentTimeMillis()
            loggedSets.clear()

            _uiState.value = WorkoutPlayerUiState(
                workoutType = prefs.nextWorkout,
                steps = steps,
                currentStepIndex = 0,
                elapsedSeconds = 0,
                weightIncrementLbs = prefs.weightIncrementLbs,
                soundAndHapticsEnabled = prefs.soundAndHapticsEnabled,
                phase = PlayerPhase.Loading
            )

            startElapsedTimer()
            if (steps.isNotEmpty()) {
                enterStep(0)
            }
        }
    }

    private fun startElapsedTimer() {
        elapsedJob?.cancel()
        elapsedJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    if (state.phase is PlayerPhase.Completed) state
                    else state.copy(elapsedSeconds = state.elapsedSeconds + 1)
                }
            }
        }
    }

    private fun enterStep(index: Int) {
        countdownJob?.cancel()
        val steps = _uiState.value.steps
        if (index >= steps.size) {
            finishSession()
            return
        }

        val step = steps[index]
        when (step) {
            is WorkoutStep.GeneralWarmUp -> {
                _uiState.update {
                    it.copy(
                        currentStepIndex = index,
                        phase = PlayerPhase.GeneralWarmUp(
                            step = step,
                            remainingSeconds = step.drill.durationSeconds,
                            isPaused = false
                        )
                    )
                }
                startWarmUpCountdown()
            }

            is WorkoutStep.ExerciseSet -> {
                val defaultReps = if (step.setKind == SetKind.DROP_SET) {
                    step.targetMinReps
                } else {
                    step.targetMinReps
                }
                _uiState.update {
                    it.copy(
                        currentStepIndex = index,
                        phase = PlayerPhase.ActiveSet(
                            step = step,
                            currentWeightLbs = step.targetWeightLbs,
                            selectedReps = defaultReps,
                            effortQuality = if (step.setKind == SetKind.DROP_SET) {
                                EffortQuality.TECH_FAILURE
                            } else {
                                EffortQuality.SOLID_FORM
                            }
                        )
                    )
                }
            }
        }
    }

    private fun startWarmUpCountdown() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _uiState.value
                val phase = current.phase as? PlayerPhase.GeneralWarmUp ?: break
                if (phase.isPaused) continue

                val nextRemaining = phase.remainingSeconds - 1
                when {
                    nextRemaining in 1..3 -> {
                        cuePlayer.playWarningTick(current.soundAndHapticsEnabled)
                        _uiState.update {
                            it.copy(phase = phase.copy(remainingSeconds = nextRemaining))
                        }
                    }

                    nextRemaining <= 0 -> {
                        cuePlayer.playCompletionChime(current.soundAndHapticsEnabled)
                        enterStep(current.currentStepIndex + 1)
                        break
                    }

                    else -> {
                        _uiState.update {
                            it.copy(phase = phase.copy(remainingSeconds = nextRemaining))
                        }
                    }
                }
            }
        }
    }

    fun toggleWarmUpPause() {
        val phase = _uiState.value.phase as? PlayerPhase.GeneralWarmUp ?: return
        _uiState.update {
            it.copy(phase = phase.copy(isPaused = !phase.isPaused))
        }
    }

    fun skipWarmUpDrill() {
        countdownJob?.cancel()
        cuePlayer.playSetLoggedHaptic(_uiState.value.soundAndHapticsEnabled)
        enterStep(_uiState.value.currentStepIndex + 1)
    }

    fun selectReps(reps: Int) {
        val phase = _uiState.value.phase as? PlayerPhase.ActiveSet ?: return
        _uiState.update {
            it.copy(phase = phase.copy(selectedReps = reps.coerceAtLeast(1)))
        }
    }

    fun selectEffort(effort: EffortQuality) {
        val phase = _uiState.value.phase as? PlayerPhase.ActiveSet ?: return
        _uiState.update {
            it.copy(phase = phase.copy(effortQuality = effort))
        }
    }

    fun overrideCurrentSetWeight(newWeightLbs: Double) {
        val phase = _uiState.value.phase as? PlayerPhase.ActiveSet ?: return
        _uiState.update {
            it.copy(phase = phase.copy(currentWeightLbs = newWeightLbs))
        }
        // Keep subsequent working sets of the same exercise aligned with the user's override
        val exId = phase.step.exercise.id
        if (phase.step.setKind == SetKind.WORKING) {
            _uiState.update { state ->
                val updatedSteps = state.steps.mapIndexed { idx, s ->
                    if (idx > state.currentStepIndex && s is WorkoutStep.ExerciseSet && s.exercise.id == exId && s.setKind == SetKind.WORKING) {
                        s.copy(targetWeightLbs = newWeightLbs)
                    } else s
                }
                state.copy(steps = updatedSteps)
            }
            viewModelScope.launch {
                repository.overrideExerciseWeight(exId, newWeightLbs)
            }
        }
    }

    fun completeCurrentSet() {
        val current = _uiState.value
        val phase = current.phase as? PlayerPhase.ActiveSet ?: return
        val step = phase.step

        cuePlayer.playSetLoggedHaptic(current.soundAndHapticsEnabled)

        loggedSets += LoggedSetRecord(
            exerciseId = step.exercise.id,
            exerciseName = step.exercise.shortName,
            setKind = step.setKind,
            setNumber = step.setNumber,
            weightLbs = phase.currentWeightLbs,
            reps = phase.selectedReps,
            perSide = step.exercise.perSide,
            effortQuality = phase.effortQuality,
            timestampMillis = System.currentTimeMillis()
        )

        val nextIndex = current.currentStepIndex + 1
        if (nextIndex >= current.steps.size) {
            finishSession()
            return
        }

        val nextStep = current.steps[nextIndex]
        if (step.triggerDropSetImmediately || step.restAfterSeconds <= 0) {
            enterStep(nextIndex)
            return
        }

        val restTotal = step.restAfterSeconds
        val isWarmUpTransition = step.setKind == SetKind.WARM_UP
        _uiState.update {
            it.copy(
                phase = PlayerPhase.Resting(
                    remainingSeconds = restTotal,
                    totalSeconds = restTotal,
                    isWarmUpTransition = isWarmUpTransition,
                    nextStep = nextStep
                )
            )
        }
        startRestCountdown(nextIndex)
    }

    private fun startRestCountdown(nextIndex: Int) {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _uiState.value
                val phase = current.phase as? PlayerPhase.Resting ?: break
                val nextRemaining = phase.remainingSeconds - 1
                when {
                    nextRemaining in 1..3 -> {
                        cuePlayer.playWarningTick(current.soundAndHapticsEnabled)
                        _uiState.update {
                            it.copy(phase = phase.copy(remainingSeconds = nextRemaining))
                        }
                    }

                    nextRemaining <= 0 -> {
                        cuePlayer.playCompletionChime(current.soundAndHapticsEnabled)
                        enterStep(nextIndex)
                        break
                    }

                    else -> {
                        _uiState.update {
                            it.copy(phase = phase.copy(remainingSeconds = nextRemaining))
                        }
                    }
                }
            }
        }
    }

    fun adjustRestSeconds(delta: Int) {
        val phase = _uiState.value.phase as? PlayerPhase.Resting ?: return
        val newRemaining = (phase.remainingSeconds + delta).coerceIn(5, 600)
        val newTotal = maxOf(phase.totalSeconds, newRemaining)
        _uiState.update {
            it.copy(phase = phase.copy(remainingSeconds = newRemaining, totalSeconds = newTotal))
        }
    }

    fun skipRest() {
        countdownJob?.cancel()
        cuePlayer.playSetLoggedHaptic(_uiState.value.soundAndHapticsEnabled)
        enterStep(_uiState.value.currentStepIndex + 1)
    }

    private fun finishSession() {
        elapsedJob?.cancel()
        countdownJob?.cancel()
        val current = _uiState.value
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            val summary = repository.completeAndSaveSession(
                workoutType = current.workoutType,
                startedAtMillis = startedAtMillis,
                completedAtMillis = now,
                elapsedSeconds = current.elapsedSeconds.coerceAtLeast(1),
                loggedSets = loggedSets.toList()
            )
            cuePlayer.playCompletionChime(current.soundAndHapticsEnabled)
            _uiState.update {
                it.copy(phase = PlayerPhase.Completed(summary))
            }
        }
    }

    override fun onCleared() {
        elapsedJob?.cancel()
        countdownJob?.cancel()
        super.onCleared()
    }
}
