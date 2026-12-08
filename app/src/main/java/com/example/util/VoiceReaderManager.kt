package com.example.util

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.model.AiArticleSummary
import com.example.model.AppLanguage
import com.example.model.DailyBriefSection
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

enum class AnchorVoiceLanguage(
    val labelEn: String,
    val labelHi: String,
) {
    AUTO("Auto Detect", "स्वतः पहचान"),
    HINDI("Hindi", "हिंदी"),
    ENGLISH("Indian EN", "अंग्रेज़ी"),
    BILINGUAL("Bilingual", "द्विभाषी");

    fun label(uiLanguage: AppLanguage): String =
        if (uiLanguage == AppLanguage.HINDI) labelHi else labelEn
}

enum class AnchorVoiceStyle(
    val labelEn: String,
    val labelHi: String,
    val toneHintEn: String,
    val toneHintHi: String,
    val rateMultiplier: Float,
    val pitch: Float,
    val pauseMs: Long,
) {
    BREAKING(
        labelEn = "Breaking",
        labelHi = "ब्रेकिंग",
        toneHintEn = "Serious, crisp & urgent delivery",
        toneHintHi = "गंभीर, स्पष्ट और त्वरित प्रस्तुति",
        rateMultiplier = 0.98f,
        pitch = 0.97f,
        pauseMs = 260L,
    ),
    NORMAL(
        labelEn = "Normal",
        labelHi = "सामान्य",
        toneHintEn = "Warm, pleasant & engaging presenter tone",
        toneHintHi = "मधुर, सहज और विश्वसनीय प्रस्तुति",
        rateMultiplier = 1.00f,
        pitch = 1.04f,
        pauseMs = 220L,
    ),
    SPORTS(
        labelEn = "Sports",
        labelHi = "खेल",
        toneHintEn = "Energetic, lively & upbeat pace",
        toneHintHi = "ऊर्जावान और रोचक गति",
        rateMultiplier = 1.07f,
        pitch = 1.08f,
        pauseMs = 170L,
    ),
    BUSINESS(
        labelEn = "Business",
        labelHi = "व्यापार",
        toneHintEn = "Measured, composed & analytical",
        toneHintHi = "संतुलित, शांत और विश्लेषणात्मक",
        rateMultiplier = 0.94f,
        pitch = 1.01f,
        pauseMs = 250L,
    ),
    EDUCATION(
        labelEn = "Education",
        labelHi = "शिक्षा",
        toneHintEn = "Clear, patient & easy to follow",
        toneHintHi = "स्पष्ट, सरल और समझने में आसान",
        rateMultiplier = 0.91f,
        pitch = 1.05f,
        pauseMs = 280L,
    ),
    BULLETIN(
        labelEn = "Bulletin",
        labelHi = "बुलेटिन",
        toneHintEn = "Full studio daily news broadcast",
        toneHintHi = "संपूर्ण दैनिक समाचार बुलेटिन",
        rateMultiplier = 0.98f,
        pitch = 1.03f,
        pauseMs = 300L,
    );

    fun label(uiLanguage: AppLanguage): String =
        if (uiLanguage == AppLanguage.HINDI) labelHi else labelEn

    fun toneHint(uiLanguage: AppLanguage): String =
        if (uiLanguage == AppLanguage.HINDI) toneHintHi else toneHintEn

    companion object {
        fun recommendedFor(article: NewsArticle): AnchorVoiceStyle = when {
            article.isBreaking || article.categoryId == NewsCategory.BREAKING.id ||
                article.categoryId == NewsCategory.WEATHER.id -> BREAKING
            article.categoryId == NewsCategory.SPORTS.id ||
                article.categoryId == NewsCategory.CRICKET.id -> SPORTS
            article.categoryId == NewsCategory.BUSINESS.id -> BUSINESS
            article.categoryId == NewsCategory.EDUCATION.id ||
                article.categoryId == NewsCategory.EMPLOYMENT.id ||
                article.categoryId == NewsCategory.CURRENT_AFFAIRS.id ||
                article.categoryId == NewsCategory.SCI_TECH.id -> EDUCATION
            else -> NORMAL
        }
    }
}

data class VoiceSegment(
    val text: String,
    val language: AppLanguage,
    val style: AnchorVoiceStyle,
    val titleLabel: String,
    val articleId: String? = null,
)

data class VoiceState(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val isPaused: Boolean = false,
    val isBulletin: Boolean = false,
    val sessionId: String? = null,
    val activeArticleId: String? = null,
    val activeTitle: String = "",
    val currentSegmentText: String = "",
    val currentSegmentIndex: Int = 0,
    val totalSegments: Int = 0,
    val languageMode: AnchorVoiceLanguage = AnchorVoiceLanguage.AUTO,
    val detectedOrActiveLanguage: AppLanguage = AppLanguage.ENGLISH,
    val voiceStyle: AnchorVoiceStyle = AnchorVoiceStyle.NORMAL,
    val speed: Float = 1.0f,
    val volume: Float = 0.95f,
    val selectedHindiVoiceLabel: String = "System hi-IN",
    val selectedEnglishVoiceLabel: String = "System en-IN",
    val statusMessage: String? = null,
) {
    val hasActiveSession: Boolean get() = totalSegments > 0 && (isSpeaking || isPaused)
    val progress: Float
        get() = if (totalSegments <= 0) 0f
        else ((currentSegmentIndex + if (isSpeaking) 0.5f else 0f) / totalSegments.toFloat()).coerceIn(0f, 1f)
}

/**
 * SIYA — AI Virtual Female News Anchor Voice System.
 * Uses Android's licensed neural TextToSpeech voices (selecting the highest-quality
 * female hi-IN and en-IN voices available on device) with sentence-level queueing
 * for true Play, Pause, Resume, Stop, Replay, Speed, Volume, Auto-Language Detection,
 * Bilingual Switching, and News Category Delivery Styles.
 */
class VoiceReaderManager(context: Context) {

    companion object {
        const val ANCHOR_NAME = "SIYA"
        const val SESSION_BULLETIN = "daily_news_bulletin"

        private val FEMALE_HINTS = listOf(
            "hia", "hic", "hie", "ena", "enc", "ene", "female", "woman",
            "sangeeta", "lekha", "neelam", "swara", "neerja", "aditi",
            "kavya", "heera", "kalpana", "veena", "isha", "ananya", "sfg", "iob"
        )
        private val MALE_HINTS = listOf(
            "hib", "hid", "hif", "enb", "end", "enf", "male", "man",
            "rishi", "prabhat", "madhur", "hemant", "arjun", "vikram"
        )

        fun detectLanguage(text: String): AppLanguage {
            var devanagariCount = 0
            var latinCount = 0
            for (ch in text) {
                when {
                    ch in '\u0900'..'\u097F' -> devanagariCount++
                    ch in 'A'..'Z' || ch in 'a'..'z' -> latinCount++
                }
            }
            return if (devanagariCount >= 6 && devanagariCount * 3 >= latinCount) {
                AppLanguage.HINDI
            } else {
                AppLanguage.ENGLISH
            }
        }

        private fun sanitizeForSpeech(raw: String): String {
            return raw
                .replace(Regex("\\[AI Preview[^\\]]*]"), "")
                .replace(Regex("\\[AI प्रीव्यू[^\\]]*]"), "")
                .replace(Regex("\\[Sample Placeholder]"), "")
                .replace(Regex("\\[सैंपल प्लेसहोल्डर]"), "")
                .replace("— Connect Firebase AI Logic for a live Gemini-generated concise English brief.", "")
                .replace("— लाइव जेमिनी हिंदी अनुवाद और सरल सारांश के लिए Firebase AI Logic सक्षम करें।", "")
                .replace(Regex("https?://\\S+"), "")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        private fun splitSentences(text: String, maxChunkChars: Int = 260): List<String> {
            val cleaned = sanitizeForSpeech(text)
            if (cleaned.isBlank()) return emptyList()
            val rawParts = cleaned
                .split(Regex("(?<=[.!?।])\\s+"))
                .map { it.trim() }
                .filter { it.isNotBlank() }

            val chunks = mutableListOf<String>()
            for (part in rawParts) {
                if (part.length <= maxChunkChars) {
                    chunks.add(part)
                } else {
                    part.split(Regex("(?<=[,;:])\\s+"))
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .forEach { sub -> chunks.add(sub.take(maxChunkChars)) }
                }
            }
            return chunks
        }

        /**
         * Builds a broadcast-ready script from the verified AI-generated summary ONLY
         * (respecting publisher copyright by never reproducing full copyrighted articles).
         */
        fun buildArticleScript(
            article: NewsArticle,
            summary: AiArticleSummary?,
            languageMode: AnchorVoiceLanguage,
            style: AnchorVoiceStyle,
            fallbackUiLanguage: AppLanguage,
        ): List<VoiceSegment> {
            val title = article.title.trim()
            val enSummary = sanitizeForSpeech(summary?.summaryEn ?: article.description).ifBlank { title }
            val hiSummary = sanitizeForSpeech(summary?.summaryHi ?: article.description).ifBlank { title }
            val enWhy = summary?.whyItMattersEn?.let { sanitizeForSpeech(it) }.orEmpty()
            val hiWhy = summary?.whyItMattersHi?.let { sanitizeForSpeech(it) }.orEmpty()

            val resolvedSingleLang = when (languageMode) {
                AnchorVoiceLanguage.HINDI -> AppLanguage.HINDI
                AnchorVoiceLanguage.ENGLISH -> AppLanguage.ENGLISH
                AnchorVoiceLanguage.AUTO -> detectLanguage("$title ${article.description}")
                AnchorVoiceLanguage.BILINGUAL -> fallbackUiLanguage
            }

            val segments = mutableListOf<VoiceSegment>()

            fun addEnglishSegments(includeIntro: Boolean) {
                if (includeIntro) {
                    val intro = when (style) {
                        AnchorVoiceStyle.BREAKING ->
                            "Breaking news from Bharat Today. This is Siya, your A.I. virtual news presenter."
                        AnchorVoiceStyle.SPORTS ->
                            "Sports desk update with Siya on Bharat Today."
                        AnchorVoiceStyle.BUSINESS ->
                            "Business and economy brief from Bharat Today with Siya."
                        AnchorVoiceStyle.EDUCATION ->
                            "Education brief from Bharat Today. Here are the key points."
                        else ->
                            "Bharat Today news summary, presented by Siya, your A.I. virtual anchor."
                    }
                    segments.add(VoiceSegment(intro, AppLanguage.ENGLISH, style, title, article.id))
                }
                segments.add(VoiceSegment(title, AppLanguage.ENGLISH, style, title, article.id))
                splitSentences(enSummary).forEach { s ->
                    if (!s.equals(title, ignoreCase = true)) {
                        segments.add(VoiceSegment(s, AppLanguage.ENGLISH, style, title, article.id))
                    }
                }
                if (enWhy.length > 25 && !enWhy.contains("Enable Firebase", ignoreCase = true)) {
                    segments.add(VoiceSegment("Why it matters: $enWhy", AppLanguage.ENGLISH, style, title, article.id))
                }
                segments.add(
                    VoiceSegment(
                        "Source: ${article.publisher}. Open the original article link for the complete report.",
                        AppLanguage.ENGLISH,
                        style,
                        title,
                        article.id,
                    )
                )
            }

            fun addHindiSegments(includeIntro: Boolean) {
                if (includeIntro) {
                    val intro = when (style) {
                        AnchorVoiceStyle.BREAKING ->
                            "भारत टुडे से ब्रेकिंग न्यूज़। मैं सिया हूँ, आपकी ए.आई. वर्चुअल न्यूज़ एंकर।"
                        AnchorVoiceStyle.SPORTS ->
                            "भारत टुडे खेल डेस्क में आपका स्वागत है, मैं हूँ सिया।"
                        AnchorVoiceStyle.BUSINESS ->
                            "भारत टुडे व्यापार और अर्थव्यवस्था समाचार, सिया के साथ।"
                        AnchorVoiceStyle.EDUCATION ->
                            "भारत टुडे शिक्षा समाचार सार। आइए मुख्य बिंदु सुनते हैं।"
                        else ->
                            "नमस्ते, मैं सिया हूँ, भारत टुडे की ए.आई. वर्चुअल न्यूज़ एंकर। प्रस्तुत है समाचार सारांश।"
                    }
                    segments.add(VoiceSegment(intro, AppLanguage.HINDI, style, title, article.id))
                }
                segments.add(VoiceSegment(title, AppLanguage.HINDI, style, title, article.id))
                splitSentences(hiSummary).forEach { s ->
                    if (s != title) {
                        segments.add(VoiceSegment(s, AppLanguage.HINDI, style, title, article.id))
                    }
                }
                if (hiWhy.length > 25 && !hiWhy.contains("Firebase", ignoreCase = true)) {
                    segments.add(VoiceSegment("यह खबर क्यों महत्वपूर्ण है: $hiWhy", AppLanguage.HINDI, style, title, article.id))
                }
                segments.add(
                    VoiceSegment(
                        "स्रोत: ${article.publisher}। पूरा लेख पढ़ने के लिए मूल लिंक खोलें।",
                        AppLanguage.HINDI,
                        style,
                        title,
                        article.id,
                    )
                )
            }

            when (languageMode) {
                AnchorVoiceLanguage.BILINGUAL -> {
                    addHindiSegments(includeIntro = true)
                    segments.add(
                        VoiceSegment(
                            "Now, here is the summary in English.",
                            AppLanguage.ENGLISH,
                            style,
                            title,
                            article.id,
                        )
                    )
                    addEnglishSegments(includeIntro = false)
                }
                else -> {
                    if (resolvedSingleLang == AppLanguage.HINDI) {
                        addHindiSegments(includeIntro = true)
                    } else {
                        addEnglishSegments(includeIntro = true)
                    }
                }
            }
            return segments
        }

        /**
         * Builds the full Daily News Bulletin script for SIYA using ONLY real verified RSS articles.
         */
        fun buildDailyBulletinScript(
            sections: List<DailyBriefSection>,
            languageMode: AnchorVoiceLanguage,
            fallbackUiLanguage: AppLanguage,
        ): List<VoiceSegment> {
            val populated = sections.filter { it.articles.isNotEmpty() }
            if (populated.isEmpty()) return emptyList()

            val primaryLang = when (languageMode) {
                AnchorVoiceLanguage.HINDI -> AppLanguage.HINDI
                AnchorVoiceLanguage.ENGLISH -> AppLanguage.ENGLISH
                AnchorVoiceLanguage.BILINGUAL -> AppLanguage.HINDI
                AnchorVoiceLanguage.AUTO -> fallbackUiLanguage
            }

            val segments = mutableListOf<VoiceSegment>()
            val bulletinTitle = if (primaryLang == AppLanguage.HINDI) {
                "भारत टुडे दैनिक समाचार बुलेटिन"
            } else {
                "Bharat Today Daily News Bulletin"
            }

            val greeting = if (primaryLang == AppLanguage.HINDI) {
                "नमस्ते! भारत टुडे के दैनिक समाचार बुलेटिन में आपका स्वागत है। मैं सिया हूँ, आपकी ए.आई. वर्चुअल न्यूज़ एंकर। प्रस्तुत हैं आज की प्रमुख सत्यापित सुर्खियाँ।"
            } else {
                "Namaste and welcome to the Bharat Today Daily News Bulletin. I am Siya, your A.I. virtual news presenter. Here are today's verified top headlines."
            }
            segments.add(VoiceSegment(greeting, primaryLang, AnchorVoiceStyle.BULLETIN, bulletinTitle))

            if (languageMode == AnchorVoiceLanguage.BILINGUAL) {
                segments.add(
                    VoiceSegment(
                        "Welcome to our bilingual bulletin in Hindi and English.",
                        AppLanguage.ENGLISH,
                        AnchorVoiceStyle.BULLETIN,
                        bulletinTitle,
                    )
                )
            }

            for (section in populated) {
                val sectionStyle = when (section.id) {
                    "sports_top5" -> AnchorVoiceStyle.SPORTS
                    "education_top5" -> AnchorVoiceStyle.EDUCATION
                    "govt_announcements" -> AnchorVoiceStyle.BREAKING
                    else -> AnchorVoiceStyle.BULLETIN
                }
                val secHeader = if (primaryLang == AppLanguage.HINDI) {
                    "अब ${section.titleHi}।"
                } else {
                    "Now, ${section.titleEn}."
                }
                segments.add(VoiceSegment(secHeader, primaryLang, sectionStyle, section.title(primaryLang)))

                section.articles.take(3).forEachIndexed { idx, article ->
                    val segLang = when (languageMode) {
                        AnchorVoiceLanguage.AUTO -> detectLanguage(article.title)
                        AnchorVoiceLanguage.BILINGUAL -> detectLanguage(article.title)
                        AnchorVoiceLanguage.HINDI -> AppLanguage.HINDI
                        AnchorVoiceLanguage.ENGLISH -> AppLanguage.ENGLISH
                    }
                    val line = if (segLang == AppLanguage.HINDI) {
                        "खबर ${idx + 1}: ${article.title}। स्रोत: ${article.publisher}।"
                    } else {
                        "Headline ${idx + 1}: ${article.title}. Reported by ${article.publisher}."
                    }
                    segments.add(VoiceSegment(line, segLang, sectionStyle, article.title, article.id))
                }
            }

            val signOff = if (primaryLang == AppLanguage.HINDI) {
                "यह था आज का भारत टुडे दैनिक बुलेटिन। किसी भी खबर का पूरा विवरण पढ़ने के लिए उस पर टैप करें। धन्यवाद, और जुड़े रहिए भारत टुडे के साथ।"
            } else {
                "That concludes today's Bharat Today Daily News Bulletin. Tap any story to read its summary and original source link. Thank you for listening, I am Siya."
            }
            segments.add(VoiceSegment(signOff, primaryLang, AnchorVoiceStyle.BULLETIN, bulletinTitle))
            return segments
        }
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private val _state = MutableStateFlow(VoiceState())
    val state: StateFlow<VoiceState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var hindiFemaleVoice: Voice? = null
    private var englishFemaleVoice: Voice? = null
    private var activeQueue: List<VoiceSegment> = emptyList()
    private var currentIndex: Int = 0
    private var activeUtteranceId: String? = null
    private var isTransitioning: Boolean = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            val ok = status == TextToSpeech.SUCCESS
            if (ok) {
                selectBestFemaleVoices()
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        if (utteranceId != activeUtteranceId) return
                        mainHandler.post {
                            _state.value = _state.value.copy(
                                isSpeaking = true,
                                isPaused = false,
                                statusMessage = null,
                            )
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        if (utteranceId != activeUtteranceId || isTransitioning) return
                        val pauseMs = activeQueue.getOrNull(currentIndex)?.style?.pauseMs ?: 200L
                        mainHandler.postDelayed({
                            if (utteranceId != activeUtteranceId) return@postDelayed
                            val nextIdx = currentIndex + 1
                            if (nextIdx < activeQueue.size) {
                                currentIndex = nextIdx
                                speakCurrentSegment()
                            } else {
                                _state.value = _state.value.copy(
                                    isSpeaking = false,
                                    isPaused = false,
                                    currentSegmentIndex = activeQueue.size,
                                    currentSegmentText = "",
                                )
                            }
                        }, pauseMs)
                    }

                    @Deprecated("Deprecated in Android API")
                    override fun onError(utteranceId: String?) {
                        if (utteranceId != activeUtteranceId) return
                        mainHandler.post {
                            _state.value = _state.value.copy(
                                isSpeaking = false,
                                isPaused = false,
                                statusMessage = "Voice playback error. Check device TTS voice settings."
                            )
                        }
                    }
                })
            }
            _state.value = _state.value.copy(isReady = ok)
        }
    }

    private fun selectBestFemaleVoices() {
        val voices = runCatching { tts?.voices?.toList().orEmpty() }.getOrDefault(emptyList())
        hindiFemaleVoice = pickBestVoice(voices, targetLang = "hi", preferredCountry = "IN")
        englishFemaleVoice = pickBestVoice(voices, targetLang = "en", preferredCountry = "IN")
            ?: pickBestVoice(voices, targetLang = "en", preferredCountry = "GB")
            ?: pickBestVoice(voices, targetLang = "en", preferredCountry = "US")

        _state.value = _state.value.copy(
            selectedHindiVoiceLabel = formatVoiceLabel(hindiFemaleVoice, "hi-IN Female (Default)"),
            selectedEnglishVoiceLabel = formatVoiceLabel(englishFemaleVoice, "en-IN Female (Default)"),
        )
    }

    private fun pickBestVoice(
        voices: List<Voice>,
        targetLang: String,
        preferredCountry: String,
    ): Voice? {
        val candidates = voices.filter {
            it.locale.language.equals(targetLang, ignoreCase = true)
        }
        if (candidates.isEmpty()) return null

        return candidates.maxByOrNull { voice ->
            var score = 0
            val nameLow = voice.name.lowercase(Locale.ROOT)
            if (voice.locale.country.equals(preferredCountry, ignoreCase = true)) score += 60
            score += when (voice.quality) {
                Voice.QUALITY_VERY_HIGH -> 45
                Voice.QUALITY_HIGH -> 35
                Voice.QUALITY_NORMAL -> 20
                else -> 5
            }
            if (!voice.isNetworkConnectionRequired) score += 12 // reliable offline neural
            if (nameLow.contains("network") && voice.quality >= Voice.QUALITY_HIGH) score += 6
            if (FEMALE_HINTS.any { it in nameLow }) score += 50
            if (MALE_HINTS.any { it in nameLow }) score -= 60
            if (voice.features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) score -= 120
            score
        }
    }

    private fun formatVoiceLabel(voice: Voice?, fallback: String): String {
        if (voice == null) return fallback
        val quality = when {
            voice.quality >= Voice.QUALITY_VERY_HIGH -> "HD Neural"
            voice.quality >= Voice.QUALITY_HIGH -> "High Quality"
            else -> "Standard"
        }
        val tag = "${voice.locale.language}-${voice.locale.country.ifBlank { "IN" }}"
        return "$tag • $quality"
    }

    fun playSegments(
        sessionId: String,
        segments: List<VoiceSegment>,
        languageMode: AnchorVoiceLanguage,
        style: AnchorVoiceStyle,
        isBulletin: Boolean = false,
        articleId: String? = null,
    ) {
        if (segments.isEmpty()) {
            _state.value = _state.value.copy(statusMessage = "No verified news summary available to read.")
            return
        }
        if (!_state.value.isReady) {
            _state.value = _state.value.copy(statusMessage = "Siya voice engine is initializing…")
            return
        }
        mainHandler.removeCallbacksAndMessages(null)
        activeQueue = segments
        currentIndex = 0
        _state.value = _state.value.copy(
            sessionId = sessionId,
            activeArticleId = articleId,
            isBulletin = isBulletin,
            languageMode = languageMode,
            voiceStyle = style,
            totalSegments = segments.size,
            currentSegmentIndex = 0,
            activeTitle = segments.first().titleLabel,
            currentSegmentText = segments.first().text,
            isSpeaking = true,
            isPaused = false,
            statusMessage = null,
        )
        speakCurrentSegment()
    }

    fun pause() {
        if (!_state.value.isSpeaking) return
        isTransitioning = true
        activeUtteranceId = null
        mainHandler.removeCallbacksAndMessages(null)
        tts?.stop()
        isTransitioning = false
        _state.value = _state.value.copy(
            isSpeaking = false,
            isPaused = true,
        )
    }

    fun resume() {
        if (activeQueue.isEmpty()) return
        if (currentIndex >= activeQueue.size) currentIndex = 0
        _state.value = _state.value.copy(
            isSpeaking = true,
            isPaused = false,
            statusMessage = null,
        )
        speakCurrentSegment()
    }

    fun replay() {
        if (activeQueue.isEmpty()) return
        mainHandler.removeCallbacksAndMessages(null)
        currentIndex = 0
        _state.value = _state.value.copy(
            currentSegmentIndex = 0,
            isSpeaking = true,
            isPaused = false,
            statusMessage = null,
        )
        speakCurrentSegment()
    }

    fun stop() {
        isTransitioning = true
        activeUtteranceId = null
        mainHandler.removeCallbacksAndMessages(null)
        tts?.stop()
        isTransitioning = false
        activeQueue = emptyList()
        currentIndex = 0
        _state.value = _state.value.copy(
            isSpeaking = false,
            isPaused = false,
            isBulletin = false,
            sessionId = null,
            activeArticleId = null,
            activeTitle = "",
            currentSegmentText = "",
            currentSegmentIndex = 0,
            totalSegments = 0,
        )
    }

    fun setLanguageMode(mode: AnchorVoiceLanguage) {
        _state.value = _state.value.copy(languageMode = mode)
    }

    fun setVoiceStyle(style: AnchorVoiceStyle) {
        _state.value = _state.value.copy(voiceStyle = style)
        if (activeQueue.isNotEmpty()) {
            activeQueue = activeQueue.map { it.copy(style = style) }
            if (_state.value.isSpeaking) {
                speakCurrentSegment()
            }
        }
    }

    fun setSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.70f, 1.60f)
        _state.value = _state.value.copy(speed = clamped)
        if (_state.value.isSpeaking && activeQueue.isNotEmpty()) {
            speakCurrentSegment()
        }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0.0f, 1.0f)
        _state.value = _state.value.copy(volume = clamped)
        if (_state.value.isSpeaking && activeQueue.isNotEmpty()) {
            speakCurrentSegment()
        }
    }

    private fun speakCurrentSegment() {
        val engine = tts ?: return
        val segment = activeQueue.getOrNull(currentIndex) ?: return

        isTransitioning = true
        val targetVoice = if (segment.language == AppLanguage.HINDI) hindiFemaleVoice else englishFemaleVoice
        var missingVoiceNote: String? = null

        if (targetVoice != null) {
            engine.voice = targetVoice
        } else {
            val locale = if (segment.language == AppLanguage.HINDI) Locale("hi", "IN") else Locale("en", "IN")
            val result = engine.setLanguage(locale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                if (segment.language == AppLanguage.ENGLISH) {
                    engine.setLanguage(Locale.US)
                } else {
                    missingVoiceNote = "Install Hindi (India) voice in Android TTS settings for best pronunciation."
                }
            }
        }

        val effectiveRate = (_state.value.speed * segment.style.rateMultiplier).coerceIn(0.65f, 1.80f)
        engine.setSpeechRate(effectiveRate)
        engine.setPitch(segment.style.pitch)

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, _state.value.volume)
        }
        val uid = UUID.randomUUID().toString()
        activeUtteranceId = uid
        _state.value = _state.value.copy(
            currentSegmentIndex = currentIndex,
            activeTitle = segment.titleLabel,
            activeArticleId = segment.articleId ?: _state.value.activeArticleId,
            currentSegmentText = segment.text,
            detectedOrActiveLanguage = segment.language,
            isSpeaking = true,
            isPaused = false,
            statusMessage = missingVoiceNote,
        )
        engine.speak(segment.text, TextToSpeech.QUEUE_FLUSH, params, uid)
        isTransitioning = false
    }

    fun shutdown() {
        mainHandler.removeCallbacksAndMessages(null)
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
