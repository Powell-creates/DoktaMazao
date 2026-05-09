package com.example.doktamazao.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LiveForestBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val phase1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase1"
    )
    val phase2 by infiniteTransition.animateFloat(
        initialValue = Math.PI.toFloat(),
        targetValue = 3 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase2"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawForestBackground(phase1, phase2)
    }
}

fun DrawScope.drawForestBackground(phase1: Float, phase2: Float) {
    val w = size.width
    val h = size.height

    // Sky gradient (deep forest sky to morning mist)
    drawRect(
        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
            0f to Color(0xFF1B3A1A),   // dark forest green
            0.5f to Color(0xFF2E5A2E),
            1f to Color(0xFF4B7F3E)
        )
    )

    // Sweeping horizontal light rays
    for (i in 0..5) {
        val x = w * (0.1f + 0.15f * i) + sin(phase1 + i * 1.5f) * 60f
        drawCircle(
            color = Color(0x22FFFFFF),
            radius = 180f,
            center = Offset(x, h * 0.2f + sin(phase2 + i) * 40f)
        )
    }

    // Rolling hills (Kenyan highlands feel)
    val hills = Path().apply {
        moveTo(0f, h * 0.85f)
        cubicTo(
            w * 0.3f, h * (0.7f + sin(phase1) * 0.05f),
            w * 0.7f, h * (0.75f + sin(phase2) * 0.04f),
            w, h * 0.8f
        )
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(
        path = hills,
        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
            colors = listOf(Color(0xFF2E5A2E), Color(0xFF1B3A1A)),
            startY = h * 0.7f,
            endY = h
        )
    )

    // Acacia tree silhouettes (African savanna hint)
    repeat(4) { i ->
        val x = w * (0.1f + i * 0.22f)
        val y = h * (0.78f + sin(phase2 + i * 2f) * 0.02f)
        drawAcacia(x, y, size = 80f + i * 15f)
    }
}

fun DrawScope.drawAcacia(x: Float, y: Float, size: Float) {
    val trunkColor = Color(0xFF1A1A1A)
    val leafColor = Color(0xFF1D3624)
    // Trunk
    drawLine(trunkColor, Offset(x, y), Offset(x, y - size * 0.5f), strokeWidth = 4f)
    // Branches and canopy
    for (angle in listOf(-0.4f, 0f, 0.4f)) {
        val branchEndX = x + sin(angle) * size * 0.4f
        val branchEndY = y - size * 0.5f - cos(angle) * size * 0.2f
        drawLine(trunkColor, Offset(x, y - size * 0.5f), Offset(branchEndX, branchEndY), strokeWidth = 2f)
        // Small leaf clusters
        drawCircle(leafColor, radius = size * 0.15f, center = Offset(branchEndX, branchEndY - size * 0.1f))
        drawCircle(leafColor, radius = size * 0.1f, center = Offset(branchEndX + 5f, branchEndY - size * 0.05f))
    }
}