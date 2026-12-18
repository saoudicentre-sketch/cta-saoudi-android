package com.example.utils

import android.icu.util.IslamicCalendar
import android.os.Build
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object FormatUtils {
    private val enSymbols = DecimalFormatSymbols(Locale.US)
    private val dzdFormatter = DecimalFormat("#,##0.00", enSymbols)
    private val compactFormatter = DecimalFormat("#,##0.##", enSymbols)

    val ARABIC_MONTH_NAMES = listOf(
        "جانفي", "فيفري", "مارس", "أفريل", "ماي", "جوان",
        "جويلية", "أوت", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    fun parseNum(raw: String?): Double {
        if (raw.isNullOrBlank()) return 0.0
        val cleaned = raw.replace(',', '.').replace(Regex("[^0-9.-]"), "")
        return cleaned.toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0
    }

    fun sanitizeDecimalInput(raw: String): String {
        val cleaned = raw.replace(',', '.').replace(Regex("[^0-9.-]"), "")
        val dotIdx = cleaned.indexOf('.')
        return if (dotIdx >= 0) {
            val before = cleaned.substring(0, dotIdx + 1)
            val after = cleaned.substring(dotIdx + 1).replace(".", "")
            before + after
        } else {
            cleaned
        }
    }

    fun formatDZD(value: Double): String {
        val safe = if (value.isFinite()) value else 0.0
        return "DZD ${dzdFormatter.format(safe)}"
    }

    fun formatCompact(value: Double): String {
        val safe = if (value.isFinite()) value else 0.0
        return compactFormatter.format(safe)
    }

    fun formatEditableNumber(value: Double): String {
        if (!value.isFinite() || value == 0.0) return ""
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }

    fun formatArabicMonth(ym: String): String {
        val parts = ym.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: return ym
        val m = parts.getOrNull(1)?.toIntOrNull() ?: return ym
        val idx = (m - 1).coerceIn(0, 11)
        return "${ARABIC_MONTH_NAMES[idx]} $y"
    }

    fun getTodayStr(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun getTodayDayStr(): String = SimpleDateFormat("dd", Locale.US).format(Date())

    fun getCurrentMonthStr(): String = getTodayStr().substring(0, 7)

    fun shiftMonthStr(ym: String, delta: Int): String {
        val parts = ym.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: return getCurrentMonthStr()
        val m = parts.getOrNull(1)?.toIntOrNull() ?: return getCurrentMonthStr()
        val cal = Calendar.getInstance()
        cal.set(y, m - 1 + delta, 1)
        return String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun getNextMonthStr(ym: String): String = shiftMonthStr(ym, 1)

    fun getPrevMonthStr(ym: String): String = shiftMonthStr(ym, -1)

    fun nowIsoUtc(): String = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).format(Date())

    fun getTimeString(date: Date = Date()): String = SimpleDateFormat("HH:mm:ss", Locale.US).format(date)

    fun getShortTimeString(date: Date = Date()): String = SimpleDateFormat("HH:mm", Locale.US).format(date)

    fun getGregorianDateAr(date: Date = Date()): String =
        SimpleDateFormat("EEEE d MMMM yyyy", Locale("ar", "DZ")).format(date)

    private val hijriMonths = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    fun getHijriDateAr(date: Date = Date()): String {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                val cal = IslamicCalendar()
                cal.time = date
                val day = cal.get(IslamicCalendar.DAY_OF_MONTH)
                val monthIdx = cal.get(IslamicCalendar.MONTH).coerceIn(0, 11)
                val year = cal.get(IslamicCalendar.YEAR)
                "$day ${hijriMonths[monthIdx]} $year هـ"
            } else {
                ""
            }
        } catch (_: Throwable) {
            ""
        }
    }
}
