package com.thomas.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Yellow,
    onPrimary = OnYellow,
    secondary = Olive,
    onSecondary = OnOlive,
    tertiary = Green,
    onTertiary = OnGreen,
    background = Cream,
    onBackground = OnCream,
    surface = Cream,
    onSurface = OnCream
)

@Composable
fun Capture_photoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
