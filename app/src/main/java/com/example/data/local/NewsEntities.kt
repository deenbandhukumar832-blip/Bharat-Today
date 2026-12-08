package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.model.CredibilityStatus
import com.example.model.NewsArticle
import com.example.model.RssSource
import com.example.model.SyncLog

@Entity(
    tableName = "articles",
    indices = [
        Index(value = ["canonicalLink"], unique = true),
        Index(value = ["titleFingerprint"]),
        Index(value = ["categoryId"]),
        Index(value = ["publishedAtMillis"]),
        Index(value = ["districtId"]),
    ]
)
data class ArticleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val link: String,
    val canonicalLink: String,
    val titleFingerprint: String,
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
    val credibilityStatus: String,
    val corroboratingSourceCount: Int,
    val isBookmarked: Boolean = false,
    val lastReadAtMillis: Long? = null,
) {
    fun toDomain(): NewsArticle = NewsArticle(
        id = id,
        title = title,
        description = description,
        link = link,
        publisher = publisher,
        categoryId = categoryId,
        languageCode = languageCode,
        imageUrl = imageUrl,
        publishedAtMillis = publishedAtMillis,
        fetchedAtMillis = fetchedAtMillis,
        districtId = districtId,
        locationLabel = locationLabel,
        isBreaking = isBreaking,
        isOpinion = isOpinion,
        isSensationalHeadline = isSensationalHeadline,
        credibilityStatus = CredibilityStatus.fromName(credibilityStatus),
        corroboratingSourceCount = corroboratingSourceCount,
        isBookmarked = isBookmarked,
        lastReadAtMillis = lastReadAtMillis,
    )
}

@Entity(
    tableName = "rss_sources",
    indices = [Index(value = ["feedUrl"], unique = true)]
)
data class RssSourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val feedUrl: String,
    val categoryId: String,
    val languageCode: String,
    val regionTag: String,
    val isEnabled: Boolean = true,
    val lastSuccessMillis: Long? = null,
    val lastError: String? = null,
    val lastArticleCount: Int = 0,
) {
    fun toDomain(): RssSource = RssSource(
        id = id,
        name = name,
        feedUrl = feedUrl,
        categoryId = categoryId,
        languageCode = languageCode,
        regionTag = regionTag,
        isEnabled = isEnabled,
        lastSuccessMillis = lastSuccessMillis,
        lastError = lastError,
        lastArticleCount = lastArticleCount,
    )
}

@Entity(
    tableName = "sync_logs",
    indices = [Index(value = ["timestampMillis"])]
)
data class SyncLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceName: String,
    val feedUrl: String,
    val timestampMillis: Long,
    val succeeded: Boolean,
    val articlesAdded: Int,
    val duplicatesSkipped: Int,
    val errorMessage: String? = null,
) {
    fun toDomain(): SyncLog = SyncLog(
        id = id,
        sourceName = sourceName,
        feedUrl = feedUrl,
        timestampMillis = timestampMillis,
        succeeded = succeeded,
        articlesAdded = articlesAdded,
        duplicatesSkipped = duplicatesSkipped,
        errorMessage = errorMessage,
    )
}
