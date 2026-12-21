package com.winterarc101.app.data.repository

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.winterarc101.app.data.backup.BackupJsonCodec
import com.winterarc101.app.data.backup.WinterArcBackupPayload
import com.winterarc101.app.data.local.WinterArcDatabase
import com.winterarc101.app.data.local.dao.WinterArcDao
import com.winterarc101.app.data.local.entity.AppSettingsEntity
import com.winterarc101.app.data.local.entity.CustomGoalEntity
import com.winterarc101.app.data.local.entity.CustomGoalLogEntity
import com.winterarc101.app.data.local.entity.DailyLogEntity
import com.winterarc101.app.data.local.entity.GoalNoteEntity
import com.winterarc101.app.data.local.entity.MeasurementEntity
import com.winterarc101.app.data.model.WinterArcConstants
import com.winterarc101.app.domain.ArcTimeUtils
import com.winterarc101.app.health.HealthConnectManager
import com.winterarc101.app.notifications.NotificationScheduler
import com.winterarc101.app.widget.WinterArcWidget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

sealed class HealthSyncOutcome {
    data class Synced(
        val stepsUpdated: Boolean,
        val nutritionUpdated: Boolean,
        val sleepUpdated: Boolean,
        val workoutsUpdated: Boolean
    ) : HealthSyncOutcome()
    data object NotConnected : HealthSyncOutcome()
}

class WinterArcRepository(
    private val context: Context,
    private val dao: WinterArcDao
) {
    val allDailyLogs: Flow<List<DailyLogEntity>> = dao.observeAllDailyLogs()
    val allMeasurements: Flow<List<MeasurementEntity>> = dao.observeAllMeasurements()
    val allGoalNotes: Flow<List<GoalNoteEntity>> = dao.observeAllGoalNotes()
    val allCustomGoals: Flow<List<CustomGoalEntity>> = dao.observeActiveCustomGoals()
    val allCustomGoalLogs: Flow<List<CustomGoalLogEntity>> = dao.observeAllCustomGoalLogs()
    val settings: Flow<AppSettingsEntity> = dao.observeSettings().map { it ?: AppSettingsEntity() }

    suspend fun ensureSeeded() {
        WinterArcDatabase.seedInitialData(dao)
    }

    suspend fun getOrCreateDailyLog(date: String, examMode: Boolean): DailyLogEntity {
        return dao.getDailyLogOnce(date) ?: DailyLogEntity(
            date = date,
            isExamMode = examMode
        )
    }

    suspend fun saveDailyLog(log: DailyLogEntity) {
        dao.upsertDailyLog(log.copy(updatedAtEpochMillis = System.currentTimeMillis()))
        refreshWidgets()
    }

    suspend fun toggleExamMode(enabled: Boolean) {
        val current = dao.getSettingsOnce() ?: AppSettingsEntity()
        val updated = current.copy(examModeEnabled = enabled)
        dao.upsertSettings(updated)

        // Also update today's log examMode flag so today's targets reflect it immediately
        val todayStr = ArcTimeUtils.logicalToday().toString()
        val todayLog = dao.getDailyLogOnce(todayStr) ?: DailyLogEntity(date = todayStr)
        dao.upsertDailyLog(todayLog.copy(isExamMode = enabled, updatedAtEpochMillis = System.currentTimeMillis()))

        NotificationScheduler.scheduleAll(context, updated)
        refreshWidgets()
    }

    suspend fun updateSettings(settings: AppSettingsEntity) {
        dao.upsertSettings(settings)
        refreshWidgets()
        NotificationScheduler.scheduleAll(context, settings)
    }

    suspend fun redeemCheatMeal() {
        val current = dao.getSettingsOnce() ?: AppSettingsEntity()
        dao.upsertSettings(current.copy(cheatMealsRedeemed = current.cheatMealsRedeemed + 1))
    }

    suspend fun addMeasurement(measurement: MeasurementEntity) {
        dao.insertMeasurement(measurement)
        refreshWidgets()
    }

    suspend fun deleteMeasurement(id: Long) {
        dao.deleteMeasurementById(id)
        refreshWidgets()
    }

    suspend fun saveGoalNote(date: String, goalType: String, rawNote: String) {
        val trimmed = rawNote.trim()
        if (trimmed.isEmpty()) {
            dao.deleteGoalNote(date, goalType)
        } else {
            dao.upsertGoalNote(
                GoalNoteEntity(
                    date = date,
                    goalType = goalType,
                    note = trimmed
                )
            )
        }
    }

    suspend fun saveCustomGoal(goal: CustomGoalEntity) {
        dao.upsertCustomGoal(goal)
        refreshWidgets()
    }

    suspend fun deleteCustomGoal(goalId: Long) {
        dao.deleteCustomGoalLogsByGoalId(goalId)
        dao.deleteCustomGoalById(goalId)
        refreshWidgets()
    }

    suspend fun saveCustomGoalValue(date: String, goalId: Long, value: Double) {
        dao.upsertCustomGoalLog(
            CustomGoalLogEntity(
                date = date,
                goalId = goalId,
                value = value.coerceAtLeast(0.0),
                updatedAtEpochMillis = System.currentTimeMillis()
            )
        )
        refreshWidgets()
    }

    suspend fun exportToJson(): String {
        ensureSeeded()
        val payload = WinterArcBackupPayload(
            settings = dao.getSettingsOnce() ?: AppSettingsEntity(),
            dailyLogs = dao.getAllDailyLogsOnce(),
            measurements = dao.getAllMeasurementsOnce(),
            goalNotes = dao.getAllGoalNotesOnce(),
            customGoals = dao.getAllCustomGoalsOnce(),
            customGoalLogs = dao.getAllCustomGoalLogsOnce()
        )
        return BackupJsonCodec.encode(payload)
    }

    suspend fun importFromJson(rawJson: String) {
        val payload = BackupJsonCodec.decode(rawJson)
        dao.deleteAllDailyLogs()
        dao.deleteAllMeasurements()
        dao.deleteAllGoalNotes()
        dao.deleteAllCustomGoalLogs()
        dao.deleteAllCustomGoals()
        dao.upsertSettings(payload.settings.copy(id = 1))
        dao.insertDailyLogs(payload.dailyLogs)
        dao.insertMeasurements(payload.measurements)
        dao.insertGoalNotes(payload.goalNotes)
        dao.insertCustomGoals(payload.customGoals)
        dao.insertCustomGoalLogs(payload.customGoalLogs)
        ensureSeeded()
        NotificationScheduler.scheduleAll(context, payload.settings.copy(id = 1))
        refreshWidgets()
    }

    suspend fun refreshWidgets() {
        runCatching {
            WinterArcWidget().updateAll(context)
        }
    }

    suspend fun syncFromHealthConnect(
        date: LocalDate = ArcTimeUtils.logicalToday(),
        force: Boolean = false
    ): HealthSyncOutcome {
        ensureSeeded()
        val snapshot = HealthConnectManager.readDailySnapshot(context, date)
            ?: return HealthSyncOutcome.NotConnected

        val currentSettings = dao.getSettingsOnce() ?: AppSettingsEntity()
        val dateStr = date.toString()
        val existingLog = dao.getDailyLogOnce(dateStr) ?: DailyLogEntity(
            date = dateStr,
            isExamMode = currentSettings.examModeEnabled
        )

        var updatedLog = existingLog
        var stepsUpdated = false
        var nutritionUpdated = false
        var sleepUpdated = false
        var workoutsUpdated = false

        if (snapshot.steps != null) {
            if (existingLog.steps != snapshot.steps || existingLog.stepsManualOverride) {
                updatedLog = updatedLog.copy(
                    steps = snapshot.steps,
                    stepsManualOverride = false
                )
                stepsUpdated = true
            }
        }

        if (snapshot.nutritionRecordsFound > 0) {
            if (snapshot.calories != null && (!existingLog.caloriesManualOverride || force)) {
                if (existingLog.calories != snapshot.calories || force) {
                    updatedLog = updatedLog.copy(
                        calories = snapshot.calories,
                        caloriesManualOverride = false
                    )
                    nutritionUpdated = true
                }
            }
            if (snapshot.proteinGrams != null && (!existingLog.proteinManualOverride || force)) {
                if (existingLog.proteinGrams != snapshot.proteinGrams || force) {
                    updatedLog = updatedLog.copy(
                        proteinGrams = snapshot.proteinGrams,
                        proteinManualOverride = false
                    )
                    nutritionUpdated = true
                }
            }
        }

        if (snapshot.sleepHours != null && (!existingLog.sleepManualOverride || force)) {
            if (existingLog.sleepHours != snapshot.sleepHours || force) {
                updatedLog = updatedLog.copy(
                    sleepHours = snapshot.sleepHours,
                    bedtime = snapshot.bedtime ?: existingLog.bedtime,
                    wakeTime = snapshot.wakeTime ?: existingLog.wakeTime,
                    sleepManualOverride = false
                )
                sleepUpdated = true
            }
        }

        if (existingLog.syncedWorkoutsSummary != snapshot.workoutsSummary ||
            existingLog.syncedWorkoutCount != snapshot.workoutCount ||
            existingLog.syncedWorkoutMinutes != snapshot.workoutTotalMinutes
        ) {
            updatedLog = updatedLog.copy(
                syncedWorkoutsSummary = snapshot.workoutsSummary,
                syncedWorkoutMinutes = snapshot.workoutTotalMinutes,
                syncedWorkoutCount = snapshot.workoutCount
            )
            workoutsUpdated = true
        }
        if (snapshot.workoutCount > 0) {
            if (snapshot.cableCrunchesDetected && !existingLog.cableCrunchesDone) {
                updatedLog = updatedLog.copy(
                    cableCrunchesDone = true,
                    cableCrunchesCount = (updatedLog.cableCrunchesCount + 1).coerceAtLeast(1)
                )
                workoutsUpdated = true
            }
            if (snapshot.hangingLegRaisesDetected && !existingLog.hangingLegRaisesDone) {
                updatedLog = updatedLog.copy(
                    hangingLegRaisesDone = true,
                    hangingLegRaisesCount = (updatedLog.hangingLegRaisesCount + 1).coerceAtLeast(1)
                )
                workoutsUpdated = true
            }
            if (snapshot.declineCrunchesDetected && !existingLog.declineCrunchesDone) {
                updatedLog = updatedLog.copy(
                    declineCrunchesDone = true,
                    declineCrunchesCount = (updatedLog.declineCrunchesCount + 1).coerceAtLeast(1)
                )
                workoutsUpdated = true
            }
        }

        if (updatedLog != existingLog) {
            dao.upsertDailyLog(updatedLog.copy(updatedAtEpochMillis = System.currentTimeMillis()))
        }

        val debugLine = "Steps: ${snapshot.steps ?: 0} | Sleep sessions found: ${snapshot.sleepSessionsFound} (${snapshot.sleepHours ?: 0.0}h) | Workouts found: ${snapshot.workoutCount}"
        dao.upsertSettings(
            currentSettings.copy(
                healthConnectLastSyncMillis = System.currentTimeMillis(),
                healthConnectLastSyncDebug = debugLine
            )
        )
        refreshWidgets()

        return HealthSyncOutcome.Synced(
            stepsUpdated = stepsUpdated,
            nutritionUpdated = nutritionUpdated,
            sleepUpdated = sleepUpdated,
            workoutsUpdated = workoutsUpdated
        )
    }

    /**
     * Loops through every logical day from [startDate] to [endDate] and overwrites only the
     * synced Health Connect workout fields without touching manual Calories, Protein, Sleep,
     * Core, or Notes. Returns the number of days updated, or -1 if Health Connect isn't connected.
     */
    suspend fun syncWorkoutsOnlyForDateRange(
        startDate: LocalDate = WinterArcConstants.START_DATE,
        endDate: LocalDate = ArcTimeUtils.logicalToday()
    ): Int {
        if (!HealthConnectManager.hasAnyPermission(context)) return -1
        ensureSeeded()
        val currentSettings = dao.getSettingsOnce() ?: AppSettingsEntity()
        var updatedCount = 0
        var cursor = startDate
        val clampedEnd = maxOf(startDate, endDate)

        while (!cursor.isAfter(clampedEnd)) {
            val snapshot = HealthConnectManager.readDailySnapshot(context, cursor) ?: break
            val dateStr = cursor.toString()
            val existing = dao.getDailyLogOnce(dateStr)

            if (existing != null) {
                if (existing.syncedWorkoutsSummary != snapshot.workoutsSummary ||
                    existing.syncedWorkoutMinutes != snapshot.workoutTotalMinutes ||
                    existing.syncedWorkoutCount != snapshot.workoutCount
                ) {
                    dao.upsertDailyLog(
                        existing.copy(
                            syncedWorkoutsSummary = snapshot.workoutsSummary,
                            syncedWorkoutMinutes = snapshot.workoutTotalMinutes,
                            syncedWorkoutCount = snapshot.workoutCount,
                            updatedAtEpochMillis = System.currentTimeMillis()
                        )
                    )
                    updatedCount++
                }
            } else if (snapshot.workoutCount > 0) {
                dao.upsertDailyLog(
                    DailyLogEntity(
                        date = dateStr,
                        isExamMode = currentSettings.examModeEnabled,
                        syncedWorkoutsSummary = snapshot.workoutsSummary,
                        syncedWorkoutMinutes = snapshot.workoutTotalMinutes,
                        syncedWorkoutCount = snapshot.workoutCount,
                        updatedAtEpochMillis = System.currentTimeMillis()
                    )
                )
                updatedCount++
            }
            cursor = cursor.plusDays(1)
        }

        if (updatedCount > 0) {
            refreshWidgets()
        }
        return updatedCount
    }

    suspend fun runOneTimeWorkoutBackfillIfNeeded() {
        val prefs = context.getSharedPreferences("winter_arc_prefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean("workouts_backfilled_v2", false)) return
        if (!HealthConnectManager.hasAnyPermission(context)) return
        val result = syncWorkoutsOnlyForDateRange(
            startDate = WinterArcConstants.START_DATE,
            endDate = ArcTimeUtils.logicalToday()
        )
        if (result >= 0) {
            prefs.edit().putBoolean("workouts_backfilled_v2", true).apply()
        }
    }
}
