package com.example

import com.example.util.DeadlineUrgency
import com.example.util.DeadlineUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeadlineUtilsTest {

    private val hourMs = 60L * 60L * 1000L
    private val dayMs = 24L * hourMs

    @Test
    fun overdueAssignment_isRedUrgency() {
        val now = 1_700_000_000_000L
        val status = DeadlineUtils.evaluate(
            dueAtMillis = now - 3 * hourMs,
            isCompleted = false,
            nowMillis = now,
        )
        assertEquals(DeadlineUrgency.OVERDUE, status.urgency)
        assertEquals("Quá hạn 3 giờ", status.badgeText)
    }

    @Test
    fun underOneDay_isUrgentRed() {
        val now = 1_700_000_000_000L
        val status = DeadlineUtils.evaluate(
            dueAtMillis = now + 8 * hourMs,
            isCompleted = false,
            nowMillis = now,
        )
        assertEquals(DeadlineUrgency.URGENT_UNDER_1_DAY, status.urgency)
        assertEquals("Còn 8 giờ", status.badgeText)
    }

    @Test
    fun betweenOneAndThreeDays_isSoonAmber() {
        val now = 1_700_000_000_000L
        val status = DeadlineUtils.evaluate(
            dueAtMillis = now + 2 * dayMs,
            isCompleted = false,
            nowMillis = now,
        )
        assertEquals(DeadlineUrgency.SOON_UNDER_3_DAYS, status.urgency)
        assertTrue(status.badgeText.contains("2 ngày"))
    }

    @Test
    fun threeDaysOrMore_isSafe() {
        val now = 1_700_000_000_000L
        val status = DeadlineUtils.evaluate(
            dueAtMillis = now + 5 * dayMs,
            isCompleted = false,
            nowMillis = now,
        )
        assertEquals(DeadlineUrgency.SAFE, status.urgency)
        assertEquals("Còn 5 ngày", status.badgeText)
    }

    @Test
    fun completedAssignment_overridesUrgency() {
        val now = 1_700_000_000_000L
        val status = DeadlineUtils.evaluate(
            dueAtMillis = now - 5 * dayMs,
            isCompleted = true,
            nowMillis = now,
        )
        assertEquals(DeadlineUrgency.COMPLETED, status.urgency)
        assertEquals("Đã hoàn thành", status.badgeText)
    }

    @Test
    fun utcDateRoundTrip_preservesHourAndMinute() {
        val original = DeadlineUtils.plusDaysAtEndOfDay(daysOffset = 2)
        val utcDate = DeadlineUtils.localMillisToUtcDateMillis(original)
        val reconstructed = DeadlineUtils.combineUtcDateAndLocalTime(utcDate, 23, 59)
        assertEquals(23, DeadlineUtils.getHourOfDay(reconstructed))
        assertEquals(59, DeadlineUtils.getMinute(reconstructed))
        assertEquals(
            DeadlineUtils.formatShortDate(original),
            DeadlineUtils.formatShortDate(reconstructed),
        )
    }
}
