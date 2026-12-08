package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.BharatTodayDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.NewsRepository
import com.example.data.repository.SyncSummary
import com.example.model.AdminAnalytics
import com.example.model.AiArticleSummary
import com.example.model.AppLanguage
import com.example.model.ChatMessage
import com.example.model.CredibilityAssessment
import com.example.model.DailyBriefSection
import com.example.model.DateFilter
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.model.RssSource
import com.example.model.SearchFilters
import com.example.model.SortOption
import com.example.model.SyncLog
import com.example.model.ThemeMode
import com.example.model.UserPreferences
import com.example.util.AnchorVoiceLanguage
import com.example.util.AnchorVoiceStyle
import com.example.util.BreakingNewsNotifier
import com.example.util.VoiceReaderManager
import com.example.util.VoiceState
import com.example.util.bi
import com.example.util.extractKeywords
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

private const val TAG = "BharatTodayVM"

data class SyncUiState(
    val isSyncing: Boolean = false,
    val lastSummary: SyncSummary? = null,
    val bannerMessage: String? = null,
)

class BharatTodayViewModel @JvmOverloads constructor(
    application: Application,
    private val aiRepository: AiRepository = PlaceholderAiRepository(),
) : AndroidViewModel(application) {

    private val database = BharatTodayDatabase.getInstance(application)
    private val newsRepository = NewsRepository(database.newsDao())
    private val prefsRepository = UserPreferencesRepository(application)
    private val voiceReader = VoiceReaderManager(application)

    val isLiveAiEnabled: Boolean get() = aiRepository.isLiveAiEnabled

    val preferences: StateFlow<UserPreferences> = prefsRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val allArticles: StateFlow<List<NewsArticle>> = newsRepository.allArticles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedArticles: StateFlow<List<NewsArticle>> = newsRepository.bookmarkedArticles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readingHistory: StateFlow<List<NewsArticle>> = newsRepository.readingHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSources: StateFlow<List<RssSource>> = newsRepository.allSources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val syncLogs: StateFlow<List<SyncLog>> = newsRepository.recentSyncLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val voiceState: StateFlow<VoiceState> = voiceReader.state

    private val _syncState = MutableStateFlow(SyncUiState())
    val syncState: StateFlow<SyncUiState> = _syncState.asStateFlow()

    private val _selectedHomeCategory = MutableStateFlow<String?>(null)
    val selectedHomeCategory: StateFlow<String?> = _selectedHomeCategory.asStateFlow()

    private val _selectedBiharDistrict = MutableStateFlow("all")
    val selectedBiharDistrict: StateFlow<String> = _selectedBiharDistrict.asStateFlow()

    private val _searchFilters = MutableStateFlow(SearchFilters())
    val searchFilters: StateFlow<SearchFilters> = _searchFilters.asStateFlow()

    val searchResults: StateFlow<List<NewsArticle>> = combine(allArticles, _searchFilters) { articles, filters ->
        applySearchFilters(articles, filters)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availablePublishers: StateFlow<List<String>> = combine(allArticles) { arr ->
        arr[0].map { it.publisher }.distinct().sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyBriefSections: StateFlow<List<DailyBriefSection>> = combine(allArticles) { arr ->
        buildDailyBrief(arr[0])
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminAnalytics: StateFlow<AdminAnalytics> = combine(
        allArticles,
        allSources,
        newsRepository.totalDuplicatesSkipped,
    ) { articles, sources, dupes ->
        AdminAnalytics(
            totalArticles = articles.size,
            bookmarkedArticles = articles.count { it.isBookmarked },
            breakingArticles = articles.count { it.isBreaking },
            totalSources = sources.size,
            activeSources = sources.count { it.isEnabled },
            failedSources = sources.count { it.lastError != null },
            totalDuplicatesRemoved = dupes,
            categoryCounts = articles.groupingBy { it.categoryId }.eachCount(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminAnalytics())

    // Reader AI summary & credibility cache
    private val _summaryCache = MutableStateFlow<Map<String, AiArticleSummary>>(emptyMap())
    val summaryCache: StateFlow<Map<String, AiArticleSummary>> = _summaryCache.asStateFlow()

    private val _loadingSummaryIds = MutableStateFlow<Set<String>>(emptySet())
    val loadingSummaryIds: StateFlow<Set<String>> = _loadingSummaryIds.asStateFlow()

    private val _credibilityCache = MutableStateFlow<Map<String, CredibilityAssessment>>(emptyMap())
    val credibilityCache: StateFlow<Map<String, CredibilityAssessment>> = _credibilityCache.asStateFlow()

    // AI News Assistant chat state
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _pendingNotificationArticleId = MutableStateFlow<String?>(null)
    val pendingNotificationArticleId: StateFlow<String?> = _pendingNotificationArticleId.asStateFlow()

    init {
        BreakingNewsNotifier.ensureChannel(application)
        viewModelScope.launch {
            newsRepository.ensureDefaultSourcesSeeded()
            // Perform initial live RSS fetch on startup
            refreshNews(notifyBreaking = false)
            // Start configurable background polling loop while app is active
            while (isActive) {
                val intervalMin = prefsRepository.preferencesFlow.first().syncIntervalMinutes.coerceIn(10, 120)
                delay(TimeUnit.MINUTES.toMillis(intervalMin.toLong()))
                refreshNews(notifyBreaking = true)
            }
        }
    }

    fun setPendingNotificationArticle(articleId: String?) {
        _pendingNotificationArticleId.value = articleId
    }

    fun refreshNews(categoryFilter: String? = null, notifyBreaking: Boolean = false) {
        if (_syncState.value.isSyncing) return
        viewModelScope.launch {
            _syncState.value = _syncState.value.copy(isSyncing = true, bannerMessage = null)
            try {
                val summary = newsRepository.syncAllEnabledSources(categoryFilter)
                prefsRepository.recordLastSync(System.currentTimeMillis())
                val lang = preferences.value.language
                val msg = if (summary.sourcesSucceeded == 0 && summary.sourcesAttempted > 0) {
                    bi(
                        lang,
                        "Could not reach RSS feeds. Check internet connection and retry.",
                        "RSS फ़ीड से संपर्क नहीं हो सका। इंटरनेट कनेक्शन जांचें और पुनः प्रयास करें।"
                    )
                } else {
                    bi(
                        lang,
                        "Updated: ${summary.newArticlesAdded} new • ${summary.duplicatesSkipped} duplicates skipped (${summary.sourcesSucceeded}/${summary.sourcesAttempted} feeds)",
                        "अपडेट: ${summary.newArticlesAdded} नई खबरें • ${summary.duplicatesSkipped} डुप्लीकेट हटाए गए (${summary.sourcesSucceeded}/${summary.sourcesAttempted} स्रोत)"
                    )
                }
                _syncState.value = SyncUiState(
                    isSyncing = false,
                    lastSummary = summary,
                    bannerMessage = msg,
                )
                if (notifyBreaking && preferences.value.notificationsEnabled && summary.newestBreakingArticle != null) {
                    BreakingNewsNotifier.postBreakingNotification(
                        getApplication(),
                        summary.newestBreakingArticle,
                        lang,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "RSS sync failed", e)
                _syncState.value = _syncState.value.copy(
                    isSyncing = false,
                    bannerMessage = e.localizedMessage ?: "Sync error"
                )
            }
        }
    }

    fun clearSyncBanner() {
        _syncState.value = _syncState.value.copy(bannerMessage = null)
    }

    fun selectHomeCategory(categoryId: String?) {
        _selectedHomeCategory.value = categoryId
    }

    fun selectBiharDistrict(districtId: String) {
        _selectedBiharDistrict.value = districtId
    }

    fun updateSearchFilters(transform: (SearchFilters) -> SearchFilters) {
        _searchFilters.value = transform(_searchFilters.value)
    }

    fun resetSearchFilters() {
        _searchFilters.value = SearchFilters()
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepository.setLanguage(language) }
    }

    fun toggleLanguage() {
        val next = if (preferences.value.language == AppLanguage.ENGLISH) {
            AppLanguage.HINDI
        } else {
            AppLanguage.ENGLISH
        }
        setLanguage(next)
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepository.setThemeMode(mode) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { prefsRepository.setFontScale(scale) }
    }

    fun adjustFontScale(delta: Float) {
        setFontScale((preferences.value.fontScale + delta).coerceIn(0.85f, 1.35f))
    }

    fun setSyncIntervalMinutes(minutes: Int) {
        viewModelScope.launch { prefsRepository.setSyncIntervalMinutes(minutes) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setNotificationsEnabled(enabled) }
    }

    fun setBreakingAlertsOnly(onlyBreaking: Boolean) {
        viewModelScope.launch { prefsRepository.setBreakingAlertsOnly(onlyBreaking) }
    }

    fun togglePreferredCategory(categoryId: String) {
        viewModelScope.launch { prefsRepository.togglePreferredCategory(categoryId) }
    }

    fun updateProfile(name: String, isGuest: Boolean) {
        viewModelScope.launch { prefsRepository.updateProfile(name, isGuest) }
    }

    fun toggleBookmark(article: NewsArticle) {
        viewModelScope.launch {
            newsRepository.toggleBookmark(article.id, article.isBookmarked)
        }
    }

    fun onArticleOpened(article: NewsArticle) {
        viewModelScope.launch {
            newsRepository.markAsRead(article.id)
        }
        loadArticleAiDetails(article)
    }

    fun loadArticleAiDetails(article: NewsArticle) {
        if (article.id !in _summaryCache.value && article.id !in _loadingSummaryIds.value) {
            viewModelScope.launch {
                _loadingSummaryIds.value = _loadingSummaryIds.value + article.id
                try {
                    val summary = aiRepository.summarizeArticle(article)
                    _summaryCache.value = _summaryCache.value + (article.id to summary)
                    val credibility = aiRepository.assessCredibility(article, allArticles.value)
                    _credibilityCache.value = _credibilityCache.value + (article.id to credibility)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Summary generation failed", e)
                } finally {
                    _loadingSummaryIds.value = _loadingSummaryIds.value - article.id
                }
            }
        }
    }

    fun getRelatedArticles(article: NewsArticle, limit: Int = 5): List<NewsArticle> {
        val kw = extractKeywords(article.title)
        return allArticles.value
            .asSequence()
            .filter { it.id != article.id }
            .map { candidate ->
                val overlap = if (kw.isNotEmpty()) extractKeywords(candidate.title).intersect(kw).size else 0
                val sameCat = if (candidate.categoryId == article.categoryId) 1 else 0
                val sameDistrict = if (article.districtId != null && candidate.districtId == article.districtId) 2 else 0
                candidate to (overlap * 3 + sameCat + sameDistrict)
            }
            .filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<NewsArticle, Int>> { it.second }.thenByDescending { it.first.publishedAtMillis })
            .take(limit)
            .map { it.first }
            .toList()
    }

    fun speakArticleWithSiya(
        article: NewsArticle,
        languageMode: AnchorVoiceLanguage = voiceState.value.languageMode,
        style: AnchorVoiceStyle = AnchorVoiceStyle.recommendedFor(article),
    ) {
        viewModelScope.launch {
            val summary = _summaryCache.value[article.id] ?: runCatching {
                aiRepository.summarizeArticle(article).also { s ->
                    _summaryCache.value = _summaryCache.value + (article.id to s)
                }
            }.getOrNull()

            val segments = VoiceReaderManager.buildArticleScript(
                article = article,
                summary = summary,
                languageMode = languageMode,
                style = style,
                fallbackUiLanguage = preferences.value.language,
            )
            voiceReader.playSegments(
                sessionId = article.id,
                segments = segments,
                languageMode = languageMode,
                style = style,
                isBulletin = false,
                articleId = article.id,
            )
        }
    }

    fun playDailyBulletinWithSiya(
        languageMode: AnchorVoiceLanguage = voiceState.value.languageMode,
    ) {
        val segments = VoiceReaderManager.buildDailyBulletinScript(
            sections = dailyBriefSections.value,
            languageMode = languageMode,
            fallbackUiLanguage = preferences.value.language,
        )
        voiceReader.playSegments(
            sessionId = VoiceReaderManager.SESSION_BULLETIN,
            segments = segments,
            languageMode = languageMode,
            style = AnchorVoiceStyle.BULLETIN,
            isBulletin = true,
            articleId = null,
        )
    }

    fun pauseSpeaking() = voiceReader.pause()

    fun resumeSpeaking() = voiceReader.resume()

    fun replaySpeaking() = voiceReader.replay()

    fun stopSpeaking() = voiceReader.stop()

    fun setVoiceLanguageMode(mode: AnchorVoiceLanguage) = voiceReader.setLanguageMode(mode)

    fun setVoiceStyle(style: AnchorVoiceStyle) = voiceReader.setVoiceStyle(style)

    fun setVoiceSpeed(speed: Float) = voiceReader.setSpeed(speed)

    fun setVoiceVolume(volume: Float) = voiceReader.setVolume(volume)

    fun sendChatQuestion(question: String, focusedArticle: NewsArticle? = null) {
        val trimmed = question.trim()
        if (trimmed.isBlank() || _isChatLoading.value) return

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = trimmed,
        )
        _chatMessages.value = _chatMessages.value + userMsg
        _isChatLoading.value = true

        viewModelScope.launch {
            try {
                val lang = preferences.value.language
                val retrieved = retrieveRelevantArticles(trimmed, allArticles.value)
                val (reply, refs) = aiRepository.askNewsAssistant(
                    question = trimmed,
                    language = lang,
                    retrievedArticles = retrieved,
                    focusedArticle = focusedArticle,
                )
                val botMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = reply,
                    references = refs,
                    isPlaceholder = !aiRepository.isLiveAiEnabled,
                )
                _chatMessages.value = _chatMessages.value + botMsg
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Assistant query failed", e)
                val errMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = e.localizedMessage ?: "Unable to answer right now.",
                    isPlaceholder = true,
                )
                _chatMessages.value = _chatMessages.value + errMsg
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    fun clearChat() {
        _chatMessages.value = emptyList()
    }

    // Admin actions
    fun addRssSource(
        name: String,
        url: String,
        categoryId: String,
        languageCode: String,
        regionTag: String,
        onResult: (Boolean, String) -> Unit,
    ) {
        viewModelScope.launch {
            val res = newsRepository.addSource(name, url, categoryId, languageCode, regionTag)
            res.fold(
                onSuccess = {
                    onResult(true, bi(preferences.value.language, "RSS source added.", "RSS स्रोत जोड़ा गया।"))
                },
                onFailure = { e ->
                    onResult(false, e.localizedMessage ?: "Invalid source URL")
                }
            )
        }
    }

    fun setSourceEnabled(id: Long, enabled: Boolean) {
        viewModelScope.launch { newsRepository.setSourceEnabled(id, enabled) }
    }

    fun deleteSource(id: Long) {
        viewModelScope.launch { newsRepository.deleteSource(id) }
    }

    fun cleanDuplicates(onDone: (Int) -> Unit) {
        viewModelScope.launch {
            val removed = newsRepository.removeDuplicateArticles()
            onDone(removed)
        }
    }

    fun sendTestBreakingNotification(): Boolean {
        val sample = allArticles.value.firstOrNull { it.isBreaking }
            ?: allArticles.value.firstOrNull()
            ?: return false
        return BreakingNewsNotifier.postBreakingNotification(
            getApplication(),
            sample,
            preferences.value.language,
        )
    }

    private fun retrieveRelevantArticles(question: String, corpus: List<NewsArticle>): List<NewsArticle> {
        if (corpus.isEmpty()) return emptyList()
        val qLower = question.lowercase(Locale.ROOT)
        val keywords = extractKeywords(question)

        // Check quick topical intents first
        val regionFiltered = when {
            "bihar" in qLower || "patna" in qLower || "बिहार" in qLower || "पटना" in qLower ->
                corpus.filter { it.categoryId == NewsCategory.BIHAR.id || it.districtId != null }
            "world" in qLower || "international" in qLower || "global" in qLower || "विश्व" in qLower || "दुनिया" in qLower ->
                corpus.filter { it.categoryId == NewsCategory.WORLD.id || it.categoryId == NewsCategory.INTERNATIONAL_RELATIONS.id }
            "india" in qLower || "भारत" in qLower || "देश" in qLower ->
                corpus.filter { it.categoryId == NewsCategory.INDIA.id || it.categoryId == NewsCategory.POLITICS.id || it.categoryId == NewsCategory.GOVERNMENT.id }
            "cricket" in qLower || "क्रिकेट" in qLower ->
                corpus.filter { it.categoryId == NewsCategory.CRICKET.id }
            "education" in qLower || "exam" in qLower || "job" in qLower || "शिक्षा" in qLower || "नौकरी" in qLower ->
                corpus.filter { it.categoryId == NewsCategory.EDUCATION.id || it.categoryId == NewsCategory.EMPLOYMENT.id }
            else -> emptyList()
        }

        val scored = corpus.map { article ->
            val text = "${article.title} ${article.description} ${article.publisher} ${article.locationLabel.orEmpty()}".lowercase(Locale.ROOT)
            val hits = keywords.count { kw -> kw in text }
            article to hits
        }.filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<NewsArticle, Int>> { it.second }.thenByDescending { it.first.publishedAtMillis })
            .map { it.first }

        return when {
            scored.isNotEmpty() -> scored.take(5)
            regionFiltered.isNotEmpty() -> regionFiltered.take(5)
            else -> corpus.take(4)
        }
    }

    private fun applySearchFilters(articles: List<NewsArticle>, f: SearchFilters): List<NewsArticle> {
        val now = System.currentTimeMillis()
        val minTime = when (f.dateFilter) {
            DateFilter.ALL -> 0L
            DateFilter.TODAY -> now - TimeUnit.HOURS.toMillis(24)
            DateFilter.LAST_7_DAYS -> now - TimeUnit.DAYS.toMillis(7)
            DateFilter.LAST_30_DAYS -> now - TimeUnit.DAYS.toMillis(30)
        }
        val q = f.query.trim().lowercase(Locale.ROOT)
        val loc = f.locationQuery.trim().lowercase(Locale.ROOT)
        val terms = if (q.isNotBlank()) q.split(Regex("\\s+")).filter { it.isNotBlank() } else emptyList()

        val filtered = articles.filter { a ->
            if (a.publishedAtMillis < minTime) return@filter false
            if (f.categoryId != null && a.categoryId != f.categoryId) return@filter false
            if (f.publisher != null && !a.publisher.equals(f.publisher, ignoreCase = true)) return@filter false
            if (loc.isNotBlank()) {
                val locHay = "${a.locationLabel.orEmpty()} ${a.districtId.orEmpty()} ${a.title} ${a.description}".lowercase(Locale.ROOT)
                if (loc !in locHay) return@filter false
            }
            if (terms.isNotEmpty()) {
                val hay = "${a.title} ${a.description} ${a.publisher} ${a.category.nameEn} ${a.category.nameHi} ${a.locationLabel.orEmpty()}".lowercase(Locale.ROOT)
                terms.all { it in hay }
            } else {
                true
            }
        }

        return when (f.sortBy) {
            SortOption.LATEST -> filtered.sortedByDescending { it.publishedAtMillis }
            SortOption.RELEVANT -> if (terms.isEmpty()) {
                filtered.sortedByDescending { it.publishedAtMillis }
            } else {
                filtered.sortedByDescending { a ->
                    val titleLow = a.title.lowercase(Locale.ROOT)
                    terms.count { it in titleLow } * 3 + a.corroboratingSourceCount
                }
            }
            SortOption.IMPORTANT -> filtered.sortedWith(
                compareByDescending<NewsArticle> { it.isBreaking }
                    .thenByDescending { it.corroboratingSourceCount }
                    .thenByDescending { it.publishedAtMillis }
            )
        }
    }

    private fun buildDailyBrief(articles: List<NewsArticle>): List<DailyBriefSection> {
        val recentCutoff = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(72)
        val pool = articles.filter { it.publishedAtMillis >= recentCutoff }.ifEmpty { articles }

        fun pick(target: Int, predicate: (NewsArticle) -> Boolean): List<NewsArticle> =
            pool.filter(predicate)
                .sortedWith(compareByDescending<NewsArticle> { it.corroboratingSourceCount }.thenByDescending { it.publishedAtMillis })
                .distinctBy { it.id }
                .take(target)

        return listOf(
            DailyBriefSection(
                id = "india_top10",
                titleEn = "Top 10 India News",
                titleHi = "शीर्ष 10 भारत समाचार",
                targetCount = 10,
                articles = pick(10) {
                    it.categoryId == NewsCategory.INDIA.id || it.categoryId == NewsCategory.POLITICS.id || it.categoryId == NewsCategory.STATES.id
                }
            ),
            DailyBriefSection(
                id = "world_top10",
                titleEn = "Top 10 International News",
                titleHi = "शीर्ष 10 अंतर्राष्ट्रीय समाचार",
                targetCount = 10,
                articles = pick(10) {
                    it.categoryId == NewsCategory.WORLD.id || it.categoryId == NewsCategory.INTERNATIONAL_RELATIONS.id
                }
            ),
            DailyBriefSection(
                id = "bihar_top5",
                titleEn = "Top 5 Bihar News",
                titleHi = "शीर्ष 5 बिहार समाचार",
                targetCount = 5,
                articles = pick(5) { it.categoryId == NewsCategory.BIHAR.id || it.districtId != null }
            ),
            DailyBriefSection(
                id = "education_top5",
                titleEn = "Top 5 Education News",
                titleHi = "शीर्ष 5 शिक्षा समाचार",
                targetCount = 5,
                articles = pick(5) { it.categoryId == NewsCategory.EDUCATION.id || it.categoryId == NewsCategory.EMPLOYMENT.id }
            ),
            DailyBriefSection(
                id = "scitech_top5",
                titleEn = "Top 5 Science & Tech",
                titleHi = "शीर्ष 5 विज्ञान और तकनीक",
                targetCount = 5,
                articles = pick(5) { it.categoryId == NewsCategory.SCI_TECH.id }
            ),
            DailyBriefSection(
                id = "sports_top5",
                titleEn = "Top 5 Sports & Cricket",
                titleHi = "शीर्ष 5 खेल और क्रिकेट",
                targetCount = 5,
                articles = pick(5) { it.categoryId == NewsCategory.SPORTS.id || it.categoryId == NewsCategory.CRICKET.id }
            ),
            DailyBriefSection(
                id = "govt_announcements",
                titleEn = "Important Government Announcements",
                titleHi = "महत्वपूर्ण सरकारी घोषणाएँ",
                targetCount = 5,
                articles = pick(5) { it.categoryId == NewsCategory.GOVERNMENT.id }
            ),
        )
    }

    override fun onCleared() {
        super.onCleared()
        voiceReader.shutdown()
    }
}
