package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// CareRoute Brand Colors sampled from the CareRoute Lotus & Routing Emblem
val CareIvoryBg = Color(0xFFF8F9F1)
val CareCardWhite = Color(0xFFFFFFFF)
val CareStoneSoft = Color(0xFFF1EFE6)
val CareHairline = Color(0xFFE3DFD1)
val CareHairlineStrong = Color(0xFF142645)

val CareNavy = Color(0xFF142645)
val CareNavySlate = Color(0xFF4A5973)
val CareNavyMuted = Color(0xFF7B879B)

val CareSaffron = Color(0xFFF59326)
val CareSaffronSoft = Color(0xFFFFF1E0)
val CareMarigold = Color(0xFFD09B3E)
val CareMarigoldSoft = Color(0xFFFCF4E1)

val CareLotusEmerald = Color(0xFF0A8754)
val CareEmeraldSoft = Color(0xFFE1F5EC)
val CareEmeraldDark = Color(0xFF064E31)

val CareCasualtyRed = Color(0xFFC62828)
val CareCasualtyRedSoft = Color(0xFFFEECEC)
val CareCasualtyRedDark = Color(0xFF691212)

// Dark Navy Mode Tokens
val CareDarkBg = Color(0xFF0B1526)
val CareDarkSurface = Color(0xFF122038)
val CareDarkInset = Color(0xFF1A2C4A)
val CareDarkBorder = Color(0xFF283D63)
val CareDarkBorderStrong = Color(0xFF3E5988)
val CareDarkInk = Color(0xFFF8F9F1)
val CareDarkSlate = Color(0xFFB3C0D6)
val CareDarkMuted = Color(0xFF7A8BA8)

// Always-Dark CLI Terminal Surface
val TerminalBg = Color(0xFF0D1729)
val TerminalSurface = Color(0xFF14223B)
val TerminalBorder = Color(0xFF293E63)
val TerminalMint = Color(0xFF34D399)
val TerminalText = Color(0xFFF4F6FA)
val TerminalMuted = Color(0xFF8C9BB5)

@Immutable
data class CareRouteColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val inset: Color,
    val border: Color,
    val strongBorder: Color,
    val shadow: Color,
    val ink: Color,
    val slate: Color,
    val muted: Color,
    val navy: Color,
    val accent: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val marigold: Color,
    val marigoldContainer: Color,
    val onMarigoldContainer: Color,
    val emerald: Color,
    val emeraldContainer: Color,
    val onEmeraldContainer: Color,
    val emergency: Color,
    val emergencyContainer: Color,
    val onEmergencyContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val onInfoContainer: Color
)

val LightCareRouteColors = CareRouteColors(
    isDark = false,
    background = CareIvoryBg,
    surface = CareCardWhite,
    inset = CareStoneSoft,
    border = CareHairline,
    strongBorder = CareNavy,
    shadow = Color(0x14142645),
    ink = CareNavy,
    slate = CareNavySlate,
    muted = CareNavyMuted,
    navy = CareNavy,
    accent = CareSaffron,
    accentSoft = CareSaffronSoft,
    onAccent = Color.White,
    marigold = CareMarigold,
    marigoldContainer = CareMarigoldSoft,
    onMarigoldContainer = Color(0xFF5D3F08),
    emerald = CareLotusEmerald,
    emeraldContainer = CareEmeraldSoft,
    onEmeraldContainer = CareEmeraldDark,
    emergency = CareCasualtyRed,
    emergencyContainer = CareCasualtyRedSoft,
    onEmergencyContainer = CareCasualtyRedDark,
    info = CareNavy,
    infoContainer = Color(0xFFE8EEF7),
    onInfoContainer = CareNavy
)

val DarkCareRouteColors = CareRouteColors(
    isDark = true,
    background = CareDarkBg,
    surface = CareDarkSurface,
    inset = CareDarkInset,
    border = CareDarkBorder,
    strongBorder = CareDarkBorderStrong,
    shadow = Color(0x40050A14),
    ink = CareDarkInk,
    slate = CareDarkSlate,
    muted = CareDarkMuted,
    navy = CareDarkInk,
    accent = CareSaffron,
    accentSoft = Color(0xFF332110),
    onAccent = Color(0xFF141821),
    marigold = Color(0xFFE7B65A),
    marigoldContainer = Color(0xFF2E2411),
    onMarigoldContainer = Color(0xFFFCE2AE),
    emerald = Color(0xFF2DD48F),
    emeraldContainer = Color(0xFF0C2E21),
    onEmeraldContainer = Color(0xFFA7F3D0),
    emergency = Color(0xFFF87171),
    emergencyContainer = Color(0xFF361318),
    onEmergencyContainer = Color(0xFFFECACA),
    info = Color(0xFF7DD3FC),
    infoContainer = Color(0xFF142B47),
    onInfoContainer = Color(0xFFBAE6FD)
)

val LocalCareRouteColors = staticCompositionLocalOf { LightCareRouteColors }
