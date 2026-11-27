package com.ugurbuga.followtvmovie.core.domain.common

import kotlin.js.Date

actual fun getTodayDateIsoString(): String {
    return Date().toISOString().take(10)
}
