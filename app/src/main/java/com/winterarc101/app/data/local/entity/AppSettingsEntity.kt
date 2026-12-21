package com.winterarc101.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey
    val id: Int = 1,
    val examModeEnabled: Boolean = false,
    val eveningReminderEnabled: Boolean = true,
    val eveningReminderHour: Int = 21,
    val eveningReminderMinute: Int = 0,
    val preBedReminderEnabled: Boolean = true,
    val preBedReminderHour: Int = 22,
    val preBedReminderMinute: Int = 0,
    val sundayWeighInEnabled: Boolean = true,
    val sundayWeighInHour: Int = 8,
    val sundayWeighInMinute: Int = 30,
    val checkpointAlertsEnabled: Boolean = true,
    val healthConnectAutoSyncEnabled: Boolean = true,
    val healthConnectLastSyncMillis: Long = 0L,
    val healthConnectLastSyncDebug: String = "",
    val medsAfterLunchEnabled: Boolean = true,
    val medsAfterLunchHour: Int = 14,
    val medsAfterLunchMinute: Int = 0,
    val medsAfterDinnerEnabled: Boolean = true,
    val medsAfterDinnerHour: Int = 21,
    val medsAfterDinnerMinute: Int = 30,
    val cheatMealsRedeemed: Int = 0,
    val widgetGoalKeys: String = "CALORIES,PROTEIN,STEPS,SLEEP",
    val widgetBgColorHex: String = "#080F1E",
    val widgetBorderColorHex: String = "#243558",
    val widgetBorderWidthDp: Int = 1
)
