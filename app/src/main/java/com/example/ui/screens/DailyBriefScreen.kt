package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.DailyBriefSection
import com.example.model.NewsArticle
import com.example.ui.components.CompactNewsCard
import com.example.ui.components.SectionHeading
import com.example.ui.components.SiyaBulletinStudioCard
import com.example.util.AnchorVoiceLanguage
import com.example.util.VoiceState
import com.example.util.bi
import com.example.util.formatHeaderDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyBriefScreen(
    sections: List<DailyBriefSection>,
    language: AppLanguage,
    isSyncing: Boolean,
    voiceState: VoiceState,
    onPlayBulletin: (AnchorVoiceLanguage) -> Unit,
    onPauseBulletin: () -> Unit,
    onResumeBulletin: () -> Unit,
    onReplayBulletin: () -> Unit,
    onStopBulletin: () -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
    onOpenArticle: (NewsArticle) -> Unit,
    onToggleBookmark: (NewsArticle) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(bi(language, "Daily News Report", "दैनिक समाचार रिपोर्ट")) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("daily_brief_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefresh,
                        enabled = !isSyncing,
                        modifier = Modifier.testTag("daily_brief_refresh_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh),
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_daily_brief_banner_1796733356396),
                        contentDescription = bi(language, "Daily News Briefing", "दैनिक समाचार सारांश"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x33142A52), Color(0xE0142A52))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = formatHeaderDate(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFD5B8),
                        )
                        Text(
                            text = bi(language, "Verified Morning & Evening Edition", "सत्यापित दैनिक समाचार संस्करण"),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                        Text(
                            text = bi(
                                language,
                                "Compiled only from real fetched RSS stories. If fewer are available, fewer are shown.",
                                "केवल वास्तविक RSS समाचारों से संकलित। कम उपलब्ध होने पर कोई काल्पनिक खबर नहीं जोड़ी जाती।"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.86f),
                        )
                    }
                }
            }

            if (isSyncing) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            }

            item {
                SiyaBulletinStudioCard(
                    uiLanguage = language,
                    voiceState = voiceState,
                    hasArticles = sections.any { it.articles.isNotEmpty() },
                    onPlayBulletin = onPlayBulletin,
                    onPause = onPauseBulletin,
                    onResume = onResumeBulletin,
                    onReplay = onReplayBulletin,
                    onStop = onStopBulletin,
                )
            }

            sections.forEach { section ->
                item(key = "hdr_${section.id}") {
                    SectionHeading(
                        title = section.title(language),
                        subtitle = bi(
                            language,
                            "${section.articles.size} of ${section.targetCount} verified stories available",
                            "${section.targetCount} में से ${section.articles.size} सत्यापित समाचार उपलब्ध"
                        ),
                    )
                }

                if (section.articles.isEmpty()) {
                    item(key = "empty_${section.id}") {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = bi(
                                    language,
                                    "No verified RSS articles currently available for this section. Refresh feeds to check again.",
                                    "इस अनुभाग के लिए अभी कोई सत्यापित RSS समाचार उपलब्ध नहीं है। पुनः जांचने के लिए रिफ्रेश करें।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    }
                } else {
                    itemsIndexed(section.articles, key = { _, a -> "${section.id}_${a.id}" }) { index, article ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 12.dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                            CompactNewsCard(
                                article = article,
                                language = language,
                                onClick = { onOpenArticle(article) },
                                onBookmarkClick = { onToggleBookmark(article) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}
