package com.winterarc101.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EggAlt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.winterarc101.app.data.local.entity.DailyLogEntity
import com.winterarc101.app.data.model.WinterArcConstants
import com.winterarc101.app.domain.ArcTimeUtils
import com.winterarc101.app.domain.BodyMetricsCalculator
import com.winterarc101.app.ui.CoreExerciseType
import com.winterarc101.app.ui.MainViewModel
import com.winterarc101.app.ui.WinterArcUiState
import com.winterarc101.app.ui.components.ArcCard
import com.winterarc101.app.ui.components.CircularIconGauge
import com.winterarc101.app.ui.components.LitCardVariant
import com.winterarc101.app.ui.components.MonochromeProgressLine
import com.winterarc101.app.ui.components.tactilePress
import com.winterarc101.app.ui.theme.WinterArcColors
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.max

enum class GoalDetailType(val title: String, val noteKey: String, val icon: ImageVector) {
    CALORIES("Calories", "CALORIES", Icons.Default.LocalFireDepartment),
    PROTEIN("Protein", "PROTEIN", Icons.Default.EggAlt),
    STEPS("Steps", "STEPS", Icons.Default.DirectionsWalk),
    SLEEP("Sleep", "SLEEP", Icons.Default.Bedtime),
    CORE("Direct Core", "CORE", Icons.Default.AccessibilityNew),
    WORKOUTS("Workouts", "WORKOUTS", Icons.Default.FitnessCenter)
}

private enum class GoalDetailTimeframe(val label: String) {
    DAY("Day"),
    WEEK("Week"),
    MONTH("Month")
}

private data class GoalChartPoint(
    val date: LocalDate,
    val value: Double,
    val target: Double,
    val hit: Boolean,
    val barColor: Color,
    val dayAbbr: String,
    val dayNumLabel: String
)

@Composable
fun GoalDetailScreen(
    goalType: GoalDetailType,
    state: WinterArcUiState,
    viewModel: MainViewModel,
    onActiveGoalChanged: (GoalDetailType) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val scope = rememberCoroutineScope()
    val log = state.selectedLog
    val examMode = log.isExamMode
    val examRed = Color(0xFFEF4444)
    val themeAccent by animateColorAsState(
        targetValue = if (examMode) examRed else WinterArcColors.Primary,
        animationSpec = tween(durationMillis = 350),
        label = "detailThemeAccent"
    )
    val themeOnAccent by animateColorAsState(
        targetValue = if (examMode) Color.White else WinterArcColors.OnPrimary,
        animationSpec = tween(durationMillis = 350),
        label = "detailThemeOnAccent"
    )

    var timeframe by remember { mutableStateOf(GoalDetailTimeframe.DAY) }
    var inspectedDate by remember { mutableStateOf(state.selectedDate) }
    var showCalendarDialog by remember { mutableStateOf(false) }
    var showMonthPickerDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.selectedDate) {
        inspectedDate = state.selectedDate
    }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US) }
    val shortRangeFmt = remember { DateTimeFormatter.ofPattern("MMM d", Locale.US) }
    val monthTitleFmt = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US) }
    val intFormat = remember { NumberFormat.getIntegerInstance(Locale.US) }

    val allGoals = GoalDetailType.entries
    val initialGoalPage = remember(goalType) { allGoals.indexOf(goalType).coerceAtLeast(0) }
    val goalPagerState = rememberPagerState(
        initialPage = initialGoalPage,
        pageCount = { allGoals.size }
    )
    val activeGoalType = allGoals[goalPagerState.currentPage]
    val currentOnActiveGoalChanged by rememberUpdatedState(onActiveGoalChanged)

    LaunchedEffect(goalPagerState) {
        snapshotFlow { goalPagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
                currentOnActiveGoalChanged(allGoals[page])
            }
    }

    val totalArcDays = WinterArcConstants.TOTAL_DAYS
    val selectedPageIndex = (state.currentDayNumber - 1).coerceIn(0, totalArcDays - 1)
    val arcDates = remember {
        generateSequence(WinterArcConstants.START_DATE) {
            if (it.isBefore(WinterArcConstants.GOAL_DATE)) it.plusDays(1) else null
        }.toList()
    }

    val timelineListState = rememberLazyListState(
        initialFirstVisibleItemIndex = (selectedPageIndex - 3).coerceIn(0, (arcDates.size - 1).coerceAtLeast(0))
    )

    // Scroll timeline cleanly when switching into Week/Month or stepping selectedDate
    LaunchedEffect(timeframe, state.selectedDate) {
        if (timeframe == GoalDetailTimeframe.WEEK) {
            val weekStart = state.selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .coerceIn(WinterArcConstants.START_DATE, WinterArcConstants.GOAL_DATE)
            val idx = ChronoUnit.DAYS.between(WinterArcConstants.START_DATE, weekStart).toInt()
                .coerceIn(0, (arcDates.size - 1).coerceAtLeast(0))
            timelineListState.animateScrollToItem(idx)
        } else if (timeframe == GoalDetailTimeframe.MONTH) {
            val monthStart = YearMonth.from(state.selectedDate).atDay(1)
                .coerceIn(WinterArcConstants.START_DATE, WinterArcConstants.GOAL_DATE)
            val idx = ChronoUnit.DAYS.between(WinterArcConstants.START_DATE, monthStart).toInt()
                .coerceIn(0, (arcDates.size - 1).coerceAtLeast(0))
            timelineListState.animateScrollToItem(idx)
        }
    }

    // Visible range derived from horizontal timeline scroll
    val visibleRangeDates by remember(timeframe) {
        derivedStateOf {
            val visibleInfo = timelineListState.layoutInfo.visibleItemsInfo
            if (visibleInfo.isEmpty() || arcDates.isEmpty()) {
                if (timeframe == GoalDetailTimeframe.WEEK) {
                    val ws = state.selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                    ws to ws.plusDays(6)
                } else {
                    state.selectedDate to state.selectedDate
                }
            } else if (timeframe == GoalDetailTimeframe.WEEK) {
                val firstIdx = visibleInfo.first().index.coerceIn(0, arcDates.lastIndex)
                val visStart = arcDates[firstIdx]
                val visEnd = visStart.plusDays(6).coerceAtMost(WinterArcConstants.GOAL_DATE)
                val clampedStart = if (ChronoUnit.DAYS.between(visStart, visEnd) < 6) {
                    visEnd.minusDays(6).coerceAtLeast(WinterArcConstants.START_DATE)
                } else {
                    visStart
                }
                clampedStart to visEnd
            } else {
                val firstIdx = visibleInfo.first().index.coerceIn(0, arcDates.lastIndex)
                val lastIdx = visibleInfo.last().index.coerceIn(firstIdx, arcDates.lastIndex)
                arcDates[firstIdx] to arcDates[lastIdx]
            }
        }
    }

    val logicalToday = ArcTimeUtils.logicalToday()
    val (jumpVisible, jumpIsFuture) = when (timeframe) {
        GoalDetailTimeframe.DAY -> (state.selectedDate != logicalToday) to state.selectedDate.isAfter(logicalToday)
        GoalDetailTimeframe.WEEK, GoalDetailTimeframe.MONTH -> {
            val (visStart, visEnd) = visibleRangeDates
            val outside = logicalToday.isBefore(visStart) || logicalToday.isAfter(visEnd)
            outside to visStart.isAfter(logicalToday)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WinterArcColors.AppBackgroundBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(themeAccent.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.width * 0.9f
                    ),
                    center = Offset(size.width * 0.5f, 0f),
                    radius = size.width * 0.9f
                )
            }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky Header: Back + Goal Title + Day Badge + Range-Aware Date Selector + Day/Week/Month Toggle
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = WinterArcColors.SurfaceContainerHigh,
                            border = BorderStroke(1.dp, WinterArcColors.Border),
                            modifier = Modifier
                                .size(38.dp)
                                .tactilePress(onBack)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = WinterArcColors.TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "GOAL DETAILS",
                                color = themeAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                            Text(
                                text = activeGoalType.title,
                                color = WinterArcColors.TextPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                allGoals.forEachIndexed { idx, _ ->
                                    val isCurrent = idx == goalPagerState.currentPage
                                    Box(
                                        modifier = Modifier
                                            .size(width = if (isCurrent) 14.dp else 5.dp, height = 4.dp)
                                            .clip(CircleShape)
                                            .background(if (isCurrent) themeAccent else WinterArcColors.Border)
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        color = WinterArcColors.SurfaceContainerHigh.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, themeAccent.copy(alpha = 0.40f))
                    ) {
                        Text(
                            text = "DAY ${WinterArcConstants.dayNumberForDate(inspectedDate)} / ${WinterArcConstants.TOTAL_DAYS}",
                            color = themeAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }

                // Range-Aware Date Selector Bar (Adapts to Day / Week / Month)
                ArcCard(
                    litVariant = LitCardVariant.DEFAULT,
                    cornerRadius = 20.dp,
                    contentPadding = 0.dp
                ) {
                    val rangeLabel = when (timeframe) {
                        GoalDetailTimeframe.DAY -> {
                            val d = state.selectedDate
                            "${d.format(shortRangeFmt).uppercase(Locale.US)} · DAY ${state.currentDayNumber}"
                        }
                        GoalDetailTimeframe.WEEK -> {
                            val (visStart, visEnd) = visibleRangeDates
                            "${visStart.format(shortRangeFmt).uppercase(Locale.US)} – ${visEnd.format(shortRangeFmt).uppercase(Locale.US)}"
                        }
                        GoalDetailTimeframe.MONTH -> {
                            val (visStart, visEnd) = visibleRangeDates
                            val midDate = visStart.plusDays(ChronoUnit.DAYS.between(visStart, visEnd) / 2)
                            midDate.format(monthTitleFmt).uppercase(Locale.US)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                when (timeframe) {
                                    GoalDetailTimeframe.DAY -> viewModel.stepSelectedDate(-1)
                                    GoalDetailTimeframe.WEEK -> viewModel.stepSelectedDate(-7)
                                    GoalDetailTimeframe.MONTH -> {
                                        val prevMonth = YearMonth.from(state.selectedDate).minusMonths(1).atDay(1)
                                            .coerceIn(WinterArcConstants.START_DATE, WinterArcConstants.GOAL_DATE)
                                        viewModel.selectDate(prevMonth)
                                    }
                                }
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous",
                                tint = WinterArcColors.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (timeframe == GoalDetailTimeframe.MONTH) {
                                        showMonthPickerDialog = true
                                    } else {
                                        showCalendarDialog = true
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Pick range",
                                tint = themeAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = rangeLabel,
                                color = WinterArcColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            )
                        }
                        IconButton(
                            onClick = {
                                when (timeframe) {
                                    GoalDetailTimeframe.DAY -> viewModel.stepSelectedDate(1)
                                    GoalDetailTimeframe.WEEK -> viewModel.stepSelectedDate(7)
                                    GoalDetailTimeframe.MONTH -> {
                                        val nextMonth = YearMonth.from(state.selectedDate).plusMonths(1).atDay(1)
                                            .coerceIn(WinterArcConstants.START_DATE, WinterArcConstants.GOAL_DATE)
                                        viewModel.selectDate(nextMonth)
                                    }
                                }
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Next",
                                tint = WinterArcColors.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    val arcProgress = (WinterArcConstants.dayNumberForDate(inspectedDate).toFloat() / WinterArcConstants.TOTAL_DAYS.toFloat())
                        .coerceIn(0f, 1f)
                    MonochromeProgressLine(
                        progress = arcProgress,
                        trackColor = WinterArcColors.SurfaceLowest,
                        fillColor = themeAccent,
                        height = 2.dp
                    )
                }

                // Segmented Selector: Day | Week | Month
                Surface(
                    color = WinterArcColors.SurfaceLowest,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, WinterArcColors.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        GoalDetailTimeframe.entries.forEach { tf ->
                            val active = tf == timeframe
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (active) themeAccent else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { timeframe = tf }
                            ) {
                                Text(
                                    text = tf.label,
                                    color = if (active) themeOnAccent else WinterArcColors.TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalPager(
                state = goalPagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { goalPage ->
                val pageGoalType = allGoals[goalPage]
                if (timeframe == GoalDetailTimeframe.DAY) {
                    DayHeroDetailBody(
                        goalType = pageGoalType,
                        state = state,
                        viewModel = viewModel,
                        themeAccent = themeAccent,
                        themeOnAccent = themeOnAccent,
                        intFormat = intFormat,
                        dateFormatter = dateFormatter
                    )
                } else {
                    val allArcPoints = remember(state.allDailyLogs, pageGoalType, state.settings.examModeEnabled, themeAccent) {
                        buildAllArcPoints(
                            goalType = pageGoalType,
                            allLogs = state.allDailyLogs,
                            fallbackExamMode = state.settings.examModeEnabled,
                            accent = themeAccent
                        )
                    }
                    // Week / Month Horizontally Scrollable Graph + Stats + Inspected Day Card (tap bar = inspect only)
                    val (visStart, visEnd) = visibleRangeDates
                    val activePeriodPoints = remember(allArcPoints, timeframe, visStart, visEnd) {
                        if (timeframe == GoalDetailTimeframe.WEEK) {
                            allArcPoints.filter { !it.date.isBefore(visStart) && !it.date.isAfter(visEnd) }
                        } else {
                            val ym = YearMonth.from(visStart.plusDays(ChronoUnit.DAYS.between(visStart, visEnd) / 2))
                            allArcPoints.filter { YearMonth.from(it.date) == ym }
                        }
                    }
                    val nonZero = activePeriodPoints.filter { it.value > 0.0 }
                    val periodAvg = if (nonZero.isNotEmpty()) nonZero.map { it.value }.average() else 0.0
                    val hitCount = activePeriodPoints.count { it.hit }
                    val periodTotal = activePeriodPoints.size.coerceAtLeast(1)
                    val bestVal = activePeriodPoints.maxOfOrNull { it.value } ?: 0.0

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 72.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            ArcCard(
                                litVariant = LitCardVariant.DEFAULT,
                                borderColor = WinterArcColors.Border,
                                cornerRadius = 24.dp,
                                contentPadding = 16.dp
                            ) {
                                val inspectedPoint = allArcPoints.firstOrNull { it.date == inspectedDate }
                                if (inspectedPoint != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = inspectedPoint.date.format(shortRangeFmt).uppercase(Locale.US),
                                            color = WinterArcColors.TextSecondary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = inspectedPoint.barColor.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, inspectedPoint.barColor.copy(alpha = 0.55f))
                                        ) {
                                            Text(
                                                text = formatGoalMetricValue(pageGoalType, inspectedPoint.value, intFormat),
                                                color = inspectedPoint.barColor,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                style = TextStyle(fontFeatureSettings = "tnum"),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                }

                                ScrollableGoalTimelineChart(
                                    points = allArcPoints,
                                    listState = timelineListState,
                                    inspectedDate = inspectedDate,
                                    targetLineValue = inspectedPoint?.target ?: defaultTargetForGoal(pageGoalType, examMode),
                                    accentColor = themeAccent,
                                    isMonthView = timeframe == GoalDetailTimeframe.MONTH,
                                    onInspectDate = { inspectedDate = it }
                                )
                            }
                        }

                        // 3 Summary Stats Tiles
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                DetailStatTile(
                                    label = "AVERAGE",
                                    value = formatGoalMetricValue(pageGoalType, periodAvg, intFormat),
                                    accent = themeAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                DetailStatTile(
                                    label = "HIT RATE",
                                    value = "$hitCount / $periodTotal",
                                    accent = themeAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                DetailStatTile(
                                    label = if (pageGoalType == GoalDetailType.CALORIES) "STREAK" else "BEST",
                                    value = if (pageGoalType == GoalDetailType.CALORIES) {
                                        "${state.streakDays}d"
                                    } else {
                                        formatGoalMetricValue(pageGoalType, bestVal, intFormat)
                                    },
                                    accent = themeAccent,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                    // Inspected Day Detail Card (updates on tap without jumping)
                    item {
                        val inspectedLog = state.allDailyLogs.firstOrNull { it.date == inspectedDate.toString() }
                            ?: DailyLogEntity(date = inspectedDate.toString(), isExamMode = state.settings.examModeEnabled)
                        val inspectedBreakdown = BodyMetricsCalculator.calculateWeeklyCoreBreakdown(state.allDailyLogs, inspectedDate)
                        val inspectedStatus = BodyMetricsCalculator.evaluateDailyTargets(inspectedLog)
                        val noteKey = pageGoalType.noteKey
                        val savedNote = state.allGoalNotes.firstOrNull {
                            it.date == inspectedDate.toString() && it.goalType == noteKey
                        }?.note.orEmpty()

                        val summary = buildSelectedDaySummary(
                            goalType = pageGoalType,
                            log = inspectedLog,
                            status = inspectedStatus,
                            coreBreakdown = inspectedBreakdown,
                            intFormat = intFormat,
                            accent = themeAccent
                        )

                        ArcCard(
                            litVariant = LitCardVariant.DEFAULT,
                            borderColor = WinterArcColors.Border,
                            cornerRadius = 24.dp,
                            contentPadding = 16.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = inspectedDate.format(dateFormatter).uppercase(Locale.US),
                                        color = WinterArcColors.TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.9.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = summary.valueText,
                                        color = WinterArcColors.TextPrimary,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = summary.statusColor.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, summary.statusColor.copy(alpha = 0.65f))
                                ) {
                                    Text(
                                        text = summary.statusLabel,
                                        color = summary.statusColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            if (summary.extraDetail.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = summary.extraDetail,
                                    color = WinterArcColors.TextSecondary,
                                    fontSize = 12.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = WinterArcColors.Border.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(12.dp))

                            InlineGoalLogAndNoteSection(
                                goalType = pageGoalType,
                                date = inspectedDate,
                                log = inspectedLog,
                                coreBreakdown = inspectedBreakdown,
                                savedNote = savedNote,
                                isSyncing = state.isHealthConnectSyncing,
                                themeAccent = themeAccent,
                                themeOnAccent = themeOnAccent,
                                includeCoreSteppers = true,
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
            }
        }

        // Directional Floating "Jump to Today" Pill
        JumpToTodayPill(
            visible = jumpVisible,
            isFuture = jumpIsFuture,
            todayDate = logicalToday,
            accent = themeAccent,
            onClick = {
                viewModel.selectDate(logicalToday)
                inspectedDate = logicalToday
                scope.launch {
                    val todayIdx = ChronoUnit.DAYS.between(WinterArcConstants.START_DATE, logicalToday).toInt()
                        .coerceIn(0, (arcDates.size - 1).coerceAtLeast(0))
                    timelineListState.animateScrollToItem((todayIdx - 3).coerceAtLeast(0))
                }
            },
            modifier = Modifier
                .align(if (jumpIsFuture) Alignment.BottomStart else Alignment.BottomEnd)
                .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
        )
    }

    // Integrated Calendar Dialog (Day / Week picking)
    if (showCalendarDialog) {
        Dialog(
            onDismissRequest = { showCalendarDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                ArcCard(
                    litVariant = LitCardVariant.DEFAULT,
                    borderColor = themeAccent.copy(alpha = 0.45f),
                    cornerRadius = 24.dp,
                    contentPadding = 16.dp
                ) {
                    CustomCalendarSheetContent(
                        selectedDate = state.selectedDate,
                        todayDate = state.todayDate,
                        allLogs = state.allDailyLogs,
                        customGoals = state.customGoals,
                        allCustomGoalLogs = state.allCustomGoalLogs,
                        accentColor = themeAccent,
                        onAccentColor = themeOnAccent,
                        onSelectDate = { date ->
                            viewModel.selectDate(date)
                            inspectedDate = date
                            showCalendarDialog = false
                        }
                    )
                }
            }
        }
    }

    // Month Picker Dialog (for Month view)
    if (showMonthPickerDialog) {
        val arcMonths = listOf(
            YearMonth.of(2026, 12),
            YearMonth.of(2027, 1),
            YearMonth.of(2027, 2),
            YearMonth.of(2027, 3)
        )
        CenteredNavyDialog(onDismiss = { showMonthPickerDialog = false }) {
            Text(
                text = "SELECT MONTH",
                color = WinterArcColors.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                arcMonths.forEach { ym ->
                    val active = YearMonth.from(state.selectedDate) == ym
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) themeAccent.copy(alpha = 0.2f) else WinterArcColors.SurfaceLowest,
                        border = BorderStroke(1.dp, if (active) themeAccent else WinterArcColors.Border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val target = ym.atDay(1).coerceIn(WinterArcConstants.START_DATE, WinterArcConstants.GOAL_DATE)
                                viewModel.selectDate(target)
                                inspectedDate = target
                                showMonthPickerDialog = false
                            }
                    ) {
                        Text(
                            text = ym.format(monthTitleFmt),
                            color = if (active) themeAccent else WinterArcColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }

    // Inline logging & notes are rendered directly on the screen (no modal edit popup needed).
}

@Composable
private fun DayHeroDetailBody(
    goalType: GoalDetailType,
    state: WinterArcUiState,
    viewModel: MainViewModel,
    themeAccent: Color,
    themeOnAccent: Color,
    intFormat: NumberFormat,
    dateFormatter: DateTimeFormatter
) {
    val log = state.selectedLog
    val examMode = log.isExamMode
    val status = state.selectedTargetStatus
    val savedNote = state.allGoalNotes.firstOrNull {
        it.date == state.selectedDate.toString() && it.goalType == goalType.noteKey
    }?.note.orEmpty()

    val summary = buildSelectedDaySummary(
        goalType = goalType,
        log = log,
        status = status,
        coreBreakdown = state.weeklyCoreBreakdown,
        intFormat = intFormat,
        accent = themeAccent
    )

    val progress = when (goalType) {
        GoalDetailType.CALORIES -> {
            val calMax = if (examMode) WinterArcConstants.EXAM_CALORIES_MAX else WinterArcConstants.NORMAL_CALORIES_MAX
            val rem = calMax - log.calories
            (rem.toFloat() / calMax.toFloat()).coerceIn(0f, 1f)
        }
        GoalDetailType.PROTEIN -> {
            val tgt = if (examMode) WinterArcConstants.EXAM_PROTEIN_MIN_GRAMS else WinterArcConstants.PROTEIN_MIN_GRAMS
            (log.proteinGrams.toFloat() / tgt.toFloat()).coerceIn(0f, 1f)
        }
        GoalDetailType.STEPS -> {
            val tgt = if (examMode) WinterArcConstants.EXAM_STEPS_TARGET else WinterArcConstants.STEPS_TARGET
            (log.steps.toFloat() / tgt.toFloat()).coerceIn(0f, 1f)
        }
        GoalDetailType.SLEEP -> {
            val tgt = if (examMode) WinterArcConstants.EXAM_SLEEP_MIN_HOURS else WinterArcConstants.NORMAL_SLEEP_MIN_HOURS
            (log.sleepHours / tgt).toFloat().coerceIn(0f, 1f)
        }
        GoalDetailType.CORE -> (state.weeklyAbsCount.toFloat() / WinterArcConstants.WEEKLY_ABS_TARGET.toFloat()).coerceIn(0f, 1f)
        GoalDetailType.WORKOUTS -> if (log.syncedWorkoutCount > 0) 1f else 0f
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 72.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ArcCard(
                litVariant = if (summary.statusLabel == "Hit" || summary.statusLabel == "Logged") {
                    if (examMode) LitCardVariant.EXAM_COMPLETE else LitCardVariant.COMPLETE
                } else LitCardVariant.DEFAULT,
                borderColor = summary.statusColor.copy(alpha = 0.55f),
                cornerRadius = 24.dp,
                contentPadding = 20.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.selectedDate.format(dateFormatter).uppercase(Locale.US),
                            color = WinterArcColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = summary.statusColor.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, summary.statusColor.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = summary.statusLabel,
                                color = summary.statusColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    CircularIconGauge(
                        progress = progress,
                        icon = goalType.icon,
                        iconTint = summary.statusColor,
                        ringColor = summary.statusColor,
                        size = 118.dp,
                        strokeWidth = 11.dp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = summary.valueText,
                        color = WinterArcColors.TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        textAlign = TextAlign.Center
                    )

                    if (summary.extraDetail.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = summary.extraDetail,
                            color = WinterArcColors.TextSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        if (goalType == GoalDetailType.CORE) {
            item {
                val b = state.weeklyCoreBreakdown
                ArcCard(
                    litVariant = LitCardVariant.DEFAULT,
                    borderColor = WinterArcColors.Border,
                    cornerRadius = 24.dp,
                    contentPadding = 16.dp
                ) {
                    Text(
                        text = "WEEKLY CORE EXERCISES",
                        color = WinterArcColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CoreDetailStepperRow(
                        label = "Decline Crunches",
                        count = b.declineCount,
                        accent = themeAccent,
                        onAccent = themeOnAccent,
                        onDecrement = { viewModel.decrementCoreExercise(CoreExerciseType.DECLINE_CRUNCHES) },
                        onIncrement = { viewModel.incrementCoreExercise(CoreExerciseType.DECLINE_CRUNCHES) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CoreDetailStepperRow(
                        label = "Cable Crunches",
                        count = b.cableCount,
                        accent = themeAccent,
                        onAccent = themeOnAccent,
                        onDecrement = { viewModel.decrementCoreExercise(CoreExerciseType.CABLE_CRUNCHES) },
                        onIncrement = { viewModel.incrementCoreExercise(CoreExerciseType.CABLE_CRUNCHES) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CoreDetailStepperRow(
                        label = "Hanging Leg Raises",
                        count = b.legRaiseCount,
                        accent = themeAccent,
                        onAccent = themeOnAccent,
                        onDecrement = { viewModel.decrementCoreExercise(CoreExerciseType.HANGING_LEG_RAISES) },
                        onIncrement = { viewModel.incrementCoreExercise(CoreExerciseType.HANGING_LEG_RAISES) }
                    )
                }
            }
        }

        item {
            ArcCard(
                litVariant = LitCardVariant.DEFAULT,
                borderColor = WinterArcColors.Border,
                cornerRadius = 24.dp,
                contentPadding = 16.dp
            ) {
                InlineGoalLogAndNoteSection(
                    goalType = goalType,
                    date = state.selectedDate,
                    log = log,
                    coreBreakdown = state.weeklyCoreBreakdown,
                    savedNote = savedNote,
                    isSyncing = state.isHealthConnectSyncing,
                    themeAccent = themeAccent,
                    themeOnAccent = themeOnAccent,
                    includeCoreSteppers = false,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun CoreDetailStepperRow(
    label: String,
    count: Int,
    accent: Color,
    onAccent: Color,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = WinterArcColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = WinterArcColors.SurfaceContainerHigh,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, WinterArcColors.Border),
                modifier = Modifier
                    .size(34.dp)
                    .tactilePress(onDecrement)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease $label", tint = WinterArcColors.TextPrimary, modifier = Modifier.size(16.dp))
                }
            }
            Text(
                text = count.toString(),
                color = WinterArcColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                style = TextStyle(fontFeatureSettings = "tnum"),
                modifier = Modifier.width(22.dp),
                textAlign = TextAlign.Center
            )
            Surface(
                color = accent,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .size(34.dp)
                    .tactilePress(onIncrement)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, contentDescription = "Increase $label", tint = onAccent, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ScrollableGoalTimelineChart(
    points: List<GoalChartPoint>,
    listState: androidx.compose.foundation.lazy.LazyListState,
    inspectedDate: LocalDate,
    targetLineValue: Double,
    accentColor: Color,
    isMonthView: Boolean,
    onInspectDate: (LocalDate) -> Unit
) {
    if (points.isEmpty()) return
    val chartHeight = 164.dp
    val maxVal = max(
        targetLineValue * 1.25,
        (points.maxOfOrNull { it.value } ?: 1.0) * 1.15
    ).coerceAtLeast(1.0)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(chartHeight + 28.dp)
    ) {
        val monthDays = remember(inspectedDate) { YearMonth.from(inspectedDate).lengthOfMonth() }
        val spacing = if (isMonthView) 1.dp else 2.dp
        val itemWidth = if (isMonthView) {
            ((maxWidth - spacing * (monthDays - 1)) / monthDays.toFloat()).coerceAtLeast(10.dp)
        } else {
            ((maxWidth - spacing * 6) / 7f).coerceAtLeast(32.dp)
        }
        val barWidth = if (isMonthView) {
            (itemWidth * 0.68f).coerceAtLeast(6.dp)
        } else {
            (itemWidth * 0.56f).coerceAtLeast(16.dp)
        }

        // Horizontal Gridlines + Dashed Target Line behind the scrollable bars
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight)
                .drawBehind {
                    val gridColor = Color(0xFF243558).copy(alpha = 0.55f)
                    for (i in 1..3) {
                        val y = size.height * (i / 4f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    val targetY = size.height - ((targetLineValue / maxVal).toFloat().coerceIn(0f, 1f) * size.height)
                    drawLine(
                        color = accentColor.copy(alpha = 0.75f),
                        start = Offset(0f, targetY),
                        end = Offset(size.width, targetY),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                }
        )

        LazyRow(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            itemsIndexed(points, key = { _, pt -> pt.date.toString() }) { _, pt ->
                val isSelected = pt.date == inspectedDate
                val ratio = (pt.value / maxVal).toFloat().coerceIn(0f, 1f)
                val barHeightDp = (chartHeight * ratio).coerceAtLeast(if (pt.value > 0.0) 6.dp else 2.dp)
                val showMonthDayLabel = !isMonthView || isSelected || pt.date.dayOfMonth == 1 || pt.date.dayOfMonth % 5 == 0

                Column(
                    modifier = Modifier
                        .width(itemWidth)
                        .height(chartHeight + 28.dp)
                        .clickable { onInspectDate(pt.date) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(chartHeight),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .width(barWidth)
                                .height(barHeightDp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(pt.barColor.copy(alpha = if (isSelected) 1f else 0.72f))
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            1.5.dp,
                                            Color.White,
                                            RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isMonthView) {
                            if (showMonthDayLabel) pt.dayNumLabel else ""
                        } else {
                            pt.dayAbbr
                        },
                        color = if (isSelected) accentColor else WinterArcColors.TextMuted,
                        fontSize = if (isMonthView) 8.sp else 9.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    ArcCard(
        litVariant = LitCardVariant.DEFAULT,
        borderColor = WinterArcColors.Border,
        cornerRadius = 18.dp,
        contentPadding = 12.dp,
        modifier = modifier
    ) {
        Text(
            text = label,
            color = WinterArcColors.TextSecondary,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            color = accent,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}

private fun defaultTargetForGoal(goalType: GoalDetailType, examMode: Boolean): Double {
    return when (goalType) {
        GoalDetailType.CALORIES -> if (examMode) WinterArcConstants.EXAM_CALORIES_MAX.toDouble() else WinterArcConstants.NORMAL_CALORIES_MAX.toDouble()
        GoalDetailType.PROTEIN -> if (examMode) WinterArcConstants.EXAM_PROTEIN_MIN_GRAMS.toDouble() else WinterArcConstants.PROTEIN_MIN_GRAMS.toDouble()
        GoalDetailType.STEPS -> if (examMode) WinterArcConstants.EXAM_STEPS_TARGET.toDouble() else WinterArcConstants.STEPS_TARGET.toDouble()
        GoalDetailType.SLEEP -> if (examMode) WinterArcConstants.EXAM_SLEEP_MIN_HOURS else WinterArcConstants.NORMAL_SLEEP_MIN_HOURS
        GoalDetailType.CORE -> WinterArcConstants.WEEKLY_ABS_TARGET.toDouble()
        GoalDetailType.WORKOUTS -> 45.0
    }
}

private fun buildAllArcPoints(
    goalType: GoalDetailType,
    allLogs: List<DailyLogEntity>,
    fallbackExamMode: Boolean,
    accent: Color
): List<GoalChartPoint> {
    val logMap = allLogs.associateBy { it.date }
    val dayAbbrFmt = DateTimeFormatter.ofPattern("EEE", Locale.US)
    val dates = generateSequence(WinterArcConstants.START_DATE) {
        if (it.isBefore(WinterArcConstants.GOAL_DATE)) it.plusDays(1) else null
    }.toList()

    return dates.map { d ->
        val dayLog = logMap[d.toString()]
        val exam = dayLog?.isExamMode ?: fallbackExamMode
        val status = dayLog?.let { BodyMetricsCalculator.evaluateDailyTargets(it, exam) }
        val abbr = d.format(dayAbbrFmt).take(2)
        val numLbl = d.dayOfMonth.toString()

        when (goalType) {
            GoalDetailType.CALORIES -> {
                val cal = (dayLog?.calories ?: 0).toDouble()
                val tgt = if (exam) WinterArcConstants.EXAM_CALORIES_MAX.toDouble() else WinterArcConstants.NORMAL_CALORIES_MAX.toDouble()
                val hit = status?.caloriesHit == true
                val color = when {
                    cal == 0.0 -> Color(0xFF1E2E4E)
                    cal <= tgt -> Color(0xFF22C55E)
                    else -> Color(0xFFF87171)
                }
                GoalChartPoint(d, cal, tgt, hit, color, abbr, numLbl)
            }
            GoalDetailType.PROTEIN -> {
                val pro = dayLog?.proteinGrams ?: 0.0
                val tgt = if (exam) WinterArcConstants.EXAM_PROTEIN_MIN_GRAMS.toDouble() else WinterArcConstants.PROTEIN_MIN_GRAMS.toDouble()
                val redCut = if (exam) 40.0 else 60.0
                val orangeCut = if (exam) 50.0 else 70.0
                val yellowCut = if (exam) 60.0 else 80.0
                val color = when {
                    pro == 0.0 -> Color(0xFF1E2E4E)
                    pro < redCut -> Color(0xFFF87171)
                    pro < orangeCut -> Color(0xFFFB923C)
                    pro < yellowCut -> Color(0xFFEAB308)
                    else -> Color(0xFF22C55E)
                }
                GoalChartPoint(d, pro, tgt, status?.proteinHit == true, color, abbr, numLbl)
            }
            GoalDetailType.STEPS -> {
                val steps = (dayLog?.steps ?: 0).toDouble()
                val tgt = if (exam) WinterArcConstants.EXAM_STEPS_TARGET.toDouble() else WinterArcConstants.STEPS_TARGET.toDouble()
                val hit = status?.stepsHit == true
                val color = when {
                    steps == 0.0 -> Color(0xFF1E2E4E)
                    hit -> Color(0xFF22C55E)
                    else -> accent
                }
                GoalChartPoint(d, steps, tgt, hit, color, abbr, numLbl)
            }
            GoalDetailType.SLEEP -> {
                val hrs = dayLog?.sleepHours ?: 0.0
                val tgt = if (exam) WinterArcConstants.EXAM_SLEEP_MIN_HOURS else WinterArcConstants.NORMAL_SLEEP_MIN_HOURS
                val hit = status?.sleepHit == true
                val color = when {
                    hrs == 0.0 -> Color(0xFF1E2E4E)
                    hit -> Color(0xFF22C55E)
                    else -> accent
                }
                GoalChartPoint(d, hrs, tgt, hit, color, abbr, numLbl)
            }
            GoalDetailType.CORE -> {
                val count = ((dayLog?.declineCrunchesCount ?: 0) +
                    (dayLog?.cableCrunchesCount ?: 0) +
                    (dayLog?.hangingLegRaisesCount ?: 0)).toDouble()
                val hit = count >= 1.0
                val color = if (hit) Color(0xFF22C55E) else Color(0xFF1E2E4E)
                GoalChartPoint(d, count, 1.0, hit, color, abbr, numLbl)
            }
            GoalDetailType.WORKOUTS -> {
                val mins = (dayLog?.syncedWorkoutMinutes ?: 0).toDouble()
                val hit = (dayLog?.syncedWorkoutCount ?: 0) > 0
                val color = if (hit) Color(0xFF22C55E) else Color(0xFF1E2E4E)
                GoalChartPoint(d, mins, 45.0, hit, color, abbr, numLbl)
            }
        }
    }
}

private fun formatGoalMetricValue(
    goalType: GoalDetailType,
    value: Double,
    intFormat: NumberFormat
): String {
    return when (goalType) {
        GoalDetailType.CALORIES -> "${intFormat.format(value.toInt())} kcal"
        GoalDetailType.PROTEIN -> "${formatProtein(value)}g"
        GoalDetailType.STEPS -> intFormat.format(value.toInt())
        GoalDetailType.SLEEP -> "${String.format(Locale.US, "%.1f", value)}h"
        GoalDetailType.CORE -> if (value % 1.0 == 0.0) "${value.toInt()} sess" else "${String.format(Locale.US, "%.1f", value)}"
        GoalDetailType.WORKOUTS -> "${value.toInt()}m"
    }
}

private data class SelectedDaySummaryData(
    val valueText: String,
    val statusLabel: String,
    val statusColor: Color,
    val extraDetail: String
)

private fun buildSelectedDaySummary(
    goalType: GoalDetailType,
    log: DailyLogEntity,
    status: com.winterarc101.app.domain.DailyTargetStatus,
    coreBreakdown: com.winterarc101.app.domain.WeeklyCoreBreakdown,
    intFormat: NumberFormat,
    accent: Color
): SelectedDaySummaryData {
    val exam = log.isExamMode
    return when (goalType) {
        GoalDetailType.CALORIES -> {
            val maxCal = if (exam) WinterArcConstants.EXAM_CALORIES_MAX else WinterArcConstants.NORMAL_CALORIES_MAX
            val label = when {
                log.calories == 0 -> "Pending"
                status.caloriesHit -> "Hit"
                else -> "Over"
            }
            val color = when {
                log.calories == 0 -> WinterArcColors.TextMuted
                status.caloriesHit -> Color(0xFF22C55E)
                else -> Color(0xFFF87171)
            }
            SelectedDaySummaryData(
                valueText = "${intFormat.format(log.calories)} / ${intFormat.format(maxCal)} kcal",
                statusLabel = label,
                statusColor = color,
                extraDetail = if (log.calories > 0) {
                    val rem = maxCal - log.calories
                    if (rem >= 0) "${intFormat.format(rem)} kcal remaining" else "${intFormat.format(-rem)} kcal over budget"
                } else ""
            )
        }
        GoalDetailType.PROTEIN -> {
            val tgt = if (exam) WinterArcConstants.EXAM_PROTEIN_MIN_GRAMS else WinterArcConstants.PROTEIN_MIN_GRAMS
            val redCut = if (exam) 40.0 else 60.0
            val orangeCut = if (exam) 50.0 else 70.0
            val yellowCut = if (exam) 60.0 else 80.0
            val (label, color) = when {
                log.proteinGrams >= yellowCut -> "Hit" to Color(0xFF22C55E)
                log.proteinGrams >= orangeCut -> "Close" to Color(0xFFEAB308)
                log.proteinGrams >= redCut -> "Fair" to Color(0xFFFB923C)
                else -> "Low" to Color(0xFFF87171)
            }
            SelectedDaySummaryData(
                valueText = "${formatProtein(log.proteinGrams)}g / ${tgt}g",
                statusLabel = label,
                statusColor = color,
                extraDetail = if (exam) "Exam Mode target (60g+)" else "Normal target (80g+ floor)"
            )
        }
        GoalDetailType.STEPS -> {
            val tgt = if (exam) WinterArcConstants.EXAM_STEPS_TARGET else WinterArcConstants.STEPS_TARGET
            SelectedDaySummaryData(
                valueText = "${intFormat.format(log.steps)} / ${intFormat.format(tgt)}",
                statusLabel = if (status.stepsHit) "Hit" else if (log.steps > 0) "In Progress" else "Pending",
                statusColor = if (status.stepsHit) Color(0xFF22C55E) else accent,
                extraDetail = if (exam) "Exam Mode target (8,000 steps)" else "Synced from Health Connect (4 AM–4 AM)"
            )
        }
        GoalDetailType.SLEEP -> {
            val tgt = if (exam) WinterArcConstants.EXAM_SLEEP_MIN_HOURS else WinterArcConstants.NORMAL_SLEEP_MIN_HOURS
            val bedWake = if (log.bedtime.isNotBlank() && log.wakeTime.isNotBlank()) {
                "Sleep window: ${log.bedtime} → ${log.wakeTime}"
            } else ""
            SelectedDaySummaryData(
                valueText = "${String.format(Locale.US, "%.1f", log.sleepHours)}h / ${String.format(Locale.US, "%.1f", tgt)}h",
                statusLabel = if (status.sleepHit) "Hit" else if (log.sleepHours > 0.0) "Short" else "Pending",
                statusColor = if (status.sleepHit) Color(0xFF22C55E) else accent,
                extraDetail = bedWake
            )
        }
        GoalDetailType.CORE -> {
            val hit = coreBreakdown.total >= WinterArcConstants.WEEKLY_ABS_TARGET
            SelectedDaySummaryData(
                valueText = "${coreBreakdown.total} / ${WinterArcConstants.WEEKLY_ABS_TARGET} this week",
                statusLabel = if (hit) "Hit" else "In Progress",
                statusColor = if (hit) Color(0xFF22C55E) else accent,
                extraDetail = "Decline: ${coreBreakdown.declineCount} • Cable: ${coreBreakdown.cableCount} • Leg Raises: ${coreBreakdown.legRaiseCount}"
            )
        }
        GoalDetailType.WORKOUTS -> {
            val hit = log.syncedWorkoutCount > 0
            SelectedDaySummaryData(
                valueText = if (hit) "${log.syncedWorkoutMinutes}m (${log.syncedWorkoutCount} sess)" else "0m",
                statusLabel = if (hit) "Logged" else "Rest / Pending",
                statusColor = if (hit) Color(0xFF22C55E) else WinterArcColors.TextMuted,
                extraDetail = log.syncedWorkoutsSummary
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InlineGoalLogAndNoteSection(
    goalType: GoalDetailType,
    date: LocalDate,
    log: DailyLogEntity,
    coreBreakdown: com.winterarc101.app.domain.WeeklyCoreBreakdown,
    savedNote: String,
    isSyncing: Boolean,
    themeAccent: Color,
    themeOnAccent: Color,
    includeCoreSteppers: Boolean,
    viewModel: MainViewModel
) {
    val dateKey = date.toString()

    // Inline Goal Value Logging
    when (goalType) {
        GoalDetailType.CALORIES -> {
            var calInput by remember(dateKey, log.calories) {
                mutableStateOf(if (log.calories > 0) log.calories.toString() else "")
            }
            Text(
                text = "LOG CALORIES (KCAL)",
                color = WinterArcColors.TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = calInput,
                    onValueChange = { raw -> calInput = raw.filter { it.isDigit() }.take(5) },
                    placeholder = { Text("e.g. 1580", color = WinterArcColors.TextMuted, fontSize = 13.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        calInput.toIntOrNull()?.let { viewModel.updateCaloriesForDate(date, it) }
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeAccent,
                        unfocusedBorderColor = WinterArcColors.Border,
                        focusedTextColor = WinterArcColors.TextPrimary,
                        unfocusedTextColor = WinterArcColors.TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = themeAccent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable {
                            calInput.toIntOrNull()?.let { viewModel.updateCaloriesForDate(date, it) }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Save calories",
                            tint = themeOnAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        GoalDetailType.PROTEIN -> {
            var proInput by remember(dateKey, log.proteinGrams) {
                mutableStateOf(if (log.proteinGrams > 0.0) formatProtein(log.proteinGrams) else "")
            }
            Text(
                text = "LOG PROTEIN (G)",
                color = WinterArcColors.TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = proInput,
                    onValueChange = { raw ->
                        val filtered = raw.filter { it.isDigit() || it == '.' }
                        val parts = filtered.split('.')
                        proInput = if (parts.size <= 2) {
                            if (parts.size == 2) "${parts[0]}.${parts[1].take(1)}" else filtered
                        } else proInput
                    },
                    placeholder = { Text("e.g. 85.5", color = WinterArcColors.TextMuted, fontSize = 13.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        proInput.toDoubleOrNull()?.let { viewModel.updateProteinForDate(date, it) }
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeAccent,
                        unfocusedBorderColor = WinterArcColors.Border,
                        focusedTextColor = WinterArcColors.TextPrimary,
                        unfocusedTextColor = WinterArcColors.TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = themeAccent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable {
                            proInput.toDoubleOrNull()?.let { viewModel.updateProteinForDate(date, it) }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Save protein",
                            tint = themeOnAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        GoalDetailType.SLEEP -> {
            var bedtime by remember(dateKey, log.bedtime) { mutableStateOf(log.bedtime.ifBlank { "23:30" }) }
            var wakeTime by remember(dateKey, log.wakeTime) { mutableStateOf(log.wakeTime.ifBlank { "07:00" }) }
            var pickingBedtime by remember { mutableStateOf(false) }
            var pickingWakeTime by remember { mutableStateOf(false) }

            Text(
                text = "LOG SLEEP WINDOW",
                color = WinterArcColors.TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = WinterArcColors.SurfaceLowest,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, WinterArcColors.Border),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { pickingBedtime = true }
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text("BEDTIME", color = WinterArcColors.TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(bedtime, color = WinterArcColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    color = WinterArcColors.SurfaceLowest,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, WinterArcColors.Border),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { pickingWakeTime = true }
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text("WAKE TIME", color = WinterArcColors.TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(wakeTime, color = WinterArcColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (pickingBedtime || pickingWakeTime) {
                val isBed = pickingBedtime
                val currentStr = if (isBed) bedtime else wakeTime
                val parts = currentStr.split(":")
                val initH = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: if (isBed) 23 else 7
                val initM = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: if (isBed) 30 else 0
                val pickerState = rememberTimePickerState(
                    initialHour = initH,
                    initialMinute = initM,
                    is24Hour = false
                )

                AlertDialog(
                    onDismissRequest = {
                        pickingBedtime = false
                        pickingWakeTime = false
                    },
                    containerColor = Color(0xFF0B1528),
                    title = {
                        Text(
                            text = if (isBed) "SELECT BEDTIME" else "SELECT WAKE TIME",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp
                        )
                    },
                    text = {
                        TimePicker(
                            state = pickerState,
                            colors = TimePickerDefaults.colors(
                                clockDialColor = Color(0xFF101D36),
                                clockDialSelectedContentColor = Color.Black,
                                clockDialUnselectedContentColor = Color.White,
                                selectorColor = Color(0xFF5BA4FF),
                                containerColor = Color(0xFF0B1528),
                                periodSelectorBorderColor = Color(0xFF2B426E),
                                periodSelectorSelectedContainerColor = Color(0xFF5BA4FF),
                                periodSelectorUnselectedContainerColor = Color(0xFF13203B),
                                periodSelectorSelectedContentColor = Color.Black,
                                periodSelectorUnselectedContentColor = Color.White,
                                timeSelectorSelectedContainerColor = Color(0xFF5BA4FF),
                                timeSelectorUnselectedContainerColor = Color(0xFF13203B),
                                timeSelectorSelectedContentColor = Color.Black,
                                timeSelectorUnselectedContentColor = Color.White
                            )
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val formatted24 = String.format(Locale.US, "%02d:%02d", pickerState.hour, pickerState.minute)
                                val newBed = if (isBed) formatted24 else bedtime
                                val newWake = if (!isBed) formatted24 else wakeTime
                                bedtime = newBed
                                wakeTime = newWake
                                val computedHrs = BodyMetricsCalculator.calculateOvernightSleepHours(newBed, newWake) ?: log.sleepHours
                                viewModel.updateSleepForDate(date, computedHrs, newBed, newWake)
                                pickingBedtime = false
                                pickingWakeTime = false
                            }
                        ) {
                            Text("SAVE", color = Color(0xFF5BA4FF), fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                pickingBedtime = false
                                pickingWakeTime = false
                            }
                        ) {
                            Text("CANCEL", color = Color(0xFF94A3B8))
                        }
                    }
                )
            }
        }

        GoalDetailType.CORE -> {
            if (includeCoreSteppers) {
                Text(
                    text = "WEEKLY CORE EXERCISES",
                    color = WinterArcColors.TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.9.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                CoreDetailStepperRow(
                    label = "Decline Crunches",
                    count = coreBreakdown.declineCount,
                    accent = themeAccent,
                    onAccent = themeOnAccent,
                    onDecrement = { viewModel.decrementCoreExerciseForDate(date, CoreExerciseType.DECLINE_CRUNCHES) },
                    onIncrement = { viewModel.incrementCoreExerciseForDate(date, CoreExerciseType.DECLINE_CRUNCHES) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                CoreDetailStepperRow(
                    label = "Cable Crunches",
                    count = coreBreakdown.cableCount,
                    accent = themeAccent,
                    onAccent = themeOnAccent,
                    onDecrement = { viewModel.decrementCoreExerciseForDate(date, CoreExerciseType.CABLE_CRUNCHES) },
                    onIncrement = { viewModel.incrementCoreExerciseForDate(date, CoreExerciseType.CABLE_CRUNCHES) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                CoreDetailStepperRow(
                    label = "Hanging Leg Raises",
                    count = coreBreakdown.legRaiseCount,
                    accent = themeAccent,
                    onAccent = themeOnAccent,
                    onDecrement = { viewModel.decrementCoreExerciseForDate(date, CoreExerciseType.HANGING_LEG_RAISES) },
                    onIncrement = { viewModel.incrementCoreExerciseForDate(date, CoreExerciseType.HANGING_LEG_RAISES) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        GoalDetailType.STEPS, GoalDetailType.WORKOUTS -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SYNCED FROM HEALTH CONNECT",
                    color = WinterArcColors.TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                IconButton(
                    onClick = { viewModel.syncHealthConnect(force = true, showFeedback = true) },
                    enabled = !isSyncing,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Sync Health Connect",
                        tint = themeAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    // Inline Note Field (Auto-save / Checkmark)
    var noteInput by remember(dateKey, goalType, savedNote) { mutableStateOf(savedNote) }
    Text(
        text = "NOTE",
        color = WinterArcColors.TextSecondary,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.9.sp
    )
    Spacer(modifier = Modifier.height(6.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = noteInput,
            onValueChange = { noteInput = it },
            placeholder = { Text("Add a note for this day...", color = WinterArcColors.TextMuted, fontSize = 13.sp) },
            maxLines = 3,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = {
                viewModel.saveGoalNoteForDate(date, goalType.noteKey, noteInput)
            }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = themeAccent,
                unfocusedBorderColor = WinterArcColors.Border,
                focusedTextColor = WinterArcColors.TextPrimary,
                unfocusedTextColor = WinterArcColors.TextPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
        )
        Surface(
            color = if (noteInput != savedNote) themeAccent else WinterArcColors.SurfaceContainerHigh,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, if (noteInput != savedNote) themeAccent else WinterArcColors.Border),
            modifier = Modifier
                .size(48.dp)
                .clickable {
                    viewModel.saveGoalNoteForDate(date, goalType.noteKey, noteInput)
                }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Save note",
                    tint = if (noteInput != savedNote) themeOnAccent else WinterArcColors.TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
