package com.example.ucp2.data.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val localeId: Locale = Locale.forLanguageTag("id-ID")

private fun apiDateFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
    timeZone = TimeZone.getTimeZone("UTC")
}

fun formatRupiah(value: Int): String =
    NumberFormat.getCurrencyInstance(localeId).apply { maximumFractionDigits = 0 }.format(value)

fun parseDateToMillis(date: String?): Long? = try {
    if (date.isNullOrBlank()) null else apiDateFormat().parse(date)?.time
} catch (e: Exception) {
    null
}

fun millisToApiDate(millis: Long): String = apiDateFormat().format(Date(millis))

/** "2023-05-01" -> "01 Mei 2023" */
fun formatTanggal(date: String?): String {
    val millis = parseDateToMillis(date) ?: return "-"
    val fmt = SimpleDateFormat("dd MMMM yyyy", localeId).apply { timeZone = TimeZone.getTimeZone("UTC") }
    return fmt.format(Date(millis))
}


fun hitungUsia(date: String?): String? {
    val born = parseDateToMillis(date) ?: return null
    val b = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = born }
    val n = Calendar.getInstance()
    var months = (n.get(Calendar.YEAR) - b.get(Calendar.YEAR)) * 12 +
            (n.get(Calendar.MONTH) - b.get(Calendar.MONTH))
    if (n.get(Calendar.DAY_OF_MONTH) < b.get(Calendar.DAY_OF_MONTH)) months--
    if (months < 0) return null
    val years = months / 12
    val rest = months % 12
    return when {
        years > 0 && rest > 0 -> "$years tahun $rest bulan"
        years > 0 -> "$years tahun"
        else -> "$months bulan"
    }
}

fun String.capitalizeFirst(): String = replaceFirstChar { it.uppercase() }


fun emojiHewan(jenis: String): String {
    val j = jenis.lowercase()
    return when {
        "sapi" in j -> "🐄"
        "kambing" in j -> "🐐"
        "domba" in j -> "🐑"
        "ayam" in j -> "🐔"
        "bebek" in j || "itik" in j -> "🦆"
        "kerbau" in j -> "🐃"
        "kuda" in j -> "🐎"
        "babi" in j -> "🐖"
        "kelinci" in j -> "🐇"
        "ikan" in j || "lele" in j || "nila" in j -> "🐟"
        else -> "🐾"
    }
}