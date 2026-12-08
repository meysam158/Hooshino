package com.aibuddy.app.util

import java.text.NumberFormat
import java.util.Locale

object PersianUtils {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(value: Int): String = toPersianDigits(value.toString())

    fun toPersianDigits(value: Long): String = toPersianDigits(value.toString())

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatNumber(value: Int): String {
        val formatted = NumberFormat.getNumberInstance(Locale.US).format(value)
        return toPersianDigits(formatted.replace(",", "،"))
    }

    fun persianWeekdayShort(dayIndex: Int): String = when (dayIndex % 7) {
        0 -> "ش"
        1 -> "ی"
        2 -> "د"
        3 -> "س"
        4 -> "چ"
        5 -> "پ"
        else -> "ج"
    }

    fun persianWeekdayFull(dayIndex: Int): String = when (dayIndex % 7) {
        0 -> "شنبه"
        1 -> "یکشنبه"
        2 -> "دوشنبه"
        3 -> "سه‌شنبه"
        4 -> "چهارشنبه"
        5 -> "پنج‌شنبه"
        else -> "جمعه"
    }

    fun levelTitle(level: Int): String = when {
        level <= 2 -> "کاوشگر تازه‌وارد"
        level <= 5 -> "شاگرد پرامپت‌نویسی"
        level <= 10 -> "سازنده هوشمند"
        level <= 18 -> "معمار هوش مصنوعی"
        else -> "استاد ای‌آی"
    }
}
