package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Shared iOS 26 System Accents
val IosBlue = Color(0xFF007AFF)
val IosBlueDark = Color(0xFF0A84FF)
val IosIndigo = Color(0xFF5856D6)
val IosGreen = Color(0xFF30D158)
val IosOrange = Color(0xFFFF9500)
val IosRed = Color(0xFFFF3B30)
val IosTeal = Color(0xFF32ADE6)

@Immutable
data class IosPalette(
    val isDark: Boolean,
    val canvas: Color,
    val meshTopLeft: Color,
    val meshTopRight: Color,
    val meshBottom: Color,
    val glassSurfaceTop: Color,
    val glassSurfaceBottom: Color,
    val glassBorderStart: Color,
    val glassBorderMid: Color,
    val glassBorderEnd: Color,
    val glassShadow: Color,
    val secondaryFill: Color,
    val tertiaryFill: Color,
    val segmentedTrack: Color,
    val segmentedPill: Color,
    val segmentedPillBorder: Color,
    val separator: Color,
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,
    val accent: Color,
    val floatingBarTop: Color,
    val floatingBarBottom: Color,
    val floatingBarBorder: Color,
    val floatingPillTop: Color,
    val floatingPillBottom: Color,
    val sheetBackground: Color,
    val sheetFieldSurface: Color
)

val LightIosPalette = IosPalette(
    isDark = false,
    canvas = Color(0xFFF2F5FA),
    meshTopLeft = Color(0xFFCDE3FF),
    meshTopRight = Color(0xFFE5DAFF),
    meshBottom = Color(0xFFD5F4EC),
    glassSurfaceTop = Color(0xE0FFFFFF),
    glassSurfaceBottom = Color(0xB8F8FAFF),
    glassBorderStart = Color(0xFAFFFFFF),
    glassBorderMid = Color(0x66FFFFFF),
    glassBorderEnd = Color(0x52B8C9E2),
    glassShadow = Color(0x161D2B48),
    secondaryFill = Color(0x14111B2E),
    tertiaryFill = Color(0x22111B2E),
    segmentedTrack = Color(0x14142038),
    segmentedPill = Color(0xF5FFFFFF),
    segmentedPillBorder = Color(0xCCFFFFFF),
    separator = Color(0x140E182A),
    label = Color(0xFF0E121A),
    secondaryLabel = Color(0xFF5B6475),
    tertiaryLabel = Color(0xFF8C95A6),
    accent = IosBlue,
    floatingBarTop = Color(0xEBFFFFFF),
    floatingBarBottom = Color(0xD4F4F7FC),
    floatingBarBorder = Color(0xF5FFFFFF),
    floatingPillTop = Color(0xFFFFFFFF),
    floatingPillBottom = Color(0xFFEAF2FF),
    sheetBackground = Color(0xFFF3F5FA),
    sheetFieldSurface = Color(0xEBFFFFFF)
)

val DarkIosPalette = IosPalette(
    isDark = true,
    canvas = Color(0xFF06080E),
    meshTopLeft = Color(0xFF15294A),
    meshTopRight = Color(0xFF281942),
    meshBottom = Color(0xFF0E2B2A),
    glassSurfaceTop = Color(0xBA232734),
    glassSurfaceBottom = Color(0x9E171A23),
    glassBorderStart = Color(0x52FFFFFF),
    glassBorderMid = Color(0x1AFFFFFF),
    glassBorderEnd = Color(0x2EFFFFFF),
    glassShadow = Color(0x55000000),
    secondaryFill = Color(0x24FFFFFF),
    tertiaryFill = Color(0x33FFFFFF),
    segmentedTrack = Color(0x1FFFFFFF),
    segmentedPill = Color(0xFF3B404E),
    segmentedPillBorder = Color(0x3DFFFFFF),
    separator = Color(0x1EFFFFFF),
    label = Color(0xFFFFFFFF),
    secondaryLabel = Color(0xFFA0A8B8),
    tertiaryLabel = Color(0xFF6B7384),
    accent = IosBlueDark,
    floatingBarTop = Color(0xDE242834),
    floatingBarBottom = Color(0xE6151820),
    floatingBarBorder = Color(0x4DFFFFFF),
    floatingPillTop = Color(0x38FFFFFF),
    floatingPillBottom = Color(0x1CFFFFFF),
    sheetBackground = Color(0xFF141720),
    sheetFieldSurface = Color(0xFF202431)
)

val LocalIosPalette = staticCompositionLocalOf { LightIosPalette }

// Compatibility aliases
val IosBlack = Color(0xFF000000)
val IosGroupedSurface = Color(0xFFFFFFFF)
val IosSecondarySurface = Color(0xFFE9EEF6)
val IosTertiarySurface = Color(0xFFD5DCE8)
val IosSeparator = Color(0x140E182A)
val IosLabel = Color(0xFF0E121A)
val IosSecondaryLabel = Color(0xFF5B6475)
val IosTertiaryLabel = Color(0xFF8C95A6)
