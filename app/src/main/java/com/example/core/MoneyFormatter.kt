package com.example.core

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AppLanguage(val wire: String) {
    BN("bn"),
    EN("en");

    companion object {
        fun fromWire(value: String?): AppLanguage =
            entries.firstOrNull { it.wire == value } ?: BN
    }
}

object MoneyFormatter {

    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBengaliDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(bnDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val idx = bnDigits.indexOf(ch)
            if (idx >= 0) sb.append(('0' + idx))
            else sb.append(ch)
        }
        return sb.toString()
    }

    /**
     * Exact integer minor-unit parser (1 BDT = 100 paisa).
     * Never uses floating-point arithmetic.
     */
    fun parseBdtToMinor(rawInput: String): Long? {
        val cleaned = normalizeDigits(rawInput).trim().replace(",", "")
        if (cleaned.isEmpty()) return null
        val parts = cleaned.split(".")
        if (parts.size > 2) return null
        val takaPart = parts[0].ifEmpty { "0" }
        if (!takaPart.all { it.isDigit() }) return null
        val taka = takaPart.toLongOrNull() ?: return null
        if (taka > 1_000_000_000L) return null
        val paisa = if (parts.size == 2) {
            val frac = parts[1]
            if (!frac.all { it.isDigit() }) return null
            when (frac.length) {
                0 -> 0L
                1 -> (frac.toLongOrNull() ?: return null) * 10L
                2 -> frac.toLongOrNull() ?: return null
                else -> frac.substring(0, 2).toLongOrNull() ?: return null
            }
        } else 0L
        return taka * 100L + paisa
    }

    fun minorToEditableString(minor: Long): String {
        val absMinor = kotlin.math.abs(minor)
        val taka = absMinor / 100L
        val paisa = absMinor % 100L
        return if (paisa == 0L) taka.toString() else String.format(Locale.US, "%d.%02d", taka, paisa)
    }

    fun formatBdt(amountMinor: Long, language: AppLanguage, showSign: Boolean = false): String {
        val negative = amountMinor < 0
        val absMinor = kotlin.math.abs(amountMinor)
        val taka = absMinor / 100L
        val paisa = absMinor % 100L
        val formattedTaka = formatIndianGrouping(taka)
        val rawNumber = if (paisa == 0L) {
            formattedTaka
        } else {
            "$formattedTaka.${String.format(Locale.US, "%02d", paisa)}"
        }
        val localizedNumber = if (language == AppLanguage.BN) toBengaliDigits(rawNumber) else rawNumber
        val prefix = when {
            negative -> "-৳ "
            showSign && amountMinor > 0 -> "+৳ "
            else -> "৳ "
        }
        return "$prefix$localizedNumber"
    }

    fun formatNumber(value: Long, language: AppLanguage): String {
        val s = value.toString()
        return if (language == AppLanguage.BN) toBengaliDigits(s) else s
    }

    fun maskSensitiveNumber(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.length > 4) "•••• ${trimmed.takeLast(4)}" else "••••"
    }

    private fun formatIndianGrouping(value: Long): String {
        val s = value.toString()
        if (s.length <= 3) return s
        val lastThree = s.takeLast(3)
        var rest = s.dropLast(3)
        val groups = mutableListOf<String>()
        while (rest.length > 2) {
            groups.add(0, rest.takeLast(2))
            rest = rest.dropLast(2)
        }
        if (rest.isNotEmpty()) groups.add(0, rest)
        return groups.joinToString(",") + "," + lastThree
    }

    fun monthKeyFromMillis(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun previousMonthKey(monthKey: String): String {
        val parts = monthKey.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: return monthKey
        val month = parts.getOrNull(1)?.toIntOrNull() ?: return monthKey
        return if (month == 1) {
            String.format(Locale.US, "%04d-12", year - 1)
        } else {
            String.format(Locale.US, "%04d-%02d", year, month - 1)
        }
    }

    fun formatDate(millis: Long, language: AppLanguage): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
        val str = sdf.format(Date(millis))
        return if (language == AppLanguage.BN) localizeMonthNamesBn(toBengaliDigits(str)) else str
    }

    fun formatDateTime(millis: Long, language: AppLanguage): String {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH)
        val str = sdf.format(Date(millis))
        return if (language == AppLanguage.BN) localizeMonthNamesBn(toBengaliDigits(str)) else str
    }

    fun formatMonthYear(monthKey: String, language: AppLanguage): String {
        val parts = monthKey.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: return monthKey
        val month = parts.getOrNull(1)?.toIntOrNull() ?: return monthKey
        val enMonths = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val bnMonths = listOf("জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর")
        val mName = if (language == AppLanguage.BN) bnMonths.getOrElse(month - 1) { "" } else enMonths.getOrElse(month - 1) { "" }
        val yStr = if (language == AppLanguage.BN) toBengaliDigits(year.toString()) else year.toString()
        return "$mName $yStr"
    }

    private fun localizeMonthNamesBn(text: String): String {
        return text
            .replace("Jan", "জানু")
            .replace("Feb", "ফেব")
            .replace("Mar", "মার্চ")
            .replace("Apr", "এপ্রি")
            .replace("May", "মে")
            .replace("Jun", "জুন")
            .replace("Jul", "জুলাই")
            .replace("Aug", "আগস্ট")
            .replace("Sep", "সেপ্টে")
            .replace("Oct", "অক্টো")
            .replace("Nov", "নভে")
            .replace("Dec", "ডিসে")
            .replace("AM", "সকাল")
            .replace("PM", "বিকাল")
    }
}
