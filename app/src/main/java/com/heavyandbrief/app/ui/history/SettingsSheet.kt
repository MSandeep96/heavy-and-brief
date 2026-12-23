package com.heavyandbrief.app.ui.history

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.heavyandbrief.app.domain.model.UserPreferences
import com.heavyandbrief.app.ui.theme.DropSetCoral
import com.heavyandbrief.app.ui.theme.ObsidianBg
import com.heavyandbrief.app.ui.theme.SlateBorder
import com.heavyandbrief.app.ui.theme.SlateElevated
import com.heavyandbrief.app.ui.theme.SlateSurface
import com.heavyandbrief.app.ui.theme.TextPrimary
import com.heavyandbrief.app.ui.theme.TextSecondary
import com.heavyandbrief.app.ui.theme.VoltLime
import com.heavyandbrief.app.ui.theme.VoltLimeDim

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    prefs: UserPreferences,
    onDismiss: () -> Unit,
    onIncrementChange: (Double) -> Unit,
    onSoundHapticsChange: (Boolean) -> Unit,
    onResetAll: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var confirmReset by remember { mutableStateOf(false) }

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
                .padding(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "Training Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            // Dumbbell increment selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Progression Weight Increment (per hand)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Applied when you hit the top of the rep range on both working sets with solid form.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(2.5, 5.0).forEach { inc ->
                        val selected = prefs.weightIncrementLbs == inc
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) VoltLimeDim else ObsidianBg)
                                .border(1.dp, if (selected) VoltLime else SlateBorder, RoundedCornerShape(14.dp))
                                .clickable { onIncrementChange(inc) }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (inc == 2.5) "+2.5 lbs" else "+5 lbs",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) VoltLime else TextSecondary
                            )
                        }
                    }
                }
            }

            // Audio chimes & haptics toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SlateElevated)
                    .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Countdown Chimes & Haptics",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Beep & vibrate at 3s warning and rest end",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Switch(
                    checked = prefs.soundAndHapticsEnabled,
                    onCheckedChange = onSoundHapticsChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = ObsidianBg,
                        checkedTrackColor = VoltLime
                    )
                )
            }

            // Reset progress option
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, DropSetCoral.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .clickable { confirmReset = true }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Reset All Weights & History",
                    style = MaterialTheme.typography.labelLarge,
                    color = DropSetCoral
                )
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = SlateElevated,
            title = { Text("Reset training data?", color = TextPrimary) },
            text = {
                Text(
                    "This clears all logged sessions and restores beginner starting dumbbell weights.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    onResetAll()
                }) {
                    Text("Reset", color = DropSetCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }
}
