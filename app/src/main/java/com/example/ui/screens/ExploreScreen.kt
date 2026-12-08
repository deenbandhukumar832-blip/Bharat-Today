package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.ui.components.SectionHeading
import com.example.util.bi

@Composable
fun ExploreScreen(
    articles: List<NewsArticle>,
    language: AppLanguage,
    onSelectCategory: (NewsCategory) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenDailyBrief: () -> Unit,
    onOpenBihar: () -> Unit,
    onOpenAssistant: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val categoryCounts = remember(articles) {
        articles.groupingBy { it.categoryId }.eachCount()
    }
    val categoryRows = remember { NewsCategory.entries.chunked(2) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = bi(language, "Explore & Desks", "एक्सप्लोर और श्रेणियाँ"),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = bi(language, "All 20 verified news categories, tools & special editions", "सभी 20 सत्यापित समाचार श्रेणियाँ और विशेष अनुभाग"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Quick-access feature tiles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FeatureTile(
                        title = bi(language, "Daily Report", "दैनिक रिपोर्ट"),
                        subtitle = bi(language, "Top briefs", "आज का सार"),
                        icon = Icons.Filled.Newspaper,
                        onClick = onOpenDailyBrief,
                        tag = "explore_daily_brief",
                        modifier = Modifier.weight(1f),
                    )
                    FeatureTile(
                        title = bi(language, "AI Assistant", "AI असिस्टेंट"),
                        subtitle = bi(language, "Ask & compare", "सवाल पूछें"),
                        icon = Icons.Filled.AutoAwesome,
                        onClick = onOpenAssistant,
                        tag = "explore_ai_assistant",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FeatureTile(
                        title = bi(language, "Bihar Special", "बिहार विशेष"),
                        subtitle = bi(language, "District desks", "ज़िला समाचार"),
                        icon = Icons.Filled.LocationOn,
                        onClick = onOpenBihar,
                        tag = "explore_bihar_special",
                        modifier = Modifier.weight(1f),
                    )
                    FeatureTile(
                        title = bi(language, "Adv. Search", "उन्नत खोज"),
                        subtitle = bi(language, "Filters & dates", "फ़िल्टर और तिथि"),
                        icon = Icons.Filled.Search,
                        onClick = onOpenSearch,
                        tag = "explore_adv_search",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        item {
            SectionHeading(
                title = bi(language, "All 20 News Categories", "सभी 20 समाचार श्रेणियाँ"),
                subtitle = bi(language, "Tap any desk to browse its dedicated RSS feed", "अपनी पसंद की श्रेणी का फ़ीड खोलें"),
            )
        }

        items(categoryRows) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { category ->
                    val count = categoryCounts[category.id] ?: 0
                    Card(
                        onClick = { onSelectCategory(category) },
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("explore_cat_${category.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = categoryIcon(category),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text(
                                        text = count.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                text = category.title(language),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun FeatureTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
        modifier = modifier.testTag(tag),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(24.dp),
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                    maxLines = 1,
                )
            }
        }
    }
}

private fun categoryIcon(category: NewsCategory): ImageVector = when (category) {
    NewsCategory.BREAKING -> Icons.Filled.NotificationsActive
    NewsCategory.INDIA -> Icons.Filled.Flag
    NewsCategory.WORLD -> Icons.Filled.Public
    NewsCategory.POLITICS -> Icons.Filled.Gavel
    NewsCategory.GOVERNMENT -> Icons.Filled.AccountBalance
    NewsCategory.BIHAR -> Icons.Filled.LocationOn
    NewsCategory.STATES -> Icons.Filled.LocationCity
    NewsCategory.EDUCATION -> Icons.Filled.School
    NewsCategory.SCI_TECH -> Icons.Filled.Biotech
    NewsCategory.BUSINESS -> Icons.Filled.BusinessCenter
    NewsCategory.SPORTS -> Icons.Filled.SportsSoccer
    NewsCategory.CRICKET -> Icons.Filled.SportsCricket
    NewsCategory.ENTERTAINMENT -> Icons.Filled.Movie
    NewsCategory.HEALTH -> Icons.Filled.HealthAndSafety
    NewsCategory.ENVIRONMENT -> Icons.Filled.Eco
    NewsCategory.INTERNATIONAL_RELATIONS -> Icons.Filled.Public
    NewsCategory.DEFENCE -> Icons.Filled.Security
    NewsCategory.EMPLOYMENT -> Icons.Filled.Work
    NewsCategory.CURRENT_AFFAIRS -> Icons.Filled.MenuBook
    NewsCategory.WEATHER -> Icons.Filled.Cloud
}
