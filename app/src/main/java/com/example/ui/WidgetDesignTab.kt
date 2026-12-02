package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AccentColorOption
import com.example.model.CardTimeSubtitleMode
import com.example.model.DividerLineStyle
import com.example.model.NextListSize
import com.example.model.ProgressBarStyle
import com.example.model.TimerBadgeStyle
import com.example.model.WidgetStyleConfig
import com.example.model.WidgetTextColorMode
import com.example.model.WidgetThemePreset
import com.example.model.WidgetTitleSize
import com.example.ui.theme.IosRed
import com.example.ui.theme.LocalIosPalette
import com.example.widget.WidgetScheduleState
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.random.Random

private val CARD_COLOR_SWATCHES: List<Pair<String, Long>> = listOf(
    "Уголь" to 0xFF0D0D0DL,
    "Графит" to 0xFF1C1C1EL,
    "Индиго" to 0xFF141E38L,
    "Сапфир" to 0xFF0B243BL,
    "Изумруд" to 0xFF0D2821L,
    "Бордо" to 0xFF2D1119L,
    "Фиолет" to 0xFF231333L,
    "Бронза" to 0xFF2A1E15L,
    "Олива" to 0xFF1B2315L,
    "Айс" to 0xFFD9E6F7L,
    "Снег" to 0xFFF4F5F8L,
    "Крем" to 0xFFF4EFE6L
)

@Composable
fun StyledLiveWidgetPreview(
    state: WidgetScheduleState,
    style: WidgetStyleConfig,
    showGlassWallpaper: Boolean = false
) {
    val startColor = Color(style.resolvedCardColorHex())
    val endColor = Color(style.resolvedGradientEndHex())
    val alpha = (style.bgOpacityPercent / 100f).coerceIn(0f, 1f)
    val titleColor = Color(style.resolvedTitleColorHex())
    val secondaryColor = Color(style.resolvedSecondaryColorHex())
    val mutedColor = Color(style.resolvedMutedColorHex())
    val dividerColor = Color(style.resolvedDividerColorHex())
    val accentColor = Color(style.resolvedAccentHex())
    val shape = RoundedCornerShape(style.cornerRadiusDp.dp)

    val hPad = if (style.compactPadding) 12.dp else 16.dp
    val vPad = if (style.compactPadding) 10.dp else 14.dp
    val previewMaxRows = if (style.maxNextLessons >= 0) style.maxNextLessons else 4

    val leftText = if (style.showLiveClockInHeader) {
        "${LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))} • ${state.headerLeft}"
    } else {
        state.headerLeft
    }
    val rightText = when (state) {
        is WidgetScheduleState.InLesson -> {
            val base = if (style.compactTimerText) "${state.remainingMinutes}м" else "осталось ${state.remainingMinutes} мин"
            if (style.showPercentInTimer) "$base • ${state.progressPercent}%" else base
        }
        is WidgetScheduleState.InBreak -> if (style.compactTimerText) "${state.minutesUntilNext}м" else state.headerRight
        else -> state.headerRight
    }

    val isLight = style.isLightSurface()
    val palette = LocalIosPalette.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (showGlassWallpaper) 12.dp else 14.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = palette.glassShadow,
                spotColor = palette.glassShadow
            )
            .clip(RoundedCornerShape(28.dp))
    ) {
        if (showGlassWallpaper) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            colors = if (isLight) {
                                listOf(
                                    Color(0xFFD6E9FF),
                                    Color(0xFFE7DEFF),
                                    Color(0xFFD6F6EC)
                                )
                            } else {
                                listOf(
                                    Color(0xFF0E1A2B),
                                    Color(0xFF1E2942),
                                    Color(0xFF12252D)
                                )
                            }
                        )
                    )
            ) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(if (isLight) 0xAA6AB4FF else 0x993888FF),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.18f, size.height * 0.25f),
                        radius = size.width * 0.48f
                    ),
                    center = Offset(size.width * 0.18f, size.height * 0.25f),
                    radius = size.width * 0.48f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(if (isLight) 0x99B68EFF else 0x88A55CFF),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.72f),
                        radius = size.width * 0.44f
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.72f),
                    radius = size.width * 0.44f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(if (isLight) 0x885EE0C0 else 0x6636D6AE),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.52f, size.height * 0.15f),
                        radius = size.width * 0.36f
                    ),
                    center = Offset(size.width * 0.52f, size.height * 0.15f),
                    radius = size.width * 0.36f
                )
            }
        }

        val bgModifier = if (style.useGradientBg) {
            Modifier.background(
                Brush.linearGradient(
                    colors = listOf(startColor.copy(alpha = alpha), endColor.copy(alpha = alpha))
                )
            )
        } else {
            Modifier.background(startColor.copy(alpha = alpha))
        }

        val gloss = (style.glassGlossPercent / 100f).coerceIn(0f, 1f)
        val borderBrush = if (style.liquidGlass) {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = (0.24f + 0.60f * gloss).coerceAtMost(0.95f)),
                    Color.White.copy(alpha = 0.14f),
                    Color.White.copy(alpha = (0.14f + 0.36f * gloss).coerceAtMost(0.70f))
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(Color(style.preset.borderColorHex), Color(style.preset.borderColorHex))
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (showGlassWallpaper) 14.dp else 0.dp)
                .shadow(if (style.liquidGlass) 12.dp else 0.dp, shape)
                .clip(shape)
                .then(bgModifier)
                .then(
                    if (style.liquidGlass) {
                        Modifier.background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.25f * gloss),
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.09f * gloss)
                                )
                            )
                        )
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (style.showBorder) {
                        Modifier.border(style.borderWidthDp.dp, borderBrush, shape)
                    } else {
                        Modifier
                    }
                )
        ) {
            if (style.ambientGlow && style.ambientGlowPercent > 0) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val glowAlpha = (style.ambientGlowPercent / 100f) * 0.40f
                    val center = Offset(size.width * 0.86f, size.height * 0.14f)
                    val radius = (size.width * 0.65f).coerceAtLeast(80f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accentColor.copy(alpha = glowAlpha), Color.Transparent),
                            center = center,
                            radius = radius
                        ),
                        center = center,
                        radius = radius
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = hPad, vertical = vPad)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (style.showLiveDot && state is WidgetScheduleState.InLesson) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(accentColor.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(4.5.dp)
                                        .clip(CircleShape)
                                        .background(accentColor)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        if (style.showHeaderStatus) {
                            Text(
                                text = leftText,
                                color = mutedColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    val badgeModifier = if (style.timerBadgeStyle == TimerBadgeStyle.GLASS_PILL) {
                        Modifier
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.16f))
                            .border(
                                0.7.dp,
                                (if (style.isLightSurface()) accentColor else Color.White).copy(alpha = 0.28f),
                                CircleShape
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    } else {
                        Modifier
                    }

                    Box(modifier = badgeModifier) {
                        Text(
                            text = rightText,
                            color = if (state is WidgetScheduleState.InLesson) accentColor else secondaryColor,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }

                if (state is WidgetScheduleState.InLesson && style.showProgressBar) {
                    Spacer(modifier = Modifier.height(6.dp))
                    PreviewProgressBar(
                        percent = state.progressPercent,
                        trackColor = dividerColor,
                        fillColor = accentColor,
                        style = style.progressStyle
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = state.title,
                    color = titleColor,
                    fontSize = style.titleSize.sp.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val activeRoom = when (state) {
                    is WidgetScheduleState.InLesson -> state.currentLesson.room
                    is WidgetScheduleState.InBreak -> state.nextLesson.room
                    is WidgetScheduleState.BeforeSchool -> state.firstLesson.room
                    is WidgetScheduleState.NextSchoolDay -> state.firstLesson.room
                }
                val roomSuffix = if (activeRoom.isNotBlank()) " • каб. $activeRoom" else ""
                if (style.timeSubtitleMode != CardTimeSubtitleMode.HIDDEN) {
                    Spacer(modifier = Modifier.height(2.dp))
                    val subtitleText = if (style.timeSubtitleMode == CardTimeSubtitleMode.UNTIL) {
                        val endPart = state.subtitle.substringAfter("—").trim()
                        val base = if (endPart.isNotEmpty() && endPart != state.subtitle) "до $endPart" else state.subtitle
                        "$base$roomSuffix"
                    } else {
                        "${state.subtitle}$roomSuffix"
                    }
                    Text(
                        text = subtitleText,
                        color = mutedColor,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                } else if (activeRoom.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "каб. $activeRoom",
                        color = mutedColor,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                val footerNote = state.footerNote
                val hasUpcoming = footerNote != null || (previewMaxRows > 0 && state.nextLessons.isNotEmpty())
                if (hasUpcoming && style.dividerStyle != DividerLineStyle.NONE) {
                    PreviewDivider(
                        dividerColor = dividerColor,
                        accentColor = accentColor,
                        style = style.dividerStyle
                    )
                } else if (hasUpcoming) {
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (footerNote != null) {
                    Text(
                        text = footerNote,
                        color = mutedColor,
                        fontSize = 12.sp
                    )
                } else if (previewMaxRows > 0 && state.nextLessons.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        state.nextLessons.take(previewMaxRows).forEach { next ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (style.showNextTimes) {
                                    Text(
                                        text = next.startTime,
                                        color = mutedColor,
                                        fontSize = (style.nextListSize.sp - 1f).coerceAtLeast(10f).sp,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.width(46.dp)
                                    )
                                }
                                val itemTitle = if (next.room.isNotBlank()) {
                                    "${next.subject} (${next.room})"
                                } else {
                                    next.subject
                                }
                                Text(
                                    text = if (style.showNextNumbers) "${next.number}. $itemTitle" else itemTitle,
                                    color = secondaryColor,
                                    fontSize = style.nextListSize.sp.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (style.customTagline.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = style.customTagline.trim(),
                        color = mutedColor,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewDivider(
    dividerColor: Color,
    accentColor: Color,
    style: DividerLineStyle
) {
    Spacer(modifier = Modifier.height(8.dp))
    when (style) {
        DividerLineStyle.SOLID -> {
            HorizontalDivider(thickness = 1.dp, color = dividerColor)
        }
        DividerLineStyle.GRADIENT -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(accentColor.copy(alpha = 0.45f), dividerColor, Color.Transparent)
                        )
                    )
            )
        }
        DividerLineStyle.DASHED -> {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
            ) {
                drawLine(
                    color = dividerColor,
                    start = Offset(0f, 0.5f),
                    end = Offset(size.width, 0.5f),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
            }
        }
        DividerLineStyle.NONE -> Unit
    }
    Spacer(modifier = Modifier.height(6.dp))
}

@Composable
private fun PreviewProgressBar(
    percent: Int,
    trackColor: Color,
    fillColor: Color,
    style: ProgressBarStyle
) {
    val clamped = percent.coerceIn(0, 100)
    when (style) {
        ProgressBarStyle.SOLID -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(trackColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((clamped / 100f).coerceIn(0.03f, 1f))
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(fillColor)
                )
            }
        }

        ProgressBarStyle.SEGMENTED -> {
            val filledCount = ceil((clamped / 100.0) * 10).toInt().coerceIn(0, 10)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                repeat(10) { i ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (i < filledCount) fillColor else trackColor)
                    )
                }
            }
        }

        ProgressBarStyle.GLOW -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(trackColor)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth((clamped / 100f).coerceIn(0.04f, 1f))
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(fillColor.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(fillColor)
                    )
                }
            }
        }
    }
}

@Composable
fun WidgetDesignControls(
    style: WidgetStyleConfig,
    onUpdateStyle: ((WidgetStyleConfig) -> WidgetStyleConfig) -> Unit,
    onResetStyle: () -> Unit
) {
    val palette = LocalIosPalette.current
    val activeCardHex = style.resolvedCardColorHex()
    var hexInput by remember(activeCardHex) {
        mutableStateOf("%06X".format(activeCardHex.toInt() and 0xFFFFFF))
    }
    val hsv = remember(activeCardHex) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(activeCardHex.toInt(), it) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        // Quick action row (Randomizer)
        IosGroupedSection {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clickable {
                        val randomCard = CARD_COLOR_SWATCHES.random().second
                        val randomGrad = CARD_COLOR_SWATCHES.random().second
                        val randomAccent = AccentColorOption.entries.random()
                        val randomGlass = Random.nextBoolean()
                        onUpdateStyle {
                            it.copy(
                                customCardColorHex = randomCard,
                                customGradientEndHex = randomGrad,
                                useGradientBg = Random.nextBoolean(),
                                liquidGlass = randomGlass,
                                ambientGlow = Random.nextBoolean(),
                                ambientGlowPercent = Random.nextInt(30, 80),
                                bgOpacityPercent = if (randomGlass) Random.nextInt(45, 82) else Random.nextInt(78, 100),
                                glassGlossPercent = Random.nextInt(50, 95),
                                cornerRadiusDp = listOf(12, 20, 26, 28).random(),
                                accentOption = randomAccent,
                                progressStyle = ProgressBarStyle.entries.random(),
                                dividerStyle = DividerLineStyle.entries.filter { d -> d != DividerLineStyle.NONE }.random(),
                                timerBadgeStyle = TimerBadgeStyle.entries.random()
                            )
                        }
                    }
                    .padding(horizontal = 16.dp)
                    .testTag("randomize_style_button"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Casino,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Подобрать случайный стиль",
                    color = palette.accent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // 1. Presets
        IosGroupedSection(header = "Пресеты") {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WidgetThemePreset.entries.chunked(2).forEach { rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowPresets.forEach { preset ->
                            val selected = style.preset == preset && style.customCardColorHex == null
                            val tileShape = RoundedCornerShape(14.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .clip(tileShape)
                                    .background(
                                        if (selected) palette.accent.copy(alpha = 0.14f) else palette.secondaryFill
                                    )
                                    .then(
                                        if (selected) {
                                            Modifier.border(1.5.dp, palette.accent, tileShape)
                                        } else {
                                            Modifier.border(0.6.dp, palette.separator, tileShape)
                                        }
                                    )
                                    .clickable {
                                        onUpdateStyle {
                                            it.copy(
                                                preset = preset,
                                                customCardColorHex = null,
                                                customGradientEndHex = null,
                                                liquidGlass = preset.defaultLiquidGlass,
                                                bgOpacityPercent = preset.defaultOpacity,
                                                useGradientBg = preset.defaultUseGradient,
                                                ambientGlow = preset.defaultAmbientGlow
                                            )
                                        }
                                    }
                                    .padding(horizontal = 12.dp)
                                    .testTag("theme_preset_${preset.name}"),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(Color(preset.bgColorHex))
                                            .border(1.dp, palette.separator, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = preset.displayName,
                                        color = palette.label,
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Customize EVERYTHING on the card itself ("Что на карточке")
        IosGroupedSection(
            header = "Что на карточке",
            footer = "Настройте каждый элемент внутри карточки виджета — от бейджа таймера до своей подписи внизу."
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Бейдж таймера", color = palette.secondaryLabel, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    IosSegmentedControl(
                        items = TimerBadgeStyle.entries.map { it to it.label },
                        selected = style.timerBadgeStyle,
                        onSelect = { b -> onUpdateStyle { it.copy(timerBadgeStyle = b) } }
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Время текущего урока", color = palette.secondaryLabel, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    IosSegmentedControl(
                        items = CardTimeSubtitleMode.entries.map { it to it.label },
                        selected = style.timeSubtitleMode,
                        onSelect = { m -> onUpdateStyle { it.copy(timeSubtitleMode = m) } }
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Разделительная линия", color = palette.secondaryLabel, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    IosSegmentedControl(
                        items = DividerLineStyle.entries.map { it to it.label },
                        selected = style.dividerStyle,
                        onSelect = { d -> onUpdateStyle { it.copy(dividerStyle = d) } }
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Шкала прогресса", color = palette.secondaryLabel, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    IosSegmentedControl(
                        items = ProgressBarStyle.entries.map { it to it.label },
                        selected = style.progressStyle,
                        onSelect = { p -> onUpdateStyle { it.copy(progressStyle = p) } }
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Размер названия предмета", color = palette.secondaryLabel, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    IosSegmentedControl(
                        items = WidgetTitleSize.entries.map { it to it.label },
                        selected = style.titleSize,
                        onSelect = { s -> onUpdateStyle { it.copy(titleSize = s) } }
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Размер списка следующих уроков", color = palette.secondaryLabel, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    IosSegmentedControl(
                        items = NextListSize.entries.map { it to it.label },
                        selected = style.nextListSize,
                        onSelect = { ls -> onUpdateStyle { it.copy(nextListSize = ls) } }
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Следующих уроков в списке", color = palette.secondaryLabel, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    IosSegmentedControl(
                        items = listOf(-1 to "Авто", 0 to "0", 2 to "2", 4 to "4", 6 to "6"),
                        selected = style.maxNextLessons,
                        onSelect = { c -> onUpdateStyle { it.copy(maxNextLessons = c) } }
                    )
                }
            }

            IosInsetDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Своя подпись",
                    color = palette.label,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.width(120.dp)
                )
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (style.customTagline.isEmpty()) {
                        Text(
                            text = "Например: 9А • Кабинет 204",
                            color = palette.tertiaryLabel,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = style.customTagline,
                        onValueChange = { raw ->
                            onUpdateStyle { it.copy(customTagline = raw.take(40)) }
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = palette.accent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        cursorBrush = SolidColor(palette.accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            IosInsetDivider()
            IosToggleRow(
                title = "День недели и номер урока в шапке",
                checked = style.showHeaderStatus,
                onCheckedChange = { checked -> onUpdateStyle { it.copy(showHeaderStatus = checked) } }
            )
            IosInsetDivider()
            IosToggleRow(
                title = "Живой индикатор (точка Live)",
                checked = style.showLiveDot,
                onCheckedChange = { checked -> onUpdateStyle { it.copy(showLiveDot = checked) } }
            )
            IosInsetDivider()
            IosToggleRow(
                title = "Шкала прогресса урока",
                checked = style.showProgressBar,
                onCheckedChange = { checked -> onUpdateStyle { it.copy(showProgressBar = checked) } }
            )
            IosInsetDivider()
            IosToggleRow(
                title = "Короткий таймер (24м вместо 24 мин)",
                checked = style.compactTimerText,
                onCheckedChange = { checked -> onUpdateStyle { it.copy(compactTimerText = checked) } }
            )
            IosInsetDivider()
            IosToggleRow(
                title = "Проценты в таймере (24 мин • 47%)",
                checked = style.showPercentInTimer,
                onCheckedChange = { checked -> onUpdateStyle { it.copy(showPercentInTimer = checked) } }
            )
            IosInsetDivider()
            IosToggleRow(
                title = "Часы в шапке виджета",
                checked = style.showLiveClockInHeader,
                onCheckedChange = { checked -> onUpdateStyle { it.copy(showLiveClockInHeader = checked) } }
            )
            IosInsetDivider()
            IosToggleRow(
                title = "Время звонков в списке",
                checked = style.showNextTimes,
                onCheckedChange = { checked -> onUpdateStyle { it.copy(showNextTimes = checked) } }
            )
            IosInsetDivider()
            IosToggleRow(
                title = "Номера уроков (2. Химия)",
                checked = style.showNextNumbers,
                onCheckedChange = { checked -> onUpdateStyle { it.copy(showNextNumbers = checked) } }
            )
            IosInsetDivider()
            IosToggleRow(
                title = "Компактные отступы",
                checked = style.compactPadding,
                onCheckedChange = { checked -> onUpdateStyle { it.copy(compactPadding = checked) } }
            )
        }

        // 3. Liquid Glass & Ambient Glow Effects
        IosGroupedSection(header = "Liquid Glass и свечение") {
            IosToggleRow(
                title = "Эффект Liquid Glass",
                checked = style.liquidGlass,
                onCheckedChange = { checked ->
                    onUpdateStyle {
                        it.copy(
                            liquidGlass = checked,
                            bgOpacityPercent = if (checked && it.bgOpacityPercent > 82) 68 else it.bgOpacityPercent
                        )
                    }
                }
            )
            if (style.liquidGlass) {
                IosInsetDivider()
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    IosSliderHeader("Интенсивность блика", "${style.glassGlossPercent}%")
                    IosGlassSlider(
                        value = style.glassGlossPercent.toFloat(),
                        onValueChange = { v -> onUpdateStyle { it.copy(glassGlossPercent = v.roundToInt()) } },
                        valueRange = 0f..100f
                    )
                }
            }
            IosInsetDivider()
            IosToggleRow(
                title = "Неоновое свечение внутри (Ambient Orb)",
                checked = style.ambientGlow,
                onCheckedChange = { checked -> onUpdateStyle { it.copy(ambientGlow = checked) } }
            )
            if (style.ambientGlow) {
                IosInsetDivider()
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    IosSliderHeader("Яркость свечения", "${style.ambientGlowPercent}%")
                    IosGlassSlider(
                        value = style.ambientGlowPercent.toFloat(),
                        onValueChange = { v -> onUpdateStyle { it.copy(ambientGlowPercent = v.roundToInt()) } },
                        valueRange = 0f..100f
                    )
                }
            }
            IosInsetDivider()
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                IosSliderHeader("Прозрачность карточки", "${style.bgOpacityPercent}%")
                IosGlassSlider(
                    value = style.bgOpacityPercent.toFloat(),
                    onValueChange = { v -> onUpdateStyle { it.copy(bgOpacityPercent = v.roundToInt()) } },
                    valueRange = 0f..100f,
                    modifier = Modifier.testTag("opacity_slider")
                )
            }
            IosInsetDivider()
            IosToggleRow(
                title = "Градиентный перелив фона",
                checked = style.useGradientBg,
                onCheckedChange = { checked -> onUpdateStyle { it.copy(useGradientBg = checked) } }
            )
        }

        // 4. Card Color Picker
        IosGroupedSection(header = "Цвет карточки") {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CARD_COLOR_SWATCHES.chunked(6).forEach { rowSwatches ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        rowSwatches.forEach { (name, hex) ->
                            val selected = activeCardHex == hex
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onUpdateStyle { it.copy(customCardColorHex = hex) }
                                    }
                                    .padding(2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) palette.accent else palette.separator,
                                            shape = CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = name,
                                    color = if (selected) palette.label else palette.secondaryLabel,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                IosSliderHeader("Оттенок (Hue)", "${hsv[0].roundToInt()}°")
                IosGlassSlider(
                    value = hsv[0],
                    onValueChange = { newHue ->
                        val newColor = android.graphics.Color.HSVToColor(
                            floatArrayOf(newHue, hsv[1].coerceAtLeast(0.45f), hsv[2].coerceAtLeast(0.25f))
                        )
                        val hexLong = 0xFF000000L or (newColor.toLong() and 0x00FFFFFFL)
                        onUpdateStyle { it.copy(customCardColorHex = hexLong) }
                    },
                    valueRange = 0f..360f
                )

                IosSliderHeader("Яркость цвета", "${(hsv[2] * 100).roundToInt()}%")
                IosGlassSlider(
                    value = hsv[2],
                    onValueChange = { newVal ->
                        val newColor = android.graphics.Color.HSVToColor(
                            floatArrayOf(hsv[0], hsv[1], newVal.coerceIn(0.03f, 1f))
                        )
                        val hexLong = 0xFF000000L or (newColor.toLong() and 0x00FFFFFFL)
                        onUpdateStyle { it.copy(customCardColorHex = hexLong) }
                    },
                    valueRange = 0.03f..1f
                )

                if (style.useGradientBg) {
                    Text("Второй цвет градиента", color = palette.secondaryLabel, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CARD_COLOR_SWATCHES.take(8).forEach { (_, hex) ->
                            val selected = style.resolvedGradientEndHex() == hex
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) palette.accent else palette.separator,
                                        shape = CircleShape
                                    )
                                    .clickable { onUpdateStyle { it.copy(customGradientEndHex = hex) } }
                            )
                        }
                    }
                }
            }

            IosInsetDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("HEX-код цвета", color = palette.label, fontSize = 15.sp, modifier = Modifier.width(136.dp))
                Text("#", color = palette.secondaryLabel, fontSize = 15.sp, fontFamily = FontFamily.Monospace)
                BasicTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        val clean = raw.uppercase().filter { it in '0'..'9' || it in 'A'..'F' }.take(6)
                        hexInput = clean
                        if (clean.length == 6) {
                            val parsed = clean.toLongOrNull(16)
                            if (parsed != null) {
                                onUpdateStyle { it.copy(customCardColorHex = 0xFF000000L or parsed) }
                            }
                        }
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = palette.accent,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    ),
                    cursorBrush = SolidColor(palette.accent),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 5. Accent & Text contrast
        IosGroupedSection(header = "Акцент и контраст текста") {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AccentColorOption.entries.forEach { option ->
                        val selected = style.accentOption == option
                        val dotColor = if (option == AccentColorOption.AUTO) {
                            Color(style.preset.defaultAccentHex)
                        } else {
                            Color(option.colorHex)
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onUpdateStyle { it.copy(accentOption = option) } }
                                .padding(vertical = 2.dp, horizontal = 2.dp)
                                .testTag("accent_${option.name}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) palette.accent else palette.separator,
                                        shape = CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = option.label,
                                color = if (selected) palette.label else palette.secondaryLabel,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Цвет текста", color = palette.secondaryLabel, fontSize = 12.sp)
                    IosSegmentedControl(
                        items = WidgetTextColorMode.entries.map { it to it.label },
                        selected = style.textColorMode,
                        onSelect = { mode -> onUpdateStyle { it.copy(textColorMode = mode) } }
                    )
                }
            }
        }

        // 6. Shape & Border
        IosGroupedSection(header = "Форма и рамка") {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Скругление углов", color = palette.secondaryLabel, fontSize = 12.sp)
                IosSegmentedControl(
                    items = listOf(0 to "0dp", 12 to "12dp", 22 to "22dp", 28 to "28dp"),
                    selected = style.cornerRadiusDp,
                    onSelect = { r -> onUpdateStyle { it.copy(cornerRadiusDp = r) } }
                )
            }
            IosInsetDivider()
            IosToggleRow(
                title = "Рамка виджета",
                checked = style.showBorder,
                onCheckedChange = { checked -> onUpdateStyle { it.copy(showBorder = checked) } }
            )
            if (style.showBorder) {
                IosInsetDivider()
                Column(modifier = Modifier.padding(16.dp)) {
                    IosSegmentedControl(
                        items = listOf(0.8f to "Тонкая", 1.5f to "Средняя", 2.5f to "Жирная"),
                        selected = style.borderWidthDp,
                        onSelect = { w -> onUpdateStyle { it.copy(borderWidthDp = w) } }
                    )
                }
            }
        }

        // Reset Row
        IosGroupedSection {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clickable(onClick = onResetStyle)
                    .testTag("reset_style_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Сбросить стиль по умолчанию",
                    color = IosRed,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun IosSliderHeader(label: String, valueText: String) {
    val palette = LocalIosPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = palette.label, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Text(
            text = valueText,
            color = palette.secondaryLabel,
            fontSize = 14.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun IosToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalIosPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 12.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = palette.label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        )
        IosSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
