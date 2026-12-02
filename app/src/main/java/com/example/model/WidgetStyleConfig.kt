package com.example.model

enum class WidgetThemePreset(
    val displayName: String,
    val bgColorHex: Long,
    val gradientEndHex: Long,
    val borderColorHex: Long,
    val titleColorHex: Long,
    val secondaryColorHex: Long,
    val mutedColorHex: Long,
    val dividerColorHex: Long,
    val defaultAccentHex: Long,
    val defaultLiquidGlass: Boolean = false,
    val defaultOpacity: Int = 92,
    val defaultUseGradient: Boolean = false,
    val defaultAmbientGlow: Boolean = false
) {
    LIQUID_GLASS(
        displayName = "Liquid Glass",
        bgColorHex = 0xFF1A2230L,
        gradientEndHex = 0xFF0D1118L,
        borderColorHex = 0x99FFFFFFL,
        titleColorHex = 0xFFFFFFFFL,
        secondaryColorHex = 0xFFE8EEF7L,
        mutedColorHex = 0xFFB0BAC9L,
        dividerColorHex = 0x33FFFFFFL,
        defaultAccentHex = 0xFFFFFFFFL,
        defaultLiquidGlass = true,
        defaultOpacity = 42,
        defaultUseGradient = true,
        defaultAmbientGlow = true
    ),
    AURORA(
        displayName = "Aurora AI",
        bgColorHex = 0xFF14182BL,
        gradientEndHex = 0xFF231336L,
        borderColorHex = 0x99C7A3FFL,
        titleColorHex = 0xFFFFFFFFL,
        secondaryColorHex = 0xFFE8E2FCL,
        mutedColorHex = 0xFFA6A0C8L,
        dividerColorHex = 0x38C7A3FFL,
        defaultAccentHex = 0xFF8CC8FFL,
        defaultLiquidGlass = true,
        defaultOpacity = 58,
        defaultUseGradient = true,
        defaultAmbientGlow = true
    ),
    MONOCHROME(
        displayName = "Монохром",
        bgColorHex = 0xFF0D0D0DL,
        gradientEndHex = 0xFF1A1A1AL,
        borderColorHex = 0xFF242424L,
        titleColorHex = 0xFFFFFFFFL,
        secondaryColorHex = 0xFFD1D1D6L,
        mutedColorHex = 0xFF8E8E93L,
        dividerColorHex = 0xFF222222L,
        defaultAccentHex = 0xFFFFFFFFL,
        defaultLiquidGlass = false,
        defaultOpacity = 92
    ),
    OLED(
        displayName = "OLED",
        bgColorHex = 0xFF000000L,
        gradientEndHex = 0xFF0A0A0AL,
        borderColorHex = 0xFF1F1F1FL,
        titleColorHex = 0xFFFFFFFFL,
        secondaryColorHex = 0xFFE5E5EAL,
        mutedColorHex = 0xFF7C7C82L,
        dividerColorHex = 0xFF1C1C1EL,
        defaultAccentHex = 0xFFFFFFFFL,
        defaultLiquidGlass = false,
        defaultOpacity = 100
    ),
    FROST_LIGHT(
        displayName = "Светлое стекло",
        bgColorHex = 0xFFF7FAFFL,
        gradientEndHex = 0xFFE3EEFFL,
        borderColorHex = 0xF0FFFFFFL,
        titleColorHex = 0xFF0E131CL,
        secondaryColorHex = 0xFF283140L,
        mutedColorHex = 0xFF5D6778L,
        dividerColorHex = 0x1F0F172AL,
        defaultAccentHex = 0xFF007AFFL,
        defaultLiquidGlass = true,
        defaultOpacity = 76,
        defaultUseGradient = true,
        defaultAmbientGlow = true
    ),
    DEEP_OCEAN(
        displayName = "Океан",
        bgColorHex = 0xFF0C1E33L,
        gradientEndHex = 0xFF103448L,
        borderColorHex = 0x6688C8FFL,
        titleColorHex = 0xFFF2F8FFL,
        secondaryColorHex = 0xFFD0E4FFL,
        mutedColorHex = 0xFF84A7CCL,
        dividerColorHex = 0x2E88C8FFL,
        defaultAccentHex = 0xFF7CC4FFL,
        defaultLiquidGlass = true,
        defaultOpacity = 62,
        defaultUseGradient = true,
        defaultAmbientGlow = true
    )
}

enum class AccentColorOption(val label: String, val colorHex: Long) {
    AUTO("По теме", 0x00000000L),
    WHITE("Белый", 0xFFFFFFFFL),
    ICE("Лёд", 0xFF007AFFL),
    MINT("Мята", 0xFF14B87AL),
    AMBER("Янтарь", 0xFFFF9500L),
    CORAL("Коралл", 0xFFFF4D67L),
    VIOLET("Неон", 0xFF7C5CFFL)
}

enum class WidgetTitleSize(val label: String, val sp: Float) {
    COMPACT("Компакт", 18f),
    STANDARD("Обычный", 21f),
    LARGE("Крупный", 24f)
}

enum class NextListSize(val label: String, val sp: Float) {
    SMALL("Мелкий", 11.5f),
    MEDIUM("Обычный", 13f),
    LARGE("Крупный", 14.5f)
}

enum class WidgetTextColorMode(val label: String) {
    AUTO("Авто"),
    LIGHT("Белый"),
    DARK("Тёмный")
}

enum class ProgressBarStyle(val label: String) {
    SOLID("Линия"),
    SEGMENTED("Сегменты"),
    GLOW("Свечение")
}

enum class TimerBadgeStyle(val label: String) {
    PLAIN("Текст"),
    GLASS_PILL("Капсула")
}

enum class DividerLineStyle(val label: String) {
    SOLID("Линия"),
    GRADIENT("Градиент"),
    DASHED("Пунктир"),
    NONE("Скрыть")
}

enum class CardTimeSubtitleMode(val label: String) {
    RANGE("09:00 — 09:45"),
    UNTIL("до 09:45"),
    HIDDEN("Скрыть")
}

data class WidgetStyleConfig(
    val preset: WidgetThemePreset = WidgetThemePreset.FROST_LIGHT,
    val customCardColorHex: Long? = null,
    val customGradientEndHex: Long? = null,
    val useGradientBg: Boolean = true,
    val liquidGlass: Boolean = true,
    val glassGlossPercent: Int = 80,
    val ambientGlow: Boolean = true,
    val ambientGlowPercent: Int = 34,
    val bgOpacityPercent: Int = 76,
    val cornerRadiusDp: Int = 26,
    val borderWidthDp: Float = 1.5f,
    val showBorder: Boolean = true,
    val showProgressBar: Boolean = true,
    val progressStyle: ProgressBarStyle = ProgressBarStyle.GLOW,
    val dividerStyle: DividerLineStyle = DividerLineStyle.GRADIENT,
    val timerBadgeStyle: TimerBadgeStyle = TimerBadgeStyle.GLASS_PILL,
    val timeSubtitleMode: CardTimeSubtitleMode = CardTimeSubtitleMode.RANGE,
    val accentOption: AccentColorOption = AccentColorOption.AUTO,
    val textColorMode: WidgetTextColorMode = WidgetTextColorMode.AUTO,
    val titleSize: WidgetTitleSize = WidgetTitleSize.STANDARD,
    val nextListSize: NextListSize = NextListSize.MEDIUM,
    val maxNextLessons: Int = -1, // -1 = auto by height
    val compactPadding: Boolean = false,
    val showHeaderStatus: Boolean = true,
    val showLiveDot: Boolean = true,
    val showPercentInTimer: Boolean = false,
    val compactTimerText: Boolean = false,
    val showNextTimes: Boolean = true,
    val showNextNumbers: Boolean = false,
    val showLiveClockInHeader: Boolean = false,
    val customTagline: String = ""
) {
    fun resolvedCardColorHex(): Long = customCardColorHex ?: preset.bgColorHex

    fun resolvedGradientEndHex(): Long = customGradientEndHex ?: preset.gradientEndHex

    fun resolvedAccentHex(): Long =
        if (accentOption == AccentColorOption.AUTO) preset.defaultAccentHex
        else accentOption.colorHex

    fun isLightSurface(): Boolean {
        return when (textColorMode) {
            WidgetTextColorMode.LIGHT -> false
            WidgetTextColorMode.DARK -> true
            WidgetTextColorMode.AUTO -> {
                if (customCardColorHex == null) {
                    preset == WidgetThemePreset.FROST_LIGHT
                } else {
                    val rgb = customCardColorHex.toInt()
                    val r = (rgb shr 16) and 0xFF
                    val g = (rgb shr 8) and 0xFF
                    val b = rgb and 0xFF
                    val luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
                    luminance > 0.62
                }
            }
        }
    }

    fun resolvedTitleColorHex(): Long = when (textColorMode) {
        WidgetTextColorMode.LIGHT -> 0xFFFFFFFFL
        WidgetTextColorMode.DARK -> 0xFF101216L
        WidgetTextColorMode.AUTO -> if (customCardColorHex == null) preset.titleColorHex else if (isLightSurface()) 0xFF101216L else 0xFFFFFFFFL
    }

    fun resolvedSecondaryColorHex(): Long = when (textColorMode) {
        WidgetTextColorMode.LIGHT -> 0xFFE5EAF2L
        WidgetTextColorMode.DARK -> 0xFF2B303AL
        WidgetTextColorMode.AUTO -> if (customCardColorHex == null) preset.secondaryColorHex else if (isLightSurface()) 0xFF2B303AL else 0xFFE5EAF2L
    }

    fun resolvedMutedColorHex(): Long = when (textColorMode) {
        WidgetTextColorMode.LIGHT -> 0xFFAEB8C6L
        WidgetTextColorMode.DARK -> 0xFF5A6270L
        WidgetTextColorMode.AUTO -> if (customCardColorHex == null) preset.mutedColorHex else if (isLightSurface()) 0xFF5A6270L else 0xFFAEB8C6L
    }

    fun resolvedDividerColorHex(): Long = when (textColorMode) {
        WidgetTextColorMode.LIGHT -> 0x30FFFFFFL
        WidgetTextColorMode.DARK -> 0x26000000L
        WidgetTextColorMode.AUTO -> if (customCardColorHex == null) preset.dividerColorHex else if (isLightSurface()) 0x26000000L else 0x30FFFFFFL
    }
}
