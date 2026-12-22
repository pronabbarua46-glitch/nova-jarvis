package com.nova.jarvis.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.nova.jarvis.ui.theme.NovaBlue
import com.nova.jarvis.ui.theme.NovaCyan
import com.nova.jarvis.ui.theme.NovaMint

/** Lightweight animated core. Uses only Canvas drawing, no images, so it stays cheap on 4 GB RAM. */
@Composable
fun JarvisOrb(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "orb")
    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing)),
        label = "spin"
    )

    Canvas(modifier.size(180.dp).graphicsLayer { scaleX = pulse; scaleY = pulse }) {
        val c = center
        val r = size.minDimension / 2f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NovaCyan.copy(alpha = 0.35f), Color.Transparent),
                center = c,
                radius = r
            ),
            radius = r
        )
        drawCircle(color = NovaCyan.copy(alpha = 0.8f), radius = r * 0.42f, style = Stroke(width = 3f))
        rotate(spin, c) {
            drawArc(
                color = NovaCyan,
                startAngle = 0f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.8f, c.y - r * 0.8f),
                size = Size(r * 1.6f, r * 1.6f),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
            drawArc(
                color = NovaBlue,
                startAngle = 180f,
                sweepAngle = 80f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.6f, c.y - r * 0.6f),
                size = Size(r * 1.2f, r * 1.2f),
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )
        }
        drawCircle(color = NovaMint.copy(alpha = 0.9f), radius = r * 0.08f)
    }
}
