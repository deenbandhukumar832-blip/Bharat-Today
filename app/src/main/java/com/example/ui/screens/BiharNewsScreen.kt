package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.BIHAR_DISTRICTS
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.ui.components.CompactNewsCard
import com.example.ui.components.EmptyFeedState
import com.example.ui.components.HeroNewsCard
import com.example.util.bi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiharNewsScreen(
    articles: List<NewsArticle>,
    selectedDistrictId: String,
    language: AppLanguage,
    isSyncing: Boolean,
    onSelectDistrict: (String) -> Unit,
    onRefreshBihar: () -> Unit,
    onBack: () -> Unit,
    onOpenArticle: (NewsArticle) -> Unit,
    onToggleBookmark: (NewsArticle) -> Unit,
) {
    val biharArticles = remember(articles) {
        articles.filter { it.categoryId == NewsCategory.BIHAR.id || it.districtId != null }
    }

    val filtered = remember(biharArticles, selectedDistrictId) {
        if (selectedDistrictId == "all") {
            biharArticles
        } else {
            val district = BIHAR_DISTRICTS.firstOrNull { it.id == selectedDistrictId }
            biharArticles.filter { article ->
                article.districtId == selectedDistrictId || (district != null && district.keywords.any { kw ->
                    article.title.contains(kw, ignoreCase = true) || article.description.contains(kw, ignoreCase = true)
                })
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(bi(language, "Bihar News Special", "बिहार समाचार विशेष"))
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("bihar_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefreshBihar,
                        enabled = !isSyncing,
                        modifier = Modifier.testTag("bihar_refresh_btn"),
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
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(164.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_bihar_banner_1796733343313),
                        contentDescription = bi(language, "Bihar heritage skyline", "बिहार विरासत दृश्य"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xCC11192A)),
                                    startY = 60f,
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = bi(language, "REGIONAL DESK • BIHAR", "क्षेत्रीय डेस्क • बिहार"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFD6A5),
                        )
                        Text(
                            text = bi(language, "Local District Reports", "ज़िला-वार स्थानीय समाचार"),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                        Text(
                            text = "${biharArticles.size} " + bi(language, "verified source reports loaded", "सत्यापित स्रोत समाचार उपलब्ध"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                }
                if (isSyncing) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(BIHAR_DISTRICTS, key = { it.id }) { district ->
                        val count = remember(biharArticles, district) {
                            if (district.id == "all") biharArticles.size
                            else biharArticles.count { a ->
                                a.districtId == district.id || district.keywords.any { kw ->
                                    a.title.contains(kw, ignoreCase = true) || a.description.contains(kw, ignoreCase = true)
                                }
                            }
                        }
                        FilterChip(
                            selected = selectedDistrictId == district.id,
                            onClick = { onSelectDistrict(district.id) },
                            label = { Text("${district.title(language)} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                            ),
                            modifier = Modifier.testTag("bihar_district_${district.id}"),
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                val activeName = BIHAR_DISTRICTS.firstOrNull { it.id == selectedDistrictId }?.title(language) ?: "Bihar"
                item {
                    EmptyFeedState(
                        title = bi(language, "No verified reports for $activeName right now", "$activeName के लिए अभी कोई सत्यापित खबर नहीं मिली"),
                        subtitle = bi(
                            language,
                            "Bharat Today only displays local news supported by actual RSS sources and never invents district stories. Try refreshing or switching to All Bihar.",
                            "भारत टुडे केवल वास्तविक RSS स्रोतों से समर्थित स्थानीय समाचार दिखाता है और कभी भी काल्पनिक खबर नहीं बनाता। रिफ्रेश करें या संपूर्ण बिहार चुनें।"
                        ),
                        actionLabel = bi(language, "Refresh Bihar Feeds", "बिहार फ़ीड रिफ्रेश करें"),
                        onAction = onRefreshBihar,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${filtered.size} " + bi(language, "reports found", "समाचार मिले"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                item {
                    HeroNewsCard(
                        article = filtered.first(),
                        language = language,
                        onClick = { onOpenArticle(filtered.first()) },
                        onBookmarkClick = { onToggleBookmark(filtered.first()) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
                items(filtered.drop(1), key = { it.id }) { article ->
                    CompactNewsCard(
                        article = article,
                        language = language,
                        onClick = { onOpenArticle(article) },
                        onBookmarkClick = { onToggleBookmark(article) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        }
    }
}
