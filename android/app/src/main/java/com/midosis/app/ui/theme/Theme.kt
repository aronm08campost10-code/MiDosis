package com.midosis.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = MiDosisColors.Primary,
    onPrimary = MiDosisColors.OnPrimary,
    primaryContainer = MiDosisColors.PrimaryContainer,
    onPrimaryContainer = MiDosisColors.OnPrimaryContainer,
    secondary = MiDosisColors.Secondary,
    onSecondary = MiDosisColors.OnSecondary,
    background = MiDosisColors.Surface,
    onBackground = MiDosisColors.OnSurface,
    surface = MiDosisColors.SurfaceCard,
    onSurface = MiDosisColors.OnSurface,
    surfaceVariant = MiDosisColors.SurfaceMuted,
    onSurfaceVariant = MiDosisColors.OnSurfaceMuted,
    outline = MiDosisColors.Outline,
    outlineVariant = MiDosisColors.OutlineStrong,
    error = MiDosisColors.Error,
    onError = MiDosisColors.OnSecondary,
    errorContainer = MiDosisColors.ErrorSurface,
    onErrorContainer = MiDosisColors.ErrorText
)

@Composable
fun MiDosisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = MiDosisTypography,
        content = content
    )
}
