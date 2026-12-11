package com.estudo.fintrack.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8B7CFF),
    onPrimary = Color(0xFF0E0F11),
    primaryContainer = Color(0xFF8B7CFF),
    onPrimaryContainer = Color(0xFF0E0F11),
    secondary = Color(0xFFC9CBD1),
    secondaryContainer = Color(0xFF2A2C31),
    onSecondaryContainer = Color(0xFFF2F2F4),
    background = Color(0xFF0E0F11),
    onBackground = Color(0xFFF2F2F4),
    surface = Color(0xFF141518),
    surfaceVariant = Color(0xFF24262B),
    onSurface = Color(0xFFF2F2F4),
    onSurfaceVariant = Color(0xFF9A9CA3),
    surfaceContainer = Color(0xFF141518),
    surfaceContainerHigh = Color(0xFF1A1B1F),
    surfaceContainerHighest = Color(0xFF1A1B1F),
    error = Color(0xFFFF6B6B),
    outline = Color(0xFF33353B),
    outlineVariant = Color(0xFF24262B),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF5B4BE0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF5B4BE0),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFF4A4D55),
    secondaryContainer = Color(0xFFE6E3FB),
    onSecondaryContainer = Color(0xFF141518),
    background = Color(0xFFF6F6F8),
    onBackground = Color(0xFF141518),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFECEDF0),
    onSurface = Color(0xFF141518),
    onSurfaceVariant = Color(0xFF5C5F66),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFFFFFFF),
    error = Color(0xFFC62E2E),
    outline = Color(0xFFD5D7DC),
    outlineVariant = Color(0xFFECEDF0),
)
@Composable
fun FinTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = FinTypography,
        content = content,
    )
}

@Composable
fun incomeColor(): Color =
    if (isSystemInDarkTheme()) Color(0xFF3DD68C) else Color(0xFF0E7A4A)

@Composable
fun warningColor(): Color =
    if (isSystemInDarkTheme()) Color(0xFFF5B841) else Color(0xFFA16207)

@Composable
fun expenseColor(): Color =
    if(isSystemInDarkTheme()) Color(0xFFFF6B6B) else Color(0xFFC62E2E)