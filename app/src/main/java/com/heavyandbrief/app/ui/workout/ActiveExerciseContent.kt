package com.heavyandbrief.app.ui.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.heavyandbrief.app.domain.engine.ProgressionEngine
import com.heavyandbrief.app.domain.model.EffortQuality
import com.heavyandbrief.app.domain.model.SetKind
import com.heavyandbrief.app.ui.components.ExerciseAnimationCard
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
import com.heavyandbrief.app.ui.theme.WarmUpAmberOn

@Composable
fun GeneralWarmUpContent(
    phase: PlayerPhase.GeneralWarmUp,
    onTogglePause: () -> Unit,
    onSkip: () -> Unit
) {
    val drill = phase.step.drill

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Warm-up badge & countdown pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(WarmUpAmberDim)
                        .border(1.dp, WarmUpAmber.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "WARM-UP • DRILL ${phase.step.drillIndex} OF ${phase.step.totalDrills}",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmUpAmber
                    )
                }
                Text(
                    text = "0:%02d".format(phase.remainingSeconds.coerceAtLeast(0)),
                    style = MaterialTheme.typography.displayMedium,
                    color = WarmUpAmber
                )
            }

            Column {
                Text(
                    text = drill.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = drill.purpose,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            // Looping form animation demo
            ExerciseAnimationCard(
                animationId = drill.animationId,
                accentColor = WarmUpAmber,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            )

            // Concise Form Cues Card
            FormCuesCard(cues = drill.cues, accent = WarmUpAmber)

            Spacer(Modifier.height(8.dp))
        }

        // Bottom controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onTogglePause,
                modifier = Modifier
                    .weight(1f)
                    .height(58.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SlateElevated,
                    contentColor = TextPrimary
                )
            ) {
                Icon(
                    if (phase.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = null
                )
                Spacer(Modifier.width(6.dp))
                Text(if (phase.isPaused) "Resume" else "Pause", style = MaterialTheme.typography.labelLarge)
            }
            Button(
                onClick = onSkip,
                modifier = Modifier
                    .weight(1.3f)
                    .height(58.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WarmUpAmber,
                    contentColor = WarmUpAmberOn
                )
            ) {
                Text("Next Drill", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Rounded.SkipNext, contentDescription = null)
            }
        }
    }
}

@Composable
fun ActiveExerciseSetContent(
    phase: PlayerPhase.ActiveSet,
    onSelectReps: (Int) -> Unit,
    onSelectEffort: (EffortQuality) -> Unit,
    onEditWeight: () -> Unit,
    onCompleteSet: () -> Unit
) {
    val step = phase.step
    val exercise = step.exercise

    val (badgeText, accentColor, accentDim, onAccent) = when (step.setKind) {
        SetKind.WARM_UP -> Quad(
            "WARM-UP RAMP • 50% LOAD",
            WarmUpAmber,
            WarmUpAmberDim,
            WarmUpAmberOn
        )
        SetKind.DROP_SET -> Quad(
            "DROP SET • -25% TO FAILURE",
            DropSetCoral,
            DropSetCoralDim,
            ObsidianBg
        )
        SetKind.WORKING -> Quad(
            "SET ${step.setNumber} OF ${step.totalSetsOfKind} • HEAVY",
            VoltLime,
            VoltLimeDim,
            VoltLimeOn
        )
    }

    val chipRange = rememberRepChoices(step.targetMinReps, step.targetMaxReps, step.setKind)

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Badge row + Level Up indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accentDim)
                        .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor
                    )
                }

                if (step.justLeveledUp && step.setKind == SetKind.WORKING) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(LevelUpEmeraldDim)
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.TrendingUp, null, tint = LevelUpEmerald, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("LEVEL UP", style = MaterialTheme.typography.labelSmall, color = LevelUpEmerald)
                    }
                }
            }

            // Exercise Title + Weight Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "${exercise.angleOrSetup} • Target ${step.targetMinReps}–${step.targetMaxReps}${if (exercise.perSide) "/side" else ""}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(SlateSurface)
                        .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .clickable(onClick = onEditWeight)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = ProgressionEngine.formatWeight(phase.currentWeightLbs, exercise.supportsBodyweight),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = accentColor
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit weight", tint = TextTertiary, modifier = Modifier.size(14.dp))
                    }
                    Text(
                        text = if (phase.currentWeightLbs <= 0.0 && exercise.supportsBodyweight) "bodyweight" else "per hand",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary
                    )
                }
            }

            // Looping Canvas Exercise Demonstration
            ExerciseAnimationCard(
                animationId = exercise.animationId,
                accentColor = accentColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(238.dp)
            )

            // Concise Form Cues
            FormCuesCard(cues = exercise.formCues, accent = accentColor)

            // Completed Reps Tap Chips
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SlateSurface)
                    .border(1.dp, SlateBorder, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "REPS COMPLETED${if (exercise.perSide) " (PER SIDE)" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(SlateElevated)
                                .clickable { onSelectReps(phase.selectedReps - 1) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Remove, "Minus 1 rep", tint = TextPrimary, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = "${phase.selectedReps}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = accentColor
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(SlateElevated)
                                .clickable { onSelectReps(phase.selectedReps + 1) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Add, "Plus 1 rep", tint = TextPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Thumb-friendly tap chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chipRange.forEach { rep ->
                        val selected = phase.selectedReps == rep
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) accentColor else ObsidianBg)
                                .border(
                                    1.dp,
                                    if (selected) accentColor else SlateBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectReps(rep) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$rep",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = if (selected) onAccent else TextPrimary
                            )
                        }
                    }
                }

                // Form / RIR Effort Selector for Working Sets
                if (step.setKind == SetKind.WORKING) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EffortQuality.entries.forEach { quality ->
                            val selected = phase.effortQuality == quality
                            val chipColor = when (quality) {
                                EffortQuality.SOLID_FORM -> LevelUpEmerald
                                EffortQuality.ONE_TO_TWO_RIR -> WarmUpAmber
                                EffortQuality.TECH_FAILURE -> DropSetCoral
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) chipColor.copy(alpha = 0.18f) else ObsidianBg)
                                    .border(
                                        1.dp,
                                        if (selected) chipColor else SlateBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onSelectEffort(quality) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = quality.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) chipColor else TextSecondary
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        // Bottom-anchored Complete Set button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Button(
                onClick = onCompleteSet,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = onAccent
                )
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        step.triggerDropSetImmediately -> "COMPLETE SET → DROP SET"
                        step.setKind == SetKind.WARM_UP -> "COMPLETE WARM-UP SET"
                        else -> "COMPLETE SET"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                )
            }
        }
    }
}

@Composable
private fun FormCuesCard(cues: List<String>, accent: androidx.compose.ui.graphics.Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SlateSurface)
            .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        cues.forEach { cue ->
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = cue,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary.copy(alpha = 0.92f)
                )
            }
        }
    }
}

private fun rememberRepChoices(minReps: Int, maxReps: Int, kind: SetKind): List<Int> {
    if (kind == SetKind.DROP_SET) {
        return listOf(minReps, minReps + 1, minReps + 2, minReps + 3, minReps + 4)
    }
    val list = (minReps..maxReps).toList()
    return if (list.size <= 5) list else list.take(5)
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
