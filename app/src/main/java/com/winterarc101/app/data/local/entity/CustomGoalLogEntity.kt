package com.winterarc101.app.data.local.entity

import androidx.room.Entity
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "custom_goal_logs",
    primaryKeys = ["date", "goalId"]
)
data class CustomGoalLogEntity(
    val date: String, // ISO yyyy-MM-dd
    val goalId: Long,
    val value: Double = 0.0,
    val updatedAtEpochMillis: Long = System.currentTimeMillis()
)
