package com.winterarc101.app.data.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object WinterArcConstants {
    const val PROFILE_AGE = 21
    const val PROFILE_HEIGHT_CM = 173.0
    const val PROFILE_SEX = "Male"

    val START_DATE: LocalDate = LocalDate.of(2026, 12, 7)
    val GOAL_DATE: LocalDate = LocalDate.of(2027, 3, 18)
    const val TOTAL_DAYS = 101

    // Day 1 Baseline (2026-12-07)
    const val BASELINE_WEIGHT_KG = 74.2
    const val TARGET_WEIGHT_KG = 70.0

    const val BASELINE_NAVEL_WAIST_CM = 89.0
    const val TARGET_NAVEL_WAIST_CM = 83.5

    const val BASELINE_NATURAL_WAIST_CM = 80.0
    const val TARGET_NATURAL_WAIST_CM = 76.5

    const val BASELINE_HIPS_CM = 100.0
    const val BASELINE_SHOULDERS_CM = 119.0
    const val BASELINE_CHEST_CM = 104.0
    const val BASELINE_NECK_CM = 37.0
    const val BASELINE_THIGH_CM = 63.0
    const val BASELINE_BICEP_CM = 36.0
    const val BASELINE_FOREARM_CM = 28.5

    // Daily Targets
    const val NORMAL_CALORIES_MIN = 1550
    const val NORMAL_CALORIES_MAX = 1600
    const val EXAM_CALORIES_MIN = 1600
    const val EXAM_CALORIES_MAX = 1800

    const val PROTEIN_MIN_GRAMS = 85
    const val PROTEIN_MAX_GRAMS = 95
    const val PROTEIN_COMPLETION_FLOOR_GRAMS = 80
    const val EXAM_PROTEIN_MIN_GRAMS = 60
    const val EXAM_PROTEIN_COMPLETION_FLOOR_GRAMS = 60

    const val STEPS_TARGET = 10_000
    const val EXAM_STEPS_TARGET = 8_000

    const val NORMAL_SLEEP_MIN_HOURS = 7.5
    const val EXAM_SLEEP_MIN_HOURS = 6.0

    const val WEEKLY_ABS_TARGET = 2

    // Metric Targets
    const val TARGET_WHTR = 0.50
    const val TARGET_GOLDEN_V_TAPER = 1.618

    data class CheckpointSpec(
        val id: Int,
        val date: LocalDate,
        val dayNumber: Int,
        val label: String,
        val targetNavelCm: Double,
        val targetWeightKg: Double
    )

    val CHECKPOINTS = listOf(
        CheckpointSpec(
            id = 1,
            date = LocalDate.of(2027, 1, 10),
            dayNumber = 34,
            label = "Checkpoint 1",
            targetNavelCm = 87.0,
            targetWeightKg = 72.2
        ),
        CheckpointSpec(
            id = 2,
            date = LocalDate.of(2027, 2, 14),
            dayNumber = 69,
            label = "Checkpoint 2",
            targetNavelCm = 85.0,
            targetWeightKg = 71.0
        ),
        CheckpointSpec(
            id = 3,
            date = LocalDate.of(2027, 3, 18),
            dayNumber = 101,
            label = "Final Goal",
            targetNavelCm = 83.5,
            targetWeightKg = 70.0
        )
    )

    /**
     * Returns the Winter Arc day number (1..101) for a given local date.
     * Dec 7, 2026 = Day 1; Dec 8, 2026 = Day 2; Dec 9, 2026 = Day 3; ... Mar 18, 2027 = Day 101.
     */
    fun dayNumberForDate(date: LocalDate): Int {
        if (!date.isAfter(START_DATE)) return 1
        val daysBetween = ChronoUnit.DAYS.between(START_DATE, date).toInt()
        return (daysBetween + 1).coerceIn(1, TOTAL_DAYS)
    }

    fun daysRemainingFrom(date: LocalDate): Int {
        if (date.isBefore(START_DATE)) {
            return TOTAL_DAYS
        }
        return ChronoUnit.DAYS.between(date, GOAL_DATE).toInt().coerceAtLeast(0)
    }

    fun dateForDayNumber(dayNumber: Int): LocalDate {
        val clamped = dayNumber.coerceIn(1, TOTAL_DAYS)
        return START_DATE.plusDays((clamped - 1).toLong())
    }
}
