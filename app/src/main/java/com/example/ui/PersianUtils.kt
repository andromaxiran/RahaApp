package com.example.ui

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

fun Int.toPersianDigits(): String = this.toString().toPersianDigits()

fun String.toPersianDigits(): String {
    val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val sb = StringBuilder(length)
    for (ch in this) {
        if (ch in '0'..'9') {
            sb.append(persianDigits[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun formatPersianTimeAgo(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diffMs = (now - timestamp).coerceAtLeast(0L)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(diffMs)
    val hours = TimeUnit.MILLISECONDS.toHours(diffMs)
    val days = TimeUnit.MILLISECONDS.toDays(diffMs)

    return when {
        minutes < 1 -> "همین الان"
        minutes < 60 -> "${minutes.toInt().toPersianDigits()} دقیقه پیش"
        hours < 24 -> "${hours.toInt().toPersianDigits()} ساعت پیش"
        days == 1L -> "دیروز"
        days < 7 -> "${days.toInt().toPersianDigits()} روز پیش"
        else -> {
            val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
            "ساعت ${sdf.format(Date(timestamp)).toPersianDigits()}"
        }
    }
}

fun angerLevelLabel(intensity: Int): String = when (intensity) {
    in 1..2 -> "آرام و متعادل"
    in 3..4 -> "کمی دلخور و کلافه"
    in 5..6 -> "تنش متوسط"
    in 7..8 -> "خشم بالا — نیاز به مکث"
    else -> "طوفان شدید — بیا با هم آرامش کنیم"
}
