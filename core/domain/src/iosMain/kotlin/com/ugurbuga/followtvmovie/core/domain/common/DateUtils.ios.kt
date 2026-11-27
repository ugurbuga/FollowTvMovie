package com.ugurbuga.followtvmovie.core.domain.common

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale

actual fun getTodayDateIsoString(): String {
    val formatter = NSDateFormatter()
    formatter.dateFormat = "yyyy-MM-dd"
    formatter.locale = NSLocale.currentLocale
    return formatter.stringFromDate(NSDate())
}
