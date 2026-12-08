package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.DateFilter
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.model.SearchFilters
import com.example.model.SortOption
import com.example.ui.components.CompactNewsCard
import com.example.ui.components.EmptyFeedState
import com.example.util.bi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    filters: SearchFilters,
    results: List<NewsArticle>,
    publishers: List<String>,
    language: AppLanguage,
    onUpdateFilters: ((SearchFilters) -> SearchFilters) -> Unit,
    onResetFilters: () -> Unit,
    onBack: () -> Unit,
    onOpenArticle: (NewsArticle) -> Unit,
    onToggleBookmark: (NewsArticle) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(bi(language, "Advanced Search", "उन्नत समाचार खोज")) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("search_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = onResetFilters,
                        modifier = Modifier.testTag("search_reset_btn"),
                    ) {
                        Text(bi(language, "Reset", "रीसेट"))
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = filters.query,
                        onValueChange = { q -> onUpdateFilters { it.copy(query = q) } },
                        label = { Text(bi(language, "Keywords or topic", "कीवर्ड या विषय")) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (filters.query.isNotEmpty()) {
                                IconButton(onClick = { onUpdateFilters { it.copy(query = "") } }) {
                                    Icon(Icons.Filled.Clear, contentDescription = bi(language, "Clear", "साफ़ करें"))
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_keyword_input"),
                    )

                    OutlinedTextField(
                        value = filters.locationQuery,
                        onValueChange = { loc -> onUpdateFilters { it.copy(locationQuery = loc) } },
                        label = { Text(bi(language, "Country, State or City (e.g. Patna, Delhi)", "देश, राज्य या शहर (जैसे पटना, दिल्ली)")) },
                        leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                        trailingIcon = {
                            if (filters.locationQuery.isNotEmpty()) {
                                IconButton(onClick = { onUpdateFilters { it.copy(locationQuery = "") } }) {
                                    Icon(Icons.Filled.Clear, contentDescription = bi(language, "Clear", "साफ़ करें"))
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_location_input"),
                    )
                }
            }

            // Sort options
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = bi(language, "Sort & Date Range", "क्रम और तिथि"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(SortOption.entries) { option ->
                            FilterChip(
                                selected = filters.sortBy == option,
                                onClick = { onUpdateFilters { it.copy(sortBy = option) } },
                                label = { Text(if (language == AppLanguage.HINDI) option.labelHi else option.labelEn) },
                                modifier = Modifier.testTag("search_sort_${option.name.lowercase()}"),
                            )
                        }
                        items(DateFilter.entries) { df ->
                            FilterChip(
                                selected = filters.dateFilter == df,
                                onClick = { onUpdateFilters { it.copy(dateFilter = df) } },
                                label = { Text(if (language == AppLanguage.HINDI) df.labelHi else df.labelEn) },
                                modifier = Modifier.testTag("search_date_${df.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            // Category filter
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = bi(language, "Category", "श्रेणी"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            FilterChip(
                                selected = filters.categoryId == null,
                                onClick = { onUpdateFilters { it.copy(categoryId = null) } },
                                label = { Text(bi(language, "All Categories", "सभी श्रेणियाँ")) },
                            )
                        }
                        items(NewsCategory.entries, key = { it.id }) { cat ->
                            FilterChip(
                                selected = filters.categoryId == cat.id,
                                onClick = { onUpdateFilters { it.copy(categoryId = cat.id) } },
                                label = { Text(cat.title(language)) },
                            )
                        }
                    }
                }
            }

            // Publisher filter
            if (publishers.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = bi(language, "Publisher", "प्रकाशक"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            item {
                                FilterChip(
                                    selected = filters.publisher == null,
                                    onClick = { onUpdateFilters { it.copy(publisher = null) } },
                                    label = { Text(bi(language, "All Publishers", "सभी प्रकाशक")) },
                                )
                            }
                            items(publishers.take(25)) { pub ->
                                FilterChip(
                                    selected = filters.publisher == pub,
                                    onClick = { onUpdateFilters { it.copy(publisher = pub) } },
                                    label = { Text(pub) },
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${results.size} " + bi(language, "matching articles", "मेल खाते लेख"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            if (results.isEmpty()) {
                item {
                    EmptyFeedState(
                        title = bi(language, "No matching stories found", "कोई मेल खाता समाचार नहीं मिला"),
                        subtitle = bi(language, "Try broadening your keyword, location, date range, or publisher filters.", "कृपया कीवर्ड, स्थान, तिथि या प्रकाशक फ़िल्टर बदलकर देखें।"),
                        actionLabel = bi(language, "Clear Filters", "फ़िल्टर हटाएँ"),
                        onAction = onResetFilters,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            } else {
                items(results.take(80), key = { it.id }) { article ->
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
