package com.winterarc101.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "daily_logs")
data class DailyLogEntity(
    @PrimaryKey
    val date: String, // ISO yyyy-MM-dd
    val calories: Int = 0,
    val proteinGrams: Double = 0.0,
    val steps: Int = 0,
    val sleepHours: Double = 0.0,
    val bedtime: String = "",
    val wakeTime: String = "",
    val cableCrunchesDone: Boolean = false,
    val hangingLegRaisesDone: Boolean = false,
    val declineCrunchesDone: Boolean = false,
    val coreSessionsCount: Int = 0,
    val declineCrunchesCount: Int = 0,
    val cableCrunchesCount: Int = 0,
    val hangingLegRaisesCount: Int = 0,
    val medsAfterLunchDone: Boolean = false,
    val medsAfterDinnerDone: Boolean = false,
    val isExamMode: Boolean = false,
    val caloriesManualOverride: Boolean = false,
    val proteinManualOverride: Boolean = false,
    val stepsManualOverride: Boolean = false,
    val sleepManualOverride: Boolean = false,
    val syncedWorkoutsSummary: String = "",
    val syncedWorkoutMinutes: Int = 0,
    val syncedWorkoutCount: Int = 0,
    val updatedAtEpochMillis: Long = System.currentTimeMillis()
)
