package com.winterarc101.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.updateAll
import com.winterarc101.app.data.local.WinterArcDatabase
import com.winterarc101.app.data.local.entity.AppSettingsEntity
import com.winterarc101.app.data.model.WinterArcConstants
import com.winterarc101.app.domain.ArcTimeUtils
import com.winterarc101.app.widget.WinterArcWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(NotificationScheduler.EXTRA_TYPE) ?: return
        val checkpointId = intent.getIntExtra(NotificationScheduler.EXTRA_CHECKPOINT_ID, -1)
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = WinterArcDatabase.getInstance(context).winterArcDao()
                val settings = dao.getSettingsOnce() ?: AppSettingsEntity()
                val dayNum = WinterArcConstants.dayNumberForDate(ArcTimeUtils.logicalToday())

                when (type) {
                    NotificationScheduler.TYPE_EVENING_LOG -> {
                        if (settings.eveningReminderEnabled) {
                            NotificationHelper.showNotification(
                                context = context,
                                notificationId = 101,
                                channelId = NotificationHelper.CHANNEL_REMINDERS,
                                title = "Winter Arc • Day $dayNum",
                                body = "Log your calories, protein, and steps for Day $dayNum."
                            )
                        }
                    }

                    NotificationScheduler.TYPE_PRE_BED -> {
                        if (settings.preBedReminderEnabled) {
                            NotificationHelper.showNotification(
                                context = context,
                                notificationId = 102,
                                channelId = NotificationHelper.CHANNEL_REMINDERS,
                                title = "Pre-Bed Wind-Down",
                                body = "Wash up & brush now before sleepiness hits — protect your 7.5h sleep."
                            )
                        }
                    }

                    NotificationScheduler.TYPE_SUNDAY_WEIGH_IN -> {
                        if (settings.sundayWeighInEnabled && !settings.examModeEnabled) {
                            NotificationHelper.showNotification(
                                context = context,
                                notificationId = 103,
                                channelId = NotificationHelper.CHANNEL_REMINDERS,
                                title = "Sunday Morning Weigh-In",
                                body = "Fasted morning weigh-in (post-bathroom, pre-breakfast)."
                            )
                        }
                    }

                    NotificationScheduler.TYPE_CHECKPOINT -> {
                        if (settings.checkpointAlertsEnabled) {
                            val cp = WinterArcConstants.CHECKPOINTS.firstOrNull { it.id == checkpointId }
                            if (cp != null) {
                                NotificationHelper.showNotification(
                                    context = context,
                                    notificationId = 200 + cp.id,
                                    channelId = NotificationHelper.CHANNEL_CHECKPOINTS,
                                    title = "${cp.label} • Day ${cp.dayNumber}",
                                    body = "Target: Navel ${cp.targetNavelCm} cm & Weight ${cp.targetWeightKg} kg. Log your fasted measurements today!",
                                    highPriority = true
                                )
                            }
                        }
                    }

                    NotificationScheduler.TYPE_MEDS_LUNCH -> {
                        if (settings.medsAfterLunchEnabled) {
                            NotificationHelper.showNotification(
                                context = context,
                                notificationId = 104,
                                channelId = NotificationHelper.CHANNEL_REMINDERS,
                                title = "Meds Reminder • Afternoon",
                                body = "Take your after-lunch meds and check it off."
                            )
                        }
                    }

                    NotificationScheduler.TYPE_MEDS_DINNER -> {
                        if (settings.medsAfterDinnerEnabled) {
                            NotificationHelper.showNotification(
                                context = context,
                                notificationId = 105,
                                channelId = NotificationHelper.CHANNEL_REMINDERS,
                                title = "Meds Reminder • Night",
                                body = "Take your after-dinner meds and check it off."
                            )
                        }
                    }

                    NotificationScheduler.TYPE_MIDNIGHT_WIDGET -> {
                        runCatching { WinterArcWidget().updateAll(context) }
                    }
                }

                // Re-schedule recurring alarms
                NotificationScheduler.scheduleAll(context, settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
