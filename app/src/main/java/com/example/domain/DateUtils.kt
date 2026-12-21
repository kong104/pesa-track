package com.example.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object DateUtils {
    private const val ISO_PATTERN = "yyyy-MM-dd"
    private const val DISPLAY_PATTERN = "dd MMM yyyy"
    private const val SHORT_DAY_PATTERN = "EEE"
    private const val SHORT_DATE_PATTERN = "dd MMM"
    private const val MONTH_KEY_PATTERN = "yyyy-MM"

    fun todayIso(): String = formatCalendar(Calendar.getInstance(), ISO_PATTERN)

    fun currentMonthKey(): String = formatCalendar(Calendar.getInstance(), MONTH_KEY_PATTERN)

    fun currentWeekStartIso(): String {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        // If today is Sunday and locale quirks shift MONDAY forward, rewind 6 days
        val today = Calendar.getInstance()
        if (cal.timeInMillis > today.timeInMillis) {
            cal.add(Calendar.DAY_OF_MONTH, -7)
        }
        return formatCalendar(cal, ISO_PATTERN)
    }

    fun isInCurrentWeek(dateIso: String): Boolean {
        val start = currentWeekStartIso()
        val end = todayIso()
        return dateIso in start..end
    }

    fun isInCurrentMonth(dateIso: String): Boolean {
        return dateIso.startsWith(currentMonthKey())
    }

    fun lastSevenDaysIso(): List<Triple<String, String, String>> {
        val result = mutableListOf<Triple<String, String, String>>()
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, -6)
        repeat(7) {
            val iso = formatCalendar(cal, ISO_PATTERN)
            val shortDay = formatCalendar(cal, SHORT_DAY_PATTERN)
            val display = formatCalendar(cal, SHORT_DATE_PATTERN)
            result.add(Triple(iso, shortDay, display))
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return result
    }

    fun formatDisplayDate(dateIso: String): String {
        val today = todayIso()
        if (dateIso == today) return "Today"
        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -1) }
        if (dateIso == formatCalendar(yesterdayCal, ISO_PATTERN)) return "Yesterday"
        val parsed = parseIso(dateIso) ?: return dateIso
        return SimpleDateFormat(DISPLAY_PATTERN, Locale.getDefault()).format(parsed.time)
    }

    fun formatTimestampNow(): String {
        return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            .format(Calendar.getInstance().time)
    }

    fun isoToUtcMillis(dateIso: String): Long {
        val sdf = SimpleDateFormat(ISO_PATTERN, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.parse(dateIso)?.time ?: System.currentTimeMillis()
    }

    fun utcMillisToIso(millis: Long): String {
        val sdf = SimpleDateFormat(ISO_PATTERN, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = millis
        }
        return sdf.format(cal.time)
    }

    fun parseNumericDate(day: Int, month: Int, rawYear: Int): String? {
        val year = if (rawYear < 100) 2000 + rawYear else rawYear
        if (month !in 1..12 || day !in 1..31 || year !in 2000..2100) return null
        val cal = Calendar.getInstance().apply {
            isLenient = false
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
        return try {
            formatCalendar(cal, ISO_PATTERN)
        } catch (_: Exception) {
            null
        }
    }

    private fun parseIso(dateIso: String): Calendar? {
        return try {
            val date = SimpleDateFormat(ISO_PATTERN, Locale.US).parse(dateIso) ?: return null
            Calendar.getInstance().apply { time = date }
        } catch (_: Exception) {
            null
        }
    }

    private fun formatCalendar(cal: Calendar, pattern: String): String {
        return SimpleDateFormat(pattern, Locale.US).format(cal.time)
    }
}
