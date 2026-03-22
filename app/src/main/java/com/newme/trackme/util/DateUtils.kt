package com.newme.trackme.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun today(): String = dateFormat.format(Date())

    fun startOfDayMillis(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun formatDuration(ms: Long): String {
        val hours   = ms / 3_600_000
        val minutes = (ms % 3_600_000) / 60_000
        return when {
            hours > 0   -> "${hours}h ${minutes}m"
            else        -> "${minutes}m"
        }
    }

    fun formatDate(dateStr: String): String {
        return runCatching {
            val date = dateFormat.parse(dateStr) ?: return dateStr
            SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(date)
        }.getOrDefault(dateStr)
    }

    fun lastNDays(n: Int): List<String> {
        val calendar = Calendar.getInstance()
        return (0 until n).map { i ->
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            dateFormat.format(calendar.time)
        }.reversed()
    }
}