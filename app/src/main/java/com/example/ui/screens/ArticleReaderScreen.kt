package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Copyright
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AiArticleSummary
import com.example.model.AppLanguage
import com.example.model.CredibilityAssessment
import com.example.model.NewsArticle
import com.example.ui.components.ArticleImage
import com.example.ui.components.CompactNewsCard
import com.example.ui.components.CredibilityBadge
import com.example.ui.components.FirebaseAiNoticeBanner
import com.example.ui.components.SectionHeading
import com.example.ui.theme.AmberCautionLight
import com.example.util.VoiceState
import com.example.util.bi
import com.example.util.formatShortDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleReaderScreen(
    article: NewsArticle?,
    language: AppLanguage,
    fontScale: Float,
    summary: AiArticleSummary?,
    isSummaryLoading: Boolean,
    credibility: CredibilityAssessment?,
    relatedArticles: List<NewsArticle>,
    voiceState: VoiceState,
    onBack: () -> Unit,
    onOpened: (NewsArticle) -> Unit,
    onToggleBookmark: (NewsArticle) -> Unit,
    onAdjustFontScale: (Float) -> Unit,
    onSpeak: (NewsArticle, AppLanguage) -> Unit,
    onStopSpeak: () -> Unit,
    onAskAiAboutArticle: (NewsArticle) -> Unit,
    onOpenRelated: (NewsArticle) -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var summaryLang by remember(language) { mutableStateOf(language) }

    LaunchedEffect(article?.id) {
        if (article != null) onOpened(article)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = article?.publisher ?: bi(language, "Reader", "रीडर"),
                        maxLines = 1,
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                actions = {
                    if (article != null) {
                        IconButton(
                            onClick = { onAdjustFontScale(-0.1f) },
                            enabled = fontScale > 0.86f,
                            modifier = Modifier.testTag("reader_font_decrease"),
                        ) {
                            Text("A-", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                        IconButton(
                            onClick = { onAdjustFontScale(0.1f) },
                            enabled = fontScale < 1.34f,
                            modifier = Modifier.testTag("reader_font_increase"),
                        ) {
                            Text("A+", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                        IconButton(
                            onClick = { onToggleBookmark(article) },
                            modifier = Modifier.testTag("reader_bookmark_btn"),
                        ) {
                            Icon(
                                imageVector = if (article.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = stringResource(R.string.cd_bookmark),
                                tint = if (article.isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        IconButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, article.title)
                                    putExtra(Intent.EXTRA_TEXT, "${article.title}\n(${article.publisher})\n${article.link}")
                                }
                                context.startActivity(Intent.createChooser(sendIntent, bi(language, "Share news", "समाचार साझा करें")))
                            },
                            modifier = Modifier.testTag("reader_share_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = stringResource(R.string.cd_share),
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (article == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(bi(language, "Article not found.", "लेख नहीं मिला।"))
            }
            return@Scaffold
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Category + Credibility + Headline + Metadata
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = article.category.title(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                            CredibilityBadge(
                                status = article.credibilityStatus,
                                language = language,
                                sourceCount = article.corroboratingSourceCount,
                            )
                        }

                        Text(
                            text = article.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )

                        Text(
                            text = buildString {
                                append(article.publisher)
                                append(" • ")
                                append(formatShortDate(article.publishedAtMillis, language))
                                if (!article.locationLabel.isNullOrBlank()) {
                                    append(" • ")
                                    append(article.locationLabel)
                                }
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        ArticleImage(
                            imageUrl = article.imageUrl,
                            contentDescription = article.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(14.dp)),
                        )
                    }
                }

                // Voice Reader (Hindi + English TTS) + Copy Link + Original Link Actions
                item {
                    val isSpeakingThis = voiceState.isSpeaking && voiceState.activeArticleId == article.id
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = bi(language, "VOICE READER & QUICK ACTIONS", "वॉइस रीडर और त्वरित विकल्प"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FilledTonalButton(
                                    onClick = { onSpeak(article, AppLanguage.ENGLISH) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("reader_tts_en"),
                                ) {
                                    Icon(
                                        imageVector = if (isSpeakingThis && voiceState.activeLanguage == AppLanguage.ENGLISH) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                                        contentDescription = stringResource(R.string.cd_listen_tts),
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (isSpeakingThis && voiceState.activeLanguage == AppLanguage.ENGLISH) "Stop" else "Listen EN",
                                        maxLines = 1,
                                    )
                                }
                                FilledTonalButton(
                                    onClick = { onSpeak(article, AppLanguage.HINDI) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("reader_tts_hi"),
                                ) {
                                    Icon(
                                        imageVector = if (isSpeakingThis && voiceState.activeLanguage == AppLanguage.HINDI) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                                        contentDescription = stringResource(R.string.cd_listen_tts),
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (isSpeakingThis && voiceState.activeLanguage == AppLanguage.HINDI) "रोकें" else "हिंदी सुनें",
                                        maxLines = 1,
                                    )
                                }
                            }
                            if (!voiceState.statusMessage.isNullOrBlank()) {
                                Text(
                                    text = voiceState.statusMessage,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(article.link))
                                        Toast.makeText(
                                            context,
                                            bi(language, "Article link copied", "लेख का लिंक कॉपी किया गया"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("reader_copy_link_btn"),
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = stringResource(R.string.cd_copy_link), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(bi(language, "Copy Link", "लिंक कॉपी"))
                                }
                                Button(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(article.link)))
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("reader_open_original_btn"),
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = stringResource(R.string.cd_open_original), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(bi(language, "Full Article", "पूरा लेख"))
                                }
                            }
                        }
                    }
                }

                // Publisher RSS Excerpt
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeading(
                            title = bi(language, "Publisher Excerpt", "प्रकाशक का संक्षिप्त विवरण"),
                            subtitle = article.publisher,
                        )
                        Text(
                            text = article.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }

                // Bilingual AI Summary Card
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                    )
                                    Text(
                                        text = bi(language, "AI News Summary", "AI समाचार सारांश"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary,
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilterChip(
                                        selected = summaryLang == AppLanguage.ENGLISH,
                                        onClick = { summaryLang = AppLanguage.ENGLISH },
                                        label = { Text("EN") },
                                        modifier = Modifier.testTag("summary_lang_en"),
                                    )
                                    FilterChip(
                                        selected = summaryLang == AppLanguage.HINDI,
                                        onClick = { summaryLang = AppLanguage.HINDI },
                                        label = { Text("हिंदी") },
                                        modifier = Modifier.testTag("summary_lang_hi"),
                                    )
                                }
                            }

                            if (summary == null || summary.isPlaceholder) {
                                FirebaseAiNoticeBanner(language = summaryLang)
                            }

                            if (isSummaryLoading && summary == null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(vertical = 8.dp),
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Text(
                                        text = bi(summaryLang, "Preparing structured summary…", "सारांश तैयार किया जा रहा है…"),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            } else if (summary != null) {
                                val isHi = summaryLang == AppLanguage.HINDI
                                SummaryField(
                                    label = if (isHi) "संक्षिप्त सारांश" else "Simple Summary",
                                    body = if (isHi) summary.summaryHi else summary.summaryEn,
                                )
                                SummaryBullets(
                                    label = if (isHi) "मुख्य तथ्य" else "Important Facts",
                                    bullets = if (isHi) summary.importantFactsHi else summary.importantFactsEn,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isHi) "स्थान" else "Event Location",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                        Text(summary.eventLocation, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isHi) "प्रकाशन तिथि" else "Published Date",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                        Text(summary.publicationDate, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                SummaryField(
                                    label = if (isHi) "पृष्ठभूमि जानकारी" else "Background Information",
                                    body = if (isHi) summary.backgroundHi else summary.backgroundEn,
                                )
                                SummaryField(
                                    label = if (isHi) "यह खबर क्यों महत्वपूर्ण है" else "Why This News Matters",
                                    body = if (isHi) summary.whyItMattersHi else summary.whyItMattersEn,
                                )
                                SummaryField(
                                    label = if (isHi) "तथ्य बनाम विचार" else "Fact vs Opinion Distinction",
                                    body = if (isHi) summary.reportingDistinctionHi else summary.reportingDistinctionEn,
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    onStopSpeak()
                                    onAskAiAboutArticle(article)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reader_ask_ai_btn"),
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(bi(language, "Ask AI Assistant about this story", "इस खबर के बारे में AI से पूछें"))
                            }
                        }
                    }
                }

                // Fact-Checking & Trust Assessment Card
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                )
                                Text(
                                    text = bi(language, "Fact-Check & Trust Signals", "तथ्य-जाँच और विश्वसनीयता संकेत"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            Text(
                                text = "${bi(language, "Original Publisher:", "मूल प्रकाशक:")} ${article.publisher}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = article.credibilityStatus.note(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            credibility?.let { c ->
                                val flag = if (language == AppLanguage.HINDI) c.headlineFlagHi else c.headlineFlagEn
                                if (flag != null) {
                                    Surface(
                                        color = AmberCautionLight.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(8.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = AmberCautionLight, modifier = Modifier.size(18.dp))
                                            Text(flag, style = MaterialTheme.typography.bodySmall, color = AmberCautionLight)
                                        }
                                    }
                                }
                                Text(
                                    text = if (language == AppLanguage.HINDI) c.comparisonSummaryHi else c.comparisonSummaryEn,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Text(
                                    text = if (language == AppLanguage.HINDI) c.disclaimerHi else c.disclaimerEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                // Copyright Respect Notice
                item {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Copyright,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (language == AppLanguage.HINDI) {
                                    stringResource(R.string.copyright_notice_hi)
                                } else {
                                    stringResource(R.string.copyright_notice_en)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Related News Timeline & Articles
                if (relatedArticles.isNotEmpty()) {
                    item {
                        SectionHeading(
                            title = bi(language, "Related News Timeline", "संबंधित समाचार घटनाक्रम"),
                            subtitle = bi(language, "Independent & related reports from your feed", "आपके फ़ीड से संबंधित रिपोर्ट्स"),
                        )
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            relatedArticles.sortedByDescending { it.publishedAtMillis }.forEach { rel ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 18.dp)
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                    CompactNewsCard(
                                        article = rel,
                                        language = language,
                                        onClick = { onOpenRelated(rel) },
                                        onBookmarkClick = { onToggleBookmark(rel) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun SummaryField(label: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun SummaryBullets(label: String, bullets: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
        )
        bullets.forEach { point ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("•", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                Text(point, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
