package com.ugurbuga.followtvmovie.core.domain.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

actual fun getTodayDateIsoString(): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return formatter.format(Date())
}
