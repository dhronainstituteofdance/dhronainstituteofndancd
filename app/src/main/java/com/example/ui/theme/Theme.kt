package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = SleekDarkPrimary,
    secondary = SleekDarkSecondaryContainer,
    tertiary = SleekDarkPrimary,
    background = SleekDarkBackground,
    surface = SleekDarkSurface,
    onBackground = SleekDarkOnBackground,
    onSurface = SleekDarkOnBackground,
    primaryContainer = SleekDarkPrimaryContainer,
    surfaceVariant = SleekDarkSurfaceVariant
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SleekPrimary,
    secondary = SleekSecondaryContainer,
    tertiary = SleekPrimary,
    background = SleekBackground,
    surface = SleekSurface,
    onBackground = SleekOnBackground,
    onSurface = SleekOnBackground,
    primaryContainer = SleekPrimaryContainer,
    surfaceVariant = SleekSurfaceVariant,
    onSurfaceVariant = SleekOnSurfaceVariant
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Set default to false to protect your beautiful custom branding
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
