package com.heavyandbrief.app.ui.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SkipNext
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
import com.heavyandbrief.app.domain.model.SetKind
import com.heavyandbrief.app.domain.model.WorkoutStep
import com.heavyandbrief.app.ui.components.RestTimerRing
import com.heavyandbrief.app.ui.theme.DropSetCoral
import com.heavyandbrief.app.ui.theme.SlateBorder
import com.heavyandbrief.app.ui.theme.SlateElevated
import com.heavyandbrief.app.ui.theme.SlateSurface
import com.heavyandbrief.app.ui.theme.TextPrimary
import com.heavyandbrief.app.ui.theme.TextSecondary
import com.heavyandbrief.app.ui.theme.VoltLime
import com.heavyandbrief.app.ui.theme.VoltLimeOn
import com.heavyandbrief.app.ui.theme.WarmUpAmber
import com.heavyandbrief.app.ui.theme.WarmUpAmberOn

@Composable
fun RestContent(
    phase: PlayerPhase.Resting,
    onAdjust: (Int) -> Unit,
    onSkip: () -> Unit
) {
    val accent = if (phase.isWarmUpTransition) WarmUpAmber else VoltLime
    val onAccent = if (phase.isWarmUpTransition) WarmUpAmberOn else VoltLimeOn

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (phase.isWarmUpTransition) "Warm-Up Transition" else "Recovery Timer",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (phase.isWarmUpTransition) {
                    "Load your working dumbbells and breathe steadily"
                } else {
                    "Shake it out • Full ATP recovery for heavy reps"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        // Full-size circular countdown ring
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            RestTimerRing(
                remainingSeconds = phase.remainingSeconds,
                totalSeconds = phase.totalSeconds,
                accentColor = accent,
                subtitle = if (phase.isWarmUpTransition) "WARM-UP REST" else "REST",
                ringSize = 264.dp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Button(
                    onClick = { onAdjust(-15) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SlateElevated,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("-15s", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = { onAdjust(15) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SlateElevated,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("+15s", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Up Next Preview Card + Skip Rest Button
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            NextStepPreviewCard(phase.nextStep)

            Button(
                onClick = onSkip,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = onAccent
                )
            ) {
                Text(
                    text = "SKIP REST",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                )
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Rounded.SkipNext, contentDescription = null)
            }
        }
    }
}

@Composable
private fun NextStepPreviewCard(nextStep: WorkoutStep) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SlateSurface)
            .border(1.dp, SlateBorder, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "UP NEXT",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(Modifier.height(6.dp))

        when (nextStep) {
            is WorkoutStep.GeneralWarmUp -> {
                Text(
                    text = nextStep.drill.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "${nextStep.drill.durationSeconds}s guided mobility",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmUpAmber
                )
            }

            is WorkoutStep.ExerciseSet -> {
                val badgeColor = when (nextStep.setKind) {
                    SetKind.WARM_UP -> WarmUpAmber
                    SetKind.DROP_SET -> DropSetCoral
                    SetKind.WORKING -> VoltLime
                }
                val kindLabel = when (nextStep.setKind) {
                    SetKind.WARM_UP -> "Warm-Up Set"
                    SetKind.DROP_SET -> "Drop Set"
                    SetKind.WORKING -> "Set ${nextStep.setNumber} of ${nextStep.totalSetsOfKind}"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = nextStep.exercise.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "$kindLabel • ${nextStep.targetMinReps}–${nextStep.targetMaxReps} reps${if (nextStep.exercise.perSide) "/side" else ""}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(badgeColor.copy(alpha = 0.16f))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = ProgressionEngine.formatWeight(
                                nextStep.targetWeightLbs,
                                nextStep.exercise.supportsBodyweight
                            ),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = badgeColor
                        )
                    }
                }
            }
        }
    }
}
