package com.example.data.repository

import android.util.Log
import com.example.data.local.ArticleEntity
import com.example.data.local.NewsDao
import com.example.data.local.RssSourceEntity
import com.example.data.local.SyncLogEntity
import com.example.data.remote.DefaultRssSources
import com.example.data.remote.RssFeedParser
import com.example.model.CredibilityStatus
import com.example.model.NewsArticle
import com.example.model.RssSource
import com.example.model.SyncLog
import com.example.util.extractKeywords
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

private const val TAG = "NewsRepository"

data class SyncSummary(
    val sourcesAttempted: Int,
    val sourcesSucceeded: Int,
    val sourcesFailed: Int,
    val newArticlesAdded: Int,
    val duplicatesSkipped: Int,
    val newestBreakingArticle: NewsArticle?,
)

class NewsRepository(
    private val dao: NewsDao,
) {
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .callTimeout(18, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    val allArticles: Flow<List<NewsArticle>> =
        dao.observeAllArticles().map { list -> list.map { it.toDomain() } }

    val bookmarkedArticles: Flow<List<NewsArticle>> =
        dao.observeBookmarkedArticles().map { list -> list.map { it.toDomain() } }

    val readingHistory: Flow<List<NewsArticle>> =
        dao.observeReadingHistory().map { list -> list.map { it.toDomain() } }

    val allSources: Flow<List<RssSource>> =
        dao.observeAllSources().map { list -> list.map { it.toDomain() } }

    val recentSyncLogs: Flow<List<SyncLog>> =
        dao.observeRecentSyncLogs().map { list -> list.map { it.toDomain() } }

    val totalDuplicatesSkipped: Flow<Int> = dao.observeTotalDuplicatesSkipped()

    suspend fun ensureDefaultSourcesSeeded() = withContext(Dispatchers.IO) {
        if (dao.getSourceCount() == 0) {
            dao.insertSources(DefaultRssSources.entries)
        }
    }

    suspend fun syncAllEnabledSources(categoryFilter: String? = null): SyncSummary =
        withContext(Dispatchers.IO) {
            ensureDefaultSourcesSeeded()
            val allEnabled = dao.getEnabledSources()
            val targets = if (categoryFilter != null) {
                allEnabled.filter { it.categoryId == categoryFilter }
            } else {
                allEnabled
            }
            if (targets.isEmpty()) {
                return@withContext SyncSummary(0, 0, 0, 0, 0, null)
            }

            val existingLinks = dao.getAllCanonicalLinks().toMutableSet()
            val existingFingerprints = dao.getAllTitleFingerprints().toMutableSet()
            val dedupeLock = Any()
            val semaphore = Semaphore(permits = 6)

            var succeeded = 0
            var failed = 0
            var totalAdded = 0
            var totalDupes = 0
            var newestBreaking: NewsArticle? = null

            val results = coroutineScope {
                targets.map { source ->
                    async {
                        semaphore.withPermit {
                            fetchSingleSource(source)
                        }
                    }
                }.awaitAll()
            }

            val now = System.currentTimeMillis()
            for ((source, parsed, errorMsg) in results) {
                if (errorMsg != null) {
                    failed++
                    dao.recordSourceFailure(source.id, errorMsg)
                    dao.insertSyncLog(
                        SyncLogEntity(
                            sourceName = source.name,
                            feedUrl = source.feedUrl,
                            timestampMillis = now,
                            succeeded = false,
                            articlesAdded = 0,
                            duplicatesSkipped = 0,
                            errorMessage = errorMsg,
                        )
                    )
                } else {
                    val toInsert = mutableListOf<ArticleEntity>()
                    var dupes = 0
                    synchronized(dedupeLock) {
                        for (item in parsed) {
                            val isDupeLink = item.canonicalLink in existingLinks
                            val isDupeTitle = item.titleFingerprint.length > 18 &&
                                item.titleFingerprint in existingFingerprints
                            if (isDupeLink || isDupeTitle) {
                                dupes++
                            } else {
                                existingLinks.add(item.canonicalLink)
                                if (item.titleFingerprint.isNotBlank()) {
                                    existingFingerprints.add(item.titleFingerprint)
                                }
                                toInsert.add(item)
                            }
                        }
                    }

                    val insertedRows = if (toInsert.isNotEmpty()) {
                        dao.insertArticles(toInsert).count { it != -1L }
                    } else {
                        0
                    }

                    val candidateBreaking = toInsert
                        .filter { it.isBreaking }
                        .maxByOrNull { it.publishedAtMillis }
                        ?.toDomain()
                    if (candidateBreaking != null &&
                        (newestBreaking == null || candidateBreaking.publishedAtMillis > newestBreaking!!.publishedAtMillis)
                    ) {
                        newestBreaking = candidateBreaking
                    }

                    succeeded++
                    totalAdded += insertedRows
                    totalDupes += dupes
                    dao.recordSourceSuccess(source.id, now, parsed.size)
                    dao.insertSyncLog(
                        SyncLogEntity(
                            sourceName = source.name,
                            feedUrl = source.feedUrl,
                            timestampMillis = now,
                            succeeded = true,
                            articlesAdded = insertedRows,
                            duplicatesSkipped = dupes,
                        )
                    )
                }
            }

            // Recompute cross-publisher corroboration for recent stories
            if (totalAdded > 0) {
                recomputeCorroboration()
            }

            // Keep cache tidy (retain bookmarked items forever; prune unbookmarked > 14 days old)
            val cutoff = now - TimeUnit.DAYS.toMillis(14)
            dao.pruneOldUnbookmarkedArticles(cutoff)
            dao.trimSyncLogs()

            SyncSummary(
                sourcesAttempted = targets.size,
                sourcesSucceeded = succeeded,
                sourcesFailed = failed,
                newArticlesAdded = totalAdded,
                duplicatesSkipped = totalDupes,
                newestBreakingArticle = newestBreaking,
            )
        }

    private fun fetchSingleSource(
        source: RssSourceEntity
    ): Triple<RssSourceEntity, List<ArticleEntity>, String?> {
        return try {
            val request = Request.Builder()
                .url(source.feedUrl)
                .header("User-Agent", "BharatTodayAndroid/1.0 (RSS Reader)")
                .header("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return Triple(source, emptyList(), "HTTP ${response.code}")
                }
                val body = response.body ?: return Triple(source, emptyList(), "Empty response body")
                val parsed = body.byteStream().use { stream ->
                    RssFeedParser.parse(stream, source)
                }
                Triple(source, parsed, null)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed fetching ${source.name}: ${e.message}")
            Triple(source, emptyList(), e.message?.take(120) ?: e.javaClass.simpleName)
        }
    }

    /**
     * Checks independent publishers covering overlapping keywords within a 48-hour window.
     * Updates corroboratingSourceCount honestly without claiming AI verification as absolute truth.
     */
    private suspend fun recomputeCorroboration() {
        val recent = dao.getAllArticlesSnapshot().take(200)
        val keywordsById = recent.associate { it.id to extractKeywords(it.title) }
        val windowMs = TimeUnit.HOURS.toMillis(48)

        for (article in recent) {
            if (article.isOpinion) continue
            val kwA = keywordsById[article.id].orEmpty()
            if (kwA.size < 3) continue
            val matchingPublishers = mutableSetOf(article.publisher.lowercase())
            for (other in recent) {
                if (other.id == article.id) continue
                if (kotlin.math.abs(other.publishedAtMillis - article.publishedAtMillis) > windowMs) continue
                val pubB = other.publisher.lowercase()
                if (pubB in matchingPublishers) continue
                val kwB = keywordsById[other.id].orEmpty()
                val overlap = kwA.intersect(kwB).size
                if (overlap >= 3) {
                    matchingPublishers.add(pubB)
                }
            }
            val count = matchingPublishers.size
            if (count >= 2 && count != article.corroboratingSourceCount) {
                val newStatus = if (article.credibilityStatus == CredibilityStatus.DISPUTED_CLAIM.name) {
                    CredibilityStatus.DISPUTED_CLAIM.name
                } else {
                    CredibilityStatus.MULTI_SOURCE_CONFIRMED.name
                }
                dao.updateCredibility(article.id, newStatus, count)
            }
        }
    }

    suspend fun removeDuplicateArticles(): Int = withContext(Dispatchers.IO) {
        val all = dao.getAllArticlesSnapshot()
        val seenFingerprints = mutableSetOf<String>()
        val idsToDelete = mutableListOf<String>()
        for (article in all) {
            if (article.isBookmarked) {
                if (article.titleFingerprint.isNotBlank()) seenFingerprints.add(article.titleFingerprint)
                continue
            }
            if (article.titleFingerprint.length > 16 && !seenFingerprints.add(article.titleFingerprint)) {
                idsToDelete.add(article.id)
            }
        }
        if (idsToDelete.isNotEmpty()) {
            idsToDelete.chunked(100).forEach { dao.deleteArticlesByIds(it) }
        }
        idsToDelete.size
    }

    suspend fun toggleBookmark(articleId: String, currentlyBookmarked: Boolean) =
        withContext(Dispatchers.IO) {
            dao.setBookmarked(articleId, !currentlyBookmarked)
        }

    suspend fun markAsRead(articleId: String) = withContext(Dispatchers.IO) {
        dao.markArticleRead(articleId, System.currentTimeMillis())
    }

    suspend fun addSource(
        name: String,
        feedUrl: String,
        categoryId: String,
        languageCode: String,
        regionTag: String,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = feedUrl.trim()
            require(cleanUrl.startsWith("https://") || cleanUrl.startsWith("http://")) {
                "Feed URL must start with https:// or http://"
            }
            dao.upsertSource(
                RssSourceEntity(
                    name = name.trim(),
                    feedUrl = cleanUrl,
                    categoryId = categoryId,
                    languageCode = languageCode,
                    regionTag = regionTag.trim().ifBlank { "India" },
                    isEnabled = true,
                )
            )
            Unit
        }
    }

    suspend fun setSourceEnabled(id: Long, enabled: Boolean) = withContext(Dispatchers.IO) {
        dao.setSourceEnabled(id, enabled)
    }

    suspend fun deleteSource(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteSourceById(id)
    }
}
