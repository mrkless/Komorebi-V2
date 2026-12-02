package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val MeadowLightColorScheme =
  lightColorScheme(
    primary = MeadowSagePrimary,
    onPrimary = MeadowCardSurface,
    primaryContainer = MeadowSageContainer,
    onPrimaryContainer = MeadowSageDeep,
    secondary = MeadowSkySecondary,
    onSecondary = MeadowCardSurface,
    secondaryContainer = MeadowSkyContainer,
    onSecondaryContainer = MeadowSkyDeep,
    tertiary = MeadowButterTertiary,
    onTertiary = MeadowCardSurface,
    tertiaryContainer = MeadowButterContainer,
    onTertiaryContainer = MeadowButterDeep,
    error = MeadowSakuraError,
    onError = MeadowCardSurface,
    errorContainer = MeadowSakuraContainer,
    onErrorContainer = MeadowSakuraDeep,
    background = MeadowCreamBg,
    onBackground = MeadowForestInk,
    surface = MeadowCardSurface,
    onSurface = MeadowForestInk,
    surfaceVariant = MeadowWarmSurface,
    onSurfaceVariant = MeadowMossMuted,
    outline = MeadowOutlineSoft,
    outlineVariant = MeadowOutlineVariant,
  )

private val LanternDarkColorScheme =
  darkColorScheme(
    primary = LanternAmberPrimary,
    onPrimary = Color(0xFF261704),
    primaryContainer = LanternAmberContainer,
    onPrimaryContainer = LanternAmberInk,
    secondary = LanternSkySecondary,
    onSecondary = Color(0xFF0E232E),
    secondaryContainer = LanternSkyContainer,
    onSecondaryContainer = LanternCreamInk,
    tertiary = LanternSageTertiary,
    onTertiary = Color(0xFF0F2413),
    tertiaryContainer = LanternSageContainer,
    onTertiaryContainer = LanternCreamInk,
    error = LanternSakuraError,
    onError = Color(0xFF330C12),
    errorContainer = LanternSakuraContainer,
    onErrorContainer = LanternCreamInk,
    background = LanternNightBg,
    onBackground = LanternCreamInk,
    surface = LanternNightCard,
    onSurface = LanternCreamInk,
    surfaceVariant = LanternNightSurface,
    onSurfaceVariant = LanternMutedInk,
    outline = LanternOutline,
    outlineVariant = LanternOutlineVariant,
  )

val KomorebiShapes =
  Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun KomorebiBudgetTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) LanternDarkColorScheme else MeadowLightColorScheme
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      val controller = WindowCompat.getInsetsController(window, view)
      controller.isAppearanceLightStatusBars = !darkTheme
      controller.isAppearanceLightNavigationBars = !darkTheme
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = KomorebiTypography,
    shapes = KomorebiShapes,
    content = content,
  )
}
