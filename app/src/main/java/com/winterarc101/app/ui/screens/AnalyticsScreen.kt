package com.winterarc101.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winterarc101.app.data.local.entity.DailyLogEntity
import com.winterarc101.app.data.local.entity.MeasurementEntity
import com.winterarc101.app.data.model.WinterArcConstants
import com.winterarc101.app.domain.BodyMetrics
import com.winterarc101.app.domain.BodyMetricsCalculator
import com.winterarc101.app.domain.RollingPoint
import com.winterarc101.app.ui.MainViewModel
import com.winterarc101.app.ui.WinterArcUiState
import com.winterarc101.app.ui.components.ArcCard
import com.winterarc101.app.ui.components.LitCardVariant
import com.winterarc101.app.ui.components.StaggeredEntrance
import com.winterarc101.app.ui.theme.WinterArcColors
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.abs

private enum class ProgressTimeframe(val label: String) {
    WEEK("Week"),
    MONTH("Month")
}

internal data class ChartTooltipData(
    val dateText: String,
    val valueText: String,
    val contextText: String,
    val accentColor: Color
)

@Composable
internal fun ChartTooltipCard(
    tooltip: ChartTooltipData?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(tooltip) {
        if (tooltip != null) {
            delay(4000)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = tooltip != null,
        enter = fadeIn() + scaleIn(initialScale = 0.92f),
        exit = fadeOut() + scaleOut(targetScale = 0.92f),
        modifier = modifier
    ) {
        tooltip?.let { t ->
            Surface(
                color = Color(0xFF101D36),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, t.accentColor.copy(alpha = 0.65f)),
                shadowElevation = 8.dp,
                modifier = Modifier.clickable { onDismiss() }
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = t.dateText,
                        color = WinterArcColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = t.valueText,
                        color = WinterArcColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                    if (t.contextText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = t.contextText,
                            color = t.accentColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsScreen(
    state: WinterArcUiState,
    viewModel: MainViewModel,
    contentPadding: PaddingValues
) {
    var timeframe by remember { mutableStateOf(ProgressTimeframe.WEEK) }
    var anchorDate by remember(state.todayDate) { mutableStateOf(state.todayDate) }

    val examMode = state.settings.examModeEnabled
    val themeAccent = if (examMode) Color(0xFFF87171) else WinterArcColors.Primary
    val themeOnAccent = if (examMode) Color(0xFF3B0606) else WinterArcColors.OnPrimary
    val intFormat = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val shortDateFmt = remember { DateTimeFormatter.ofPattern("M/d", Locale.US) }
    val rangeDateFmt = remember { DateTimeFormatter.ofPattern("MMM d", Locale.US) }
    val monthTitleFmt = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US) }
    val fullDateFmt = remember { DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US) }

    val (windowStart, windowEnd) = remember(timeframe, anchorDate) {
        if (timeframe == ProgressTimeframe.WEEK) {
            val ws = anchorDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            ws to ws.plusDays(6)
        } else {
            val ym = YearMonth.from(anchorDate)
            ym.atDay(1) to ym.atEndOfMonth()
        }
    }

    val rangeLabel = remember(timeframe, windowStart, windowEnd) {
        if (timeframe == ProgressTimeframe.WEEK) {
            "${windowStart.format(rangeDateFmt).uppercase(Locale.US)} – ${windowEnd.format(rangeDateFmt).uppercase(Locale.US)}"
        } else {
            YearMonth.from(windowStart).format(monthTitleFmt).uppercase(Locale.US)
        }
    }

    val windowDates = remember(windowStart, windowEnd) {
        generateSequence(windowStart) { d ->
            if (d.isBefore(windowEnd)) d.plusDays(1) else null
        }.toList()
    }

    val logMap = remember(state.allDailyLogs) { state.allDailyLogs.associateBy { it.date } }

    val allRollingWeights = remember(state.allMeasurements) {
        BodyMetricsCalculator.compute7DayRollingWeight(state.allMeasurements)
    }
    val visibleWeights = remember(allRollingWeights, windowStart, windowEnd, timeframe) {
        val inWindow = allRollingWeights.filter { !it.date.isBefore(windowStart) && !it.date.isAfter(windowEnd) }
        if (inWindow.isNotEmpty()) inWindow else allRollingWeights.filter { !it.date.isAfter(windowEnd) }.takeLast(if (timeframe == ProgressTimeframe.WEEK) 7 else 15)
    }

    val calTarget = (if (examMode) WinterArcConstants.EXAM_CALORIES_MAX else WinterArcConstants.NORMAL_CALORIES_MAX).toFloat()
    val sleepTarget = (if (examMode) WinterArcConstants.EXAM_SLEEP_MIN_HOURS else WinterArcConstants.NORMAL_SLEEP_MIN_HOURS).toFloat()
    val stepsTarget = (if (examMode) WinterArcConstants.EXAM_STEPS_TARGET else WinterArcConstants.STEPS_TARGET).toFloat()

    val calEntries = remember(windowDates, logMap, examMode) {
        windowDates.map { d ->
            val log = logMap[d.toString()]
            val v = (log?.calories ?: 0).toFloat()
            val ex = log?.isExamMode ?: examMode
            val tgt = (if (ex) WinterArcConstants.EXAM_CALORIES_MAX else WinterArcConstants.NORMAL_CALORIES_MAX).toFloat()
            val color = when {
                v == 0f -> Color(0xFF1E2E4E)
                v <= tgt -> Color(0xFF22C55E)
                else -> Color(0xFFF87171)
            }
            val ctx = when {
                v == 0f -> "No log"
                v <= tgt -> "${intFormat.format((tgt - v).toInt())} left · Hit Target"
                else -> "${intFormat.format((v - tgt).toInt())} over"
            }
            ProgressBarPoint(d, v, color, "${intFormat.format(v.toInt())} kcal", ctx)
        }
    }

    val sleepEntries = remember(windowDates, logMap, examMode) {
        windowDates.mapIndexed { idx, d ->
            val log = logMap[d.toString()]
            val v = (log?.sleepHours ?: 0.0).toFloat()
            val ex = log?.isExamMode ?: examMode
            val tgt = (if (ex) WinterArcConstants.EXAM_SLEEP_MIN_HOURS else WinterArcConstants.NORMAL_SLEEP_MIN_HOURS).toFloat()
            val color = when {
                v == 0f -> Color(0xFF1E2E4E)
                v >= tgt -> Color(0xFF22C55E)
                else -> WinterArcColors.Primary
            }
            val prev = (0 until idx).reversed().firstNotNullOfOrNull { i ->
                logMap[windowDates[i].toString()]?.sleepHours?.takeIf { it > 0.0 }
            }
            val deltaStr = if (v > 0f && prev != null) {
                val diff = v - prev
                val sign = if (diff >= 0) "+" else ""
                "$sign${String.format(Locale.US, "%.1f", diff)} hrs · "
            } else ""
            val ctx = if (v == 0f) "No log" else "$deltaStr${if (v >= tgt) "Hit Target" else "Below target"}"
            ProgressBarPoint(d, v, color, "${String.format(Locale.US, "%.1f", v)} hrs", ctx)
        }
    }

    val stepsEntries = remember(windowDates, logMap, examMode) {
        windowDates.mapIndexed { idx, d ->
            val log = logMap[d.toString()]
            val v = (log?.steps ?: 0).toFloat()
            val ex = log?.isExamMode ?: examMode
            val tgt = (if (ex) WinterArcConstants.EXAM_STEPS_TARGET else WinterArcConstants.STEPS_TARGET).toFloat()
            val color = when {
                v == 0f -> Color(0xFF1E2E4E)
                v >= tgt -> Color(0xFF22C55E)
                else -> WinterArcColors.Primary
            }
            val prev = (0 until idx).reversed().firstNotNullOfOrNull { i ->
                logMap[windowDates[i].toString()]?.steps?.takeIf { it > 0 }
            }
            val deltaStr = if (v > 0f && prev != null) {
                val diff = v.toInt() - prev
                val sign = if (diff >= 0) "+" else ""
                "$sign${intFormat.format(diff)} steps · "
            } else ""
            val ctx = if (v == 0f) "No log" else "$deltaStr${if (v >= tgt) "Hit Target" else "In progress"}"
            ProgressBarPoint(d, v, color, "${intFormat.format(v.toInt())} steps", ctx)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WinterArcColors.AppBackgroundBrush),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Week / Month Segmented Toggle + Paging Bar
        item {
            StaggeredEntrance(index = 0) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PROGRESS & ANALYTICS",
                                color = themeAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp
                            )
                            Text(
                                text = "Trends",
                                color = WinterArcColors.TextPrimary,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            color = WinterArcColors.SurfaceContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, WinterArcColors.Border)
                        ) {
                            Row(
                                modifier = Modifier.padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                ProgressTimeframe.entries.forEach { tf ->
                                    val active = tf == timeframe
                                    Surface(
                                        color = if (active) themeAccent else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { timeframe = tf }
                                    ) {
                                        Text(
                                            text = tf.label,
                                            color = if (active) themeOnAccent else WinterArcColors.TextSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // < [Date Range / Month Year] > Paging Bar
                    ArcCard(
                        litVariant = LitCardVariant.DEFAULT,
                        cornerRadius = 16.dp,
                        contentPadding = 0.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    anchorDate = if (timeframe == ProgressTimeframe.WEEK) {
                                        anchorDate.minusDays(7)
                                    } else {
                                        anchorDate.minusMonths(1)
                                    }
                                },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous",
                                    tint = WinterArcColors.TextSecondary
                                )
                            }
                            Text(
                                text = rangeLabel,
                                color = WinterArcColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                            IconButton(
                                onClick = {
                                    anchorDate = if (timeframe == ProgressTimeframe.WEEK) {
                                        anchorDate.plusDays(7)
                                    } else {
                                        anchorDate.plusMonths(1)
                                    }
                                },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next",
                                    tint = WinterArcColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 1. Consistency Heatmap (at the very top)
        item {
            ConsistencyHeatmapCard(logs = state.allDailyLogs)
        }

        // 2. Weight Trend (bound to timeframe + interactive tap tooltips)
        item {
            val latestWeight = state.latestMeasurement?.weightKg ?: WinterArcConstants.BASELINE_WEIGHT_KG
            var weightTooltip by remember(timeframe, windowStart) { mutableStateOf<ChartTooltipData?>(null) }

            ArcCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Weight Trend", color = WinterArcColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text("7-day rolling avg vs. raw weigh-ins", color = WinterArcColors.TextMuted, fontSize = 12.sp)
                    }
                    Text(
                        text = "${String.format(Locale.US, "%.1f", latestWeight)} kg",
                        color = themeAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    WeightTrendChart(
                        points = visibleWeights,
                        allPoints = allRollingWeights,
                        dateFmt = shortDateFmt,
                        fullDateFmt = fullDateFmt,
                        onSelectPoint = { weightTooltip = it },
                        onClearTooltip = { weightTooltip = null }
                    )
                    ChartTooltipCard(
                        tooltip = weightTooltip,
                        onDismiss = { weightTooltip = null },
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
            }
        }

        // 3a. Daily Calories Graph
        item {
            var calTooltip by remember(timeframe, windowStart) { mutableStateOf<ChartTooltipData?>(null) }
            ArcCard {
                Text("Daily Calories", color = WinterArcColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text("Target line: ${intFormat.format(calTarget.toInt())} kcal", color = WinterArcColors.TextMuted, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    InteractiveProgressBarChart(
                        points = calEntries,
                        targetValue = calTarget,
                        maxCeiling = 2200f,
                        isMonthView = timeframe == ProgressTimeframe.MONTH,
                        accentColor = themeAccent,
                        fullDateFmt = fullDateFmt,
                        onSelectBar = { calTooltip = it },
                        onClearTooltip = { calTooltip = null }
                    )
                    ChartTooltipCard(
                        tooltip = calTooltip,
                        onDismiss = { calTooltip = null },
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
            }
        }

        // 3b. Daily Sleep Graph
        item {
            var sleepTooltip by remember(timeframe, windowStart) { mutableStateOf<ChartTooltipData?>(null) }
            ArcCard {
                Text("Daily Sleep", color = WinterArcColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text("Target line: ${String.format(Locale.US, "%.1f", sleepTarget)} hrs", color = WinterArcColors.TextMuted, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    InteractiveProgressBarChart(
                        points = sleepEntries,
                        targetValue = sleepTarget,
                        maxCeiling = 10f,
                        isMonthView = timeframe == ProgressTimeframe.MONTH,
                        accentColor = themeAccent,
                        fullDateFmt = fullDateFmt,
                        onSelectBar = { sleepTooltip = it },
                        onClearTooltip = { sleepTooltip = null }
                    )
                    ChartTooltipCard(
                        tooltip = sleepTooltip,
                        onDismiss = { sleepTooltip = null },
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
            }
        }

        // 3c. Daily Steps Graph
        item {
            var stepsTooltip by remember(timeframe, windowStart) { mutableStateOf<ChartTooltipData?>(null) }
            ArcCard {
                Text("Daily Steps", color = WinterArcColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text("Target line: ${intFormat.format(stepsTarget.toInt())} steps", color = WinterArcColors.TextMuted, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    InteractiveProgressBarChart(
                        points = stepsEntries,
                        targetValue = stepsTarget,
                        maxCeiling = 14000f,
                        isMonthView = timeframe == ProgressTimeframe.MONTH,
                        accentColor = themeAccent,
                        fullDateFmt = fullDateFmt,
                        onSelectBar = { stepsTooltip = it },
                        onClearTooltip = { stepsTooltip = null }
                    )
                    ChartTooltipCard(
                        tooltip = stepsTooltip,
                        onDismiss = { stepsTooltip = null },
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
            }
        }

        // 4. Navel Waist vs Checkpoints Graph
        item {
            var waistTooltip by remember { mutableStateOf<ChartTooltipData?>(null) }
            ArcCard {
                Column {
                    Text("Navel Waist vs. Checkpoints", color = WinterArcColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text("Target dots: Jan 10 (87) • Feb 14 (85) • Mar 18 (83.5)", color = WinterArcColors.TextMuted, fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    NavelWaistCheckpointChart(
                        measurements = state.allMeasurements,
                        fullDateFmt = fullDateFmt,
                        onSelectPoint = { waistTooltip = it },
                        onClearTooltip = { waistTooltip = null }
                    )
                    ChartTooltipCard(
                        tooltip = waistTooltip,
                        onDismiss = { waistTooltip = null },
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
            }
        }

        // Auto-Calculated Body Metrics Card
        state.latestBodyMetrics?.let { metrics ->
            item {
                BodyMetricsCard(metrics = metrics, latest = state.latestMeasurement)
            }
        }
    }
}

private data class ProgressBarPoint(
    val date: LocalDate,
    val value: Float,
    val barColor: Color,
    val formattedValue: String,
    val contextText: String
)

@Composable
private fun InteractiveProgressBarChart(
    points: List<ProgressBarPoint>,
    targetValue: Float,
    maxCeiling: Float,
    isMonthView: Boolean,
    accentColor: Color,
    fullDateFmt: DateTimeFormatter,
    onSelectBar: (ChartTooltipData) -> Unit,
    onClearTooltip: () -> Unit
) {
    if (points.isEmpty()) return
    val chartHeight = 122.dp
    val maxVal = maxOf(maxCeiling, points.maxOfOrNull { it.value } ?: maxCeiling).coerceAtLeast(1f)
    val dateFmt = remember { DateTimeFormatter.ofPattern("M/d", Locale.US) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(chartHeight + 24.dp)
            .pointerInput(points) {
                detectTapGestures { onClearTooltip() }
            }
    ) {
        val spacing = if (isMonthView) 1.dp else 3.dp
        val count = points.size.coerceAtLeast(1)
        val itemWidth = ((maxWidth - spacing * (count - 1)) / count.toFloat()).coerceAtLeast(8.dp)
        val barWidth = if (isMonthView) (itemWidth * 0.68f).coerceAtLeast(5.dp) else (itemWidth * 0.56f).coerceAtLeast(16.dp)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight)
        ) {
            val gridColor = Color(0xFF243558).copy(alpha = 0.45f)
            for (i in 1..2) {
                val y = size.height * (i / 3f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }
            val targetY = size.height - ((targetValue / maxVal).coerceIn(0f, 1f) * size.height)
            drawLine(
                color = accentColor.copy(alpha = 0.75f),
                start = Offset(0f, targetY),
                end = Offset(size.width, targetY),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f)
            )
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            points.forEach { pt ->
                val frac = (pt.value / maxVal).coerceIn(0f, 1f)
                val barHeightDp = (chartHeight * frac).coerceAtLeast(if (pt.value > 0f) 4.dp else 2.dp)
                val showDateLabel = !isMonthView || pt.date.dayOfMonth == 1 || pt.date.dayOfMonth % 5 == 0

                Column(
                    modifier = Modifier
                        .width(itemWidth)
                        .height(chartHeight + 24.dp)
                        .clickable {
                            onSelectBar(
                                ChartTooltipData(
                                    dateText = pt.date.format(fullDateFmt),
                                    valueText = pt.formattedValue,
                                    contextText = pt.contextText,
                                    accentColor = if (pt.value > 0f) pt.barColor else accentColor
                                )
                            )
                        },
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
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(pt.barColor)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isMonthView) {
                            if (showDateLabel) pt.date.dayOfMonth.toString() else ""
                        } else {
                            pt.date.format(dateFmt)
                        },
                        color = WinterArcColors.TextMuted,
                        fontSize = if (isMonthView) 8.sp else 9.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun WeightTrendChart(
    points: List<RollingPoint>,
    allPoints: List<RollingPoint>,
    dateFmt: DateTimeFormatter,
    fullDateFmt: DateTimeFormatter,
    onSelectPoint: (ChartTooltipData) -> Unit,
    onClearTooltip: () -> Unit
) {
    if (points.isEmpty()) {
        Text("No weigh-ins in this period", color = WinterArcColors.TextMuted, fontSize = 12.sp)
        return
    }
    val scrollState = rememberScrollState()
    LaunchedEffect(points.size) {
        scrollState.scrollTo(scrollState.maxValue)
    }

    val pointSpacing = 54.dp
    val totalWidth = maxOf(280.dp, pointSpacing * (points.size - 1).coerceAtLeast(1) + 40.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
    ) {
        Box(
            modifier = Modifier
                .width(totalWidth)
                .height(148.dp)
        ) {
            val values = points.flatMap { listOf(it.rawValue, it.rollingAvg7d) } + listOf(
                WinterArcConstants.TARGET_WEIGHT_KG
            )
            val minVal = (values.minOrNull() ?: 68.0).toFloat() - 0.8f
            val maxVal = (values.maxOrNull() ?: 76.0).toFloat() + 0.8f
            val range = (maxVal - minVal).coerceAtLeast(1f)

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(points) {
                        detectTapGestures { tapOffset ->
                            val padH = 20.dp.toPx()
                            val w = size.width - padH * 2
                            val count = points.size
                            val stepX = if (count > 1) w / (count - 1) else 0f
                            val nearestIdx = points.indices.minByOrNull { idx ->
                                val x = if (count > 1) padH + idx * stepX else size.width / 2f
                                abs(x - tapOffset.x)
                            }
                            if (nearestIdx != null) {
                                val pt = points[nearestIdx]
                                val x = if (count > 1) padH + nearestIdx * stepX else size.width / 2f
                                if (abs(x - tapOffset.x) <= 32.dp.toPx()) {
                                    val globalIdx = allPoints.indexOfFirst { it.date == pt.date }
                                    val prev = if (globalIdx > 0) allPoints[globalIdx - 1] else null
                                    val deltaText = prev?.let {
                                        val d = pt.rawValue - it.rawValue
                                        val sign = if (d >= 0) "+" else ""
                                        "$sign${String.format(Locale.US, "%.1f", d)} kg vs prev"
                                    } ?: "First logged weigh-in"
                                    onSelectPoint(
                                        ChartTooltipData(
                                            dateText = pt.date.format(fullDateFmt),
                                            valueText = "${String.format(Locale.US, "%.1f", pt.rawValue)} kg",
                                            contextText = deltaText,
                                            accentColor = WinterArcColors.IceBlue
                                        )
                                    )
                                } else {
                                    onClearTooltip()
                                }
                            }
                        }
                    }
            ) {
                val padH = 20.dp.toPx()
                val w = size.width - padH * 2
                val h = size.height - 16.dp.toPx()
                val topOffset = 8.dp.toPx()

                fun yFor(v: Double): Float {
                    return topOffset + h - (((v.toFloat() - minVal) / range) * h)
                }

                val targetY = yFor(WinterArcConstants.TARGET_WEIGHT_KG)
                drawLine(
                    color = WinterArcColors.Emerald.copy(alpha = 0.55f),
                    start = Offset(padH, targetY),
                    end = Offset(size.width - padH, targetY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                )

                val count = points.size
                val stepX = if (count > 1) w / (count - 1) else 0f

                val rawPath = Path()
                val avgPath = Path()
                points.forEachIndexed { idx, pt ->
                    val x = if (count > 1) padH + idx * stepX else size.width / 2f
                    val rawY = yFor(pt.rawValue)
                    val avgY = yFor(pt.rollingAvg7d)
                    if (idx == 0) {
                        rawPath.moveTo(x, rawY)
                        avgPath.moveTo(x, avgY)
                    } else {
                        rawPath.lineTo(x, rawY)
                        avgPath.lineTo(x, avgY)
                    }
                    drawCircle(
                        color = WinterArcColors.IceBlue,
                        radius = 4.5.dp.toPx(),
                        center = Offset(x, rawY)
                    )
                }

                if (count > 1) {
                    drawPath(
                        path = rawPath,
                        color = WinterArcColors.TextMuted.copy(alpha = 0.45f),
                        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = avgPath,
                        color = WinterArcColors.IceBlue,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                } else {
                    val pt = points.first()
                    drawCircle(
                        color = WinterArcColors.IceBlue,
                        radius = 5.5.dp.toPx(),
                        center = Offset(size.width / 2f, yFor(pt.rollingAvg7d))
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .width(totalWidth)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.date.format(dateFmt),
                    color = WinterArcColors.TextMuted,
                    fontSize = 9.sp,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(38.dp)
                )
            }
        }
    }
}

@Composable
private fun NavelWaistCheckpointChart(
    measurements: List<MeasurementEntity>,
    fullDateFmt: DateTimeFormatter,
    onSelectPoint: (ChartTooltipData) -> Unit,
    onClearTooltip: () -> Unit
) {
    val validNavel = remember(measurements) {
        measurements.filter { it.navelWaistCm != null }.sortedBy { it.date }
    }
    val dateFmt = remember { DateTimeFormatter.ofPattern("M/d", Locale.US) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp)
                .pointerInput(validNavel) {
                    detectTapGestures { tapOffset ->
                        val padH = 12.dp.toPx()
                        val w = size.width - padH * 2
                        val arcPoints = validNavel.mapNotNull { m ->
                            val cm = m.navelWaistCm ?: return@mapNotNull null
                            val d = runCatching { LocalDate.parse(m.date) }.getOrNull() ?: return@mapNotNull null
                            if (d.isBefore(WinterArcConstants.START_DATE)) return@mapNotNull null
                            val day = WinterArcConstants.dayNumberForDate(d)
                            val frac = ((day - 1).toFloat() / (WinterArcConstants.TOTAL_DAYS - 1).toFloat()).coerceIn(0f, 1f)
                            Triple(d, cm, padH + frac * w)
                        }
                        val nearest = arcPoints.minByOrNull { abs(it.third - tapOffset.x) }
                        if (nearest != null && abs(nearest.third - tapOffset.x) <= 28.dp.toPx()) {
                            val idx = validNavel.indexOfFirst { it.date == nearest.first.toString() }
                            val prev = if (idx > 0) validNavel[idx - 1].navelWaistCm else null
                            val deltaStr = prev?.let {
                                val diff = nearest.second - it
                                val sign = if (diff >= 0) "+" else ""
                                "$sign${String.format(Locale.US, "%.1f", diff)} cm vs prev"
                            } ?: "Baseline entry"
                            onSelectPoint(
                                ChartTooltipData(
                                    dateText = nearest.first.format(fullDateFmt),
                                    valueText = "${String.format(Locale.US, "%.1f", nearest.second)} cm",
                                    contextText = deltaStr,
                                    accentColor = WinterArcColors.IceBlue
                                )
                            )
                        } else {
                            onClearTooltip()
                        }
                    }
                }
        ) {
            val minVal = 82.0f
            val maxVal = (validNavel.mapNotNull { it.navelWaistCm }.maxOrNull()?.toFloat() ?: 91.0f)
                .coerceAtLeast(91.0f) + 1.0f
            val range = (maxVal - minVal).coerceAtLeast(1f)
            val padH = 12.dp.toPx()
            val w = size.width - padH * 2
            val h = size.height - 16.dp.toPx()
            val topOffset = 8.dp.toPx()

            fun xForDay(day: Int): Float {
                val frac = ((day - 1).toFloat() / (WinterArcConstants.TOTAL_DAYS - 1).toFloat()).coerceIn(0f, 1f)
                return padH + frac * w
            }

            fun yForCm(cm: Double): Float {
                return topOffset + h - (((cm.toFloat() - minVal) / range).coerceIn(0f, 1f) * h)
            }

            val guidePath = Path()
            guidePath.moveTo(xForDay(1), yForCm(WinterArcConstants.BASELINE_NAVEL_WAIST_CM))
            WinterArcConstants.CHECKPOINTS.forEach { cp ->
                val cx = xForDay(cp.dayNumber)
                val cy = yForCm(cp.targetNavelCm)
                guidePath.lineTo(cx, cy)
                drawCircle(
                    color = WinterArcColors.Amber,
                    radius = 5.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }
            drawPath(
                path = guidePath,
                color = WinterArcColors.Amber.copy(alpha = 0.45f),
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                )
            )

            val actualPath = Path()
            var started = false
            validNavel.forEach { m ->
                val cm = m.navelWaistCm ?: return@forEach
                val date = runCatching { LocalDate.parse(m.date) }.getOrNull() ?: return@forEach
                if (date.isBefore(WinterArcConstants.START_DATE)) return@forEach
                val day = WinterArcConstants.dayNumberForDate(date)
                val x = xForDay(day)
                val y = yForCm(cm)
                if (!started) {
                    actualPath.moveTo(x, y)
                    started = true
                } else {
                    actualPath.lineTo(x, y)
                }
                drawCircle(
                    color = WinterArcColors.IceBlue,
                    radius = 4.5.dp.toPx(),
                    center = Offset(x, y)
                )
            }
            if (started) {
                drawPath(
                    path = actualPath,
                    color = WinterArcColors.IceBlue,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(WinterArcConstants.START_DATE.format(dateFmt), color = WinterArcColors.TextMuted, fontSize = 9.sp)
            WinterArcConstants.CHECKPOINTS.forEach { cp ->
                Text(cp.date.format(dateFmt), color = WinterArcColors.Amber, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun BodyMetricsCard(
    metrics: BodyMetrics,
    latest: MeasurementEntity?
) {
    ArcCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Auto-Calculated Body Metrics",
                color = WinterArcColors.TextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
            latest?.let {
                Text(
                    text = "As of ${it.date}",
                    color = WinterArcColors.TextMuted,
                    fontSize = 11.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricTile(
                label = "BMI",
                value = String.format(Locale.US, "%.1f", metrics.bmi),
                target = "18.5–24.9",
                isGood = metrics.bmi in 18.5..24.9,
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = "WHtR",
                value = String.format(Locale.US, "%.3f", metrics.whtr),
                target = "Target ≤ 0.50",
                isGood = metrics.whtr <= WinterArcConstants.TARGET_WHTR,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricTile(
                label = "Golden V-Taper",
                value = String.format(Locale.US, "%.3f", metrics.goldenVTaper),
                target = "Target 1.618",
                isGood = metrics.goldenVTaper >= 1.55,
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = "Navy Body Fat",
                value = metrics.navyBodyFatPercent?.let {
                    "${String.format(Locale.US, "%.1f", it)}%"
                } ?: "N/A",
                target = "U.S. Navy (Male)",
                isGood = (metrics.navyBodyFatPercent ?: 99.0) <= 15.0,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    target: String,
    isGood: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = WinterArcColors.CardElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, WinterArcColors.Border)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, color = WinterArcColors.TextMuted, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = if (isGood) WinterArcColors.PureWhite else WinterArcColors.TextSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            Text(target, color = WinterArcColors.TextMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun ConsistencyHeatmapCard(logs: List<DailyLogEntity>) {
    val logMap = remember(logs) { logs.associateBy { it.date } }

    ArcCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("101-Day Consistency Heatmap", color = WinterArcColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text("Intensity = 0 to 4 daily targets hit", color = WinterArcColors.TextMuted, fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        val columns = 15
        val rows = 7
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            for (col in 0 until columns) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (row in 0 until rows) {
                        val dayIndex = col * rows + row + 1
                        if (dayIndex <= WinterArcConstants.TOTAL_DAYS) {
                            val date = WinterArcConstants.dateForDayNumber(dayIndex)
                            val log = logMap[date.toString()]
                            val score = if (log != null) {
                                BodyMetricsCalculator.evaluateDailyTargets(log).completedCount
                            } else {
                                0
                            }
                            val cellColor = when (score) {
                                4 -> WinterArcColors.AccentCyan
                                3 -> WinterArcColors.AccentBlue
                                2 -> Color(0xFF2563EB)
                                1 -> Color(0xFF1E3A8A)
                                else -> WinterArcColors.RingTrack
                            }
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(cellColor, RoundedCornerShape(4.dp))
                            )
                        } else {
                            Spacer(modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
