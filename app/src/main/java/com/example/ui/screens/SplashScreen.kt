package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MontserratFamily
import com.example.ui.theme.SpBgPrimary
import com.example.ui.theme.SpPurpleGlow
import com.example.ui.theme.SpPurpleNeon
import com.example.ui.theme.SpPurplePrimary
import com.example.ui.theme.SpSurfaceBorder
import com.example.ui.theme.SpTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class LaunchParticle(
    val angleRad: Float,
    val startDistanceFraction: Float,
    val radiusDp: Float,
    val color: Color,
    val swirlOffset: Float
)

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val particles = remember {
        val rng = Random(42)
        val palette = listOf(SpPurplePrimary, SpPurpleNeon, SpPurpleGlow)
        List(44) { idx ->
            LaunchParticle(
                angleRad = (idx.toFloat() / 44f) * (2f * PI.toFloat()) + rng.nextFloat() * 0.25f,
                startDistanceFraction = 0.55f + rng.nextFloat() * 0.45f,
                radiusDp = 2.2f + rng.nextFloat() * 3.8f,
                color = palette[idx % palette.size],
                swirlOffset = (rng.nextFloat() - 0.5f) * 1.1f
            )
        }
    }

    val particleFade = remember { Animatable(0f) }
    val convergeProgress = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.55f) }
    val ringSweep = remember { Animatable(0f) }
    val loaderAlpha = remember { Animatable(0f) }
    val loaderProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // 0.0–0.6s: purple particles fade in on obsidian canvas
        launch {
            particleFade.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
        }
        // 0.35–1.55s: particles converge to center
        launch {
            delay(350)
            convergeProgress.animateTo(1f, tween(1200, easing = FastOutSlowInEasing))
        }
        // 1.15–1.9s: EF monogram forms
        launch {
            delay(1150)
            logoAlpha.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }
        launch {
            delay(1150)
            logoScale.animateTo(1f, tween(750, easing = FastOutSlowInEasing))
        }
        // 1.55–2.35s: neon ring sweeps around EF logo
        launch {
            delay(1550)
            ringSweep.animateTo(360f, tween(800, easing = FastOutSlowInEasing))
        }
        // 2.05–2.95s: loading indicator appears & completes
        launch {
            delay(2050)
            loaderAlpha.animateTo(1f, tween(300))
            loaderProgress.animateTo(1f, tween(800, easing = LinearEasing))
        }
        // Total ~3.0 seconds
        delay(3000)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpBgPrimary)
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f - 24.dp.toPx())
            val maxRadius = size.minDimension * 0.56f

            // Ambient purple core glow as particles converge
            val glowAlpha = (convergeProgress.value * 0.32f).coerceIn(0f, 0.32f)
            if (glowAlpha > 0.01f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(SpPurplePrimary.copy(alpha = glowAlpha), Color.Transparent),
                        center = center,
                        radius = 170.dp.toPx()
                    ),
                    radius = 170.dp.toPx(),
                    center = center
                )
            }

            // Converging purple particles
            val pAlpha = particleFade.value * (1f - (convergeProgress.value * 0.85f))
            if (pAlpha > 0.01f) {
                particles.forEach { p ->
                    val currentDist = maxRadius * p.startDistanceFraction * (1f - convergeProgress.value * 0.92f)
                    val angle = p.angleRad + p.swirlOffset * convergeProgress.value
                    val px = center.x + cos(angle) * currentDist
                    val py = center.y + sin(angle) * currentDist
                    drawCircle(
                        color = p.color.copy(alpha = pAlpha.coerceIn(0f, 1f)),
                        radius = p.radiusDp.dp.toPx(),
                        center = Offset(px, py)
                    )
                }
            }

            // Neon circular ring around EF monogram
            if (ringSweep.value > 0f) {
                val ringRadius = 66.dp.toPx()
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(SpPurplePrimary, SpPurpleNeon, SpPurpleGlow, SpPurplePrimary),
                        center = center
                    ),
                    startAngle = -90f,
                    sweepAngle = ringSweep.value,
                    useCenter = false,
                    topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                    size = Size(ringRadius * 2f, ringRadius * 2f),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
                // Soft outer neon halo
                drawArc(
                    color = SpPurpleNeon.copy(alpha = 0.25f),
                    startAngle = -90f,
                    sweepAngle = ringSweep.value,
                    useCenter = false,
                    topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                    size = Size(ringRadius * 2f, ringRadius * 2f),
                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 0.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(132.dp)
                    .offsetYWorkaround(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "EF",
                    fontFamily = MontserratFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 48.sp,
                    letterSpacing = 3.sp,
                    color = Color.White,
                    modifier = Modifier
                        .alpha(logoAlpha.value)
                        .scale(logoScale.value)
                )
            }
            Spacer(modifier = Modifier.height(26.dp))
            Column(
                modifier = Modifier.alpha(loaderAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "SmartPrice by EF",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "Умный поиск, сравнение цен и AI",
                    style = MaterialTheme.typography.bodySmall,
                    color = SpTextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { loaderProgress.value },
                    color = SpPurpleNeon,
                    trackColor = SpSurfaceBorder,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .width(180.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                )
            }
        }
    }
}

private fun Modifier.offsetYWorkaround(): Modifier = this.padding(bottom = 14.dp)
