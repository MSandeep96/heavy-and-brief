package com.heavyandbrief.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.heavyandbrief.app.domain.model.UserPreferences
import com.heavyandbrief.app.domain.model.WorkoutType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "heavy_and_brief_prefs"
)

@Singleton
class UserPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val NEXT_WORKOUT = stringPreferencesKey("next_workout")
        val WEIGHT_INCREMENT_LBS = doublePreferencesKey("weight_increment_lbs")
        val INCLUDE_FINISHERS = booleanPreferencesKey("include_finishers")
        val DROP_SET_MODE = booleanPreferencesKey("drop_set_mode")
        val SOUND_AND_HAPTICS = booleanPreferencesKey("sound_and_haptics")
        val COMPLETED_SESSIONS_COUNT = intPreferencesKey("completed_sessions_count")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val nextCode = prefs[Keys.NEXT_WORKOUT] ?: WorkoutType.A.name
        UserPreferences(
            nextWorkout = runCatching { WorkoutType.valueOf(nextCode) }.getOrDefault(WorkoutType.A),
            weightIncrementLbs = prefs[Keys.WEIGHT_INCREMENT_LBS] ?: 5.0,
            includeOptionalFinishers = prefs[Keys.INCLUDE_FINISHERS] ?: true,
            dropSetModeEnabled = prefs[Keys.DROP_SET_MODE] ?: false,
            soundAndHapticsEnabled = prefs[Keys.SOUND_AND_HAPTICS] ?: true,
            completedSessionsCount = prefs[Keys.COMPLETED_SESSIONS_COUNT] ?: 0
        )
    }

    suspend fun setNextWorkout(workoutType: WorkoutType) {
        context.dataStore.edit { it[Keys.NEXT_WORKOUT] = workoutType.name }
    }

    suspend fun setWeightIncrement(incrementLbs: Double) {
        context.dataStore.edit { it[Keys.WEIGHT_INCREMENT_LBS] = incrementLbs }
    }

    suspend fun setIncludeFinishers(include: Boolean) {
        context.dataStore.edit { it[Keys.INCLUDE_FINISHERS] = include }
    }

    suspend fun setDropSetMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DROP_SET_MODE] = enabled }
    }

    suspend fun setSoundAndHaptics(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_AND_HAPTICS] = enabled }
    }

    suspend fun recordSessionCompleted(completedType: WorkoutType) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NEXT_WORKOUT] = completedType.opposite().name
            val count = prefs[Keys.COMPLETED_SESSIONS_COUNT] ?: 0
            prefs[Keys.COMPLETED_SESSIONS_COUNT] = count + 1
        }
    }

    suspend fun resetAll() {
        context.dataStore.edit { it.clear() }
    }
}
