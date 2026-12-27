package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.SoundAndVoiceManager
import com.example.data.AppDatabase
import com.example.data.PlayZoneGame
import com.example.data.PlayZoneRepository
import com.example.data.StudentProfile
import com.example.data.UiState
import com.example.i18n.AppLanguage
import com.example.i18n.LanguagePreferenceStore
import com.example.i18n.LocalAppLanguage
import com.example.i18n.tr
import com.example.ui.GamePlayScreen
import com.example.ui.LocalNavHistoryController
import com.example.ui.LocalSubNavRegistrar
import com.example.ui.NavHistoryController
import com.example.ui.ParentDashboardScreen
import com.example.ui.PlayZoneHomeScreen
import com.example.ui.PlayZoneViewModel
import com.example.ui.RewardsScreen
import com.example.ui.SchoolDashboardScreen
import com.example.ui.SubNavHandler
import com.example.ui.theme.LiquidGlassBackdrop
import com.example.ui.theme.MySmartSchoolTheme
import com.example.ui.theme.ThemeMode
import com.example.update.AppUpdateManager
import com.example.update.UpdateCheckResult

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartSchoolApp()
        }
    }
}

private enum class MainTab(
    val labelNe: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    SCHOOL("विद्यालय", "School", Icons.Filled.School, Icons.Outlined.School, "nav_tab_school"),
    PLAY_ZONE("खेल", "Games", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_tab_play_zone"),
    REWARDS("उपलब्धि", "Badges", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_tab_rewards"),
    PARENT("प्रोफाइल", "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_tab_parent");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else labelNe
}

private sealed interface NavEntry {
    data class Tab(val tab: MainTab) : NavEntry
    data class Game(val game: PlayZoneGame) : NavEntry
}

@Composable
private fun SmartSchoolApp() {
    val context = LocalContext.current

    val viewModel: PlayZoneViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = AppDatabase.getInstance(app)
                PlayZoneViewModel(
                    repository = PlayZoneRepository(db.playZoneDao())
                )
            }
        }
    )

    val audioManager = remember(context) { SoundAndVoiceManager(context) }
    DisposableEffect(audioManager) {
        onDispose { audioManager.release() }
    }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val parentAnalytics by viewModel.parentAnalytics.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedDifficulty by viewModel.selectedDifficulty.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val newlyUnlockedBadges by viewModel.newlyUnlockedBadges.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val voiceStatusNe by audioManager.voiceStatusNe.collectAsStateWithLifecycle()

    var navHistory by remember { mutableStateOf<List<NavEntry>>(listOf(NavEntry.Tab(MainTab.SCHOOL))) }
    var navIndex by remember { mutableIntStateOf(0) }
    var subNavHandler by remember { mutableStateOf<SubNavHandler?>(null) }

    val safeIndex = navIndex.coerceIn(0, (navHistory.size - 1).coerceAtLeast(0))
    val currentEntry = navHistory[safeIndex]
    val activeGame = (currentEntry as? NavEntry.Game)?.game
    val activeTab = (currentEntry as? NavEntry.Tab)?.tab
        ?: navHistory.take(safeIndex + 1).filterIsInstance<NavEntry.Tab>().lastOrNull()?.tab
        ?: MainTab.SCHOOL

    val navigateTo: (NavEntry) -> Unit = { entry ->
        val cur = navHistory[safeIndex]
        if (cur != entry) {
            val appended = navHistory.take(safeIndex + 1) + entry
            val trimmed = if (appended.size > 40) appended.takeLast(40) else appended
            navHistory = trimmed
            navIndex = trimmed.lastIndex
            subNavHandler = null
        }
    }

    val goBack: () -> Unit = {
        val sub = subNavHandler
        if (sub != null && sub.canSubBack && sub.onSubBack()) {
            // Consumed by in-screen step (e.g., Ludo Board -> Ludo Setup)
        } else if (navIndex > 0) {
            subNavHandler = null
            navIndex = (navIndex - 1).coerceAtLeast(0)
        }
    }

    val goForward: () -> Unit = {
        val sub = subNavHandler
        if (sub != null && sub.canSubForward && sub.onSubForward()) {
            // Consumed by in-screen step (e.g., Ludo Setup -> Ludo Board)
        } else if (navIndex < navHistory.lastIndex) {
            subNavHandler = null
            navIndex = (navIndex + 1).coerceAtMost(navHistory.lastIndex)
        }
    }

    val canGoBack = (subNavHandler?.canSubBack == true) || safeIndex > 0
    val canGoForward = (subNavHandler?.canSubForward == true) || safeIndex < navHistory.lastIndex

    BackHandler(enabled = canGoBack) {
        goBack()
    }

    val navController = remember(canGoBack, canGoForward, goBack, goForward) {
        NavHistoryController(
            canGoBack = canGoBack,
            canGoForward = canGoForward,
            onBack = goBack,
            onForward = goForward
        )
    }

    var updateDialogDismissed by remember { mutableStateOf(false) }
    var appLanguage by remember { mutableStateOf(LanguagePreferenceStore.load(context)) }
    val snackbarHostState = remember { SnackbarHostState() }

    val toggleLanguage: () -> Unit = {
        val next = appLanguage.toggled()
        appLanguage = next
        LanguagePreferenceStore.save(context, next)
    }

    val studentProfile = (profileState as? UiState.Success)?.data ?: StudentProfile()
    val themeMode = ThemeMode.fromCode(studentProfile.themeMode)
    val isDarkNow = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    LaunchedEffect(studentProfile.voiceEnabled, studentProfile.soundEnabled) {
        audioManager.voiceEnabled = studentProfile.voiceEnabled
        audioManager.soundEnabled = studentProfile.soundEnabled
    }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    CompositionLocalProvider(
        LocalAppLanguage provides appLanguage,
        LocalNavHistoryController provides navController,
        LocalSubNavRegistrar provides { handler -> subNavHandler = handler }
    ) {
        MySmartSchoolTheme(themeMode = themeMode) {
            LiquidGlassBackdrop(modifier = Modifier.fillMaxSize()) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.displayCutout)
                ) {
                    val useRail = maxWidth >= 700.dp

                    if (activeGame != null) {
                        val playing = activeGame
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .navigationBarsPadding()
                        ) {
                            GamePlayScreen(
                                game = playing,
                                difficulty = selectedDifficulty,
                                language = appLanguage,
                                onToggleLanguage = toggleLanguage,
                                audio = audioManager,
                                newlyUnlockedBadges = newlyUnlockedBadges,
                                onBack = goBack,
                                onGameCompleted = { sessionId, score, total, duration ->
                                    viewModel.saveGameResult(
                                        sessionId = sessionId,
                                        game = playing,
                                        difficulty = selectedDifficulty,
                                        score = score,
                                        totalQuestions = total,
                                        durationSeconds = duration
                                    )
                                },
                                onClearNewBadges = { viewModel.clearNewlyUnlockedBadges() }
                            )
                        }
                    } else {
                        Scaffold(
                            containerColor = Color.Transparent,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            bottomBar = {
                                if (!useRail) {
                                    DockedLiquidBottomBar(
                                        activeTab = activeTab,
                                        language = appLanguage,
                                        isDark = isDarkNow,
                                        onSelectTab = { navigateTo(NavEntry.Tab(it)) }
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = innerPadding.calculateBottomPadding())
                            ) {
                                if (useRail) {
                                    DockedLiquidNavRail(
                                        activeTab = activeTab,
                                        language = appLanguage,
                                        isDark = isDarkNow,
                                        onSelectTab = { navigateTo(NavEntry.Tab(it)) }
                                    )
                                }

                                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                    when (val state = profileState) {
                                        UiState.Loading -> {
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CircularProgressIndicator()
                                            }
                                        }

                                        is UiState.Error -> {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(24.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = state.message,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }

                                        is UiState.Success -> {
                                            Crossfade(
                                                targetState = activeTab,
                                                animationSpec = tween(durationMillis = 100),
                                                label = "tab_crossfade"
                                            ) { tab ->
                                                when (tab) {
                                                    MainTab.SCHOOL -> SchoolDashboardScreen(
                                                        profile = state.data,
                                                        todayDate = viewModel.todayDate(),
                                                        isDarkNow = isDarkNow,
                                                        language = appLanguage,
                                                        onToggleLanguage = toggleLanguage,
                                                        onToggleDarkMode = {
                                                            val nextMode = if (isDarkNow) ThemeMode.LIGHT else ThemeMode.DARK
                                                            viewModel.setThemeMode(nextMode.code)
                                                        },
                                                        onOpenPlayZone = { navigateTo(NavEntry.Tab(MainTab.PLAY_ZONE)) },
                                                        onStartGame = { game -> navigateTo(NavEntry.Game(game)) },
                                                        onCompleteLesson = { lessonId ->
                                                            audioManager.playCelebrationSound()
                                                            viewModel.markLessonCompleted(lessonId)
                                                        },
                                                        onOpenRewards = { navigateTo(NavEntry.Tab(MainTab.REWARDS)) }
                                                    )

                                                    MainTab.PLAY_ZONE -> PlayZoneHomeScreen(
                                                        profile = state.data,
                                                        language = appLanguage,
                                                        onToggleLanguage = toggleLanguage,
                                                        selectedCategory = selectedCategory,
                                                        selectedDifficulty = selectedDifficulty,
                                                        onCategorySelected = { viewModel.setCategoryFilter(it) },
                                                        onDifficultySelected = { viewModel.setDifficulty(it) },
                                                        onStartGame = { game -> navigateTo(NavEntry.Game(game)) }
                                                    )

                                                    MainTab.REWARDS -> RewardsScreen(
                                                        profile = state.data,
                                                        language = appLanguage,
                                                        onToggleLanguage = toggleLanguage,
                                                        todayDate = viewModel.todayDate(),
                                                        onPlayNow = { navigateTo(NavEntry.Tab(MainTab.PLAY_ZONE)) }
                                                    )

                                                    MainTab.PARENT -> ParentDashboardScreen(
                                                        profile = state.data,
                                                        language = appLanguage,
                                                        onToggleLanguage = toggleLanguage,
                                                        analytics = parentAnalytics,
                                                        updateState = updateState,
                                                        voiceStatusNe = voiceStatusNe,
                                                        onTestVoice = { audioManager.testVoice() },
                                                        onUpdateSettings = { name, grade, avatar, voice, sound ->
                                                            viewModel.updateSettings(name, grade, avatar, voice, sound)
                                                        },
                                                        onSetThemeMode = { mode -> viewModel.setThemeMode(mode) },
                                                        onSaveUpdateSettings = { enabled, feedUrl ->
                                                            viewModel.saveAutoUpdateSettings(enabled, feedUrl)
                                                        },
                                                        onCheckForUpdates = { feedUrl ->
                                                            updateDialogDismissed = false
                                                            viewModel.checkForUpdates(feedUrl)
                                                        },
                                                        onResetProgress = { viewModel.resetProgress() }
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

            val availableUpdate = (updateState as? UpdateCheckResult.UpdateAvailable)?.release
            if (availableUpdate != null && !updateDialogDismissed) {
                AlertDialog(
                    onDismissRequest = { if (!availableUpdate.isMandatory) updateDialogDismissed = true },
                    title = {
                        Text(
                            tr(
                                "🎉 नयाँ अपडेट उपलब्ध: v${availableUpdate.versionName}",
                                "🎉 New Update Available: v${availableUpdate.versionName}"
                            )
                        )
                    },
                    text = {
                        Text(
                            "${availableUpdate.releaseNotesNe}\n\n${tr("स्रोत", "Source")}: ${availableUpdate.sourceLabel}"
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                AppUpdateManager.startUpdateDownloadOrOpen(context, availableUpdate)
                                if (!availableUpdate.isMandatory) updateDialogDismissed = true
                            }
                        ) {
                            Text(
                                if (availableUpdate.isApkDirect) tr("APK डाउनलोड गर्नुहोस्", "Download APK")
                                else tr("खोल्नुहोस्", "Open")
                            )
                        }
                    },
                    dismissButton = if (!availableUpdate.isMandatory) {
                        {
                            OutlinedButton(onClick = { updateDialogDismissed = true }) {
                                Text(tr("पछि", "Later"))
                            }
                        }
                    } else null
                )
            }
        }
    }
}

/**
 * Flush, zero-gap docked edge-to-edge Liquid Glass bottom bar for phones.
 * Extends seamlessly under the system navigation bar inset with no floating dead gaps.
 */
@Composable
private fun DockedLiquidBottomBar(
    activeTab: MainTab,
    language: AppLanguage,
    isDark: Boolean,
    onSelectTab: (MainTab) -> Unit,
) {
    val barBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xE8241432), Color(0xF5190D24)))
    } else {
        Brush.verticalGradient(listOf(Color(0xEBFFF4F9), Color(0xF5F3DFEB)))
    }
    val rimColor = if (isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.90f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(barBrush)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 1.dp, color = rimColor)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == activeTab
                val activeColor = MaterialTheme.colorScheme.primary
                val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant
                val pillBg = if (selected) activeColor.copy(alpha = if (isDark) 0.28f else 0.14f) else Color.Transparent

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag(tab.tag)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 36.dp),
                            onClick = { onSelectTab(tab) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(pillBg)
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label(language),
                                tint = if (selected) activeColor else inactiveColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label(language),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) activeColor else inactiveColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Flush, zero-gap docked Liquid Glass side rail for tablets and Chromebooks (>= 700.dp wide).
 */
@Composable
private fun DockedLiquidNavRail(
    activeTab: MainTab,
    language: AppLanguage,
    isDark: Boolean,
    onSelectTab: (MainTab) -> Unit,
) {
    val railBrush = if (isDark) {
        Brush.horizontalGradient(listOf(Color(0xF51A0E26), Color(0xE8241432)))
    } else {
        Brush.horizontalGradient(listOf(Color(0xF5F3DFEB), Color(0xEBFFF4F9)))
    }
    val rimColor = if (isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.90f)

    Row(modifier = Modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(84.dp)
                .fillMaxHeight()
                .background(railBrush)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            MainTab.entries.forEach { tab ->
                val selected = tab == activeTab
                val activeColor = MaterialTheme.colorScheme.primary
                val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant
                val pillBg = if (selected) activeColor.copy(alpha = if (isDark) 0.30f else 0.16f) else Color.Transparent

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(pillBg)
                        .then(
                            if (selected) Modifier.border(
                                1.dp,
                                activeColor.copy(alpha = 0.35f),
                                RoundedCornerShape(18.dp)
                            ) else Modifier
                        )
                        .testTag(tab.tag)
                        .clickable { onSelectTab(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label(language),
                        tint = if (selected) activeColor else inactiveColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = tab.label(language),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) activeColor else inactiveColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        VerticalDivider(thickness = 1.dp, color = rimColor)
    }
}
