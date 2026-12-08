package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AdminAnalytics
import com.example.model.AppLanguage
import com.example.model.NewsCategory
import com.example.model.RssSource
import com.example.model.SyncLog
import com.example.ui.components.SectionHeading
import com.example.util.bi
import com.example.util.formatShortDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    analytics: AdminAnalytics,
    sources: List<RssSource>,
    syncLogs: List<SyncLog>,
    isSyncing: Boolean,
    language: AppLanguage,
    onSyncNow: () -> Unit,
    onCleanDuplicates: ((Int) -> Unit) -> Unit,
    onAddSource: (name: String, url: String, categoryId: String, langCode: String, region: String, onResult: (Boolean, String) -> Unit) -> Unit,
    onToggleSource: (Long, Boolean) -> Unit,
    onDeleteSource: (Long) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Overview, 1 = Sources, 2 = Sync Logs
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("https://") }
        var selectedCat by remember { mutableStateOf(NewsCategory.INDIA.id) }
        var langCode by remember { mutableStateOf("en") }
        var region by remember { mutableStateOf("India") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(bi(language, "Add Verified RSS Feed", "नया RSS फ़ीड जोड़ें")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(bi(language, "Publisher / Feed Name", "प्रकाशक / फ़ीड का नाम")) },
                        singleLine = true,
                        modifier = Modifier.testTag("admin_add_name"),
                    )
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("RSS / Atom Feed URL") },
                        singleLine = true,
                        modifier = Modifier.testTag("admin_add_url"),
                    )
                    OutlinedTextField(
                        value = region,
                        onValueChange = { region = it },
                        label = { Text(bi(language, "Region Tag (India / Bihar / World)", "क्षेत्र (India / Bihar / World)")) },
                        singleLine = true,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = langCode == "en", onClick = { langCode = "en" }, label = { Text("English") })
                        FilterChip(selected = langCode == "hi", onClick = { langCode = "hi" }, label = { Text("हिंदी") })
                    }
                    Text(bi(language, "Category", "श्रेणी"), style = MaterialTheme.typography.labelSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(NewsCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedCat == cat.id,
                                onClick = { selectedCat = cat.id },
                                label = { Text(cat.title(language)) },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && url.isNotBlank()) {
                            onAddSource(name, url, selectedCat, langCode, region) { ok, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                if (ok) showAddDialog = false
                            }
                        }
                    },
                    modifier = Modifier.testTag("admin_confirm_add_btn"),
                ) {
                    Text(bi(language, "Add Source", "जोड़ें"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(bi(language, "Cancel", "रद्द करें"))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(bi(language, "Admin Dashboard", "एडमिन डैशबोर्ड")) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onSyncNow,
                        enabled = !isSyncing,
                        modifier = Modifier.testTag("admin_sync_btn"),
                    ) {
                        Icon(Icons.Filled.Sync, contentDescription = stringResource(R.string.cd_refresh))
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 1) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.testTag("admin_fab_add_source"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = bi(language, "Add RSS feed", "RSS फ़ीड जोड़ें"))
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isSyncing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(bi(language, "Analytics", "विश्लेषण")) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("${bi(language, "RSS Feeds", "RSS स्रोत")} (${sources.size})") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("${bi(language, "Logs", "लॉग्स")} (${syncLogs.size})") })
            }

            when (selectedTab) {
                0 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MetricCard(
                                label = bi(language, "Cached Articles", "कुल समाचार"),
                                value = analytics.totalArticles.toString(),
                                modifier = Modifier.weight(1f),
                            )
                            MetricCard(
                                label = bi(language, "Active RSS Feeds", "सक्रिय स्रोत"),
                                value = "${analytics.activeSources}/${analytics.totalSources}",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MetricCard(
                                label = bi(language, "Failed Feeds", "विफल स्रोत"),
                                value = analytics.failedSources.toString(),
                                isAlert = analytics.failedSources > 0,
                                modifier = Modifier.weight(1f),
                            )
                            MetricCard(
                                label = bi(language, "Dupes Filtered", "डुप्लीकेट हटे"),
                                value = analytics.totalDuplicatesRemoved.toString(),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = onSyncNow,
                                enabled = !isSyncing,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_run_sync_now"),
                            ) {
                                Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(bi(language, "Sync All Now", "अभी सिंक करें"))
                            }
                            OutlinedButton(
                                onClick = {
                                    onCleanDuplicates { removed ->
                                        Toast.makeText(
                                            context,
                                            bi(language, "Removed $removed duplicate articles", "$removed डुप्लीकेट लेख हटाए गए"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_dedupe_btn"),
                            ) {
                                Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(bi(language, "Deduplicate", "डुप्लीकेट हटाएँ"))
                            }
                        }
                    }
                    item {
                        SectionHeading(
                            title = bi(language, "Category Coverage", "श्रेणी-वार कवरेज"),
                            subtitle = bi(language, "Live article count across all 20 desks", "सभी 20 श्रेणियों में लाइव लेख संख्या"),
                        )
                    }
                    items(NewsCategory.entries) { cat ->
                        val count = analytics.categoryCounts[cat.id] ?: 0
                        val maxCount = (analytics.categoryCounts.values.maxOrNull() ?: 1).coerceAtLeast(1)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(cat.title(language), style = MaterialTheme.typography.bodySmall)
                                Text(count.toString(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(
                                progress = { (count.toFloat() / maxCount.toFloat()).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                            )
                        }
                    }
                }

                1 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(sources, key = { it.id }) { src ->
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                0.75.dp,
                                if (src.lastError != null) MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = src.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${NewsCategory.fromId(src.categoryId).title(language)} • ${src.languageCode.uppercase()} • ${src.regionTag}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Switch(
                                            checked = src.isEnabled,
                                            onCheckedChange = { onToggleSource(src.id, it) },
                                        )
                                        IconButton(onClick = { onDeleteSource(src.id) }) {
                                            Icon(
                                                imageVector = Icons.Filled.Delete,
                                                contentDescription = bi(language, "Remove source", "स्रोत हटाएँ"),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = src.feedUrl,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (src.lastError != null) {
                                    Text(
                                        text = "${bi(language, "Last error:", "त्रुटि:")} ${src.lastError}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                } else if (src.lastSuccessMillis != null) {
                                    Text(
                                        text = "${src.lastArticleCount} items • ${formatShortDate(src.lastSuccessMillis, language)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                    )
                                }
                            }
                        }
                    }
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (syncLogs.isEmpty()) {
                        item {
                            Text(
                                text = bi(language, "No sync logs recorded yet.", "अभी कोई सिंक लॉग नहीं है।"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        items(syncLogs, key = { it.id }) { log ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = if (log.succeeded) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = if (log.succeeded) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = log.sourceName,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = if (log.succeeded) {
                                                "+${log.articlesAdded} new • ${log.duplicatesSkipped} dupes • ${formatShortDate(log.timestampMillis, language)}"
                                            } else {
                                                "${log.errorMessage ?: "Failed"} • ${formatShortDate(log.timestampMillis, language)}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (log.succeeded) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    isAlert: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isAlert) MaterialTheme.colorScheme.error.copy(alpha = 0.09f)
            else MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(
            1.dp,
            if (isAlert) MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = if (isAlert) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
