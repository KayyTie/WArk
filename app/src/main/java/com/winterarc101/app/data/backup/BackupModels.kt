package com.winterarc101.app.data.backup

import com.winterarc101.app.data.local.entity.AppSettingsEntity
import com.winterarc101.app.data.local.entity.CustomGoalEntity
import com.winterarc101.app.data.local.entity.CustomGoalLogEntity
import com.winterarc101.app.data.local.entity.DailyLogEntity
import com.winterarc101.app.data.local.entity.GoalNoteEntity
import com.winterarc101.app.data.local.entity.MeasurementEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class WinterArcBackupPayload(
    val version: Int = 3,
    val exportedAtEpochMillis: Long = System.currentTimeMillis(),
    val settings: AppSettingsEntity,
    val dailyLogs: List<DailyLogEntity>,
    val measurements: List<MeasurementEntity>,
    val goalNotes: List<GoalNoteEntity> = emptyList(),
    val customGoals: List<CustomGoalEntity> = emptyList(),
    val customGoalLogs: List<CustomGoalLogEntity> = emptyList()
)

object BackupJsonCodec {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(payload: WinterArcBackupPayload): String = json.encodeToString(payload)

    fun decode(rawJson: String): WinterArcBackupPayload = json.decodeFromString(rawJson)
}
