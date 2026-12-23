package com.heavyandbrief.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.heavyandbrief.app.domain.engine.ProgressionEngine
import com.heavyandbrief.app.domain.model.ExerciseDefinition
import com.heavyandbrief.app.ui.theme.ObsidianBg
import com.heavyandbrief.app.ui.theme.SlateBorder
import com.heavyandbrief.app.ui.theme.SlateElevated
import com.heavyandbrief.app.ui.theme.SlateSurface
import com.heavyandbrief.app.ui.theme.TextPrimary
import com.heavyandbrief.app.ui.theme.TextSecondary
import com.heavyandbrief.app.ui.theme.VoltLime
import com.heavyandbrief.app.ui.theme.VoltLimeDim
import com.heavyandbrief.app.ui.theme.VoltLimeOn
import com.heavyandbrief.app.ui.theme.WarmUpAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightOverrideSheet(
    exercise: ExerciseDefinition,
    currentWeightLbs: Double,
    incrementLbs: Double,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var weight by remember(currentWeightLbs) { mutableDoubleStateOf(currentWeightLbs) }
    val minWeight = if (exercise.supportsBodyweight) 0.0 else ProgressionEngine.MIN_DUMBBELL_LBS

    val quickPresets = remember(exercise.supportsBodyweight) {
        if (exercise.supportsBodyweight) listOf(0.0, 10.0, 15.0, 20.0, 25.0, 35.0)
        else listOf(5.0, 10.0, 15.0, 20.0, 25.0, 30.0, 35.0, 40.0)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = exercise.name,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (exercise.supportsBodyweight) {
                    "Weight per hand (select BW for bodyweight pull-ups)"
                } else {
                    "Dumbbell weight per hand"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Spacer(Modifier.height(24.dp))

            // Big Stepper Control
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(SlateElevated)
                        .border(1.dp, SlateBorder, CircleShape)
                        .clickable { weight = (weight - incrementLbs).coerceAtLeast(minWeight) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease weight", tint = TextPrimary)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = ProgressionEngine.formatWeight(weight, exercise.supportsBodyweight),
                        style = MaterialTheme.typography.displayMedium,
                        color = VoltLime
                    )
                    if (exercise.hasWarmUpSet) {
                        val warmUp = ProgressionEngine.calculateWarmUpWeight(weight, incrementLbs, exercise.supportsBodyweight)
                        Text(
                            text = "Warm-up auto-set: ${ProgressionEngine.formatWeight(warmUp, exercise.supportsBodyweight)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmUpAmber
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(SlateElevated)
                        .border(1.dp, SlateBorder, CircleShape)
                        .clickable { weight = (weight + incrementLbs).coerceAtMost(150.0) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase weight", tint = TextPrimary)
                }
            }

            Spacer(Modifier.height(20.dp))

            // Quick Preset Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                quickPresets.take(4).forEach { preset ->
                    PresetChip(preset, weight == preset, exercise.supportsBodyweight) { weight = preset }
                }
            }
            if (quickPresets.size > 4) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    quickPresets.drop(4).forEach { preset ->
                        PresetChip(preset, weight == preset, exercise.supportsBodyweight) { weight = preset }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { onSave(weight) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = VoltLimeOn
                )
            ) {
                Text("Save Weight", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun PresetChip(
    preset: Double,
    selected: Boolean,
    allowBodyweight: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) VoltLimeDim else ObsidianBg)
            .border(1.dp, if (selected) VoltLime else SlateBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = ProgressionEngine.formatWeight(preset, allowBodyweight),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) VoltLime else TextSecondary
        )
    }
}
