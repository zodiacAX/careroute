package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

private val CareRouteLightScheme = lightColorScheme(
    primary = CareNavy,
    onPrimary = Color.White,
    primaryContainer = CareSaffronSoft,
    onPrimaryContainer = CareNavy,
    secondary = CareSaffron,
    onSecondary = Color.White,
    secondaryContainer = CareStoneSoft,
    onSecondaryContainer = CareNavy,
    tertiary = CareLotusEmerald,
    onTertiary = Color.White,
    tertiaryContainer = CareEmeraldSoft,
    onTertiaryContainer = CareEmeraldDark,
    background = CareIvoryBg,
    onBackground = CareNavy,
    surface = CareCardWhite,
    onSurface = CareNavy,
    surfaceVariant = CareStoneSoft,
    onSurfaceVariant = CareNavySlate,
    outline = CareHairline,
    error = CareCasualtyRed,
    errorContainer = CareCasualtyRedSoft,
    onErrorContainer = CareCasualtyRedDark
)

private val CareRouteDarkScheme = darkColorScheme(
    primary = CareSaffron,
    onPrimary = CareDarkBg,
    primaryContainer = DarkCareRouteColors.accentSoft,
    onPrimaryContainer = CareDarkInk,
    secondary = DarkCareRouteColors.emerald,
    onSecondary = CareDarkBg,
    secondaryContainer = DarkCareRouteColors.emeraldContainer,
    onSecondaryContainer = DarkCareRouteColors.onEmeraldContainer,
    tertiary = DarkCareRouteColors.marigold,
    onTertiary = CareDarkBg,
    tertiaryContainer = DarkCareRouteColors.marigoldContainer,
    onTertiaryContainer = DarkCareRouteColors.onMarigoldContainer,
    background = DarkCareRouteColors.background,
    onBackground = DarkCareRouteColors.ink,
    surface = DarkCareRouteColors.surface,
    onSurface = DarkCareRouteColors.ink,
    surfaceVariant = DarkCareRouteColors.inset,
    onSurfaceVariant = DarkCareRouteColors.slate,
    outline = DarkCareRouteColors.border,
    error = DarkCareRouteColors.emergency,
    errorContainer = DarkCareRouteColors.emergencyContainer,
    onErrorContainer = DarkCareRouteColors.onEmergencyContainer
)

object CareRouteTheme {
    val colors: CareRouteColors
        @Composable
        @ReadOnlyComposable
        get() = LocalCareRouteColors.current
}

@Composable
fun CareRouteAppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val careColors = if (darkTheme) DarkCareRouteColors else LightCareRouteColors
    val colorScheme = if (darkTheme) CareRouteDarkScheme else CareRouteLightScheme

    CompositionLocalProvider(LocalCareRouteColors provides careColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
