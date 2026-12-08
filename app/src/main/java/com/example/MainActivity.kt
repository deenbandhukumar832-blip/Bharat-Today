package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.AppLanguage
import com.example.ui.components.SiyaMiniPlayerBar
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.ArticleReaderScreen
import com.example.ui.screens.BiharNewsScreen
import com.example.ui.screens.DailyBriefScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegionFeedScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.BharatTodayTheme
import com.example.ui.viewmodel.BharatTodayViewModel
import com.example.util.BreakingNewsNotifier
import com.example.util.bi

private const val ROUTE_HOME = "home"
private const val ROUTE_INDIA = "india"
private const val ROUTE_WORLD = "world"
private const val ROUTE_EXPLORE = "explore"
private const val ROUTE_PROFILE = "profile"
private const val ROUTE_BIHAR = "bihar"
private const val ROUTE_DAILY_BRIEF = "daily_brief"
private const val ROUTE_SEARCH = "search"
private const val ROUTE_ASSISTANT = "assistant"
private const val ROUTE_ADMIN = "admin"
private const val ROUTE_READER = "reader/{articleId}"

private data class TopLevelTab(
    val route: String,
    val labelEn: String,
    val labelHi: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

private val TOP_LEVEL_TABS = listOf(
    TopLevelTab(ROUTE_HOME, "Home", "होम", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    TopLevelTab(ROUTE_INDIA, "India", "भारत", Icons.Filled.Flag, Icons.Outlined.Flag, "nav_india"),
    TopLevelTab(ROUTE_WORLD, "World", "विश्व", Icons.Filled.Public, Icons.Outlined.Public, "nav_world"),
    TopLevelTab(ROUTE_EXPLORE, "Explore", "एक्सप्लोर", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_explore"),
    TopLevelTab(ROUTE_PROFILE, "Profile", "प्रोफ़ाइल", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
)

class MainActivity : ComponentActivity() {
    private val viewModel: BharatTodayViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent(intent)

        setContent {
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            BharatTodayTheme(
                themeMode = prefs.themeMode,
                isHindi = prefs.language == AppLanguage.HINDI,
                fontScale = prefs.fontScale,
            ) {
                BharatTodayApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val articleId = intent?.getStringExtra(BreakingNewsNotifier.EXTRA_ARTICLE_ID)
        if (!articleId.isNullOrBlank()) {
            viewModel.setPendingNotificationArticle(articleId)
        }
    }
}

@Composable
private fun BharatTodayApp(viewModel: BharatTodayViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val articles by viewModel.allArticles.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarkedArticles.collectAsStateWithLifecycle()
    val history by viewModel.readingHistory.collectAsStateWithLifecycle()
    val sources by viewModel.allSources.collectAsStateWithLifecycle()
    val syncLogs by viewModel.syncLogs.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val selectedHomeCat by viewModel.selectedHomeCategory.collectAsStateWithLifecycle()
    val selectedBiharDistrict by viewModel.selectedBiharDistrict.collectAsStateWithLifecycle()
    val searchFilters by viewModel.searchFilters.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val publishers by viewModel.availablePublishers.collectAsStateWithLifecycle()
    val dailyBrief by viewModel.dailyBriefSections.collectAsStateWithLifecycle()
    val analytics by viewModel.adminAnalytics.collectAsStateWithLifecycle()
    val summaryCache by viewModel.summaryCache.collectAsStateWithLifecycle()
    val loadingSummaryIds by viewModel.loadingSummaryIds.collectAsStateWithLifecycle()
    val credibilityCache by viewModel.credibilityCache.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val pendingArticleId by viewModel.pendingNotificationArticleId.collectAsStateWithLifecycle()

    LaunchedEffect(pendingArticleId) {
        val targetId = pendingArticleId
        if (!targetId.isNullOrBlank()) {
            viewModel.setPendingNotificationArticle(null)
            navController.navigate("reader/$targetId")
        }
    }

    val topLevelRouteSet = remember { TOP_LEVEL_TABS.map { it.route }.toSet() }
    val showTopLevelNav = currentRoute in topLevelRouteSet
    val lang = prefs.language

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail && showTopLevelNav) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    TOP_LEVEL_TABS.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopLevel(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = bi(lang, tab.labelEn, tab.labelHi),
                                )
                            },
                            label = { Text(bi(lang, tab.labelEn, tab.labelHi)) },
                            modifier = Modifier.testTag(tab.tag),
                        )
                    }
                }
            }

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    Column {
                        if (voiceState.hasActiveSession && showTopLevelNav) {
                            SiyaMiniPlayerBar(
                                voiceState = voiceState,
                                uiLanguage = lang,
                                onPause = viewModel::pauseSpeaking,
                                onResume = viewModel::resumeSpeaking,
                                onReplay = viewModel::replaySpeaking,
                                onStop = viewModel::stopSpeaking,
                                onOpenActive = {
                                    val activeId = voiceState.activeArticleId
                                    if (voiceState.isBulletin) {
                                        navController.navigate(ROUTE_DAILY_BRIEF)
                                    } else if (!activeId.isNullOrBlank()) {
                                        navController.navigate("reader/$activeId")
                                    }
                                }
                            )
                        }
                        if (!useNavRail && showTopLevelNav) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            ) {
                                TOP_LEVEL_TABS.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = bi(lang, tab.labelEn, tab.labelHi),
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = bi(lang, tab.labelEn, tab.labelHi),
                                                maxLines = 1,
                                            )
                                        },
                                        modifier = Modifier.testTag(tab.tag),
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (showTopLevelNav) innerPadding else androidx.compose.foundation.layout.PaddingValues(0.dp)),
                ) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            articles = articles,
                            preferences = prefs,
                            syncState = syncState,
                            selectedCategoryId = selectedHomeCat,
                            onSelectCategory = viewModel::selectHomeCategory,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onRefresh = { viewModel.refreshNews(selectedHomeCat) },
                            onDismissBanner = viewModel::clearSyncBanner,
                            onOpenSearch = { navController.navigate(ROUTE_SEARCH) },
                            onOpenArticle = { navController.navigate("reader/${it.id}") },
                            onToggleBookmark = viewModel::toggleBookmark,
                            onOpenDailyBrief = { navController.navigate(ROUTE_DAILY_BRIEF) },
                            isSiyaBulletinPlaying = voiceState.isBulletin && voiceState.isSpeaking,
                            onPlayDailyBulletin = {
                                if (voiceState.isBulletin && voiceState.isSpeaking) {
                                    viewModel.pauseSpeaking()
                                } else if (voiceState.isBulletin && voiceState.isPaused) {
                                    viewModel.resumeSpeaking()
                                } else {
                                    viewModel.playDailyBulletinWithSiya()
                                }
                            },
                            onOpenBihar = { navController.navigate(ROUTE_BIHAR) },
                            onOpenAssistant = { navController.navigate(ROUTE_ASSISTANT) },
                            onOpenIndia = { navigateTopLevel(ROUTE_INDIA) },
                            onOpenWorld = { navigateTopLevel(ROUTE_WORLD) },
                        )
                    }

                    composable(ROUTE_INDIA) {
                        RegionFeedScreen(
                            isIndia = true,
                            articles = articles,
                            language = lang,
                            isSyncing = syncState.isSyncing,
                            onRefresh = { viewModel.refreshNews() },
                            onOpenArticle = { navController.navigate("reader/${it.id}") },
                            onToggleBookmark = viewModel::toggleBookmark,
                            onOpenBiharSpecial = { navController.navigate(ROUTE_BIHAR) },
                        )
                    }

                    composable(ROUTE_WORLD) {
                        RegionFeedScreen(
                            isIndia = false,
                            articles = articles,
                            language = lang,
                            isSyncing = syncState.isSyncing,
                            onRefresh = { viewModel.refreshNews() },
                            onOpenArticle = { navController.navigate("reader/${it.id}") },
                            onToggleBookmark = viewModel::toggleBookmark,
                        )
                    }

                    composable(ROUTE_EXPLORE) {
                        ExploreScreen(
                            articles = articles,
                            language = lang,
                            onSelectCategory = { cat ->
                                if (cat.id == com.example.model.NewsCategory.BIHAR.id) {
                                    navController.navigate(ROUTE_BIHAR)
                                } else {
                                    viewModel.selectHomeCategory(cat.id)
                                    navigateTopLevel(ROUTE_HOME)
                                }
                            },
                            onOpenSearch = { navController.navigate(ROUTE_SEARCH) },
                            onOpenDailyBrief = { navController.navigate(ROUTE_DAILY_BRIEF) },
                            onOpenBihar = { navController.navigate(ROUTE_BIHAR) },
                            onOpenAssistant = { navController.navigate(ROUTE_ASSISTANT) },
                        )
                    }

                    composable(ROUTE_PROFILE) {
                        ProfileScreen(
                            preferences = prefs,
                            voiceState = voiceState,
                            bookmarkedArticles = bookmarks,
                            readingHistory = history,
                            onSetLanguage = viewModel::setLanguage,
                            onSetVoiceLanguageMode = viewModel::setVoiceLanguageMode,
                            onSetVoiceSpeed = viewModel::setVoiceSpeed,
                            onSetVoiceVolume = viewModel::setVoiceVolume,
                            onSetThemeMode = viewModel::setThemeMode,
                            onSetFontScale = viewModel::setFontScale,
                            onSetSyncInterval = viewModel::setSyncIntervalMinutes,
                            onSetNotificationsEnabled = viewModel::setNotificationsEnabled,
                            onSetBreakingOnly = viewModel::setBreakingAlertsOnly,
                            onTogglePreferredCategory = viewModel::togglePreferredCategory,
                            onUpdateProfile = viewModel::updateProfile,
                            onSendTestAlert = viewModel::sendTestBreakingNotification,
                            onOpenArticle = { navController.navigate("reader/${it.id}") },
                            onToggleBookmark = viewModel::toggleBookmark,
                            onOpenAdminDashboard = { navController.navigate(ROUTE_ADMIN) },
                        )
                    }

                    composable(ROUTE_BIHAR) {
                        BiharNewsScreen(
                            articles = articles,
                            selectedDistrictId = selectedBiharDistrict,
                            language = lang,
                            isSyncing = syncState.isSyncing,
                            onSelectDistrict = viewModel::selectBiharDistrict,
                            onRefreshBihar = { viewModel.refreshNews(com.example.model.NewsCategory.BIHAR.id) },
                            onBack = { navController.popBackStack() },
                            onOpenArticle = { navController.navigate("reader/${it.id}") },
                            onToggleBookmark = viewModel::toggleBookmark,
                        )
                    }

                    composable(ROUTE_DAILY_BRIEF) {
                        DailyBriefScreen(
                            sections = dailyBrief,
                            language = lang,
                            isSyncing = syncState.isSyncing,
                            voiceState = voiceState,
                            onPlayBulletin = viewModel::playDailyBulletinWithSiya,
                            onPauseBulletin = viewModel::pauseSpeaking,
                            onResumeBulletin = viewModel::resumeSpeaking,
                            onReplayBulletin = viewModel::replaySpeaking,
                            onStopBulletin = viewModel::stopSpeaking,
                            onRefresh = { viewModel.refreshNews() },
                            onBack = { navController.popBackStack() },
                            onOpenArticle = { navController.navigate("reader/${it.id}") },
                            onToggleBookmark = viewModel::toggleBookmark,
                        )
                    }

                    composable(ROUTE_SEARCH) {
                        SearchScreen(
                            filters = searchFilters,
                            results = searchResults,
                            publishers = publishers,
                            language = lang,
                            onUpdateFilters = viewModel::updateSearchFilters,
                            onResetFilters = viewModel::resetSearchFilters,
                            onBack = { navController.popBackStack() },
                            onOpenArticle = { navController.navigate("reader/${it.id}") },
                            onToggleBookmark = viewModel::toggleBookmark,
                        )
                    }

                    composable(
                        route = "$ROUTE_ASSISTANT?articleId={articleId}",
                        arguments = listOf(
                            navArgument("articleId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { entry ->
                        val focusedId = entry.arguments?.getString("articleId")
                        val focused = remember(articles, focusedId) {
                            focusedId?.let { id -> articles.firstOrNull { it.id == id } }
                        }
                        AiAssistantScreen(
                            messages = chatMessages,
                            isLoading = isChatLoading,
                            isLiveAiEnabled = viewModel.isLiveAiEnabled,
                            language = lang,
                            focusedArticle = focused,
                            onSendQuestion = viewModel::sendChatQuestion,
                            onClearChat = viewModel::clearChat,
                            onOpenArticleById = { id -> navController.navigate("reader/$id") },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(ROUTE_ASSISTANT) {
                        AiAssistantScreen(
                            messages = chatMessages,
                            isLoading = isChatLoading,
                            isLiveAiEnabled = viewModel.isLiveAiEnabled,
                            language = lang,
                            focusedArticle = null,
                            onSendQuestion = viewModel::sendChatQuestion,
                            onClearChat = viewModel::clearChat,
                            onOpenArticleById = { id -> navController.navigate("reader/$id") },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(
                        route = ROUTE_READER,
                        arguments = listOf(navArgument("articleId") { type = NavType.StringType })
                    ) { entry ->
                        val articleId = entry.arguments?.getString("articleId").orEmpty()
                        val article = remember(articles, bookmarks, articleId) {
                            articles.firstOrNull { it.id == articleId }
                                ?: bookmarks.firstOrNull { it.id == articleId }
                        }
                        val related = remember(article, articles) {
                            if (article != null) viewModel.getRelatedArticles(article) else emptyList()
                        }
                        ArticleReaderScreen(
                            article = article,
                            language = lang,
                            fontScale = prefs.fontScale,
                            summary = summaryCache[articleId],
                            isSummaryLoading = articleId in loadingSummaryIds,
                            credibility = credibilityCache[articleId],
                            relatedArticles = related,
                            voiceState = voiceState,
                            onBack = {
                                navController.popBackStack()
                            },
                            onOpened = viewModel::onArticleOpened,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onAdjustFontScale = viewModel::adjustFontScale,
                            onSpeakWithSiya = viewModel::speakArticleWithSiya,
                            onPauseSpeak = viewModel::pauseSpeaking,
                            onResumeSpeak = viewModel::resumeSpeaking,
                            onReplaySpeak = viewModel::replaySpeaking,
                            onStopSpeak = viewModel::stopSpeaking,
                            onVoiceLanguageChange = viewModel::setVoiceLanguageMode,
                            onVoiceStyleChange = viewModel::setVoiceStyle,
                            onVoiceSpeedChange = viewModel::setVoiceSpeed,
                            onVoiceVolumeChange = viewModel::setVoiceVolume,
                            onAskAiAboutArticle = { a ->
                                navController.navigate("$ROUTE_ASSISTANT?articleId=${a.id}")
                            },
                            onOpenRelated = { rel ->
                                navController.navigate("reader/${rel.id}")
                            },
                        )
                    }

                    composable(ROUTE_ADMIN) {
                        AdminDashboardScreen(
                            analytics = analytics,
                            sources = sources,
                            syncLogs = syncLogs,
                            isSyncing = syncState.isSyncing,
                            language = lang,
                            onSyncNow = { viewModel.refreshNews() },
                            onCleanDuplicates = viewModel::cleanDuplicates,
                            onAddSource = viewModel::addRssSource,
                            onToggleSource = viewModel::setSourceEnabled,
                            onDeleteSource = viewModel::deleteSource,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}
