package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyanBright
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyGlass
import com.example.ui.theme.NavyGlassBorder
import com.example.ui.theme.NavyGlassSubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent

/** Full-bleed atmospheric deep navy gradient with subtle cyan, electric blue & violet glows. */
fun Modifier.techAtmosphereBackground(): Modifier = this.drawBehind {
  drawRect(
    brush = Brush.verticalGradient(
      colors = listOf(NavyAbyss, NavyDeep, Color(0xFF070F26)),
    ),
  )
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(ElectricBlue.copy(alpha = 0.20f), Color.Transparent),
      center = Offset(size.width * 0.85f, size.height * 0.08f),
      radius = size.maxDimension * 0.48f,
    ),
    radius = size.maxDimension * 0.48f,
    center = Offset(size.width * 0.85f, size.height * 0.08f),
  )
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(VioletAccent.copy(alpha = 0.16f), Color.Transparent),
      center = Offset(size.width * 0.12f, size.height * 0.45f),
      radius = size.maxDimension * 0.42f,
    ),
    radius = size.maxDimension * 0.42f,
    center = Offset(size.width * 0.12f, size.height * 0.45f),
  )
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(CyanBright.copy(alpha = 0.10f), Color.Transparent),
      center = Offset(size.width * 0.78f, size.height * 0.86f),
      radius = size.maxDimension * 0.36f,
    ),
    radius = size.maxDimension * 0.36f,
    center = Offset(size.width * 0.78f, size.height * 0.86f),
  )
}

@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 20.dp,
  highlighted: Boolean = false,
  accentColor: Color = CyanBright,
  contentPadding: Dp = 16.dp,
  content: @Composable ColumnScope.() -> Unit,
) {
  val shape = RoundedCornerShape(cornerRadius)
  val borderBrush = if (highlighted) {
    Brush.linearGradient(
      colors = listOf(accentColor.copy(alpha = 0.85f), VioletAccent.copy(alpha = 0.55f)),
    )
  } else {
    Brush.linearGradient(
      colors = listOf(NavyGlassBorder, NavyGlassSubtleBorder),
    )
  }
  val fillBrush = if (highlighted) {
    Brush.verticalGradient(
      colors = listOf(accentColor.copy(alpha = 0.14f), NavyGlass),
    )
  } else {
    Brush.verticalGradient(
      colors = listOf(Color(0xD8111E3A), Color(0xC2091225)),
    )
  }

  Column(
    modifier = modifier
      .clip(shape)
      .background(brush = fillBrush)
      .border(width = if (highlighted) 1.5.dp else 1.dp, brush = borderBrush, shape = shape)
      .padding(contentPadding),
    content = content,
  )
}

@Composable
fun SectionHeader(
  title: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  accentColor: Color = CyanBright,
  trailing: @Composable (() -> Unit)? = null,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier
          .size(30.dp)
          .clip(RoundedCornerShape(9.dp))
          .background(accentColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(18.dp),
        )
      }
      Spacer(Modifier.width(10.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
      )
    }
    trailing?.invoke()
  }
}

@Composable
fun SpecRow(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  monospaceValue: Boolean = false,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = TextSecondary,
      modifier = Modifier
        .weight(0.42f)
        .padding(end = 8.dp),
    )
    Text(
      text = value,
      style = if (monospaceValue) {
        MaterialTheme.typography.labelMedium.copy(color = TextPrimary)
      } else {
        MaterialTheme.typography.bodyMedium.copy(
          color = TextPrimary,
          fontWeight = FontWeight.Medium,
        )
      },
      modifier = Modifier.weight(0.58f),
      maxLines = 3,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun StatusPill(
  text: String,
  color: Color,
  icon: ImageVector? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = color.copy(alpha = 0.15f),
    border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = color,
          modifier = Modifier.size(13.dp),
        )
      } else {
        Box(
          modifier = Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(color),
        )
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun UsageGradientBar(
  fraction: Float,
  startColor: Color = ElectricBlue,
  endColor: Color = CyanBright,
  modifier: Modifier = Modifier,
) {
  val clamped = fraction.coerceIn(0f, 1f)
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(10.dp)
      .clip(RoundedCornerShape(50))
      .background(Color(0x28FFFFFF)),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth(clamped.coerceAtLeast(0.02f))
        .height(10.dp)
        .clip(RoundedCornerShape(50))
        .background(Brush.horizontalGradient(listOf(startColor, endColor))),
    )
  }
}

/** Animated pulsing concentric signal wave graphic for the Network Mode hero card. */
@Composable
fun SignalRadarPulse(
  isActive: Boolean,
  accentColor: Color = CyanBright,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "signal_radar")
  val pulse by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "pulse_progress",
  )

  Canvas(modifier = modifier) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2f

    // Static guide rings
    drawCircle(
      color = accentColor.copy(alpha = 0.14f),
      radius = maxRadius * 0.92f,
      center = center,
      style = Stroke(width = 1.5.dp.toPx()),
    )
    drawCircle(
      color = accentColor.copy(alpha = 0.22f),
      radius = maxRadius * 0.62f,
      center = center,
      style = Stroke(width = 1.5.dp.toPx()),
    )

    if (isActive) {
      val r1 = maxRadius * (0.28f + 0.68f * pulse)
      val alpha1 = (1f - pulse).coerceIn(0f, 1f) * 0.55f
      drawCircle(
        color = accentColor.copy(alpha = alpha1),
        radius = r1,
        center = center,
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
      )

      val p2 = (pulse + 0.5f) % 1f
      val r2 = maxRadius * (0.28f + 0.68f * p2)
      val alpha2 = (1f - p2).coerceIn(0f, 1f) * 0.40f
      drawCircle(
        color = VioletAccent.copy(alpha = alpha2),
        radius = r2,
        center = center,
        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
      )
    }

    // Core glowing node
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(accentColor.copy(alpha = 0.90f), ElectricBlue.copy(alpha = 0.25f)),
        center = center,
        radius = maxRadius * 0.34f,
      ),
      radius = maxRadius * 0.30f,
      center = center,
    )
  }
}
