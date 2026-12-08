package com.example.util

import com.example.model.AppLanguage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

fun bi(language: AppLanguage, en: String, hi: String): String =
    if (language == AppLanguage.HINDI) hi else en

fun formatRelativeTime(publishedAtMillis: Long, language: AppLanguage): String {
    if (publishedAtMillis <= 0L) return bi(language, "Recent", "हालिया")
    val now = System.currentTimeMillis()
    val diff = (now - publishedAtMillis).coerceAtLeast(0L)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
    val hours = TimeUnit.MILLISECONDS.toHours(diff)
    val days = TimeUnit.MILLISECONDS.toDays(diff)

    return when {
        minutes < 2 -> bi(language, "Just now", "अभी-अभी")
        minutes < 60 -> bi(language, "${minutes}m ago", "$minutes मिनट पहले")
        hours < 24 -> bi(language, "${hours}h ago", "$hours घंटे पहले")
        days < 7 -> bi(language, "${days}d ago", "$days दिन पहले")
        else -> formatShortDate(publishedAtMillis, language)
    }
}

fun formatShortDate(millis: Long, language: AppLanguage): String {
    if (millis <= 0L) return bi(language, "Date unavailable", "तिथि उपलब्ध नहीं")
    val locale = if (language == AppLanguage.HINDI) Locale("hi", "IN") else Locale("en", "IN")
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", locale)
    return sdf.format(Date(millis))
}

fun formatHeaderDate(language: AppLanguage): String {
    val locale = if (language == AppLanguage.HINDI) Locale("hi", "IN") else Locale("en", "IN")
    val sdf = SimpleDateFormat("EEEE, dd MMMM yyyy", locale)
    return sdf.format(Date())
}

fun normalizeHeadlineFingerprint(title: String): String {
    return title
        .lowercase(Locale.ROOT)
        .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()
        .split(" ")
        .filter { it.length > 2 }
        .take(10)
        .joinToString(" ")
}

fun extractKeywords(title: String): Set<String> {
    val stopWords = setOf(
        "the", "and", "for", "with", "from", "that", "this", "into", "over", "after",
        "amid", "says", "said", "will", "have", "has", "are", "was", "were", "new",
        "about", "more", "than", "their", "his", "her", "its", "who", "what", "when",
        "where", "why", "how", "not", "but", "all", "can", "out", "off", "news", "live",
        "latest", "update", "updates", "today", "report", "reports",
        "और", "के", "की", "का", "में", "से", "को", "पर", "है", "हैं", "था", "थी", "ने",
        "एक", "लिए", "साथ", "किया", "गया", "हुई", "हुआ", "बाद", "तक", "यह", "वह"
    )
    return title
        .lowercase(Locale.ROOT)
        .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
        .split(Regex("\\s+"))
        .filter { it.length >= 4 && it !in stopWords }
        .toSet()
}
