package com.heavyandbrief.app.ui.history

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.heavyandbrief.app.data.local.SessionWithSets
import com.heavyandbrief.app.domain.engine.ProgressionEngine
import com.heavyandbrief.app.domain.model.SetKind
import com.heavyandbrief.app.ui.dashboard.DashboardViewModel
import com.heavyandbrief.app.ui.theme.DropSetCoral
import com.heavyandbrief.app.ui.theme.LevelUpEmerald
import com.heavyandbrief.app.ui.theme.ObsidianBg
import com.heavyandbrief.app.ui.theme.SlateBorder
import com.heavyandbrief.app.ui.theme.SlateSurface
import com.heavyandbrief.app.ui.theme.TextPrimary
import com.heavyandbrief.app.ui.theme.TextSecondary
import com.heavyandbrief.app.ui.theme.TextTertiary
import com.heavyandbrief.app.ui.theme.VoltLime
import com.heavyandbrief.app.ui.theme.VoltLimeDim
import com.heavyandbrief.app.ui.theme.WarmUpAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    viewModel: DashboardViewModel,
    onBack: () -> Unit
) {
    val sessions by viewModel.allSessions.collectAsStateWithLifecycle()
    val statusPadding = WindowInsets.statusBars.asPaddingValues()
    val navPadding = WindowInsets.navigationBars.asPaddingValues()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(top = statusPadding.calculateTopPadding())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SlateSurface)
                    .border(1.dp, SlateBorder, CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Workout History", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text("${sessions.size} completed sessions", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }

        if (sessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No workouts logged yet. Complete your first Heavy & Brief session to start tracking volume and progression!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 8.dp,
                    bottom = navPadding.calculateBottomPadding() + 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(sessions, key = { it.session.id }) { sessionWithSets ->
                    ExpandableSessionCard(sessionWithSets)
                }
            }
        }
    }
}

@Composable
private fun ExpandableSessionCard(item: SessionWithSets) {
    var expanded by remember { mutableStateOf(false) }
    val dateStr = remember(item.session.completedAtMillis) {
        SimpleDateFormat("EEE, MMM d, yyyy • h:mm a", Locale.getDefault())
            .format(Date(item.session.completedAtMillis))
    }
    val mins = (item.session.elapsedSeconds / 60).coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SlateSurface)
            .border(1.dp, SlateBorder, RoundedCornerShape(18.dp))
            .clickable { expanded = !expanded }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(VoltLimeDim),
                contentAlignment = Alignment.Center
            ) {
                Text(item.session.workoutType, style = MaterialTheme.typography.titleLarge, color = VoltLime)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Workout ${item.session.workoutType}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(dateStr, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Text(
                    text = "${mins}m • ${item.session.workingSetsCount} working sets • ${item.session.totalVolumeLbs.toInt()} lbs",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary
                )
            }
            Icon(
                if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = TextSecondary
            )
        }

        if (item.session.unlockedSummary.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Rounded.TrendingUp, null, tint = LevelUpEmerald, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Leveled up: ${item.session.unlockedSummary}",
                    style = MaterialTheme.typography.labelSmall,
                    color = LevelUpEmerald
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                HorizontalDivider(color = SlateBorder)
                Spacer(Modifier.height(10.dp))
                item.sets.forEach { set ->
                    val kindColor = when (set.setKind) {
                        SetKind.WARM_UP.name -> WarmUpAmber
                        SetKind.DROP_SET.name -> DropSetCoral
                        else -> VoltLime
                    }
                    val kindTag = when (set.setKind) {
                        SetKind.WARM_UP.name -> "WU"
                        SetKind.DROP_SET.name -> "DROP"
                        else -> "S${set.setNumber}"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Text(
                                text = kindTag,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = kindColor,
                                modifier = Modifier.width(40.dp)
                            )
                            Text(
                                text = set.exerciseName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "${ProgressionEngine.formatWeight(set.weightLbs)} × ${set.reps}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
