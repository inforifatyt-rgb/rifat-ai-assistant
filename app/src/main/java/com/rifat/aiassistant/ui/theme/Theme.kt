package com.rifat.aiassistant.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush

private val DarkColors = darkColorScheme(
    primary = PrimaryViolet,
    secondary = MagentaGlow,
    tertiary = AuroraTeal,
    background = DeepNight,
    surface = CardViolet,
    onPrimary = TextWhite,
    onSecondary = TextWhite,
    onBackground = IceWhite,
    onSurface = IceWhite
)

/** Aurora gradient: violet -> magenta -> sky blue. Used for the main button and the orb. */
fun auroraGradient(): Brush = Brush.linearGradient(
    colors = listOf(PrimaryViolet, MagentaGlow, SkyBlue)
)

/** Orb glow: bright centre, violet edge. Used for the glowing orb on Home. */
fun orbGradient(): Brush = Brush.radialGradient(
    colors = listOf(MagentaGlow, PrimaryViolet, DeepSpace)
)

@Composable
fun RifatAITheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
