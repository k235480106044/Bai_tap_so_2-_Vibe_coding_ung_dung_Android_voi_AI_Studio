package com.example.util

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

enum class DeadlineUrgency {
    COMPLETED,
    OVERDUE,
    URGENT_UNDER_1_DAY,
    SOON_UNDER_3_DAYS,
    SAFE,
}

data class DeadlineStatus(
    val urgency: DeadlineUrgency,
    val badgeText: String,
    val formattedDateTime: String,
    val shortDate: String,
    val shortTime: String,
)

object DeadlineUtils {
    private const val MINUTE_MS = 60_000L
    private const val HOUR_MS = 60L * MINUTE_MS
    private const val DAY_MS = 24L * HOUR_MS
    private const val THREE_DAYS_MS = 3L * DAY_MS

    fun evaluate(
        dueAtMillis: Long,
        isCompleted: Boolean,
        nowMillis: Long = System.currentTimeMillis(),
    ): DeadlineStatus {
        val formattedDateTime = formatFullDateTime(dueAtMillis)
        val shortDate = formatShortDate(dueAtMillis)
        val shortTime = formatTime(dueAtMillis)

        if (isCompleted) {
            return DeadlineStatus(
                urgency = DeadlineUrgency.COMPLETED,
                badgeText = "Đã hoàn thành",
                formattedDateTime = formattedDateTime,
                shortDate = shortDate,
                shortTime = shortTime,
            )
        }

        val diffMs = dueAtMillis - nowMillis
        val urgency: DeadlineUrgency
        val badgeText: String

        when {
            diffMs < 0L -> {
                urgency = DeadlineUrgency.OVERDUE
                val overdueMs = abs(diffMs)
                badgeText = when {
                    overdueMs >= DAY_MS -> "Quá hạn ${overdueMs / DAY_MS} ngày"
                    overdueMs >= HOUR_MS -> "Quá hạn ${overdueMs / HOUR_MS} giờ"
                    overdueMs >= MINUTE_MS -> "Quá hạn ${overdueMs / MINUTE_MS} phút"
                    else -> "Vừa quá hạn"
                }
            }

            diffMs < DAY_MS -> {
                urgency = DeadlineUrgency.URGENT_UNDER_1_DAY
                badgeText = when {
                    diffMs >= HOUR_MS -> {
                        val hours = diffMs / HOUR_MS
                        "Còn $hours giờ"
                    }
                    diffMs >= MINUTE_MS -> {
                        val minutes = diffMs / MINUTE_MS
                        "Còn $minutes phút"
                    }
                    else -> "Sắp hết hạn"
                }
            }

            diffMs < THREE_DAYS_MS -> {
                urgency = DeadlineUrgency.SOON_UNDER_3_DAYS
                val days = diffMs / DAY_MS
                val remainingHours = (diffMs % DAY_MS) / HOUR_MS
                badgeText = if (remainingHours > 0L) {
                    "Còn $days ngày $remainingHours giờ"
                } else {
                    "Còn $days ngày"
                }
            }

            else -> {
                urgency = DeadlineUrgency.SAFE
                val days = diffMs / DAY_MS
                badgeText = "Còn $days ngày"
            }
        }

        return DeadlineStatus(
            urgency = urgency,
            badgeText = badgeText,
            formattedDateTime = formattedDateTime,
            shortDate = shortDate,
            shortTime = shortTime,
        )
    }

    fun formatFullDateTime(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val dayOfWeek = vietnameseDayOfWeek(cal.get(Calendar.DAY_OF_WEEK))
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH) + 1
        val year = cal.get(Calendar.YEAR)
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        return String.format(
            Locale.US,
            "%s, %02d/%02d/%04d • %02d:%02d",
            dayOfWeek,
            day,
            month,
            year,
            hour,
            minute,
        )
    }

    fun formatShortDate(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH) + 1
        val year = cal.get(Calendar.YEAR)
        return String.format(Locale.US, "%02d/%02d/%04d", day, month, year)
    }

    fun formatTime(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        return String.format(Locale.US, "%02d:%02d", hour, minute)
    }

    fun defaultDueAtMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        return plusDaysAtEndOfDay(daysOffset = 1, nowMillis = nowMillis)
    }

    fun plusDaysAtEndOfDay(
        daysOffset: Int,
        nowMillis: Long = System.currentTimeMillis(),
    ): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, daysOffset)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    /**
     * Converts a local epoch millis value into UTC midnight millis expected by M3 DatePickerState.
     */
    fun localMillisToUtcDateMillis(localMillis: Long): Long {
        val localCal = Calendar.getInstance().apply { timeInMillis = localMillis }
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                localCal.get(Calendar.YEAR),
                localCal.get(Calendar.MONTH),
                localCal.get(Calendar.DAY_OF_MONTH),
            )
        }
        return utcCal.timeInMillis
    }

    /**
     * Combines UTC midnight date millis from M3 DatePickerState with local hour and minute.
     */
    fun combineUtcDateAndLocalTime(utcDateMillis: Long, hour: Int, minute: Int): Long {
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcDateMillis
        }
        val localCal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
            set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return localCal.timeInMillis
    }

    fun updateTimeOfDay(localMillis: Long, hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = localMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun getHourOfDay(localMillis: Long): Int {
        return Calendar.getInstance().apply { timeInMillis = localMillis }
            .get(Calendar.HOUR_OF_DAY)
    }

    fun getMinute(localMillis: Long): Int {
        return Calendar.getInstance().apply { timeInMillis = localMillis }
            .get(Calendar.MINUTE)
    }

    private fun vietnameseDayOfWeek(dayOfWeek: Int): String = when (dayOfWeek) {
        Calendar.MONDAY -> "Th 2"
        Calendar.TUESDAY -> "Th 3"
        Calendar.WEDNESDAY -> "Th 4"
        Calendar.THURSDAY -> "Th 5"
        Calendar.FRIDAY -> "Th 6"
        Calendar.SATURDAY -> "Th 7"
        else -> "CN"
    }
}
