package com.winterarc101.app.health

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSegment
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.NutritionRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.winterarc101.app.domain.ArcTimeUtils
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

enum class HealthConnectAvailability {
    AVAILABLE,
    UPDATE_REQUIRED,
    UNAVAILABLE
}

data class HealthConnectDailySnapshot(
    val steps: Int?,
    val calories: Int?,
    val proteinGrams: Double?,
    val nutritionRecordsFound: Int,
    val sleepHours: Double?,
    val sleepSessionsFound: Int,
    val bedtime: String?,
    val wakeTime: String?,
    val workoutCount: Int,
    val workoutTotalMinutes: Int,
    val workoutsSummary: String,
    val cableCrunchesDetected: Boolean = false,
    val hangingLegRaisesDetected: Boolean = false,
    val declineCrunchesDetected: Boolean = false
)

object HealthConnectManager {
    private const val PROVIDER_PACKAGE = "com.google.android.apps.healthdata"

    private val STEPS_PERMISSION = HealthPermission.getReadPermission(StepsRecord::class)
    private val NUTRITION_PERMISSION = HealthPermission.getReadPermission(NutritionRecord::class)
    private val SLEEP_PERMISSION = HealthPermission.getReadPermission(SleepSessionRecord::class)
    private val EXERCISE_PERMISSION = HealthPermission.getReadPermission(ExerciseSessionRecord::class)

    val REQUIRED_PERMISSIONS: Set<String> = setOf(
        STEPS_PERMISSION,
        NUTRITION_PERMISSION,
        SLEEP_PERMISSION,
        EXERCISE_PERMISSION
    )

    fun checkAvailability(context: Context): HealthConnectAvailability {
        return when (HealthConnectClient.getSdkStatus(context, PROVIDER_PACKAGE)) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.UPDATE_REQUIRED
            else -> HealthConnectAvailability.UNAVAILABLE
        }
    }

    fun buildInstallOrUpdateIntent(): Intent {
        val uriString = "market://details?id=$PROVIDER_PACKAGE&url=healthconnect%3A%2F%2Fonboarding"
        return Intent(Intent.ACTION_VIEW).apply {
            setPackage("com.android.vending")
            data = Uri.parse(uriString)
            putExtra("overlay", true)
            putExtra("callerId", "com.winterarc101.app")
        }
    }

    suspend fun getGrantedPermissions(context: Context): Set<String> {
        if (checkAvailability(context) != HealthConnectAvailability.AVAILABLE) return emptySet()
        return runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            client.permissionController.getGrantedPermissions()
        }.getOrDefault(emptySet())
    }

    suspend fun hasAllPermissions(context: Context): Boolean {
        return getGrantedPermissions(context).containsAll(REQUIRED_PERMISSIONS)
    }

    suspend fun hasAnyPermission(context: Context): Boolean {
        val granted = getGrantedPermissions(context)
        return REQUIRED_PERMISSIONS.any { it in granted }
    }

    suspend fun readDailySnapshot(context: Context, date: LocalDate): HealthConnectDailySnapshot? {
        val granted = getGrantedPermissions(context)
        if (REQUIRED_PERMISSIONS.none { it in granted }) return null

        val client = HealthConnectClient.getOrCreate(context)
        val zone = ZoneId.systemDefault()
        val today = ArcTimeUtils.logicalToday()
        val startInstant = date.atTime(4, 0).atZone(zone).toInstant()
        val windowEndInstant = date.plusDays(1).atTime(4, 0).atZone(zone).toInstant()
        val endInstant = if (date == today) {
            minOf(Instant.now(), windowEndInstant)
        } else {
            windowEndInstant
        }

        val dayFilter = if (endInstant.isAfter(startInstant)) {
            TimeRangeFilter.between(startInstant, endInstant)
        } else {
            null
        }

        // 1. Steps
        val stepsTotal: Int? = if (STEPS_PERMISSION in granted && dayFilter != null) {
            runCatching {
                val response = client.aggregate(
                    AggregateRequest(
                        metrics = setOf(StepsRecord.COUNT_TOTAL),
                        timeRangeFilter = dayFilter
                    )
                )
                response[StepsRecord.COUNT_TOTAL]?.toInt()
            }.getOrNull()
        } else null

        // 2. Nutrition (Calories & Protein)
        var nutritionCount = 0
        var totalKcal = 0.0
        var totalProteinG = 0.0
        if (NUTRITION_PERMISSION in granted && dayFilter != null) {
            runCatching {
                var pageToken: String? = null
                do {
                    val response = client.readRecords(
                        ReadRecordsRequest(
                            recordType = NutritionRecord::class,
                            timeRangeFilter = dayFilter,
                            pageToken = pageToken
                        )
                    )
                    for (record in response.records) {
                        nutritionCount++
                        totalKcal += record.energy?.inKilocalories ?: 0.0
                        totalProteinG += record.protein?.inGrams ?: 0.0
                    }
                    pageToken = response.pageToken
                } while (pageToken != null)
            }
        }

        // 3. Sleep: wide 36-hour window (date-1 at 12:00 to date at 23:59:59) filtering endTime on `date`
        var sleepHours: Double? = null
        var sleepSessionsFound = 0
        var bedtimeStr: String? = null
        var wakeTimeStr: String? = null
        if (SLEEP_PERMISSION in granted) {
            val sleepWindowStart = date.minusDays(1).atTime(LocalTime.NOON).atZone(zone).toInstant()
            val sleepWindowEnd = date.atTime(23, 59, 59).atZone(zone).toInstant()
            val sleepFilter = TimeRangeFilter.between(sleepWindowStart, sleepWindowEnd)
            val sessions = mutableListOf<SleepSessionRecord>()
            runCatching {
                var pageToken: String? = null
                do {
                    val response = client.readRecords(
                        ReadRecordsRequest(
                            recordType = SleepSessionRecord::class,
                            timeRangeFilter = sleepFilter,
                            pageToken = pageToken
                        )
                    )
                    for (session in response.records) {
                        val endLocalDate = session.endTime.atZone(zone).toLocalDate()
                        if (endLocalDate == date) {
                            sessions.add(session)
                        }
                    }
                    pageToken = response.pageToken
                } while (pageToken != null)
            }

            sleepSessionsFound = sessions.size
            if (sessions.isNotEmpty()) {
                val totalMinutes = sessions.sumOf {
                    Duration.between(it.startTime, it.endTime).toMinutes().coerceAtLeast(0L)
                }
                sleepHours = ((totalMinutes / 60.0) * 10.0).roundToInt() / 10.0
                val timeFmt = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
                bedtimeStr = sessions.minOf { it.startTime }.atZone(zone).format(timeFmt)
                wakeTimeStr = sessions.maxOf { it.endTime }.atZone(zone).format(timeFmt)
            }
        }

        // 4. Workouts / Exercise Sessions (inspect title, notes, and segments)
        val workoutItems = mutableListOf<String>()
        var workoutMinutesTotal = 0
        var workoutCount = 0
        var cableCrunchesDetected = false
        var hangingLegRaisesDetected = false
        var declineCrunchesDetected = false
        if (EXERCISE_PERMISSION in granted && dayFilter != null) {
            val rawSessions = mutableListOf<ExerciseSessionRecord>()
            runCatching {
                var pageToken: String? = null
                do {
                    val response = client.readRecords(
                        ReadRecordsRequest(
                            recordType = ExerciseSessionRecord::class,
                            timeRangeFilter = dayFilter,
                            pageToken = pageToken
                        )
                    )
                    rawSessions.addAll(response.records)
                    pageToken = response.pageToken
                } while (pageToken != null)
            }

            // Deduplicate by record ID and startTime to avoid double-counting edited/stale fragments
            val seenKeys = HashSet<String>()
            val dedupedSessions = rawSessions
                .sortedByDescending { it.metadata.lastModifiedTime }
                .filter { session ->
                    val mins = Duration.between(session.startTime, session.endTime).toMinutes()
                    if (mins <= 0L) return@filter false
                    val idKey = session.metadata.id.takeIf { it.isNotBlank() }
                    val timeKey = "start:${session.startTime.epochSecond}"
                    val idFresh = idKey == null || seenKeys.add("id:$idKey")
                    val timeFresh = seenKeys.add(timeKey)
                    idFresh && timeFresh
                }
                .sortedBy { it.startTime }

            for (session in dedupedSessions) {
                workoutCount++
                val mins = Duration.between(session.startTime, session.endTime)
                    .toMinutes()
                    .coerceAtLeast(1L)
                    .toInt()
                workoutMinutesTotal += mins
                val originPkg = session.metadata.dataOrigin.packageName.lowercase(Locale.US)
                val isLyfta = originPkg.contains("lyfta")
                val baseLabel = session.title?.takeIf { it.isNotBlank() }
                    ?: exerciseTypeLabel(session.exerciseType)
                val label = if (isLyfta && !baseLabel.lowercase(Locale.US).contains("lyfta")) {
                    "Lyfta: $baseLabel"
                } else {
                    baseLabel
                }

                val segmentLabels = session.segments
                    .mapNotNull { segmentLabel(it.segmentType) }
                    .distinct()
                workoutItems.add("$label (${mins}m)")

                val searchable = listOfNotNull(
                    session.title,
                    session.notes,
                    segmentLabels.joinToString(" ")
                ).joinToString(" ").lowercase(Locale.US)

                if (searchable.contains("decline")) {
                    declineCrunchesDetected = true
                }
                if (searchable.contains("cable crunch")) {
                    cableCrunchesDetected = true
                }
                if (searchable.contains("leg raise") || searchable.contains("knee raise")) {
                    hangingLegRaisesDetected = true
                }
                if (!cableCrunchesDetected && !declineCrunchesDetected &&
                    (searchable.contains("crunch") || searchable.contains("core") || Regex("""\bab(s)?\b""").containsMatchIn(searchable))
                ) {
                    cableCrunchesDetected = true
                }
            }
        }

        return HealthConnectDailySnapshot(
            steps = stepsTotal,
            calories = if (nutritionCount > 0) totalKcal.roundToInt() else null,
            proteinGrams = if (nutritionCount > 0) ((totalProteinG * 10.0).roundToInt() / 10.0) else null,
            nutritionRecordsFound = nutritionCount,
            sleepHours = sleepHours,
            sleepSessionsFound = sleepSessionsFound,
            bedtime = bedtimeStr,
            wakeTime = wakeTimeStr,
            workoutCount = workoutCount,
            workoutTotalMinutes = workoutMinutesTotal,
            workoutsSummary = workoutItems.joinToString("\n"),
            cableCrunchesDetected = cableCrunchesDetected,
            hangingLegRaisesDetected = hangingLegRaisesDetected,
            declineCrunchesDetected = declineCrunchesDetected
        )
    }

    private fun segmentLabel(segmentType: Int): String? = when (segmentType) {
        ExerciseSegment.EXERCISE_SEGMENT_TYPE_CRUNCH -> "Crunch"
        ExerciseSegment.EXERCISE_SEGMENT_TYPE_SIT_UP -> "Sit-up"
        ExerciseSegment.EXERCISE_SEGMENT_TYPE_PLANK -> "Plank"
        ExerciseSegment.EXERCISE_SEGMENT_TYPE_DEADLIFT -> "Deadlift"
        ExerciseSegment.EXERCISE_SEGMENT_TYPE_BARBELL_SHOULDER_PRESS -> "Shoulder Press"
        ExerciseSegment.EXERCISE_SEGMENT_TYPE_BENCH_PRESS -> "Bench Press"
        ExerciseSegment.EXERCISE_SEGMENT_TYPE_SQUAT -> "Squat"
        ExerciseSegment.EXERCISE_SEGMENT_TYPE_PULL_UP -> "Pull-up"
        ExerciseSegment.EXERCISE_SEGMENT_TYPE_LAT_PULL_DOWN -> "Lat Pulldown"
        else -> null
    }

    private fun exerciseTypeLabel(type: Int): String = when (type) {
        ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING -> "Strength Training"
        ExerciseSessionRecord.EXERCISE_TYPE_WEIGHTLIFTING -> "Weightlifting"
        ExerciseSessionRecord.EXERCISE_TYPE_RUNNING -> "Running"
        ExerciseSessionRecord.EXERCISE_TYPE_WALKING -> "Walking"
        ExerciseSessionRecord.EXERCISE_TYPE_BIKING -> "Cycling"
        ExerciseSessionRecord.EXERCISE_TYPE_CALISTHENICS -> "Calisthenics"
        ExerciseSessionRecord.EXERCISE_TYPE_HIGH_INTENSITY_INTERVAL_TRAINING -> "HIIT"
        ExerciseSessionRecord.EXERCISE_TYPE_YOGA -> "Yoga"
        ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
        ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_OPEN_WATER -> "Swimming"
        else -> "Workout"
    }
}
