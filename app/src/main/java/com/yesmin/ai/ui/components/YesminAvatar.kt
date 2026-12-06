package com.yesmin.ai.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.yesmin.ai.ui.theme.PinkGlow
import com.yesmin.ai.ui.theme.PurpleAccent

/** Vector-drawn female AI avatar with a pulsing pink/purple glow. */
@Composable
fun YesminAvatar(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "avatar")
    val glow by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "glow"
    )

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2f, h / 2f)

        // Glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(PinkGlow.copy(alpha = glow * 0.55f), Color.Transparent),
                center = center,
                radius = w / 2f
            ),
            radius = w / 2f,
            center = center
        )
        // Hair (back)
        drawOval(
            color = Color(0xFF4B1D7A),
            topLeft = Offset(w * 0.25f, h * 0.14f),
            size = Size(w * 0.5f, h * 0.5f)
        )
        // Shoulders / outfit
        drawOval(
            color = PurpleAccent.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.18f, h * 0.62f),
            size = Size(w * 0.64f, h * 0.5f)
        )
        // Face
        drawOval(
            color = Color(0xFFF6D3E3),
            topLeft = Offset(w * 0.35f, h * 0.24f),
            size = Size(w * 0.3f, h * 0.36f)
        )
        // Eyes
        val eye = Color(0xFF2A0F4A)
        drawCircle(eye, w * 0.022f, Offset(w * 0.43f, h * 0.40f))
        drawCircle(eye, w * 0.022f, Offset(w * 0.57f, h * 0.40f))
        // Smile
        drawArc(
            color = PinkGlow,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.44f, h * 0.46f),
            size = Size(w * 0.12f, h * 0.08f),
            style = Stroke(width = w * 0.012f, cap = StrokeCap.Round)
        )
    }
}
