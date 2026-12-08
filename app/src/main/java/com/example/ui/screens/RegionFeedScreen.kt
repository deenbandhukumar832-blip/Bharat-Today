package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.ui.components.CompactNewsCard
import com.example.ui.components.EmptyFeedState
import com.example.ui.components.HeroNewsCard
import com.example.util.bi

@Composable
fun RegionFeedScreen(
    isIndia: Boolean,
    articles: List<NewsArticle>,
    language: AppLanguage,
    isSyncing: Boolean,
    onRefresh: () -> Unit,
    onOpenArticle: (NewsArticle) -> Unit,
    onToggleBookmark: (NewsArticle) -> Unit,
    onOpenBiharSpecial: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val subCategories = remember(isIndia) {
        if (isIndia) {
            listOf(
                NewsCategory.INDIA,
                NewsCategory.POLITICS,
                NewsCategory.GOVERNMENT,
                NewsCategory.BIHAR,
                NewsCategory.STATES,
                NewsCategory.DEFENCE,
                NewsCategory.EMPLOYMENT,
                NewsCategory.EDUCATION,
                NewsCategory.WEATHER,
            )
        } else {
            listOf(
                NewsCategory.WORLD,
                NewsCategory.INTERNATIONAL_RELATIONS,
                NewsCategory.SCI_TECH,
                NewsCategory.BUSINESS,
                NewsCategory.ENVIRONMENT,
                NewsCategory.HEALTH,
            )
        }
    }

    var selectedCatId by remember(isIndia) { mutableStateOf<String?>(null) }

    val subCatIds = remember(subCategories) { subCategories.map { it.id }.toSet() }
    val filtered = remember(articles, selectedCatId, subCatIds) {
        if (selectedCatId == null) {
            articles.filter { it.categoryId in subCatIds }
        } else {
            articles.filter { it.categoryId == selectedCatId }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = if (isIndia) {
                                bi(language, "India Desk", "भारत डेस्क")
                            } else {
                                bi(language, "World Desk", "विश्व डेस्क")
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = if (isIndia) {
                                bi(language, "National, Parliament, States, Bihar & Defence", "राष्ट्रीय, संसद, राज्य, बिहार और रक्षा")
                            } else {
                                bi(language, "Global affairs, diplomacy, economy & science", "वैश्विक मामले, कूटनीति, अर्थव्यवस्था और विज्ञान")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        enabled = !isSyncing,
                        modifier = Modifier.testTag(if (isIndia) "india_refresh_btn" else "world_refresh_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                if (isSyncing) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 8.dp, end = 8.dp))
                }
            }
        }

        if (isIndia && onOpenBiharSpecial != null) {
            item {
                Surface(
                    onClick = onOpenBiharSpecial,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("india_open_bihar_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                            Column {
                                Text(
                                    text = bi(language, "Bihar News Special Edition", "बिहार समाचार विशेष संस्करण"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                Text(
                                    text = bi(language, "Patna, Gaya, Muzaffarpur, Darbhanga, Nalanda & more", "पटना, गया, मुजफ्फरपुर, दरभंगा, नालंदा व अन्य जिले"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.82f),
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = selectedCatId == null,
                        onClick = { selectedCatId = null },
                        label = { Text(bi(language, "All", "सभी")) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
                items(subCategories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCatId == cat.id,
                        onClick = { selectedCatId = cat.id },
                        label = { Text(cat.title(language)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyFeedState(
                    title = bi(language, "No verified stories loaded yet", "अभी कोई सत्यापित समाचार नहीं मिला"),
                    subtitle = bi(language, "Tap refresh to fetch the latest live RSS articles for this section.", "इस अनुभाग के ताज़ा RSS समाचार लाने के लिए रिफ्रेश करें।"),
                    actionLabel = bi(language, "Refresh", "रिफ्रेश करें"),
                    onAction = onRefresh,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        } else {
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
