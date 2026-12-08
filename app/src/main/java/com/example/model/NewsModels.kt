package com.example.model

enum class AppLanguage(val code: String, val labelEn: String, val labelNative: String) {
    ENGLISH("en", "English", "EN"),
    HINDI("hi", "Hindi", "हिंदी"),
}

enum class ThemeMode(val labelEn: String, val labelHi: String) {
    SYSTEM("System", "सिस्टम"),
    LIGHT("Light", "लाइट"),
    DARK("Dark", "डार्क"),
}

enum class NewsRegion {
    BREAKING, INDIA, WORLD, BIHAR, SPECIAL
}

enum class NewsCategory(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val region: NewsRegion,
) {
    BREAKING("breaking", "Breaking News", "ब्रेकिंग न्यूज़", NewsRegion.BREAKING),
    INDIA("india", "India News", "भारत समाचार", NewsRegion.INDIA),
    WORLD("world", "World News", "विश्व समाचार", NewsRegion.WORLD),
    POLITICS("politics", "Politics", "राजनीति", NewsRegion.INDIA),
    GOVERNMENT("government", "Government & Parliament", "सरकार और संसद", NewsRegion.INDIA),
    BIHAR("bihar", "Bihar News", "बिहार समाचार", NewsRegion.BIHAR),
    STATES("states", "State News", "राज्य समाचार", NewsRegion.INDIA),
    EDUCATION("education", "Education", "शिक्षा", NewsRegion.SPECIAL),
    SCI_TECH("sci_tech", "Science & Technology", "विज्ञान और तकनीक", NewsRegion.SPECIAL),
    BUSINESS("business", "Business & Economy", "व्यापार और अर्थव्यवस्था", NewsRegion.SPECIAL),
    SPORTS("sports", "Sports", "खेल", NewsRegion.SPECIAL),
    CRICKET("cricket", "Cricket", "क्रिकेट", NewsRegion.SPECIAL),
    ENTERTAINMENT("entertainment", "Entertainment", "मनोरंजन", NewsRegion.SPECIAL),
    HEALTH("health", "Health", "स्वास्थ्य", NewsRegion.SPECIAL),
    ENVIRONMENT("environment", "Environment", "पर्यावरण", NewsRegion.SPECIAL),
    INTERNATIONAL_RELATIONS("intl_relations", "International Relations", "अंतर्राष्ट्रीय संबंध", NewsRegion.WORLD),
    DEFENCE("defence", "Defence", "रक्षा", NewsRegion.INDIA),
    EMPLOYMENT("employment", "Employment & Govt Jobs", "रोज़गार और सरकारी नौकरी", NewsRegion.INDIA),
    CURRENT_AFFAIRS("current_affairs", "Current Affairs", "करंट अफेयर्स", NewsRegion.SPECIAL),
    WEATHER("weather", "Weather & Disasters", "मौसम और आपदाएँ", NewsRegion.SPECIAL);

    fun title(language: AppLanguage): String =
        if (language == AppLanguage.HINDI) nameHi else nameEn

    companion object {
        fun fromId(id: String): NewsCategory =
            entries.firstOrNull { it.id == id } ?: INDIA
    }
}

data class BiharDistrict(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val keywords: List<String>,
) {
    fun title(language: AppLanguage): String =
        if (language == AppLanguage.HINDI) nameHi else nameEn
}

val BIHAR_DISTRICTS: List<BiharDistrict> = listOf(
    BiharDistrict("all", "All Bihar", "संपूर्ण बिहार", listOf("bihar", "बिहार")),
    BiharDistrict("patna", "Patna", "पटना", listOf("patna", "पटना", "patliputra")),
    BiharDistrict("gaya", "Gaya", "गया", listOf("gaya", "गया", "bodh gaya", "बोधगया")),
    BiharDistrict("muzaffarpur", "Muzaffarpur", "मुजफ्फरपुर", listOf("muzaffarpur", "मुजफ्फरपुर")),
    BiharDistrict("darbhanga", "Darbhanga", "दरभंगा", listOf("darbhanga", "दरभंगा", "mithila")),
    BiharDistrict("bhagalpur", "Bhagalpur", "भागलपुर", listOf("bhagalpur", "भागलपुर")),
    BiharDistrict("nalanda", "Nalanda", "नालंदा", listOf("nalanda", "नालंदा", "rajgir", "biharsharif")),
    BiharDistrict("siwan", "Siwan", "सीवान", listOf("siwan", "सीवान")),
    BiharDistrict("chapra", "Chapra", "छपरा", listOf("chapra", "chhapra", "saran", "छपरा", "सारण")),
    BiharDistrict("other", "Other Districts", "अन्य जिले", listOf("purnia", "begusarai", "samastipur", "arrah", "katihar", "munger", "saharsa", "vaishali", "motihari", "bettiah", "rohtas", "sasaram", "buxar", "nawada", "jamui", "supaul", "madhubani", "sitamarhi", "पूर्णिया", "बेगूसराय", "समस्तीपुर", "आरा", "मुंगेर", "मधुबनी")),
)

enum class CredibilityStatus(
    val labelEn: String,
    val labelHi: String,
    val noteEn: String,
    val noteHi: String,
) {
    MULTI_SOURCE_CONFIRMED(
        "Corroborated",
        "बहु-स्रोत पुष्ट",
        "Similar reporting appears across multiple independent RSS publishers in your feed. Still verify original articles.",
        "आपके फ़ीड में एक से अधिक स्वतंत्र प्रकाशकों ने समान समाचार प्रकाशित किया है। मूल लेख अवश्य जांचें।"
    ),
    REPORTED_SINGLE_SOURCE(
        "Reported (1 Source)",
        "प्रकाशित (1 स्रोत)",
        "Reported by an active RSS publisher. Independent corroboration is not yet found in the local feed.",
        "एक सक्रिय प्रकाशक द्वारा रिपोर्ट किया गया। स्थानीय फ़ीड में अभी अन्य स्रोतों से पुष्टि नहीं मिली है।"
    ),
    OPINION_ANALYSIS(
        "Opinion / Editorial",
        "विचार / संपादकीय",
        "Contains editorial, opinion, or analysis indicators. Distinguish viewpoints from verified factual reporting.",
        "इसमें संपादकीय, विचार या विश्लेषण के संकेत हैं। इसे तथ्यात्मक रिपोर्टिंग से अलग समझें।"
    ),
    DISPUTED_CLAIM(
        "Disputed / Allegation",
        "विवादित / आरोप",
        "Headline references a claim, allegation, or contested statement. Check supporting evidence in the source link.",
        "शीर्षक में किसी दावे, आरोप या विवादित बयान का उल्लेख है। मूल लिंक में साक्ष्य जांचें।"
    ),
    DEVELOPING_UNVERIFIED(
        "Developing",
        "अद्यतन हो रहा",
        "Recently published or developing report. Details may evolve as official confirmations arrive.",
        "हाल ही में प्रकाशित या विकसित हो रही खबर। आधिकारिक पुष्टि के साथ विवरण बदल सकते हैं।"
    );

    fun label(language: AppLanguage): String =
        if (language == AppLanguage.HINDI) labelHi else labelEn

    fun note(language: AppLanguage): String =
        if (language == AppLanguage.HINDI) noteHi else noteEn

    companion object {
        fun fromName(name: String): CredibilityStatus =
            entries.firstOrNull { it.name == name } ?: REPORTED_SINGLE_SOURCE
    }
}

data class NewsArticle(
    val id: String,
    val title: String,
    val description: String,
    val link: String,
    val publisher: String,
    val categoryId: String,
    val languageCode: String,
    val imageUrl: String?,
    val publishedAtMillis: Long,
    val fetchedAtMillis: Long,
    val districtId: String?,
    val locationLabel: String?,
    val isBreaking: Boolean,
    val isOpinion: Boolean,
    val isSensationalHeadline: Boolean,
    val credibilityStatus: CredibilityStatus,
    val corroboratingSourceCount: Int,
    val isBookmarked: Boolean,
    val lastReadAtMillis: Long?,
) {
    val category: NewsCategory get() = NewsCategory.fromId(categoryId)
}

data class AiArticleSummary(
    val articleId: String,
    val mainHeadlineEn: String,
    val mainHeadlineHi: String,
    val summaryEn: String,
    val summaryHi: String,
    val importantFactsEn: List<String>,
    val importantFactsHi: List<String>,
    val eventLocation: String,
    val publicationDate: String,
    val backgroundEn: String,
    val backgroundHi: String,
    val whyItMattersEn: String,
    val whyItMattersHi: String,
    val reportingDistinctionEn: String,
    val reportingDistinctionHi: String,
    val isPlaceholder: Boolean = true,
)

data class CredibilityAssessment(
    val status: CredibilityStatus,
    val isOpinion: Boolean,
    val headlineFlagEn: String?,
    val headlineFlagHi: String?,
    val comparisonSummaryEn: String,
    val comparisonSummaryHi: String,
    val independentPublishers: List<String>,
    val disclaimerEn: String,
    val disclaimerHi: String,
    val isPlaceholder: Boolean = true,
)

data class ArticleReference(
    val articleId: String,
    val title: String,
    val publisher: String,
    val link: String,
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val references: List<ArticleReference> = emptyList(),
    val isPlaceholder: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis(),
)

data class DailyBriefSection(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val targetCount: Int,
    val articles: List<NewsArticle>,
) {
    fun title(language: AppLanguage): String =
        if (language == AppLanguage.HINDI) titleHi else titleEn
}

enum class DateFilter(val labelEn: String, val labelHi: String) {
    ALL("Any time", "सभी समय"),
    TODAY("Today", "आज"),
    LAST_7_DAYS("7 Days", "7 दिन"),
    LAST_30_DAYS("30 Days", "30 दिन"),
}

enum class SortOption(val labelEn: String, val labelHi: String) {
    LATEST("Latest", "नवीनतम"),
    RELEVANT("Relevant", "प्रासंगिक"),
    IMPORTANT("Important", "महत्वपूर्ण"),
}

data class SearchFilters(
    val query: String = "",
    val categoryId: String? = null,
    val publisher: String? = null,
    val locationQuery: String = "",
    val dateFilter: DateFilter = DateFilter.ALL,
    val sortBy: SortOption = SortOption.LATEST,
)

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fontScale: Float = 1.0f,
    val syncIntervalMinutes: Int = 15,
    val notificationsEnabled: Boolean = true,
    val breakingAlertsOnly: Boolean = true,
    val preferredCategoryIds: Set<String> = setOf(
        NewsCategory.INDIA.id,
        NewsCategory.WORLD.id,
        NewsCategory.BIHAR.id,
        NewsCategory.SCI_TECH.id,
        NewsCategory.EDUCATION.id,
    ),
    val displayName: String = "Guest Reader",
    val isGuest: Boolean = true,
    val lastSyncMillis: Long = 0L,
)

data class RssSource(
    val id: Long = 0,
    val name: String,
    val feedUrl: String,
    val categoryId: String,
    val languageCode: String,
    val regionTag: String,
    val isEnabled: Boolean = true,
    val lastSuccessMillis: Long? = null,
    val lastError: String? = null,
    val lastArticleCount: Int = 0,
)

data class SyncLog(
    val id: Long = 0,
    val sourceName: String,
    val feedUrl: String,
    val timestampMillis: Long,
    val succeeded: Boolean,
    val articlesAdded: Int,
    val duplicatesSkipped: Int,
    val errorMessage: String? = null,
)

data class AdminAnalytics(
    val totalArticles: Int = 0,
    val bookmarkedArticles: Int = 0,
    val breakingArticles: Int = 0,
    val totalSources: Int = 0,
    val activeSources: Int = 0,
    val failedSources: Int = 0,
    val totalDuplicatesRemoved: Int = 0,
    val categoryCounts: Map<String, Int> = emptyMap(),
)
