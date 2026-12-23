package com.heavyandbrief.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.heavyandbrief.app.domain.model.AnimationId
import com.heavyandbrief.app.ui.theme.ObsidianBg
import com.heavyandbrief.app.ui.theme.SlateBorder
import com.heavyandbrief.app.ui.theme.SlateElevated
import com.heavyandbrief.app.ui.theme.TextPrimary
import com.heavyandbrief.app.ui.theme.TextTertiary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Looping vector animation illustrating proper movement path, joint alignment,
 * highlighted target muscle zone, and eccentric/concentric tempo for every
 * warm-up drill and strength exercise in Heavy & Brief.
 */
@Composable
fun ExerciseAnimationCard(
    animationId: AnimationId,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "exercise_demo_${animationId.name}")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cycle"
    )

    // Smooth asymmetric lifting tempo: 0..0.48 concentric/action, 0.48..0.58 brief hold, 0.58..1.0 slower eccentric
    val repPhase = when {
        progress < 0.42f -> easeInOut(progress / 0.42f)
        progress < 0.56f -> 1f
        else -> 1f - easeInOut((progress - 0.56f) / 0.44f)
    }

    val phaseCue = tempoLabelFor(animationId, progress)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF14181F), Color(0xFF101318))
                )
            )
            .border(1.dp, SlateBorder, RoundedCornerShape(22.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle floor grid lines for depth
            drawFloorAndGrid(accentColor)

            val w = size.width
            val h = size.height
            when (animationId) {
                AnimationId.ARM_CIRCLES -> drawArmCircles(w, h, progress, accentColor)
                AnimationId.TORSO_TWISTS_HINGES -> drawTorsoTwistsAndHinge(w, h, progress, accentColor)
                AnimationId.REVERSE_LUNGES -> drawReverseLunge(w, h, repPhase, accentColor)
                AnimationId.SCAPULAR_WALL_SLIDES -> drawWallSlides(w, h, repPhase, accentColor)
                AnimationId.INCLINE_BENCH_PRESS -> drawInclineBenchPress(w, h, repPhase, accentColor)
                AnimationId.SINGLE_ARM_ROW -> drawSingleArmRow(w, h, repPhase, accentColor)
                AnimationId.BULGARIAN_SPLIT_SQUAT -> drawBulgarianSplitSquat(w, h, repPhase, accentColor)
                AnimationId.LATERAL_RAISE -> drawLateralRaise(w, h, repPhase, accentColor)
                AnimationId.ROMANIAN_DEADLIFT -> drawRdl(w, h, repPhase, accentColor)
                AnimationId.OVERHEAD_PRESS -> drawOverheadPress(w, h, repPhase, accentColor)
                AnimationId.PULL_UP_OR_INCLINE_ROW -> drawPullUp(w, h, repPhase, accentColor)
                AnimationId.HAMMER_CURL -> drawHammerCurl(w, h, repPhase, accentColor)
            }
        }

        // Tempo / phase pill in top-right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .clip(RoundedCornerShape(50))
                .background(ObsidianBg.copy(alpha = 0.85f))
                .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = phaseCue,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor
            )
        }

        // Tempo hint badge bottom-left
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
                .clip(RoundedCornerShape(50))
                .background(SlateElevated.copy(alpha = 0.82f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (isWarmUp(animationId)) "SMOOTH • CONTROLLED" else "TEMPO 2-1-1",
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary.copy(alpha = 0.78f)
            )
        }
    }
}

private fun isWarmUp(id: AnimationId): Boolean = when (id) {
    AnimationId.ARM_CIRCLES,
    AnimationId.TORSO_TWISTS_HINGES,
    AnimationId.REVERSE_LUNGES,
    AnimationId.SCAPULAR_WALL_SLIDES -> true
    else -> false
}

private fun tempoLabelFor(id: AnimationId, p: Float): String {
    return when (id) {
        AnimationId.ARM_CIRCLES -> if (p < 0.5f) "CIRCLE FWD" else "CIRCLE BACK"
        AnimationId.TORSO_TWISTS_HINGES -> if (p < 0.5f) "TWIST THORACIC" else "HIP HINGE"
        AnimationId.REVERSE_LUNGES -> when {
            p < 0.42f -> "STEP BACK"
            p < 0.56f -> "SOFT HOVER"
            else -> "DRIVE UP"
        }
        AnimationId.SCAPULAR_WALL_SLIDES -> when {
            p < 0.42f -> "SLIDE UP"
            p < 0.56f -> "SQUEEZE"
            else -> "PULL DOWN"
        }
        AnimationId.INCLINE_BENCH_PRESS,
        AnimationId.OVERHEAD_PRESS -> when {
            p < 0.42f -> "PRESS UP"
            p < 0.56f -> "LOCK SOFT"
            else -> "LOWER 2S"
        }
        AnimationId.SINGLE_ARM_ROW,
        AnimationId.PULL_UP_OR_INCLINE_ROW -> when {
            p < 0.42f -> "PULL & DRIVE"
            p < 0.56f -> "SQUEEZE 1S"
            else -> "STRETCH 2S"
        }
        AnimationId.ROMANIAN_DEADLIFT -> when {
            p < 0.42f -> "HINGE BACK"
            p < 0.56f -> "STRETCH"
            else -> "DRIVE HIPS"
        }
        AnimationId.BULGARIAN_SPLIT_SQUAT -> when {
            p < 0.42f -> "LOWER 2S"
            p < 0.56f -> "HOLD"
            else -> "DRIVE UP"
        }
        AnimationId.LATERAL_RAISE,
        AnimationId.HAMMER_CURL -> when {
            p < 0.42f -> "LIFT"
            p < 0.56f -> "PAUSE"
            else -> "LOWER 2S"
        }
    }
}

private fun easeInOut(t: Float): Float {
    val c = t.coerceIn(0f, 1f)
    return (0.5f - 0.5f * cos(c * PI)).toFloat()
}

private val bodyColor = Color(0xFFD5DCE6)
private val benchColor = Color(0xFF394252)
private val pathDash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

private fun DrawScope.drawFloorAndGrid(accent: Color) {
    val floorY = size.height * 0.84f
    drawLine(
        color = SlateBorder,
        start = Offset(size.width * 0.08f, floorY),
        end = Offset(size.width * 0.92f, floorY),
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
    // Radial spotlight glow behind figure
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.12f), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 0.48f),
            radius = size.minDimension * 0.52f
        ),
        center = Offset(size.width * 0.5f, size.height * 0.48f),
        radius = size.minDimension * 0.52f
    )
    // Subtle corner grid dots
    val cols = 6
    val rows = 4
    for (r in 1..rows) {
        for (c in 1..cols) {
            drawCircle(
                color = TextTertiary.copy(alpha = 0.14f),
                radius = 2f,
                center = Offset(size.width * c / (cols + 1), size.height * r / (rows + 1))
            )
        }
    }
}

private fun DrawScope.drawLimb(a: Offset, b: Offset, width: Float = 13f, color: Color = bodyColor) {
    drawLine(color = color, start = a, end = b, strokeWidth = width, cap = StrokeCap.Round)
}

private fun DrawScope.drawHead(center: Offset, radius: Float = 16f) {
    drawCircle(color = bodyColor, radius = radius, center = center)
}

private fun DrawScope.drawDumbbell(center: Offset, accent: Color, vertical: Boolean = false, scale: Float = 1f) {
    val plateW = 9f * scale
    val plateH = 22f * scale
    val barLen = 22f * scale
    if (vertical) {
        drawRoundRect(
            color = accent,
            topLeft = Offset(center.x - plateH / 2, center.y - barLen / 2 - plateW),
            size = Size(plateH, plateW),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawLine(
            color = Color.White,
            start = Offset(center.x, center.y - barLen / 2),
            end = Offset(center.x, center.y + barLen / 2),
            strokeWidth = 6f * scale,
            cap = StrokeCap.Round
        )
        drawRoundRect(
            color = accent,
            topLeft = Offset(center.x - plateH / 2, center.y + barLen / 2),
            size = Size(plateH, plateW),
            cornerRadius = CornerRadius(4f, 4f)
        )
    } else {
        drawRoundRect(
            color = accent,
            topLeft = Offset(center.x - barLen / 2 - plateW, center.y - plateH / 2),
            size = Size(plateW, plateH),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawLine(
            color = Color.White,
            start = Offset(center.x - barLen / 2, center.y),
            end = Offset(center.x + barLen / 2, center.y),
            strokeWidth = 6f * scale,
            cap = StrokeCap.Round
        )
        drawRoundRect(
            color = accent,
            topLeft = Offset(center.x + barLen / 2, center.y - plateH / 2),
            size = Size(plateW, plateH),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}

private fun DrawScope.drawMuscleGlow(center: Offset, radius: Float, accent: Color) {
    drawCircle(color = accent.copy(alpha = 0.28f), radius = radius * 1.6f, center = center)
    drawCircle(color = accent.copy(alpha = 0.85f), radius = radius * 0.45f, center = center)
}

private fun DrawScope.drawBench(p1: Offset, p2: Offset, footX1: Float, footX2: Float, floorY: Float) {
    drawLine(benchColor, p1, p2, strokeWidth = 14f, cap = StrokeCap.Round)
    drawLine(benchColor.copy(alpha = 0.85f), Offset(footX1, p1.y.coerceAtLeast(p2.y) - 6f), Offset(footX1, floorY), strokeWidth = 9f, cap = StrokeCap.Round)
    drawLine(benchColor.copy(alpha = 0.85f), Offset(footX2, (p1.y + p2.y) / 2), Offset(footX2, floorY), strokeWidth = 9f, cap = StrokeCap.Round)
}

// 1. Warm-up: Arm Circles & Shoulder Rolls
private fun DrawScope.drawArmCircles(w: Float, h: Float, progress: Float, accent: Color) {
    val cx = w * 0.5f
    val floorY = h * 0.84f
    val hip = Offset(cx, h * 0.56f)
    val shoulder = Offset(cx, h * 0.34f)
    drawHead(Offset(cx, h * 0.22f))
    drawLimb(shoulder, hip, 16f)
    drawLimb(hip, Offset(cx - 26f, floorY), 13f)
    drawLimb(hip, Offset(cx + 26f, floorY), 13f)

    // Dashed circle guides around hands
    val r = h * 0.14f
    val leftCenter = Offset(cx - w * 0.20f, shoulder.y + 8f)
    val rightCenter = Offset(cx + w * 0.20f, shoulder.y + 8f)
    drawCircle(accent.copy(alpha = 0.45f), r, leftCenter, style = Stroke(3f, pathEffect = pathDash))
    drawCircle(accent.copy(alpha = 0.45f), r, rightCenter, style = Stroke(3f, pathEffect = pathDash))

    val angle = (if (progress < 0.5f) progress * 2f else (1f - progress) * 2f) * (2f * PI.toFloat())
    val lHand = Offset(leftCenter.x + cos(angle) * r, leftCenter.y + sin(angle) * r)
    val rHand = Offset(rightCenter.x - cos(angle) * r, rightCenter.y + sin(angle) * r)
    drawLimb(Offset(cx - 26f, shoulder.y), lHand, 10f)
    drawLimb(Offset(cx + 26f, shoulder.y), rHand, 10f)
    drawMuscleGlow(Offset(cx - 24f, shoulder.y), 14f, accent)
    drawMuscleGlow(Offset(cx + 24f, shoulder.y), 14f, accent)
    drawCircle(accent, 7f, lHand)
    drawCircle(accent, 7f, rHand)
}

// 2. Warm-up: Torso Twists & Hip Hinges
private fun DrawScope.drawTorsoTwistsAndHinge(w: Float, h: Float, progress: Float, accent: Color) {
    val cx = w * 0.5f
    val floorY = h * 0.84f
    val hingeAmount = if (progress >= 0.5f) easeInOut((progress - 0.5f) / 0.25f) * (1f - easeInOut(((progress - 0.75f) / 0.25f).coerceAtLeast(0f))) else 0f
    val twistOffset = if (progress < 0.5f) sin(progress * 4f * PI).toFloat() * 34f else 0f

    val hip = Offset(cx - hingeAmount * 22f, h * 0.56f)
    val shoulder = Offset(cx + hingeAmount * 52f, h * 0.33f + hingeAmount * 36f)
    val head = Offset(shoulder.x + hingeAmount * 24f, shoulder.y - 26f + hingeAmount * 8f)

    // Arc path hint
    drawArc(
        color = accent.copy(alpha = 0.45f),
        startAngle = 210f,
        sweepAngle = 120f,
        useCenter = false,
        topLeft = Offset(cx - 64f, h * 0.22f),
        size = Size(128f, 64f),
        style = Stroke(3f, pathEffect = pathDash)
    )

    drawLimb(hip, Offset(cx - 22f, floorY), 13f)
    drawLimb(hip, Offset(cx + 22f, floorY), 13f)
    drawLimb(hip, shoulder, 16f)
    drawHead(head)
    // Arms crossed/extended for thoracic twist
    drawLimb(shoulder, Offset(shoulder.x - 42f + twistOffset, shoulder.y + 22f), 10f)
    drawLimb(shoulder, Offset(shoulder.x + 42f + twistOffset, shoulder.y + 22f), 10f)
    drawMuscleGlow(Offset((hip.x + shoulder.x) / 2, (hip.y + shoulder.y) / 2), 16f, accent)
}

// 3. Warm-up: Bodyweight Reverse Lunges
private fun DrawScope.drawReverseLunge(w: Float, h: Float, phase: Float, accent: Color) {
    val cx = w * 0.5f
    val floorY = h * 0.84f
    val drop = phase * 38f

    val hip = Offset(cx, h * 0.52f + drop)
    val shoulder = Offset(cx + phase * 6f, h * 0.29f + drop)
    drawHead(Offset(shoulder.x, shoulder.y - 24f))
    drawLimb(shoulder, hip, 15f)

    // Front leg stays planted
    val frontFoot = Offset(cx + 28f, floorY)
    val frontKnee = Offset(cx + 34f, (hip.y + floorY) * 0.5f + drop * 0.1f)
    drawLimb(hip, frontKnee, 13f)
    drawLimb(frontKnee, frontFoot, 12f)

    // Rear leg steps back & hovers knee
    val backKnee = Offset(cx - 18f - phase * 26f, floorY - 46f + phase * 36f)
    val backFoot = Offset(cx - 24f - phase * 58f, floorY)
    drawLimb(hip, backKnee, 12f, bodyColor.copy(alpha = 0.72f))
    drawLimb(backKnee, backFoot, 11f, bodyColor.copy(alpha = 0.72f))

    // Arms counterbalance
    drawLimb(shoulder, Offset(shoulder.x + 28f, shoulder.y + 30f), 10f)
    drawMuscleGlow(frontKnee, 14f, accent)
    drawLine(accent.copy(alpha = 0.4f), Offset(cx, h * 0.52f), Offset(cx, h * 0.52f + 38f), strokeWidth = 3f, pathEffect = pathDash)
}

// 4. Warm-up: Scapular Wall Slides
private fun DrawScope.drawWallSlides(w: Float, h: Float, phase: Float, accent: Color) {
    val cx = w * 0.5f
    val floorY = h * 0.84f
    val hip = Offset(cx, h * 0.58f)
    val shoulder = Offset(cx, h * 0.36f)
    drawHead(Offset(cx, h * 0.24f))
    drawLimb(shoulder, hip, 16f)
    drawLimb(hip, Offset(cx - 24f, floorY), 13f)
    drawLimb(hip, Offset(cx + 24f, floorY), 13f)

    // Guide vertical tracks
    val elbowY = shoulder.y + 18f - phase * 42f
    val wristY = elbowY - 38f - phase * 24f
    drawLine(accent.copy(alpha = 0.4f), Offset(cx - 58f, shoulder.y + 20f), Offset(cx - 58f, h * 0.14f), 3f, pathEffect = pathDash)
    drawLine(accent.copy(alpha = 0.4f), Offset(cx + 58f, shoulder.y + 20f), Offset(cx + 58f, h * 0.14f), 3f, pathEffect = pathDash)

    val lElbow = Offset(cx - 54f + phase * 10f, elbowY)
    val rElbow = Offset(cx + 54f - phase * 10f, elbowY)
    val lWrist = Offset(cx - 58f + phase * 8f, wristY)
    val rWrist = Offset(cx + 58f - phase * 8f, wristY)
    drawLimb(Offset(cx - 24f, shoulder.y), lElbow, 10f)
    drawLimb(lElbow, lWrist, 10f)
    drawLimb(Offset(cx + 24f, shoulder.y), rElbow, 10f)
    drawLimb(rElbow, rWrist, 10f)
    drawMuscleGlow(Offset(cx, shoulder.y + 8f), 17f, accent)
    drawCircle(accent, 6f, lWrist)
    drawCircle(accent, 6f, rWrist)
}

// 5. Workout A #1: Incline Dumbbell Bench Press
private fun DrawScope.drawInclineBenchPress(w: Float, h: Float, phase: Float, accent: Color) {
    val floorY = h * 0.84f
    val benchBottom = Offset(w * 0.34f, h * 0.68f)
    val benchTop = Offset(w * 0.64f, h * 0.40f)
    drawBench(benchBottom, benchTop, w * 0.38f, w * 0.58f, floorY)

    val hip = Offset(benchBottom.x + 10f, benchBottom.y - 12f)
    val shoulder = Offset(benchTop.x - 16f, benchTop.y - 10f)
    drawLimb(hip, Offset(w * 0.24f, h * 0.72f), 13f)
    drawLimb(Offset(w * 0.24f, h * 0.72f), Offset(w * 0.22f, floorY), 12f)
    drawLimb(hip, shoulder, 16f)
    drawHead(Offset(shoulder.x + 22f, shoulder.y - 22f))

    val startHand = Offset(shoulder.x - 6f, shoulder.y - 14f)
    val endHand = Offset(shoulder.x - 10f, shoulder.y - 78f)
    drawLine(accent.copy(alpha = 0.5f), startHand, endHand, 3f, pathEffect = pathDash)

    val hand = Offset(
        startHand.x + (endHand.x - startHand.x) * phase,
        startHand.y + (endHand.y - startHand.y) * phase
    )
    val elbow = Offset(shoulder.x + 16f - phase * 18f, shoulder.y + 8f - phase * 42f)
    drawLimb(shoulder, elbow, 12f)
    drawLimb(elbow, hand, 11f)
    drawMuscleGlow(Offset(shoulder.x - 12f, shoulder.y + 2f), 15f, accent)
    drawDumbbell(hand, accent, vertical = false, scale = 0.95f)
}

// 6. Workout A #2: Single-Arm Dumbbell Row
private fun DrawScope.drawSingleArmRow(w: Float, h: Float, phase: Float, accent: Color) {
    val floorY = h * 0.84f
    // Flat bench on right side
    val bLeft = Offset(w * 0.34f, h * 0.62f)
    val bRight = Offset(w * 0.74f, h * 0.62f)
    drawBench(bLeft, bRight, w * 0.38f, w * 0.70f, floorY)

    val hip = Offset(w * 0.36f, h * 0.45f)
    val shoulder = Offset(w * 0.62f, h * 0.42f)
    drawLimb(hip, Offset(w * 0.30f, floorY), 13f) // planted leg
    drawLimb(hip, Offset(w * 0.44f, bLeft.y - 8f), 11f, bodyColor.copy(alpha = 0.65f)) // kneeling leg
    drawLimb(shoulder, Offset(w * 0.66f, bRight.y - 8f), 10f, bodyColor.copy(alpha = 0.65f)) // braced arm
    drawLimb(hip, shoulder, 16f)
    drawHead(Offset(shoulder.x + 26f, shoulder.y - 6f))

    val startHand = Offset(shoulder.x + 2f, floorY - 26f)
    val endHand = Offset(hip.x + 24f, hip.y + 10f)
    drawLine(accent.copy(alpha = 0.5f), startHand, endHand, 3f, pathEffect = pathDash)

    val hand = Offset(
        startHand.x + (endHand.x - startHand.x) * phase,
        startHand.y + (endHand.y - startHand.y) * phase
    )
    val elbow = Offset(shoulder.x - 10f - phase * 30f, shoulder.y + 38f - phase * 52f)
    drawLimb(shoulder, elbow, 12f)
    drawLimb(elbow, hand, 11f)
    drawMuscleGlow(Offset((shoulder.x + hip.x) * 0.52f, hip.y - 4f), 16f, accent)
    drawDumbbell(hand, accent, vertical = false, scale = 0.95f)
}

// 7. Workout A #3: Bulgarian Split Squat
private fun DrawScope.drawBulgarianSplitSquat(w: Float, h: Float, phase: Float, accent: Color) {
    val floorY = h * 0.84f
    // Rear foot bench on left
    val bench = Offset(w * 0.25f, h * 0.64f)
    drawRoundRect(benchColor, Offset(bench.x - 24f, bench.y), Size(48f, floorY - bench.y), CornerRadius(6f, 6f))

    val drop = phase * 42f
    val hip = Offset(w * 0.48f, h * 0.49f + drop)
    val shoulder = Offset(w * 0.52f, h * 0.26f + drop)
    drawHead(Offset(shoulder.x + 4f, shoulder.y - 24f))
    drawLimb(shoulder, hip, 15f)

    // Front leg
    val frontFoot = Offset(w * 0.68f, floorY)
    val frontKnee = Offset(w * 0.70f, (hip.y + floorY) * 0.5f + drop * 0.08f)
    drawLimb(hip, frontKnee, 13f)
    drawLimb(frontKnee, frontFoot, 12f)

    // Back leg resting on bench
    val backKnee = Offset(w * 0.36f, h * 0.64f + phase * 32f)
    drawLimb(hip, backKnee, 12f, bodyColor.copy(alpha = 0.72f))
    drawLimb(backKnee, Offset(bench.x + 10f, bench.y - 4f), 11f, bodyColor.copy(alpha = 0.72f))

    // Holding dumbbell at sides
    val hand = Offset(shoulder.x + 4f, hip.y + 18f)
    drawLimb(shoulder, hand, 10f)
    drawLine(accent.copy(alpha = 0.45f), Offset(w * 0.48f, h * 0.49f), Offset(w * 0.48f, h * 0.49f + 42f), 3f, pathEffect = pathDash)
    drawMuscleGlow(Offset(frontKnee.x - 10f, frontKnee.y - 16f), 15f, accent)
    drawDumbbell(hand, accent, vertical = false, scale = 0.85f)
}

// 8. Workout A #4: Dumbbell Lateral Raise
private fun DrawScope.drawLateralRaise(w: Float, h: Float, phase: Float, accent: Color) {
    val cx = w * 0.5f
    val floorY = h * 0.84f
    val hip = Offset(cx, h * 0.56f)
    val shoulder = Offset(cx, h * 0.33f)
    drawHead(Offset(cx, h * 0.21f))
    drawLimb(shoulder, hip, 16f)
    drawLimb(hip, Offset(cx - 24f, floorY), 13f)
    drawLimb(hip, Offset(cx + 24f, floorY), 13f)

    val lShoulder = Offset(cx - 22f, shoulder.y + 2f)
    val rShoulder = Offset(cx + 22f, shoulder.y + 2f)
    val armLen = h * 0.25f
    val angle = (PI * 0.47 - phase * PI * 0.46).toFloat() // hanging down -> horizontal T

    drawArc(accent.copy(alpha = 0.4f), 0f, 80f, false, Offset(rShoulder.x - armLen, rShoulder.y - armLen), Size(armLen * 2, armLen * 2), style = Stroke(3f, pathEffect = pathDash))
    drawArc(accent.copy(alpha = 0.4f), 100f, 80f, false, Offset(lShoulder.x - armLen, lShoulder.y - armLen), Size(armLen * 2, armLen * 2), style = Stroke(3f, pathEffect = pathDash))

    val lHand = Offset(lShoulder.x - cos(angle) * armLen, lShoulder.y + sin(angle) * armLen)
    val rHand = Offset(rShoulder.x + cos(angle) * armLen, rShoulder.y + sin(angle) * armLen)
    drawLimb(lShoulder, lHand, 10f)
    drawLimb(rShoulder, rHand, 10f)
    drawMuscleGlow(lShoulder, 12f, accent)
    drawMuscleGlow(rShoulder, 12f, accent)
    drawDumbbell(lHand, accent, vertical = true, scale = 0.72f)
    drawDumbbell(rHand, accent, vertical = true, scale = 0.72f)
}

// 9. Workout B #1: Dumbbell Romanian Deadlift (RDL)
private fun DrawScope.drawRdl(w: Float, h: Float, phase: Float, accent: Color) {
    val cx = w * 0.5f
    val floorY = h * 0.84f
    val ankle = Offset(cx - 6f, floorY)
    val knee = Offset(cx + 2f - phase * 6f, h * 0.67f)
    val hip = Offset(cx - phase * 34f, h * 0.50f + phase * 8f)
    val shoulder = Offset(cx + phase * 58f, h * 0.28f + phase * 48f)

    drawLimb(ankle, knee, 13f)
    drawLimb(knee, hip, 14f)
    drawLimb(hip, shoulder, 16f)
    drawHead(Offset(shoulder.x + 14f + phase * 12f, shoulder.y - 20f + phase * 10f))

    val startHand = Offset(cx + 12f, h * 0.52f)
    val endHand = Offset(cx + 22f, h * 0.71f)
    drawLine(accent.copy(alpha = 0.45f), startHand, endHand, 3f, pathEffect = pathDash)

    val hand = Offset(
        shoulder.x * 0.3f + (knee.x + 18f) * 0.7f,
        shoulder.y + 42f + phase * 16f
    )
    drawLimb(shoulder, hand, 11f)
    drawMuscleGlow(Offset((hip.x + knee.x) / 2 - 8f, (hip.y + knee.y) / 2), 16f, accent)
    drawDumbbell(hand, accent, vertical = false, scale = 0.95f)
}

// 10. Workout B #2: Seated Dumbbell Overhead Press
private fun DrawScope.drawOverheadPress(w: Float, h: Float, phase: Float, accent: Color) {
    val cx = w * 0.5f
    val floorY = h * 0.84f
    // Upright bench behind figure
    drawRoundRect(benchColor, Offset(cx - 22f, h * 0.30f), Size(44f, h * 0.34f), CornerRadius(10f, 10f))
    drawRoundRect(benchColor, Offset(cx - 32f, h * 0.62f), Size(64f, 14f), CornerRadius(6f, 6f))
    drawLine(benchColor, Offset(cx, h * 0.68f), Offset(cx, floorY), 10f, StrokeCap.Round)

    val hip = Offset(cx, h * 0.59f)
    val shoulder = Offset(cx, h * 0.37f)
    drawLimb(shoulder, hip, 16f)
    drawHead(Offset(cx, h * 0.25f))
    drawLimb(hip, Offset(cx - 36f, floorY), 12f)
    drawLimb(hip, Offset(cx + 36f, floorY), 12f)

    val startY = shoulder.y - 16f
    val endY = h * 0.10f
    drawLine(accent.copy(alpha = 0.45f), Offset(cx - 52f, startY), Offset(cx - 30f, endY), 3f, pathEffect = pathDash)
    drawLine(accent.copy(alpha = 0.45f), Offset(cx + 52f, startY), Offset(cx + 30f, endY), 3f, pathEffect = pathDash)

    val lHand = Offset(cx - 52f + phase * 22f, startY + (endY - startY) * phase)
    val rHand = Offset(cx + 52f - phase * 22f, startY + (endY - startY) * phase)
    val lElbow = Offset(cx - 56f + phase * 24f, shoulder.y + 8f - phase * 38f)
    val rElbow = Offset(cx + 56f - phase * 24f, shoulder.y + 8f - phase * 38f)

    drawLimb(Offset(cx - 24f, shoulder.y), lElbow, 11f)
    drawLimb(lElbow, lHand, 10f)
    drawLimb(Offset(cx + 24f, shoulder.y), rElbow, 11f)
    drawLimb(rElbow, rHand, 10f)
    drawMuscleGlow(Offset(cx - 24f, shoulder.y), 12f, accent)
    drawMuscleGlow(Offset(cx + 24f, shoulder.y), 12f, accent)
    drawDumbbell(lHand, accent, vertical = false, scale = 0.85f)
    drawDumbbell(rHand, accent, vertical = false, scale = 0.85f)
}

// 11. Workout B #3: Pull-Ups / Chest-Supported Row
private fun DrawScope.drawPullUp(w: Float, h: Float, phase: Float, accent: Color) {
    val cx = w * 0.5f
    val barY = h * 0.14f
    drawLine(benchColor, Offset(w * 0.18f, barY), Offset(w * 0.82f, barY), 12f, StrokeCap.Round)
    drawLine(benchColor, Offset(w * 0.22f, barY), Offset(w * 0.22f, h * 0.84f), 8f)
    drawLine(benchColor, Offset(w * 0.78f, barY), Offset(w * 0.78f, h * 0.84f), 8f)

    val pull = phase * 58f
    val shoulder = Offset(cx, h * 0.44f - pull)
    val hip = Offset(cx, h * 0.65f - pull)
    val lHand = Offset(cx - 46f, barY + 2f)
    val rHand = Offset(cx + 46f, barY + 2f)
    val lElbow = Offset(cx - 48f - phase * 10f, (barY + shoulder.y) * 0.55f + phase * 16f)
    val rElbow = Offset(cx + 48f + phase * 10f, (barY + shoulder.y) * 0.55f + phase * 16f)

    drawLine(accent.copy(alpha = 0.45f), Offset(cx, h * 0.44f), Offset(cx, h * 0.44f - 58f), 3f, pathEffect = pathDash)
    drawLimb(lHand, lElbow, 10f)
    drawLimb(lElbow, Offset(cx - 22f, shoulder.y), 11f)
    drawLimb(rHand, rElbow, 10f)
    drawLimb(rElbow, Offset(cx + 22f, shoulder.y), 11f)
    drawLimb(shoulder, hip, 16f)
    drawHead(Offset(cx, shoulder.y - 24f))
    drawLimb(hip, Offset(cx - 16f, hip.y + 52f), 12f)
    drawLimb(hip, Offset(cx + 16f, hip.y + 52f), 12f)
    drawMuscleGlow(Offset(cx, shoulder.y + 16f), 16f, accent)
    drawCircle(accent, 7f, lHand)
    drawCircle(accent, 7f, rHand)
}

// 12. Workout B #4: Dumbbell Hammer Curl
private fun DrawScope.drawHammerCurl(w: Float, h: Float, phase: Float, accent: Color) {
    val cx = w * 0.5f
    val floorY = h * 0.84f
    val hip = Offset(cx, h * 0.56f)
    val shoulder = Offset(cx, h * 0.31f)
    drawHead(Offset(cx, h * 0.19f))
    drawLimb(hip, Offset(cx - 12f, floorY), 13f)
    drawLimb(hip, shoulder, 16f)

    val elbow = Offset(cx + 6f, h * 0.49f)
    val foreLen = h * 0.18f
    val angle = (PI * 0.46 - phase * PI * 0.88).toFloat() // hanging down -> curled up near shoulder
    drawArc(accent.copy(alpha = 0.45f), -75f, 160f, false, Offset(elbow.x - foreLen, elbow.y - foreLen), Size(foreLen * 2, foreLen * 2), style = Stroke(3f, pathEffect = pathDash))

    val hand = Offset(elbow.x + cos(angle) * foreLen, elbow.y + sin(angle) * foreLen)
    drawLimb(shoulder, elbow, 12f)
    drawLimb(elbow, hand, 11f)
    drawMuscleGlow(Offset((shoulder.x + elbow.x) / 2 + 6f, (shoulder.y + elbow.y) / 2), 14f, accent)
    drawDumbbell(hand, accent, vertical = true, scale = 0.90f)
}
