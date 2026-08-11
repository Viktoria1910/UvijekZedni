package com.uvijekzedni.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkSportsColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    onPrimary = PureWhite,
    secondary = AccentBlue,
    onSecondary = PureWhite,
    background = DeepBlack,
    onBackground = PureWhite,
    surface = DarkBlue,
    onSurface = PureWhite,
    error = ErrorRed,
    onError = PureWhite
)

@Composable
fun UvijekZedniTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkSportsColorScheme,
        typography  = AppTypography,
        content     = content
    )
}
