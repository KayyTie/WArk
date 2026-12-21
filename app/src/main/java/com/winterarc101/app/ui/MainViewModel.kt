package com.winterarc101.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.winterarc101.app.WinterArcApp
import com.winterarc101.app.data.local.entity.AppSettingsEntity
import com.winterarc101.app.data.local.entity.CustomGoalEntity
import com.winterarc101.app.data.local.entity.CustomGoalLogEntity
import com.winterarc101.app.data.local.entity.DailyLogEntity
import com.winterarc101.app.data.local.entity.GoalNoteEntity
import com.winterarc101.app.data.local.entity.MeasurementEntity
import com.winterarc101.app.data.model.WinterArcConstants
import com.winterarc101.app.data.repository.HealthSyncOutcome
import com.winterarc101.app.domain.ArcTimeUtils
import com.winterarc101.app.domain.BodyMetrics
import com.winterarc101.app.domain.BodyMetricsCalculator
import com.winterarc101.app.domain.DailyTargetStatus
import com.winterarc101.app.domain.MedsRewardStatus
import com.winterarc101.app.domain.WeeklyCoreBreakdown
import com.winterarc101.app.health.HealthConnectAvailability
import com.winterarc101.app.health.HealthConnectManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

enum class AnalyticsTimeframe(val label: String, val days: Int) {
    DAYS_7("7 Days", 7),
    DAYS_30("30 Days", 30),
    ALL_101("All 101 Days", 101)
}

enum class CoreExerciseType {
    DECLINE_CRUNCHES,
    CABLE_CRUNCHES,
    HANGING_LEG_RAISES
}

data class CustomGoalItemState(
    val goal: CustomGoalEntity,
    val value: Double,
    val isCompleted: Boolean
)

data class WinterArcUiState(
    val selectedDate: LocalDate = ArcTimeUtils.logicalToday(),
    val todayDate: LocalDate = ArcTimeUtils.logicalToday(),
    val currentDayNumber: Int = WinterArcConstants.dayNumberForDate(ArcTimeUtils.logicalToday()),
    val daysRemaining: Int = WinterArcConstants.daysRemainingFrom(ArcTimeUtils.logicalToday()),
    val selectedLog: DailyLogEntity = DailyLogEntity(date = ArcTimeUtils.logicalToday().toString()),
    val selectedTargetStatus: DailyTargetStatus = BodyMetricsCalculator.evaluateDailyTargets(
        DailyLogEntity(date = ArcTimeUtils.logicalToday().toString())
    ),
    val streakDays: Int = 0,
    val weeklyAbsCount: Int = 0,
    val weeklyCoreBreakdown: WeeklyCoreBreakdown = WeeklyCoreBreakdown(),
    val medsRewardStatus: MedsRewardStatus = MedsRewardStatus(),
    val allDailyLogs: List<DailyLogEntity> = emptyList(),
    val allMeasurements: List<MeasurementEntity> = emptyList(),
    val selectedGoalNotes: Map<String, String> = emptyMap(),
    val allGoalNotes: List<GoalNoteEntity> = emptyList(),
    val customGoals: List<CustomGoalEntity> = emptyList(),
    val allCustomGoalLogs: List<CustomGoalLogEntity> = emptyList(),
    val scheduledCustomGoals: List<CustomGoalItemState> = emptyList(),
    val mandatoryCompletedCount: Int = 0,
    val mandatoryTotalCount: Int = 4,
    val baselineMeasurement: MeasurementEntity? = null,
    val latestMeasurement: MeasurementEntity? = null,
    val latestBodyMetrics: BodyMetrics? = null,
    val settings: AppSettingsEntity = AppSettingsEntity(),
    val analyticsTimeframe: AnalyticsTimeframe = AnalyticsTimeframe.DAYS_30,
    val isHealthConnectSyncing: Boolean = false,
    val healthConnectConnected: Boolean = false,
    val healthConnectAvailability: HealthConnectAvailability = HealthConnectAvailability.UNAVAILABLE,
    val statusMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as WinterArcApp).repository

    private val selectedDateFlow = MutableStateFlow(ArcTimeUtils.logicalToday())
    private val timeframeFlow = MutableStateFlow(AnalyticsTimeframe.DAYS_30)
    private val statusMessageFlow = MutableStateFlow<String?>(null)
    private val isSyncingFlow = MutableStateFlow(false)
    private val hcConnectedFlow = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            refreshHealthConnectStatus()
            repository.runOneTimeWorkoutBackfillIfNeeded()
        }
    }

    val uiState: StateFlow<WinterArcUiState> = combine(
        selectedDateFlow,
        repository.allDailyLogs,
        repository.allMeasurements,
        repository.settings,
        timeframeFlow,
        statusMessageFlow,
        isSyncingFlow,
        hcConnectedFlow,
        repository.allGoalNotes,
        repository.allCustomGoals,
        repository.allCustomGoalLogs
    ) { values ->
        val selectedDate = values[0] as LocalDate
        @Suppress("UNCHECKED_CAST")
        val logs = values[1] as List<DailyLogEntity>
        @Suppress("UNCHECKED_CAST")
        val measurements = values[2] as List<MeasurementEntity>
        val settings = values[3] as AppSettingsEntity
        val timeframe = values[4] as AnalyticsTimeframe
        val message = values[5] as String?
        val isSyncing = values[6] as Boolean
        val hcConnected = values[7] as Boolean
        @Suppress("UNCHECKED_CAST")
        val allNotes = values[8] as List<GoalNoteEntity>
        @Suppress("UNCHECKED_CAST")
        val customGoals = values[9] as List<CustomGoalEntity>
        @Suppress("UNCHECKED_CAST")
        val customGoalLogs = values[10] as List<CustomGoalLogEntity>

        val today = ArcTimeUtils.logicalToday()
        val selectedDateStr = selectedDate.toString()
        val existingLog = logs.firstOrNull { it.date == selectedDateStr }
        val effectiveExamMode = existingLog?.isExamMode ?: settings.examModeEnabled
        val selectedLog = existingLog ?: DailyLogEntity(
            date = selectedDateStr,
            isExamMode = effectiveExamMode
        )

        val baseline = measurements.firstOrNull { it.isBaseline } ?: measurements.firstOrNull()
        val rawLatest = measurements.lastOrNull()
        val latest = rawLatest?.let { last ->
            MeasurementEntity(
                id = last.id,
                date = last.date,
                loggedAtTime = last.loggedAtTime,
                isBaseline = last.isBaseline,
                isFastedMorning = last.isFastedMorning,
                weightKg = measurements.lastOrNull { it.weightKg != null }?.weightKg,
                navelWaistCm = measurements.lastOrNull { it.navelWaistCm != null }?.navelWaistCm,
                naturalWaistCm = measurements.lastOrNull { it.naturalWaistCm != null }?.naturalWaistCm,
                hipsCm = measurements.lastOrNull { it.hipsCm != null }?.hipsCm,
                shouldersCm = measurements.lastOrNull { it.shouldersCm != null }?.shouldersCm,
                chestCm = measurements.lastOrNull { it.chestCm != null }?.chestCm,
                neckCm = measurements.lastOrNull { it.neckCm != null }?.neckCm,
                thighCm = measurements.lastOrNull { it.thighCm != null }?.thighCm,
                bicepCm = measurements.lastOrNull { it.bicepCm != null }?.bicepCm,
                forearmCm = measurements.lastOrNull { it.forearmCm != null }?.forearmCm,
                createdAtEpochMillis = last.createdAtEpochMillis
            )
        }
        val metrics = latest?.let { BodyMetricsCalculator.calculateBodyMetrics(it) }

        val notesForSelectedDate = allNotes
            .filter { it.date == selectedDateStr && it.note.isNotBlank() }
            .associate { it.goalType to it.note }

        val coreBreakdown = BodyMetricsCalculator.calculateWeeklyCoreBreakdown(logs, selectedDate)
        val medsReward = BodyMetricsCalculator.calculateMedsRewardStatus(
            logs = logs,
            referenceDate = today,
            redeemedCount = settings.cheatMealsRedeemed
        )
        val targetStatus = BodyMetricsCalculator.evaluateDailyTargets(selectedLog, effectiveExamMode)
        val scheduledCustom = customGoals
            .filter { BodyMetricsCalculator.isCustomGoalScheduledOnDate(it, selectedDate) }
            .map { goal ->
                val (value, completed) = BodyMetricsCalculator.evaluateCustomGoalValue(goal, selectedDate, customGoalLogs)
                CustomGoalItemState(goal = goal, value = value, isCompleted = completed)
            }
        val mandatoryCustom = scheduledCustom.filter { it.goal.priority == "MANDATORY" }
        val mandatoryCompleted = targetStatus.completedCount + mandatoryCustom.count { it.isCompleted }
        val mandatoryTotal = 4 + mandatoryCustom.size

        WinterArcUiState(
            selectedDate = selectedDate,
            todayDate = today,
            currentDayNumber = WinterArcConstants.dayNumberForDate(selectedDate),
            daysRemaining = WinterArcConstants.daysRemainingFrom(today),
            selectedLog = selectedLog,
            selectedTargetStatus = targetStatus,
            streakDays = BodyMetricsCalculator.calculateStreak(logs, today),
            weeklyAbsCount = coreBreakdown.total,
            weeklyCoreBreakdown = coreBreakdown,
            medsRewardStatus = medsReward,
            allDailyLogs = logs,
            allMeasurements = measurements,
            selectedGoalNotes = notesForSelectedDate,
            allGoalNotes = allNotes,
            customGoals = customGoals,
            allCustomGoalLogs = customGoalLogs,
            scheduledCustomGoals = scheduledCustom,
            mandatoryCompletedCount = mandatoryCompleted,
            mandatoryTotalCount = mandatoryTotal,
            baselineMeasurement = baseline,
            latestMeasurement = latest,
            latestBodyMetrics = metrics,
            settings = settings,
            analyticsTimeframe = timeframe,
            isHealthConnectSyncing = isSyncing,
            healthConnectConnected = hcConnected,
            healthConnectAvailability = HealthConnectManager.checkAvailability(getApplication()),
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WinterArcUiState()
    )

    fun selectDate(date: LocalDate) {
        selectedDateFlow.value = date
    }

    fun stepSelectedDate(deltaDays: Long) {
        val next = selectedDateFlow.value.plusDays(deltaDays)
        if (!next.isBefore(WinterArcConstants.START_DATE) && !next.isAfter(WinterArcConstants.GOAL_DATE)) {
            selectedDateFlow.value = next
        }
    }

    fun setTimeframe(timeframe: AnalyticsTimeframe) {
        timeframeFlow.value = timeframe
    }

    fun clearStatusMessage() {
        statusMessageFlow.value = null
    }

    fun toggleExamMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleExamMode(enabled)
        }
    }

    fun updateCalories(newCalories: Int) {
        val current = uiState.value.selectedLog
        saveLog(current.copy(calories = newCalories.coerceAtLeast(0), caloriesManualOverride = true))
    }

    fun addCalories(delta: Int) {
        val current = uiState.value.selectedLog
        saveLog(current.copy(calories = (current.calories + delta).coerceAtLeast(0), caloriesManualOverride = true))
    }

    fun updateProtein(newProtein: Double) {
        val current = uiState.value.selectedLog
        val rounded = (kotlin.math.round(newProtein.coerceAtLeast(0.0) * 10.0) / 10.0)
        saveLog(current.copy(proteinGrams = rounded, proteinManualOverride = true))
    }

    fun addProtein(delta: Double) {
        val current = uiState.value.selectedLog
        val rounded = (kotlin.math.round((current.proteinGrams + delta).coerceAtLeast(0.0) * 10.0) / 10.0)
        saveLog(current.copy(proteinGrams = rounded, proteinManualOverride = true))
    }

    fun toggleMedsAfterLunch(done: Boolean) {
        val current = uiState.value.selectedLog
        saveLog(current.copy(medsAfterLunchDone = done))
    }

    fun toggleMedsAfterDinner(done: Boolean) {
        val current = uiState.value.selectedLog
        saveLog(current.copy(medsAfterDinnerDone = done))
    }

    fun redeemCheatMeal() {
        viewModelScope.launch {
            repository.redeemCheatMeal()
            statusMessageFlow.value = "Cheat meal redeemed — enjoy!"
        }
    }

    fun updateSteps(newSteps: Int) {
        val current = uiState.value.selectedLog
        saveLog(current.copy(steps = newSteps.coerceAtLeast(0), stepsManualOverride = true))
    }

    fun addSteps(delta: Int) {
        val current = uiState.value.selectedLog
        saveLog(current.copy(steps = (current.steps + delta).coerceAtLeast(0), stepsManualOverride = true))
    }

    fun refreshHealthConnectStatus() {
        viewModelScope.launch {
            hcConnectedFlow.value = HealthConnectManager.hasAnyPermission(getApplication())
        }
    }

    fun resyncAllWorkouts() {
        viewModelScope.launch {
            isSyncingFlow.value = true
            try {
                val updated = repository.syncWorkoutsOnlyForDateRange(
                    startDate = WinterArcConstants.START_DATE,
                    endDate = ArcTimeUtils.logicalToday()
                )
                statusMessageFlow.value = when {
                    updated < 0 -> "Connect Health Connect in Settings first"
                    updated > 0 -> "Re-synced workouts across $updated day(s)"
                    else -> "All workouts are up to date"
                }
            } finally {
                isSyncingFlow.value = false
            }
        }
    }

    fun syncHealthConnect(force: Boolean = false, showFeedback: Boolean = false) {
        viewModelScope.launch {
            isSyncingFlow.value = true
            try {
                val connected = HealthConnectManager.hasAnyPermission(getApplication())
                hcConnectedFlow.value = connected
                if (!connected) {
                    if (showFeedback) {
                        statusMessageFlow.value = "Connect Health Connect in Settings first"
                    }
                    return@launch
                }
                val today = ArcTimeUtils.logicalToday()
                val yesterday = today.minusDays(1)
                val selected = uiState.value.selectedDate

                repository.runOneTimeWorkoutBackfillIfNeeded()

                val datesToSync = linkedSetOf(selected, today)
                if (!yesterday.isBefore(WinterArcConstants.START_DATE)) {
                    datesToSync.add(yesterday)
                }

                var anyUpdated = false
                var notConnected = false
                for (d in datesToSync) {
                    when (val result = repository.syncFromHealthConnect(d, force = force)) {
                        is HealthSyncOutcome.Synced -> {
                            if (result.stepsUpdated || result.nutritionUpdated ||
                                result.sleepUpdated || result.workoutsUpdated
                            ) {
                                anyUpdated = true
                            }
                        }
                        HealthSyncOutcome.NotConnected -> {
                            notConnected = true
                            break
                        }
                    }
                }

                if (showFeedback) {
                    statusMessageFlow.value = when {
                        notConnected -> "Health Connect permissions not granted"
                        anyUpdated -> "Synced from Health Connect"
                        else -> "Health Connect is up to date"
                    }
                }
            } finally {
                isSyncingFlow.value = false
            }
        }
    }

    fun updateSleep(hours: Double, bedtime: String? = null, wakeTime: String? = null) {
        val current = uiState.value.selectedLog
        saveLog(
            current.copy(
                sleepHours = hours.coerceIn(0.0, 24.0),
                bedtime = bedtime ?: current.bedtime,
                wakeTime = wakeTime ?: current.wakeTime,
                sleepManualOverride = true
            )
        )
    }

    fun incrementCoreExercise(type: CoreExerciseType) {
        val current = uiState.value.selectedLog
        val updated = when (type) {
            CoreExerciseType.DECLINE_CRUNCHES -> current.copy(declineCrunchesCount = current.declineCrunchesCount + 1)
            CoreExerciseType.CABLE_CRUNCHES -> current.copy(cableCrunchesCount = current.cableCrunchesCount + 1)
            CoreExerciseType.HANGING_LEG_RAISES -> current.copy(hangingLegRaisesCount = current.hangingLegRaisesCount + 1)
        }
        saveLog(updated)
    }

    fun decrementCoreExercise(type: CoreExerciseType) {
        val current = uiState.value.selectedLog
        val currentCount = when (type) {
            CoreExerciseType.DECLINE_CRUNCHES -> current.declineCrunchesCount
            CoreExerciseType.CABLE_CRUNCHES -> current.cableCrunchesCount
            CoreExerciseType.HANGING_LEG_RAISES -> current.hangingLegRaisesCount
        }
        if (currentCount > 0) {
            val updated = when (type) {
                CoreExerciseType.DECLINE_CRUNCHES -> current.copy(declineCrunchesCount = currentCount - 1)
                CoreExerciseType.CABLE_CRUNCHES -> current.copy(cableCrunchesCount = currentCount - 1)
                CoreExerciseType.HANGING_LEG_RAISES -> current.copy(hangingLegRaisesCount = currentCount - 1)
            }
            saveLog(updated)
            return
        }

        // If today's count for this exercise is 0, decrement the most recent day in the same ISO week with count > 0
        val selected = uiState.value.selectedDate
        val weekStart = selected.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
        val weekEnd = weekStart.plusDays(6)
        val candidate = uiState.value.allDailyLogs
            .filter {
                val d = runCatching { LocalDate.parse(it.date) }.getOrNull() ?: return@filter false
                val cnt = when (type) {
                    CoreExerciseType.DECLINE_CRUNCHES -> it.declineCrunchesCount
                    CoreExerciseType.CABLE_CRUNCHES -> it.cableCrunchesCount
                    CoreExerciseType.HANGING_LEG_RAISES -> it.hangingLegRaisesCount
                }
                !d.isBefore(weekStart) && !d.isAfter(weekEnd) && cnt > 0
            }
            .maxByOrNull { it.date }
        if (candidate != null) {
            val updated = when (type) {
                CoreExerciseType.DECLINE_CRUNCHES -> candidate.copy(declineCrunchesCount = (candidate.declineCrunchesCount - 1).coerceAtLeast(0))
                CoreExerciseType.CABLE_CRUNCHES -> candidate.copy(cableCrunchesCount = (candidate.cableCrunchesCount - 1).coerceAtLeast(0))
                CoreExerciseType.HANGING_LEG_RAISES -> candidate.copy(hangingLegRaisesCount = (candidate.hangingLegRaisesCount - 1).coerceAtLeast(0))
            }
            saveLog(updated)
        }
    }

    fun upsertCustomGoal(goal: CustomGoalEntity) {
        viewModelScope.launch {
            repository.saveCustomGoal(goal)
            statusMessageFlow.value = if (goal.id == 0L) "Goal added" else "Goal updated"
        }
    }

    fun deleteCustomGoal(goalId: Long) {
        viewModelScope.launch {
            repository.deleteCustomGoal(goalId)
            statusMessageFlow.value = "Goal deleted"
        }
    }

    fun updateCustomGoalValue(goalId: Long, value: Double) {
        val dateStr = uiState.value.selectedDate.toString()
        viewModelScope.launch {
            repository.saveCustomGoalValue(dateStr, goalId, value)
        }
    }

    fun stepCustomGoalCounter(goalId: Long, delta: Double) {
        val currentVal = uiState.value.scheduledCustomGoals
            .firstOrNull { it.goal.id == goalId }
            ?.value ?: 0.0
        val nextVal = (currentVal + delta).coerceAtLeast(0.0)
        updateCustomGoalValue(goalId, nextVal)
    }

    private fun saveLog(log: DailyLogEntity) {
        viewModelScope.launch {
            val withExam = log.copy(
                isExamMode = if (log.date == ArcTimeUtils.logicalToday().toString()) {
                    uiState.value.settings.examModeEnabled
                } else {
                    log.isExamMode
                }
            )
            repository.saveDailyLog(withExam)
        }
    }

    fun addMeasurement(measurement: MeasurementEntity) {
        viewModelScope.launch {
            repository.addMeasurement(measurement)
            statusMessageFlow.value = "Measurement logged for ${measurement.date}"
        }
    }

    fun deleteMeasurement(id: Long) {
        viewModelScope.launch {
            repository.deleteMeasurement(id)
            statusMessageFlow.value = "Measurement deleted"
        }
    }

    fun saveGoalNote(goalType: String, note: String) {
        val dateStr = uiState.value.selectedDate.toString()
        viewModelScope.launch {
            repository.saveGoalNote(dateStr, goalType, note)
        }
    }

    fun saveGoalNoteForDate(date: LocalDate, goalType: String, note: String) {
        viewModelScope.launch {
            repository.saveGoalNote(date.toString(), goalType, note)
        }
    }

    private fun logForDate(date: LocalDate): DailyLogEntity {
        val dateStr = date.toString()
        return uiState.value.allDailyLogs.firstOrNull { it.date == dateStr }
            ?: DailyLogEntity(
                date = dateStr,
                isExamMode = uiState.value.settings.examModeEnabled
            )
    }

    fun updateCaloriesForDate(date: LocalDate, newCalories: Int) {
        val current = logForDate(date)
        saveLog(current.copy(calories = newCalories.coerceAtLeast(0), caloriesManualOverride = true))
    }

    fun updateProteinForDate(date: LocalDate, newProtein: Double) {
        val current = logForDate(date)
        val rounded = (kotlin.math.round(newProtein.coerceAtLeast(0.0) * 10.0) / 10.0)
        saveLog(current.copy(proteinGrams = rounded, proteinManualOverride = true))
    }

    fun updateSleepForDate(date: LocalDate, hours: Double, bedtime: String? = null, wakeTime: String? = null) {
        val current = logForDate(date)
        saveLog(
            current.copy(
                sleepHours = hours.coerceIn(0.0, 24.0),
                bedtime = bedtime ?: current.bedtime,
                wakeTime = wakeTime ?: current.wakeTime,
                sleepManualOverride = true
            )
        )
    }

    fun incrementCoreExerciseForDate(date: LocalDate, type: CoreExerciseType) {
        val current = logForDate(date)
        val updated = when (type) {
            CoreExerciseType.DECLINE_CRUNCHES -> current.copy(declineCrunchesCount = current.declineCrunchesCount + 1)
            CoreExerciseType.CABLE_CRUNCHES -> current.copy(cableCrunchesCount = current.cableCrunchesCount + 1)
            CoreExerciseType.HANGING_LEG_RAISES -> current.copy(hangingLegRaisesCount = current.hangingLegRaisesCount + 1)
        }
        saveLog(updated)
    }

    fun decrementCoreExerciseForDate(date: LocalDate, type: CoreExerciseType) {
        val current = logForDate(date)
        val currentCount = when (type) {
            CoreExerciseType.DECLINE_CRUNCHES -> current.declineCrunchesCount
            CoreExerciseType.CABLE_CRUNCHES -> current.cableCrunchesCount
            CoreExerciseType.HANGING_LEG_RAISES -> current.hangingLegRaisesCount
        }
        if (currentCount > 0) {
            val updated = when (type) {
                CoreExerciseType.DECLINE_CRUNCHES -> current.copy(declineCrunchesCount = currentCount - 1)
                CoreExerciseType.CABLE_CRUNCHES -> current.copy(cableCrunchesCount = currentCount - 1)
                CoreExerciseType.HANGING_LEG_RAISES -> current.copy(hangingLegRaisesCount = currentCount - 1)
            }
            saveLog(updated)
            return
        }
        val weekStart = date.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
        val weekEnd = weekStart.plusDays(6)
        val candidate = uiState.value.allDailyLogs
            .filter {
                val d = runCatching { LocalDate.parse(it.date) }.getOrNull() ?: return@filter false
                val cnt = when (type) {
                    CoreExerciseType.DECLINE_CRUNCHES -> it.declineCrunchesCount
                    CoreExerciseType.CABLE_CRUNCHES -> it.cableCrunchesCount
                    CoreExerciseType.HANGING_LEG_RAISES -> it.hangingLegRaisesCount
                }
                !d.isBefore(weekStart) && !d.isAfter(weekEnd) && cnt > 0
            }
            .maxByOrNull { it.date }
        if (candidate != null) {
            val updated = when (type) {
                CoreExerciseType.DECLINE_CRUNCHES -> candidate.copy(declineCrunchesCount = (candidate.declineCrunchesCount - 1).coerceAtLeast(0))
                CoreExerciseType.CABLE_CRUNCHES -> candidate.copy(cableCrunchesCount = (candidate.cableCrunchesCount - 1).coerceAtLeast(0))
                CoreExerciseType.HANGING_LEG_RAISES -> candidate.copy(hangingLegRaisesCount = (candidate.hangingLegRaisesCount - 1).coerceAtLeast(0))
            }
            saveLog(updated)
        }
    }

    fun updateSettings(settings: AppSettingsEntity) {
        viewModelScope.launch {
            repository.updateSettings(settings)
        }
    }

    suspend fun exportBackupJson(): String = repository.exportToJson()

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            runCatching {
                repository.importFromJson(rawJson)
            }.onSuccess {
                statusMessageFlow.value = "Backup restored successfully"
            }.onFailure { err ->
                statusMessageFlow.value = "Import failed: ${err.localizedMessage ?: "Invalid JSON"}"
            }
        }
    }
}
