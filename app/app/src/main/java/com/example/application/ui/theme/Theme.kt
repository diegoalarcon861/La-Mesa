package com.example.application.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val AppColorScheme: ColorScheme = lightColorScheme(
    primary = AppColors.primary,
    onPrimary = AppColors.onPrimary,
    primaryContainer = AppColors.primaryLight,
    onPrimaryContainer = AppColors.onPrimary,

    secondary = AppColors.secondary,
    onSecondary = AppColors.onSecondary,
    secondaryContainer = AppColors.secondaryLight,
    onSecondaryContainer = AppColors.onSecondary,

    tertiary = AppColors.tertiary,
    onTertiary = AppColors.onPrimary,
    tertiaryContainer = AppColors.tertiaryLight,
    // El contenedor terciario ahora es la arena (clara): el texto encima debe ser oscuro
    onTertiaryContainer = AppColors.onBackground,

    background = AppColors.background,
    onBackground = AppColors.onBackground,

    surface = AppColors.surface,
    onSurface = AppColors.onBackground,
    surfaceVariant = AppColors.surfaceVariant,
    onSurfaceVariant = AppColors.onSecondary,

    error = AppColors.error,
    onError = AppColors.onError,
    errorContainer = AppColors.errorContainer,
    onErrorContainer = AppColors.onErrorContainer,

    outline = AppColors.outline,
    outlineVariant = AppColors.outlineVariant,
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content,
    )
}