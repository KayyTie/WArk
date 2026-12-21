package com.winterarc101.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
import com.winterarc101.app.ui.theme.WinterArcColors
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

internal enum class SharedGraphTimeframe(val label: String) {
    WEEK("Week"),
    MONTH("Month")
}

internal data class HeaderReadout(
    val id: String,
    val primaryText: String,
    val secondaryText: String,
    val secondaryColor: Color
)

@Composable
internal fun GraphHeaderReadout(
    readout: HeaderReadout?,
    defaultPrimary: String,
    defaultSecondary: String,
    defaultColor: Color
) {
    AnimatedContent(
        targetState = readout,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "headerReadout"
    ) { active ->
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = active?.primaryText ?: defaultPrimary,
                color = WinterArcColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            Text(
                text = active?.secondaryText ?: defaultSecondary,
                color = active?.secondaryColor ?: defaultColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }
    }
}

@Composable
internal fun StickyFloatingDateRangeBar(
    timeframe: SharedGraphTimeframe,
    rangeLabel: String,
    accentColor: Color,
    onAccentColor: Color,
    onSelectTimeframe: (SharedGraphTimeframe) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFF0B1528).copy(alpha = 0.94f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color(0xFF243B64)),
        shadowElevation = 10.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Compact Week / Month toggle
            Surface(
                color = Color(0xFF101D36),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF243B64).copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    SharedGraphTimeframe.entries.forEach { tf ->
                        val active = tf == timeframe
                        Surface(
                            color = if (active) accentColor else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectTimeframe(tf) }
                        ) {
                            Text(
                                text = tf.label,
                                color = if (active) onAccentColor else WinterArcColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // < [Date Range] >
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(onClick = onPrevious, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous",
                        tint = WinterArcColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = rangeLabel,
                    color = WinterArcColors.TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    maxLines = 1
                )
                IconButton(onClick = onNext, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next",
                        tint = WinterArcColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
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
    var timeframe by remember { mutableStateOf(SharedGraphTimeframe.WEEK) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val examMode = state.settings.examModeEnabled
    val themeAccent = if (examMode) Color(0xFFF87171) else WinterArcColors.Primary
    val themeOnAccent = if (examMode) Color(0xFF3B0606) else WinterArcColors.OnPrimary
    val intFormat = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val shortDateFmt = remember { DateTimeFormatter.ofPattern("M/d", Locale.US) }
    val rangeDateFmt = remember { DateTimeFormatter.ofPattern("MMM d", Locale.US) }
    val monthTitleFmt = remember { DateTimeFormatter.ofPattern("MMM yyyy", Locale.US) }
    val tapDateFmt = remember { DateTimeFormatter.ofPattern("MMM d", Locale.US) }

    val arcDates = remember {
        generateSequence(WinterArcConstants.START_DATE) {
            if (it.isBefore(WinterArcConstants.GOAL_DATE)) it.plusDays(1) else null
        }.toList()
    }
    val logMap = remember(state.allDailyLogs) { state.allDailyLogs.associateBy { it.date } }

    // Synchronized scroll states: sharedArcScrollState for all 101-day charts, synced with weightScrollState
    val sharedArcScrollState = rememberScrollState()
    val weightScrollState = rememberScrollState()
    var chartDayStepPx by remember { mutableFloatStateOf(with(density) { 44.dp.toPx() }) }
    var chartViewportDays by remember { mutableIntStateOf(7) }
    var activeScrollDriver by remember { mutableIntStateOf(0) } // 0=none, 1=arc, 2=weight

    // Initial scroll to show current logicalToday() cleanly
    LaunchedEffect(timeframe, chartDayStepPx) {
        val visibleDays = if (timeframe == SharedGraphTimeframe.WEEK) 7 else 30
        chartViewportDays = visibleDays
        val todayIdx = ChronoUnit.DAYS.between(WinterArcConstants.START_DATE, state.todayDate)
            .toInt()
            .coerceIn(0, arcDates.lastIndex)
        val targetStartIdx = (todayIdx - visibleDays + 1).coerceIn(0, (arcDates.size - visibleDays).coerceAtLeast(0))
        sharedArcScrollState.scrollTo((targetStartIdx * chartDayStepPx).roundToInt())
    }

    // Lockstep sync between sharedArcScrollState and weightScrollState
    LaunchedEffect(sharedArcScrollState, weightScrollState) {
        launch {
            snapshotFlow { sharedArcScrollState.value to sharedArcScrollState.maxValue }
                .collectLatest { (v, maxV) ->
                    if (activeScrollDriver == 2 || maxV <= 0) return@collectLatest
                    if (sharedArcScrollState.isScrollInProgress || activeScrollDriver == 0) {
                        activeScrollDriver = 1
                        val frac = (v.toFloat() / maxV.toFloat()).coerceIn(0f, 1f)
                        val wMax = weightScrollState.maxValue
                        if (wMax > 0) {
                            weightScrollState.scrollTo((frac * wMax).roundToInt())
                        }
                        if (!sharedArcScrollState.isScrollInProgress) activeScrollDriver = 0
                    }
                }
        }
        launch {
            snapshotFlow { weightScrollState.value to weightScrollState.maxValue }
                .collectLatest { (v, maxV) ->
                    if (activeScrollDriver == 1 || maxV <= 0) return@collectLatest
                    if (weightScrollState.isScrollInProgress) {
                        activeScrollDriver = 2
                        val frac = (v.toFloat() / maxV.toFloat()).coerceIn(0f, 1f)
                        val aMax = sharedArcScrollState.maxValue
                        if (aMax > 0) {
                            sharedArcScrollState.scrollTo((frac * aMax).roundToInt())
                        }
                    } else if (activeScrollDriver == 2) {
                        activeScrollDriver = 0
                    }
                }
        }
    }

    val visibleRangeLabel by remember(timeframe, arcDates) {
        derivedStateOf {
            val step = chartDayStepPx.coerceAtLeast(1f)
            val startIdx = (sharedArcScrollState.value / step).roundToInt().coerceIn(0, arcDates.lastIndex)
            val endIdx = (startIdx + chartViewportDays - 1).coerceIn(startIdx, arcDates.lastIndex)
            val startD = arcDates[startIdx]
            val endD = arcDates[endIdx]
            if (timeframe == SharedGraphTimeframe.WEEK) {
                "${startD.format(rangeDateFmt).uppercase(Locale.US)} – ${endD.format(rangeDateFmt).uppercase(Locale.US)}"
            } else {
                val midD = startD.plusDays(ChronoUnit.DAYS.between(startD, endD) / 2)
                YearMonth.from(midD).format(monthTitleFmt).uppercase(Locale.US)
            }
        }
    }

    val allRollingWeights = remember(state.allMeasurements) {
        BodyMetricsCalculator.compute7DayRollingWeight(state.allMeasurements)
    }

    val calTarget = (if (examMode) WinterArcConstants.EXAM_CALORIES_MAX else WinterArcConstants.NORMAL_CALORIES_MAX).toFloat()
    val sleepTarget = (if (examMode) WinterArcConstants.EXAM_SLEEP_MIN_HOURS else WinterArcConstants.NORMAL_SLEEP_MIN_HOURS).toFloat()
    val stepsTarget = (if (examMode) WinterArcConstants.EXAM_STEPS_TARGET else WinterArcConstants.STEPS_TARGET).toFloat()

    val calEntries = remember(arcDates, logMap, examMode) {
        arcDates.map { d ->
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
                v <= tgt -> "${intFormat.format((tgt - v).toInt())} left • Hit"
                else -> "${intFormat.format((v - tgt).toInt())} over"
            }
            ProgressArcBarPoint(
                date = d,
                value = v,
                barColor = color,
                headerReadout = HeaderReadout(
                    id = d.toString(),
                    primaryText = "${d.format(tapDateFmt)} · ${intFormat.format(v.toInt())} kcal",
                    secondaryText = ctx,
                    secondaryColor = if (v == 0f) WinterArcColors.TextMuted else color
                )
            )
        }
    }

    val sleepEntries = remember(arcDates, logMap, examMode) {
        arcDates.mapIndexed { idx, d ->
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
                logMap[arcDates[i].toString()]?.sleepHours?.takeIf { it > 0.0 }
            }
            val deltaStr = if (v > 0f && prev != null) {
                val diff = v - prev
                val sign = if (diff >= 0) "+" else ""
                "$sign${String.format(Locale.US, "%.1f", diff)}h • "
            } else ""
            val ctx = if (v == 0f) "No log" else "$deltaStr${if (v >= tgt) "Hit" else "Short"}"
            ProgressArcBarPoint(
                date = d,
                value = v,
                barColor = color,
                headerReadout = HeaderReadout(
                    id = d.toString(),
                    primaryText = "${d.format(tapDateFmt)} · ${String.format(Locale.US, "%.1f", v)}h",
                    secondaryText = ctx,
                    secondaryColor = if (v == 0f) WinterArcColors.TextMuted else color
                )
            )
        }
    }

    val stepsEntries = remember(arcDates, logMap, examMode) {
        arcDates.mapIndexed { idx, d ->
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
                logMap[arcDates[i].toString()]?.steps?.takeIf { it > 0 }
            }
            val deltaStr = if (v > 0f && prev != null) {
                val diff = v.toInt() - prev
                val sign = if (diff >= 0) "+" else ""
                "$sign${intFormat.format(diff)} • "
            } else ""
            val ctx = if (v == 0f) "No log" else "$deltaStr${if (v >= tgt) "Hit" else "In progress"}"
            ProgressArcBarPoint(
                date = d,
                value = v,
                barColor = color,
                headerReadout = HeaderReadout(
                    id = d.toString(),
                    primaryText = "${d.format(tapDateFmt)} · ${intFormat.format(v.toInt())}",
                    secondaryText = ctx,
                    secondaryColor = if (v == 0f) WinterArcColors.TextMuted else color
                )
            )
        }
    }

    var selectedWeightReadout by remember { mutableStateOf<HeaderReadout?>(null) }
    var selectedCalReadout by remember { mutableStateOf<HeaderReadout?>(null) }
    var selectedSleepReadout by remember { mutableStateOf<HeaderReadout?>(null) }
    var selectedStepsReadout by remember { mutableStateOf<HeaderReadout?>(null) }
    var selectedWaistReadout by remember { mutableStateOf<HeaderReadout?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WinterArcColors.AppBackgroundBrush)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 68.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Consistency Heatmap (at the very top)
            item {
                ConsistencyHeatmapCard(logs = state.allDailyLogs)
            }

            // 2. Weight Trend (synchronized horizontal scroll + top-right header readout)
            item {
                val latestWeight = state.latestMeasurement?.weightKg ?: WinterArcConstants.BASELINE_WEIGHT_KG
                ArcCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Weight Trend", color = WinterArcColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text("7-day rolling avg vs. weigh-ins", color = WinterArcColors.TextMuted, fontSize = 11.sp)
                        }
                        GraphHeaderReadout(
                            readout = selectedWeightReadout,
                            defaultPrimary = "${String.format(Locale.US, "%.1f", latestWeight)} kg",
                            defaultSecondary = "Target ${WinterArcConstants.TARGET_WEIGHT_KG} kg",
                            defaultColor = themeAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SyncWeightTrendChart(
                        points = allRollingWeights,
                        scrollState = weightScrollState,
                        selectedId = selectedWeightReadout?.id,
                        dateFmt = shortDateFmt,
                        tapDateFmt = tapDateFmt,
                        onSelectReadout = { readout ->
                            selectedWeightReadout = if (selectedWeightReadout?.id == readout?.id) null else readout
                        }
                    )
                }
            }

            // 3a. Daily Calories Graph
            item {
                ArcCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Daily Calories", color = WinterArcColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text("Target ≤ ${intFormat.format(calTarget.toInt())} kcal", color = WinterArcColors.TextMuted, fontSize = 11.sp)
                        }
                        GraphHeaderReadout(
                            readout = selectedCalReadout,
                            defaultPrimary = "${intFormat.format(calTarget.toInt())} kcal",
                            defaultSecondary = if (examMode) "Exam Target" else "Daily Cap",
                            defaultColor = themeAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SyncArcBarChart(
                        points = calEntries,
                        targetValue = calTarget,
                        maxCeiling = 2200f,
                        isMonthView = timeframe == SharedGraphTimeframe.MONTH,
                        scrollState = sharedArcScrollState,
                        selectedId = selectedCalReadout?.id,
                        accentColor = themeAccent,
                        onDayStepPxMeasured = { chartDayStepPx = it },
                        onSelectReadout = { readout ->
                            selectedCalReadout = if (selectedCalReadout?.id == readout?.id) null else readout
                        }
                    )
                }
            }

            // 3b. Daily Sleep Graph
            item {
                ArcCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Daily Sleep", color = WinterArcColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text("Target ≥ ${String.format(Locale.US, "%.1f", sleepTarget)} hrs", color = WinterArcColors.TextMuted, fontSize = 11.sp)
                        }
                        GraphHeaderReadout(
                            readout = selectedSleepReadout,
                            defaultPrimary = "${String.format(Locale.US, "%.1f", sleepTarget)} hrs",
                            defaultSecondary = if (examMode) "Exam Target" else "Sleep Floor",
                            defaultColor = themeAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SyncArcBarChart(
                        points = sleepEntries,
                        targetValue = sleepTarget,
                        maxCeiling = 10f,
                        isMonthView = timeframe == SharedGraphTimeframe.MONTH,
                        scrollState = sharedArcScrollState,
                        selectedId = selectedSleepReadout?.id,
                        accentColor = themeAccent,
                        onDayStepPxMeasured = {},
                        onSelectReadout = { readout ->
                            selectedSleepReadout = if (selectedSleepReadout?.id == readout?.id) null else readout
                        }
                    )
                }
            }

            // 3c. Daily Steps Graph
            item {
                ArcCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Daily Steps", color = WinterArcColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text("Target ${intFormat.format(stepsTarget.toInt())} steps", color = WinterArcColors.TextMuted, fontSize = 11.sp)
                        }
                        GraphHeaderReadout(
                            readout = selectedStepsReadout,
                            defaultPrimary = intFormat.format(stepsTarget.toInt()),
                            defaultSecondary = if (examMode) "Exam Target" else "Daily Goal",
                            defaultColor = themeAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SyncArcBarChart(
                        points = stepsEntries,
                        targetValue = stepsTarget,
                        maxCeiling = 14000f,
                        isMonthView = timeframe == SharedGraphTimeframe.MONTH,
                        scrollState = sharedArcScrollState,
                        selectedId = selectedStepsReadout?.id,
                        accentColor = themeAccent,
                        onDayStepPxMeasured = {},
                        onSelectReadout = { readout ->
                            selectedStepsReadout = if (selectedStepsReadout?.id == readout?.id) null else readout
                        }
                    )
                }
            }

            // 4. Navel Waist vs Checkpoints Graph (synchronized 101-day scroll)
            item {
                val latestNavel = state.latestMeasurement?.navelWaistCm ?: WinterArcConstants.BASELINE_NAVEL_WAIST_CM
                ArcCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Navel Waist vs. Checkpoints", color = WinterArcColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text("Jan 10 (87) • Feb 14 (85) • Mar 18 (83.5)", color = WinterArcColors.TextMuted, fontSize = 11.sp)
                        }
                        GraphHeaderReadout(
                            readout = selectedWaistReadout,
                            defaultPrimary = "${String.format(Locale.US, "%.1f", latestNavel)} cm",
                            defaultSecondary = "Goal ${WinterArcConstants.TARGET_NAVEL_WAIST_CM} cm",
                            defaultColor = WinterArcColors.IceBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SyncNavelWaistChart(
                        arcDates = arcDates,
                        measurements = state.allMeasurements,
                        isMonthView = timeframe == SharedGraphTimeframe.MONTH,
                        scrollState = sharedArcScrollState,
                        selectedId = selectedWaistReadout?.id,
                        dateFmt = shortDateFmt,
                        tapDateFmt = tapDateFmt,
                        onSelectReadout = { readout ->
                            selectedWaistReadout = if (selectedWaistReadout?.id == readout?.id) null else readout
                        }
                    )
                }
            }

            // Auto-Calculated Body Metrics Card
            state.latestBodyMetrics?.let { metrics ->
                item {
                    BodyMetricsCard(metrics = metrics, latest = state.latestMeasurement)
                }
            }
        }

        // Sticky Floating Date Range Selector at Top
        StickyFloatingDateRangeBar(
            timeframe = timeframe,
            rangeLabel = visibleRangeLabel,
            accentColor = themeAccent,
            onAccentColor = themeOnAccent,
            onSelectTimeframe = { timeframe = it },
            onPrevious = {
                scope.launch {
                    val jumpDays = if (timeframe == SharedGraphTimeframe.WEEK) 7 else 28
                    val target = (sharedArcScrollState.value - (jumpDays * chartDayStepPx).roundToInt()).coerceAtLeast(0)
                    sharedArcScrollState.animateScrollTo(target)
                }
            },
            onNext = {
                scope.launch {
                    val jumpDays = if (timeframe == SharedGraphTimeframe.WEEK) 7 else 28
                    val target = (sharedArcScrollState.value + (jumpDays * chartDayStepPx).roundToInt())
                        .coerceAtMost(sharedArcScrollState.maxValue)
                    sharedArcScrollState.animateScrollTo(target)
                }
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = contentPadding.calculateTopPadding() + 8.dp
                )
        )
    }
}

private data class ProgressArcBarPoint(
    val date: LocalDate,
    val value: Float,
    val barColor: Color,
    val headerReadout: HeaderReadout
)

@Composable
private fun SyncArcBarChart(
    points: List<ProgressArcBarPoint>,
    targetValue: Float,
    maxCeiling: Float,
    isMonthView: Boolean,
    scrollState: ScrollState,
    selectedId: String?,
    accentColor: Color,
    onDayStepPxMeasured: (Float) -> Unit,
    onSelectReadout: (HeaderReadout?) -> Unit
) {
    if (points.isEmpty()) return
    val chartHeight = 120.dp
    val maxVal = maxOf(maxCeiling, points.maxOfOrNull { it.value } ?: maxCeiling).coerceAtLeast(1f)
    val dateFmt = remember { DateTimeFormatter.ofPattern("M/d", Locale.US) }
    val density = LocalDensity.current

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val spacing = if (isMonthView) 1.dp else 3.dp
        val visibleCount = if (isMonthView) 30 else 7
        val itemWidth = ((maxWidth - spacing * (visibleCount - 1)) / visibleCount.toFloat())
            .coerceAtLeast(if (isMonthView) 10.dp else 32.dp)
        val barWidth = if (isMonthView) (itemWidth * 0.68f).coerceAtLeast(6.dp) else (itemWidth * 0.56f).coerceAtLeast(16.dp)
        val stepPx = with(density) { (itemWidth + spacing).toPx() }

        LaunchedEffect(stepPx) {
            onDayStepPxMeasured(stepPx)
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            // Fixed background gridlines & dashed target line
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
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                points.forEach { pt ->
                    val frac = (pt.value / maxVal).coerceIn(0f, 1f)
                    val barHeightDp = (chartHeight * frac).coerceAtLeast(if (pt.value > 0f) 4.dp else 2.dp)
                    val isSelected = pt.headerReadout.id == selectedId
                    val showDateLabel = !isMonthView || isSelected || pt.date.dayOfMonth == 1 || pt.date.dayOfMonth % 5 == 0

                    Column(
                        modifier = Modifier
                            .width(itemWidth)
                            .height(chartHeight + 24.dp)
                            .clickable { onSelectReadout(pt.headerReadout) },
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
                                    .background(
                                        if (isSelected) Color.White else pt.barColor
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isMonthView) {
                                if (showDateLabel) pt.date.dayOfMonth.toString() else ""
                            } else {
                                pt.date.format(dateFmt)
                            },
                            color = if (isSelected) WinterArcColors.TextPrimary else WinterArcColors.TextMuted,
                            fontSize = if (isMonthView) 8.sp else 9.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncWeightTrendChart(
    points: List<RollingPoint>,
    scrollState: ScrollState,
    selectedId: String?,
    dateFmt: DateTimeFormatter,
    tapDateFmt: DateTimeFormatter,
    onSelectReadout: (HeaderReadout?) -> Unit
) {
    if (points.isEmpty()) {
        Text("No weigh-ins yet", color = WinterArcColors.TextMuted, fontSize = 12.sp)
        return
    }
    val pointSpacing = 54.dp
    val totalWidth = maxOf(320.dp, pointSpacing * (points.size - 1).coerceAtLeast(1) + 40.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
    ) {
        val values = points.flatMap { listOf(it.rawValue, it.rollingAvg7d) } + listOf(
            WinterArcConstants.TARGET_WEIGHT_KG
        )
        val minVal = (values.minOrNull() ?: 68.0).toFloat() - 0.8f
        val maxVal = (values.maxOrNull() ?: 76.0).toFloat() + 0.8f
        val range = (maxVal - minVal).coerceAtLeast(1f)

        Canvas(
            modifier = Modifier
                .width(totalWidth)
                .height(132.dp)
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
                                val prev = if (nearestIdx > 0) points[nearestIdx - 1] else null
                                val deltaText = prev?.let {
                                    val d = pt.rawValue - it.rawValue
                                    val sign = if (d >= 0) "+" else ""
                                    "$sign${String.format(Locale.US, "%.1f", d)} kg vs prev"
                                } ?: "First weigh-in"
                                onSelectReadout(
                                    HeaderReadout(
                                        id = pt.date.toString(),
                                        primaryText = "${pt.date.format(tapDateFmt)} · ${String.format(Locale.US, "%.1f", pt.rawValue)} kg",
                                        secondaryText = deltaText,
                                        secondaryColor = WinterArcColors.IceBlue
                                    )
                                )
                            } else {
                                onSelectReadout(null)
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
                val isSelected = pt.date.toString() == selectedId
                drawCircle(
                    color = if (isSelected) Color.White else WinterArcColors.IceBlue,
                    radius = if (isSelected) 6.dp.toPx() else 4.dp.toPx(),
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
            }
        }

        Row(
            modifier = Modifier
                .width(totalWidth)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { pt ->
                val isSelected = pt.date.toString() == selectedId
                Text(
                    text = pt.date.format(dateFmt),
                    color = if (isSelected) WinterArcColors.TextPrimary else WinterArcColors.TextMuted,
                    fontSize = 9.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(38.dp)
                )
            }
        }
    }
}

@Composable
private fun SyncNavelWaistChart(
    arcDates: List<LocalDate>,
    measurements: List<MeasurementEntity>,
    isMonthView: Boolean,
    scrollState: ScrollState,
    selectedId: String?,
    dateFmt: DateTimeFormatter,
    tapDateFmt: DateTimeFormatter,
    onSelectReadout: (HeaderReadout?) -> Unit
) {
    val validNavel = remember(measurements) {
        measurements.filter { it.navelWaistCm != null }.sortedBy { it.date }
    }
    val navelByDate = remember(validNavel) {
        validNavel.associate { it.date to it.navelWaistCm!! }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val spacing = if (isMonthView) 1.dp else 3.dp
        val visibleCount = if (isMonthView) 30 else 7
        val itemWidth: Dp = ((maxWidth - spacing * (visibleCount - 1)) / visibleCount.toFloat())
            .coerceAtLeast(if (isMonthView) 10.dp else 32.dp)
        val totalWidth = itemWidth * arcDates.size + spacing * (arcDates.size - 1)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
        ) {
            Canvas(
                modifier = Modifier
                    .width(totalWidth)
                    .height(136.dp)
                    .pointerInput(validNavel, totalWidth) {
                        detectTapGestures { tapOffset ->
                            val stepPx = (itemWidth + spacing).toPx()
                            val arcDots = arcDates.mapIndexedNotNull { idx, d ->
                                val cm = navelByDate[d.toString()] ?: return@mapIndexedNotNull null
                                Triple(d, cm, idx * stepPx + itemWidth.toPx() / 2f)
                            }
                            val nearest = arcDots.minByOrNull { abs(it.third - tapOffset.x) }
                            if (nearest != null && abs(nearest.third - tapOffset.x) <= 28.dp.toPx()) {
                                val gIdx = validNavel.indexOfFirst { it.date == nearest.first.toString() }
                                val prev = if (gIdx > 0) validNavel[gIdx - 1].navelWaistCm else null
                                val deltaStr = prev?.let {
                                    val diff = nearest.second - it
                                    val sign = if (diff >= 0) "+" else ""
                                    "$sign${String.format(Locale.US, "%.1f", diff)} cm vs prev"
                                } ?: "Baseline"
                                onSelectReadout(
                                    HeaderReadout(
                                        id = nearest.first.toString(),
                                        primaryText = "${nearest.first.format(tapDateFmt)} · ${String.format(Locale.US, "%.1f", nearest.second)} cm",
                                        secondaryText = deltaStr,
                                        secondaryColor = WinterArcColors.IceBlue
                                    )
                                )
                            } else {
                                onSelectReadout(null)
                            }
                        }
                    }
            ) {
                val minVal = 82.0f
                val maxVal = (validNavel.mapNotNull { it.navelWaistCm }.maxOrNull()?.toFloat() ?: 91.0f)
                    .coerceAtLeast(91.0f) + 1.0f
                val range = (maxVal - minVal).coerceAtLeast(1f)
                val h = size.height - 16.dp.toPx()
                val topOffset = 8.dp.toPx()
                val stepPx = (itemWidth + spacing).toPx()
                val halfItem = itemWidth.toPx() / 2f

                fun xForIdx(idx: Int): Float = idx * stepPx + halfItem
                fun yForCm(cm: Double): Float = topOffset + h - (((cm.toFloat() - minVal) / range).coerceIn(0f, 1f) * h)

                val guidePath = Path()
                guidePath.moveTo(xForIdx(0), yForCm(WinterArcConstants.BASELINE_NAVEL_WAIST_CM))
                WinterArcConstants.CHECKPOINTS.forEach { cp ->
                    val cpIdx = (cp.dayNumber - 1).coerceIn(0, arcDates.lastIndex)
                    val cx = xForIdx(cpIdx)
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
                arcDates.forEachIndexed { idx, d ->
                    val cm = navelByDate[d.toString()] ?: return@forEachIndexed
                    val x = xForIdx(idx)
                    val y = yForCm(cm)
                    if (!started) {
                        actualPath.moveTo(x, y)
                        started = true
                    } else {
                        actualPath.lineTo(x, y)
                    }
                    val isSelected = d.toString() == selectedId
                    drawCircle(
                        color = if (isSelected) Color.White else WinterArcColors.IceBlue,
                        radius = if (isSelected) 6.dp.toPx() else 4.5.dp.toPx(),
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

            Row(
                modifier = Modifier.width(totalWidth),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                arcDates.forEach { d ->
                    val isSelected = d.toString() == selectedId
                    val showDateLabel = !isMonthView || isSelected || d.dayOfMonth == 1 || d.dayOfMonth % 5 == 0
                    Text(
                        text = if (isMonthView) {
                            if (showDateLabel) d.dayOfMonth.toString() else ""
                        } else {
                            d.format(dateFmt)
                        },
                        color = if (isSelected) WinterArcColors.TextPrimary else WinterArcColors.TextMuted,
                        fontSize = if (isMonthView) 8.sp else 9.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.width(itemWidth)
                    )
                }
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
