package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {
    @Query("SELECT * FROM articles ORDER BY publishedAtMillis DESC LIMIT 600")
    fun observeAllArticles(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE isBookmarked = 1 ORDER BY publishedAtMillis DESC")
    fun observeBookmarkedArticles(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE lastReadAtMillis IS NOT NULL ORDER BY lastReadAtMillis DESC LIMIT 60")
    fun observeReadingHistory(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE id = :id LIMIT 1")
    suspend fun getArticleById(id: String): ArticleEntity?

    @Query("SELECT canonicalLink FROM articles")
    suspend fun getAllCanonicalLinks(): List<String>

    @Query("SELECT titleFingerprint FROM articles")
    suspend fun getAllTitleFingerprints(): List<String>

    @Query("SELECT * FROM articles ORDER BY publishedAtMillis DESC LIMIT 600")
    suspend fun getAllArticlesSnapshot(): List<ArticleEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertArticles(articles: List<ArticleEntity>): List<Long>

    @Query("UPDATE articles SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: String, bookmarked: Boolean)

    @Query("UPDATE articles SET lastReadAtMillis = :timestampMillis WHERE id = :id")
    suspend fun markArticleRead(id: String, timestampMillis: Long)

    @Query("UPDATE articles SET credibilityStatus = :status, corroboratingSourceCount = :count WHERE id = :id")
    suspend fun updateCredibility(id: String, status: String, count: Int)

    @Query("DELETE FROM articles WHERE id IN (:ids)")
    suspend fun deleteArticlesByIds(ids: List<String>)

    @Query("DELETE FROM articles WHERE isBookmarked = 0 AND fetchedAtMillis < :cutoffMillis")
    suspend fun pruneOldUnbookmarkedArticles(cutoffMillis: Long)

    // RSS Sources
    @Query("SELECT * FROM rss_sources ORDER BY categoryId ASC, name ASC")
    fun observeAllSources(): Flow<List<RssSourceEntity>>

    @Query("SELECT * FROM rss_sources WHERE isEnabled = 1")
    suspend fun getEnabledSources(): List<RssSourceEntity>

    @Query("SELECT COUNT(*) FROM rss_sources")
    suspend fun getSourceCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSources(sources: List<RssSourceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSource(source: RssSourceEntity): Long

    @Query("UPDATE rss_sources SET isEnabled = :enabled WHERE id = :id")
    suspend fun setSourceEnabled(id: Long, enabled: Boolean)

    @Query("DELETE FROM rss_sources WHERE id = :id")
    suspend fun deleteSourceById(id: Long)

    @Query(
        "UPDATE rss_sources SET lastSuccessMillis = :successMillis, lastError = NULL, lastArticleCount = :count WHERE id = :id"
    )
    suspend fun recordSourceSuccess(id: Long, successMillis: Long, count: Int)

    @Query("UPDATE rss_sources SET lastError = :error WHERE id = :id")
    suspend fun recordSourceFailure(id: Long, error: String)

    // Sync Logs
    @Query("SELECT * FROM sync_logs ORDER BY timestampMillis DESC LIMIT 120")
    fun observeRecentSyncLogs(): Flow<List<SyncLogEntity>>

    @Insert
    suspend fun insertSyncLog(log: SyncLogEntity)

    @Query("DELETE FROM sync_logs WHERE id NOT IN (SELECT id FROM sync_logs ORDER BY timestampMillis DESC LIMIT 150)")
    suspend fun trimSyncLogs()

    @Query("SELECT COALESCE(SUM(duplicatesSkipped), 0) FROM sync_logs")
    fun observeTotalDuplicatesSkipped(): Flow<Int>
}
