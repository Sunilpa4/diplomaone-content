package com.diplomaone.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Primary = Color(0xFF145C8B)
val PrimaryDark = Color(0xFF0E4368)
val Accent = Color(0xFFE8B84D)
val Bg = Color(0xFFF7F9FB)
val CardBg = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF1E1E1E)
val TextSecondary = Color(0xFF666666)
val Border = Color(0xFFD9D9D9)
val FreeGreen = Color(0xFF2E7D32)
val FreeBg = Color(0xFFE8F5E9)
val PaidOrange = Color(0xFFE65100)
val PaidBg = Color(0xFFFFF3E0)

private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E8F4),
    secondary = Accent,
    background = Bg,
    surface = CardBg,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = Border
)

@Composable
fun DiplomaOneTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography(),
        content = content
    )
}
