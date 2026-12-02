package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.LessonItem
import com.example.model.SchoolDay
import com.example.model.WidgetStyleConfig
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosIndigo
import com.example.ui.theme.IosOrange
import com.example.ui.theme.IosRed
import com.example.ui.theme.LocalIosPalette
import com.example.widget.WidgetScheduleState
import java.time.LocalDate

enum class MainTab(val title: String) {
    SCHEDULE("Расписание"),
    DESIGN("Дизайн")
}

@Composable
fun ScheduleScreen(
    uiState: ScheduleUiState,
    snackbarHostState: SnackbarHostState,
    onSelectDay: (SchoolDay) -> Unit,
    onEditLessonSave: (SchoolDay, Int, String, String, String, String) -> Boolean,
    onResetSchedule: () -> Unit,
    onUpdateWidgetStyle: ((WidgetStyleConfig) -> WidgetStyleConfig) -> Unit,
    onResetWidgetStyle: () -> Unit,
    onPinWidget: () -> Unit,
    onToggleMoscowTime: () -> Unit,
    onToggleAppDarkMode: () -> Unit,
    onToggleLockScreen: (Boolean) -> Unit,
    onRequestBackgroundAndAlarms: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    val palette = LocalIosPalette.current
    var activeTab by remember { mutableStateOf(MainTab.SCHEDULE) }
    var editingLesson by remember { mutableStateOf<LessonItem?>(null) }

    val selectedLessons = uiState.schedules[uiState.selectedDay].orEmpty()
    val activeLessonNumber = (uiState.liveState as? WidgetScheduleState.InLesson)
        ?.takeIf { it.day == uiState.selectedDay }
        ?.currentLesson
        ?.number
    val todaySchoolDay = SchoolDay.fromDayOfWeek(LocalDate.now().dayOfWeek)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = palette.canvas,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 84.dp)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            // iOS 26 atmospheric luminous mesh canvas behind glass cards
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(color = palette.canvas)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.meshTopLeft.copy(alpha = 0.85f), Color.Transparent),
                        center = Offset(size.width * 0.14f, size.height * 0.10f),
                        radius = size.width * 0.72f
                    ),
                    center = Offset(size.width * 0.14f, size.height * 0.10f),
                    radius = size.width * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.meshTopRight.copy(alpha = 0.75f), Color.Transparent),
                        center = Offset(size.width * 0.90f, size.height * 0.22f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 0.90f, size.height * 0.22f),
                    radius = size.width * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.meshBottom.copy(alpha = 0.65f), Color.Transparent),
                        center = Offset(size.width * 0.48f, size.height * 0.78f),
                        radius = size.width * 0.78f
                    ),
                    center = Offset(size.width * 0.48f, size.height * 0.78f),
                    radius = size.width * 0.78f
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // iOS 26 Large Title Navigation Header with Floating Glass Pills
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (activeTab == MainTab.SCHEDULE) {
                                    uiState.selectedDay.displayName.uppercase()
                                } else {
                                    "ВИДЖЕТ НА ЭКРАН"
                                },
                                color = palette.secondaryLabel,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.7.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (activeTab == MainTab.SCHEDULE) {
                                    stringResource(R.string.screen_title)
                                } else {
                                    "Оформление"
                                },
                                color = palette.label,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.7).sp
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (activeTab == MainTab.SCHEDULE && uiState.hasCustomizations) {
                                IosGlassPillButton(
                                    onClick = onResetSchedule,
                                    tint = palette.accent,
                                    icon = Icons.Outlined.Refresh,
                                    label = "Сброс",
                                    modifier = Modifier.testTag("reset_schedule_button")
                                )
                            }
                            IosGlassPillButton(
                                onClick = onToggleAppDarkMode,
                                tint = palette.label,
                                icon = if (uiState.appDarkMode) {
                                    Icons.Outlined.LightMode
                                } else {
                                    Icons.Outlined.DarkMode
                                },
                                contentDescription = "Переключить тему приложения",
                                modifier = Modifier.testTag("toggle_app_theme_button")
                            )
                        }
                    }
                }

                // Live iOS 26 Widget Preview
                item {
                    StyledLiveWidgetPreview(
                        state = uiState.liveState,
                        style = uiState.widgetStyle,
                        showGlassWallpaper = activeTab == MainTab.DESIGN
                    )
                }

                if (activeTab == MainTab.DESIGN) {
                    item {
                        WidgetDesignControls(
                            style = uiState.widgetStyle,
                            onUpdateStyle = onUpdateWidgetStyle,
                            onResetStyle = onResetWidgetStyle
                        )
                    }
                } else {
                    // iOS 26 Liquid Glass Week Strip
                    item {
                        IosCalendarDayStrip(
                            selectedDay = uiState.selectedDay,
                            todayDay = todaySchoolDay,
                            onSelectDay = onSelectDay
                        )
                    }

                    // Liquid Glass Lessons List
                    item {
                        IosGroupedSection(
                            header = "Уроки и звонки • ${uiState.selectedDay.displayName}",
                            footer = "Нажмите на любой урок, чтобы изменить предмет или время звонка."
                        ) {
                            selectedLessons.forEachIndexed { index, lesson ->
                                IosLessonRow(
                                    lesson = lesson,
                                    isCurrent = lesson.number == activeLessonNumber,
                                    onClick = { editingLesson = lesson }
                                )
                                if (index < selectedLessons.lastIndex) {
                                    IosInsetDivider(startIndent = 60.dp)
                                }
                            }
                        }
                    }

                    // iOS 26 Glass Settings & Lock Screen Live Status Section
                    item {
                        IosWidgetSettingsSection(
                            pinnedWidgetCount = uiState.pinnedWidgetCount,
                            useMoscowTime = uiState.useMoscowTime,
                            lockScreenEnabled = uiState.lockScreenEnabled,
                            hasNotificationPermission = uiState.hasNotificationPermission,
                            canExactAlarm = uiState.canExactAlarm,
                            isBatteryOptimizationIgnored = uiState.isBatteryOptimizationIgnored,
                            onPinWidget = onPinWidget,
                            onToggleMoscowTime = onToggleMoscowTime,
                            onToggleLockScreen = onToggleLockScreen,
                            onRequestBackgroundAndAlarms = onRequestBackgroundAndAlarms,
                            onOpenExactAlarmSettings = onOpenExactAlarmSettings,
                            onOpenBatterySettings = onOpenBatterySettings
                        )
                    }
                }
            }

            // Floating iOS 26 Liquid Glass Pill Tab Bar
            IosFloatingGlassTabBar(
                tabs = listOf(
                    Triple(MainTab.SCHEDULE, MainTab.SCHEDULE.title, Icons.Outlined.CalendarToday),
                    Triple(MainTab.DESIGN, MainTab.DESIGN.title, Icons.Outlined.Palette)
                ),
                activeTab = activeTab,
                onSelectTab = { activeTab = it },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    editingLesson?.let { lesson ->
        IosEditLessonSheet(
            lesson = lesson,
            onDismiss = { editingLesson = null },
            onSave = { subject, start, end, room ->
                val ok = onEditLessonSave(uiState.selectedDay, lesson.number, subject, start, end, room)
                if (ok) {
                    editingLesson = null
                }
                ok
            }
        )
    }
}

@Composable
private fun IosCalendarDayStrip(
    selectedDay: SchoolDay,
    todayDay: SchoolDay?,
    onSelectDay: (SchoolDay) -> Unit
) {
    val palette = LocalIosPalette.current
    val stripShape = RoundedCornerShape(26.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = stripShape,
                ambientColor = palette.glassShadow,
                spotColor = palette.glassShadow
            )
            .clip(stripShape)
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
                shape = stripShape
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SchoolDay.entries.forEach { day ->
                val selected = day == selectedDay
                val isToday = day == todayDay
                val pillColor by animateColorAsState(
                    targetValue = when {
                        selected -> palette.accent
                        isToday -> palette.accent.copy(alpha = 0.12f)
                        else -> Color.Transparent
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "day_pill_bg"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelectDay(day) }
                        .padding(vertical = 4.dp)
                        .testTag("day_tab_${day.shortName}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .then(
                                if (selected) {
                                    Modifier.shadow(
                                        elevation = 6.dp,
                                        shape = CircleShape,
                                        ambientColor = palette.accent.copy(alpha = 0.45f),
                                        spotColor = palette.accent.copy(alpha = 0.45f)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clip(CircleShape)
                            .background(pillColor)
                            .then(
                                if (selected) {
                                    Modifier.border(
                                        width = 0.9.dp,
                                        color = Color.White.copy(alpha = 0.55f),
                                        shape = CircleShape
                                    )
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day.shortName,
                            color = when {
                                selected -> Color.White
                                isToday -> palette.accent
                                else -> palette.label
                            },
                            fontSize = 14.sp,
                            fontWeight = if (selected || isToday) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .size(width = if (isToday) 12.dp else 4.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(if (isToday) palette.accent else Color.Transparent)
                    )
                }
            }
        }
    }
}

@Composable
private fun IosLessonRow(
    lesson: LessonItem,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalIosPalette.current
    val badgeShape = RoundedCornerShape(10.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("lesson_card_${lesson.number}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Concentric iOS 26 Glass Number Badge
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(badgeShape)
                .background(
                    if (isCurrent) {
                        Brush.verticalGradient(
                            colors = listOf(palette.accent, palette.accent.copy(alpha = 0.82f))
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(palette.secondaryFill, palette.secondaryFill.copy(alpha = 0.6f))
                        )
                    }
                )
                .border(
                    width = 0.8.dp,
                    color = if (isCurrent) Color.White.copy(alpha = 0.50f) else palette.glassBorderStart,
                    shape = badgeShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = lesson.number.toString(),
                color = if (isCurrent) Color.White else palette.label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = lesson.subject,
                    color = palette.label,
                    fontSize = 16.sp,
                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isCurrent) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(IosGreen.copy(alpha = if (palette.isDark) 0.22f else 0.16f))
                            .border(0.7.dp, IosGreen.copy(alpha = 0.45f), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "СЕЙЧАС",
                            color = if (palette.isDark) IosGreen else Color(0xFF159B3B),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            val timeWithRoom = if (lesson.room.isNotBlank()) {
                "${lesson.startTime} — ${lesson.endTime} • каб. ${lesson.room}"
            } else {
                "${lesson.startTime} — ${lesson.endTime}"
            }
            Text(
                text = timeWithRoom,
                color = palette.secondaryLabel,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = stringResource(R.string.edit_lesson_title),
            tint = palette.tertiaryLabel,
            modifier = Modifier
                .size(20.dp)
                .testTag("edit_lesson_${lesson.number}")
        )
    }
}

@Composable
private fun IosWidgetSettingsSection(
    pinnedWidgetCount: Int,
    useMoscowTime: Boolean,
    lockScreenEnabled: Boolean,
    hasNotificationPermission: Boolean,
    canExactAlarm: Boolean,
    isBatteryOptimizationIgnored: Boolean,
    onPinWidget: () -> Unit,
    onToggleMoscowTime: () -> Unit,
    onToggleLockScreen: (Boolean) -> Unit,
    onRequestBackgroundAndAlarms: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    val palette = LocalIosPalette.current
    val lockScreenBadgeShape = RoundedCornerShape(10.dp)
    val lockScreenActive = lockScreenEnabled && hasNotificationPermission

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Dedicated iOS 26 Lock Screen Live Status Card
        IosGroupedSection(
            header = "Экран блокировки",
            footer = "Показывает обратный отсчёт до звонка, следующий урок и кабинет прямо на экране блокировки."
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(lockScreenBadgeShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    palette.accent.copy(alpha = if (palette.isDark) 0.28f else 0.18f),
                                    palette.accent.copy(alpha = if (palette.isDark) 0.14f else 0.08f)
                                )
                            )
                        )
                        .border(0.8.dp, palette.accent.copy(alpha = 0.36f), lockScreenBadgeShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LockClock,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Таймер на экране блокировки",
                        color = palette.label,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = when {
                            lockScreenActive -> "Активно • отсчёт до звонка и кабинет"
                            lockScreenEnabled && !hasNotificationPermission -> "Нажмите для разрешения уведомлений"
                            else -> "Выключено"
                        },
                        color = if (lockScreenEnabled && !hasNotificationPermission) IosOrange else palette.secondaryLabel,
                        fontSize = 12.sp
                    )
                }
                IosSwitch(
                    checked = lockScreenActive,
                    onCheckedChange = onToggleLockScreen,
                    modifier = Modifier.testTag("lock_screen_switch")
                )
            }
            if (lockScreenEnabled && !hasNotificationPermission) {
                IosInsetDivider(startIndent = 62.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable { onToggleLockScreen(true) }
                        .padding(horizontal = 18.dp)
                        .testTag("grant_lock_screen_permission_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Включить показ на экране блокировки",
                        color = palette.accent,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        IosGroupedSection(header = stringResource(R.string.widget_card_title)) {
            IosSettingStatusRow(
                icon = Icons.Outlined.Schedule,
                iconTint = IosIndigo,
                title = "Часовой пояс",
                valueText = if (useMoscowTime) "Москва" else "Системный",
                onClick = onToggleMoscowTime
            )
            IosInsetDivider(startIndent = 62.dp)
            IosSettingStatusRow(
                icon = Icons.Outlined.Widgets,
                iconTint = palette.accent,
                title = "Виджеты на экране",
                valueText = pinnedWidgetCount.toString(),
                onClick = onPinWidget
            )
            IosInsetDivider(startIndent = 62.dp)
            IosSettingStatusRow(
                icon = Icons.Outlined.Alarm,
                iconTint = if (canExactAlarm) IosGreen else IosOrange,
                title = "Точные будильники",
                valueText = if (canExactAlarm) "Вкл" else "Выкл",
                onClick = onOpenExactAlarmSettings
            )
            IosInsetDivider(startIndent = 62.dp)
            IosSettingStatusRow(
                icon = Icons.Outlined.BatteryChargingFull,
                iconTint = if (isBatteryOptimizationIgnored) IosGreen else IosOrange,
                title = "Фоновая работа",
                valueText = if (isBatteryOptimizationIgnored) "Без огранич." else "Экономия",
                onClick = onOpenBatterySettings
            )
        }

        // iOS 26 Frosted Action Group
        IosGroupedSection {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clickable(onClick = onPinWidget)
                    .padding(horizontal = 18.dp)
                    .testTag("pin_widget_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.btn_add_widget),
                    color = palette.accent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = palette.accent.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
            IosInsetDivider(startIndent = 18.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clickable(onClick = onRequestBackgroundAndAlarms)
                    .padding(horizontal = 18.dp)
                    .testTag("permissions_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.btn_permissions),
                    color = palette.accent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = palette.accent.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun IosSettingStatusRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    valueText: String,
    onClick: () -> Unit
) {
    val palette = LocalIosPalette.current
    val badgeShape = RoundedCornerShape(10.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // iOS 26 Tinted Frosted Glass Squircle Icon Badge (replaces flat iOS 18 squares)
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(badgeShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            iconTint.copy(alpha = if (palette.isDark) 0.28f else 0.18f),
                            iconTint.copy(alpha = if (palette.isDark) 0.14f else 0.08f)
                        )
                    )
                )
                .border(
                    width = 0.8.dp,
                    color = iconTint.copy(alpha = 0.36f),
                    shape = badgeShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            color = palette.label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valueText,
            color = palette.secondaryLabel,
            fontSize = 14.5.sp
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.tertiaryLabel,
            modifier = Modifier.size(18.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IosEditLessonSheet(
    lesson: LessonItem,
    onDismiss: () -> Unit,
    onSave: (subject: String, startTime: String, endTime: String, room: String) -> Boolean
) {
    val palette = LocalIosPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var subject by remember(lesson) { mutableStateOf(lesson.subject) }
    var startTime by remember(lesson) { mutableStateOf(lesson.startTime) }
    var endTime by remember(lesson) { mutableStateOf(lesson.endTime) }
    var room by remember(lesson) { mutableStateOf(lesson.room) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val invalidTimeMsg = stringResource(R.string.msg_invalid_time)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.sheetBackground,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 40.dp, height = 5.dp)
                    .clip(CircleShape)
                    .background(palette.tertiaryLabel.copy(alpha = 0.45f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp)
        ) {
            // iOS 26 Floating Glass Sheet Navigation Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IosGlassPillButton(
                    onClick = onDismiss,
                    tint = palette.secondaryLabel,
                    label = stringResource(R.string.btn_cancel)
                )
                Text(
                    text = "Урок №${lesson.number}",
                    color = palette.label,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clickable {
                            val saved = onSave(subject, startTime, endTime, room)
                            if (!saved) {
                                errorMessage = invalidTimeMsg
                            }
                        }
                        .testTag("save_lesson_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .shadow(6.dp, CircleShape, ambientColor = palette.accent.copy(alpha = 0.35f))
                            .clip(CircleShape)
                            .background(palette.accent)
                            .border(0.9.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Готово",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val formShape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, formShape, ambientColor = palette.glassShadow)
                    .clip(formShape)
                    .background(palette.sheetFieldSurface)
                    .border(1.dp, palette.glassBorderStart, formShape)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    IosFormRow(
                        label = stringResource(R.string.label_subject),
                        value = subject,
                        onValueChange = { subject = it },
                        modifier = Modifier.testTag("edit_subject_input")
                    )
                    IosInsetDivider(startIndent = 16.dp)
                    IosFormRow(
                        label = stringResource(R.string.label_room),
                        value = room,
                        placeholder = "Например: 204",
                        onValueChange = { room = it.take(16) },
                        modifier = Modifier.testTag("edit_room_input")
                    )
                    IosInsetDivider(startIndent = 16.dp)
                    IosFormRow(
                        label = stringResource(R.string.label_start_time),
                        value = startTime,
                        onValueChange = {
                            startTime = it
                            errorMessage = null
                        },
                        modifier = Modifier.testTag("edit_start_input")
                    )
                    IosInsetDivider(startIndent = 16.dp)
                    IosFormRow(
                        label = stringResource(R.string.label_end_time),
                        value = endTime,
                        onValueChange = {
                            endTime = it
                            errorMessage = null
                        },
                        modifier = Modifier.testTag("edit_end_input")
                    )
                }
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorMessage!!,
                    color = IosRed,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun IosFormRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null
) {
    val palette = LocalIosPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = palette.label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(126.dp)
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty() && placeholder != null) {
                Text(
                    text = placeholder,
                    color = palette.tertiaryLabel,
                    fontSize = 15.sp
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = palette.accent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(palette.accent),
                modifier = modifier.fillMaxWidth()
            )
        }
    }
}
