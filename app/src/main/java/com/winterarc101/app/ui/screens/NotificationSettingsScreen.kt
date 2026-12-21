package com.winterarc101.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winterarc101.app.data.local.entity.AppSettingsEntity
import com.winterarc101.app.ui.components.ArcCard
import com.winterarc101.app.ui.theme.WinterArcColors
import java.util.Locale

private enum class NotificationTimeTarget {
    EVENING_LOG,
    PRE_BED,
    SUNDAY_WEIGH_IN,
    MEDS_LUNCH,
    MEDS_DINNER
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen(
    settings: AppSettingsEntity,
    contentPadding: PaddingValues,
    onUpdateSettings: (AppSettingsEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var editingTarget by remember { mutableStateOf<NotificationTimeTarget?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WinterArcColors.AppBackgroundBrush),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Settings",
                        tint = WinterArcColors.TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "SETTINGS",
                        color = WinterArcColors.Primary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = "Notification Settings",
                        color = WinterArcColors.TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item {
            ArcCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = WinterArcColors.IceBlue
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Daily Reminders & Alerts",
                        color = WinterArcColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                NotificationSettingRow(
                    title = "Evening Log Reminder",
                    description = "Log your calories, protein, and steps for Day X.",
                    hour = settings.eveningReminderHour,
                    minute = settings.eveningReminderMinute,
                    enabled = settings.eveningReminderEnabled,
                    onToggle = { onUpdateSettings(settings.copy(eveningReminderEnabled = it)) },
                    onPickTime = { editingTarget = NotificationTimeTarget.EVENING_LOG }
                )

                Spacer(modifier = Modifier.height(10.dp))

                NotificationSettingRow(
                    title = "Pre-Bed Wind-Down",
                    description = "Wash up & brush now before sleepiness hits — protect your 7.5h sleep.",
                    hour = settings.preBedReminderHour,
                    minute = settings.preBedReminderMinute,
                    enabled = settings.preBedReminderEnabled,
                    onToggle = { onUpdateSettings(settings.copy(preBedReminderEnabled = it)) },
                    onPickTime = { editingTarget = NotificationTimeTarget.PRE_BED }
                )

                Spacer(modifier = Modifier.height(10.dp))

                NotificationSettingRow(
                    title = "Sunday Morning Weigh-In",
                    description = if (settings.examModeEnabled) {
                        "Auto-muted while Exam Mode is ON."
                    } else {
                        "Fasted morning weigh-in (post-bathroom, pre-breakfast)."
                    },
                    hour = settings.sundayWeighInHour,
                    minute = settings.sundayWeighInMinute,
                    enabled = settings.sundayWeighInEnabled,
                    onToggle = { onUpdateSettings(settings.copy(sundayWeighInEnabled = it)) },
                    onPickTime = { editingTarget = NotificationTimeTarget.SUNDAY_WEIGH_IN }
                )

                Spacer(modifier = Modifier.height(10.dp))

                NotificationSettingRow(
                    title = "Meds: After Lunch (Afternoon)",
                    description = "Take your after-lunch meds and check it off.",
                    hour = settings.medsAfterLunchHour,
                    minute = settings.medsAfterLunchMinute,
                    enabled = settings.medsAfterLunchEnabled,
                    onToggle = { onUpdateSettings(settings.copy(medsAfterLunchEnabled = it)) },
                    onPickTime = { editingTarget = NotificationTimeTarget.MEDS_LUNCH }
                )

                Spacer(modifier = Modifier.height(10.dp))

                NotificationSettingRow(
                    title = "Meds: After Dinner (Night)",
                    description = "Take your after-dinner meds and check it off.",
                    hour = settings.medsAfterDinnerHour,
                    minute = settings.medsAfterDinnerMinute,
                    enabled = settings.medsAfterDinnerEnabled,
                    onToggle = { onUpdateSettings(settings.copy(medsAfterDinnerEnabled = it)) },
                    onPickTime = { editingTarget = NotificationTimeTarget.MEDS_DINNER }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Checkpoint Alerts",
                            color = WinterArcColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Fixed 8:30 AM high-priority alerts on Jan 10, Feb 14 & Mar 18, 2027.",
                            color = WinterArcColors.TextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = settings.checkpointAlertsEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(checkpointAlertsEnabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = WinterArcColors.Background,
                            checkedTrackColor = WinterArcColors.IceBlue
                        )
                    )
                }
            }
        }
    }

    editingTarget?.let { target ->
        val (initialHour, initialMinute) = when (target) {
            NotificationTimeTarget.EVENING_LOG -> settings.eveningReminderHour to settings.eveningReminderMinute
            NotificationTimeTarget.PRE_BED -> settings.preBedReminderHour to settings.preBedReminderMinute
            NotificationTimeTarget.SUNDAY_WEIGH_IN -> settings.sundayWeighInHour to settings.sundayWeighInMinute
            NotificationTimeTarget.MEDS_LUNCH -> settings.medsAfterLunchHour to settings.medsAfterLunchMinute
            NotificationTimeTarget.MEDS_DINNER -> settings.medsAfterDinnerHour to settings.medsAfterDinnerMinute
        }
        val pickerState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { editingTarget = null },
            containerColor = WinterArcColors.CardSurface,
            title = { Text("Select Reminder Time", color = WinterArcColors.TextPrimary) },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val updated = when (target) {
                            NotificationTimeTarget.EVENING_LOG -> settings.copy(
                                eveningReminderHour = pickerState.hour,
                                eveningReminderMinute = pickerState.minute
                            )
                            NotificationTimeTarget.PRE_BED -> settings.copy(
                                preBedReminderHour = pickerState.hour,
                                preBedReminderMinute = pickerState.minute
                            )
                            NotificationTimeTarget.SUNDAY_WEIGH_IN -> settings.copy(
                                sundayWeighInHour = pickerState.hour,
                                sundayWeighInMinute = pickerState.minute
                            )
                            NotificationTimeTarget.MEDS_LUNCH -> settings.copy(
                                medsAfterLunchHour = pickerState.hour,
                                medsAfterLunchMinute = pickerState.minute
                            )
                            NotificationTimeTarget.MEDS_DINNER -> settings.copy(
                                medsAfterDinnerHour = pickerState.hour,
                                medsAfterDinnerMinute = pickerState.minute
                            )
                        }
                        onUpdateSettings(updated)
                        editingTarget = null
                    }
                ) {
                    Text("Save", color = WinterArcColors.IceBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTarget = null }) {
                    Text("Cancel", color = WinterArcColors.TextMuted)
                }
            }
        )
    }
}

@Composable
private fun NotificationSettingRow(
    title: String,
    description: String,
    hour: Int,
    minute: Int,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onPickTime: () -> Unit
) {
    Surface(
        color = WinterArcColors.CardElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, WinterArcColors.Border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = WinterArcColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(description, color = WinterArcColors.TextMuted, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = WinterArcColors.CardSurface,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, WinterArcColors.Border),
                    modifier = Modifier.clickable(onClick = onPickTime)
                ) {
                    val amPm = if (hour < 12) "AM" else "PM"
                    val h12 = when {
                        hour == 0 -> 12
                        hour > 12 -> hour - 12
                        else -> hour
                    }
                    Text(
                        text = String.format(Locale.US, "%d:%02d %s", h12, minute, amPm),
                        color = WinterArcColors.IceBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = WinterArcColors.Background,
                    checkedTrackColor = WinterArcColors.IceBlue
                )
            )
        }
    }
}
