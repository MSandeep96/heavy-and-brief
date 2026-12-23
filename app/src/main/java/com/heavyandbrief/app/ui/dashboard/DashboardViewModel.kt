package com.heavyandbrief.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heavyandbrief.app.data.local.SessionWithSets
import com.heavyandbrief.app.data.repository.WorkoutRepository
import com.heavyandbrief.app.domain.model.ExerciseCatalog
import com.heavyandbrief.app.domain.model.ExerciseDefinition
import com.heavyandbrief.app.domain.model.ExerciseProgress
import com.heavyandbrief.app.domain.model.UserPreferences
import com.heavyandbrief.app.domain.model.WorkoutType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val preferences: UserPreferences = UserPreferences(),
    val previewWorkout: WorkoutType = WorkoutType.A,
    val progressMap: Map<String, ExerciseProgress> = emptyMap(),
    val exercisesForSelected: List<ExerciseDefinition> = ExerciseCatalog.exercisesFor(WorkoutType.A, true),
    val recentSessions: List<SessionWithSets> = emptyList(),
    val estimatedMinutes: Int = 27
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: WorkoutRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.ensureSeededDefaults()
        }
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.preferencesFlow,
        repository.exerciseProgressMapFlow,
        repository.sessionsHistoryFlow
    ) { prefs, progressMap, sessions ->
        val exercises = ExerciseCatalog.exercisesFor(
            workoutType = prefs.nextWorkout,
            includeFinishers = prefs.includeOptionalFinishers
        )
        val estimated = 22 +
            (if (prefs.includeOptionalFinishers) 4 else 0) +
            (if (prefs.dropSetModeEnabled) 3 else 0)
        DashboardUiState(
            preferences = prefs,
            previewWorkout = prefs.nextWorkout,
            progressMap = progressMap,
            exercisesForSelected = exercises,
            recentSessions = sessions.take(4),
            estimatedMinutes = estimated
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    val allSessions: StateFlow<List<SessionWithSets>> =
        repository.sessionsHistoryFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun switchWorkout(workoutType: WorkoutType) {
        viewModelScope.launch { repository.setNextWorkout(workoutType) }
    }

    fun toggleFinishers(enabled: Boolean) {
        viewModelScope.launch { repository.setIncludeFinishers(enabled) }
    }

    fun toggleDropSetMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDropSetMode(enabled) }
    }

    fun setWeightIncrement(incrementLbs: Double) {
        viewModelScope.launch { repository.setWeightIncrement(incrementLbs) }
    }

    fun toggleSoundAndHaptics(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundAndHaptics(enabled) }
    }

    fun overrideWeight(exerciseId: String, newWeightLbs: Double) {
        viewModelScope.launch { repository.overrideExerciseWeight(exerciseId, newWeightLbs) }
    }

    fun resetAllData() {
        viewModelScope.launch { repository.resetAllData() }
    }
}
