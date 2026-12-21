package com.winterarc101.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.winterarc101.app.data.local.entity.AppSettingsEntity
import com.winterarc101.app.data.local.entity.CustomGoalEntity
import com.winterarc101.app.data.local.entity.CustomGoalLogEntity
import com.winterarc101.app.data.local.entity.DailyLogEntity
import com.winterarc101.app.data.local.entity.GoalNoteEntity
import com.winterarc101.app.data.local.entity.MeasurementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WinterArcDao {
    // Daily Logs
    @Query("SELECT * FROM daily_logs ORDER BY date ASC")
    fun observeAllDailyLogs(): Flow<List<DailyLogEntity>>

    @Query("SELECT * FROM daily_logs ORDER BY date ASC")
    suspend fun getAllDailyLogsOnce(): List<DailyLogEntity>

    @Query("SELECT * FROM daily_logs WHERE date = :date LIMIT 1")
    fun observeDailyLog(date: String): Flow<DailyLogEntity?>

    @Query("SELECT * FROM daily_logs WHERE date = :date LIMIT 1")
    suspend fun getDailyLogOnce(date: String): DailyLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(log: DailyLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyLogs(logs: List<DailyLogEntity>)

    @Query("DELETE FROM daily_logs")
    suspend fun deleteAllDailyLogs()

    // Measurements
    @Query("SELECT * FROM measurements ORDER BY date ASC, id ASC")
    fun observeAllMeasurements(): Flow<List<MeasurementEntity>>

    @Query("SELECT * FROM measurements ORDER BY date ASC, id ASC")
    suspend fun getAllMeasurementsOnce(): List<MeasurementEntity>

    @Query("SELECT * FROM measurements ORDER BY date DESC, id DESC LIMIT 1")
    suspend fun getLatestMeasurementOnce(): MeasurementEntity?

    @Query("SELECT * FROM measurements WHERE isBaseline = 1 LIMIT 1")
    suspend fun getBaselineMeasurementOnce(): MeasurementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(measurement: MeasurementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurements(measurements: List<MeasurementEntity>)

    @Query("DELETE FROM measurements WHERE id = :id AND isBaseline = 0")
    suspend fun deleteMeasurementById(id: Long)

    @Query("DELETE FROM measurements")
    suspend fun deleteAllMeasurements()

    // Settings
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)

    // Goal Notes
    @Query("SELECT * FROM goal_notes ORDER BY date ASC, goalType ASC")
    fun observeAllGoalNotes(): Flow<List<GoalNoteEntity>>

    @Query("SELECT * FROM goal_notes ORDER BY date ASC, goalType ASC")
    suspend fun getAllGoalNotesOnce(): List<GoalNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGoalNote(note: GoalNoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoalNotes(notes: List<GoalNoteEntity>)

    @Query("DELETE FROM goal_notes WHERE date = :date AND goalType = :goalType")
    suspend fun deleteGoalNote(date: String, goalType: String)

    @Query("DELETE FROM goal_notes")
    suspend fun deleteAllGoalNotes()

    // Custom Goals
    @Query("SELECT * FROM custom_goals WHERE isActive = 1 ORDER BY id ASC")
    fun observeActiveCustomGoals(): Flow<List<CustomGoalEntity>>

    @Query("SELECT * FROM custom_goals ORDER BY id ASC")
    suspend fun getAllCustomGoalsOnce(): List<CustomGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomGoal(goal: CustomGoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomGoals(goals: List<CustomGoalEntity>)

    @Query("DELETE FROM custom_goals WHERE id = :id")
    suspend fun deleteCustomGoalById(id: Long)

    @Query("DELETE FROM custom_goals")
    suspend fun deleteAllCustomGoals()

    // Custom Goal Logs
    @Query("SELECT * FROM custom_goal_logs ORDER BY date ASC, goalId ASC")
    fun observeAllCustomGoalLogs(): Flow<List<CustomGoalLogEntity>>

    @Query("SELECT * FROM custom_goal_logs ORDER BY date ASC, goalId ASC")
    suspend fun getAllCustomGoalLogsOnce(): List<CustomGoalLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomGoalLog(log: CustomGoalLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomGoalLogs(logs: List<CustomGoalLogEntity>)

    @Query("DELETE FROM custom_goal_logs WHERE goalId = :goalId")
    suspend fun deleteCustomGoalLogsByGoalId(goalId: Long)

    @Query("DELETE FROM custom_goal_logs")
    suspend fun deleteAllCustomGoalLogs()
}
