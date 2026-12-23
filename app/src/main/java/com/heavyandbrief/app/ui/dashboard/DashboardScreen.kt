package com.heavyandbrief.app.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.heavyandbrief.app.data.local.SessionWithSets
import com.heavyandbrief.app.domain.engine.ProgressionEngine
import com.heavyandbrief.app.domain.model.ExerciseDefinition
import com.heavyandbrief.app.domain.model.ExerciseProgress
import com.heavyandbrief.app.domain.model.WorkoutType
import com.heavyandbrief.app.ui.components.WeightOverrideSheet
import com.heavyandbrief.app.ui.history.SettingsSheet
import com.heavyandbrief.app.ui.theme.DropSetCoral
import com.heavyandbrief.app.ui.theme.DropSetCoralDim
import com.heavyandbrief.app.ui.theme.LevelUpEmerald
import com.heavyandbrief.app.ui.theme.LevelUpEmeraldDim
import com.heavyandbrief.app.ui.theme.ObsidianBg
import com.heavyandbrief.app.ui.theme.SlateBorder
import com.heavyandbrief.app.ui.theme.SlateElevated
import com.heavyandbrief.app.ui.theme.SlateSurface
import com.heavyandbrief.app.ui.theme.TextPrimary
import com.heavyandbrief.app.ui.theme.TextSecondary
import com.heavyandbrief.app.ui.theme.TextTertiary
import com.heavyandbrief.app.ui.theme.VoltLime
import com.heavyandbrief.app.ui.theme.VoltLimeDim
import com.heavyandbrief.app.ui.theme.VoltLimeOn
import com.heavyandbrief.app.ui.theme.WarmUpAmber
import com.heavyandbrief.app.ui.theme.WarmUpAmberDim
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onStartWorkout: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var editingExercise by remember { mutableStateOf<ExerciseDefinition?>(null) }
    var showSettings by remember { mutableStateOf(false) }

    val statusPadding = WindowInsets.statusBars.asPaddingValues()
    val navPadding = WindowInsets.navigationBars.asPaddingValues()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = statusPadding.calculateTopPadding() + 12.dp,
                bottom = navPadding.calculateBottomPadding() + 104.dp,
                start = 20.dp,
                end = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(VoltLime)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "HEAVY & BRIEF",
                                style = MaterialTheme.typography.labelMedium,
                                color = VoltLime
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Home Strength",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onOpenHistory,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SlateSurface)
                                .border(1.dp, SlateBorder, CircleShape)
                        ) {
                            Icon(Icons.Rounded.History, contentDescription = "History", tint = TextPrimary)
                        }
                        IconButton(
                            onClick = { showSettings = true },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SlateSurface)
                                .border(1.dp, SlateBorder, CircleShape)
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = TextPrimary)
                        }
                    }
                }
            }

            // Next Scheduled Workout Hero Card
            item {
                HeroWorkoutCard(
                    selected = state.preferences.nextWorkout,
                    estimatedMinutes = state.estimatedMinutes,
                    exerciseCount = state.exercisesForSelected.size,
                    completedCount = state.preferences.completedSessionsCount,
                    onSelectWorkout = viewModel::switchWorkout
                )
            }

            // Session Modifiers (Finishers & Drop-Set Mode)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModifierToggleCard(
                        title = "Finishers",
                        subtitle = if (state.preferences.nextWorkout == WorkoutType.A) "Lateral Raise" else "Hammer Curl",
                        icon = Icons.Rounded.AutoAwesome,
                        checked = state.preferences.includeOptionalFinishers,
                        accent = VoltLime,
                        onCheckedChange = viewModel::toggleFinishers,
                        modifier = Modifier.weight(1f)
                    )
                    ModifierToggleCard(
                        title = "Drop Sets",
                        subtitle = "Size/Bulk -25%",
                        icon = Icons.Rounded.Bolt,
                        checked = state.preferences.dropSetModeEnabled,
                        accent = DropSetCoral,
                        onCheckedChange = viewModel::toggleDropSetMode,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Section Title: Working Weights
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${state.preferences.nextWorkout.label} Plan",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Tap weight to adjust",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextTertiary
                    )
                }
            }

            // Guided Warm-Up Preview Banner
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(WarmUpAmberDim.copy(alpha = 0.72f))
                        .border(1.dp, WarmUpAmber.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(WarmUpAmber.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = WarmUpAmber,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GUIDED WARM-UP INCLUDED",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmUpAmber
                        )
                        Text(
                            text = "4 × 30s mobility drills + auto 50% ramp-up sets",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            // Exercises List
            items(state.exercisesForSelected, key = { it.id }) { exercise ->
                val progress = state.progressMap[exercise.id]
                    ?: ExerciseProgress(exercise.id, exercise.defaultWorkingWeightLbs, exercise.minReps)
                ExercisePlanCard(
                    exercise = exercise,
                    progress = progress,
                    incrementLbs = state.preferences.weightIncrementLbs,
                    dropSetEnabled = state.preferences.dropSetModeEnabled && exercise.supportsDropSet,
                    onEditWeight = { editingExercise = exercise }
                )
            }

            // Recent History Preview
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Sessions",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    if (state.recentSessions.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenHistory)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("View All", style = MaterialTheme.typography.labelLarge, color = VoltLime)
                            Icon(Icons.Rounded.ChevronRight, null, tint = VoltLime, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            if (state.recentSessions.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(SlateSurface)
                            .border(1.dp, SlateBorder, RoundedCornerShape(18.dp))
                            .padding(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.FitnessCenter,
                                contentDescription = null,
                                tint = TextTertiary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Ready for Session #1",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Beginner starting weights calibrated. Complete both working sets at top reps to auto-level up.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            } else {
                items(state.recentSessions, key = { it.session.id }) { item ->
                    RecentSessionCard(item, onClick = onOpenHistory)
                }
            }
        }

        // Bottom-anchored prominent Start Workout CTA with subtle obsidian fade
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.94f), ObsidianBg)
                    )
                )
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 20.dp,
                    bottom = navPadding.calculateBottomPadding() + 16.dp
                )
        ) {
            Button(
                onClick = onStartWorkout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = VoltLimeOn
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "START ${state.preferences.nextWorkout.label.uppercase()}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                )
            }
        }
    }

    editingExercise?.let { exercise ->
        val current = state.progressMap[exercise.id]?.currentWeightLbs ?: exercise.defaultWorkingWeightLbs
        WeightOverrideSheet(
            exercise = exercise,
            currentWeightLbs = current,
            incrementLbs = state.preferences.weightIncrementLbs,
            onDismiss = { editingExercise = null },
            onSave = { newWeight ->
                viewModel.overrideWeight(exercise.id, newWeight)
                editingExercise = null
            }
        )
    }

    if (showSettings) {
        SettingsSheet(
            prefs = state.preferences,
            onDismiss = { showSettings = false },
            onIncrementChange = viewModel::setWeightIncrement,
            onSoundHapticsChange = viewModel::toggleSoundAndHaptics,
            onResetAll = {
                viewModel.resetAllData()
                showSettings = false
            }
        )
    }
}

@Composable
private fun HeroWorkoutCard(
    selected: WorkoutType,
    estimatedMinutes: Int,
    exerciseCount: Int,
    completedCount: Int,
    onSelectWorkout: (WorkoutType) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1D2418), SlateSurface, SlateSurface)
                )
            )
            .border(1.dp, VoltLime.copy(alpha = 0.28f), RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "NEXT SCHEDULED • 3×/WK",
                style = MaterialTheme.typography.labelSmall,
                color = VoltLime
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(SlateElevated)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$completedCount logged",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = selected.label,
            style = MaterialTheme.typography.displayMedium,
            color = TextPrimary
        )
        Text(
            text = selected.subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )

        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            InfoPill("~$estimatedMinutes min")
            InfoPill("$exerciseCount exercises")
            InfoPill("4 min warm-up")
        }

        Spacer(Modifier.height(16.dp))

        // Workout A / B Manual Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ObsidianBg)
                .border(1.dp, SlateBorder, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            WorkoutType.entries.forEach { type ->
                val isSelected = type == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) VoltLimeDim else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) VoltLime.copy(alpha = 0.7f) else Color.Transparent,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectWorkout(type) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = type.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) VoltLime else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(SlateElevated)
            .border(1.dp, SlateBorder, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
    }
}

@Composable
private fun ModifierToggleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (checked) SlateElevated else SlateSurface)
            .border(
                1.dp,
                if (checked) accent.copy(alpha = 0.45f) else SlateBorder,
                RoundedCornerShape(18.dp)
            )
            .clickable { onCheckedChange(!checked) }
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) accent else TextTertiary,
                modifier = Modifier.size(20.dp)
            )
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ObsidianBg,
                    checkedTrackColor = accent,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = ObsidianBg,
                    uncheckedBorderColor = SlateBorder
                )
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
}

@Composable
private fun ExercisePlanCard(
    exercise: ExerciseDefinition,
    progress: ExerciseProgress,
    incrementLbs: Double,
    dropSetEnabled: Boolean,
    onEditWeight: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SlateSurface)
            .border(
                width = 1.dp,
                color = if (progress.justLeveledUp) LevelUpEmerald.copy(alpha = 0.55f) else SlateBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .padding(16.dp)
    ) {
        if (progress.justLeveledUp) {
            Row(
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(LevelUpEmeraldDim)
                    .border(1.dp, LevelUpEmerald.copy(alpha = 0.5f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Rounded.TrendingUp, null, tint = LevelUpEmerald, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "LEVEL UP: WEIGHT INCREASED",
                    style = MaterialTheme.typography.labelSmall,
                    color = LevelUpEmerald
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${exercise.orderIndex}. ${exercise.name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = exercise.musclesWorked,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${exercise.workingSets}×${exercise.repRangeLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = VoltLime
                    )
                    Text(
                        text = "• Rest ${exercise.restSeconds}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary
                    )
                    if (exercise.isOptionalFinisher) {
                        Text(
                            text = "• Finisher",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmUpAmber
                        )
                    }
                }
            }

            Spacer(Modifier.width(12.dp))

            // Tappable Weight Override Pill
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianBg)
                    .border(1.dp, SlateBorder, RoundedCornerShape(14.dp))
                    .clickable(onClick = onEditWeight)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = ProgressionEngine.formatWeight(progress.currentWeightLbs, exercise.supportsBodyweight),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = VoltLime
                )
                Text(
                    text = if (progress.currentWeightLbs <= 0.0 && exercise.supportsBodyweight) "bodyweight" else "per hand",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary
                )
            }
        }

        if (exercise.hasWarmUpSet || dropSetEnabled) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (exercise.hasWarmUpSet) {
                    val wu = ProgressionEngine.calculateWarmUpWeight(
                        progress.currentWeightLbs,
                        incrementLbs,
                        exercise.supportsBodyweight
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(WarmUpAmberDim)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Warm-Up: ${ProgressionEngine.formatWeight(wu, exercise.supportsBodyweight)} × 6–8",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmUpAmber
                        )
                    }
                }
                if (dropSetEnabled) {
                    val ds = ProgressionEngine.calculateDropSetWeight(
                        progress.currentWeightLbs,
                        incrementLbs,
                        exercise.supportsBodyweight
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(DropSetCoralDim)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Drop Set: ${ProgressionEngine.formatWeight(ds, exercise.supportsBodyweight)} to fail",
                            style = MaterialTheme.typography.labelSmall,
                            color = DropSetCoral
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentSessionCard(item: SessionWithSets, onClick: () -> Unit) {
    val dateStr = remember(item.session.completedAtMillis) {
        SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault())
            .format(Date(item.session.completedAtMillis))
    }
    val durationMin = (item.session.elapsedSeconds / 60).coerceAtLeast(1)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SlateSurface)
            .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(VoltLimeDim),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.session.workoutType,
                style = MaterialTheme.typography.titleLarge,
                color = VoltLime
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Workout ${item.session.workoutType}",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = "$dateStr • ${durationMin}m",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            if (item.session.unlockedSummary.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "↑ ${item.session.unlockedSummary}",
                    style = MaterialTheme.typography.labelSmall,
                    color = LevelUpEmerald
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${item.session.totalVolumeLbs.toInt()}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = TextPrimary
            )
            Text("lbs vol", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
        }
        Spacer(Modifier.width(6.dp))
        Icon(Icons.Rounded.ArrowOutward, null, tint = TextTertiary, modifier = Modifier.size(16.dp))
    }
}
