package com.winterarc101.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleanHands
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EggAlt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NoFood
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PhonelinkOff
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SportsMartialArts
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.res.painterResource
import com.winterarc101.app.R
import com.winterarc101.app.data.local.entity.CustomGoalEntity
import com.winterarc101.app.data.local.entity.CustomGoalLogEntity
import com.winterarc101.app.data.local.entity.DailyLogEntity
import com.winterarc101.app.data.model.WinterArcConstants
import com.winterarc101.app.domain.ArcTimeUtils
import com.winterarc101.app.domain.BodyMetricsCalculator
import com.winterarc101.app.domain.WeeklyCoreBreakdown
import com.winterarc101.app.ui.CoreExerciseType
import com.winterarc101.app.ui.CustomGoalItemState
import com.winterarc101.app.ui.MainViewModel
import com.winterarc101.app.ui.WinterArcUiState
import com.winterarc101.app.ui.components.AnimatedCompletionTick
import com.winterarc101.app.ui.components.AnimatedStreakFlame
import com.winterarc101.app.ui.components.ArcCard
import com.winterarc101.app.ui.components.CircularIconGauge
import com.winterarc101.app.ui.components.DailyCompletionRing
import com.winterarc101.app.ui.components.LitCardVariant
import com.winterarc101.app.ui.components.MonochromeProgressLine
import com.winterarc101.app.ui.components.RollingCounterText
import com.winterarc101.app.ui.components.StaggeredEntrance
import com.winterarc101.app.ui.components.tactilePress
import com.winterarc101.app.ui.theme.WinterArcColors
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

internal enum class MetricSheetTarget {
    CALORIES,
    PROTEIN,
    STEPS,
    SLEEP,
    CORE,
    WORKOUTS,
    MEDS
}

internal enum class GoalNoteTarget(val key: String, val title: String) {
    CALORIES("CALORIES", "CALORIES NOTE"),
    PROTEIN("PROTEIN", "PROTEIN NOTE"),
    STEPS("STEPS", "STEPS NOTE"),
    SLEEP("SLEEP", "SLEEP NOTE"),
    CORE("CORE", "DIRECT CORE NOTE"),
    WORKOUTS("WORKOUTS", "WORKOUTS NOTE"),
    MEDS("MEDS", "MEDS NOTE")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: WinterArcUiState,
    viewModel: MainViewModel,
    contentPadding: PaddingValues,
    hiddenGoalCard: GoalDetailType? = null,
    sharedCardBounds: MutableMap<GoalDetailType, Rect>? = null,
    onOpenGoalDetail: (GoalDetailType, Rect?) -> Unit = { _, _ -> }
) {
    val haptics = LocalHapticFeedback.current
    val cardBounds = sharedCardBounds ?: remember { mutableStateMapOf<GoalDetailType, Rect>() }
    val log = state.selectedLog
    val status = state.selectedTargetStatus
    val examMode = log.isExamMode
    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US) }
    val intFormat = remember { NumberFormat.getIntegerInstance(Locale.US) }

    val calMin = if (examMode) WinterArcConstants.EXAM_CALORIES_MIN else WinterArcConstants.NORMAL_CALORIES_MIN
    val calMax = if (examMode) WinterArcConstants.EXAM_CALORIES_MAX else WinterArcConstants.NORMAL_CALORIES_MAX
    val sleepMin = if (examMode) WinterArcConstants.EXAM_SLEEP_MIN_HOURS else WinterArcConstants.NORMAL_SLEEP_MIN_HOURS

    val examRed = Color(0xFFEF4444)
    val themeAccent by animateColorAsState(
        targetValue = if (examMode) examRed else WinterArcColors.Primary,
        animationSpec = tween(durationMillis = 450),
        label = "themeAccent"
    )
    val themeOnAccent by animateColorAsState(
        targetValue = if (examMode) Color.White else WinterArcColors.OnPrimary,
        animationSpec = tween(durationMillis = 450),
        label = "themeOnAccent"
    )

    var activeSheet by remember { mutableStateOf<MetricSheetTarget?>(null) }
    var activeCustomGoalSheet by remember { mutableStateOf<CustomGoalItemState?>(null) }
    var showCalendarSheet by remember { mutableStateOf(false) }
    var highlightIncompleteNonce by remember { mutableIntStateOf(0) }
    var highlightIncomplete by remember { mutableStateOf(false) }

    LaunchedEffect(highlightIncompleteNonce) {
        if (highlightIncompleteNonce > 0) {
            highlightIncomplete = true
            delay(2200)
            highlightIncomplete = false
        }
    }

    val highlightBorderColor = Color(0xFFF59E0B)

    val totalArcDays = WinterArcConstants.TOTAL_DAYS
    val selectedPageIndex = (state.currentDayNumber - 1).coerceIn(0, totalArcDays - 1)
    val pagerState = rememberPagerState(
        initialPage = selectedPageIndex,
        pageCount = { totalArcDays }
    )
    val currentSelectedDate by rememberUpdatedState(state.selectedDate)
    var programmaticTargetPage by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(selectedPageIndex) {
        if (!pagerState.isScrollInProgress && pagerState.currentPage != selectedPageIndex) {
            programmaticTargetPage = selectedPageIndex
            pagerState.scrollToPage(selectedPageIndex)
            programmaticTargetPage = null
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                if (programmaticTargetPage == null) {
                    val targetDate = WinterArcConstants.START_DATE.plusDays(page.toLong())
                    if (targetDate != currentSelectedDate) {
                        viewModel.selectDate(targetDate)
                    }
                }
            }
    }

    PullToRefreshBox(
        isRefreshing = state.isHealthConnectSyncing,
        onRefresh = { viewModel.syncHealthConnect(force = true, showFeedback = true) },
        modifier = Modifier
            .fillMaxSize()
            .background(WinterArcColors.AppBackgroundBrush)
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
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val pageDate = WinterArcConstants.START_DATE.plusDays(page.toLong())
            if (pageDate != state.selectedDate) {
                DashboardWireframeContent(
                    pageDate = pageDate,
                    dayNumber = page + 1,
                    daysRemaining = state.daysRemaining,
                    dateFormatter = dateFormatter,
                    themeAccent = themeAccent,
                    contentPadding = contentPadding
                )
            } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top App Header (Left: WINTER ARC 101 + Day X / 101 | Right: DAYS LEFT badge)
            item {
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.wark_logo),
                                    contentDescription = "WArk Logo",
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                )
                                Text(
                                    text = "WINTER ARC 101",
                                    color = themeAccent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                RollingCounterText(
                                    text = "Day ${state.currentDayNumber}",
                                    color = WinterArcColors.TextPrimary,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = " / ${WinterArcConstants.TOTAL_DAYS}",
                                    color = WinterArcColors.TextSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }

                        // Right DAYS LEFT numeric badge
                        Surface(
                            color = WinterArcColors.SurfaceContainerHigh.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, themeAccent.copy(alpha = 0.40f))
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "DAYS LEFT",
                                    color = WinterArcColors.TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = state.daysRemaining.toString(),
                                    color = themeAccent,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                        }
                    }
            }

            // Date Selector Bar with Bottom Progress Track
            item {
                ArcCard(
                        litVariant = LitCardVariant.DEFAULT,
                        cornerRadius = 20.dp,
                        contentPadding = 0.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { viewModel.stepSelectedDate(-1) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous day",
                                    tint = WinterArcColors.TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showCalendarSheet = true }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = "Open calendar",
                                    tint = themeAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = state.selectedDate.format(dateFormatter).uppercase(Locale.US),
                                    color = WinterArcColors.TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.8.sp
                                )
                            }
                            IconButton(
                                onClick = { viewModel.stepSelectedDate(1) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next day",
                                    tint = WinterArcColors.TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        val arcProgress = (state.currentDayNumber.toFloat() / WinterArcConstants.TOTAL_DAYS.toFloat())
                            .coerceIn(0f, 1f)
                        MonochromeProgressLine(
                            progress = arcProgress,
                            trackColor = WinterArcColors.SurfaceLowest,
                            fillColor = themeAccent,
                            height = 2.dp
                        )
                    }
            }

            // Daily Completion Summary Card (Ring + Text + Animated Fire on Far Right)
            item {
                val fireLit = state.mandatoryCompletedCount >= 1
                    ArcCard(
                        litVariant = LitCardVariant.DEFAULT,
                        cornerRadius = 20.dp,
                        contentPadding = 14.dp,
                        onClick = { highlightIncompleteNonce++ }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            DailyCompletionRing(
                                completed = state.mandatoryCompletedCount,
                                total = state.mandatoryTotalCount,
                                ringColor = themeAccent
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "DAILY COMPLETION",
                                    color = WinterArcColors.TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (state.mandatoryCompletedCount >= state.mandatoryTotalCount) {
                                        "All ${state.mandatoryTotalCount} targets hit"
                                    } else {
                                        "${(state.mandatoryTotalCount - state.mandatoryCompletedCount).coerceAtLeast(0)} remaining"
                                    },
                                    color = WinterArcColors.TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            // Large Animated Fire on Far Right (no border/bubble, day count underneath)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(end = 2.dp)
                            ) {
                                AnimatedStreakFlame(lit = fireLit, size = 40.dp)
                                RollingCounterText(
                                    text = "${state.streakDays}d",
                                    color = if (fireLit) WinterArcColors.OnTertiaryContainer else WinterArcColors.TextMuted,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
            }

            // 2-Column Metric Grid (2x3): Row 1 (Calories | Protein)
            item {
                val remaining = calMax - log.calories
                    val isOver = remaining < 0
                    val calProgress = (remaining.toFloat() / calMax.toFloat()).coerceIn(0f, 1f)
                    val calPrimaryText = if (isOver) {
                        "${intFormat.format(-remaining)} over"
                    } else {
                        "${intFormat.format(remaining)} left"
                    }
                    val calPillText = if (examMode) {
                        "EXAM • ${intFormat.format(log.calories)} / ${intFormat.format(calMax)} kcal"
                    } else {
                        "${intFormat.format(log.calories)} / ${intFormat.format(calMax)} kcal"
                    }

                    val proteinTarget = if (examMode) {
                        WinterArcConstants.EXAM_PROTEIN_MIN_GRAMS
                    } else {
                        WinterArcConstants.PROTEIN_MIN_GRAMS
                    }
                    val proteinRedCut = if (examMode) 40.0 else 60.0
                    val proteinOrangeCut = if (examMode) 50.0 else 70.0
                    val proteinYellowCut = if (examMode) 60.0 else 80.0
                    val targetProteinColor = when {
                        log.proteinGrams < proteinRedCut -> Color(0xFFF87171)
                        log.proteinGrams < proteinOrangeCut -> Color(0xFFFB923C)
                        log.proteinGrams < proteinYellowCut -> Color(0xFFEAB308)
                        else -> Color(0xFF22C55E)
                    }
                    val animatedProteinColor by animateColorAsState(
                        targetValue = targetProteinColor,
                        animationSpec = tween(durationMillis = 450),
                        label = "proteinRingColor"
                    )
                    val proteinVariant = when {
                        log.proteinGrams < proteinRedCut -> LitCardVariant.CORAL
                        log.proteinGrams < proteinOrangeCut -> LitCardVariant.ORANGE
                        log.proteinGrams < proteinYellowCut -> LitCardVariant.YELLOW
                        else -> LitCardVariant.GREEN
                    }
                    val proteinAccent = targetProteinColor
                    val completeVariant = if (examMode) LitCardVariant.EXAM_COMPLETE else LitCardVariant.COMPLETE

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val calHighlighted = highlightIncomplete && !status.caloriesHit
                        val calScale by animateFloatAsState(
                            targetValue = if (calHighlighted) 1.025f else 1f,
                            animationSpec = tween(250),
                            label = "calScale"
                        )
                        StitchMetricCard(
                            title = "CALORIES",
                            icon = Icons.Default.LocalFireDepartment,
                            progress = calProgress,
                            primaryValue = calPrimaryText,
                            unitOrTarget = "",
                            bottomChipText = calPillText,
                            bottomChipPrimaryColor = status.caloriesHit,
                            isCompleted = status.caloriesHit,
                            pillColor = themeAccent,
                            pillTextColor = themeOnAccent,
                            dashedBorder = examMode && !status.caloriesHit,
                            litVariantOverride = when {
                                status.caloriesHit -> completeVariant
                                calHighlighted -> LitCardVariant.ORANGE
                                isOver || examMode -> LitCardVariant.CORAL
                                else -> LitCardVariant.DEFAULT
                            },
                            borderColorOverride = when {
                                calHighlighted -> highlightBorderColor
                                status.caloriesHit -> themeAccent.copy(alpha = 0.85f)
                                isOver || examMode -> examRed.copy(alpha = 0.72f)
                                else -> WinterArcColors.Border
                            },
                            accentTintOverride = if (isOver || examMode) examRed else themeAccent,
                            hasNote = state.selectedGoalNotes.containsKey(GoalNoteTarget.CALORIES.key),
                            ringColor = if (isOver || examMode) examRed else themeAccent,
                            statusIcon = when {
                                status.caloriesHit -> Icons.Default.Check
                                isOver -> Icons.Default.PriorityHigh
                                else -> null
                            },
                            onClick = { activeSheet = MetricSheetTarget.CALORIES },
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenGoalDetail(GoalDetailType.CALORIES, cardBounds[GoalDetailType.CALORIES])
                            },
                            modifier = Modifier
                                .weight(1f)
                                .onGloballyPositioned { cardBounds[GoalDetailType.CALORIES] = it.boundsInRoot() }
                                .alpha(if (hiddenGoalCard == GoalDetailType.CALORIES) 0f else 1f)
                                .graphicsLayer { scaleX = calScale; scaleY = calScale }
                        )

                        val proHighlighted = highlightIncomplete && !status.proteinHit
                        val proScale by animateFloatAsState(
                            targetValue = if (proHighlighted) 1.025f else 1f,
                            animationSpec = tween(250),
                            label = "proScale"
                        )
                        StitchMetricCard(
                            title = "PROTEIN",
                            icon = Icons.Default.EggAlt,
                            progress = (log.proteinGrams.toFloat() / proteinTarget.toFloat()).coerceIn(0f, 1f),
                            primaryValue = "${formatProtein(log.proteinGrams)}g",
                            unitOrTarget = "/ ${proteinTarget}g",
                            bottomChipText = when {
                                log.proteinGrams >= proteinYellowCut -> "Hit"
                                log.proteinGrams >= proteinOrangeCut -> "Close"
                                log.proteinGrams >= proteinRedCut -> "Fair"
                                else -> "Low"
                            },
                            bottomChipPrimaryColor = status.proteinHit,
                            isCompleted = status.proteinHit,
                            pillColor = themeAccent,
                            pillTextColor = themeOnAccent,
                            litVariantOverride = if (proHighlighted) LitCardVariant.ORANGE else proteinVariant,
                            borderColorOverride = if (proHighlighted) highlightBorderColor else proteinAccent.copy(alpha = if (status.proteinHit) 0.75f else 0.42f),
                            accentTintOverride = animatedProteinColor,
                            hasNote = state.selectedGoalNotes.containsKey(GoalNoteTarget.PROTEIN.key),
                            ringColor = animatedProteinColor,
                            statusIcon = when {
                                status.proteinHit -> Icons.Default.Check
                                log.proteinGrams < proteinRedCut -> Icons.Default.PriorityHigh
                                else -> null
                            },
                            onClick = { activeSheet = MetricSheetTarget.PROTEIN },
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenGoalDetail(GoalDetailType.PROTEIN, cardBounds[GoalDetailType.PROTEIN])
                            },
                            modifier = Modifier
                                .weight(1f)
                                .onGloballyPositioned { cardBounds[GoalDetailType.PROTEIN] = it.boundsInRoot() }
                                .alpha(if (hiddenGoalCard == GoalDetailType.PROTEIN) 0f else 1f)
                                .graphicsLayer { scaleX = proScale; scaleY = proScale }
                        )
                    }
            }

            // 2-Column Metric Grid (2x3): Row 2 (Steps | Sleep)
            item {
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val stepsHighlighted = highlightIncomplete && !status.stepsHit
                        val stepsScale by animateFloatAsState(
                            targetValue = if (stepsHighlighted) 1.025f else 1f,
                            animationSpec = tween(250),
                            label = "stepsScale"
                        )
                        val stepsTarget = if (examMode) {
                            WinterArcConstants.EXAM_STEPS_TARGET
                        } else {
                            WinterArcConstants.STEPS_TARGET
                        }
                        StitchMetricCard(
                            title = "STEPS",
                            icon = Icons.Default.DirectionsWalk,
                            progress = (log.steps.toFloat() / stepsTarget.toFloat()).coerceIn(0f, 1f),
                            primaryValue = log.steps.toString(),
                            unitOrTarget = "/ $stepsTarget",
                            bottomChipText = if (examMode) "EXAM • Health Connect" else "Health Connect",
                            bottomChipPrimaryColor = false,
                            isCompleted = status.stepsHit,
                            pillColor = themeAccent,
                            pillTextColor = themeOnAccent,
                            litVariantOverride = when {
                                status.stepsHit -> if (examMode) LitCardVariant.EXAM_COMPLETE else LitCardVariant.COMPLETE
                                stepsHighlighted -> LitCardVariant.ORANGE
                                else -> LitCardVariant.DEFAULT
                            },
                            borderColorOverride = when {
                                stepsHighlighted -> highlightBorderColor
                                status.stepsHit -> themeAccent.copy(alpha = 0.85f)
                                else -> WinterArcColors.Border
                            },
                            accentTintOverride = themeAccent,
                            hasNote = state.selectedGoalNotes.containsKey(GoalNoteTarget.STEPS.key),
                            ringColor = themeAccent,
                            statusIcon = if (status.stepsHit) Icons.Default.Check else Icons.Default.Sync,
                            onClick = { activeSheet = MetricSheetTarget.STEPS },
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenGoalDetail(GoalDetailType.STEPS, cardBounds[GoalDetailType.STEPS])
                            },
                            modifier = Modifier
                                .weight(1f)
                                .onGloballyPositioned { cardBounds[GoalDetailType.STEPS] = it.boundsInRoot() }
                                .alpha(if (hiddenGoalCard == GoalDetailType.STEPS) 0f else 1f)
                                .graphicsLayer { scaleX = stepsScale; scaleY = stepsScale }
                        )

                        val sleepHighlighted = highlightIncomplete && !status.sleepHit
                        val sleepScale by animateFloatAsState(
                            targetValue = if (sleepHighlighted) 1.025f else 1f,
                            animationSpec = tween(250),
                            label = "sleepScale"
                        )
                        StitchMetricCard(
                            title = "SLEEP",
                            icon = Icons.Default.Bedtime,
                            progress = (log.sleepHours / sleepMin).toFloat().coerceIn(0f, 1f),
                            primaryValue = "${String.format(Locale.US, "%.1f", log.sleepHours)}h",
                            unitOrTarget = "/ ${String.format(Locale.US, "%.1f", sleepMin)}h",
                            bottomChipText = when {
                                log.bedtime.isNotBlank() && log.wakeTime.isNotBlank() -> "${log.bedtime} → ${log.wakeTime}"
                                examMode -> "EXAM • 6.0+ hrs"
                                else -> "Tap to log"
                            },
                            bottomChipPrimaryColor = false,
                            isCompleted = status.sleepHit,
                            pillColor = themeAccent,
                            pillTextColor = themeOnAccent,
                            dashedBorder = examMode && !status.sleepHit,
                            litVariantOverride = when {
                                status.sleepHit -> if (examMode) LitCardVariant.EXAM_COMPLETE else LitCardVariant.COMPLETE
                                sleepHighlighted -> LitCardVariant.ORANGE
                                examMode -> LitCardVariant.CORAL
                                else -> LitCardVariant.DEFAULT
                            },
                            borderColorOverride = when {
                                sleepHighlighted -> highlightBorderColor
                                status.sleepHit -> themeAccent.copy(alpha = 0.85f)
                                examMode -> examRed.copy(alpha = 0.72f)
                                else -> WinterArcColors.Border
                            },
                            accentTintOverride = if (examMode) examRed else themeAccent,
                            hasNote = state.selectedGoalNotes.containsKey(GoalNoteTarget.SLEEP.key),
                            ringColor = if (examMode) examRed else themeAccent,
                            statusIcon = if (status.sleepHit) Icons.Default.Check else null,
                            onClick = { activeSheet = MetricSheetTarget.SLEEP },
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenGoalDetail(GoalDetailType.SLEEP, cardBounds[GoalDetailType.SLEEP])
                            },
                            modifier = Modifier
                                .weight(1f)
                                .onGloballyPositioned { cardBounds[GoalDetailType.SLEEP] = it.boundsInRoot() }
                                .alpha(if (hiddenGoalCard == GoalDetailType.SLEEP) 0f else 1f)
                                .graphicsLayer { scaleX = sleepScale; scaleY = sleepScale }
                        )
                    }
            }

            // 2-Column Metric Grid (2x3): Row 3 (Direct Core | Workouts)
            item {
                val absDone = state.weeklyAbsCount >= WinterArcConstants.WEEKLY_ABS_TARGET
                    val breakdown = state.weeklyCoreBreakdown
                    val workoutDone = log.syncedWorkoutCount > 0

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StitchMetricCard(
                            title = "DIRECT CORE",
                            icon = Icons.Default.AccessibilityNew,
                            progress = (state.weeklyAbsCount.toFloat() / WinterArcConstants.WEEKLY_ABS_TARGET.toFloat())
                                .coerceIn(0f, 1f),
                            primaryValue = "${state.weeklyAbsCount}/2",
                            unitOrTarget = "this week",
                            bottomChipText = "D:${breakdown.declineCount} • C:${breakdown.cableCount} • L:${breakdown.legRaiseCount}",
                            bottomChipPrimaryColor = false,
                            isCompleted = absDone,
                            pillColor = themeAccent,
                            pillTextColor = themeOnAccent,
                            litVariantOverride = if (absDone) {
                                if (examMode) LitCardVariant.EXAM_COMPLETE else LitCardVariant.COMPLETE
                            } else LitCardVariant.DEFAULT,
                            borderColorOverride = if (absDone) themeAccent.copy(alpha = 0.85f) else WinterArcColors.Border,
                            accentTintOverride = themeAccent,
                            hasNote = state.selectedGoalNotes.containsKey(GoalNoteTarget.CORE.key),
                            ringColor = themeAccent,
                            statusIcon = if (absDone) Icons.Default.Check else null,
                            onClick = { activeSheet = MetricSheetTarget.CORE },
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenGoalDetail(GoalDetailType.CORE, cardBounds[GoalDetailType.CORE])
                            },
                            modifier = Modifier
                                .weight(1f)
                                .onGloballyPositioned { cardBounds[GoalDetailType.CORE] = it.boundsInRoot() }
                                .alpha(if (hiddenGoalCard == GoalDetailType.CORE) 0f else 1f)
                        )

                        StitchMetricCard(
                            title = "WORKOUTS",
                            icon = Icons.Default.FitnessCenter,
                            progress = if (workoutDone) 1f else 0f,
                            primaryValue = if (workoutDone) "${log.syncedWorkoutMinutes}m" else "0",
                            unitOrTarget = if (workoutDone) "${log.syncedWorkoutCount} session" else "synced",
                            bottomChipText = if (workoutDone && log.syncedWorkoutsSummary.isNotBlank()) {
                                log.syncedWorkoutsSummary
                            } else {
                                "Health Connect"
                            },
                            bottomChipPrimaryColor = false,
                            bottomChipMaxLines = 3,
                            isCompleted = workoutDone,
                            pillColor = themeAccent,
                            pillTextColor = themeOnAccent,
                            litVariantOverride = if (workoutDone) {
                                if (examMode) LitCardVariant.EXAM_COMPLETE else LitCardVariant.COMPLETE
                            } else LitCardVariant.DEFAULT,
                            borderColorOverride = if (workoutDone) themeAccent.copy(alpha = 0.85f) else WinterArcColors.Border,
                            accentTintOverride = themeAccent,
                            hasNote = state.selectedGoalNotes.containsKey(GoalNoteTarget.WORKOUTS.key),
                            ringColor = themeAccent,
                            statusIcon = if (workoutDone) Icons.Default.Check else null,
                            onClick = { activeSheet = MetricSheetTarget.WORKOUTS },
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenGoalDetail(GoalDetailType.WORKOUTS, cardBounds[GoalDetailType.WORKOUTS])
                            },
                            modifier = Modifier
                                .weight(1f)
                                .onGloballyPositioned { cardBounds[GoalDetailType.WORKOUTS] = it.boundsInRoot() }
                                .alpha(if (hiddenGoalCard == GoalDetailType.WORKOUTS) 0f else 1f)
                        )
                    }
            }

            // Wide Optional Meds Card + Cheat Meal Reward
            item {
                val medsCompleteToday = log.medsAfterLunchDone && log.medsAfterDinnerDone
                    val reward = state.medsRewardStatus
                    val medsLitVariant = if (medsCompleteToday) {
                        if (examMode) LitCardVariant.EXAM_COMPLETE else LitCardVariant.COMPLETE
                    } else LitCardVariant.DEFAULT

                    ArcCard(
                        litVariant = medsLitVariant,
                        isCompletedState = medsCompleteToday,
                        borderColor = if (medsCompleteToday) themeAccent.copy(alpha = 0.85f) else WinterArcColors.Border,
                        borderWidth = if (medsCompleteToday) 2.dp else 1.dp,
                        cornerRadius = 20.dp,
                        contentPadding = 14.dp,
                        onClick = { activeSheet = MetricSheetTarget.MEDS }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = themeAccent,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = "MEDS • OPTIONAL",
                                        color = themeOnAccent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                                if (state.selectedGoalNotes.containsKey(GoalNoteTarget.MEDS.key)) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.EditNote,
                                        contentDescription = "Has note",
                                        tint = themeAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Text(
                                text = "${reward.daysTowardNextCheatMeal}/3 DAYS TO CHEAT MEAL",
                                color = WinterArcColors.TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.6.sp,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MedsCheckTile(
                                title = "After Lunch",
                                subtitle = "Afternoon",
                                checked = log.medsAfterLunchDone,
                                accent = themeAccent,
                                onToggle = { viewModel.toggleMedsAfterLunch(!log.medsAfterLunchDone) },
                                modifier = Modifier.weight(1f)
                            )
                            MedsCheckTile(
                                title = "After Dinner",
                                subtitle = "Night",
                                checked = log.medsAfterDinnerDone,
                                accent = themeAccent,
                                onToggle = { viewModel.toggleMedsAfterDinner(!log.medsAfterDinnerDone) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (reward.availableCheatMeals > 0) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                color = Color(0xFF142E3F),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFF22C55E).copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            imageVector = Icons.Default.Restaurant,
                                            contentDescription = "Cheat Meal",
                                            tint = Color(0xFF22C55E),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "CHEAT MEAL UNLOCKED",
                                                color = Color(0xFF22C55E),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.8.sp
                                            )
                                            Text(
                                                text = "${reward.availableCheatMeals} reward(s) ready",
                                                color = WinterArcColors.TextSecondary,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = { viewModel.redeemCheatMeal() },
                                        shape = RoundedCornerShape(999.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF22C55E),
                                            contentColor = Color(0xFF001C3A)
                                        ),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Text("REDEEM", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
            }

            // Scheduled Custom Goals (Configured in Settings)
            if (state.scheduledCustomGoals.isNotEmpty()) {
                val multiCheckboxGoals = state.scheduledCustomGoals.filter {
                    it.goal.goalType == "TASK" && BodyMetricsCalculator.parseCheckboxLabels(it.goal).size > 1
                }
                val gridGoals = state.scheduledCustomGoals.filter {
                    !(it.goal.goalType == "TASK" && BodyMetricsCalculator.parseCheckboxLabels(it.goal).size > 1)
                }

                if (gridGoals.isNotEmpty()) {
                    items(gridGoals.chunked(2).size) { rowIndex ->
                        val pair = gridGoals.chunked(2)[rowIndex]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { itemState ->
                                val noteKey = "CUSTOM_${itemState.goal.id}"
                                val isIncompleteMandatory = itemState.goal.priority == "MANDATORY" && !itemState.isCompleted
                                CustomGoalGridCard(
                                    itemState = itemState,
                                    accent = themeAccent,
                                    onAccent = themeOnAccent,
                                    examMode = examMode,
                                    hasNote = state.selectedGoalNotes.containsKey(noteKey),
                                    highlighted = highlightIncomplete && isIncompleteMandatory,
                                    onToggleTask = {
                                        val nextVal = if (itemState.value >= 1.0) 0.0 else 1.0
                                        viewModel.updateCustomGoalValue(itemState.goal.id, nextVal)
                                    },
                                    onStepCounter = { delta ->
                                        viewModel.stepCustomGoalCounter(itemState.goal.id, delta)
                                    },
                                    onOpenNumericSheet = {
                                        activeCustomGoalSheet = itemState
                                    },
                                    onLongClick = {},
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (multiCheckboxGoals.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            multiCheckboxGoals.forEach { itemState ->
                                val noteKey = "CUSTOM_${itemState.goal.id}"
                                val isIncompleteMandatory = itemState.goal.priority == "MANDATORY" && !itemState.isCompleted
                                CustomMultiCheckboxGoalCard(
                                    itemState = itemState,
                                    accent = themeAccent,
                                    onAccent = themeOnAccent,
                                    examMode = examMode,
                                    hasNote = state.selectedGoalNotes.containsKey(noteKey),
                                    highlighted = highlightIncomplete && isIncompleteMandatory,
                                    onToggleCheckbox = { idx ->
                                        val currentMask = itemState.value.toInt()
                                        val nextMask = currentMask xor (1 shl idx)
                                        viewModel.updateCustomGoalValue(itemState.goal.id, nextMask.toDouble())
                                    },
                                    onLongClick = {}
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Exam Mode Toggle Button
            item {
                val isExam = state.settings.examModeEnabled
                    ArcCard(
                        litVariant = if (isExam) LitCardVariant.EXAM_COMPLETE else LitCardVariant.DEFAULT,
                        borderColor = if (isExam) examRed.copy(alpha = 0.8f) else WinterArcColors.Border,
                        cornerRadius = 20.dp,
                        contentPadding = 14.dp,
                        onClick = { viewModel.toggleExamMode(!isExam) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isExam) "EXAM MODE ACTIVE" else "EXAM MODE",
                                    color = if (isExam) examRed else WinterArcColors.TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )
                                Text(
                                    text = if (isExam) {
                                        "Tap to return to normal Winter Arc targets"
                                    } else {
                                        "Adjusts Protein (60g+), Steps (8k) & Sleep (6.0h+)"
                                    },
                                    color = WinterArcColors.TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Surface(
                                color = if (isExam) examRed else WinterArcColors.PrimaryContainer,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, if (isExam) examRed else WinterArcColors.Primary.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = if (isExam) "ON" else "OFF",
                                    color = if (isExam) Color.White else WinterArcColors.OnPrimaryContainer,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
            }
        }
            }
        }

        val logicalTodayDate = ArcTimeUtils.logicalToday()
        val isFuture = state.selectedDate.isAfter(logicalTodayDate)
        JumpToTodayPill(
            visible = state.selectedDate != logicalTodayDate,
            isFuture = isFuture,
            todayDate = logicalTodayDate,
            accent = themeAccent,
            onClick = { viewModel.selectDate(ArcTimeUtils.logicalToday()) },
            modifier = Modifier
                .align(if (isFuture) Alignment.BottomStart else Alignment.BottomEnd)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = contentPadding.calculateBottomPadding() + 14.dp
                )
        )
    }

    // Custom Goal Centered Dialog (Log + Note)
    activeCustomGoalSheet?.let { customItem ->
        val noteKey = "CUSTOM_${customItem.goal.id}"
        val existingNote = state.selectedGoalNotes[noteKey].orEmpty()
        CenteredNavyDialog(onDismiss = { activeCustomGoalSheet = null }) {
            CustomGoalEditSheetContent(
                itemState = customItem,
                initialNote = existingNote,
                onSave = { newVal, newNote ->
                    viewModel.updateCustomGoalValue(customItem.goal.id, newVal)
                    viewModel.saveGoalNote(noteKey, newNote)
                    activeCustomGoalSheet = null
                }
            )
        }
    }

    // Metric & Goal Centered Dialog (Log + Note)
    activeSheet?.let { target ->
        CenteredNavyDialog(onDismiss = { activeSheet = null }) {
            when (target) {
                MetricSheetTarget.CORE -> {
                    CoreStepperSheetContent(
                        weeklyTotal = state.weeklyAbsCount,
                        breakdown = state.weeklyCoreBreakdown,
                        initialNote = state.selectedGoalNotes[GoalNoteTarget.CORE.key].orEmpty(),
                        onDecrement = { viewModel.decrementCoreExercise(it) },
                        onIncrement = { viewModel.incrementCoreExercise(it) },
                        onSaveNote = { newNote ->
                            viewModel.saveGoalNote(GoalNoteTarget.CORE.key, newNote)
                            activeSheet = null
                        }
                    )
                }
                MetricSheetTarget.STEPS -> {
                    val stepsTarget = if (examMode) WinterArcConstants.EXAM_STEPS_TARGET else WinterArcConstants.STEPS_TARGET
                    ReadOnlyGoalDialogContent(
                        title = "STEPS",
                        summaryLine = "${intFormat.format(log.steps)} / ${intFormat.format(stepsTarget)} steps",
                        subtitle = if (examMode) "Exam Mode • Synced from Health Connect" else "Synced from Health Connect",
                        initialNote = state.selectedGoalNotes[GoalNoteTarget.STEPS.key].orEmpty(),
                        isSyncing = state.isHealthConnectSyncing,
                        onSyncNow = { viewModel.syncHealthConnect(force = true, showFeedback = true) },
                        onSave = { newNote ->
                            viewModel.saveGoalNote(GoalNoteTarget.STEPS.key, newNote)
                            activeSheet = null
                        }
                    )
                }
                MetricSheetTarget.WORKOUTS -> {
                    val workoutText = if (log.syncedWorkoutCount > 0) {
                        "${log.syncedWorkoutCount} session(s) • ${log.syncedWorkoutMinutes}m\n${log.syncedWorkoutsSummary}"
                    } else {
                        "No workouts synced for this day yet"
                    }
                    ReadOnlyGoalDialogContent(
                        title = "WORKOUTS",
                        summaryLine = workoutText,
                        subtitle = "Synced from Health Connect",
                        initialNote = state.selectedGoalNotes[GoalNoteTarget.WORKOUTS.key].orEmpty(),
                        isSyncing = state.isHealthConnectSyncing,
                        onSyncNow = { viewModel.syncHealthConnect(force = true, showFeedback = true) },
                        onSave = { newNote ->
                            viewModel.saveGoalNote(GoalNoteTarget.WORKOUTS.key, newNote)
                            activeSheet = null
                        }
                    )
                }
                MetricSheetTarget.MEDS -> {
                    val lunchStatus = if (log.medsAfterLunchDone) "After Lunch: Done" else "After Lunch: Pending"
                    val dinnerStatus = if (log.medsAfterDinnerDone) "After Dinner: Done" else "After Dinner: Pending"
                    ReadOnlyGoalDialogContent(
                        title = "MEDS • OPTIONAL",
                        summaryLine = "$lunchStatus\n$dinnerStatus",
                        subtitle = "Tap tiles on the dashboard to check off",
                        initialNote = state.selectedGoalNotes[GoalNoteTarget.MEDS.key].orEmpty(),
                        isSyncing = false,
                        onSyncNow = null,
                        onSave = { newNote ->
                            viewModel.saveGoalNote(GoalNoteTarget.MEDS.key, newNote)
                            activeSheet = null
                        }
                    )
                }
                else -> {
                    val noteKey = when (target) {
                        MetricSheetTarget.CALORIES -> GoalNoteTarget.CALORIES.key
                        MetricSheetTarget.PROTEIN -> GoalNoteTarget.PROTEIN.key
                        else -> GoalNoteTarget.SLEEP.key
                    }
                    val proteinHint = if (examMode) {
                        "60g+ Hit • 50–59g Close • 40–49g Fair • <40g Low"
                    } else {
                        "80g+ Hit • 70–79g Close • 60–69g Fair • <60g Low"
                    }
                    MetricEditSheetContent(
                        target = target,
                        currentCalories = log.calories,
                        currentProtein = log.proteinGrams,
                        currentSleep = log.sleepHours,
                        currentBedtime = log.bedtime,
                        currentWakeTime = log.wakeTime,
                        initialNote = state.selectedGoalNotes[noteKey].orEmpty(),
                        calRangeLabel = "$calMin–$calMax kcal (stay at or under $calMax)",
                        proteinHintLabel = proteinHint,
                        sleepTargetLabel = "${String.format(Locale.US, "%.1f", sleepMin)}+ hrs",
                        onSaveCalories = { cal, note ->
                            viewModel.updateCalories(cal)
                            viewModel.saveGoalNote(GoalNoteTarget.CALORIES.key, note)
                            activeSheet = null
                        },
                        onSaveProtein = { pro, note ->
                            viewModel.updateProtein(pro)
                            viewModel.saveGoalNote(GoalNoteTarget.PROTEIN.key, note)
                            activeSheet = null
                        },
                        onSaveSleep = { hrs, bed, wake, note ->
                            viewModel.updateSleep(hrs, bed, wake)
                            viewModel.saveGoalNote(GoalNoteTarget.SLEEP.key, note)
                            activeSheet = null
                        }
                    )
                }
            }
        }
    }

    // Floating Custom Navy Calendar Dialog
    if (showCalendarSheet) {
        Dialog(
            onDismissRequest = { showCalendarSheet = false },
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
                            showCalendarSheet = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StitchMetricCard(
    title: String,
    icon: ImageVector,
    progress: Float,
    primaryValue: String,
    unitOrTarget: String,
    bottomChipText: String,
    bottomChipPrimaryColor: Boolean,
    bottomChipMaxLines: Int = 1,
    isCompleted: Boolean,
    pillColor: Color = WinterArcColors.Primary,
    pillTextColor: Color = WinterArcColors.OnPrimary,
    dashedBorder: Boolean = false,
    litVariantOverride: LitCardVariant? = null,
    borderColorOverride: Color? = null,
    accentTintOverride: Color? = null,
    hasNote: Boolean,
    ringColor: Color,
    statusIcon: ImageVector?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val litVariant = litVariantOverride ?: if (isCompleted) LitCardVariant.COMPLETE else LitCardVariant.DEFAULT
    val borderColor = borderColorOverride ?: if (isCompleted) {
        pillColor.copy(alpha = 0.8f)
    } else {
        WinterArcColors.Border
    }
    val borderWidth = if (isCompleted) 2.dp else 1.dp
    val badgeTint = accentTintOverride ?: pillColor

    ArcCard(
        modifier = modifier,
        litVariant = litVariant,
        isCompletedState = isCompleted,
        dashedBorder = dashedBorder,
        borderColor = borderColor,
        borderWidth = borderWidth,
        contentPadding = 12.dp,
        cornerRadius = 20.dp,
        onClick = onClick,
        onLongClick = onLongClick
    ) {
        // Header: Solid pill + top-right Note / Status circle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = pillColor,
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = title,
                    color = pillTextColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (hasNote) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = "Has note",
                        tint = pillColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                if (statusIcon != null) {
                    Surface(
                        color = badgeTint.copy(alpha = 0.14f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, badgeTint.copy(alpha = 0.32f)),
                        modifier = Modifier.size(20.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isCompleted && statusIcon == Icons.Default.Check) {
                                AnimatedCompletionTick(
                                    completed = true,
                                    tint = badgeTint,
                                    size = 12.dp
                                )
                            } else {
                                Icon(
                                    imageVector = statusIcon,
                                    contentDescription = null,
                                    tint = badgeTint,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Center Circular Gauge with Icon Inside
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            CircularIconGauge(
                progress = progress,
                icon = icon,
                iconTint = ringColor,
                ringColor = ringColor,
                size = 80.dp,
                strokeWidth = 8.5.dp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bottom Value + Unit + Rounded Pill Chip
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                RollingCounterText(
                    text = primaryValue,
                    color = WinterArcColors.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                if (unitOrTarget.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = unitOrTarget,
                        color = WinterArcColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                color = WinterArcColors.SurfaceLowest.copy(alpha = 0.8f),
                shape = RoundedCornerShape(if (bottomChipMaxLines > 1) 12.dp else 999.dp),
                border = BorderStroke(1.dp, WinterArcColors.Border.copy(alpha = 0.5f))
            ) {
                Text(
                    text = bottomChipText,
                    color = if (bottomChipPrimaryColor) badgeTint else WinterArcColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = bottomChipMaxLines,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
internal fun CoreStepperSheetContent(
    weeklyTotal: Int,
    breakdown: WeeklyCoreBreakdown,
    initialNote: String,
    onDecrement: (CoreExerciseType) -> Unit,
    onIncrement: (CoreExerciseType) -> Unit,
    onSaveNote: (String) -> Unit
) {
    val absDone = weeklyTotal >= WinterArcConstants.WEEKLY_ABS_TARGET
    var noteText by remember(initialNote) { mutableStateOf(initialNote) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "DIRECT CORE / ABS",
                    color = WinterArcColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Complete at least 2 of any exercise this week",
                    color = WinterArcColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
            Surface(
                color = if (absDone) WinterArcColors.Primary else WinterArcColors.SurfaceContainerHigh,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "$weeklyTotal / 2",
                    color = if (absDone) WinterArcColors.OnPrimary else WinterArcColors.TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        CoreExerciseStepperRow(
            label = "Decline Crunches",
            count = breakdown.declineCount,
            onDecrement = { onDecrement(CoreExerciseType.DECLINE_CRUNCHES) },
            onIncrement = { onIncrement(CoreExerciseType.DECLINE_CRUNCHES) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        CoreExerciseStepperRow(
            label = "Cable Crunches",
            count = breakdown.cableCount,
            onDecrement = { onDecrement(CoreExerciseType.CABLE_CRUNCHES) },
            onIncrement = { onIncrement(CoreExerciseType.CABLE_CRUNCHES) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        CoreExerciseStepperRow(
            label = "Hanging Leg Raises",
            count = breakdown.legRaiseCount,
            onDecrement = { onDecrement(CoreExerciseType.HANGING_LEG_RAISES) },
            onIncrement = { onIncrement(CoreExerciseType.HANGING_LEG_RAISES) }
        )

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = Color(0xFF243B64))
        Spacer(modifier = Modifier.height(12.dp))
        GoalNoteField(noteText = noteText, onNoteChange = { noteText = it })
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { onSaveNote(noteText) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WinterArcColors.Primary,
                contentColor = WinterArcColors.OnPrimary
            )
        ) {
            Text("SAVE", fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        }
    }
}

@Composable
private fun GoalNoteSheetContent(
    title: String,
    dateLabel: String,
    initialNote: String,
    onSave: (String) -> Unit,
    onClear: () -> Unit
) {
    var noteText by remember(title, dateLabel) { mutableStateOf(initialNote) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Text(
            text = title,
            color = WinterArcColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = dateLabel,
            color = WinterArcColors.TextSecondary,
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = noteText,
            onValueChange = { noteText = it },
            placeholder = { Text("Add a note for this goal...", color = WinterArcColors.TextMuted) },
            minLines = 3,
            maxLines = 6,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = WinterArcColors.Primary,
                unfocusedBorderColor = WinterArcColors.Border,
                focusedTextColor = WinterArcColors.TextPrimary,
                unfocusedTextColor = WinterArcColors.TextPrimary,
                cursorColor = WinterArcColors.Primary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (initialNote.isNotBlank()) {
                OutlinedButton(
                    onClick = onClear,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, WinterArcColors.Border),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WinterArcColors.TextSecondary)
                ) {
                    Text("CLEAR", fontWeight = FontWeight.SemiBold)
                }
            }
            Button(
                onClick = { onSave(noteText) },
                modifier = Modifier
                    .weight(1.5f)
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WinterArcColors.Primary,
                    contentColor = WinterArcColors.OnPrimary
                )
            ) {
                Text("SAVE NOTE", fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MetricEditSheetContent(
    target: MetricSheetTarget,
    currentCalories: Int,
    currentProtein: Double,
    currentSleep: Double,
    currentBedtime: String,
    currentWakeTime: String,
    initialNote: String,
    calRangeLabel: String,
    proteinHintLabel: String,
    sleepTargetLabel: String,
    onSaveCalories: (Int, String) -> Unit,
    onSaveProtein: (Double, String) -> Unit,
    onSaveSleep: (Double, String?, String?, String) -> Unit
) {
    val initialText = when (target) {
        MetricSheetTarget.CALORIES -> if (currentCalories == 0) "" else currentCalories.toString()
        MetricSheetTarget.PROTEIN -> if (currentProtein == 0.0) "" else formatProtein(currentProtein)
        else -> ""
    }
    var valueText by remember(target) { mutableStateOf(initialText) }
    var bedtime by remember(target) { mutableStateOf(currentBedtime.ifBlank { "23:30" }) }
    var wakeTime by remember(target) { mutableStateOf(currentWakeTime.ifBlank { "07:00" }) }
    var noteText by remember(target, initialNote) { mutableStateOf(initialNote) }

    val (title, hint) = when (target) {
        MetricSheetTarget.CALORIES -> "CALORIES EATEN" to "Target: $calRangeLabel"
        MetricSheetTarget.PROTEIN -> "PROTEIN (G)" to proteinHintLabel
        MetricSheetTarget.SLEEP -> "SLEEP" to "Pick Bedtime & Wake Time (Target: $sleepTargetLabel)"
        else -> "" to ""
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            color = WinterArcColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = hint,
            color = WinterArcColors.TextSecondary,
            fontSize = 12.sp
        )

        if (target != MetricSheetTarget.SLEEP) {
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = valueText,
                onValueChange = { raw ->
                    if (target == MetricSheetTarget.PROTEIN) {
                        if (raw.matches(Regex("^\\d*(\\.\\d?)?$"))) {
                            valueText = raw
                        }
                    } else {
                        valueText = raw.filter { it.isDigit() }
                    }
                },
                placeholder = { Text("0", color = WinterArcColors.TextMuted) },
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                    color = WinterArcColors.TextPrimary
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (target == MetricSheetTarget.PROTEIN) KeyboardType.Decimal else KeyboardType.Number
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WinterArcColors.Primary,
                    unfocusedBorderColor = WinterArcColors.Border,
                    focusedTextColor = WinterArcColors.TextPrimary,
                    unfocusedTextColor = WinterArcColors.TextPrimary,
                    cursorColor = WinterArcColors.Primary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Spacer(modifier = Modifier.height(14.dp))
            var pickingBedtime by remember { mutableStateOf(false) }
            var pickingWakeTime by remember { mutableStateOf(false) }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SleepTimeButton(
                    label = "BEDTIME",
                    time24 = bedtime,
                    fallbackLabel = "11:30 PM",
                    onClick = { pickingBedtime = true },
                    modifier = Modifier.weight(1f)
                )
                SleepTimeButton(
                    label = "WAKE TIME",
                    time24 = wakeTime,
                    fallbackLabel = "7:00 AM",
                    onClick = { pickingWakeTime = true },
                    modifier = Modifier.weight(1f)
                )
            }

            val previewHours = BodyMetricsCalculator.calculateOvernightSleepHours(bedtime, wakeTime)
            if (previewHours != null) {
                val totalMins = (previewHours * 60.0).roundToInt()
                val h = totalMins / 60
                val m = totalMins % 60
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = WinterArcColors.SurfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, WinterArcColors.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Calculated: ${String.format(Locale.US, "%.1f", previewHours)}h (${h}h ${m}m)",
                        color = WinterArcColors.Primary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }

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
                                if (isBed) {
                                    bedtime = formatted24
                                } else {
                                    wakeTime = formatted24
                                }
                                pickingBedtime = false
                                pickingWakeTime = false
                            }
                        ) {
                            Text("APPLY", color = Color(0xFF5BA4FF), fontWeight = FontWeight.Bold)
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

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = Color(0xFF243B64))
        Spacer(modifier = Modifier.height(12.dp))
        GoalNoteField(noteText = noteText, onNoteChange = { noteText = it })

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                when (target) {
                    MetricSheetTarget.CALORIES -> onSaveCalories(valueText.toIntOrNull() ?: 0, noteText)
                    MetricSheetTarget.PROTEIN -> onSaveProtein(valueText.toDoubleOrNull() ?: 0.0, noteText)
                    MetricSheetTarget.SLEEP -> {
                        val computed = BodyMetricsCalculator.calculateOvernightSleepHours(bedtime, wakeTime)
                            ?: currentSleep
                        onSaveSleep(computed, bedtime, wakeTime, noteText)
                    }
                    else -> Unit
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WinterArcColors.Primary,
                contentColor = WinterArcColors.OnPrimary
            )
        ) {
            Text(
                text = "SAVE",
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }
    }
}

@Composable
internal fun CustomCalendarSheetContent(
    selectedDate: LocalDate,
    todayDate: LocalDate,
    allLogs: List<DailyLogEntity>,
    customGoals: List<CustomGoalEntity> = emptyList(),
    allCustomGoalLogs: List<CustomGoalLogEntity> = emptyList(),
    accentColor: Color = WinterArcColors.Primary,
    onAccentColor: Color = WinterArcColors.OnPrimary,
    onSelectDate: (LocalDate) -> Unit
) {
    var displayedMonth by remember(selectedDate) { mutableStateOf(YearMonth.from(selectedDate)) }
    val logMap = remember(allLogs) { allLogs.associateBy { it.date } }
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US) }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { displayedMonth = displayedMonth.minusMonths(1) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous month",
                        tint = WinterArcColors.TextPrimary
                    )
                }
                Text(
                    text = displayedMonth.format(monthFormatter).uppercase(Locale.US),
                    color = WinterArcColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp
                )
                IconButton(onClick = { displayedMonth = displayedMonth.plusMonths(1) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next month",
                        tint = WinterArcColors.TextPrimary
                    )
                }
            }

            Surface(
                color = accentColor,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.tactilePress { onSelectDate(todayDate) }
            ) {
                Text(
                    text = "TODAY",
                    color = onAccentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { dayLabel ->
                Text(
                    text = dayLabel,
                    color = WinterArcColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val firstOfMonth = displayedMonth.atDay(1)
        val leadingEmpty = (firstOfMonth.dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7
        val daysInMonth = displayedMonth.lengthOfMonth()
        val totalCells = leadingEmpty + daysInMonth
        val rows = (totalCells + 6) / 7

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (r in 0 until rows) {
                val repDayNum = (r * 7 - leadingEmpty + 1).coerceIn(1, daysInMonth)
                val repDate = displayedMonth.atDay(repDayNum)
                val weekCoreCount = BodyMetricsCalculator.calculateWeeklyAbsCount(allLogs, repDate)
                val weekCoreComplete = weekCoreCount >= WinterArcConstants.WEEKLY_ABS_TARGET

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .then(
                            if (weekCoreComplete) {
                                Modifier
                                    .border(1.5.dp, accentColor, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 3.dp, vertical = 3.dp)
                            } else {
                                Modifier
                            }
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (c in 0 until 7) {
                        val cellIdx = r * 7 + c
                        val dayNum = cellIdx - leadingEmpty + 1
                        if (dayNum in 1..daysInMonth) {
                            val date = displayedMonth.atDay(dayNum)
                            val inArc = !date.isBefore(WinterArcConstants.START_DATE) &&
                                !date.isAfter(WinterArcConstants.GOAL_DATE)
                            val isSelected = date == selectedDate
                            val isToday = date == todayDate
                            val dayLog = logMap[date.toString()]
                            val dayStatus = dayLog?.let { BodyMetricsCalculator.evaluateDailyTargets(it) }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 56.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) accentColor else Color.Transparent)
                                    .then(
                                        if (isToday && !isSelected) {
                                            Modifier.border(1.dp, accentColor, RoundedCornerShape(10.dp))
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable(enabled = inArc) { onSelectDate(date) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = dayNum.toString(),
                                        color = when {
                                            isSelected -> onAccentColor
                                            inArc -> WinterArcColors.TextPrimary
                                            else -> WinterArcColors.TextMuted.copy(alpha = 0.4f)
                                        },
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                    Spacer(modifier = Modifier.height(5.dp))
                                    if (inArc) {
                                        val mandatoryCustomFlags = customGoals
                                            .filter {
                                                it.priority == "MANDATORY" &&
                                                    BodyMetricsCalculator.isCustomGoalScheduledOnDate(it, date)
                                            }
                                            .map { goal ->
                                                BodyMetricsCalculator.evaluateCustomGoalValue(
                                                    goal = goal,
                                                    date = date,
                                                    allCustomLogs = allCustomGoalLogs
                                                ).second
                                            }
                                        val flags = listOf(
                                            dayStatus?.caloriesHit == true,
                                            dayStatus?.proteinHit == true,
                                            dayStatus?.stepsHit == true,
                                            dayStatus?.sleepHit == true
                                        ) + mandatoryCustomFlags
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            flags.chunked(4).forEach { rowFlags ->
                                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    rowFlags.forEach { hit ->
                                                        val dotColor = when {
                                                            isSelected && hit -> onAccentColor
                                                            isSelected && !hit -> onAccentColor.copy(alpha = 0.25f)
                                                            hit -> accentColor
                                                            else -> WinterArcColors.RingTrack
                                                        }
                                                        Box(
                                                            modifier = Modifier
                                                                .size(4.dp)
                                                                .background(dotColor, CircleShape)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CoreExerciseStepperRow(
    label: String,
    count: Int,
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
            color = if (count > 0) WinterArcColors.TextPrimary else WinterArcColors.TextSecondary,
            fontSize = 14.sp,
            fontWeight = if (count > 0) FontWeight.SemiBold else FontWeight.Normal,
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
                    .size(36.dp)
                    .tactilePress(onDecrement)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Decrease $label",
                        tint = if (count > 0) WinterArcColors.TextPrimary else WinterArcColors.TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            RollingCounterText(
                text = count.toString(),
                color = if (count > 0) WinterArcColors.TextPrimary else WinterArcColors.TextMuted,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(24.dp)
            )

            Surface(
                color = WinterArcColors.Primary,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .size(36.dp)
                    .tactilePress(onIncrement)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increase $label",
                        tint = WinterArcColors.OnPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SleepTimeButton(
    label: String,
    time24: String,
    fallbackLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val display = remember(time24) {
        val parts = time24.trim().split(":")
        val h = parts.getOrNull(0)?.toIntOrNull()
        val m = parts.getOrNull(1)?.toIntOrNull()
        if (h != null && m != null && h in 0..23 && m in 0..59) {
            val amPm = if (h < 12) "AM" else "PM"
            val h12 = when {
                h == 0 -> 12
                h > 12 -> h - 12
                else -> h
            }
            String.format(Locale.US, "%d:%02d %s", h12, m, amPm)
        } else {
            "Pick ($fallbackLabel)"
        }
    }

    Surface(
        color = WinterArcColors.SurfaceContainerHigh,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, WinterArcColors.Border),
        modifier = modifier.tactilePress(onClick)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                color = WinterArcColors.TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = display,
                color = WinterArcColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }
    }
}

@Composable
private fun CustomGoalGridCard(
    itemState: CustomGoalItemState,
    accent: Color,
    onAccent: Color,
    examMode: Boolean,
    hasNote: Boolean,
    highlighted: Boolean = false,
    onToggleTask: () -> Unit,
    onStepCounter: (Double) -> Unit,
    onOpenNumericSheet: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goal = itemState.goal
    val completed = itemState.isCompleted
    val icon = remember(goal.title) { resolveCustomGoalIcon(goal.title) }
    val unitSuffix = if (goal.unit.isNotBlank()) " ${goal.unit}" else ""
    val valueStr = formatProtein(itemState.value)
    val targetStr = formatProtein(goal.targetValue)
    val isOptional = goal.priority == "OPTIONAL"
    val highlightColor = Color(0xFFF59E0B)
    val pulseScale by animateFloatAsState(
        targetValue = if (highlighted) 1.025f else 1f,
        animationSpec = tween(250),
        label = "customCardScale"
    )

    val progress = when (goal.goalType) {
        "COUNTDOWN" -> if (goal.targetValue > 0.0) {
            ((goal.targetValue - itemState.value) / goal.targetValue).toFloat().coerceIn(0f, 1f)
        } else 0f
        "COUNTUP", "COUNTER" -> if (goal.targetValue > 0.0) {
            (itemState.value / goal.targetValue).toFloat().coerceIn(0f, 1f)
        } else 0f
        else -> if (completed) 1f else 0f
    }

    if (goal.goalType == "COUNTER") {
        val litVariant = when {
            completed -> if (examMode) LitCardVariant.EXAM_COMPLETE else LitCardVariant.COMPLETE
            highlighted -> LitCardVariant.ORANGE
            else -> LitCardVariant.DEFAULT
        }

        ArcCard(
            modifier = modifier.graphicsLayer { scaleX = pulseScale; scaleY = pulseScale },
            litVariant = litVariant,
            isCompletedState = completed,
            borderColor = when {
                highlighted -> highlightColor
                completed -> accent.copy(alpha = 0.85f)
                else -> WinterArcColors.Border
            },
            borderWidth = if (completed || highlighted) 2.dp else 1.dp,
            contentPadding = 12.dp,
            cornerRadius = 20.dp,
            onLongClick = onLongClick
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = accent, shape = RoundedCornerShape(999.dp)) {
                    Text(
                        text = goal.title.uppercase(Locale.US),
                        color = onAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (hasNote) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = "Has note",
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    if (completed) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.16f))
                                .border(1.dp, accent.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularIconGauge(
                    progress = progress,
                    icon = icon,
                    iconTint = accent,
                    ringColor = accent,
                    size = 76.dp,
                    strokeWidth = 7.5.dp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    RollingCounterText(
                        text = valueStr,
                        color = WinterArcColors.TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = " / $targetStr$unitSuffix",
                        color = WinterArcColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = WinterArcColors.SurfaceContainerHigh,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, WinterArcColors.Border),
                        modifier = Modifier
                            .size(30.dp)
                            .tactilePress { onStepCounter(-1.0) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Decrease ${goal.title}",
                                tint = WinterArcColors.TextPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    if (isOptional) {
                        Text(
                            text = "Optional",
                            color = WinterArcColors.TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Surface(
                        color = accent,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .size(30.dp)
                            .tactilePress { onStepCounter(1.0) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Increase ${goal.title}",
                                tint = onAccent,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val checkboxLabels = remember(goal.checkboxLabels) { BodyMetricsCalculator.parseCheckboxLabels(goal) }
    val (primaryVal, unitOrTarget, chipText) = when (goal.goalType) {
        "COUNTDOWN" -> {
            val rem = goal.targetValue - itemState.value
            if (rem >= 0.0) {
                Triple("${formatProtein(rem)} left", "", "$valueStr/$targetStr$unitSuffix")
            } else {
                Triple("${formatProtein(-rem)} over", "", "$valueStr/$targetStr$unitSuffix")
            }
        }
        "COUNTUP" -> {
            val baseChip = goal.unit.ifBlank { if (completed) "Target hit" else "Tap to log" }
            val fullChip = if (isOptional) "$baseChip • Optional" else baseChip
            Triple(valueStr, "/ $targetStr", fullChip)
        }
        else -> {
            val pendingLabel = if (checkboxLabels.size == 1) checkboxLabels.first() else "Pending"
            Triple(
                if (completed) "Done" else pendingLabel,
                "",
                if (isOptional) "Optional" else if (completed) "Completed" else "Tap to check"
            )
        }
    }

    StitchMetricCard(
        title = goal.title.uppercase(Locale.US),
        icon = icon,
        progress = progress,
        primaryValue = primaryVal,
        unitOrTarget = unitOrTarget,
        bottomChipText = if (isOptional && goal.goalType == "COUNTDOWN") "$chipText • Optional" else chipText,
        bottomChipPrimaryColor = completed,
        isCompleted = completed,
        pillColor = accent,
        pillTextColor = onAccent,
        litVariantOverride = when {
            completed -> if (examMode) LitCardVariant.EXAM_COMPLETE else LitCardVariant.COMPLETE
            highlighted -> LitCardVariant.ORANGE
            else -> LitCardVariant.DEFAULT
        },
        borderColorOverride = when {
            highlighted -> highlightColor
            completed -> accent.copy(alpha = 0.85f)
            else -> WinterArcColors.Border
        },
        accentTintOverride = accent,
        hasNote = hasNote,
        ringColor = accent,
        statusIcon = if (completed) Icons.Default.Check else null,
        onClick = {
            if (goal.goalType == "TASK") onToggleTask() else onOpenNumericSheet()
        },
        onLongClick = onLongClick,
        modifier = modifier.graphicsLayer { scaleX = pulseScale; scaleY = pulseScale }
    )
}

@Composable
private fun CustomMultiCheckboxGoalCard(
    itemState: CustomGoalItemState,
    accent: Color,
    onAccent: Color,
    examMode: Boolean,
    hasNote: Boolean,
    highlighted: Boolean = false,
    onToggleCheckbox: (Int) -> Unit,
    onLongClick: () -> Unit
) {
    val goal = itemState.goal
    val labels = remember(goal.checkboxLabels) { BodyMetricsCalculator.parseCheckboxLabels(goal) }
    val mask = itemState.value.toInt()
    val completed = itemState.isCompleted
    val icon = remember(goal.title) { resolveCustomGoalIcon(goal.title) }
    val highlightColor = Color(0xFFF59E0B)
    val pulseScale by animateFloatAsState(
        targetValue = if (highlighted) 1.02f else 1f,
        animationSpec = tween(250),
        label = "multiTaskScale"
    )
    val litVariant = when {
        completed -> if (examMode) LitCardVariant.EXAM_COMPLETE else LitCardVariant.COMPLETE
        highlighted -> LitCardVariant.ORANGE
        else -> LitCardVariant.DEFAULT
    }

    ArcCard(
        modifier = Modifier.graphicsLayer { scaleX = pulseScale; scaleY = pulseScale },
        litVariant = litVariant,
        isCompletedState = completed,
        borderColor = when {
            highlighted -> highlightColor
            completed -> accent.copy(alpha = 0.85f)
            else -> WinterArcColors.Border
        },
        borderWidth = if (completed || highlighted) 2.dp else 1.dp,
        cornerRadius = 20.dp,
        contentPadding = 14.dp,
        onLongClick = onLongClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = accent,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = onAccent,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (goal.priority == "OPTIONAL") {
                                "${goal.title.uppercase(Locale.US)} • OPTIONAL"
                            } else {
                                goal.title.uppercase(Locale.US)
                            },
                            color = onAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            maxLines = 1
                        )
                    }
                }
                if (hasNote) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = "Has note",
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            val checkedCount = labels.indices.count { (mask and (1 shl it)) != 0 }
            Text(
                text = "$checkedCount/${labels.size}",
                color = if (completed) accent else WinterArcColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            labels.chunked(2).forEachIndexed { rowIdx, rowLabels ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowLabels.forEachIndexed { colIdx, label ->
                        val itemIdx = rowIdx * 2 + colIdx
                        val isChecked = (mask and (1 shl itemIdx)) != 0
                        MedsCheckTile(
                            title = label,
                            subtitle = if (isChecked) "Done" else "Tap to check",
                            checked = isChecked,
                            accent = accent,
                            onToggle = { onToggleCheckbox(itemIdx) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowLabels.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardWireframeContent(
    pageDate: LocalDate,
    dayNumber: Int,
    daysRemaining: Int,
    dateFormatter: DateTimeFormatter,
    themeAccent: Color,
    contentPadding: PaddingValues
) {
    val skelFill = Color(0xFF142342)
    val skelSoft = Color(0xFF1A2D52)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        userScrollEnabled = false,
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "WINTER ARC 101",
                        color = themeAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "Day $dayNumber",
                            color = WinterArcColors.TextPrimary,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                        Text(
                            text = " / ${WinterArcConstants.TOTAL_DAYS}",
                            color = WinterArcColors.TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }
                Surface(
                    color = WinterArcColors.SurfaceContainerHigh.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, themeAccent.copy(alpha = 0.40f))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "DAYS LEFT",
                            color = WinterArcColors.TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = daysRemaining.toString(),
                            color = themeAccent,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }
            }
        }

        item {
            ArcCard(
                litVariant = LitCardVariant.DEFAULT,
                cornerRadius = 20.dp,
                contentPadding = 12.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = pageDate.format(dateFormatter).uppercase(Locale.US),
                        color = WinterArcColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }

        item {
            ArcCard(
                litVariant = LitCardVariant.DEFAULT,
                cornerRadius = 20.dp,
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(skelFill)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .width(110.dp)
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(skelSoft)
                        )
                        Box(
                            modifier = Modifier
                                .width(140.dp)
                                .height(14.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(skelFill)
                        )
                    }
                }
            }
        }

        items(3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(2) {
                    ArcCard(
                        litVariant = LitCardVariant.DEFAULT,
                        cornerRadius = 20.dp,
                        contentPadding = 12.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .width(68.dp)
                                        .height(18.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(skelSoft)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .border(7.dp, skelFill, CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .width(74.dp)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(skelFill)
                            )
                            Box(
                                modifier = Modifier
                                    .width(88.dp)
                                    .height(20.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(skelSoft)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun resolveCustomGoalIcon(title: String): ImageVector {
    val t = title.lowercase(Locale.US)
    return when {
        listOf("water", "hydrat", "drink", "fluid", "litre", "liter").any { it in t } -> Icons.Default.WaterDrop
        listOf("read", "book", "page", "chapter", "study", "learn").any { it in t } -> Icons.Default.MenuBook
        listOf("meditat", "breath", "mindful", "calm", "zen").any { it in t } -> Icons.Default.SelfImprovement
        listOf("run", "jog", "sprint", "cardio", "treadmill").any { it in t } -> Icons.Default.DirectionsRun
        listOf("walk", "step", "stroll").any { it in t } -> Icons.Default.DirectionsWalk
        listOf("cycle", "bike", "cycling", "spin").any { it in t } -> Icons.Default.DirectionsBike
        listOf("swim", "pool", "lap").any { it in t } -> Icons.Default.Pool
        listOf("box", "mma", "karate", "martial", "spar").any { it in t } -> Icons.Default.SportsMartialArts
        listOf("gym", "lift", "workout", "train", "pushup", "pullup", "squat").any { it in t } -> Icons.Default.FitnessCenter
        listOf("stretch", "yoga", "mobility", "posture", "flex").any { it in t } -> Icons.Default.AccessibilityNew
        listOf("journal", "write", "diary", "note", "gratitude").any { it in t } -> Icons.Default.EditNote
        listOf("code", "program", "dev", "project", "build").any { it in t } -> Icons.Default.Code
        listOf("med", "pill", "vitamin", "creatine", "supplement", "omega", "zinc").any { it in t } -> Icons.Default.Medication
        listOf("sun", "morning", "outdoor", "vitamin d").any { it in t } -> Icons.Default.WbSunny
        listOf("cold", "ice", "shower", "plunge").any { it in t } -> Icons.Default.AcUnit
        listOf("brush", "floss", "skin", "wash", "hygiene", "face").any { it in t } -> Icons.Default.CleanHands
        listOf("laundry", "clean", "room", "tidy", "bed").any { it in t } -> Icons.Default.LocalLaundryService
        listOf("money", "save", "budget", "spend", "expense", "finance").any { it in t } -> Icons.Default.Savings
        listOf("phone", "screen", "scroll", "social", "detox", "noporn", "nofap").any { it in t } -> Icons.Default.PhonelinkOff
        listOf("music", "guitar", "piano", "practice", "instrument").any { it in t } -> Icons.Default.MusicNote
        listOf("podcast", "audio", "listen", "headphone").any { it in t } -> Icons.Default.Headphones
        listOf("sleep", "nap", "rest").any { it in t } -> Icons.Default.Bedtime
        listOf("fast", "no sugar", "no junk", "no food", "alcohol").any { it in t } -> Icons.Default.NoFood
        listOf("meal", "eat", "food", "diet", "sugar", "junk").any { it in t } -> Icons.Default.Restaurant
        listOf("coffee", "caffeine", "tea", "matcha").any { it in t } -> Icons.Default.LocalCafe
        listOf("focus", "pomodoro", "timer", "deep work").any { it in t } -> Icons.Default.Timer
        listOf("class", "lecture", "exam", "homework", "revise").any { it in t } -> Icons.Default.School
        listOf("language", "spanish", "french", "japanese", "hindi", "duolingo", "vocab").any { it in t } -> Icons.Default.Translate
        listOf("draw", "paint", "sketch", "art", "design").any { it in t } -> Icons.Default.Brush
        listOf("photo", "camera", "shoot").any { it in t } -> Icons.Default.CameraAlt
        listOf("dog", "pet", "cat", "vet").any { it in t } -> Icons.Default.Pets
        listOf("nature", "park", "garden", "plant").any { it in t } -> Icons.Default.Park
        listOf("shop", "grocery", "groceries", "buy").any { it in t } -> Icons.Default.ShoppingCart
        listOf("drive", "car", "commute").any { it in t } -> Icons.Default.DirectionsCar
        listOf("fix", "repair", "chore", "tool").any { it in t } -> Icons.Default.Build
        listOf("game", "gaming", "chess").any { it in t } -> Icons.Default.SportsEsports
        listOf("energy", "hiit", "bolt", "power").any { it in t } -> Icons.Default.Bolt
        listOf("shield", "streak", "discipline", "protect").any { it in t } -> Icons.Default.Shield
        listOf("trophy", "win", "goal", "milestone").any { it in t } -> Icons.Default.EmojiEvents
        listOf("work", "task", "job", "email").any { it in t } -> Icons.Default.Work
        listOf("brain", "think", "puzzle").any { it in t } -> Icons.Default.Psychology
        listOf("heart", "health", "pulse").any { it in t } -> Icons.Default.Favorite
        listOf("check", "done", "habit").any { it in t } -> Icons.Default.CheckCircle
        else -> Icons.Default.Flag
    }
}

@Composable
internal fun CenteredNavyDialog(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0D1730),
            border = BorderStroke(1.dp, Color(0xFF243B64)),
            modifier = Modifier
                .fillMaxWidth(0.91f)
                .imePadding()
                .heightIn(max = 640.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun GoalNoteField(
    noteText: String,
    onNoteChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "NOTE",
            color = WinterArcColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = noteText,
            onValueChange = onNoteChange,
            placeholder = { Text("Add a note for this goal...", color = WinterArcColors.TextMuted) },
            minLines = 2,
            maxLines = 4,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = WinterArcColors.Primary,
                unfocusedBorderColor = WinterArcColors.Border,
                focusedContainerColor = WinterArcColors.SurfaceLowest,
                unfocusedContainerColor = WinterArcColors.SurfaceLowest,
                focusedTextColor = WinterArcColors.TextPrimary,
                unfocusedTextColor = WinterArcColors.TextPrimary,
                cursorColor = WinterArcColors.Primary
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun ReadOnlyGoalDialogContent(
    title: String,
    summaryLine: String,
    subtitle: String,
    initialNote: String,
    isSyncing: Boolean,
    onSyncNow: (() -> Unit)?,
    onSave: (String) -> Unit
) {
    var noteText by remember(initialNote) { mutableStateOf(initialNote) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = WinterArcColors.TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = WinterArcColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
            if (onSyncNow != null) {
                OutlinedButton(
                    onClick = onSyncNow,
                    enabled = !isSyncing,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, WinterArcColors.Primary.copy(alpha = 0.5f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = null,
                        tint = WinterArcColors.Primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isSyncing) "Syncing..." else "Sync",
                        color = WinterArcColors.Primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            color = WinterArcColors.SurfaceLowest,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, WinterArcColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = summaryLine,
                color = WinterArcColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(fontFeatureSettings = "tnum"),
                modifier = Modifier.padding(14.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = Color(0xFF243B64))
        Spacer(modifier = Modifier.height(12.dp))
        GoalNoteField(noteText = noteText, onNoteChange = { noteText = it })
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { onSave(noteText) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WinterArcColors.Primary,
                contentColor = WinterArcColors.OnPrimary
            )
        ) {
            Text("SAVE", fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        }
    }
}

@Composable
private fun CustomGoalEditSheetContent(
    itemState: CustomGoalItemState,
    initialNote: String,
    onSave: (Double, String) -> Unit
) {
    val goal = itemState.goal
    var valueText by remember(itemState) {
        mutableStateOf(if (itemState.value == 0.0) "" else formatProtein(itemState.value))
    }
    var noteText by remember(itemState, initialNote) { mutableStateOf(initialNote) }
    val unitSuffix = if (goal.unit.isNotBlank()) " ${goal.unit}" else ""
    val hint = if (goal.goalType == "COUNTDOWN") {
        "Target: stay at or under ${formatProtein(goal.targetValue)}$unitSuffix"
    } else {
        "Target: reach ${formatProtein(goal.targetValue)}$unitSuffix"
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = goal.title.uppercase(Locale.US),
            color = WinterArcColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = hint,
            color = WinterArcColors.TextSecondary,
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedTextField(
            value = valueText,
            onValueChange = { raw ->
                if (raw.matches(Regex("^\\d*(\\.\\d?)?$"))) {
                    valueText = raw
                }
            },
            placeholder = { Text("0", color = WinterArcColors.TextMuted) },
            singleLine = true,
            textStyle = TextStyle(
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
                color = WinterArcColors.TextPrimary
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = WinterArcColors.Primary,
                unfocusedBorderColor = WinterArcColors.Border,
                focusedContainerColor = WinterArcColors.SurfaceLowest,
                unfocusedContainerColor = WinterArcColors.SurfaceLowest,
                cursorColor = WinterArcColors.Primary
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = Color(0xFF243B64))
        Spacer(modifier = Modifier.height(12.dp))
        GoalNoteField(noteText = noteText, onNoteChange = { noteText = it })
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { onSave(valueText.toDoubleOrNull() ?: 0.0, noteText) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WinterArcColors.Primary,
                contentColor = WinterArcColors.OnPrimary
            )
        ) {
            Text(
                text = "SAVE",
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }
    }
}

@Composable
private fun MedsCheckTile(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (checked) accent.copy(alpha = 0.16f) else WinterArcColors.SurfaceLowest.copy(alpha = 0.75f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (checked) accent.copy(alpha = 0.7f) else WinterArcColors.Border),
        modifier = modifier.tactilePress(onToggle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (checked) accent else WinterArcColors.SurfaceContainer)
                    .border(
                        width = 1.5.dp,
                        color = if (checked) accent else WinterArcColors.TextMuted.copy(alpha = 0.6f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Checked",
                        tint = WinterArcColors.OnPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    color = WinterArcColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    color = WinterArcColors.TextSecondary,
                    fontSize = 10.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
internal fun JumpToTodayPill(
    visible: Boolean,
    isFuture: Boolean,
    todayDate: LocalDate,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shortDateFmt = remember { DateTimeFormatter.ofPattern("MMM d", Locale.US) }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.88f, animationSpec = tween(220)) + slideInVertically(tween(220)) { it / 2 },
        exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.88f, animationSpec = tween(180)) + slideOutVertically(tween(180)) { it / 2 },
        modifier = modifier
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFF13203C),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
            shadowElevation = 8.dp,
            modifier = Modifier
                .height(38.dp)
                .tactilePress(onClick)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 13.dp)
            ) {
                if (isFuture) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Jump to Today",
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "Jump to Today",
                    color = WinterArcColors.TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Text(
                    text = "· ${todayDate.format(shortDateFmt)}",
                    color = WinterArcColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
                if (!isFuture) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Jump to Today",
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

internal fun formatProtein(grams: Double): String {
    return if (grams % 1.0 == 0.0) {
        grams.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", grams)
    }
}
