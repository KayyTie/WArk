package com.winterarc101.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.winterarc101.app.data.local.entity.AppSettingsEntity
import com.winterarc101.app.data.model.WinterArcConstants
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

object NotificationScheduler {
    const val EXTRA_TYPE = "notification_type"
    const val EXTRA_CHECKPOINT_ID = "checkpoint_id"

    const val TYPE_EVENING_LOG = "evening_log"
    const val TYPE_PRE_BED = "pre_bed"
    const val TYPE_SUNDAY_WEIGH_IN = "sunday_weigh_in"
    const val TYPE_CHECKPOINT = "checkpoint"
    const val TYPE_MIDNIGHT_WIDGET = "midnight_widget"
    const val TYPE_MEDS_LUNCH = "meds_lunch"
    const val TYPE_MEDS_DINNER = "meds_dinner"

    private const val REQ_EVENING_LOG = 1001
    private const val REQ_PRE_BED = 1002
    private const val REQ_SUNDAY_WEIGH_IN = 1003
    private const val REQ_MIDNIGHT_WIDGET = 1004
    private const val REQ_MEDS_LUNCH = 1005
    private const val REQ_MEDS_DINNER = 1006
    private const val REQ_CHECKPOINT_BASE = 2000

    fun scheduleAll(context: Context, settings: AppSettingsEntity) {
        NotificationHelper.ensureChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // 1. Evening Log Reminder
        if (settings.eveningReminderEnabled) {
            val triggerMillis = nextDailyTriggerMillis(settings.eveningReminderHour, settings.eveningReminderMinute)
            scheduleAlarm(alarmManager, context, REQ_EVENING_LOG, TYPE_EVENING_LOG, triggerMillis)
        } else {
            cancelAlarm(alarmManager, context, REQ_EVENING_LOG, TYPE_EVENING_LOG)
        }

        // 2. Pre-Bed Wind-Down
        if (settings.preBedReminderEnabled) {
            val triggerMillis = nextDailyTriggerMillis(settings.preBedReminderHour, settings.preBedReminderMinute)
            scheduleAlarm(alarmManager, context, REQ_PRE_BED, TYPE_PRE_BED, triggerMillis)
        } else {
            cancelAlarm(alarmManager, context, REQ_PRE_BED, TYPE_PRE_BED)
        }

        // 3. Sunday Morning Weigh-In (auto-muted in Exam Mode)
        if (settings.sundayWeighInEnabled && !settings.examModeEnabled) {
            val triggerMillis = nextSundayTriggerMillis(settings.sundayWeighInHour, settings.sundayWeighInMinute)
            scheduleAlarm(alarmManager, context, REQ_SUNDAY_WEIGH_IN, TYPE_SUNDAY_WEIGH_IN, triggerMillis)
        } else {
            cancelAlarm(alarmManager, context, REQ_SUNDAY_WEIGH_IN, TYPE_SUNDAY_WEIGH_IN)
        }

        // 4. Checkpoint Alerts (Fixed 8:30 AM on Jan 10, Feb 14, Mar 18, 2027)
        WinterArcConstants.CHECKPOINTS.forEach { cp ->
            val reqCode = REQ_CHECKPOINT_BASE + cp.id
            if (settings.checkpointAlertsEnabled) {
                val triggerAt = LocalDateTime.of(cp.date, LocalTime.of(8, 30))
                val triggerMillis = triggerAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                if (triggerMillis > System.currentTimeMillis()) {
                    scheduleAlarm(
                        alarmManager = alarmManager,
                        context = context,
                        requestCode = reqCode,
                        type = TYPE_CHECKPOINT,
                        triggerAtMillis = triggerMillis,
                        checkpointId = cp.id
                    )
                }
            } else {
                cancelAlarm(alarmManager, context, reqCode, TYPE_CHECKPOINT, cp.id)
            }
        }

        // 5. Meds Reminders (After Lunch & After Dinner)
        if (settings.medsAfterLunchEnabled) {
            val triggerMillis = nextDailyTriggerMillis(settings.medsAfterLunchHour, settings.medsAfterLunchMinute)
            scheduleAlarm(alarmManager, context, REQ_MEDS_LUNCH, TYPE_MEDS_LUNCH, triggerMillis)
        } else {
            cancelAlarm(alarmManager, context, REQ_MEDS_LUNCH, TYPE_MEDS_LUNCH)
        }

        if (settings.medsAfterDinnerEnabled) {
            val triggerMillis = nextDailyTriggerMillis(settings.medsAfterDinnerHour, settings.medsAfterDinnerMinute)
            scheduleAlarm(alarmManager, context, REQ_MEDS_DINNER, TYPE_MEDS_DINNER, triggerMillis)
        } else {
            cancelAlarm(alarmManager, context, REQ_MEDS_DINNER, TYPE_MEDS_DINNER)
        }

        // 6. Midnight Widget Refresh
        val midnightMillis = nextDailyTriggerMillis(0, 1)
        scheduleAlarm(alarmManager, context, REQ_MIDNIGHT_WIDGET, TYPE_MIDNIGHT_WIDGET, midnightMillis)
    }

    private fun scheduleAlarm(
        alarmManager: AlarmManager,
        context: Context,
        requestCode: Int,
        type: String,
        triggerAtMillis: Long,
        checkpointId: Int = -1
    ) {
        val pendingIntent = buildPendingIntent(context, requestCode, type, checkpointId)
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    private fun cancelAlarm(
        alarmManager: AlarmManager,
        context: Context,
        requestCode: Int,
        type: String,
        checkpointId: Int = -1
    ) {
        val pendingIntent = buildPendingIntent(context, requestCode, type, checkpointId)
        alarmManager.cancel(pendingIntent)
    }

    private fun buildPendingIntent(
        context: Context,
        requestCode: Int,
        type: String,
        checkpointId: Int
    ): PendingIntent {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, type)
            putExtra(EXTRA_CHECKPOINT_ID, checkpointId)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun nextDailyTriggerMillis(hour: Int, minute: Int): Long {
        val now = LocalDateTime.now()
        var target = LocalDateTime.of(now.toLocalDate(), LocalTime.of(hour, minute))
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        return target.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    private fun nextSundayTriggerMillis(hour: Int, minute: Int): Long {
        val now = LocalDateTime.now()
        var nextSunday = now.toLocalDate().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        var target = LocalDateTime.of(nextSunday, LocalTime.of(hour, minute))
        if (!target.isAfter(now)) {
            nextSunday = nextSunday.plusWeeks(1)
            target = LocalDateTime.of(nextSunday, LocalTime.of(hour, minute))
        }
        return target.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
}
