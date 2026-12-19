package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
data class StatusColors(
    val active: Color,
    val activeContainer: Color,
    val onActiveContainer: Color,
    val available: Color,
    val availableContainer: Color,
    val onAvailableContainer: Color,
    val border: Color,
    val borderStrong: Color,
    val widgetPreviewSurface: Color,
    val widgetPreviewBorder: Color,
    val widgetPreviewMuted: Color,
    val widgetPreviewText: Color,
)

val LocalStatusColors = staticCompositionLocalOf {
    StatusColors(
        active = ActiveCrimsonLight,
        activeContainer = ActiveCrimsonContainerLight,
        onActiveContainer = ActiveOnCrimsonContainerLight,
        available = AvailableEmeraldLight,
        availableContainer = AvailableEmeraldContainerLight,
        onAvailableContainer = AvailableOnEmeraldContainerLight,
        border = LightOutline,
        borderStrong = LightOutlineStrong,
        widgetPreviewSurface = DarkSurface,
        widgetPreviewBorder = DarkOutline,
        widgetPreviewMuted = DarkOnSurfaceVariant,
        widgetPreviewText = DarkOnBackground,
    )
}

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimaryLight,
    onPrimary = NeutralOnPrimaryLight,
    primaryContainer = LightSurfaceVariant,
    onPrimaryContainer = LightOnBackground,
    secondary = AvailableEmeraldLight,
    onSecondary = Color.White,
    secondaryContainer = AvailableEmeraldContainerLight,
    onSecondaryContainer = AvailableOnEmeraldContainerLight,
    tertiary = ActiveCrimsonLight,
    onTertiary = Color.White,
    tertiaryContainer = ActiveCrimsonContainerLight,
    onTertiaryContainer = ActiveOnCrimsonContainerLight,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceHigh,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineStrong,
    error = ActiveCrimsonLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = NavyPrimaryDark,
    onPrimary = NeutralOnPrimaryDark,
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = DarkOnBackground,
    secondary = AvailableEmeraldDark,
    onSecondary = DarkBackground,
    secondaryContainer = AvailableEmeraldContainerDark,
    onSecondaryContainer = AvailableOnEmeraldContainerDark,
    tertiary = ActiveCrimsonDark,
    onTertiary = DarkBackground,
    tertiaryContainer = ActiveCrimsonContainerDark,
    onTertiaryContainer = ActiveOnCrimsonContainerDark,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineStrong,
    error = ActiveCrimsonDark,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun GherMotahTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val statusColors = if (darkTheme) {
        StatusColors(
            active = ActiveCrimsonDark,
            activeContainer = ActiveCrimsonContainerDark,
            onActiveContainer = ActiveOnCrimsonContainerDark,
            available = AvailableEmeraldDark,
            availableContainer = AvailableEmeraldContainerDark,
            onAvailableContainer = AvailableOnEmeraldContainerDark,
            border = DarkOutline,
            borderStrong = DarkOutlineStrong,
            widgetPreviewSurface = DarkSurface,
            widgetPreviewBorder = DarkOutline,
            widgetPreviewMuted = DarkOnSurfaceVariant,
            widgetPreviewText = DarkOnBackground,
        )
    } else {
        StatusColors(
            active = ActiveCrimsonLight,
            activeContainer = ActiveCrimsonContainerLight,
            onActiveContainer = ActiveOnCrimsonContainerLight,
            available = AvailableEmeraldLight,
            availableContainer = AvailableEmeraldContainerLight,
            onAvailableContainer = AvailableOnEmeraldContainerLight,
            border = LightOutline,
            borderStrong = LightOutlineStrong,
            widgetPreviewSurface = NavyPrimaryLight,
            widgetPreviewBorder = DarkOutline,
            widgetPreviewMuted = DarkOnSurfaceVariant,
            widgetPreviewText = DarkOnBackground,
        )
    }

    CompositionLocalProvider(LocalStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
