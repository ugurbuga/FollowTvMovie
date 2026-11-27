package com.ugurbuga.followtvmovie.core.domain.common

expect fun getTodayDateIsoString(): String

fun isFutureDate(releaseDateStr: String?): Boolean {
    if (releaseDateStr.isNullOrBlank()) return false
    val trimmed = releaseDateStr.trim()
    if (trimmed.length < 10) return false
    val today = getTodayDateIsoString()
    return trimmed.take(10) > today.take(10)
}

fun parseIsoDateToEpochDays(dateStr: String): Long? {
    if (dateStr.length < 10) return null
    val year = dateStr.substring(0, 4).toLongOrNull() ?: return null
    val month = dateStr.substring(5, 7).toIntOrNull() ?: return null
    val day = dateStr.substring(8, 10).toLongOrNull() ?: return null

    val y = if (month <= 2) year - 1 else year
    val m = if (month <= 2) month + 12 else month
    val era = (if (y >= 0) y else y - 399) / 400
    val yoe = y - era * 400
    val doy = (153 * (m - 3) + 2) / 5 + day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097 + doe - 719468
}

fun calculateDaysRemaining(targetDateStr: String?): Long {
    if (targetDateStr.isNullOrBlank()) return 0L
    val targetDays = parseIsoDateToEpochDays(targetDateStr.trim()) ?: return 0L
    val todayDays = parseIsoDateToEpochDays(getTodayDateIsoString()) ?: return 0L
    return (targetDays - todayDays).coerceAtLeast(0L)
}
