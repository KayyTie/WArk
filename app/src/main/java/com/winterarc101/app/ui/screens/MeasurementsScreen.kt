package com.winterarc101.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winterarc101.app.data.local.entity.MeasurementEntity
import com.winterarc101.app.data.model.WinterArcConstants
import com.winterarc101.app.ui.MainViewModel
import com.winterarc101.app.ui.WinterArcUiState
import com.winterarc101.app.ui.components.ArcCard
import com.winterarc101.app.ui.components.LitCardVariant
import com.winterarc101.app.ui.components.StaggeredEntrance
import com.winterarc101.app.ui.components.tactilePress
import com.winterarc101.app.ui.theme.WinterArcColors
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeasurementsScreen(
    state: WinterArcUiState,
    viewModel: MainViewModel,
    contentPadding: PaddingValues
) {
    val latest = state.latestMeasurement
    val baseline = state.baselineMeasurement
    var showLogSheet by remember { mutableStateOf(false) }
    var graphTimeframe by remember { mutableStateOf(SharedGraphTimeframe.MONTH) }
    val sharedBodyScrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val examMode = state.settings.examModeEnabled
    val themeAccent = if (examMode) Color(0xFFF87171) else WinterArcColors.Primary
    val themeOnAccent = if (examMode) Color(0xFF3B0606) else WinterArcColors.OnPrimary

    val rangeDateFmt = remember { DateTimeFormatter.ofPattern("MMM d", Locale.US) }
    val monthTitleFmt = remember { DateTimeFormatter.ofPattern("MMM yyyy", Locale.US) }
    val shortDateFmt = remember { DateTimeFormatter.ofPattern("M/d", Locale.US) }
    val tapDateFmt = remember { DateTimeFormatter.ofPattern("MMM d", Locale.US) }

    val allMeasurementDates = remember(state.allMeasurements) {
        state.allMeasurements
            .mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }
            .distinct()
            .sorted()
    }
    val pointSpacingDp = if (graphTimeframe == SharedGraphTimeframe.WEEK) 66.dp else 44.dp
    val pointSpacingPx = with(density) { pointSpacingDp.toPx() }

    LaunchedEffect(graphTimeframe, allMeasurementDates.size) {
        sharedBodyScrollState.scrollTo(sharedBodyScrollState.maxValue)
    }

    val visibleRangeLabel by remember(allMeasurementDates, graphTimeframe, pointSpacingPx) {
        derivedStateOf {
            if (allMeasurementDates.isEmpty()) {
                "NO LOGS"
            } else {
                val startIdx = (sharedBodyScrollState.value / pointSpacingPx.coerceAtLeast(1f))
                    .roundToInt()
                    .coerceIn(0, allMeasurementDates.lastIndex)
                val visibleSpan = if (graphTimeframe == SharedGraphTimeframe.WEEK) 5 else 8
                val endIdx = (startIdx + visibleSpan).coerceIn(startIdx, allMeasurementDates.lastIndex)
                val s = allMeasurementDates[startIdx]
                val e = allMeasurementDates[endIdx]
                if (graphTimeframe == SharedGraphTimeframe.WEEK) {
                    "${s.format(rangeDateFmt).uppercase(Locale.US)} – ${e.format(rangeDateFmt).uppercase(Locale.US)}"
                } else {
                    val mid = s.plusDays(java.time.temporal.ChronoUnit.DAYS.between(s, e) / 2)
                    YearMonth.from(mid).format(monthTitleFmt).uppercase(Locale.US)
                }
            }
        }
    }

    val bodyMetricSpecs = remember {
        listOf(
            BodyMetricGraphSpec("Weight Trend", "kg") { it.weightKg },
            BodyMetricGraphSpec("Navel Waist", "cm") { it.navelWaistCm },
            BodyMetricGraphSpec("Natural Waist", "cm") { it.naturalWaistCm },
            BodyMetricGraphSpec("Hips", "cm") { it.hipsCm },
            BodyMetricGraphSpec("Shoulders", "cm") { it.shouldersCm },
            BodyMetricGraphSpec("Chest", "cm") { it.chestCm },
            BodyMetricGraphSpec("Neck", "cm") { it.neckCm },
            BodyMetricGraphSpec("Thighs", "cm") { it.thighCm },
            BodyMetricGraphSpec("Biceps", "cm") { it.bicepCm },
            BodyMetricGraphSpec("Forearms", "cm") { it.forearmCm }
        )
    }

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
        // Header with 1-tap Log Entry pill
        item {
            StaggeredEntrance(index = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "BODY & CHECKPOINTS",
                            color = WinterArcColors.Primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = "Measurements",
                            color = WinterArcColors.TextPrimary,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        color = WinterArcColors.Primary,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.tactilePress { showLogSheet = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Log measurements",
                                tint = WinterArcColors.OnPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "LOG ENTRY",
                                color = WinterArcColors.OnPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }
                }
            }
        }

        // 1. Day 1 Baseline vs Latest Comparison Table (at the very top)
        if (baseline != null && latest != null) {
            item {
                StaggeredEntrance(index = 1) {
                    ComparisonTableCard(baseline = baseline, latest = latest)
                }
            }
        }

        // 2. Checkpoint Roadmap (directly beneath Day 1 vs Latest)
        item {
            StaggeredEntrance(index = 2) {
                CheckpointRoadmapCard(
                    measurements = state.allMeasurements,
                    today = state.todayDate
                )
            }
        }

        // 3. Body Metric Graphs Header
        item {
            Text(
                text = "BODY METRIC TRENDS",
                color = WinterArcColors.TextSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }

        // All 10 Synchronized Body Metric Graphs
        items(bodyMetricSpecs, key = { it.title }) { spec ->
            BodyMetricGraphCard(
                spec = spec,
                measurements = state.allMeasurements,
                allDates = allMeasurementDates,
                pointSpacing = pointSpacingDp,
                scrollState = sharedBodyScrollState,
                shortDateFmt = shortDateFmt,
                tapDateFmt = tapDateFmt
            )
        }

        // Logged History
        item {
            Text(
                text = "HISTORY",
                color = WinterArcColors.TextSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }

        items(state.allMeasurements.reversed(), key = { it.id }) { m ->
            ArcCard(contentPadding = 12.dp, cornerRadius = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val dateTimeLabel = if (m.loggedAtTime.isNotBlank()) "${m.date} · ${m.loggedAtTime}" else m.date
                            Text(
                                text = dateTimeLabel,
                                color = WinterArcColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                            if (m.isBaseline) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = WinterArcColors.Primary,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = "DAY 1 BASELINE",
                                        color = WinterArcColors.OnPrimary,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            } else if (m.isFastedMorning) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "FASTED",
                                    color = WinterArcColors.Primary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.8.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        val parts = buildList {
                            m.weightKg?.let { add("${String.format(Locale.US, "%.1f", it)} kg") }
                            m.navelWaistCm?.let { add("Navel ${String.format(Locale.US, "%.1f", it)} cm") }
                            m.naturalWaistCm?.let { add("Nat ${String.format(Locale.US, "%.1f", it)} cm") }
                            m.hipsCm?.let { add("Hips ${String.format(Locale.US, "%.1f", it)}") }
                            m.shouldersCm?.let { add("Shld ${String.format(Locale.US, "%.1f", it)}") }
                            m.chestCm?.let { add("Chest ${String.format(Locale.US, "%.1f", it)}") }
                            m.neckCm?.let { add("Neck ${String.format(Locale.US, "%.1f", it)}") }
                            m.thighCm?.let { add("Thigh ${String.format(Locale.US, "%.1f", it)}") }
                            m.bicepCm?.let { add("Bicep ${String.format(Locale.US, "%.1f", it)}") }
                            m.forearmCm?.let { add("Forearm ${String.format(Locale.US, "%.1f", it)}") }
                        }
                        Text(
                            text = parts.joinToString(" • ").ifEmpty { "No values" },
                            color = WinterArcColors.TextSecondary,
                            fontSize = 12.sp,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                    if (!m.isBaseline) {
                        IconButton(onClick = { viewModel.deleteMeasurement(m.id) }) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Delete",
                                tint = WinterArcColors.TextMuted
                            )
                        }
                    }
                }
            }
        }
    }

        // Sticky Floating Date Range Selector at Top
        StickyFloatingDateRangeBar(
            timeframe = graphTimeframe,
            rangeLabel = visibleRangeLabel,
            accentColor = themeAccent,
            onAccentColor = themeOnAccent,
            onSelectTimeframe = { graphTimeframe = it },
            onPrevious = {
                scope.launch {
                    val jumpItems = if (graphTimeframe == SharedGraphTimeframe.WEEK) 3 else 6
                    val target = (sharedBodyScrollState.value - (jumpItems * pointSpacingPx).roundToInt()).coerceAtLeast(0)
                    sharedBodyScrollState.animateScrollTo(target)
                }
            },
            onNext = {
                scope.launch {
                    val jumpItems = if (graphTimeframe == SharedGraphTimeframe.WEEK) 3 else 6
                    val target = (sharedBodyScrollState.value + (jumpItems * pointSpacingPx).roundToInt())
                        .coerceAtMost(sharedBodyScrollState.maxValue)
                    sharedBodyScrollState.animateScrollTo(target)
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

    if (showLogSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showLogSheet = false },
            sheetState = sheetState,
            containerColor = WinterArcColors.SurfaceContainer,
            contentColor = WinterArcColors.TextPrimary
        ) {
            LogMeasurementSheetContent(
                selectedDateStr = state.selectedDate.toString(),
                latest = latest,
                onSave = { entity ->
                    viewModel.addMeasurement(entity)
                    showLogSheet = false
                }
            )
        }
    }
}

@Composable
private fun LogMeasurementSheetContent(
    selectedDateStr: String,
    latest: MeasurementEntity?,
    onSave: (MeasurementEntity) -> Unit
) {
    var weightInput by remember { mutableStateOf("") }
    var navelInput by remember { mutableStateOf("") }
    var naturalWaistInput by remember { mutableStateOf("") }
    var hipsInput by remember { mutableStateOf("") }
    var shouldersInput by remember { mutableStateOf("") }
    var chestInput by remember { mutableStateOf("") }
    var neckInput by remember { mutableStateOf("") }
    var thighInput by remember { mutableStateOf("") }
    var bicepInput by remember { mutableStateOf("") }
    var forearmInput by remember { mutableStateOf("") }
    var fastedMorning by remember { mutableStateOf(true) }

    val hasAnyValue = listOf(
        weightInput, navelInput, naturalWaistInput, hipsInput, shouldersInput,
        chestInput, neckInput, thighInput, bicepInput, forearmInput
    ).any { it.toDoubleOrNull() != null }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Text(
            text = "LOG MEASUREMENTS",
            color = WinterArcColors.TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            letterSpacing = 1.4.sp
        )
        Text(
            text = "Fill any metric(s) — date & time recorded automatically",
            color = WinterArcColors.TextSecondary,
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        MeasurementPairRow(
            leftLabel = "Weight (kg)",
            leftValue = weightInput,
            leftHint = latest?.weightKg?.let { "$it" } ?: "",
            onLeftChange = { weightInput = it },
            rightLabel = "Navel Waist (cm)",
            rightValue = navelInput,
            rightHint = latest?.navelWaistCm?.let { "$it" } ?: "",
            onRightChange = { navelInput = it }
        )
        Spacer(modifier = Modifier.height(8.dp))
        MeasurementPairRow(
            leftLabel = "Natural Waist (cm)",
            leftValue = naturalWaistInput,
            leftHint = latest?.naturalWaistCm?.let { "$it" } ?: "",
            onLeftChange = { naturalWaistInput = it },
            rightLabel = "Hips (cm)",
            rightValue = hipsInput,
            rightHint = latest?.hipsCm?.let { "$it" } ?: "",
            onRightChange = { hipsInput = it }
        )
        Spacer(modifier = Modifier.height(8.dp))
        MeasurementPairRow(
            leftLabel = "Shoulders (cm)",
            leftValue = shouldersInput,
            leftHint = latest?.shouldersCm?.let { "$it" } ?: "",
            onLeftChange = { shouldersInput = it },
            rightLabel = "Chest (cm)",
            rightValue = chestInput,
            rightHint = latest?.chestCm?.let { "$it" } ?: "",
            onRightChange = { chestInput = it }
        )
        Spacer(modifier = Modifier.height(8.dp))
        MeasurementPairRow(
            leftLabel = "Neck (cm)",
            leftValue = neckInput,
            leftHint = latest?.neckCm?.let { "$it" } ?: "",
            onLeftChange = { neckInput = it },
            rightLabel = "Thigh (cm)",
            rightValue = thighInput,
            rightHint = latest?.thighCm?.let { "$it" } ?: "",
            onRightChange = { thighInput = it }
        )
        Spacer(modifier = Modifier.height(8.dp))
        MeasurementPairRow(
            leftLabel = "Bicep (cm)",
            leftValue = bicepInput,
            leftHint = latest?.bicepCm?.let { "$it" } ?: "",
            onLeftChange = { bicepInput = it },
            rightLabel = "Forearm (cm)",
            rightValue = forearmInput,
            rightHint = latest?.forearmCm?.let { "$it" } ?: "",
            onRightChange = { forearmInput = it }
        )

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = fastedMorning,
                onCheckedChange = { fastedMorning = it },
                colors = CheckboxDefaults.colors(
                    checkedColor = WinterArcColors.Primary,
                    uncheckedColor = WinterArcColors.TextMuted,
                    checkmarkColor = WinterArcColors.OnPrimary
                )
            )
            Text("Fasted Morning (post-bathroom, pre-breakfast)", color = WinterArcColors.TextPrimary, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                val nowDate = LocalDate.now().toString()
                val nowTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
                onSave(
                    MeasurementEntity(
                        date = nowDate,
                        loggedAtTime = nowTime,
                        isBaseline = false,
                        isFastedMorning = fastedMorning,
                        weightKg = weightInput.toDoubleOrNull(),
                        navelWaistCm = navelInput.toDoubleOrNull(),
                        naturalWaistCm = naturalWaistInput.toDoubleOrNull(),
                        hipsCm = hipsInput.toDoubleOrNull(),
                        shouldersCm = shouldersInput.toDoubleOrNull(),
                        chestCm = chestInput.toDoubleOrNull(),
                        neckCm = neckInput.toDoubleOrNull(),
                        thighCm = thighInput.toDoubleOrNull(),
                        bicepCm = bicepInput.toDoubleOrNull(),
                        forearmCm = forearmInput.toDoubleOrNull(),
                        createdAtEpochMillis = System.currentTimeMillis()
                    )
                )
            },
            enabled = hasAnyValue,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WinterArcColors.Primary,
                contentColor = WinterArcColors.OnPrimary
            )
        ) {
            Text("SAVE MEASUREMENT", fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        }
    }
}

@Composable
private fun CheckpointRoadmapCard(
    measurements: List<MeasurementEntity>,
    today: LocalDate
) {
    val formatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US) }
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "roadmapChevron"
    )

    val achievedCount = remember(measurements) {
        WinterArcConstants.CHECKPOINTS.count { cp ->
            val actualNavel = measurements
                .filter {
                    val d = runCatching { LocalDate.parse(it.date) }.getOrNull()
                    d != null && !d.isAfter(cp.date) && !it.isBaseline
                }
                .lastOrNull { it.navelWaistCm != null }
                ?.navelWaistCm
            actualNavel != null && actualNavel <= cp.targetNavelCm
        }
    }

    ArcCard(cornerRadius = 20.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isExpanded = !isExpanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = WinterArcColors.Primary,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "CHECKPOINT ROADMAP",
                        color = WinterArcColors.OnPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$achievedCount / ${WinterArcConstants.CHECKPOINTS.size} hit",
                    color = WinterArcColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                tint = WinterArcColors.TextSecondary,
                modifier = Modifier.rotate(chevronRotation)
            )
        }

        AnimatedVisibility(visible = isExpanded) {
            Column {
                Spacer(modifier = Modifier.height(12.dp))
                WinterArcConstants.CHECKPOINTS.forEachIndexed { index, cp ->
            val onOrBefore = measurements.filter {
                val d = runCatching { LocalDate.parse(it.date) }.getOrNull()
                d != null && !d.isAfter(cp.date) && !it.isBaseline
            }
            val actualNavel = onOrBefore.lastOrNull { it.navelWaistCm != null }?.navelWaistCm
            val actualWeight = onOrBefore.lastOrNull { it.weightKg != null }?.weightKg
            val achieved = actualNavel != null && actualNavel <= cp.targetNavelCm

            Surface(
                color = WinterArcColors.SurfaceLowest.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (achieved) WinterArcColors.Primary.copy(alpha = 0.65f) else WinterArcColors.Border
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (achieved) Icons.Default.CheckCircle else Icons.Default.Flag,
                            contentDescription = null,
                            tint = if (achieved) Color(0xFF22C55E) else WinterArcColors.Primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${cp.label} • Day ${cp.dayNumber}",
                                color = WinterArcColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = cp.date.format(formatter),
                                color = WinterArcColors.TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${cp.targetNavelCm} cm • ${cp.targetWeightKg} kg",
                            color = WinterArcColors.Primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                        Text(
                            text = if (actualNavel != null || actualWeight != null) {
                                val nStr = actualNavel?.let { "$it cm" } ?: "—"
                                val wStr = actualWeight?.let { "$it kg" } ?: "—"
                                "Actual: $nStr • $wStr"
                            } else {
                                "Pending"
                            },
                            color = WinterArcColors.TextSecondary,
                            fontSize = 11.sp,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }
            }
                    if (index < WinterArcConstants.CHECKPOINTS.lastIndex) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonTableCard(
    baseline: MeasurementEntity,
    latest: MeasurementEntity
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "comparisonChevron"
    )
    data class RowSpec(val label: String, val unit: String, val baseVal: Double?, val latestVal: Double?, val lowerIsBetter: Boolean)

    val rows = listOf(
        RowSpec("Weight", "kg", baseline.weightKg, latest.weightKg, true),
        RowSpec("Navel Waist", "cm", baseline.navelWaistCm, latest.navelWaistCm, true),
        RowSpec("Natural Waist", "cm", baseline.naturalWaistCm, latest.naturalWaistCm, true),
        RowSpec("Hips", "cm", baseline.hipsCm, latest.hipsCm, true),
        RowSpec("Shoulders", "cm", baseline.shouldersCm, latest.shouldersCm, false),
        RowSpec("Chest", "cm", baseline.chestCm, latest.chestCm, false),
        RowSpec("Neck", "cm", baseline.neckCm, latest.neckCm, false),
        RowSpec("Thigh", "cm", baseline.thighCm, latest.thighCm, false),
        RowSpec("Bicep", "cm", baseline.bicepCm, latest.bicepCm, false),
        RowSpec("Forearm", "cm", baseline.forearmCm, latest.forearmCm, false)
    )

    val summaryWeight = latest.weightKg?.let { "${String.format(Locale.US, "%.1f", it)} kg" } ?: "—"
    val summaryWaist = latest.navelWaistCm?.let { "${String.format(Locale.US, "%.1f", it)} cm" } ?: "—"

    ArcCard(cornerRadius = 20.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isExpanded = !isExpanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = WinterArcColors.Primary,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "DAY 1 VS. LATEST",
                        color = WinterArcColors.OnPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$summaryWeight • $summaryWaist",
                    color = WinterArcColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                tint = WinterArcColors.TextSecondary,
                modifier = Modifier.rotate(chevronRotation)
            )
        }

        AnimatedVisibility(visible = isExpanded) {
            Column {
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("METRIC", color = WinterArcColors.TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f))
                    Text("DAY 1", color = WinterArcColors.TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("LATEST", color = WinterArcColors.TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("DELTA", color = WinterArcColors.TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.9f))
                }
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = WinterArcColors.Border)

                rows.forEach { r ->
                    val baseVal = r.baseVal
                    val latestVal = r.latestVal
                    val delta = if (baseVal != null && latestVal != null) latestVal - baseVal else null
                    val deltaStr = when {
                        delta == null -> "—"
                        delta > 0.001 -> "+${String.format(Locale.US, "%.1f", delta)}"
                        delta < -0.001 -> String.format(Locale.US, "%.1f", delta)
                        else -> "0.0"
                    }
                    val deltaColor = when {
                        delta == null || abs(delta) < 0.05 -> WinterArcColors.TextMuted
                        (r.lowerIsBetter && delta < 0) || (!r.lowerIsBetter && delta > 0) -> Color(0xFF22C55E)
                        else -> Color(0xFFF87171)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(r.label, color = WinterArcColors.TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1.4f))
                        Text(baseVal?.let { "$it ${r.unit}" } ?: "—", color = WinterArcColors.TextSecondary, fontSize = 12.sp, style = TextStyle(fontFeatureSettings = "tnum"), modifier = Modifier.weight(1f))
                        Text(latestVal?.let { "$it ${r.unit}" } ?: "—", color = WinterArcColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, style = TextStyle(fontFeatureSettings = "tnum"), modifier = Modifier.weight(1f))
                        Text(deltaStr, color = deltaColor, fontSize = 12.sp, fontWeight = FontWeight.Bold, style = TextStyle(fontFeatureSettings = "tnum"), modifier = Modifier.weight(0.9f))
                    }
                    HorizontalDivider(color = WinterArcColors.Border.copy(alpha = 0.45f))
                }
            }
        }
    }
}

@Composable
private fun MeasurementPairRow(
    leftLabel: String,
    leftValue: String,
    leftHint: String = "",
    onLeftChange: (String) -> Unit,
    rightLabel: String,
    rightValue: String,
    rightHint: String = "",
    onRightChange: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MeasurementField(
            label = leftLabel,
            value = leftValue,
            hint = leftHint,
            onValueChange = onLeftChange,
            modifier = Modifier.weight(1f)
        )
        MeasurementField(
            label = rightLabel,
            value = rightValue,
            hint = rightHint,
            onValueChange = onRightChange,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MeasurementField(
    label: String,
    value: String,
    hint: String = "",
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            val filtered = raw.filter { it.isDigit() || it == '.' }
            onValueChange(filtered)
        },
        label = { Text(label, fontSize = 11.sp) },
        placeholder = if (hint.isNotEmpty()) {
            { Text(hint, color = WinterArcColors.TextMuted, fontSize = 12.sp) }
        } else null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = WinterArcColors.Primary,
            unfocusedBorderColor = WinterArcColors.Border,
            focusedTextColor = WinterArcColors.TextPrimary,
            unfocusedTextColor = WinterArcColors.TextPrimary
        ),
        modifier = modifier
    )
}


private data class BodyMetricGraphSpec(
    val title: String,
    val unit: String,
    val extractor: (MeasurementEntity) -> Double?
)

@Composable
private fun BodyMetricGraphCard(
    spec: BodyMetricGraphSpec,
    measurements: List<MeasurementEntity>,
    allDates: List<LocalDate>,
    pointSpacing: androidx.compose.ui.unit.Dp,
    scrollState: ScrollState,
    shortDateFmt: DateTimeFormatter,
    tapDateFmt: DateTimeFormatter
) {
    val valueByDate = remember(measurements, spec.title) {
        val map = linkedMapOf<LocalDate, Double>()
        measurements.sortedBy { it.date }.forEach { m ->
            val value = spec.extractor(m) ?: return@forEach
            val date = runCatching { LocalDate.parse(m.date) }.getOrNull() ?: return@forEach
            map[date] = value
        }
        map
    }
    val nonNullPoints = remember(valueByDate) {
        valueByDate.entries.map { it.key to it.value }
    }

    var selectedReadout by remember(spec.title) { mutableStateOf<HeaderReadout?>(null) }
    val latestVal = nonNullPoints.lastOrNull()?.second
    val latestDeltaStr = remember(nonNullPoints) {
        if (nonNullPoints.size >= 2) {
            val diff = nonNullPoints.last().second - nonNullPoints[nonNullPoints.lastIndex - 1].second
            val sign = if (diff >= 0) "+" else ""
            "$sign${String.format(Locale.US, "%.1f", diff)} ${spec.unit} vs prev"
        } else {
            "Latest logged"
        }
    }

    ArcCard(cornerRadius = 20.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = spec.title,
                color = WinterArcColors.TextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                modifier = Modifier.weight(1f)
            )
            GraphHeaderReadout(
                readout = selectedReadout,
                defaultPrimary = latestVal?.let { "${String.format(Locale.US, "%.1f", it)} ${spec.unit}" } ?: "—",
                defaultSecondary = if (latestVal != null) latestDeltaStr else "No logs",
                defaultColor = WinterArcColors.Primary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (nonNullPoints.isEmpty() || allDates.isEmpty()) {
            Text("No logs for ${spec.title.lowercase(Locale.US)} yet", color = WinterArcColors.TextMuted, fontSize = 12.sp)
        } else {
            val totalWidth = maxOf(320.dp, pointSpacing * (allDates.size - 1).coerceAtLeast(1) + 40.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
            ) {
                val values = nonNullPoints.map { it.second }
                val minVal = (values.minOrNull() ?: 0.0).toFloat() - 0.8f
                val maxVal = (values.maxOrNull() ?: 10.0).toFloat() + 0.8f
                val range = (maxVal - minVal).coerceAtLeast(1f)

                Canvas(
                    modifier = Modifier
                        .width(totalWidth)
                        .height(108.dp)
                        .pointerInput(allDates, valueByDate) {
                            detectTapGestures { tapOffset ->
                                val padH = 20.dp.toPx()
                                val w = size.width - padH * 2
                                val count = allDates.size
                                val stepX = if (count > 1) w / (count - 1) else 0f
                                val validIndices = allDates.indices.filter { valueByDate[allDates[it]] != null }
                                val nearestIdx = validIndices.minByOrNull { idx ->
                                    val x = if (count > 1) padH + idx * stepX else size.width / 2f
                                    abs(x - tapOffset.x)
                                }
                                if (nearestIdx != null) {
                                    val tappedDate = allDates[nearestIdx]
                                    val tappedVal = valueByDate[tappedDate]!!
                                    val x = if (count > 1) padH + nearestIdx * stepX else size.width / 2f
                                    if (abs(x - tapOffset.x) <= 32.dp.toPx()) {
                                        val globalIdx = nonNullPoints.indexOfFirst { it.first == tappedDate }
                                        val prev = if (globalIdx > 0) nonNullPoints[globalIdx - 1].second else null
                                        val deltaStr = prev?.let {
                                            val diff = tappedVal - it
                                            val sign = if (diff >= 0) "+" else ""
                                            "$sign${String.format(Locale.US, "%.1f", diff)} ${spec.unit} vs prev"
                                        } ?: "First entry"
                                        val nextReadout = HeaderReadout(
                                            id = tappedDate.toString(),
                                            primaryText = "${tappedDate.format(tapDateFmt)} · ${String.format(Locale.US, "%.1f", tappedVal)} ${spec.unit}",
                                            secondaryText = deltaStr,
                                            secondaryColor = WinterArcColors.Primary
                                        )
                                        selectedReadout = if (selectedReadout?.id == nextReadout.id) null else nextReadout
                                    } else {
                                        selectedReadout = null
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

                    val count = allDates.size
                    val stepX = if (count > 1) w / (count - 1) else 0f
                    val path = Path()
                    var started = false

                    allDates.forEachIndexed { idx, date ->
                        val v = valueByDate[date] ?: return@forEachIndexed
                        val x = if (count > 1) padH + idx * stepX else size.width / 2f
                        val y = yFor(v)
                        if (!started) {
                            path.moveTo(x, y)
                            started = true
                        } else {
                            path.lineTo(x, y)
                        }
                        val isSelected = date.toString() == selectedReadout?.id
                        drawCircle(
                            color = if (isSelected) Color.White else WinterArcColors.Primary,
                            radius = if (isSelected) 6.dp.toPx() else 4.5.dp.toPx(),
                            center = Offset(x, y)
                        )
                    }

                    if (nonNullPoints.size > 1) {
                        drawPath(
                            path = path,
                            color = WinterArcColors.Primary,
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .width(totalWidth)
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    allDates.forEach { date ->
                        val isSelected = date.toString() == selectedReadout?.id
                        Text(
                            text = date.format(shortDateFmt),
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
    }
}
