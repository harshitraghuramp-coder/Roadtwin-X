package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SemanticColors(
    val sidebarBg: Color,
    val warning: Color,
    val warningContainer: Color,
    val positive: Color,
    val positiveContainer: Color,
    val critical: Color,
    val criticalContainer: Color,
    val high: Color,
    val highContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val research: Color,
    val researchContainer: Color,
    val textMuted: Color,
    val gridLine: Color,
    val mapBackground: Color,
    val roadAsphalt: Color,
    val isDark: Boolean
)

val LocalSemanticColors = staticCompositionLocalOf {
    SemanticColors(
        sidebarBg = MidnightSidebar,
        warning = WarningAmber,
        warningContainer = WarningContainer,
        positive = SuccessGreen,
        positiveContainer = SuccessContainer,
        critical = CriticalRed,
        criticalContainer = CriticalContainer,
        high = HighOrange,
        highContainer = HighOrangeContainer,
        info = CyanAccent,
        infoContainer = CyanContainer,
        research = AiViolet,
        researchContainer = AiVioletContainer,
        textMuted = DarkSecondaryText,
        gridLine = MidnightBorderSubtle,
        mapBackground = MidnightBg,
        roadAsphalt = Color(0xFF1A2940),
        isDark = true
    )
}

private val RoadTwinDarkColorScheme = darkColorScheme(
    primary = CyanAccent,
    onPrimary = DarkOnPrimary,
    primaryContainer = CyanContainer,
    onPrimaryContainer = CyanAccent,
    secondary = ElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = ElectricBlueContainer,
    onSecondaryContainer = Color(0xFF93C5FD),
    tertiary = SuccessGreen,
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = SuccessContainer,
    onTertiaryContainer = Color(0xFF6EE7B7),
    background = MidnightBg,
    onBackground = DarkPrimaryText,
    surface = MidnightSidebar,
    onSurface = DarkPrimaryText,
    surfaceVariant = MidnightCard,
    onSurfaceVariant = DarkSecondaryText,
    surfaceContainerLowest = MidnightBg,
    surfaceContainerLow = MidnightSidebar,
    surfaceContainer = MidnightCard,
    surfaceContainerHigh = MidnightElevated,
    surfaceContainerHighest = Color(0xFF1E2E45),
    outline = MidnightBorder,
    outlineVariant = MidnightBorderSubtle,
    error = CriticalRed,
    onError = Color.White,
    errorContainer = CriticalContainer,
    onErrorContainer = Color(0xFFFCA5A5)
)

private val RoadTwinLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = Color(0xFF155E75),
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = LightSuccess,
    onTertiary = Color.White,
    tertiaryContainer = LightSuccessContainer,
    onTertiaryContainer = Color(0xFF064E3B),
    background = LightBg,
    onBackground = LightPrimaryText,
    surface = LightSidebar,
    onSurface = LightPrimaryText,
    surfaceVariant = LightCard,
    onSurfaceVariant = LightSecondaryText,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightBg,
    surfaceContainer = LightCard,
    surfaceContainerHigh = LightElevated,
    surfaceContainerHighest = Color(0xFFE2E8F0),
    outline = LightBorder,
    outlineVariant = LightBorderSubtle,
    error = LightCritical,
    onError = Color.White,
    errorContainer = LightCriticalContainer,
    onErrorContainer = Color(0xFF7F1D1D)
)

// Crisp enterprise geometry — clean, minimal rounding
val RoadTwinShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(14.dp)
)

@Composable
fun RoadTwinTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RoadTwinDarkColorScheme else RoadTwinLightColorScheme
    val semantic = if (darkTheme) {
        SemanticColors(
            sidebarBg = MidnightSidebar,
            warning = WarningAmber,
            warningContainer = WarningContainer,
            positive = SuccessGreen,
            positiveContainer = SuccessContainer,
            critical = CriticalRed,
            criticalContainer = CriticalContainer,
            high = HighOrange,
            highContainer = HighOrangeContainer,
            info = CyanAccent,
            infoContainer = CyanContainer,
            research = AiViolet,
            researchContainer = AiVioletContainer,
            textMuted = DarkSecondaryText,
            gridLine = MidnightBorder,
            mapBackground = MidnightBg,
            roadAsphalt = Color(0xFF1B2C45),
            isDark = true
        )
    } else {
        SemanticColors(
            sidebarBg = LightSidebar,
            warning = LightWarning,
            warningContainer = LightWarningContainer,
            positive = LightSuccess,
            positiveContainer = LightSuccessContainer,
            critical = LightCritical,
            criticalContainer = LightCriticalContainer,
            high = LightHighOrange,
            highContainer = LightHighOrangeContainer,
            info = LightPrimary,
            infoContainer = LightPrimaryContainer,
            research = LightAiViolet,
            researchContainer = LightAiVioletContainer,
            textMuted = LightSecondaryText,
            gridLine = LightBorder,
            mapBackground = Color(0xFFE8EEF5),
            roadAsphalt = Color(0xFF64748B),
            isDark = false
        )
    }

    CompositionLocalProvider(LocalSemanticColors provides semantic) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RoadTwinTypography,
            shapes = RoadTwinShapes,
            content = content
        )
    }
}

object RoadTwinColors {
    val semantic: SemanticColors
        @Composable get() = LocalSemanticColors.current
}
