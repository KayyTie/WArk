package com.winterarc101.app.data.local.entity

import androidx.room.Entity
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "goal_notes",
    primaryKeys = ["date", "goalType"]
)
data class GoalNoteEntity(
    val date: String, // ISO yyyy-MM-dd
    val goalType: String, // CALORIES, PROTEIN, STEPS, SLEEP, CORE, WORKOUTS
    val note: String,
    val updatedAtEpochMillis: Long = System.currentTimeMillis()
)
