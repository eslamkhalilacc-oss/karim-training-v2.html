package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ProgramData
import com.example.data.model.PhotoAnimMeta
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HeroDarkBg
import com.example.ui.theme.MuscleTerracotta
import kotlin.math.pow
import kotlin.math.sqrt

@Composable
fun rememberRepProgress(): Pair<Float, Float> {
    val transition = rememberInfiniteTransition(label = "rep_cycle")
    val cycle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "rep_raw",
    )
    // Match exact HTML timing curve: 0..0.38 concentric, 0.38..0.52 peak hold, 0.52..1.0 eccentric
    val p = when {
        cycle < 0.38f -> cycle / 0.38f
        cycle < 0.52f -> 1f
        else -> 1f - (cycle - 0.52f) / 0.48f
    }
    val e = if (p < 0.5f) {
        2f * p * p
    } else {
        1f - (-2f * p + 2f).pow(2) / 2f
    }
    return p to e
}

@Composable
fun ExerciseMediaBox(
    mediaKey: String,
    animType: String,
    showDiagram: Boolean,
    onToggleMode: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val meta = ProgramData.photoMetaMap[animType]
    val (p, e) = rememberRepProgress()
    val phaseLabel = when {
        animType == "plank" -> stringResource(R.string.phase_hold)
        p > 0.92f -> stringResource(R.string.phase_peak)
        p > 0.45f -> stringResource(R.string.phase_concentric)
        else -> stringResource(R.string.phase_eccentric)
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(3f / 2f)
            .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
            .background(if (!showDiagram && meta != null) HeroDarkBg else MaterialTheme.colorScheme.surfaceVariant)
            .then(clickableModifier),
    ) {
        if (!showDiagram && meta != null) {
            AnimatedExercisePhoto(meta = meta, e = e)
        } else {
            KinematicPoseCanvas(
                animType = animType,
                progress = p,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Subtle bottom scrim for readability of phase badge and toggle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = if (!showDiagram && meta != null) 0.48f else 0.14f))
                    )
                )
                .padding(top = 28.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.62f),
            ) {
                Text(
                    text = phaseLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                )
            }

            if (meta != null) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleMode)
                        .testTag("toggle_media_$mediaKey"),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    ) {
                        Text(
                            text = stringResource(if (showDiagram) R.string.action_show_photo else R.string.action_show_diagram),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedExercisePhoto(
    meta: PhotoAnimMeta,
    e: Float,
) {
    val tx = (e - 0.5f) * meta.dx * 2f
    val ty = (e - 0.5f) * meta.dy * 2f
    val scale = 1.07f + e * 0.028f

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(meta.resId),
            contentDescription = stringResource(R.string.cd_exercise_photo),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = tx * density
                    translationY = ty * density
                    scaleX = scale
                    scaleY = scale
                },
        )

        // Pulsing muscle highlight + directional arrow overlay (240x160 coordinate system)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / 240f
            val sy = size.height / 160f
            val unit = minOf(sx, sy)

            val muscleCenter = Offset(meta.muscleX * sx, meta.muscleY * sy)
            drawCircle(
                color = MuscleTerracotta.copy(alpha = 0.16f + e * 0.24f),
                radius = (7f + e * 7f) * unit,
                center = muscleCenter,
            )
            drawCircle(
                color = Color.White,
                radius = (3.5f + e * 1.4f + 1.3f) * unit,
                center = muscleCenter,
            )
            drawCircle(
                color = MuscleTerracotta.copy(alpha = 0.80f + e * 0.20f),
                radius = (3.5f + e * 1.4f) * unit,
                center = muscleCenter,
            )

            val dash = PathEffect.dashPathEffect(floatArrayOf(4f * unit, 3f * unit), 0f)
            meta.arrows.forEach { arr ->
                val start = Offset(arr.x1 * sx, arr.y1 * sy)
                val end = Offset(arr.x2 * sx, arr.y2 * sy)
                val dx = end.x - start.x
                val dy = end.y - start.y
                val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
                val ux = dx / len
                val uy = dy / len
                val hd = 7.5f * unit
                val wing = 4.2f * unit

                // White halo
                drawLine(
                    color = Color.White.copy(alpha = 0.72f),
                    start = start,
                    end = end,
                    strokeWidth = 4.5f * unit,
                    cap = StrokeCap.Round,
                )
                // Dashed emerald guide line
                drawLine(
                    color = EmeraldPrimary.copy(alpha = 0.95f),
                    start = start,
                    end = end,
                    strokeWidth = 2.3f * unit,
                    cap = StrokeCap.Round,
                    pathEffect = dash,
                )
                // Arrowhead
                val headPath = Path().apply {
                    moveTo(end.x, end.y)
                    lineTo(end.x - ux * hd - uy * wing, end.y - uy * hd + ux * wing)
                    lineTo(end.x - ux * hd + uy * wing, end.y - uy * hd - ux * wing)
                    close()
                }
                drawPath(headPath, color = EmeraldPrimary)
                drawPath(headPath, color = Color.White, style = Stroke(width = 1f * unit))

                // Travelling terracotta indicator dot
                val dotPos = Offset(
                    x = start.x + (end.x - start.x) * e,
                    y = start.y + (end.y - start.y) * e,
                )
                drawCircle(color = Color.White, radius = 5f * unit, center = dotPos)
                drawCircle(color = MuscleTerracotta, radius = 3.6f * unit, center = dotPos)
            }
        }
    }
}
