package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.model.ThemeMode
import com.example.model.UserPreferences
import com.example.ui.components.CompactNewsCard
import com.example.ui.components.SectionHeading
import com.example.ui.components.SiyaAnchorAvatar
import com.example.util.AnchorVoiceLanguage
import com.example.util.BreakingNewsNotifier
import com.example.util.VoiceState
import com.example.util.bi
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    preferences: UserPreferences,
    voiceState: VoiceState,
    bookmarkedArticles: List<NewsArticle>,
    readingHistory: List<NewsArticle>,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetVoiceLanguageMode: (AnchorVoiceLanguage) -> Unit,
    onSetVoiceSpeed: (Float) -> Unit,
    onSetVoiceVolume: (Float) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetSyncInterval: (Int) -> Unit,
    onSetNotificationsEnabled: (Boolean) -> Unit,
    onSetBreakingOnly: (Boolean) -> Unit,
    onTogglePreferredCategory: (String) -> Unit,
    onUpdateProfile: (String, Boolean) -> Unit,
    onSendTestAlert: () -> Boolean,
    onOpenArticle: (NewsArticle) -> Unit,
    onToggleBookmark: (NewsArticle) -> Unit,
    onOpenAdminDashboard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lang = preferences.language
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Settings, 1 = Saved, 2 = History
    var showEditNameDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSetNotificationsEnabled(true)
            Toast.makeText(
                context,
                bi(lang, "Breaking news alerts enabled", "ब्रेकिंग न्यूज़ अलर्ट सक्षम किए गए"),
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(
                context,
                bi(lang, "Notification permission denied", "नोटिफ़िकेशन अनुमति अस्वीकृत"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    if (showEditNameDialog) {
        var nameInput by remember { mutableStateOf(if (preferences.isGuest) "" else preferences.displayName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text(bi(lang, "Local Reader Profile", "स्थानीय पाठक प्रोफ़ाइल")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = bi(
                            lang,
                            "Stored privately on this device. Cloud account sync requires enabling Firebase.",
                            "यह इस डिवाइस पर सुरक्षित सहेजा जाता है। क्लाउड सिंक के लिए Firebase सक्षम करना आवश्यक है।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text(bi(lang, "Display Name", "आपका नाम")) },
                        singleLine = true,
                        modifier = Modifier.testTag("profile_name_input"),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameInput.isBlank()) {
                            onUpdateProfile("Guest Reader", true)
                        } else {
                            onUpdateProfile(nameInput, false)
                        }
                        showEditNameDialog = false
                    },
                    modifier = Modifier.testTag("profile_save_name_btn"),
                ) {
                    Text(bi(lang, "Save", "सहेजें"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text(bi(lang, "Cancel", "रद्द करें"))
                }
            }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Profile Header
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(52.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(12.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = preferences.displayName,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = if (preferences.isGuest) {
                            bi(lang, "Guest Browsing • Local Device Storage", "अतिथि मोड • स्थानीय डिवाइस स्टोरेज")
                        } else {
                            bi(lang, "Local Profile • Offline Ready", "स्थानीय प्रोफ़ाइल • ऑफ़लाइन उपलब्ध")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = { showEditNameDialog = true },
                    modifier = Modifier.testTag("profile_edit_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = bi(lang, "Edit profile", "प्रोफ़ाइल संपादित करें"),
                    )
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(bi(lang, "Settings", "सेटिंग्स")) },
                modifier = Modifier.testTag("profile_tab_settings"),
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("${bi(lang, "Saved", "सहेजे गए")} (${bookmarkedArticles.size})") },
                icon = { Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("profile_tab_saved"),
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("${bi(lang, "History", "इतिहास")} (${readingHistory.size})") },
                icon = { Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("profile_tab_history"),
            )
        }

        when (selectedTab) {
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Language
                item {
                    SectionHeading(title = bi(lang, "App & Summary Language", "ऐप और सारांश भाषा"))
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppLanguage.entries.forEach { option ->
                            FilterChip(
                                selected = preferences.language == option,
                                onClick = { onSetLanguage(option) },
                                label = { Text(if (option == AppLanguage.HINDI) "हिंदी (Hindi)" else "English") },
                                modifier = Modifier.testTag("pref_lang_${option.code}"),
                            )
                        }
                    }
                }

                // SIYA AI Virtual News Anchor Voice Settings
                item {
                    SectionHeading(
                        title = bi(lang, "SIYA • AI Female Anchor Voice", "सिया • AI न्यूज़ एंकर आवाज़"),
                        subtitle = bi(lang, "AI-generated virtual presenter (original persona)", "AI-जनित वर्चुअल न्यूज़ एंकर (मौलिक पात्र)"),
                    )
                    Spacer(Modifier.height(10.dp))
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                SiyaAnchorAvatar(isSpeaking = voiceState.isSpeaking, size = 44.dp)
                                Column {
                                    Text(
                                        text = bi(lang, "Hindi: ${voiceState.selectedHindiVoiceLabel}", "हिंदी: ${voiceState.selectedHindiVoiceLabel}"),
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                    Text(
                                        text = bi(lang, "English: ${voiceState.selectedEnglishVoiceLabel}", "अंग्रेज़ी: ${voiceState.selectedEnglishVoiceLabel}"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Text(
                                text = bi(lang, "Default Reading Language", "डिफ़ॉल्ट पठन भाषा"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AnchorVoiceLanguage.entries.forEach { mode ->
                                    FilterChip(
                                        selected = voiceState.languageMode == mode,
                                        onClick = { onSetVoiceLanguageMode(mode) },
                                        label = { Text(mode.label(lang)) },
                                    )
                                }
                            }
                            Text(
                                text = "${bi(lang, "Speech Speed:", "बोलने की गति:")} ${"%.2g".format(voiceState.speed)}x",
                                style = MaterialTheme.typography.labelSmall,
                            )
                            Slider(
                                value = voiceState.speed,
                                onValueChange = onSetVoiceSpeed,
                                valueRange = 0.75f..1.5f,
                                steps = 5,
                            )
                            Text(
                                text = "${bi(lang, "Anchor Volume:", "एंकर वॉल्यूम:")} ${(voiceState.volume * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                            )
                            Slider(
                                value = voiceState.volume,
                                onValueChange = onSetVoiceVolume,
                                valueRange = 0f..1f,
                            )
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
                                    }.onFailure {
                                        Toast.makeText(
                                            context,
                                            bi(lang, "Open device Settings > Accessibility > Text-to-speech", "डिवाइस सेटिंग्स > टेक्स्ट-टू-स्पीच खोलें"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                modifier = Modifier.testTag("pref_open_tts_settings_btn"),
                            ) {
                                Text(bi(lang, "Manage Device Neural TTS Voices", "डिवाइस न्यूरल TTS वॉइस प्रबंधित करें"))
                            }
                        }
                    }
                }

                // Theme & Font size
                item {
                    SectionHeading(title = bi(lang, "Appearance & Reading Size", "थीम और फ़ॉन्ट आकार"))
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = preferences.themeMode == mode,
                                onClick = { onSetThemeMode(mode) },
                                label = { Text(if (lang == AppLanguage.HINDI) mode.labelHi else mode.labelEn) },
                                modifier = Modifier.testTag("pref_theme_${mode.name.lowercase()}"),
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "${bi(lang, "Text Size:", "अक्षर आकार:")} ${(preferences.fontScale * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Slider(
                        value = preferences.fontScale,
                        onValueChange = onSetFontScale,
                        valueRange = 0.85f..1.35f,
                        steps = 4,
                        modifier = Modifier.testTag("pref_font_slider"),
                    )
                }

                // Notifications & Auto-update
                item {
                    SectionHeading(title = bi(lang, "Notifications & Auto-Updates", "नोटिफ़िकेशन और ऑटो-अपडेट"))
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bi(lang, "Breaking News Alerts", "ब्रेकिंग न्यूज़ अलर्ट"), style = MaterialTheme.typography.bodyLarge)
                            Text(
                                bi(lang, "Notify when verified breaking stories arrive", "सत्यापित ब्रेकिंग खबर आने पर सूचना दें"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = preferences.notificationsEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !BreakingNewsNotifier.canPostNotifications(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onSetNotificationsEnabled(enable)
                                }
                            },
                            modifier = Modifier.testTag("pref_notif_switch"),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(bi(lang, "Verified breaking stories only", "केवल सत्यापित ब्रेकिंग खबरें"), style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = preferences.breakingAlertsOnly,
                            onCheckedChange = onSetBreakingOnly,
                            enabled = preferences.notificationsEnabled,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !BreakingNewsNotifier.canPostNotifications(context)
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                val posted = onSendTestAlert()
                                Toast.makeText(
                                    context,
                                    if (posted) bi(lang, "Alert sent for latest live headline", "ताज़ा हेडलाइन का अलर्ट भेजा गया")
                                    else bi(lang, "Load RSS articles first to send an alert", "अलर्ट भेजने से पहले RSS समाचार लोड करें"),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        modifier = Modifier.testTag("pref_test_alert_btn"),
                    ) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(bi(lang, "Send Latest Headline Alert", "ताज़ा हेडलाइन अलर्ट भेजें"))
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = bi(lang, "Auto-refresh interval", "स्वचालित रिफ्रेश अंतराल"),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10, 15, 30, 60).forEach { min ->
                            FilterChip(
                                selected = preferences.syncIntervalMinutes == min,
                                onClick = { onSetSyncInterval(min) },
                                label = { Text("${min}m") },
                                modifier = Modifier.testTag("pref_interval_$min"),
                            )
                        }
                    }
                }

                // Preferred categories
                item {
                    SectionHeading(
                        title = bi(lang, "Preferred Categories", "पसंदीदा श्रेणियाँ"),
                        subtitle = bi(lang, "Personalizes your Recommended For You feed", "आपके होम फ़ीड को व्यक्तिगत बनाता है"),
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        NewsCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = cat.id in preferences.preferredCategoryIds,
                                onClick = { onTogglePreferredCategory(cat.id) },
                                label = { Text(cat.title(lang)) },
                            )
                        }
                    }
                }

                // Admin Dashboard Entry
                item {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onOpenAdminDashboard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("open_admin_dashboard_btn"),
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(bi(lang, "Open Administrator Dashboard", "एडमिन डैशबोर्ड खोलें"))
                    }
                }
            }

            1 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (bookmarkedArticles.isEmpty()) {
                    item {
                        Text(
                            text = bi(
                                lang,
                                "No bookmarked articles yet. Tap the bookmark icon on any story to save it for offline reading.",
                                "अभी कोई सहेजा गया लेख नहीं है। ऑफ़लाइन पढ़ने के लिए किसी भी खबर पर बुकमार्क आइकन दबाएं।"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp),
                        )
                    }
                } else {
                    items(bookmarkedArticles, key = { it.id }) { article ->
                        CompactNewsCard(
                            article = article,
                            language = lang,
                            onClick = { onOpenArticle(article) },
                            onBookmarkClick = { onToggleBookmark(article) },
                        )
                    }
                }
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (readingHistory.isEmpty()) {
                    item {
                        Text(
                            text = bi(lang, "No reading history yet.", "अभी कोई पठन इतिहास नहीं है।"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp),
                        )
                    }
                } else {
                    items(readingHistory, key = { it.id }) { article ->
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
    }
}
