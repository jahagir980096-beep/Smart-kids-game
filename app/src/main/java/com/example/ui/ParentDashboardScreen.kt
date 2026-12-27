package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.GameCategory
import com.example.data.GameDifficulty
import com.example.data.ParentAnalytics
import com.example.data.StudentProfile
import com.example.games.GameQuestionGenerator.toNepaliNumber
import com.example.i18n.AppLanguage
import com.example.i18n.LanguageToggleChip
import com.example.i18n.localizedNumber
import com.example.i18n.tr
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandPinkDark
import com.example.ui.theme.BrandPinkLight
import com.example.ui.theme.CoralPink
import com.example.ui.theme.FreshMint
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunYellow
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.liquidGlass
import com.example.ui.theme.liquidHeaderBrush
import com.example.update.AppUpdateManager
import com.example.update.UpdateCheckResult
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ParentDashboardScreen(
    profile: StudentProfile,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    analytics: ParentAnalytics,
    updateState: UpdateCheckResult,
    voiceStatusNe: String,
    onTestVoice: () -> Unit,
    onUpdateSettings: (name: String, grade: String, avatar: String, voice: Boolean, sound: Boolean) -> Unit,
    onSetThemeMode: (String) -> Unit,
    onSaveUpdateSettings: (enabled: Boolean, feedUrl: String) -> Unit,
    onCheckForUpdates: (String) -> Unit,
    onResetProgress: () -> Unit,
) {
    val isEn = language == AppLanguage.EN
    var showEditDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Flush Full-Width Seamless Liquid Glass Top Header (tap to scroll cleanly to top)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(liquidHeaderBrush())
                .clickable {
                    coroutineScope.launch { scrollState.animateScrollTo(0) }
                }
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavBackForwardButtons()
                    Text(
                        text = tr("प्रोफाइल", "Profile"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFF4F8),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    LanguageToggleChip(language = language, onToggle = onToggleLanguage)
                    Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.22f),
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("parent_edit_profile_button")
                                .clickable { showEditDialog = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = tr("विद्यार्थी विवरण सम्पादन", "Edit Student"),
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = tr("सम्पादन", "Edit"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                        }
                }

                Text(
                    text = tr(
                        "विद्यार्थी: ${profile.avatarEmoji} ${profile.studentName} (${profile.gradeLevel})",
                        "Student: ${profile.avatarEmoji} ${profile.studentName} (${profile.gradeLevel})"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 1
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(top = 10.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            // Key Parent Metrics: Learning Time, Accuracy, Sessions Completed
            run {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DashboardStatCard(
                        modifier = Modifier.weight(1f),
                        emoji = "⏱️",
                        value = formatLearningTime(analytics.totalLearningSeconds, isEn),
                        label = tr("सिकाइ समय", "Study Time"),
                        accent = SkyBlue
                    )
                    DashboardStatCard(
                        modifier = Modifier.weight(1f),
                        emoji = "🎯",
                        value = "${localizedNumber(analytics.overallAccuracyPercent)}%",
                        label = tr("खेल प्रदर्शन", "Accuracy"),
                        accent = FreshMint
                    )
                    DashboardStatCard(
                        modifier = Modifier.weight(1f),
                        emoji = "📋",
                        value = localizedNumber(analytics.totalSessions),
                        label = tr("पूरा गतिविधि", "Sessions"),
                        accent = BrandPink
                    )
                }
            }

            // Strong & Weak Subjects Analysis
            run {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .liquidGlass(
                                shape = RoundedCornerShape(22.dp),
                                tintColor = FreshMint.copy(alpha = 0.25f),
                                elevation = 5.dp,
                                strong = true
                            ),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.TrendingUp,
                                    contentDescription = tr("बलियो विषय", "Strongest Subject"),
                                    tint = FreshMint,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = tr("बलियो विषय", "Strongest"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            val strong = analytics.strongestSubject
                            if (strong != null) {
                                Text(
                                    text = "${strong.category.emoji} ${strong.category.titleNe}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "शुद्धता: ${toNepaliNumber(strong.accuracyPercent)}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                                )
                            } else {
                                Text(
                                    text = "अझै डाटा छैन",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .liquidGlass(
                                shape = RoundedCornerShape(22.dp),
                                tintColor = CoralPink.copy(alpha = 0.24f),
                                elevation = 5.dp,
                                strong = true
                            ),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.TrendingDown,
                                    contentDescription = tr("थप अभ्यास आवश्यक विषय", "Needs Practice"),
                                    tint = CoralPink,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = tr("थप अभ्यास", "Practice"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            val weak = analytics.weakestSubject
                            if (weak != null) {
                                Text(
                                    text = "${weak.category.emoji} ${weak.category.titleNe}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "शुद्धता: ${toNepaliNumber(weak.accuracyPercent)}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Text(
                                    text = "सबै विषय राम्रो छ!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Subject-Wise Progress Report
            run {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .liquidGlass(shape = RoundedCornerShape(24.dp), elevation = 5.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Assessment,
                                contentDescription = "प्रगति प्रतिवेदन",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = tr("विषयगत प्रगति प्रतिवेदन", "Subject Progress Report"),
                                style = MaterialTheme.typography.titleLarge
                            )
                        }

                        analytics.subjectBreakdown.forEach { subj ->
                            val color = categoryColor(subj.category)
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${subj.category.emoji} ${subj.category.titleNe}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = if (subj.sessionsCount > 0)
                                            "${toNepaliNumber(subj.sessionsCount)} खेल • ${toNepaliNumber(subj.accuracyPercent)}%"
                                        else "खेलेको छैन",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(5.dp))
                                LinearProgressIndicator(
                                    progress = { (subj.accuracyPercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = color,
                                    trackColor = color.copy(alpha = 0.16f),
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }

            // Audio & Voice Preferences
            run {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .liquidGlass(shape = RoundedCornerShape(22.dp), elevation = 5.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = tr("सिकाइ नियन्त्रण र सेटिङ", "Learning & Audio Settings"),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("नेपाली आवाज निर्देशन (Voice)", style = MaterialTheme.typography.bodyLarge)
                                Text("प्रश्न र प्रोत्साहन नेपालीमा बोल्छ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = profile.voiceEnabled,
                                onCheckedChange = { enabled ->
                                    onUpdateSettings(
                                        profile.studentName,
                                        profile.gradeLevel,
                                        profile.avatarEmoji,
                                        enabled,
                                        profile.soundEnabled
                                    )
                                },
                                modifier = Modifier.testTag("parent_voice_switch")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("खेल ध्वनि प्रभाव (Sound Effects)", style = MaterialTheme.typography.bodyLarge)
                                Text("सही उत्तर र उत्सवको मीठो संगीत", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = profile.soundEnabled,
                                onCheckedChange = { enabled ->
                                    onUpdateSettings(
                                        profile.studentName,
                                        profile.gradeLevel,
                                        profile.avatarEmoji,
                                        profile.voiceEnabled,
                                        enabled
                                    )
                                },
                                modifier = Modifier.testTag("parent_sound_switch")
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val ctx = LocalContext.current
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "🔊 $voiceStatusNe",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = onTestVoice,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("parent_test_voice_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("आवाज परीक्षण")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                ctx.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("TTS सेटिङ")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Theme Mode & Dark Mode Selector
            run {
                val activeMode = ThemeMode.fromCode(profile.themeMode)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .liquidGlass(shape = RoundedCornerShape(22.dp), elevation = 5.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.DarkMode,
                                contentDescription = tr("थिम र डार्क मोड", "Theme & Dark Mode"),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = tr("रङ र डार्क मोड (Theme)", "Theme & Dark Mode"),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                val selected = mode == activeMode
                                val emoji = when (mode) {
                                    ThemeMode.LIGHT -> "🌸"
                                    ThemeMode.DARK -> "🌙"
                                    ThemeMode.SYSTEM -> "📱"
                                }
                                val tag = when (mode) {
                                    ThemeMode.LIGHT -> "theme_mode_light"
                                    ThemeMode.DARK -> "theme_mode_dark"
                                    ThemeMode.SYSTEM -> "theme_mode_system"
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag(tag)
                                        .clickable { onSetThemeMode(mode.code) }
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(emoji, fontSize = 16.sp)
                                        Text(
                                            text = mode.label(isEn),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Play-Safe Automatic Update Checker Card
            run {
                val context = LocalContext.current
                var feedUrlInput by remember(profile.updateFeedUrl) { mutableStateOf(profile.updateFeedUrl) }
                val lastCheckText = remember(profile.lastUpdateCheckMillis) {
                    if (profile.lastUpdateCheckMillis > 0L) {
                        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                            .format(Date(profile.lastUpdateCheckMillis))
                    } else null
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .liquidGlass(shape = RoundedCornerShape(22.dp), elevation = 5.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.SystemUpdate,
                                    contentDescription = tr("स्वचालित अपडेट प्रणाली", "Auto Update"),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = tr("स्वचालित अपडेट प्रणाली", "GitHub Auto Update"),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME} (B${BuildConfig.VERSION_CODE})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("एप खुल्दा अटो-चेक (Auto Check)", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = "नयाँ भर्सन आएपछि सूचना देखाउँछ",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = profile.autoUpdateEnabled,
                                onCheckedChange = { enabled ->
                                    onSaveUpdateSettings(enabled, feedUrlInput)
                                },
                                modifier = Modifier.testTag("parent_auto_update_switch")
                            )
                        }

                        OutlinedTextField(
                            value = feedUrlInput,
                            onValueChange = { if (it.length <= 300) feedUrlInput = it },
                            label = { Text("GitHub रिपो वा अपडेट लिङ्क") },
                            placeholder = { Text("jahagir/my-smart-school वा https://...json") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("parent_update_url_input")
                        )
                        Text(
                            text = "नयाँ APK अपडेटका लागि GitHub Releases मा APK राखी tag (जस्तै: v2.2.0) Publish गर्नुहोस् र यहाँ username/repo राख्नुहोस्।",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSaveUpdateSettings(profile.autoUpdateEnabled, feedUrlInput) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("parent_save_update_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("लिङ्क सेभ")
                            }
                            Button(
                                onClick = { onCheckForUpdates(feedUrlInput) },
                                enabled = updateState !is UpdateCheckResult.Checking,
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(48.dp)
                                    .testTag("parent_check_update_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                if (updateState is UpdateCheckResult.Checking) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(6.dp))
                                Text("अपडेट जाँच्नुहोस्")
                            }
                        }

                        when (val st = updateState) {
                            UpdateCheckResult.Idle -> {
                                if (lastCheckText != null) {
                                    Text(
                                        text = "पछिल्लो जाँच: $lastCheckText",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            UpdateCheckResult.Checking -> {
                                Text(
                                    text = "GitHub बाट नयाँ भर्सन जाँच गरिँदै छ...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            is UpdateCheckResult.UpToDate -> {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "✅ तपाईंको एप सबैभन्दा नयाँ भर्सनमा छ (v${st.currentVersion}, Build ${st.buildNumber})।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            is UpdateCheckResult.NeedsFeedConfig -> {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "ℹ️ हाल v${st.currentVersion} (Build ${st.buildNumber}) चलिरहेको छ। स्वतः GitHub APK अपडेट पाउन माथि username/repo राख्नुहोस्।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            is UpdateCheckResult.Error -> {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "⚠️ ${st.messageNe}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            is UpdateCheckResult.UpdateAvailable -> {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "🎉 नयाँ ${st.release.sourceLabel}: v${st.release.versionName}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = st.release.releaseNotesNe,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        if (st.release.downloadUrl.startsWith("https://", ignoreCase = true)) {
                                            Button(
                                                onClick = {
                                                    AppUpdateManager.startUpdateDownloadOrOpen(context, st.release)
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                                    .testTag("parent_open_update_url_button"),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    if (st.release.isApkDirect) "नयाँ APK डाउनलोड गर्नुहोस्"
                                                    else "GitHub Release खोल्नुहोस्"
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

            // About & Creator Branding Card (JAHAGIR + WhatsApp Logo)
            run {
                CreatorAboutCard(
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }

            // Recent Completed Activities
            run {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = tr("भर्खरै पूरा गरिएका गतिविधिहरू", "Recent Activities"),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            if (analytics.recentSessions.isEmpty()) {
                run {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .liquidGlass(shape = RoundedCornerShape(20.dp), elevation = 4.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🎮", fontSize = 36.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "कुनै खेल इतिहास अझै छैन",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "विद्यार्थीले SMART KIDS PLAY ZONE मा खेल खेलेपछि यहाँ विस्तृत रिपोर्ट देखिन्छ।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                analytics.recentSessions.forEach { session ->
                    val cat = GameCategory.fromCode(session.category)
                    val diff = GameDifficulty.fromCode(session.difficulty)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .liquidGlass(shape = RoundedCornerShape(18.dp), elevation = 4.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(categoryColor(cat).copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = cat.emoji, fontSize = 20.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.gameTitle,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "${if (isEn) cat.titleEn else cat.titleNe} • ${if (isEn) diff.labelEn else diff.labelNe} • ${formatLearningTime(session.durationSeconds, isEn)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "⭐ +${toNepaliNumber(session.starsEarned.toInt())}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color(0xFFD98A00)
                                )
                                Text(
                                    text = "${toNepaliNumber(session.score.toInt())}/${toNepaliNumber(session.totalQuestions.toInt())} सही",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FreshMint
                                )
                            }
                        }
                    }
                }
            }

            // Safety Action (Reset Progress)
            run {
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .height(48.dp)
                        .testTag("parent_reset_progress_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPink)
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("सबै प्रगति रिसेट गर्नुहोस्", "Reset All Progress"))
                }
            }
        }
    }

    if (showEditDialog) {
        var nameInput by remember(profile.studentName) { mutableStateOf(profile.studentName) }
        var gradeInput by remember(profile.gradeLevel) { mutableStateOf(profile.gradeLevel) }
        var avatarInput by remember(profile.avatarEmoji) { mutableStateOf(profile.avatarEmoji) }
        val avatars = listOf("🦁", "🐼", "🐰", "🦊", "🐯", "🦄", "🦋", "🚀")

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("विद्यार्थी प्रोफाइल सम्पादन") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 60) nameInput = it },
                        label = { Text("विद्यार्थीको नाम") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = gradeInput,
                        onValueChange = { if (it.length <= 30) gradeInput = it },
                        label = { Text("कक्षा (जस्तै: कक्षा १)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("अवतार छान्नुहोस्:", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(avatars) { emoji ->
                            Surface(
                                shape = CircleShape,
                                color = if (avatarInput == emoji) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable { avatarInput = emoji }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(emoji, fontSize = 24.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateSettings(
                            nameInput,
                            gradeInput,
                            avatarInput,
                            profile.voiceEnabled,
                            profile.soundEnabled
                        )
                        showEditDialog = false
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("सुरक्षित गर्नुहोस्")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showEditDialog = false },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("रद्द गर्नुहोस्")
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("सबै प्रगति रिसेट गर्ने?") },
            text = { Text("के तपाईं यस विद्यार्थीको सबै स्टार, खेल इतिहास र ब्याजहरू रिसेट गर्न चाहनुहुन्छ? यो फिर्ता गर्न सकिँदैन।") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPink),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("हो, रिसेट गर्नुहोस्")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("होइन")
                }
            }
        )
    }
}

private fun formatLearningTime(seconds: Long, isEnglish: Boolean): String {
    val totalMin = seconds / 60L
    val remSec = seconds % 60L
    return if (isEnglish) {
        when {
            totalMin >= 60L -> "${totalMin / 60L}h ${totalMin % 60L}m"
            totalMin > 0L -> "${totalMin}m"
            else -> "${remSec}s"
        }
    } else {
        when {
            totalMin >= 60L -> "${toNepaliNumber((totalMin / 60L).toInt())}घ ${toNepaliNumber((totalMin % 60L).toInt())}मि"
            totalMin > 0L -> "${toNepaliNumber(totalMin.toInt())} मि"
            else -> "${toNepaliNumber(remSec.toInt())} से"
        }
    }
}

private fun formatLearningTimeNe(seconds: Long): String = formatLearningTime(seconds, isEnglish = false)
