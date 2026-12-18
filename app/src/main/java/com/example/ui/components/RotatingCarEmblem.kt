package com.example.ui.components

import androidx.compose.animation.animateColor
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Amber400
import com.example.ui.theme.Cyan400
import com.example.ui.theme.Emerald400
import com.example.ui.theme.HeaderBg
import com.example.ui.theme.Red400

@Composable
fun RotatingCarEmblem(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "carEmblem")
    val angleY by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotateY"
    )
    val cycle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "colorCycle"
    )

    val strokeColor = lerpCycleColor(cycle)

    Box(
        modifier = modifier
            .size(48.dp)
            .graphicsLayer {
                rotationY = angleY
                cameraDistance = 12f * density
            }
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(13.dp),
                ambientColor = strokeColor,
                spotColor = strokeColor
            )
            .background(HeaderBg, RoundedCornerShape(13.dp))
            .border(1.5.dp, strokeColor.copy(alpha = 0.85f), RoundedCornerShape(13.dp))
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / 120f
            val sy = size.height / 56f
            val stroke = Stroke(
                width = 4.2f * sx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )

            val bodyPath = Path().apply {
                moveTo(10f * sx, 38f * sy)
                cubicTo(16f * sx, 28f * sy, 28f * sx, 23f * sy, 42f * sx, 22f * sy)
                lineTo(56f * sx, 10f * sy)
                cubicTo(68f * sx, 6f * sy, 86f * sx, 6f * sy, 98f * sx, 14f * sy)
                lineTo(110f * sx, 25f * sy)
                cubicTo(115f * sx, 28f * sy, 115f * sx, 35f * sy, 115f * sx, 39f * sy)
                lineTo(102f * sx, 39f * sy)
            }
            drawPath(bodyPath, color = strokeColor, style = stroke)
            drawLine(
                color = strokeColor,
                start = Offset(44f * sx, 39f * sy),
                end = Offset(78f * sx, 39f * sy),
                strokeWidth = 4.2f * sx,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = strokeColor,
                radius = 8.5f * sx,
                center = Offset(31f * sx, 39f * sy),
                style = Stroke(width = 3.8f * sx)
            )
            drawCircle(
                color = strokeColor,
                radius = 8.5f * sx,
                center = Offset(90f * sx, 39f * sy),
                style = Stroke(width = 3.8f * sx)
            )
        }
    }
}

private fun lerpCycleColor(t: Float): Color {
    val colors = listOf(Red400, Amber400, Cyan400, Emerald400, Red400)
    val idx = t.toInt().coerceIn(0, 3)
    val frac = (t - idx).coerceIn(0f, 1f)
    val a = colors[idx]
    val b = colors[idx + 1]
    return Color(
        red = a.red + (b.red - a.red) * frac,
        green = a.green + (b.green - a.green) * frac,
        blue = a.blue + (b.blue - a.blue) * frac,
        alpha = 1f
    )
}
