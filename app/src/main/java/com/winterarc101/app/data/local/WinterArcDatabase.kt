package com.winterarc101.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.winterarc101.app.data.local.dao.WinterArcDao
import com.winterarc101.app.data.local.entity.AppSettingsEntity
import com.winterarc101.app.data.local.entity.CustomGoalEntity
import com.winterarc101.app.data.local.entity.CustomGoalLogEntity
import com.winterarc101.app.data.local.entity.DailyLogEntity
import com.winterarc101.app.data.local.entity.GoalNoteEntity
import com.winterarc101.app.data.local.entity.MeasurementEntity
import com.winterarc101.app.data.model.WinterArcConstants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        DailyLogEntity::class,
        MeasurementEntity::class,
        AppSettingsEntity::class,
        GoalNoteEntity::class,
        CustomGoalEntity::class,
        CustomGoalLogEntity::class
    ],
    version = 13,
    exportSchema = true
)
abstract class WinterArcDatabase : RoomDatabase() {
    abstract fun winterArcDao(): WinterArcDao

    companion object {
        @Volatile
        private var INSTANCE: WinterArcDatabase? = null

        fun getInstance(context: Context): WinterArcDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN caloriesManualOverride INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN proteinManualOverride INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN stepsManualOverride INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN healthConnectAutoSyncEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN healthConnectLastSyncMillis INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN sleepManualOverride INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN syncedWorkoutsSummary TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN syncedWorkoutMinutes INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN syncedWorkoutCount INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN declineCrunchesDone INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_settings ADD COLUMN healthConnectLastSyncDebug TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN coreSessionsCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    UPDATE daily_logs
                    SET coreSessionsCount = (cableCrunchesDone + hangingLegRaisesDone + declineCrunchesDone)
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN declineCrunchesCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN cableCrunchesCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN hangingLegRaisesCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    UPDATE daily_logs
                    SET declineCrunchesCount = CASE WHEN declineCrunchesDone = 1 THEN 1 ELSE 0 END,
                        cableCrunchesCount = CASE WHEN cableCrunchesDone = 1 THEN 1 ELSE 0 END,
                        hangingLegRaisesCount = CASE WHEN hangingLegRaisesDone = 1 THEN 1 ELSE 0 END
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `goal_notes` (
                        `date` TEXT NOT NULL,
                        `goalType` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `updatedAtEpochMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`date`, `goalType`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `daily_logs_new` (
                        `date` TEXT NOT NULL,
                        `calories` INTEGER NOT NULL,
                        `proteinGrams` REAL NOT NULL,
                        `steps` INTEGER NOT NULL,
                        `sleepHours` REAL NOT NULL,
                        `bedtime` TEXT NOT NULL,
                        `wakeTime` TEXT NOT NULL,
                        `cableCrunchesDone` INTEGER NOT NULL,
                        `hangingLegRaisesDone` INTEGER NOT NULL,
                        `declineCrunchesDone` INTEGER NOT NULL,
                        `coreSessionsCount` INTEGER NOT NULL,
                        `declineCrunchesCount` INTEGER NOT NULL,
                        `cableCrunchesCount` INTEGER NOT NULL,
                        `hangingLegRaisesCount` INTEGER NOT NULL,
                        `medsAfterLunchDone` INTEGER NOT NULL DEFAULT 0,
                        `medsAfterDinnerDone` INTEGER NOT NULL DEFAULT 0,
                        `isExamMode` INTEGER NOT NULL,
                        `caloriesManualOverride` INTEGER NOT NULL,
                        `proteinManualOverride` INTEGER NOT NULL,
                        `stepsManualOverride` INTEGER NOT NULL,
                        `sleepManualOverride` INTEGER NOT NULL,
                        `syncedWorkoutsSummary` TEXT NOT NULL,
                        `syncedWorkoutMinutes` INTEGER NOT NULL,
                        `syncedWorkoutCount` INTEGER NOT NULL,
                        `updatedAtEpochMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`date`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `daily_logs_new` (
                        date, calories, proteinGrams, steps, sleepHours, bedtime, wakeTime,
                        cableCrunchesDone, hangingLegRaisesDone, declineCrunchesDone,
                        coreSessionsCount, declineCrunchesCount, cableCrunchesCount, hangingLegRaisesCount,
                        medsAfterLunchDone, medsAfterDinnerDone,
                        isExamMode, caloriesManualOverride, proteinManualOverride,
                        stepsManualOverride, sleepManualOverride, syncedWorkoutsSummary,
                        syncedWorkoutMinutes, syncedWorkoutCount, updatedAtEpochMillis
                    )
                    SELECT
                        date, calories, CAST(proteinGrams AS REAL), steps, sleepHours, bedtime, wakeTime,
                        cableCrunchesDone, hangingLegRaisesDone, declineCrunchesDone,
                        coreSessionsCount, declineCrunchesCount, cableCrunchesCount, hangingLegRaisesCount,
                        0, 0,
                        isExamMode, caloriesManualOverride, proteinManualOverride,
                        stepsManualOverride, sleepManualOverride, syncedWorkoutsSummary,
                        syncedWorkoutMinutes, syncedWorkoutCount, updatedAtEpochMillis
                    FROM `daily_logs`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `daily_logs`")
                db.execSQL("ALTER TABLE `daily_logs_new` RENAME TO `daily_logs`")

                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `medsAfterLunchEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `medsAfterLunchHour` INTEGER NOT NULL DEFAULT 14")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `medsAfterLunchMinute` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `medsAfterDinnerEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `medsAfterDinnerHour` INTEGER NOT NULL DEFAULT 21")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `medsAfterDinnerMinute` INTEGER NOT NULL DEFAULT 30")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `cheatMealsRedeemed` INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_goals` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `frequency` TEXT NOT NULL,
                        `customDaysMask` TEXT NOT NULL,
                        `goalType` TEXT NOT NULL,
                        `targetValue` REAL NOT NULL,
                        `unit` TEXT NOT NULL,
                        `priority` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `createdAtEpochMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_goal_logs` (
                        `date` TEXT NOT NULL,
                        `goalId` INTEGER NOT NULL,
                        `value` REAL NOT NULL,
                        `updatedAtEpochMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`date`, `goalId`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `custom_goals` ADD COLUMN `checkboxLabels` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `custom_goals` ADD COLUMN `startDate` TEXT NOT NULL DEFAULT '2026-12-07'")
            }
        }

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `widgetGoalKeys` TEXT NOT NULL DEFAULT 'CALORIES,PROTEIN,STEPS,SLEEP'")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `widgetBgColorHex` TEXT NOT NULL DEFAULT '#080F1E'")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `widgetBorderColorHex` TEXT NOT NULL DEFAULT '#243558'")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `widgetBorderWidthDp` INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `measurements_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `date` TEXT NOT NULL,
                        `loggedAtTime` TEXT NOT NULL DEFAULT '',
                        `isBaseline` INTEGER NOT NULL,
                        `isFastedMorning` INTEGER NOT NULL,
                        `weightKg` REAL,
                        `navelWaistCm` REAL,
                        `naturalWaistCm` REAL,
                        `hipsCm` REAL,
                        `shouldersCm` REAL,
                        `chestCm` REAL,
                        `neckCm` REAL,
                        `thighCm` REAL,
                        `bicepCm` REAL,
                        `forearmCm` REAL,
                        `createdAtEpochMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `measurements_new` (
                        id, date, loggedAtTime, isBaseline, isFastedMorning,
                        weightKg, navelWaistCm, naturalWaistCm, hipsCm, shouldersCm,
                        chestCm, neckCm, thighCm, bicepCm, forearmCm, createdAtEpochMillis
                    )
                    SELECT
                        id, date, '', isBaseline, isFastedMorning,
                        weightKg, navelWaistCm, naturalWaistCm, hipsCm, shouldersCm,
                        chestCm, neckCm, thighCm, bicepCm, forearmCm, createdAtEpochMillis
                    FROM `measurements`
                    """.trimIndent()
                )
                // Deduplicate any duplicate 2026-12-07 baseline rows (keep baseline or lowest id)
                db.execSQL(
                    """
                    DELETE FROM `measurements_new`
                    WHERE `date` = '2026-12-07'
                      AND `id` NOT IN (
                          SELECT `id` FROM `measurements_new`
                          WHERE `date` = '2026-12-07'
                          ORDER BY `isBaseline` DESC, `id` ASC
                          LIMIT 1
                      )
                    """.trimIndent()
                )
                db.execSQL("UPDATE `measurements_new` SET `isBaseline` = 1 WHERE `date` = '2026-12-07'")

                // Seed historical logs if not already present by date
                val seeds = historicalMeasurements()
                seeds.forEach { m ->
                    val sql = """
                        INSERT INTO `measurements_new` (
                            date, loggedAtTime, isBaseline, isFastedMorning,
                            weightKg, navelWaistCm, naturalWaistCm, hipsCm, shouldersCm,
                            chestCm, neckCm, thighCm, bicepCm, forearmCm, createdAtEpochMillis
                        )
                        SELECT ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?
                        WHERE NOT EXISTS (SELECT 1 FROM `measurements_new` WHERE `date` = ?)
                    """.trimIndent()
                    db.execSQL(
                        sql,
                        arrayOf<Any?>(
                            m.date,
                            m.loggedAtTime,
                            if (m.isBaseline) 1 else 0,
                            if (m.isFastedMorning) 1 else 0,
                            m.weightKg,
                            m.navelWaistCm,
                            m.naturalWaistCm,
                            m.hipsCm,
                            m.shouldersCm,
                            m.chestCm,
                            m.neckCm,
                            m.thighCm,
                            m.bicepCm,
                            m.forearmCm,
                            m.createdAtEpochMillis,
                            m.date
                        )
                    )
                }

                db.execSQL("DROP TABLE `measurements`")
                db.execSQL("ALTER TABLE `measurements_new` RENAME TO `measurements`")
            }
        }

        private fun buildDatabase(appContext: Context): WinterArcDatabase {
            return Room.databaseBuilder(
                appContext,
                WinterArcDatabase::class.java,
                "winter_arc_101.db"
            )
                .addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5,
                    MIGRATION_5_6,
                    MIGRATION_6_7,
                    MIGRATION_7_8,
                    MIGRATION_8_9,
                    MIGRATION_9_10,
                    MIGRATION_10_11,
                    MIGRATION_11_12,
                    MIGRATION_12_13
                )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                            seedInitialData(getInstance(appContext).winterArcDao())
                        }
                    }
                })
                .build()
        }

        suspend fun seedInitialData(dao: WinterArcDao) {
            if (dao.getSettingsOnce() == null) {
                dao.upsertSettings(AppSettingsEntity())
            }
            val existingDates = dao.getAllMeasurementsOnce().map { it.date }.toSet()
            historicalMeasurements().forEach { seed ->
                if (seed.date !in existingDates) {
                    dao.insertMeasurement(seed)
                }
            }
            val startDateStr = WinterArcConstants.START_DATE.toString()
            if (dao.getDailyLogOnce(startDateStr) == null) {
                dao.upsertDailyLog(DailyLogEntity(date = startDateStr))
            }
        }

        fun historicalMeasurements(): List<MeasurementEntity> = listOf(
            MeasurementEntity(date = "2026-05-10", isFastedMorning = true, weightKg = 82.0),
            MeasurementEntity(date = "2026-05-14", isFastedMorning = true, weightKg = 81.2),
            MeasurementEntity(date = "2026-05-20", isFastedMorning = true, weightKg = 80.2),
            MeasurementEntity(date = "2026-05-25", isFastedMorning = true, weightKg = 79.9),
            MeasurementEntity(date = "2026-05-30", isFastedMorning = true, weightKg = 79.3),
            MeasurementEntity(date = "2026-06-10", isFastedMorning = true, weightKg = 78.5),
            MeasurementEntity(date = "2026-06-19", isFastedMorning = true, weightKg = 77.6),
            MeasurementEntity(
                date = "2026-07-16",
                isFastedMorning = true,
                weightKg = 77.0,
                navelWaistCm = 94.0,
                naturalWaistCm = 84.0,
                hipsCm = 109.0,
                shouldersCm = 114.0,
                chestCm = 103.0,
                neckCm = 38.0,
                thighCm = 67.0,
                bicepCm = 35.0,
                forearmCm = 28.0
            ),
            MeasurementEntity(
                date = "2026-09-16",
                isFastedMorning = true,
                weightKg = 75.5,
                navelWaistCm = 90.0,
                naturalWaistCm = 80.0,
                hipsCm = 108.0,
                shouldersCm = 119.0,
                chestCm = 105.0,
                neckCm = 38.0,
                thighCm = 66.0
            ),
            createBaselineMeasurement()
        )

        fun createBaselineMeasurement(): MeasurementEntity {
            return MeasurementEntity(
                date = WinterArcConstants.START_DATE.toString(),
                isBaseline = true,
                isFastedMorning = true,
                weightKg = WinterArcConstants.BASELINE_WEIGHT_KG,
                navelWaistCm = WinterArcConstants.BASELINE_NAVEL_WAIST_CM,
                naturalWaistCm = WinterArcConstants.BASELINE_NATURAL_WAIST_CM,
                hipsCm = WinterArcConstants.BASELINE_HIPS_CM,
                shouldersCm = WinterArcConstants.BASELINE_SHOULDERS_CM,
                chestCm = WinterArcConstants.BASELINE_CHEST_CM,
                neckCm = WinterArcConstants.BASELINE_NECK_CM,
                thighCm = WinterArcConstants.BASELINE_THIGH_CM,
                bicepCm = WinterArcConstants.BASELINE_BICEP_CM,
                forearmCm = WinterArcConstants.BASELINE_FOREARM_CM
            )
        }
    }
}
