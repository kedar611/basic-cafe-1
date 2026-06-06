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
    primary = EspressoPrimary,
    onPrimary = EspressoOnPrimary,
    primaryContainer = EspressoPrimaryContainer,
    onPrimaryContainer = EspressoOnPrimaryContainer,
    secondary = EspressoSecondary,
    onSecondary = EspressoOnSecondary,
    secondaryContainer = EspressoSecondaryContainer,
    onSecondaryContainer = EspressoOnSecondaryContainer,
    tertiary = EspressoTertiary,
    onTertiary = EspressoOnTertiary,
    background = EspressoBackground,
    onBackground = EspressoOnBackground,
    surface = EspressoSurface,
    onSurface = EspressoOnSurface,
    surfaceVariant = EspressoSurfaceVariant,
    onSurfaceVariant = EspressoOnSurfaceVariant,
    outline = EspressoOutline,
    outlineVariant = EspressoOutlineVariant,
    error = EspressoError,
    onError = EspressoOnError
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EspressoPrimary,
    onPrimary = EspressoOnPrimary,
    primaryContainer = EspressoPrimaryContainer,
    onPrimaryContainer = EspressoOnPrimaryContainer,
    secondary = EspressoSecondary,
    onSecondary = EspressoOnSecondary,
    secondaryContainer = EspressoSecondaryContainer,
    onSecondaryContainer = EspressoOnSecondaryContainer,
    tertiary = EspressoTertiary,
    onTertiary = EspressoOnTertiary,
    background = EspressoBackground,
    onBackground = EspressoOnBackground,
    surface = EspressoSurface,
    onSurface = EspressoOnSurface,
    surfaceVariant = EspressoSurfaceVariant,
    onSurfaceVariant = EspressoOnSurfaceVariant,
    outline = EspressoOutline,
    outlineVariant = EspressoOutlineVariant,
    error = EspressoError,
    onError = EspressoOnError
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+ (disabling to enforce custom espresso brand)
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
