package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.model.UserPreferences
import com.example.ui.components.BharatTodayMasthead
import com.example.ui.components.CompactNewsCard
import com.example.ui.components.EmptyFeedState
import com.example.ui.components.HeroNewsCard
import com.example.ui.components.SectionHeading
import com.example.ui.viewmodel.SyncUiState
import com.example.util.bi
import com.example.util.formatHeaderDate
import com.example.util.formatRelativeTime

@Composable
fun HomeScreen(
    articles: List<NewsArticle>,
    preferences: UserPreferences,
    syncState: SyncUiState,
    selectedCategoryId: String?,
    onSelectCategory: (String?) -> Unit,
    onToggleLanguage: () -> Unit,
    onRefresh: () -> Unit,
    onDismissBanner: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenArticle: (NewsArticle) -> Unit,
    onToggleBookmark: (NewsArticle) -> Unit,
    onOpenDailyBrief: () -> Unit,
    isSiyaBulletinPlaying: Boolean,
    onPlayDailyBulletin: () -> Unit,
    onOpenBihar: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenIndia: () -> Unit,
    onOpenWorld: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = preferences.language

    val breakingStories = remember(articles) {
        articles.filter { it.isBreaking }.take(8)
    }
    val filteredStories = remember(articles, selectedCategoryId) {
        if (selectedCategoryId == null) articles
        else articles.filter { it.categoryId == selectedCategoryId }
    }
    val mostImportantToday = remember(articles) {
        articles.sortedWith(
            compareByDescending<NewsArticle> { it.corroboratingSourceCount }
                .thenByDescending { it.isBreaking }
                .thenByDescending { it.publishedAtMillis }
        ).take(4)
    }
    val indiaToday = remember(articles) {
        articles.filter { it.categoryId == NewsCategory.INDIA.id || it.categoryId == NewsCategory.POLITICS.id }.take(4)
    }
    val worldToday = remember(articles) {
        articles.filter { it.categoryId == NewsCategory.WORLD.id }.take(4)
    }
    val biharToday = remember(articles) {
        articles.filter { it.categoryId == NewsCategory.BIHAR.id || it.districtId != null }.take(3)
    }
    val recommendedForYou = remember(articles, preferences.preferredCategoryIds) {
        articles.filter { it.categoryId in preferences.preferredCategoryIds }.take(6)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Masthead + Date bar
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = formatHeaderDate(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (preferences.lastSyncMillis > 0L) {
                            Text(
                                text = bi(lang, "Synced ", "अपडेट ") + formatRelativeTime(preferences.lastSyncMillis, lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = onRefresh,
                            enabled = !syncState.isSyncing,
                            modifier = Modifier.testTag("home_refresh_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = stringResource(R.string.cd_refresh),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                BharatTodayMasthead(
                    language = lang,
                    onToggleLanguage = onToggleLanguage,
                )

                // Search bar trigger + AI Assistant pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = onOpenSearch,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_search_bar"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = stringResource(R.string.cd_search),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = bi(lang, "Search news, cities, publishers…", "समाचार, शहर, प्रकाशक खोजें…"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenAssistant,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("home_ai_assistant_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = bi(lang, "Open AI News Assistant", "AI न्यूज़ असिस्टेंट खोलें"),
                                tint = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = bi(lang, "Ask AI", "AI पूछें"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondary,
                            )
                        }
                    }
                }

                if (syncState.isSyncing) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                AnimatedVisibility(visible = syncState.bannerMessage != null && !syncState.isSyncing) {
                    syncState.bannerMessage?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = onDismissBanner,
                                    modifier = Modifier.size(36.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = bi(lang, "Dismiss", "बंद करें"),
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Category strip across ALL 20 categories
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text(bi(lang, "For You", "आपके लिए")) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.testTag("home_cat_all"),
                    )
                }
                items(NewsCategory.entries, key = { it.id }) { category ->
                    FilterChip(
                        selected = selectedCategoryId == category.id,
                        onClick = { onSelectCategory(category.id) },
                        label = { Text(category.title(lang)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.testTag("home_cat_${category.id}"),
                    )
                }
            }
        }

        // Empty state while first fetch is still running or offline
        if (filteredStories.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EmptyFeedState(
                        title = if (syncState.isSyncing) {
                            bi(lang, "Fetching live verified news…", "लाइव सत्यापित समाचार लाए जा रहे हैं…")
                        } else {
                            bi(lang, "No articles in this category yet", "इस श्रेणी में अभी कोई समाचार नहीं है")
                        },
                        subtitle = if (syncState.isSyncing) {
                            bi(lang, "Connecting to Indian and international RSS feeds.", "भारतीय और अंतर्राष्ट्रीय RSS स्रोतों से जुड़ रहा है।")
                        } else {
                            bi(lang, "We only display real published reports from RSS sources. Tap refresh to check again.", "हम केवल वास्तविक प्रकाशित RSS समाचार दिखाते हैं। पुनः जांचने के लिए रिफ्रेश करें।")
                        },
                        actionLabel = if (!syncState.isSyncing) bi(lang, "Refresh Feeds", "फ़ीड रिफ्रेश करें") else null,
                        onAction = if (!syncState.isSyncing) onRefresh else null,
                    )
                }
            }
        } else if (selectedCategoryId != null) {
            // Single category view directly on Home
            val cat = NewsCategory.fromId(selectedCategoryId)
            item {
                SectionHeading(
                    title = cat.title(lang),
                    subtitle = "${filteredStories.size} " + bi(lang, "verified RSS articles", "सत्यापित RSS लेख"),
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item {
                HeroNewsCard(
                    article = filteredStories.first(),
                    language = lang,
                    onClick = { onOpenArticle(filteredStories.first()) },
                    onBookmarkClick = { onToggleBookmark(filteredStories.first()) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            items(filteredStories.drop(1), key = { it.id }) { article ->
                CompactNewsCard(
                    article = article,
                    language = lang,
                    onClick = { onOpenArticle(article) },
                    onBookmarkClick = { onToggleBookmark(article) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        } else {
            // Full personalized broadsheet home layout

            // 1. Breaking News Live Carousel
            if (breakingStories.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.error)
                            )
                            Text(
                                text = bi(lang, "BREAKING NEWS", "ब्रेकिंग न्यूज़"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "• ${bi(lang, "Last 6 hours", "पिछले 6 घंटे")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(breakingStories, key = { "brk_${it.id}" }) { item ->
                                Surface(
                                    onClick = { onOpenArticle(item) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.28f)),
                                    modifier = Modifier
                                        .width(268.dp)
                                        .testTag("breaking_card_${item.id}"),
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "${item.publisher} • ${formatRelativeTime(item.publishedAtMillis, lang)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Top Headline Hero
            val leadStory = articles.first()
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionHeading(
                        title = bi(lang, "Top Headlines", "प्रमुख सुर्खियाँ"),
                    )
                    HeroNewsCard(
                        article = leadStory,
                        language = lang,
                        onClick = { onOpenArticle(leadStory) },
                        onBookmarkClick = { onToggleBookmark(leadStory) },
                    )
                }
            }

            // 3. Daily News Summary Banner Card
            item {
                Card(
                    onClick = onOpenDailyBrief,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(112.dp)
                        .testTag("home_daily_brief_card"),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_daily_brief_banner_1796733356396),
                            contentDescription = bi(lang, "Daily News Summary", "दैनिक समाचार रिपोर्ट"),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xE6142A52),
                                            Color(0x99142A52),
                                            Color(0x33142A52),
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Newspaper,
                                        contentDescription = null,
                                        tint = Color(0xFFFFD5B8),
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = bi(lang, "DAILY EDITION", "दैनिक संस्करण"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFFD5B8),
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = bi(lang, "Today's Daily News Report", "आज की दैनिक समाचार रिपोर्ट"),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                )
                                Text(
                                    text = bi(lang, "Top India, World, Bihar, Education & Sports briefs", "भारत, विश्व, बिहार, शिक्षा और खेल का सार"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Surface(
                                onClick = onPlayDailyBulletin,
                                shape = RoundedCornerShape(20.dp),
                                color = Color(0xFFC8411F),
                                modifier = Modifier.testTag("home_play_siya_bulletin_btn"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isSiyaBulletinPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = bi(lang, "Play Daily Bulletin with Siya", "सिया के साथ दैनिक बुलेटिन सुनें"),
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = if (isSiyaBulletinPlaying) bi(lang, "Pause", "रोकें") else bi(lang, "Siya", "सिया"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                            }
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                            )
                        }
                    }
                }
            }

            // 4. Most Important Today
            if (mostImportantToday.size > 1) {
                item {
                    SectionHeading(
                        title = bi(lang, "Most Important Today", "आज की सबसे महत्वपूर्ण खबरें"),
                        subtitle = bi(lang, "Ranked by multi-source corroboration & freshness", "बहु-स्रोत पुष्टि और नवीनता के आधार पर"),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
                items(mostImportantToday.drop(1), key = { "imp_${it.id}" }) { article ->
                    CompactNewsCard(
                        article = article,
                        language = lang,
                        onClick = { onOpenArticle(article) },
                        onBookmarkClick = { onToggleBookmark(article) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }

            // 5. Bihar Today Special Strip
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionHeading(
                        title = bi(lang, "Bihar Today", "बिहार आज"),
                        subtitle = bi(lang, "Patna, Gaya, Muzaffarpur, Darbhanga & more", "पटना, गया, मुजफ्फरपुर, दरभंगा व अन्य जिले"),
                        actionLabel = bi(lang, "All Districts", "सभी जिले"),
                        onActionClick = onOpenBihar,
                        accentColor = MaterialTheme.colorScheme.secondary,
                    )
                    if (biharToday.isEmpty()) {
                        Surface(
                            onClick = onOpenBihar,
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                )
                                Text(
                                    text = bi(lang, "Open Bihar Special Section to view district news feeds.", "ज़िला-वार समाचार देखने के लिए बिहार विशेष अनुभाग खोलें।"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                    } else {
                        biharToday.forEach { article ->
                            CompactNewsCard(
                                article = article,
                                language = lang,
                                onClick = { onOpenArticle(article) },
                                onBookmarkClick = { onToggleBookmark(article) },
                            )
                        }
                    }
                }
            }

            // 6. India Today
            if (indiaToday.isNotEmpty()) {
                item {
                    SectionHeading(
                        title = bi(lang, "India Today", "भारत आज"),
                        actionLabel = bi(lang, "See all", "सभी देखें"),
                        onActionClick = onOpenIndia,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
                items(indiaToday, key = { "ind_${it.id}" }) { article ->
                    CompactNewsCard(
                        article = article,
                        language = lang,
                        onClick = { onOpenArticle(article) },
                        onBookmarkClick = { onToggleBookmark(article) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }

            // 7. World Today
            if (worldToday.isNotEmpty()) {
                item {
                    SectionHeading(
                        title = bi(lang, "World Today", "विश्व आज"),
                        actionLabel = bi(lang, "See all", "सभी देखें"),
                        onActionClick = onOpenWorld,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
                items(worldToday, key = { "wld_${it.id}" }) { article ->
                    CompactNewsCard(
                        article = article,
                        language = lang,
                        onClick = { onOpenArticle(article) },
                        onBookmarkClick = { onToggleBookmark(article) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }

            // 8. Recommended For You
            if (recommendedForYou.isNotEmpty()) {
                item {
                    SectionHeading(
                        title = bi(lang, "Recommended For You", "आपके लिए अनुशंसित"),
                        subtitle = bi(lang, "Based on your preferred categories in Profile", "प्रोफ़ाइल में चुनी गई श्रेणियों के आधार पर"),
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
                items(recommendedForYou, key = { "rec_${it.id}" }) { article ->
                    CompactNewsCard(
                        article = article,
                        language = lang,
                        onClick = { onOpenArticle(article) },
                        onBookmarkClick = { onToggleBookmark(article) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }

            // 9. Latest News Stream
            item {
                SectionHeading(
                    title = bi(lang, "Latest News Feed", "ताज़ा समाचार फ़ीड"),
                    subtitle = "${articles.size} " + bi(lang, "articles cached", "लेख सहेजे गए"),
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            items(articles.drop(1).take(30), key = { "lat_${it.id}" }) { article ->
                CompactNewsCard(
                    article = article,
                    language = lang,
                    onClick = { onOpenArticle(article) },
                    onBookmarkClick = { onToggleBookmark(article) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}
