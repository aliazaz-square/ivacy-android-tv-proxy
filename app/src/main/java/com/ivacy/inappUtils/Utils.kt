package com.ivacy.inappUtils

import com.ivacy.ui.Constants
import java.text.DateFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun convertIntoDate(dateString: String): Date? {
    val inFormatter: DateFormat =
        SimpleDateFormat(Constants.SERVER_DATE_FORMAT, Locale.ENGLISH)
    inFormatter.timeZone = TimeZone.getTimeZone("UTC")
    var date: Date? = null
    try {
        date = inFormatter.parse(dateString)
    } catch (e: ParseException) {
        e.printStackTrace()
    }
    return date
}
