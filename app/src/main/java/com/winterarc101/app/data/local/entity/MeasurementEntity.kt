package com.winterarc101.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "measurements")
data class MeasurementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // ISO yyyy-MM-dd
    val loggedAtTime: String = "", // HH:mm local time
    val isBaseline: Boolean = false,
    val isFastedMorning: Boolean = true,
    val weightKg: Double? = null,
    val navelWaistCm: Double? = null,
    val naturalWaistCm: Double? = null,
    val hipsCm: Double? = null,
    val shouldersCm: Double? = null,
    val chestCm: Double? = null,
    val neckCm: Double? = null,
    val thighCm: Double? = null,
    val bicepCm: Double? = null,
    val forearmCm: Double? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis()
)
