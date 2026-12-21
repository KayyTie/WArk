package com.winterarc101.app.domain

import com.winterarc101.app.data.local.entity.CustomGoalEntity
import com.winterarc101.app.data.local.entity.CustomGoalLogEntity
import com.winterarc101.app.data.local.entity.DailyLogEntity
import com.winterarc101.app.data.local.entity.MeasurementEntity
import com.winterarc101.app.data.model.WinterArcConstants
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlin.math.log10

data class BodyMetrics(
    val bmi: Double,
    val whtr: Double,
    val goldenVTaper: Double,
    val navyBodyFatPercent: Double?
)

data class DailyTargetStatus(
    val caloriesHit: Boolean,
    val proteinHit: Boolean,
    val stepsHit: Boolean,
    val sleepHit: Boolean
) {
    val completedCount: Int
        get() = listOf(caloriesHit, proteinHit, stepsHit, sleepHit).count { it }

    val isFullDay: Boolean
        get() = completedCount == 4
}

data class RollingPoint(
    val date: LocalDate,
    val rawValue: Double,
    val rollingAvg7d: Double
)

data class WeeklyCoreBreakdown(
    val declineCount: Int = 0,
    val cableCount: Int = 0,
    val legRaiseCount: Int = 0
) {
    val total: Int get() = declineCount + cableCount + legRaiseCount
}

data class MedsRewardStatus(
    val currentStreakDays: Int = 0,
    val daysTowardNextCheatMeal: Int = 0,
    val totalEarnedCheatMeals: Int = 0,
    val availableCheatMeals: Int = 0
)

object BodyMetricsCalculator {

    fun parseCheckboxLabels(goal: CustomGoalEntity): List<String> {
        return goal.checkboxLabels
            .split("|")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    fun isCustomGoalScheduledOnDate(goal: CustomGoalEntity, date: LocalDate): Boolean {
        if (!goal.isActive) return false
        val start = runCatching { LocalDate.parse(goal.startDate) }.getOrNull()
        if (start != null && date.isBefore(start)) return false
        return when (goal.frequency) {
            "DAILY", "WEEKLY", "MONTHLY" -> true
            "CUSTOM" -> {
                val allowedDays = goal.customDaysMask
                    .split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
                    .toSet()
                allowedDays.isEmpty() || date.dayOfWeek.value in allowedDays
            }
            else -> true
        }
    }

    fun evaluateCustomGoalValue(
        goal: CustomGoalEntity,
        date: LocalDate,
        allCustomLogs: List<CustomGoalLogEntity>
    ): Pair<Double, Boolean> {
        val checkboxLabels = parseCheckboxLabels(goal)
        val isMultiTask = goal.goalType == "TASK" && checkboxLabels.size > 1

        val periodLogs = when (goal.frequency) {
            "WEEKLY" -> {
                val weekStart = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val weekEnd = weekStart.plusDays(6)
                allCustomLogs.filter {
                    it.goalId == goal.id && runCatching { LocalDate.parse(it.date) }.getOrNull()?.let { d ->
                        !d.isBefore(weekStart) && !d.isAfter(weekEnd)
                    } == true
                }
            }
            "MONTHLY" -> {
                val ym = java.time.YearMonth.from(date)
                allCustomLogs.filter {
                    it.goalId == goal.id && runCatching { LocalDate.parse(it.date) }.getOrNull()?.let { d ->
                        java.time.YearMonth.from(d) == ym
                    } == true
                }
            }
            else -> {
                allCustomLogs.filter { it.goalId == goal.id && it.date == date.toString() }
            }
        }

        if (isMultiTask) {
            val combinedMask = periodLogs.fold(0) { acc, log -> acc or log.value.toInt() }
            val fullMask = (1 shl checkboxLabels.size) - 1
            val completed = (combinedMask and fullMask) == fullMask
            return combinedMask.toDouble() to completed
        }

        val currentVal = periodLogs.sumOf { it.value }
        val completed = when (goal.goalType) {
            "COUNTDOWN" -> currentVal > 0.0 && currentVal <= goal.targetValue
            "COUNTUP", "COUNTER" -> currentVal >= goal.targetValue
            "TASK" -> currentVal >= 1.0
            else -> currentVal >= 1.0
        }
        return currentVal to completed
    }

    fun calculateBodyMetrics(
        measurement: MeasurementEntity,
        heightCm: Double = WinterArcConstants.PROFILE_HEIGHT_CM
    ): BodyMetrics {
        val heightMeters = heightCm / 100.0
        val weightKg = measurement.weightKg ?: 0.0
        val navelWaistCm = measurement.navelWaistCm ?: 0.0
        val naturalWaistCm = measurement.naturalWaistCm ?: 0.0
        val shouldersCm = measurement.shouldersCm ?: 0.0
        val neckCm = measurement.neckCm ?: 0.0

        val bmi = if (heightMeters > 0.0 && weightKg > 0.0) {
            weightKg / (heightMeters * heightMeters)
        } else 0.0

        val whtr = if (heightCm > 0.0 && navelWaistCm > 0.0) {
            navelWaistCm / heightCm
        } else 0.0

        val goldenVTaper = if (naturalWaistCm > 0.0 && shouldersCm > 0.0) {
            shouldersCm / naturalWaistCm
        } else 0.0

        val abdomenMinusNeck = if (navelWaistCm > 0.0 && neckCm > 0.0) {
            navelWaistCm - neckCm
        } else 0.0
        val navyBodyFat = if (abdomenMinusNeck > 0.0 && heightCm > 0.0) {
            val denom = 1.0324 - 0.19077 * log10(abdomenMinusNeck) + 0.15456 * log10(heightCm)
            if (denom > 0.0) (495.0 / denom) - 450.0 else null
        } else null

        return BodyMetrics(
            bmi = bmi,
            whtr = whtr,
            goldenVTaper = goldenVTaper,
            navyBodyFatPercent = navyBodyFat
        )
    }

    fun evaluateDailyTargets(
        log: DailyLogEntity,
        examModeOverride: Boolean? = null
    ): DailyTargetStatus {
        val exam = examModeOverride ?: log.isExamMode
        val calMax = if (exam) WinterArcConstants.EXAM_CALORIES_MAX else WinterArcConstants.NORMAL_CALORIES_MAX
        val proteinFloor = if (exam) {
            WinterArcConstants.EXAM_PROTEIN_COMPLETION_FLOOR_GRAMS.toDouble()
        } else {
            WinterArcConstants.PROTEIN_COMPLETION_FLOOR_GRAMS.toDouble()
        }
        val stepsTarget = if (exam) WinterArcConstants.EXAM_STEPS_TARGET else WinterArcConstants.STEPS_TARGET
        val sleepMin = if (exam) WinterArcConstants.EXAM_SLEEP_MIN_HOURS else WinterArcConstants.NORMAL_SLEEP_MIN_HOURS

        return DailyTargetStatus(
            caloriesHit = log.calories in 1..calMax,
            proteinHit = log.proteinGrams >= proteinFloor,
            stepsHit = log.steps >= stepsTarget,
            sleepHit = log.sleepHours >= sleepMin
        )
    }

    /**
     * Consistency streak: consecutive days ending at [referenceDate] (or yesterday if today isn't
     * active yet) where at least 1 daily target was hit (respecting each day's Exam Mode setting).
     */
    fun calculateStreak(
        logs: List<DailyLogEntity>,
        referenceDate: LocalDate
    ): Int {
        val logMap = logs.associateBy { it.date }
        val todayStatus = logMap[referenceDate.toString()]?.let { evaluateDailyTargets(it) }
        var cursor = if ((todayStatus?.completedCount ?: 0) >= 1) {
            referenceDate
        } else {
            referenceDate.minusDays(1)
        }

        var streak = 0
        while (!cursor.isBefore(WinterArcConstants.START_DATE)) {
            val log = logMap[cursor.toString()] ?: break
            if (evaluateDailyTargets(log).completedCount >= 1) {
                streak++
                cursor = cursor.minusDays(1)
            } else {
                break
            }
        }
        return streak
    }

    fun calculateWeeklyCoreBreakdown(
        logs: List<DailyLogEntity>,
        date: LocalDate
    ): WeeklyCoreBreakdown {
        val weekStart = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekEnd = weekStart.plusDays(6)
        val weekLogs = logs.filter {
            val d = runCatching { LocalDate.parse(it.date) }.getOrNull() ?: return@filter false
            !d.isBefore(weekStart) && !d.isAfter(weekEnd)
        }
        return WeeklyCoreBreakdown(
            declineCount = weekLogs.sumOf { it.declineCrunchesCount },
            cableCount = weekLogs.sumOf { it.cableCrunchesCount },
            legRaiseCount = weekLogs.sumOf { it.hangingLegRaisesCount }
        )
    }

    /**
     * Evaluates continuous 3-day meds streaks (both After Lunch & After Dinner checked) across the
     * timeline. Every 3 consecutive completed meds days earns 1 Cheat Meal Card.
     */
    fun calculateMedsRewardStatus(
        logs: List<DailyLogEntity>,
        referenceDate: LocalDate,
        redeemedCount: Int
    ): MedsRewardStatus {
        val logMap = logs.associateBy { it.date }
        var totalEarned = 0
        var run = 0

        var cursor = WinterArcConstants.START_DATE
        val end = maxOf(referenceDate, WinterArcConstants.START_DATE)
        while (!cursor.isAfter(end)) {
            val dayLog = logMap[cursor.toString()]
            val medsDone = dayLog != null && dayLog.medsAfterLunchDone && dayLog.medsAfterDinnerDone
            if (medsDone) {
                run++
                if (run % 3 == 0) {
                    totalEarned++
                }
            } else if (cursor.isBefore(referenceDate)) {
                // Only reset run on past days; if today isn't done yet, preserve yesterday's active run
                run = 0
            }
            cursor = cursor.plusDays(1)
        }

        val todayLog = logMap[referenceDate.toString()]
        val todayDone = todayLog != null && todayLog.medsAfterLunchDone && todayLog.medsAfterDinnerDone
        val activeRun = if (todayDone) run else run
        val towardNext = activeRun % 3
        val available = (totalEarned - redeemedCount).coerceAtLeast(0)

        return MedsRewardStatus(
            currentStreakDays = activeRun,
            daysTowardNextCheatMeal = towardNext,
            totalEarnedCheatMeals = totalEarned,
            availableCheatMeals = available
        )
    }

    /**
     * Weekly direct core/abs count for the ISO week (Monday..Sunday) containing [date].
     * Combined sum of Decline Crunches, Cable Crunches, and Hanging Leg Raises.
     */
    fun calculateWeeklyAbsCount(
        logs: List<DailyLogEntity>,
        date: LocalDate
    ): Int {
        return calculateWeeklyCoreBreakdown(logs, date).total
    }

    /**
     * Parses direct sleep input like "7.5", "7h 30m", "7h30m", or "7:30" into decimal hours.
     */
    fun parseSleepHoursInput(raw: String): Double? {
        val trimmed = raw.trim().lowercase(java.util.Locale.US)
        if (trimmed.isEmpty()) return null
        trimmed.toDoubleOrNull()?.let { return it.coerceIn(0.0, 24.0) }

        val hmRegex = Regex("""^(\d{1,2})\s*h(?:\s*(\d{1,2})\s*m?)?$""")
        hmRegex.matchEntire(trimmed)?.let { match ->
            val h = match.groupValues[1].toIntOrNull() ?: return null
            val m = match.groupValues[2].toIntOrNull() ?: 0
            return ((h + m / 60.0) * 10.0).let { kotlin.math.round(it) / 10.0 }.coerceIn(0.0, 24.0)
        }

        val colonRegex = Regex("""^(\d{1,2}):(\d{2})$""")
        colonRegex.matchEntire(trimmed)?.let { match ->
            val h = match.groupValues[1].toIntOrNull() ?: return null
            val m = match.groupValues[2].toIntOrNull() ?: return null
            if (m !in 0..59) return null
            return ((h + m / 60.0) * 10.0).let { kotlin.math.round(it) / 10.0 }.coerceIn(0.0, 24.0)
        }
        return null
    }

    /**
     * Calculates sleep duration in hours from HH:MM bedtime and wakeTime strings.
     * Automatically handles overnight sleep (when bedtime > wakeTime, e.g., 23:30 to 07:00 = 7.5h).
     */
    fun calculateOvernightSleepHours(bedtime: String, wakeTime: String): Double? {
        val bedParts = bedtime.trim().split(":")
        val wakeParts = wakeTime.trim().split(":")
        if (bedParts.size != 2 || wakeParts.size != 2) return null

        val bedH = bedParts[0].toIntOrNull() ?: return null
        val bedM = bedParts[1].toIntOrNull() ?: return null
        val wakeH = wakeParts[0].toIntOrNull() ?: return null
        val wakeM = wakeParts[1].toIntOrNull() ?: return null
        if (bedH !in 0..23 || wakeH !in 0..23 || bedM !in 0..59 || wakeM !in 0..59) return null

        val bedTotalMin = bedH * 60 + bedM
        val wakeTotalMin = wakeH * 60 + wakeM
        val diffMin = if (wakeTotalMin > bedTotalMin) {
            wakeTotalMin - bedTotalMin
        } else {
            (24 * 60 - bedTotalMin) + wakeTotalMin
        }
        return (kotlin.math.round((diffMin / 60.0) * 10.0) / 10.0).coerceIn(0.0, 24.0)
    }

    /**
     * Computes 7-day rolling average for weight measurements sorted chronologically.
     */
    fun compute7DayRollingWeight(measurements: List<MeasurementEntity>): List<RollingPoint> {
        val sorted = measurements
            .mapNotNull { m ->
                val w = m.weightKg ?: return@mapNotNull null
                val date = runCatching { LocalDate.parse(m.date) }.getOrNull() ?: return@mapNotNull null
                date to w
            }
            .groupBy { it.first }
            .mapValues { (_, entries) -> entries.last().second }
            .toSortedMap()

        return sorted.entries.map { (date, weight) ->
            val windowStart = date.minusDays(6)
            val windowValues = sorted.subMap(windowStart, date.plusDays(1)).values
            val avg = if (windowValues.isNotEmpty()) windowValues.average() else weight
            RollingPoint(date = date, rawValue = weight, rollingAvg7d = avg)
        }
    }
}
