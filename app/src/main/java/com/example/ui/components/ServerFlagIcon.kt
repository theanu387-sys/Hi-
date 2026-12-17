package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.FlagCode
import com.example.ui.theme.CyberCardBorder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ServerFlagIcon(
  flagCode: FlagCode,
  modifier: Modifier = Modifier,
  size: Dp = 36.dp,
) {
  Canvas(
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .border(1.dp, CyberCardBorder, CircleShape)
  ) {
    val w = this.size.width
    val h = this.size.height
    when (flagCode) {
      FlagCode.SG -> drawSingaporeFlag(w, h)
      FlagCode.JP -> {
        drawRect(color = Color.White, size = this.size)
        drawCircle(
          color = Color(0xFFBC002D),
          radius = w * 0.27f,
          center = Offset(w * 0.5f, h * 0.5f),
        )
      }
      FlagCode.DE -> {
        drawRect(color = Color(0xFF111111), size = Size(w, h / 3f))
        drawRect(
          color = Color(0xFFDD0000),
          topLeft = Offset(0f, h / 3f),
          size = Size(w, h / 3f),
        )
        drawRect(
          color = Color(0xFFFFCE00),
          topLeft = Offset(0f, 2f * h / 3f),
          size = Size(w, h / 3f + 1f),
        )
      }
      FlagCode.NL -> {
        drawRect(color = Color(0xFFAE1C28), size = Size(w, h / 3f))
        drawRect(
          color = Color.White,
          topLeft = Offset(0f, h / 3f),
          size = Size(w, h / 3f),
        )
        drawRect(
          color = Color(0xFF21468B),
          topLeft = Offset(0f, 2f * h / 3f),
          size = Size(w, h / 3f + 1f),
        )
      }
      FlagCode.CH -> {
        drawRect(color = Color(0xFFD52B1E), size = this.size)
        drawRect(
          color = Color.White,
          topLeft = Offset(w * 0.41f, h * 0.22f),
          size = Size(w * 0.18f, h * 0.56f),
        )
        drawRect(
          color = Color.White,
          topLeft = Offset(w * 0.22f, h * 0.41f),
          size = Size(w * 0.56f, h * 0.18f),
        )
      }
      FlagCode.GB -> {
        drawRect(color = Color(0xFF012169), size = this.size)
        drawLine(
          color = Color.White,
          start = Offset(0f, 0f),
          end = Offset(w, h),
          strokeWidth = w * 0.16f,
        )
        drawLine(
          color = Color.White,
          start = Offset(w, 0f),
          end = Offset(0f, h),
          strokeWidth = w * 0.16f,
        )
        drawLine(
          color = Color(0xFFC8102E),
          start = Offset(0f, 0f),
          end = Offset(w, h),
          strokeWidth = w * 0.08f,
        )
        drawLine(
          color = Color(0xFFC8102E),
          start = Offset(w, 0f),
          end = Offset(0f, h),
          strokeWidth = w * 0.08f,
        )
        drawRect(
          color = Color.White,
          topLeft = Offset(w * 0.39f, 0f),
          size = Size(w * 0.22f, h),
        )
        drawRect(
          color = Color.White,
          topLeft = Offset(0f, h * 0.39f),
          size = Size(w, h * 0.22f),
        )
        drawRect(
          color = Color(0xFFC8102E),
          topLeft = Offset(w * 0.43f, 0f),
          size = Size(w * 0.14f, h),
        )
        drawRect(
          color = Color(0xFFC8102E),
          topLeft = Offset(0f, h * 0.43f),
          size = Size(w, h * 0.14f),
        )
      }
      FlagCode.US -> {
        val stripeH = h / 7f
        for (i in 0 until 7) {
          drawRect(
            color = if (i % 2 == 0) Color(0xFFB22234) else Color.White,
            topLeft = Offset(0f, i * stripeH),
            size = Size(w, stripeH + 0.5f),
          )
        }
        drawRect(
          color = Color(0xFF3C3B6E),
          topLeft = Offset.Zero,
          size = Size(w * 0.52f, stripeH * 4f),
        )
        for (row in 0..2) {
          for (col in 0..2) {
            drawCircle(
              color = Color.White,
              radius = w * 0.028f,
              center = Offset(w * (0.12f + col * 0.14f), h * (0.12f + row * 0.15f)),
            )
          }
        }
      }
      FlagCode.AU -> {
        drawRect(color = Color(0xFF00008B), size = this.size)
        // Union Jack corner accent
        drawRect(
          color = Color.White,
          topLeft = Offset(w * 0.21f, 0f),
          size = Size(w * 0.10f, h * 0.5f),
        )
        drawRect(
          color = Color.White,
          topLeft = Offset(0f, h * 0.20f),
          size = Size(w * 0.5f, h * 0.10f),
        )
        drawRect(
          color = Color(0xFFFF0000),
          topLeft = Offset(w * 0.23f, 0f),
          size = Size(w * 0.06f, h * 0.5f),
        )
        drawRect(
          color = Color(0xFFFF0000),
          topLeft = Offset(0f, h * 0.22f),
          size = Size(w * 0.5f, h * 0.06f),
        )
        // Commonwealth + Southern Cross stars
        listOf(
          0.26f to 0.72f,
          0.74f to 0.26f,
          0.83f to 0.45f,
          0.70f to 0.52f,
          0.76f to 0.76f,
        ).forEach { (sx, sy) ->
          drawCircle(
            color = Color.White,
            radius = w * 0.048f,
            center = Offset(w * sx, h * sy),
          )
        }
      }
    }
  }
}

private fun DrawScope.drawSingaporeFlag(w: Float, h: Float) {
  val sgRed = Color(0xFFEF3340)
  drawRect(color = sgRed, topLeft = Offset.Zero, size = Size(w, h * 0.5f))
  drawRect(color = Color.White, topLeft = Offset(0f, h * 0.5f), size = Size(w, h * 0.5f))

  // Crescent moon in top-left
  val moonCenter = Offset(w * 0.30f, h * 0.26f)
  drawCircle(color = Color.White, radius = w * 0.145f, center = moonCenter)
  drawCircle(color = sgRed, radius = w * 0.125f, center = Offset(w * 0.345f, h * 0.26f))

  // Five stars arranged in a circle
  val starCenter = Offset(w * 0.41f, h * 0.26f)
  val orbit = w * 0.085f
  for (i in 0 until 5) {
    val angle = (-PI / 2.0) + (2.0 * PI * i / 5.0)
    val cx = starCenter.x + (orbit * cos(angle)).toFloat()
    val cy = starCenter.y + (orbit * sin(angle)).toFloat()
    drawStar(center = Offset(cx, cy), outerRadius = w * 0.032f, color = Color.White)
  }
}

private fun DrawScope.drawStar(center: Offset, outerRadius: Float, color: Color) {
  val innerRadius = outerRadius * 0.42f
  val path = Path()
  for (i in 0 until 10) {
    val r = if (i % 2 == 0) outerRadius else innerRadius
    val angle = (-PI / 2.0) + (PI * i / 5.0)
    val x = center.x + (r * cos(angle)).toFloat()
    val y = center.y + (r * sin(angle)).toFloat()
    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  path.close()
  drawPath(path = path, color = color)
}
