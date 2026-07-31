package org.utl.idgs901.eyes_ai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SpaceAiColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = SpaceBlack,
    primaryContainer = VisorBlue,
    onPrimaryContainer = SoftTurquoise,
    secondary = SignalBlue,
    onSecondary = SpaceBlack,
    tertiary = SuccessMint,
    error = TechCoral,
    background = SpaceBlack,
    onBackground = SoftText,
    surface = DeepGraphite,
    onSurface = SoftText,
    surfaceVariant = PanelGraphite,
    onSurfaceVariant = MutedText,
    outline = CoolSilver.copy(alpha = 0.34f),
)

@Composable
fun EyesaiTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SpaceAiColorScheme,
        typography = Typography,
        shapes = SpaceAiShapes,
        content = content,
    )
}
