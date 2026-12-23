package com.heavyandbrief.app.ui.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.CheckCircle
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
import com.heavyandbrief.app.domain.model.WorkoutSummary
import com.heavyandbrief.app.ui.theme.LevelUpEmerald
import com.heavyandbrief.app.ui.theme.LevelUpEmeraldDim
import com.heavyandbrief.app.ui.theme.SlateBorder
import com.heavyandbrief.app.ui.theme.SlateElevated
import com.heavyandbrief.app.ui.theme.SlateSurface
import com.heavyandbrief.app.ui.theme.TextPrimary
import com.heavyandbrief.app.ui.theme.TextSecondary
import com.heavyandbrief.app.ui.theme.TextTertiary
import com.heavyandbrief.app.ui.theme.VoltLime
import com.heavyandbrief.app.ui.theme.VoltLimeDim
import com.heavyandbrief.app.ui.theme.VoltLimeOn

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SummaryContent(
    summary: WorkoutSummary,
    onDone: () -> Unit
) {
    val mins = summary.elapsedSeconds / 60
    val secs = summary.elapsedSeconds % 60
    val elapsedText = "%d:%02d".format(mins, secs)

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(VoltLimeDim)
                    .border(2.dp, VoltLime, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.CheckCircle, null, tint = VoltLime, modifier = Modifier.size(44.dp))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("SESSION COMPLETE", style = MaterialTheme.typography.labelMedium, color = VoltLime)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${summary.workoutType.label} Crushed",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Text(
                    text = "Next up: ${summary.workoutType.opposite().label} — auto-scheduled",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            // Stat Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard("TIME", elapsedText, modifier = Modifier.weight(1f))
                StatCard("VOLUME", "${summary.totalVolumeLbs.toInt()} lb", modifier = Modifier.weight(1f))
                StatCard(
                    "SETS",
                    "${summary.totalWorkingSets}${if (summary.totalDropSets > 0) "+${summary.totalDropSets}D" else ""}",
                    modifier = Modifier.weight(1f)
                )
            }

            // Unlocked Weight Increases
            if (summary.unlockedProgressions.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(LevelUpEmeraldDim.copy(alpha = 0.85f))
                        .border(1.dp, LevelUpEmerald.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Rounded.TrendingUp, null, tint = LevelUpEmerald, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "WEIGHT INCREASES UNLOCKED",
                            style = MaterialTheme.typography.labelMedium,
                            color = LevelUpEmerald
                        )
                    }
                    summary.unlockedProgressions.forEach { prog ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = prog.exerciseName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "${ProgressionEngine.formatWeight(prog.oldWeightLbs)} → ${ProgressionEngine.formatWeight(prog.newWeightLbs)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = LevelUpEmerald
                            )
                        }
                    }
                    Text(
                        text = "Target reps reset to the bottom of the range for clean progression next session.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(SlateSurface)
                        .border(1.dp, SlateBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Solid work banked. Hit the top of the rep range on both working sets with clean form next time to trigger an auto weight increase.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            // Muscles Worked Chips
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("MUSCLES WORKED", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    summary.musclesWorked.forEach { muscle ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(SlateElevated)
                                .border(1.dp, SlateBorder, RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(muscle, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            Button(
                onClick = onDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = VoltLimeOn
                )
            ) {
                Text(
                    text = "BACK TO DASHBOARD",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                )
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SlateSurface)
            .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextTertiary)
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
            color = TextPrimary
        )
    }
}
