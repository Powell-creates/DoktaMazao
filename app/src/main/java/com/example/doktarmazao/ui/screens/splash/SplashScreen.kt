package com.example.doktamazao.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    // Animation values
    val infiniteTransition = rememberInfiniteTransition(label = "rainforest")
    val lightPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Restart),
        label = "lightPhase"
    )
    val butterflyX by infiniteTransition.animateFloat(
        initialValue = -0.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Restart),
        label = "butterflyX"
    )
    val butterflyY by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(tween(3000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "butterflyY"
    )

    // Alpha animations for the text reveal
    val textAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "textAlpha"
    )

    // Navigation timer
    LaunchedEffect(Unit) {
        delay(3000) // 3 seconds of rainforest magic
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A2F1B)), // deepest jungle green
        contentAlignment = Alignment.Center
    ) {
        // Rainforest Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // ── 1. Background foliage layers (dark to light green) ──
            val bgBrush = Brush.verticalGradient(
                0.0f to Color(0xFF0A2F1B),
                0.4f to Color(0xFF144D29),
                0.7f to Color(0xFF1B5E20),
                1.0f to Color(0xFF2E7D32)
            )
            drawRect(brush = bgBrush, size = Size(w, h))

            // ── 2. Misty light rays (god rays) ──
            for (i in 0..4) {
                val rayX = w * (0.2f + i * 0.15f)
                val rayWidth = w * 0.12f
                val rayHeight = h * 0.6f
                val alpha = 0.15f + 0.1f * sin(lightPhase + i * 1.2f)
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = alpha),
                        1.0f to Color.Transparent
                    ),
                    topLeft = Offset(rayX - rayWidth / 2, 0f),
                    size = Size(rayWidth, rayHeight)
                )
            }

            // ── 3. Giant rainforest leaves (Monstera-like) ──
            // left leaf
            drawFernLeaf(w * 0.2f, h * 0.7f, h * 0.3f, -0.3f, lightPhase)
            // right leaf
            drawFernLeaf(w * 0.8f, h * 0.65f, h * 0.35f, 0.4f, lightPhase + 1f)
            // top leaf
            drawFernLeaf(w * 0.5f, h * 0.15f, h * 0.2f, 0.1f, lightPhase + 2f)

            // ── 4. Vines hanging from top ──
            for (i in 0..5) {
                val vineX = w * (0.1f + i * 0.15f)
                val vineY = 0f
                drawLine(
                    color = Color(0xFF1B5E20),
                    start = Offset(vineX, vineY),
                    end = Offset(vineX + sin(lightPhase + i) * 20f, h * 0.3f),
                    strokeWidth = 3f
                )
                // small leaves along vine
                drawCircle(
                    color = Color(0xFF2E7D32),
                    radius = 6f,
                    center = Offset(vineX + 10f, h * 0.12f)
                )
            }

            // ── 5. Exotic butterfly (colorful) ──
            val bflyCenter = Offset(w * butterflyX, h * butterflyY)
            drawButterfly(bflyCenter.x, bflyCenter.y, h * 0.04f, lightPhase)

            // ── 6. Falling leaves/particles ──
            repeat(12) { i ->
                val leafX = w * (i / 12f + sin(lightPhase * 0.7f + i) * 0.1f)
                val leafY = h * (0.3f + (i % 4) * 0.15f + cos(lightPhase * 0.5f + i) * 0.05f)
                drawCircle(
                    color = Color(0xFF388E3C).copy(alpha = 0.7f),
                    radius = 4f,
                    center = Offset(leafX, leafY)
                )
            }
        }

        // ── App name text (animated opacity) ──
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 48.dp)
        ) {
            Text(
                text = "Dokta Mazao",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = textAlpha),
                // Give the text a warm golden glow by using a slight shadow or draw on canvas? Actually Text composable doesn't support glow, so we'll use a separate Box with Canvas behind the text? Not needed, we trust the plain color on dark background is fine.
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Your Crop Doctor",
                fontSize = 18.sp,
                color = Color(0xFFFFD700).copy(alpha = textAlpha),
            )
        }
    }
}

// Helper to draw a large tropical leaf shape
fun DrawScope.drawFernLeaf(centerX: Float, centerY: Float, size: Float, angleOffset: Float, phase: Float) {
    val path = Path()
    // draw a series of connected ovals or a custom shape. Simple version: a curved leaf.
    val leafLength = size * 0.7f
    val leafWidth = size * 0.25f
    // start at stem base
    val stemX = centerX
    val stemY = centerY
    val tipX = centerX + cos(angleOffset + phase * 0.2f) * leafLength
    val tipY = centerY - leafLength * 0.8f
    // control points for a simple bezier leaf shape
    path.moveTo(stemX, stemY - leafWidth * 0.5f)
    path.quadraticBezierTo(
        centerX + leafLength * 0.6f, stemY - leafWidth * 0.2f,
        tipX, tipY
    )
    path.lineTo(stemX + leafWidth * 0.5f, stemY) // this is a rough shape, maybe not perfect leaf but ok
    // Actually let's just draw several overlapping ellipses to simulate a monstera leaf.
    val leafColor = Color(0xFF2E7D32)
    for (i in 0..4) {
        val angle = angleOffset + i * 0.3f + phase * 0.1f
        val lx = centerX + cos(angle) * leafLength * 0.3f
        val ly = centerY - sin(angle) * leafLength * 0.3f
        drawOval(
            color = leafColor,
            topLeft = Offset(lx - leafWidth * 0.3f, ly - leafWidth * 0.4f),
            size = Size(leafWidth * 0.6f, leafWidth * 0.8f)
        )
    }
}

// Draw a colorful butterfly
fun DrawScope.drawButterfly(x: Float, y: Float, size: Float, phase: Float) {
    val wingLength = size
    val wingHeight = size * 0.6f
    // left upper wing
    drawOval(
        color = Color(0xFFE65100).copy(alpha = 0.9f),
        topLeft = Offset(x - wingLength * 0.8f, y - wingHeight),
        size = Size(wingLength * 0.6f, wingHeight)
    )
    // left lower wing
    drawOval(
        color = Color(0xFFFFD700).copy(alpha = 0.8f),
        topLeft = Offset(x - wingLength * 0.6f, y),
        size = Size(wingLength * 0.4f, wingHeight * 0.7f)
    )
    // right upper wing
    drawOval(
        color = Color(0xFFE65100).copy(alpha = 0.9f),
        topLeft = Offset(x + wingLength * 0.2f, y - wingHeight),
        size = Size(wingLength * 0.6f, wingHeight)
    )
    // right lower wing
    drawOval(
        color = Color(0xFFFFD700).copy(alpha = 0.8f),
        topLeft = Offset(x + wingLength * 0.2f, y),
        size = Size(wingLength * 0.4f, wingHeight * 0.7f)
    )
    // body
    drawLine(
        color = Color.Black,
        start = Offset(x, y - wingHeight * 0.3f),
        end = Offset(x, y + wingHeight * 0.3f),
        strokeWidth = 2f
    )
}