package com.winterarc101.app.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

object ArcTimeUtils {
    /**
     * Logical day rollover at 4:00 AM so late-night activity between 00:00 and 03:59
     * still counts toward the day the user is awake for.
     */
    fun logicalToday(now: LocalDateTime = LocalDateTime.now(ZoneId.systemDefault())): LocalDate =
        if (now.hour < 4) now.toLocalDate().minusDays(1) else now.toLocalDate()
}
