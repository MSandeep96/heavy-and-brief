package com.heavyandbrief.app.ui.workout

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.heavyandbrief.app.ui.components.WeightOverrideSheet
import com.heavyandbrief.app.ui.theme.DropSetCoral
import com.heavyandbrief.app.ui.theme.ObsidianBg
import com.heavyandbrief.app.ui.theme.SlateElevated
import com.heavyandbrief.app.ui.theme.TextPrimary
import com.heavyandbrief.app.ui.theme.TextSecondary
import com.heavyandbrief.app.ui.theme.VoltLime
import com.heavyandbrief.app.ui.theme.WarmUpAmber

@Composable
fun WorkoutScreen(
    viewModel: WorkoutViewModel,
    onExit: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showQuitDialog by remember { mutableStateOf(false) }
    var showWeightSheet by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val activity = context as? Activity

    // Keep screen awake during active workout sessions
    DisposableEffect(activity) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.initializeSessionIfNeeded()
    }

    BackHandler(enabled = state.phase !is PlayerPhase.Completed) {
        showQuitDialog = true
    }

    val statusPadding = WindowInsets.statusBars.asPaddingValues()
    val navPadding = WindowInsets.navigationBars.asPaddingValues()
    val elapsedLabel = "%d:%02d".format(state.elapsedSeconds / 60, state.elapsedSeconds % 60)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(
                top = statusPadding.calculateTopPadding(),
                bottom = navPadding.calculateBottomPadding()
            )
    ) {
        if (state.phase !is PlayerPhase.Completed) {
            // Minimal Distraction-Free Top Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showQuitDialog = true }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close workout", tint = TextSecondary)
                    }
                    Text(
                        text = state.workoutType.label.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = elapsedLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }

                val barColor = when (val p = state.phase) {
                    is PlayerPhase.GeneralWarmUp -> WarmUpAmber
                    is PlayerPhase.Resting -> if (p.isWarmUpTransition) WarmUpAmber else VoltLime
                    is PlayerPhase.ActiveSet -> when (p.step.setKind) {
                        com.heavyandbrief.app.domain.model.SetKind.WARM_UP -> WarmUpAmber
                        com.heavyandbrief.app.domain.model.SetKind.DROP_SET -> DropSetCoral
                        com.heavyandbrief.app.domain.model.SetKind.WORKING -> VoltLime
                    }
                    else -> VoltLime
                }

                LinearProgressIndicator(
                    progress = { state.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = barColor,
                    trackColor = SlateElevated
                )
            }
        }

        AnimatedContent(
            targetState = state.phase,
            contentKey = { phase ->
                when (phase) {
                    is PlayerPhase.Loading -> "loading"
                    is PlayerPhase.GeneralWarmUp -> phase.step.stepKey
                    is PlayerPhase.ActiveSet -> phase.step.stepKey
                    is PlayerPhase.Resting -> "rest_${phase.nextStep.stepKey}"
                    is PlayerPhase.Completed -> "completed"
                }
            },
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "workout_phase_transition",
            modifier = Modifier.weight(1f)
        ) { phase ->
            when (phase) {
                is PlayerPhase.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = VoltLime)
                    }
                }

                is PlayerPhase.GeneralWarmUp -> {
                    GeneralWarmUpContent(
                        phase = phase,
                        onTogglePause = viewModel::toggleWarmUpPause,
                        onSkip = viewModel::skipWarmUpDrill
                    )
                }

                is PlayerPhase.ActiveSet -> {
                    ActiveExerciseSetContent(
                        phase = phase,
                        onSelectReps = viewModel::selectReps,
                        onSelectEffort = viewModel::selectEffort,
                        onEditWeight = { showWeightSheet = true },
                        onCompleteSet = viewModel::completeCurrentSet
                    )
                }

                is PlayerPhase.Resting -> {
                    RestContent(
                        phase = phase,
                        onAdjust = viewModel::adjustRestSeconds,
                        onSkip = viewModel::skipRest
                    )
                }

                is PlayerPhase.Completed -> {
                    SummaryContent(
                        summary = phase.summary,
                        onDone = onExit
                    )
                }
            }
        }
    }

    val activeSet = state.phase as? PlayerPhase.ActiveSet
    if (showWeightSheet && activeSet != null) {
        WeightOverrideSheet(
            exercise = activeSet.step.exercise,
            currentWeightLbs = activeSet.currentWeightLbs,
            incrementLbs = state.weightIncrementLbs,
            onDismiss = { showWeightSheet = false },
            onSave = { newWeight ->
                viewModel.overrideCurrentSetWeight(newWeight)
                showWeightSheet = false
            }
        )
    }

    if (showQuitDialog) {
        AlertDialog(
            onDismissRequest = { showQuitDialog = false },
            containerColor = SlateElevated,
            title = { Text("End workout early?", color = TextPrimary) },
            text = {
                Text(
                    "Progress from this active session won't be saved to your history log.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showQuitDialog = false
                    onExit()
                }) {
                    Text("End Session", color = DropSetCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuitDialog = false }) {
                    Text("Keep Lifting", color = VoltLime)
                }
            }
        )
    }
}
