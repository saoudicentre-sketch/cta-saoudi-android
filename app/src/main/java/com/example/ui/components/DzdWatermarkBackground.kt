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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Blue400
import com.example.ui.theme.Blue700
import com.example.ui.theme.Cyan400
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald600
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Red400
import com.example.ui.theme.Red800
import com.example.ui.theme.SlateBg

@Composable
fun DzdWatermarkBackground(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "ambientDzd")

    val leftOrbColor by transition.animateColor(
        initialValue = Blue700,
        targetValue = Red800,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "leftOrbColor"
    )
    val rightOrbColor by transition.animateColor(
        initialValue = Red800,
        targetValue = Emerald600,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rightOrbColor"
    )
    val dzdColor by transition.animateColor(
        initialValue = Blue400,
        targetValue = Emerald400,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dzdColor"
    )
    val dzdSecondaryColor by transition.animateColor(
        initialValue = Red400,
        targetValue = Cyan400,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dzdSecColor"
    )
    val dzdAlpha by transition.animateFloat(
        initialValue = 0.045f,
        targetValue = 0.11f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dzdAlpha"
    )
    val dzdScale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dzdScale"
    )
    val drift by transition.animateFloat(
        initialValue = -18f,
        targetValue = 22f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbDrift"
    )

    val blendedDzdColor = Color(
        red = (dzdColor.red + dzdSecondaryColor.red) / 2f,
        green = (dzdColor.green + dzdSecondaryColor.green) / 2f,
        blue = (dzdColor.blue + dzdSecondaryColor.blue) / 2f,
        alpha = 1f
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SlateBg),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(leftOrbColor.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(size.width * 0.88f + drift, size.height * 0.08f - drift * 0.5f),
                    radius = size.width * 0.72f
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.88f + drift, size.height * 0.08f - drift * 0.5f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(rightOrbColor.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.12f - drift, size.height * 0.88f + drift * 0.4f),
                    radius = size.width * 0.68f
                ),
                radius = size.width * 0.68f,
                center = Offset(size.width * 0.12f - drift, size.height * 0.88f + drift * 0.4f)
            )
        }

        Text(
            text = "DZD",
            modifier = Modifier.graphicsLayer {
                rotationZ = -8.5f
                scaleX = dzdScale
                scaleY = dzdScale
            },
            style = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 118.sp,
                letterSpacing = 14.sp,
                color = blendedDzdColor.copy(alpha = dzdAlpha),
                shadow = Shadow(
                    color = blendedDzdColor.copy(alpha = dzdAlpha * 2.2f),
                    blurRadius = 46f
                )
            )
        )
    }
}
