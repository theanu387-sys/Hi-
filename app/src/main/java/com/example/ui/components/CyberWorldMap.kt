package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberDisconnected
import com.example.ui.theme.CyberGreen

private data class MapPolygon(val points: List<Pair<Float, Float>>)

private val WorldContinentPolygons =
  listOf(
    // North America
    MapPolygon(
      listOf(
        0.07f to 0.22f,
        0.13f to 0.16f,
        0.25f to 0.15f,
        0.34f to 0.20f,
        0.33f to 0.30f,
        0.29f to 0.38f,
        0.24f to 0.45f,
        0.21f to 0.50f,
        0.17f to 0.46f,
        0.14f to 0.36f,
        0.10f to 0.30f,
      )
    ),
    // Greenland
    MapPolygon(
      listOf(
        0.35f to 0.08f,
        0.43f to 0.07f,
        0.45f to 0.15f,
        0.38f to 0.18f,
      )
    ),
    // South America
    MapPolygon(
      listOf(
        0.24f to 0.53f,
        0.31f to 0.54f,
        0.36f to 0.62f,
        0.34f to 0.72f,
        0.29f to 0.84f,
        0.25f to 0.88f,
        0.23f to 0.76f,
        0.22f to 0.63f,
      )
    ),
    // Europe
    MapPolygon(
      listOf(
        0.46f to 0.23f,
        0.53f to 0.17f,
        0.59f to 0.18f,
        0.59f to 0.33f,
        0.54f to 0.37f,
        0.47f to 0.36f,
        0.45f to 0.30f,
      )
    ),
    // Africa
    MapPolygon(
      listOf(
        0.45f to 0.40f,
        0.55f to 0.40f,
        0.61f to 0.47f,
        0.62f to 0.56f,
        0.57f to 0.72f,
        0.53f to 0.77f,
        0.49f to 0.70f,
        0.48f to 0.56f,
        0.43f to 0.50f,
      )
    ),
    // Asia
    MapPolygon(
      listOf(
        0.59f to 0.18f,
        0.74f to 0.15f,
        0.88f to 0.19f,
        0.92f to 0.28f,
        0.86f to 0.38f,
        0.82f to 0.47f,
        0.77f to 0.55f,
        0.71f to 0.54f,
        0.66f to 0.46f,
        0.60f to 0.42f,
        0.58f to 0.32f,
      )
    ),
    // Southeast Asia / Maritime Islands
    MapPolygon(
      listOf(
        0.75f to 0.57f,
        0.83f to 0.57f,
        0.85f to 0.64f,
        0.76f to 0.64f,
      )
    ),
    // Japan
    MapPolygon(
      listOf(
        0.85f to 0.34f,
        0.88f to 0.33f,
        0.88f to 0.42f,
        0.85f to 0.42f,
      )
    ),
    // Australia
    MapPolygon(
      listOf(
        0.79f to 0.70f,
        0.89f to 0.69f,
        0.93f to 0.78f,
        0.89f to 0.86f,
        0.79f to 0.83f,
        0.77f to 0.76f,
      )
    ),
  )

private fun isInsidePolygon(x: Float, y: Float, poly: List<Pair<Float, Float>>): Boolean {
  var inside = false
  var j = poly.lastIndex
  for (i in poly.indices) {
    val xi = poly[i].first
    val yi = poly[i].second
    val xj = poly[j].first
    val yj = poly[j].second
    val intersect = ((yi > y) != (yj > y)) && (x < (xj - xi) * (y - yi) / (yj - yi + 1e-6f) + xi)
    if (intersect) inside = !inside
    j = i
  }
  return inside
}

@Composable
fun CyberWorldMap(
  isConnected: Boolean,
  nodeNormX: Float,
  nodeNormY: Float,
  modifier: Modifier = Modifier,
  accentColor: Color = CyberCyan,
  nodeColor: Color = CyberGreen,
  mutedColor: Color = CyberDisconnected,
) {
  val mapDots = remember {
    buildList {
      val cols = 52
      val rows = 26
      for (r in 0 until rows) {
        for (c in 0 until cols) {
          val nx = (c + 0.5f) / cols
          val ny = (r + 0.5f) / rows
          if (WorldContinentPolygons.any { isInsidePolygon(nx, ny, it.points) }) {
            add(nx to ny)
          }
        }
      }
    }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "world_map_pulse")
  val pulseProgress by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 2400, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "beacon_pulse",
    )

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height

    // Subtle atmospheric radial glow behind the dotted map
    val mapGlowColor = if (isConnected) accentColor.copy(alpha = 0.14f) else mutedColor.copy(alpha = 0.06f)
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(mapGlowColor, Color.Transparent),
          center = Offset(w * 0.5f, h * 0.48f),
          radius = w * 0.62f,
        ),
      radius = w * 0.62f,
      center = Offset(w * 0.5f, h * 0.48f),
    )

    val dotColor = if (isConnected) accentColor else mutedColor
    val dotRadius = (w / 210f).coerceIn(1.6f, 3.0f)

    // Render glowing cyan dotted world map
    mapDots.forEach { (nx, ny) ->
      val px = nx * w
      val py = ny * h
      val distSq = (nx - nodeNormX) * (nx - nodeNormX) + (ny - nodeNormY) * (ny - nodeNormY)
      val proximityBoost = if (distSq < 0.015f && isConnected) 0.55f else 0.28f
      if (isConnected) {
        drawCircle(
          color = dotColor.copy(alpha = 0.14f),
          radius = dotRadius * 2.2f,
          center = Offset(px, py),
        )
      }
      drawCircle(
        color = dotColor.copy(alpha = if (isConnected) proximityBoost else 0.18f),
        radius = dotRadius,
        center = Offset(px, py),
      )
    }

    // Active server beacon on the map
    val beaconCenter = Offset(nodeNormX * w, nodeNormY * h)
    val beaconColor = if (isConnected) nodeColor else accentColor.copy(alpha = 0.45f)

    if (isConnected) {
      val ringRadius = (8.dp.toPx()) + pulseProgress * 18.dp.toPx()
      drawCircle(
        color = beaconColor.copy(alpha = (1f - pulseProgress) * 0.65f),
        radius = ringRadius,
        center = beaconCenter,
        style = Stroke(width = 1.5.dp.toPx()),
      )
    }

    drawCircle(
      color = beaconColor.copy(alpha = 0.28f),
      radius = 7.dp.toPx(),
      center = beaconCenter,
    )
    drawCircle(
      color = beaconColor,
      radius = 3.5.dp.toPx(),
      center = beaconCenter,
    )
  }
}
