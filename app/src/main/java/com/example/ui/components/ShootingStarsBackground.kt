package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import com.example.ui.theme.CyberCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Immutable
private data class AmbientStar(
  val normX: Float,
  val normY: Float,
  val radiusPx: Float,
  val alpha: Float,
  val isCyan: Boolean,
)

@Immutable
private data class ShootingStarSpec(
  val startNormX: Float,
  val startNormY: Float,
  val travelNorm: Float,
  val angleDegrees: Float,
  val tailFraction: Float,
  val startTimeSec: Float,
  val durationSec: Float,
  val peakAlpha: Float,
  val strokeWidthDp: Float,
  val cyanTint: Boolean,
)

private const val CYCLE_DURATION_SEC = 18f

private val AMBIENT_STARS =
  listOf(
    AmbientStar(0.08f, 0.06f, 2.0f, 0.22f, false),
    AmbientStar(0.22f, 0.14f, 1.6f, 0.20f, true),
    AmbientStar(0.39f, 0.05f, 1.8f, 0.18f, false),
    AmbientStar(0.57f, 0.11f, 2.2f, 0.24f, true),
    AmbientStar(0.74f, 0.07f, 1.7f, 0.20f, false),
    AmbientStar(0.89f, 0.15f, 2.0f, 0.22f, true),
    AmbientStar(0.14f, 0.30f, 1.5f, 0.14f, true),
    AmbientStar(0.82f, 0.34f, 1.8f, 0.16f, false),
    AmbientStar(0.30f, 0.48f, 1.5f, 0.12f, false),
    AmbientStar(0.68f, 0.56f, 1.6f, 0.13f, true),
    AmbientStar(0.11f, 0.68f, 1.8f, 0.14f, false),
    AmbientStar(0.88f, 0.72f, 1.6f, 0.15f, true),
    AmbientStar(0.46f, 0.84f, 1.5f, 0.12f, false),
    AmbientStar(0.77f, 0.90f, 1.9f, 0.14f, true),
  )

// Staggered occasional shooting stars with calm pauses between streaks.
private val SHOOTING_STARS =
  listOf(
    ShootingStarSpec(
      startNormX = 0.06f,
      startNormY = 0.04f,
      travelNorm = 0.62f,
      angleDegrees = 33f,
      tailFraction = 0.30f,
      startTimeSec = 0.6f,
      durationSec = 1.45f,
      peakAlpha = 0.85f,
      strokeWidthDp = 1.8f,
      cyanTint = true,
    ),
    ShootingStarSpec(
      startNormX = 0.48f,
      startNormY = 0.02f,
      travelNorm = 0.54f,
      angleDegrees = 38f,
      tailFraction = 0.26f,
      startTimeSec = 4.2f,
      durationSec = 1.25f,
      peakAlpha = 0.72f,
      strokeWidthDp = 1.4f,
      cyanTint = false,
    ),
    ShootingStarSpec(
      startNormX = -0.04f,
      startNormY = 0.26f,
      travelNorm = 0.68f,
      angleDegrees = 31f,
      tailFraction = 0.32f,
      startTimeSec = 7.9f,
      durationSec = 1.55f,
      peakAlpha = 0.78f,
      strokeWidthDp = 1.6f,
      cyanTint = true,
    ),
    ShootingStarSpec(
      startNormX = 0.32f,
      startNormY = 0.18f,
      travelNorm = 0.58f,
      angleDegrees = 35f,
      tailFraction = 0.28f,
      startTimeSec = 11.4f,
      durationSec = 1.35f,
      peakAlpha = 0.68f,
      strokeWidthDp = 1.3f,
      cyanTint = false,
    ),
    ShootingStarSpec(
      startNormX = 0.18f,
      startNormY = 0.46f,
      travelNorm = 0.60f,
      angleDegrees = 34f,
      tailFraction = 0.28f,
      startTimeSec = 14.8f,
      durationSec = 1.40f,
      peakAlpha = 0.74f,
      strokeWidthDp = 1.5f,
      cyanTint = true,
    ),
  )

/**
 * Lightweight, non-interactive diagonal shooting stars layer rendered behind app content.
 * Uses a single infinite clock float so only active streaks are drawn each frame.
 */
@Composable
fun ShootingStarsBackground(modifier: Modifier = Modifier) {
  val transition = rememberInfiniteTransition(label = "shooting_stars_clock")
  val timeSec by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = CYCLE_DURATION_SEC,
      animationSpec =
        infiniteRepeatable(
          animation =
            tween(
              durationMillis = (CYCLE_DURATION_SEC * 1000f).toInt(),
              easing = LinearEasing,
            ),
          repeatMode = RepeatMode.Restart,
        ),
      label = "shooting_stars_time",
    )

  Canvas(modifier = modifier) {
    val width = size.width
    val height = size.height
    if (width <= 0f || height <= 0f) return@Canvas

    val densityScale = density
    val span = maxOf(width, height)

    // Subtle static ambient stars in the deep navy backdrop
    for (star in AMBIENT_STARS) {
      drawCircle(
        color = (if (star.isCyan) CyberCyan else Color.White).copy(alpha = star.alpha),
        radius = star.radiusPx * densityScale * 0.55f,
        center = Offset(star.normX * width, star.normY * height),
      )
    }

    // Active diagonal shooting stars with glowing cyan & white trails
    for (spec in SHOOTING_STARS) {
      val localTime = timeSec - spec.startTimeSec
      if (localTime < 0f || localTime > spec.durationSec) continue

      val progress = (localTime / spec.durationSec).coerceIn(0f, 1f)
      // Smooth fade-in and fade-out envelope so stars glide in/out naturally
      val alphaEnvelope = sin(progress * PI).toFloat().coerceIn(0f, 1f)
      val effectiveAlpha = spec.peakAlpha * alphaEnvelope
      if (effectiveAlpha <= 0.01f) continue

      val angleRad = spec.angleDegrees * (PI / 180.0)
      val dirX = cos(angleRad).toFloat()
      val dirY = sin(angleRad).toFloat()

      val totalDistance = spec.travelNorm * span
      val headDistance = progress * totalDistance
      val tailLength =
        (spec.tailFraction * totalDistance * (0.45f + 0.55f * alphaEnvelope))
          .coerceAtMost(headDistance + totalDistance * 0.08f)

      val originX = spec.startNormX * width
      val originY = spec.startNormY * height

      val head = Offset(originX + dirX * headDistance, originY + dirY * headDistance)
      val tail = Offset(head.x - dirX * tailLength, head.y - dirY * tailLength)

      val primaryColor = if (spec.cyanTint) CyberCyan else Color.White
      val glowColor = if (spec.cyanTint) CyberCyan else CyberCyan.copy(alpha = 0.85f)
      val baseStroke = spec.strokeWidthDp * densityScale

      // Soft outer cyan glow trail
      drawLine(
        brush =
          Brush.linearGradient(
            colors =
              listOf(
                Color.Transparent,
                glowColor.copy(alpha = effectiveAlpha * 0.14f),
                glowColor.copy(alpha = effectiveAlpha * 0.42f),
              ),
            start = tail,
            end = head,
          ),
        start = tail,
        end = head,
        strokeWidth = baseStroke * 3.4f,
        cap = StrokeCap.Round,
      )

      // Crisp inner cyan/white streak
      drawLine(
        brush =
          Brush.linearGradient(
            colors =
              listOf(
                Color.Transparent,
                primaryColor.copy(alpha = effectiveAlpha * 0.45f),
                Color.White.copy(alpha = effectiveAlpha * 0.95f),
              ),
            start = tail,
            end = head,
          ),
        start = tail,
        end = head,
        strokeWidth = baseStroke,
        cap = StrokeCap.Round,
      )

      // Glowing star head halo & crisp white core
      drawCircle(
        color = glowColor.copy(alpha = effectiveAlpha * 0.30f),
        radius = baseStroke * 3.8f,
        center = head,
      )
      drawCircle(
        color = Color.White.copy(alpha = effectiveAlpha),
        radius = baseStroke * 1.15f,
        center = head,
      )
    }
  }
}
