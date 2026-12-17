package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberDisconnected
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberNavyDeep
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun CyberPowerButton(
  isConnected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  diameter: Dp = 204.dp,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.95f else 1f,
      animationSpec = spring(dampingRatio = 0.65f, stiffness = 450f),
      label = "power_press_scale",
    )

  val ringColor by
    animateColorAsState(
      targetValue = if (isConnected) CyberCyan else CyberDisconnected,
      animationSpec = tween(300),
      label = "power_ring_color",
    )
  val dotColor by
    animateColorAsState(
      targetValue = if (isConnected) CyberGreen else CyberDisconnected,
      animationSpec = tween(300),
      label = "power_dot_color",
    )

  val infiniteTransition = rememberInfiniteTransition(label = "power_glow_anim")
  val sweepRotation by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 6000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "power_sweep_angle",
    )
  val pulseAlpha by
    infiniteTransition.animateFloat(
      initialValue = 0.30f,
      targetValue = 0.58f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1800),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "power_pulse_alpha",
    )

  val toggleDesc = stringResource(R.string.cd_power_toggle)
  val statusText =
    if (isConnected) stringResource(R.string.power_connected)
    else stringResource(R.string.power_disconnected)

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      modifier
        .size(diameter + 36.dp)
        .scale(pressScale),
  ) {
    // Outer ambient glow + glowing cyan ring + circuit board traces inside
    Canvas(modifier = Modifier.fillMaxSize()) {
      val center = Offset(size.width / 2f, size.height / 2f)
      val outerRadius = diameter.toPx() / 2f

      // Ambient halo
      val haloAlpha = if (isConnected) pulseAlpha * 0.45f else 0.12f
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(ringColor.copy(alpha = haloAlpha), Color.Transparent),
            center = center,
            radius = outerRadius + 24.dp.toPx(),
          ),
        radius = outerRadius + 24.dp.toPx(),
        center = center,
      )

      // Dark inner core gradient
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(CyberCard.copy(alpha = 0.94f), CyberNavyDeep.copy(alpha = 0.96f)),
            center = center,
            radius = outerRadius,
          ),
        radius = outerRadius,
        center = center,
      )

      // Subtle circuit board lines inside the ring
      val traceColor = ringColor.copy(alpha = if (isConnected) 0.22f else 0.11f)
      val traceWidth = 1.2.dp.toPx()
      val padRadius = 2.4.dp.toPx()
      val r = outerRadius * 0.88f

      val traces =
        listOf(
          // Left upper trace
          listOf(
            Offset(center.x - r * 0.88f, center.y - r * 0.28f),
            Offset(center.x - r * 0.56f, center.y - r * 0.28f),
            Offset(center.x - r * 0.42f, center.y - r * 0.44f),
          ),
          // Left lower trace
          listOf(
            Offset(center.x - r * 0.82f, center.y + r * 0.34f),
            Offset(center.x - r * 0.54f, center.y + r * 0.34f),
            Offset(center.x - r * 0.38f, center.y + r * 0.52f),
          ),
          // Right upper trace
          listOf(
            Offset(center.x + r * 0.88f, center.y - r * 0.28f),
            Offset(center.x + r * 0.56f, center.y - r * 0.28f),
            Offset(center.x + r * 0.42f, center.y - r * 0.44f),
          ),
          // Right lower trace
          listOf(
            Offset(center.x + r * 0.82f, center.y + r * 0.34f),
            Offset(center.x + r * 0.54f, center.y + r * 0.34f),
            Offset(center.x + r * 0.38f, center.y + r * 0.52f),
          ),
          // Top-left & top-right subtle angled pins
          listOf(
            Offset(center.x - r * 0.42f, center.y - r * 0.82f),
            Offset(center.x - r * 0.42f, center.y - r * 0.62f),
            Offset(center.x - r * 0.28f, center.y - r * 0.52f),
          ),
          listOf(
            Offset(center.x + r * 0.42f, center.y - r * 0.82f),
            Offset(center.x + r * 0.42f, center.y - r * 0.62f),
            Offset(center.x + r * 0.28f, center.y - r * 0.52f),
          ),
          // Bottom vertical/diagonal traces
          listOf(
            Offset(center.x - r * 0.26f, center.y + r * 0.86f),
            Offset(center.x - r * 0.26f, center.y + r * 0.66f),
            Offset(center.x - r * 0.16f, center.y + r * 0.56f),
          ),
          listOf(
            Offset(center.x + r * 0.26f, center.y + r * 0.86f),
            Offset(center.x + r * 0.26f, center.y + r * 0.66f),
            Offset(center.x + r * 0.16f, center.y + r * 0.56f),
          ),
        )

      traces.forEach { pts ->
        for (i in 0 until pts.lastIndex) {
          drawLine(
            color = traceColor,
            start = pts[i],
            end = pts[i + 1],
            strokeWidth = traceWidth,
            cap = StrokeCap.Round,
          )
        }
        val endPt = pts.last()
        drawCircle(
          color = traceColor.copy(alpha = traceColor.alpha * 1.6f),
          radius = padRadius,
          center = endPt,
        )
      }

      // Inner subtle dashed/thin tech ring
      drawCircle(
        color = ringColor.copy(alpha = if (isConnected) 0.24f else 0.12f),
        radius = outerRadius - 10.dp.toPx(),
        center = center,
        style = Stroke(width = 1.dp.toPx()),
      )

      // Outer glowing bloom ring
      drawCircle(
        color = ringColor.copy(alpha = if (isConnected) 0.32f else 0.12f),
        radius = outerRadius,
        center = center,
        style = Stroke(width = 8.dp.toPx()),
      )

      // Crisp primary cyan ring
      drawCircle(
        color = ringColor,
        radius = outerRadius,
        center = center,
        style = Stroke(width = 3.dp.toPx()),
      )

      // Subtle orbiting highlight arc when connected
      if (isConnected) {
        drawArc(
          color = Color.White.copy(alpha = 0.65f),
          startAngle = sweepRotation,
          sweepAngle = 48f,
          useCenter = false,
          topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
          size = androidx.compose.ui.geometry.Size(outerRadius * 2f, outerRadius * 2f),
          style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
        )
      }
    }

    // Clickable inner circle area with power icon, status text, and glowing green dot
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier
          .size(diameter)
          .clip(CircleShape)
          .clickable(
            interactionSource = interactionSource,
            indication = ripple(color = CyberCyan),
            role = Role.Button,
            onClick = onClick,
          )
          .semantics { contentDescription = toggleDesc }
          .testTag("power_toggle_button"),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.PowerSettingsNew,
          contentDescription = null,
          tint = ringColor,
          modifier = Modifier.size(34.dp),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = statusText,
          color = if (isConnected) CyberTextPrimary else CyberTextSecondary,
          fontFamily = SpaceGroteskFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          letterSpacing = 1.6.sp,
          style = MaterialTheme.typography.titleMedium,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Glowing green dot at the bottom inside the ring
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.size(18.dp),
        ) {
          if (isConnected) {
            Box(
              modifier =
                Modifier
                  .size(16.dp)
                  .clip(CircleShape)
                  .background(dotColor.copy(alpha = 0.28f)),
            )
          }
          Box(
            modifier =
              Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor),
          )
        }
      }
    }
  }
}
