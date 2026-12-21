package com.winterarc101.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "custom_goals")
data class CustomGoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val frequency: String = "DAILY", // DAILY, WEEKLY, MONTHLY, CUSTOM
    val customDaysMask: String = "", // Comma-separated DayOfWeek.value (1=Mon..7=Sun)
    val goalType: String = "TASK",   // COUNTDOWN, COUNTUP, TASK, COUNTER
    val targetValue: Double = 1.0,
    val unit: String = "",
    val priority: String = "OPTIONAL", // MANDATORY, OPTIONAL
    val checkboxLabels: String = "",   // Pipe-separated labels when TASK has multiple checkboxes
    val startDate: String = "2026-12-07", // Goal only appears on and after this LocalDate
    val isActive: Boolean = true,
    val createdAtEpochMillis: Long = System.currentTimeMillis()
)
