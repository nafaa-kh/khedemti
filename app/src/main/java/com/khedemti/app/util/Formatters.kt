package com.khedemti.app.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

object Formatters {
    private val symbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = ' '
        decimalSeparator = '.'
    }
    private val wholeFormat = DecimalFormat("#,##0", symbols)
    private val decimalFormat = DecimalFormat("#,##0.00", symbols)
    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val shortDayFormatter = DateTimeFormatter.ofPattern("dd MMM")

    fun money(amount: Double, currency: String): String {
        val isWhole = abs(amount - amount.toLong()) < 0.005
        val formatted = if (isWhole) wholeFormat.format(amount) else decimalFormat.format(amount)
        return "$formatted $currency"
    }

    fun number(value: Double): String {
        val isWhole = abs(value - value.toLong()) < 0.005
        return if (isWhole) wholeFormat.format(value) else decimalFormat.format(value)
    }

    fun percent(value: Double): String = "${decimalFormat.format(value)}%"

    fun dateMillis(millis: Long): String {
        val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        return date.format(dateFormatter)
    }

    fun localDate(date: LocalDate): String = date.format(dateFormatter)

    fun shortDate(date: LocalDate): String = date.format(shortDayFormatter)

    fun hourRange(startHour: Int, durationHours: Int): String {
        val endHour = (startHour + durationHours).coerceAtMost(23)
        return "${startHour.toString().padStart(2, '0')}:00 - ${endHour.toString().padStart(2, '0')}:00"
    }
}
