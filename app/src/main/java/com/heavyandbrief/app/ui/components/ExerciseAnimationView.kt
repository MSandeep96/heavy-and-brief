package com.heavyandbrief.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.heavyandbrief.app.R
import com.heavyandbrief.app.domain.model.AnimationId
import com.heavyandbrief.app.ui.theme.ObsidianBg
import com.heavyandbrief.app.ui.theme.SlateBorder
import com.heavyandbrief.app.ui.theme.TextPrimary

private val CardStudioBg = Color(0xFF11151B)

/**
 * Displays a looping 3D anatomical exercise demonstration rendered in Blender
 * from a CC0 MakeHuman rig with highlighted target muscle zones and gym props.
 */
@Composable
fun ExerciseAnimationCard(
    animationId: AnimationId,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gifRes = animationResFor(animationId)
    val badgeText = targetBadgeFor(animationId)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(CardStudioBg)
            .border(1.dp, SlateBorder, RoundedCornerShape(22.dp))
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(gifRes)
                .build(),
            contentDescription = "Animated 3D anatomical form guide for ${animationId.name}",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle muscle focus badge top-right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .clip(RoundedCornerShape(50))
                .background(ObsidianBg.copy(alpha = 0.78f))
                .border(1.dp, accentColor.copy(alpha = 0.50f), RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor
            )
        }

        // Tempo pill bottom-left
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(50))
                .background(ObsidianBg.copy(alpha = 0.72f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (isWarmUp(animationId)) "SMOOTH • CONTROLLED" else "TEMPO 2-1-1",
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary.copy(alpha = 0.82f)
            )
        }
    }
}

private fun animationResFor(id: AnimationId): Int = when (id) {
    AnimationId.ARM_CIRCLES -> R.drawable.anim_arm_circles
    AnimationId.TORSO_TWISTS_HINGES -> R.drawable.anim_torso_twists
    AnimationId.REVERSE_LUNGES -> R.drawable.anim_reverse_lunges
    AnimationId.SCAPULAR_WALL_SLIDES -> R.drawable.anim_wall_slides
    AnimationId.INCLINE_BENCH_PRESS -> R.drawable.anim_incline_bench
    AnimationId.SINGLE_ARM_ROW -> R.drawable.anim_single_arm_row
    AnimationId.BULGARIAN_SPLIT_SQUAT -> R.drawable.anim_split_squat
    AnimationId.LATERAL_RAISE -> R.drawable.anim_lateral_raise
    AnimationId.ROMANIAN_DEADLIFT -> R.drawable.anim_rdl
    AnimationId.OVERHEAD_PRESS -> R.drawable.anim_overhead_press
    AnimationId.PULL_UP_OR_INCLINE_ROW -> R.drawable.anim_pull_up
    AnimationId.HAMMER_CURL -> R.drawable.anim_hammer_curl
}

private fun isWarmUp(id: AnimationId): Boolean = when (id) {
    AnimationId.ARM_CIRCLES,
    AnimationId.TORSO_TWISTS_HINGES,
    AnimationId.REVERSE_LUNGES,
    AnimationId.SCAPULAR_WALL_SLIDES -> true
    else -> false
}

private fun targetBadgeFor(id: AnimationId): String = when (id) {
    AnimationId.ARM_CIRCLES -> "DELTS & SHOULDERS"
    AnimationId.TORSO_TWISTS_HINGES -> "SPINE & HAMS"
    AnimationId.REVERSE_LUNGES -> "QUADS & GLUTES"
    AnimationId.SCAPULAR_WALL_SLIDES -> "UPPER BACK"
    AnimationId.INCLINE_BENCH_PRESS -> "UPPER CHEST"
    AnimationId.SINGLE_ARM_ROW -> "LATS & MID-BACK"
    AnimationId.BULGARIAN_SPLIT_SQUAT -> "QUADS & GLUTES"
    AnimationId.LATERAL_RAISE -> "SIDE DELTS"
    AnimationId.ROMANIAN_DEADLIFT -> "HAMS & GLUTES"
    AnimationId.OVERHEAD_PRESS -> "SHOULDERS"
    AnimationId.PULL_UP_OR_INCLINE_ROW -> "LATS & BICEPS"
    AnimationId.HAMMER_CURL -> "BICEPS & FOREARMS"
}
