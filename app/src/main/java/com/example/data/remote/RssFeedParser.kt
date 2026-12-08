package com.example.data.remote

import android.util.Xml
import androidx.core.text.HtmlCompat
import com.example.data.local.ArticleEntity
import com.example.data.local.RssSourceEntity
import com.example.model.BIHAR_DISTRICTS
import com.example.model.CredibilityStatus
import com.example.model.NewsCategory
import com.example.util.normalizeHeadlineFingerprint
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.net.URI
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object RssFeedParser {

    private val datePatterns = listOf(
        "EEE, dd MMM yyyy HH:mm:ss Z",
        "EEE, dd MMM yyyy HH:mm:ss zzz",
        "EEE, d MMM yyyy HH:mm:ss Z",
        "EEE, d MMM yyyy HH:mm:ss zzz",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssZ",
        "dd MMM yyyy HH:mm:ss Z",
        "yyyy-MM-dd HH:mm:ss",
    )

    private val opinionMarkers = listOf(
        "opinion:", "editorial:", "comment:", "analysis:", "viewpoint:", "column:",
        "perspective:", "op-ed", "संपादकीय", "विचार:", "विश्लेषण:"
    )

    private val disputedMarkers = listOf(
        "alleges", "alleged", "allegedly", "claims", "claimed", "rumour", "rumor",
        "disputed", "accuses", "accused", "row over", "controversy", "fact check",
        "आरोप", "दावा", "विवाद"
    )

    private val sensationalMarkers = listOf(
        "shocking", "you won't believe", "mind-blowing", "miracle", "secret revealed",
        "jaw-dropping", "explosive!!", "must watch", "viral!!", "चौकाने वाला"
    )

    private val imgSrcRegex = Regex("<img[^>]+src=[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE)

    fun parse(
        inputStream: InputStream,
        source: RssSourceEntity,
        nowMillis: Long = System.currentTimeMillis(),
        maxItems: Int = 25,
    ): List<ArticleEntity> {
        val results = mutableListOf<ArticleEntity>()
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            setInput(inputStream, null)
        }

        var inItem = false
        var isAtomEntry = false
        var currentTag = ""

        var title = ""
        var description = ""
        var link = ""
        var pubDateRaw = ""
        var imageUrl: String? = null
        var inlinePublisher: String? = null

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT && results.size < maxItems) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.orEmpty().lowercase(Locale.ROOT)
                    currentTag = tag
                    if (tag == "item" || tag == "entry") {
                        inItem = true
                        isAtomEntry = (tag == "entry")
                        title = ""
                        description = ""
                        link = ""
                        pubDateRaw = ""
                        imageUrl = null
                        inlinePublisher = null
                    } else if (inItem) {
                        when (tag) {
                            "link" -> {
                                if (isAtomEntry) {
                                    val rel = parser.getAttributeValue(null, "rel")
                                    val href = parser.getAttributeValue(null, "href")
                                    if (!href.isNullOrBlank() && (rel == null || rel == "alternate")) {
                                        link = href.trim()
                                    }
                                }
                            }
                            "enclosure" -> {
                                val type = parser.getAttributeValue(null, "type").orEmpty()
                                val url = parser.getAttributeValue(null, "url")
                                if (!url.isNullOrBlank() && (type.startsWith("image") || url.looksLikeImage())) {
                                    imageUrl = imageUrl ?: url.trim()
                                }
                            }
                            "media:content", "media:thumbnail", "thumbnail" -> {
                                val url = parser.getAttributeValue(null, "url")
                                if (!url.isNullOrBlank()) {
                                    imageUrl = imageUrl ?: url.trim()
                                }
                            }
                        }
                    }
                }

                XmlPullParser.TEXT -> {
                    if (inItem) {
                        val text = parser.text.orEmpty()
                        when (currentTag) {
                            "title" -> title += text
                            "description", "summary", "content", "content:encoded" -> {
                                if (description.length < 1800) description += text
                            }
                            "link" -> if (!isAtomEntry) link += text
                            "pubdate", "published", "updated", "dc:date" -> pubDateRaw += text
                            "source" -> inlinePublisher = (inlinePublisher.orEmpty() + text).trim()
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    val tag = parser.name.orEmpty().lowercase(Locale.ROOT)
                    if (tag == "item" || tag == "entry") {
                        inItem = false
                        val built = buildArticleEntity(
                            rawTitle = title,
                            rawDescription = description,
                            rawLink = link,
                            rawPubDate = pubDateRaw,
                            rawImageUrl = imageUrl,
                            inlinePublisher = inlinePublisher,
                            source = source,
                            nowMillis = nowMillis,
                        )
                        if (built != null) {
                            results.add(built)
                        }
                    }
                    currentTag = ""
                }
            }
            eventType = parser.next()
        }

        return results
    }

    private fun buildArticleEntity(
        rawTitle: String,
        rawDescription: String,
        rawLink: String,
        rawPubDate: String,
        rawImageUrl: String?,
        inlinePublisher: String?,
        source: RssSourceEntity,
        nowMillis: Long,
    ): ArticleEntity? {
        val cleanLink = rawLink.trim()
        if (cleanLink.isBlank() || (!cleanLink.startsWith("http://") && !cleanLink.startsWith("https://"))) {
            return null
        }

        var cleanTitle = stripHtml(rawTitle).trim()
        if (cleanTitle.length < 8) return null

        // Google News RSS titles often end with " - Publisher Name"
        var resolvedPublisher = inlinePublisher?.takeIf { it.isNotBlank() } ?: source.name
        if (source.feedUrl.contains("news.google.com") && cleanTitle.contains(" - ")) {
            val lastDash = cleanTitle.lastIndexOf(" - ")
            if (lastDash > 16) {
                val trailingPub = cleanTitle.substring(lastDash + 3).trim()
                if (trailingPub.length in 2..48) {
                    if (inlinePublisher.isNullOrBlank()) resolvedPublisher = trailingPub
                    cleanTitle = cleanTitle.substring(0, lastDash).trim()
                }
            }
        }

        val extractedImg = rawImageUrl
            ?: imgSrcRegex.find(rawDescription)?.groupValues?.getOrNull(1)
        val safeImageUrl = extractedImg
            ?.trim()
            ?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
            ?.replace("http://", "https://")

        val cleanDesc = stripHtml(rawDescription)
            .replace(cleanTitle, "")
            .trim()
            .take(520)

        val publishedMillis = parseDateMillis(rawPubDate.trim()) ?: nowMillis
        // Never mark an old article as breaking news (must be <= 6 hours old and in breaking feed or urgent)
        val ageHours = TimeUnit.MILLISECONDS.toHours((nowMillis - publishedMillis).coerceAtLeast(0L))
        val isFresh = ageHours <= 6
        val isBreaking = (source.categoryId == NewsCategory.BREAKING.id && isFresh)

        val combinedLower = "$cleanTitle $cleanDesc".lowercase(Locale.ROOT)
        val isOpinion = opinionMarkers.any { it in combinedLower }
        val isDisputed = disputedMarkers.any { it in combinedLower }
        val isSensational = sensationalMarkers.any { it in combinedLower } ||
            cleanTitle.count { it == '!' } >= 2 ||
            (cleanTitle.length > 25 && cleanTitle.count { it.isUpperCase() } > cleanTitle.length * 0.72)

        val credibility = when {
            isOpinion -> CredibilityStatus.OPINION_ANALYSIS
            isDisputed -> CredibilityStatus.DISPUTED_CLAIM
            ageHours <= 2 -> CredibilityStatus.DEVELOPING_UNVERIFIED
            else -> CredibilityStatus.REPORTED_SINGLE_SOURCE
        }

        val detectedDistrict = detectBiharDistrict(combinedLower, source.categoryId == NewsCategory.BIHAR.id)
        val locationLabel = when {
            detectedDistrict != null && detectedDistrict != "all" -> {
                val d = BIHAR_DISTRICTS.firstOrNull { it.id == detectedDistrict }
                if (d != null && d.id != "other") "${d.nameEn}, Bihar" else "Bihar, India"
            }
            source.categoryId == NewsCategory.BIHAR.id -> "Bihar, India"
            else -> source.regionTag
        }

        val canonical = canonicalizeUrl(cleanLink)
        val id = sha256Short(canonical)
        val fingerprint = normalizeHeadlineFingerprint(cleanTitle)

        // Infer Hindi script if title contains Devanagari characters
        val hasDevanagari = cleanTitle.any { it in '\u0900'..'\u097F' }
        val langCode = if (hasDevanagari) "hi" else source.languageCode

        return ArticleEntity(
            id = id,
            title = cleanTitle,
            description = cleanDesc.ifBlank { cleanTitle },
            link = cleanLink,
            canonicalLink = canonical,
            titleFingerprint = fingerprint,
            publisher = resolvedPublisher,
            categoryId = source.categoryId,
            languageCode = langCode,
            imageUrl = safeImageUrl,
            publishedAtMillis = publishedMillis.coerceAtMost(nowMillis),
            fetchedAtMillis = nowMillis,
            districtId = detectedDistrict,
            locationLabel = locationLabel,
            isBreaking = isBreaking,
            isOpinion = isOpinion,
            isSensationalHeadline = isSensational,
            credibilityStatus = credibility.name,
            corroboratingSourceCount = 1,
        )
    }

    private fun detectBiharDistrict(textLower: String, isBiharSource: Boolean): String? {
        for (district in BIHAR_DISTRICTS) {
            if (district.id == "all") continue
            if (district.keywords.any { kw -> textLower.contains(kw.lowercase(Locale.ROOT)) }) {
                return district.id
            }
        }
        if (isBiharSource || textLower.contains("bihar") || textLower.contains("बिहार")) {
            return "all"
        }
        return null
    }

    private fun stripHtml(raw: String): String {
        if (raw.isBlank()) return ""
        return try {
            HtmlCompat.fromHtml(raw, HtmlCompat.FROM_HTML_MODE_LEGACY)
                .toString()
                .replace('\u00A0', ' ')
                .replace(Regex("\\s+"), " ")
                .trim()
        } catch (_: Throwable) {
            raw.replace(Regex("<[^>]*>"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }
    }

    private fun parseDateMillis(raw: String): Long? {
        if (raw.isBlank()) return null
        for (pattern in datePatterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = true
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = sdf.parse(raw)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
                // try next format
            }
        }
        return null
    }

    private fun canonicalizeUrl(raw: String): String {
        return try {
            val uri = URI(raw.trim())
            val scheme = (uri.scheme ?: "https").lowercase(Locale.ROOT)
            val host = (uri.host ?: "").lowercase(Locale.ROOT).removePrefix("www.")
            val path = (uri.path ?: "").trimEnd('/')
            val keepQuery = if (host.contains("news.google.com") || host.contains("pib.gov.in")) {
                uri.query?.let { "?$it" }.orEmpty()
            } else {
                ""
            }
            "$scheme://$host$path$keepQuery"
        } catch (_: Exception) {
            raw.trim().lowercase(Locale.ROOT)
        }
    }

    private fun sha256Short(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.take(12).joinToString("") { "%02x".format(it) }
    }

    private fun String.looksLikeImage(): Boolean {
        val lower = lowercase(Locale.ROOT)
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
            lower.endsWith(".png") || lower.endsWith(".webp")
    }
}
