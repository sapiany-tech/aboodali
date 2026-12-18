package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val NetworkDarkColorScheme = darkColorScheme(
  primary = ElectricBlue,
  onPrimary = TextPrimary,
  primaryContainer = NavyElevated,
  onPrimaryContainer = CyanSoft,
  secondary = CyanBright,
  onSecondary = NavyAbyss,
  secondaryContainer = Color(0xFF0E2B44),
  onSecondaryContainer = CyanSoft,
  tertiary = VioletAccent,
  onTertiary = TextPrimary,
  tertiaryContainer = Color(0xFF23184A),
  onTertiaryContainer = VioletSoft,
  background = NavyDeep,
  onBackground = TextPrimary,
  surface = NavySurface,
  onSurface = TextPrimary,
  surfaceVariant = NavyElevated,
  onSurfaceVariant = TextSecondary,
  outline = NavyGlassSubtleBorder,
  outlineVariant = NavyGlassBorder,
  error = AlertRed,
  onError = TextPrimary,
  errorContainer = AlertRedBg,
  onErrorContainer = Color(0xFFFCA5A5),
)

private val NetworkShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NetworkModeTheme(
  isArabic: Boolean,
  content: @Composable () -> Unit,
) {
  val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
  CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
    MaterialTheme(
      colorScheme = NetworkDarkColorScheme,
      typography = buildAppTypography(isArabic),
      shapes = NetworkShapes,
      content = content,
    )
  }
}
