package com.gatix.presentation.components

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun startOfTodayMillis(): Long = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

fun formatJourneyDate(millis: Long): String {
    val formatter = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
    return formatter.format(Date(millis))
}

fun formatShortTime(millis: Long): String {
    val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    return formatter.format(Date(millis))
}

fun formatInr(amount: Int): String = "₹%,d".format(Locale.US, amount)
