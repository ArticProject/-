package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.IosGreen
import com.example.ui.theme.LocalIosPalette

@Composable
fun IosGroupedSection(
    header: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalIosPalette.current
    val cardShape = RoundedCornerShape(26.dp)

    Column(modifier = Modifier.fillMaxWidth()) {
        if (header != null) {
            Text(
                text = header.uppercase(),
                color = palette.secondaryLabel,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp,
                modifier = Modifier.padding(start = 18.dp, bottom = 7.dp)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (palette.isDark) 12.dp else 10.dp,
                    shape = cardShape,
                    ambientColor = palette.glassShadow,
                    spotColor = palette.glassShadow
                )
                .clip(cardShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(palette.glassSurfaceTop, palette.glassSurfaceBottom)
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            palette.glassBorderStart,
                            palette.glassBorderMid,
                            palette.glassBorderEnd
                        )
                    ),
                    shape = cardShape
                )
        ) {
            Column(modifier = Modifier.fillMaxWidth(), content = content)
        }
        if (footer != null) {
            Text(
                text = footer,
                color = palette.secondaryLabel,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(start = 18.dp, top = 7.dp, end = 18.dp)
            )
        }
    }
}

@Composable
fun IosGlassPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    icon: ImageVector? = null,
    label: String? = null,
    contentDescription: String? = label
) {
    val palette = LocalIosPalette.current
    val effectiveTint = tint ?: palette.label
    val shape = CircleShape

    Box(
        modifier = modifier
            .height(48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .height(38.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = shape,
                    ambientColor = palette.glassShadow,
                    spotColor = palette.glassShadow
                )
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(palette.floatingBarTop, palette.floatingBarBottom)
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            palette.glassBorderStart,
                            palette.glassBorderMid,
                            palette.glassBorderEnd
                        )
                    ),
                    shape = shape
                )
                .padding(horizontal = if (label != null) 14.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = effectiveTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (label != null) {
                Text(
                    text = label,
                    color = effectiveTint,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun IosInsetDivider(startIndent: Dp = 18.dp) {
    val palette = LocalIosPalette.current
    HorizontalDivider(
        modifier = Modifier.padding(start = startIndent),
        thickness = 0.5.dp,
        color = palette.separator
    )
}

@Composable
fun IosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIosPalette.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) IosGreen else palette.tertiaryFill,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "ios26_switch_track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 23.dp else 3.dp,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ios26_switch_thumb"
    )

    Box(
        modifier = modifier
            .size(width = 56.dp, height = 48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 56.dp, height = 32.dp)
                .clip(CircleShape)
                .background(trackColor)
                .border(
                    width = 0.75.dp,
                    color = if (checked) Color.White.copy(alpha = 0.35f) else palette.glassBorderEnd,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            // iOS 26 oblong crystal glass thumb capsule
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(width = 30.dp, height = 26.dp)
                    .shadow(4.dp, CircleShape, ambientColor = Color(0x33000000))
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White,
                                Color(0xFFF2F5FA)
                            )
                        )
                    )
                    .border(
                        width = 0.8.dp,
                        color = Color.White,
                        shape = CircleShape
                    )
            )
        }
    }
}

@Composable
fun <T> IosSegmentedControl(
    items: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIosPalette.current
    val outerShape = RoundedCornerShape(16.dp)
    val innerShape = RoundedCornerShape(13.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(outerShape)
            .background(palette.segmentedTrack)
            .border(0.6.dp, palette.separator, outerShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        items.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(
                        if (isSelected) {
                            Modifier
                                .shadow(
                                    elevation = 4.dp,
                                    shape = innerShape,
                                    ambientColor = palette.glassShadow,
                                    spotColor = palette.glassShadow
                                )
                                .clip(innerShape)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            palette.segmentedPill,
                                            palette.segmentedPill.copy(alpha = 0.90f)
                                        )
                                    )
                                )
                                .border(
                                    0.8.dp,
                                    palette.segmentedPillBorder,
                                    innerShape
                                )
                        } else {
                            Modifier.clip(innerShape)
                        }
                    )
                    .clickable { onSelect(value) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (isSelected) palette.label else palette.secondaryLabel,
                    fontSize = 12.5.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IosGlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier
) {
    val palette = LocalIosPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val fraction = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.001f))
        .coerceIn(0f, 1f)

    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        interactionSource = interactionSource,
        modifier = modifier,
        colors = SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = palette.accent,
            inactiveTrackColor = palette.segmentedTrack
        ),
        thumb = {
            // iOS 26 elongated crystal glass thumb pill
            Box(
                modifier = Modifier
                    .size(width = 30.dp, height = 22.dp)
                    .shadow(5.dp, CircleShape, ambientColor = palette.glassShadow, spotColor = palette.glassShadow)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.White, Color(0xFFF1F5FC))
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White,
                        shape = CircleShape
                    )
            )
        },
        track = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(palette.segmentedTrack),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceAtLeast(0.02f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    palette.accent.copy(alpha = 0.85f),
                                    palette.accent
                                )
                            )
                        )
                )
            }
        }
    )
}

@Composable
fun IosFloatingGlassTabBar(
    tabs: List<Triple<MainTab, String, ImageVector>>,
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIosPalette.current
    val selectedIndex = tabs.indexOfFirst { it.first == activeTab }.coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 36.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        val pillShape = CircleShape
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .fillMaxWidth()
                .height(64.dp)
                .shadow(
                    elevation = 18.dp,
                    shape = pillShape,
                    ambientColor = palette.glassShadow,
                    spotColor = palette.glassShadow
                )
                .clip(pillShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(palette.floatingBarTop, palette.floatingBarBottom)
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            palette.floatingBarBorder,
                            palette.glassBorderMid,
                            palette.glassBorderEnd
                        )
                    ),
                    shape = pillShape
                )
                .padding(5.dp)
        ) {
            val count = tabs.size.coerceAtLeast(1)
            val tabWidth = maxWidth / count
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "glass_tab_indicator"
            )

            // Sliding Liquid Glass indicator capsule
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .fillMaxHeight()
                    .shadow(
                        elevation = if (palette.isDark) 4.dp else 6.dp,
                        shape = CircleShape,
                        ambientColor = palette.glassShadow
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(palette.floatingPillTop, palette.floatingPillBottom)
                        )
                    )
                    .border(
                        width = 0.9.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                palette.glassBorderStart,
                                palette.glassBorderMid,
                                palette.glassBorderEnd
                            )
                        ),
                        shape = CircleShape
                    )
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { (tab, title, icon) ->
                    val selected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectTab(tab) }
                            .testTag("main_tab_${tab.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = icon,
                                contentDescription = title,
                                tint = if (selected) palette.accent else palette.secondaryLabel,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = title,
                                color = if (selected) palette.accent else palette.secondaryLabel,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
