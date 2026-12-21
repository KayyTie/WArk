package com.winterarc101.app.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.winterarc101.app.MainActivity
import com.winterarc101.app.data.local.WinterArcDatabase
import com.winterarc101.app.data.local.entity.AppSettingsEntity
import com.winterarc101.app.data.local.entity.CustomGoalEntity
import com.winterarc101.app.data.local.entity.CustomGoalLogEntity
import com.winterarc101.app.data.local.entity.DailyLogEntity
import com.winterarc101.app.data.model.WinterArcConstants
import com.winterarc101.app.domain.ArcTimeUtils
import com.winterarc101.app.domain.BodyMetricsCalculator
import java.text.NumberFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

private val KEY_SELECTED_DATE = stringPreferencesKey("widget_selected_date")
private val KEY_LAST_RESET_TODAY = stringPreferencesKey("widget_last_reset_today")
private val PARAM_SELECTED_DATE = ActionParameters.Key<String>(MainActivity.EXTRA_SELECTED_DATE)

class WinterArcWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact
    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dao = WinterArcDatabase.getInstance(context).winterArcDao()

        val today = ArcTimeUtils.logicalToday()
        val todayStr = today.toString()

        // Only write Glance DataStore when the calendar day actually rolls over
        val currentPrefs = getAppWidgetState<Preferences>(context, PreferencesGlanceStateDefinition, id)
        if (currentPrefs[KEY_LAST_RESET_TODAY] != todayStr || currentPrefs[KEY_SELECTED_DATE].isNullOrBlank()) {
            updateAppWidgetState(context, PreferencesGlanceStateDefinition, id) { prefs ->
                val mutable = prefs.toMutablePreferences()
                mutable[KEY_LAST_RESET_TODAY] = todayStr
                mutable[KEY_SELECTED_DATE] = todayStr
                mutable
            }
        }

        val settings = dao.getSettingsOnce() ?: AppSettingsEntity()
        val allLogs = dao.getAllDailyLogsOnce()
        val customGoals = dao.getAllCustomGoalsOnce()
        val customGoalLogs = dao.getAllCustomGoalLogsOnce()

        provideContent {
            val prefs = currentState<Preferences>()
            val selectedDateStr = prefs[KEY_SELECTED_DATE] ?: todayStr
            val selectedDate = runCatching { LocalDate.parse(selectedDateStr) }.getOrElse { today }
            val clampedDate = when {
                selectedDate.isBefore(WinterArcConstants.START_DATE) -> WinterArcConstants.START_DATE
                selectedDate.isAfter(WinterArcConstants.GOAL_DATE) -> WinterArcConstants.GOAL_DATE
                else -> selectedDate
            }

            val dayLog = allLogs.firstOrNull { it.date == clampedDate.toString() } ?: DailyLogEntity(
                date = clampedDate.toString(),
                isExamMode = settings.examModeEnabled
            )
            val examMode = dayLog.isExamMode
            val status = BodyMetricsCalculator.evaluateDailyTargets(dayLog, examMode)
            val streak = BodyMetricsCalculator.calculateStreak(allLogs, clampedDate)
            val dayNum = WinterArcConstants.dayNumberForDate(clampedDate)

            val calMax = if (examMode) WinterArcConstants.EXAM_CALORIES_MAX else WinterArcConstants.NORMAL_CALORIES_MAX
            val sleepMin = if (examMode) WinterArcConstants.EXAM_SLEEP_MIN_HOURS else WinterArcConstants.NORMAL_SLEEP_MIN_HOURS
            val weeklyCore = BodyMetricsCalculator.calculateWeeklyAbsCount(allLogs, clampedDate)

            val themePalette = resolveWidgetThemePalette(settings.widgetBgColorHex)

            val widgetGoals = buildWidgetGoalItems(
                keysCsv = settings.widgetGoalKeys,
                dayLog = dayLog,
                clampedDate = clampedDate,
                examMode = examMode,
                calMax = calMax,
                sleepMin = sleepMin,
                weeklyCore = weeklyCore,
                status = status,
                customGoals = customGoals,
                customGoalLogs = customGoalLogs,
                accentPrimary = themePalette.accentPrimary
            )

            WinterArcWidgetContent(
                selectedDateStr = clampedDate.toString(),
                dayNumber = dayNum,
                isToday = clampedDate == today,
                canGoPrev = clampedDate.isAfter(WinterArcConstants.START_DATE),
                canGoNext = clampedDate.isBefore(WinterArcConstants.GOAL_DATE),
                examMode = examMode,
                completedCount = status.completedCount,
                streakDays = streak,
                goals = widgetGoals,
                bgColor = parseHexColor(settings.widgetBgColorHex, Color(0xFF080F1E)),
                borderColor = parseHexColor(settings.widgetBorderColorHex, Color(0xFF243558)),
                borderWidthDp = settings.widgetBorderWidthDp.coerceIn(0, 4),
                themePalette = themePalette
            )
        }
    }
}

class PreviousDayAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        stepWidgetDate(context, glanceId, -1L)
    }
}

class NextDayAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        stepWidgetDate(context, glanceId, 1L)
    }
}

class ResetTodayAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val todayStr = ArcTimeUtils.logicalToday().toString()
        updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
            prefs.toMutablePreferences().apply {
                this[KEY_SELECTED_DATE] = todayStr
                this[KEY_LAST_RESET_TODAY] = todayStr
            }
        }
        WinterArcWidget().update(context, glanceId)
    }
}

private suspend fun stepWidgetDate(context: Context, glanceId: GlanceId, deltaDays: Long) {
    val today = ArcTimeUtils.logicalToday()
    updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
        val mutable = prefs.toMutablePreferences()
        val current = runCatching {
            LocalDate.parse(mutable[KEY_SELECTED_DATE] ?: today.toString())
        }.getOrElse { today }
        val next = current.plusDays(deltaDays)
        val clamped = when {
            next.isBefore(WinterArcConstants.START_DATE) -> WinterArcConstants.START_DATE
            next.isAfter(WinterArcConstants.GOAL_DATE) -> WinterArcConstants.GOAL_DATE
            else -> next
        }
        mutable[KEY_SELECTED_DATE] = clamped.toString()
        mutable
    }
    WinterArcWidget().update(context, glanceId)
}

private data class WidgetGoalItem(
    val label: String,
    val primaryValue: String,
    val subLabel: String,
    val progress: Float,
    val ringColor: Color,
    val completed: Boolean
)

private fun parseHexColor(hex: String, fallback: Color): Color {
    return runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrElse { fallback }
}

private data class WidgetThemePalette(
    val heroPanelBg: Color,
    val trackGray: Color,
    val accentPrimary: Color,
    val onPrimaryDark: Color
)

private fun resolveWidgetThemePalette(bgHex: String): WidgetThemePalette {
    return when (bgHex.uppercase(Locale.US)) {
        "#081C15" -> WidgetThemePalette(Color(0xFF0E2F23), Color(0xFF164232), Color(0xFF10B981), Color(0xFF022C22))
        "#061A21" -> WidgetThemePalette(Color(0xFF0B2B36), Color(0xFF134152), Color(0xFF06B6D4), Color(0xFF042F2E))
        "#190B24" -> WidgetThemePalette(Color(0xFF29133B), Color(0xFF3E1E59), Color(0xFFA855F7), Color(0xFF2E1065))
        "#1C1206" -> WidgetThemePalette(Color(0xFF2E1E0B), Color(0xFF452E12), Color(0xFFF59E0B), Color(0xFF451A03))
        "#1F0A10" -> WidgetThemePalette(Color(0xFF33121C), Color(0xFF4D1B2A), Color(0xFFF87171), Color(0xFF450A0A))
        "#11102B" -> WidgetThemePalette(Color(0xFF1D1B47), Color(0xFF2D2A6B), Color(0xFF818CF8), Color(0xFF1E1B4B))
        "#000000" -> WidgetThemePalette(Color(0xFF141418), Color(0xFF26262B), Color(0xFFE2E8F0), Color(0xFF09090B))
        "#141418" -> WidgetThemePalette(Color(0xFF222228), Color(0xFF35353E), Color(0xFFE2E8F0), Color(0xFF09090B))
        "#0F172A" -> WidgetThemePalette(Color(0xFF1E293B), Color(0xFF334155), Color(0xFF38BDF8), Color(0xFF082F49))
        "#1E293B" -> WidgetThemePalette(Color(0xFF2B3A52), Color(0xFF3F5270), Color(0xFFE2E8F0), Color(0xFF0F172A))
        "#0C1F3D" -> WidgetThemePalette(Color(0xFF163363), Color(0xFF224B8F), Color(0xFF60A5FA), Color(0xFF001C3A))
        else -> WidgetThemePalette(Color(0xFF13203C), Color(0xFF1E2E4E), Color(0xFF5BA4FF), Color(0xFF001C3A))
    }
}

private fun buildWidgetGoalItems(
    keysCsv: String,
    dayLog: DailyLogEntity,
    clampedDate: LocalDate,
    examMode: Boolean,
    calMax: Int,
    sleepMin: Double,
    weeklyCore: Int,
    status: com.winterarc101.app.domain.DailyTargetStatus,
    customGoals: List<CustomGoalEntity>,
    customGoalLogs: List<CustomGoalLogEntity>,
    accentPrimary: Color
): List<WidgetGoalItem> {
    val intFmt = NumberFormat.getIntegerInstance(Locale.US)
    val keys = keysCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty {
        listOf("CALORIES", "PROTEIN", "STEPS", "SLEEP")
    }

    return keys.mapNotNull { key ->
        when {
            key == "CALORIES" -> {
                val isOver = dayLog.calories > calMax
                val rem = calMax - dayLog.calories
                WidgetGoalItem(
                    label = if (status.caloriesHit) "✓ CALORIES" else "CALORIES",
                    primaryValue = if (isOver) "${intFmt.format(-rem)} over" else "${intFmt.format(rem)} left",
                    subLabel = "${intFmt.format(dayLog.calories)}/${intFmt.format(calMax)}",
                    progress = (rem.toFloat() / calMax.toFloat()).coerceIn(0f, 1f),
                    ringColor = if (isOver) Color(0xFFF87171) else accentPrimary,
                    completed = status.caloriesHit
                )
            }
            key == "PROTEIN" -> {
                val redCut = if (examMode) 40.0 else 60.0
                val orangeCut = if (examMode) 50.0 else 70.0
                val yellowCut = if (examMode) 60.0 else 80.0
                val proteinTarget = if (examMode) WinterArcConstants.EXAM_PROTEIN_MIN_GRAMS else WinterArcConstants.PROTEIN_MIN_GRAMS
                val tierColor = when {
                    dayLog.proteinGrams < redCut -> Color(0xFFF87171)
                    dayLog.proteinGrams < orangeCut -> Color(0xFFFB923C)
                    dayLog.proteinGrams < yellowCut -> Color(0xFFEAB308)
                    else -> Color(0xFF22C55E)
                }
                val proText = if (dayLog.proteinGrams % 1.0 == 0.0) {
                    "${dayLog.proteinGrams.toInt()}g"
                } else {
                    "${String.format(Locale.US, "%.1f", dayLog.proteinGrams)}g"
                }
                WidgetGoalItem(
                    label = if (status.proteinHit) "✓ PROTEIN" else "PROTEIN",
                    primaryValue = proText,
                    subLabel = "/ ${proteinTarget}g",
                    progress = (dayLog.proteinGrams.toFloat() / proteinTarget.toFloat()).coerceIn(0f, 1f),
                    ringColor = tierColor,
                    completed = status.proteinHit
                )
            }
            key == "STEPS" -> {
                val stepsTarget = if (examMode) WinterArcConstants.EXAM_STEPS_TARGET else WinterArcConstants.STEPS_TARGET
                WidgetGoalItem(
                    label = if (status.stepsHit) "✓ STEPS" else "STEPS",
                    primaryValue = dayLog.steps.toString(),
                    subLabel = "/ $stepsTarget",
                    progress = (dayLog.steps.toFloat() / stepsTarget.toFloat()).coerceIn(0f, 1f),
                    ringColor = accentPrimary,
                    completed = status.stepsHit
                )
            }
            key == "SLEEP" -> {
                WidgetGoalItem(
                    label = if (status.sleepHit) "✓ SLEEP" else "SLEEP",
                    primaryValue = "${String.format(Locale.US, "%.1f", dayLog.sleepHours)}h",
                    subLabel = "/ ${String.format(Locale.US, "%.1f", sleepMin)}h",
                    progress = (dayLog.sleepHours / sleepMin).toFloat().coerceIn(0f, 1f),
                    ringColor = accentPrimary,
                    completed = status.sleepHit
                )
            }
            key == "CORE" -> {
                val done = weeklyCore >= WinterArcConstants.WEEKLY_ABS_TARGET
                WidgetGoalItem(
                    label = if (done) "✓ CORE" else "CORE",
                    primaryValue = "$weeklyCore/2",
                    subLabel = "this week",
                    progress = (weeklyCore.toFloat() / WinterArcConstants.WEEKLY_ABS_TARGET.toFloat()).coerceIn(0f, 1f),
                    ringColor = accentPrimary,
                    completed = done
                )
            }
            key == "WORKOUTS" -> {
                val done = dayLog.syncedWorkoutCount > 0
                WidgetGoalItem(
                    label = if (done) "✓ WORKOUT" else "WORKOUT",
                    primaryValue = if (done) "${dayLog.syncedWorkoutMinutes}m" else "0m",
                    subLabel = if (done) "${dayLog.syncedWorkoutCount} sess" else "synced",
                    progress = if (done) 1f else 0f,
                    ringColor = accentPrimary,
                    completed = done
                )
            }
            key == "MEDS" -> {
                val count = (if (dayLog.medsAfterLunchDone) 1 else 0) + (if (dayLog.medsAfterDinnerDone) 1 else 0)
                val done = count == 2
                WidgetGoalItem(
                    label = if (done) "✓ MEDS" else "MEDS",
                    primaryValue = "$count/2",
                    subLabel = "optional",
                    progress = count / 2f,
                    ringColor = accentPrimary,
                    completed = done
                )
            }
            key.startsWith("CUSTOM_") -> {
                val id = key.removePrefix("CUSTOM_").toLongOrNull() ?: return@mapNotNull null
                val goal = customGoals.firstOrNull { it.id == id } ?: return@mapNotNull null
                if (!BodyMetricsCalculator.isCustomGoalScheduledOnDate(goal, clampedDate)) return@mapNotNull null
                val (valNum, done) = BodyMetricsCalculator.evaluateCustomGoalValue(goal, clampedDate, customGoalLogs)
                val valStr = if (valNum % 1.0 == 0.0) valNum.toInt().toString() else String.format(Locale.US, "%.1f", valNum)
                val tgtStr = if (goal.targetValue % 1.0 == 0.0) goal.targetValue.toInt().toString() else String.format(Locale.US, "%.1f", goal.targetValue)
                val prog = when (goal.goalType) {
                    "COUNTDOWN" -> if (goal.targetValue > 0.0) ((goal.targetValue - valNum) / goal.targetValue).toFloat().coerceIn(0f, 1f) else 0f
                    "COUNTUP", "COUNTER" -> if (goal.targetValue > 0.0) (valNum / goal.targetValue).toFloat().coerceIn(0f, 1f) else 0f
                    else -> if (done) 1f else 0f
                }
                val primary = when (goal.goalType) {
                    "COUNTDOWN" -> {
                        val rem = goal.targetValue - valNum
                        val rStr = if (rem % 1.0 == 0.0) kotlin.math.abs(rem).toInt().toString() else String.format(Locale.US, "%.1f", kotlin.math.abs(rem))
                        if (rem >= 0.0) "$rStr left" else "$rStr over"
                    }
                    "COUNTUP", "COUNTER" -> "$valStr/$tgtStr"
                    else -> if (done) "Done" else "Pending"
                }
                val titleUpper = goal.title.uppercase(Locale.US).take(10)
                WidgetGoalItem(
                    label = if (done) "✓ $titleUpper" else titleUpper,
                    primaryValue = primary,
                    subLabel = goal.unit.ifBlank { if (done) "hit" else "goal" },
                    progress = prog,
                    ringColor = accentPrimary,
                    completed = done
                )
            }
            else -> null
        }
    }
}

@Composable
private fun WinterArcWidgetContent(
    selectedDateStr: String,
    dayNumber: Int,
    isToday: Boolean,
    canGoPrev: Boolean,
    canGoNext: Boolean,
    examMode: Boolean,
    completedCount: Int,
    streakDays: Int,
    goals: List<WidgetGoalItem>,
    bgColor: Color,
    borderColor: Color,
    borderWidthDp: Int,
    themePalette: WidgetThemePalette
) {
    val size = LocalSize.current
    val isNarrow = size.width < 295.dp
    val isShort = size.height < 105.dp
    val isTall = size.height >= 235.dp
    val is2x1 = isNarrow && isShort
    val is2x2 = isNarrow && !isShort && !isTall
    val is2x3Plus = isNarrow && isTall
    val is4x1 = !isNarrow && isShort
    val showHeroColumn = !isNarrow && !isShort
    val maxGoals = when {
        is2x1 -> 2
        is2x2 -> 4
        is2x3Plus -> 8
        is4x1 -> 4
        isTall -> 8
        else -> 4
    }
    val visibleGoals = goals.take(maxGoals)

    val ringSizeDp = when {
        is2x1 -> 26.dp
        is2x3Plus -> if (visibleGoals.size > 4) 26.dp else 32.dp
        is2x2 -> 32.dp
        is4x1 -> 34.dp
        isTall && visibleGoals.size > 4 -> 38.dp
        else -> 44.dp
    }
    val ringSizePx = 104
    val strokeWidthPx = 17f

    val heroPanelBg = themePalette.heroPanelBg
    val trackGray = themePalette.trackGray
    val pureWhite = Color(0xFFF1F5F9)
    val accentPrimary = themePalette.accentPrimary
    val onPrimaryDark = themePalette.onPrimaryDark
    val lightAsh = Color(0xFF94A3B8)
    val mutedAsh = Color(0xFF64748B)
    val disabledArrow = themePalette.trackGray

    val fireLit = completedCount >= 1
    val flameBitmap = createFlameBitmap(
        colorArgb = if (fireLit) Color(0xFFFB923C).toArgb() else Color(0xFF475569).toArgb()
    )

    val openDayAction = actionStartActivity<MainActivity>(
        actionParametersOf(PARAM_SELECTED_DATE to selectedDateStr)
    )

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(if (borderWidthDp == 0) bgColor else borderColor))
            .cornerRadius(24.dp)
            .padding(borderWidthDp.dp)
    ) {
        if (isNarrow) {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(bgColor))
                    .cornerRadius((24 - borderWidthDp).coerceAtLeast(16).dp)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                // Compact Top Bar: <  DAY X / 101  >
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(20.dp),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Box(
                        modifier = GlanceModifier
                            .width(24.dp)
                            .fillMaxHeight()
                            .let { mod -> if (canGoPrev) mod.clickable(actionRunCallback<PreviousDayAction>()) else mod },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "‹",
                            maxLines = 1,
                            style = TextStyle(
                                color = ColorProvider(if (canGoPrev) pureWhite else disabledArrow),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Box(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .fillMaxHeight()
                            .let { mod ->
                                if (!isToday) mod.clickable(actionRunCallback<ResetTodayAction>())
                                else mod.clickable(openDayAction)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (examMode) "DAY $dayNumber • EXAM" else "DAY $dayNumber / ${WinterArcConstants.TOTAL_DAYS}",
                            maxLines = 1,
                            style = TextStyle(
                                color = ColorProvider(accentPrimary),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Box(
                        modifier = GlanceModifier
                            .width(24.dp)
                            .fillMaxHeight()
                            .let { mod -> if (canGoNext) mod.clickable(actionRunCallback<NextDayAction>()) else mod },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "›",
                            maxLines = 1,
                            style = TextStyle(
                                color = ColorProvider(if (canGoNext) pureWhite else disabledArrow),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = GlanceModifier.height(4.dp))

                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxWidth()
                        .clickable(openDayAction)
                ) {
                    val rows = if (is2x1) listOf(visibleGoals) else visibleGoals.chunked(2)
                    rows.forEachIndexed { rowIdx, rowItems ->
                        if (rowIdx > 0) Spacer(modifier = GlanceModifier.height(4.dp))
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .defaultWeight(),
                            verticalAlignment = Alignment.Vertical.CenterVertically
                        ) {
                            rowItems.forEachIndexed { colIdx, item ->
                                if (colIdx > 0) Spacer(modifier = GlanceModifier.width(4.dp))
                                val ringBitmap = createCircularRingBitmap(
                                    progress = item.progress,
                                    fillColorArgb = item.ringColor.toArgb(),
                                    trackColorArgb = trackGray.toArgb(),
                                    sizePx = ringSizePx,
                                    strokeWidthPx = strokeWidthPx
                                )
                                CompactRingGridCell(
                                    ringBitmap = ringBitmap,
                                    ringSizeDp = ringSizeDp,
                                    label = item.label.removePrefix("✓ ").take(7),
                                    primaryValue = item.primaryValue,
                                    completed = item.completed,
                                    accentPrimary = accentPrimary,
                                    pureWhite = pureWhite,
                                    lightAsh = lightAsh,
                                    modifier = GlanceModifier.defaultWeight().fillMaxHeight()
                                )
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = GlanceModifier.defaultWeight())
                            }
                        }
                    }
                }
            }
        } else {
        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(bgColor))
                .cornerRadius((24 - borderWidthDp).coerceAtLeast(16).dp)
                .padding(horizontal = 2.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            // LEFT NAVIGATION ARROW (<)
            Box(
                modifier = GlanceModifier
                    .width(if (is2x1) 26.dp else 34.dp)
                    .fillMaxHeight()
                    .let { mod ->
                        if (canGoPrev) mod.clickable(actionRunCallback<PreviousDayAction>()) else mod
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "‹",
                    maxLines = 1,
                    style = TextStyle(
                        color = ColorProvider(if (canGoPrev) pureWhite else disabledArrow),
                        fontSize = if (is2x1) 22.sp else 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            if (showHeroColumn) {
                // LEFT HERO COLUMN (for 4x2 and 4x3+)
                Column(
                    modifier = GlanceModifier
                        .width(84.dp)
                        .fillMaxHeight()
                        .background(ColorProvider(heroPanelBg))
                        .cornerRadius(14.dp)
                        .padding(8.dp)
                        .let { mod ->
                            if (!isToday) mod.clickable(actionRunCallback<ResetTodayAction>())
                            else mod.clickable(openDayAction)
                        }
                ) {
                    Text(
                        text = "DAY $dayNumber",
                        maxLines = 1,
                        style = TextStyle(
                            color = ColorProvider(pureWhite),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = if (isToday) "/ ${WinterArcConstants.TOTAL_DAYS}" else "TAP=TODAY",
                        maxLines = 1,
                        style = TextStyle(
                            color = ColorProvider(if (isToday) mutedAsh else lightAsh),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )

                    Spacer(modifier = GlanceModifier.defaultWeight())

                    Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
                        Image(
                            provider = ImageProvider(flameBitmap),
                            contentDescription = "Streak",
                            modifier = GlanceModifier.size(20.dp)
                        )
                        Spacer(modifier = GlanceModifier.width(4.dp))
                        Text(
                            text = "${streakDays}d",
                            maxLines = 1,
                            style = TextStyle(
                                color = ColorProvider(if (fireLit) pureWhite else mutedAsh),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = GlanceModifier.height(3.dp))

                    Text(
                        text = if (examMode) "EXAM MODE" else "$completedCount/4 HIT",
                        maxLines = 1,
                        style = TextStyle(
                            color = ColorProvider(if (examMode || completedCount == 4) pureWhite else lightAsh),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.width(6.dp))
            }

            // RIGHT AREA — Compact 1-row (2x1 / 4x1) OR 2-column grid (4x2 / 4x3+)
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .fillMaxHeight()
                    .clickable(openDayAction)
            ) {
                if (is2x1 || is4x1) {
                    Row(
                        modifier = GlanceModifier.fillMaxSize(),
                        verticalAlignment = Alignment.Vertical.CenterVertically
                    ) {
                        visibleGoals.forEachIndexed { idx, item ->
                            if (idx > 0) Spacer(modifier = GlanceModifier.width(4.dp))
                            val ringBitmap = createCircularRingBitmap(
                                progress = item.progress,
                                fillColorArgb = item.ringColor.toArgb(),
                                trackColorArgb = trackGray.toArgb(),
                                sizePx = ringSizePx,
                                strokeWidthPx = strokeWidthPx
                            )
                            RingGridCell(
                                ringBitmap = ringBitmap,
                                ringSizeDp = ringSizeDp,
                                label = item.label,
                                primaryValue = item.primaryValue,
                                subLabel = item.subLabel,
                                completed = item.completed,
                                accentPrimary = accentPrimary,
                                onPrimaryDark = onPrimaryDark,
                                pureWhite = pureWhite,
                                lightAsh = lightAsh,
                                mutedAsh = mutedAsh,
                                modifier = GlanceModifier.defaultWeight().fillMaxHeight()
                            )
                        }
                    }
                } else {
                    val rows = visibleGoals.chunked(2)
                    rows.forEachIndexed { rowIdx, rowItems ->
                        if (rowIdx > 0) Spacer(modifier = GlanceModifier.height(4.dp))
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .defaultWeight(),
                            verticalAlignment = Alignment.Vertical.CenterVertically
                        ) {
                            rowItems.forEachIndexed { colIdx, item ->
                                if (colIdx > 0) Spacer(modifier = GlanceModifier.width(4.dp))
                                val ringBitmap = createCircularRingBitmap(
                                    progress = item.progress,
                                    fillColorArgb = item.ringColor.toArgb(),
                                    trackColorArgb = trackGray.toArgb(),
                                    sizePx = ringSizePx,
                                    strokeWidthPx = strokeWidthPx
                                )
                                RingGridCell(
                                    ringBitmap = ringBitmap,
                                    ringSizeDp = ringSizeDp,
                                    label = item.label,
                                    primaryValue = item.primaryValue,
                                    subLabel = item.subLabel,
                                    completed = item.completed,
                                    accentPrimary = accentPrimary,
                                    onPrimaryDark = onPrimaryDark,
                                    pureWhite = pureWhite,
                                    lightAsh = lightAsh,
                                    mutedAsh = mutedAsh,
                                    modifier = GlanceModifier.defaultWeight().fillMaxHeight()
                                )
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = GlanceModifier.defaultWeight())
                            }
                        }
                    }
                }
            }

            // RIGHT NAVIGATION ARROW (>)
            Box(
                modifier = GlanceModifier
                    .width(if (is2x1) 26.dp else 34.dp)
                    .fillMaxHeight()
                    .let { mod ->
                        if (canGoNext) mod.clickable(actionRunCallback<NextDayAction>()) else mod
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "›",
                    maxLines = 1,
                    style = TextStyle(
                        color = ColorProvider(if (canGoNext) pureWhite else disabledArrow),
                        fontSize = if (is2x1) 22.sp else 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
        }
    }
}

@Composable
private fun CompactRingGridCell(
    ringBitmap: Bitmap,
    ringSizeDp: androidx.compose.ui.unit.Dp,
    label: String,
    primaryValue: String,
    completed: Boolean,
    accentPrimary: Color,
    pureWhite: Color,
    lightAsh: Color,
    modifier: GlanceModifier = GlanceModifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {
        Image(
            provider = ImageProvider(ringBitmap),
            contentDescription = label,
            modifier = GlanceModifier.size(ringSizeDp)
        )
        Spacer(modifier = GlanceModifier.width(4.dp))
        Column {
            Text(
                text = label,
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(if (completed) accentPrimary else lightAsh),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = primaryValue,
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(if (completed) pureWhite else lightAsh),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun RingGridCell(
    ringBitmap: Bitmap,
    ringSizeDp: androidx.compose.ui.unit.Dp,
    label: String,
    primaryValue: String,
    subLabel: String,
    completed: Boolean,
    accentPrimary: Color,
    onPrimaryDark: Color,
    pureWhite: Color,
    lightAsh: Color,
    mutedAsh: Color,
    modifier: GlanceModifier = GlanceModifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {
        Image(
            provider = ImageProvider(ringBitmap),
            contentDescription = label,
            modifier = GlanceModifier.size(ringSizeDp)
        )
        Spacer(modifier = GlanceModifier.width(5.dp))
        Column {
            Box(
                modifier = GlanceModifier
                    .background(ColorProvider(accentPrimary))
                    .cornerRadius(999.dp)
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = label,
                    maxLines = 1,
                    style = TextStyle(
                        color = ColorProvider(onPrimaryDark),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Text(
                text = primaryValue,
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(if (completed) pureWhite else lightAsh),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = subLabel,
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(mutedAsh),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}

private fun createCircularRingBitmap(
    progress: Float,
    fillColorArgb: Int,
    trackColorArgb: Int,
    sizePx: Int,
    strokeWidthPx: Float
): Bitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val pad = strokeWidthPx / 2f + 4f
    val oval = RectF(pad, pad, sizePx - pad, sizePx - pad)

    val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokeWidthPx
        strokeCap = Paint.Cap.ROUND
        color = trackColorArgb
    }
    canvas.drawArc(oval, 0f, 360f, false, trackPaint)

    val clamped = progress.coerceIn(0f, 1f)
    if (clamped > 0f) {
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokeWidthPx
            strokeCap = Paint.Cap.ROUND
            color = fillColorArgb
        }
        canvas.drawArc(oval, -90f, 360f * clamped, false, fillPaint)
    }

    return bitmap
}

private fun createFlameBitmap(colorArgb: Int, sizePx: Int = 64): Bitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = colorArgb
    }
    val w = sizePx.toFloat()
    val h = sizePx.toFloat()
    val path = Path().apply {
        moveTo(w * 0.52f, h * 0.06f)
        cubicTo(w * 0.65f, h * 0.25f, w * 0.86f, h * 0.42f, w * 0.82f, h * 0.66f)
        cubicTo(w * 0.79f, h * 0.85f, w * 0.66f, h * 0.94f, w * 0.50f, h * 0.94f)
        cubicTo(w * 0.30f, h * 0.94f, w * 0.16f, h * 0.80f, w * 0.18f, h * 0.60f)
        cubicTo(w * 0.20f, h * 0.44f, w * 0.32f, h * 0.34f, w * 0.35f, h * 0.22f)
        cubicTo(w * 0.40f, h * 0.30f, w * 0.44f, h * 0.34f, w * 0.46f, h * 0.24f)
        cubicTo(w * 0.48f, h * 0.16f, w * 0.50f, h * 0.10f, w * 0.52f, h * 0.06f)
        close()
    }
    canvas.drawPath(path, paint)
    return bitmap
}

private fun formatCompactSteps(steps: Int): String {
    return if (steps >= 1000) {
        String.format(Locale.US, "%.1fk", steps / 1000.0).replace(".0k", "k")
    } else {
        steps.toString()
    }
}
