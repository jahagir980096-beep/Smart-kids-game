package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayZoneGame
import com.example.data.SchoolLesson
import com.example.data.StudentProfile
import com.example.games.GameCatalog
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

@Composable
fun SchoolDashboardScreen(
    profile: StudentProfile,
    todayDate: String,
    isDarkNow: Boolean,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onOpenPlayZone: () -> Unit,
    onStartGame: (PlayZoneGame) -> Unit,
    onCompleteLesson: (String) -> Unit,
    onOpenRewards: () -> Unit,
) {
    val isEn = language == AppLanguage.EN
    var activeLesson by remember { mutableStateOf<SchoolLesson?>(null) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val dailyProgress = if (profile.dailyChallengeDate == todayDate) {
        profile.dailyChallengeProgress.toInt().coerceAtMost(3)
    } else 0
    val dailyDone = profile.dailyChallengeDate == todayDate && profile.dailyChallengeCompleted
    val starsIntoLevel = (profile.totalStars % 15L).toInt()
    val levelProgress = starsIntoLevel / 15f
    val snakeGame = remember { GameCatalog.findGame("arcade_fruit_snake") }
    val ludoGame = remember { GameCatalog.findGame("arcade_ludo_nepal") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // 1. Flush Full-Width Liquid Glass Header with Language Switcher + Dark Mode Toggle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(liquidHeaderBrush())
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavBackForwardButtons()

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFFFF4F8).copy(alpha = 0.22f),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showAboutDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NepalGameLogoBadge(size = 24.dp)
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = tr("स्मार्ट किड्स गेम", "SMART KIDS GAME"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFF5F8),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    LanguageToggleChip(language = language, onToggle = onToggleLanguage)
                    IconButton(
                        onClick = onToggleDarkMode,
                        modifier = Modifier.testTag("header_dark_mode_toggle")
                    ) {
                        Icon(
                            imageVector = if (isDarkNow) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = tr("डार्क मोड बदल्नुहोस्", "Toggle dark mode"),
                            tint = Color.White
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.26f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = profile.avatarEmoji, fontSize = 24.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("नमस्ते ${profile.studentName}! 🌸", "Hello ${profile.studentName}! 🌸"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${profile.gradeLevel} • ${ThemeMode.fromCode(profile.themeMode).label(isEn)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.90f),
                            maxLines = 1
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SunYellow
                    ) {
                        Text(
                            text = tr(
                                "तह ${localizedNumber(profile.currentLevel.toInt())}",
                                "Lvl ${localizedNumber(profile.currentLevel.toInt())}"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF422A00),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            maxLines = 1
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = tr("अर्को तहको प्रगति", "Next Level Progress"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Text(
                            text = "${localizedNumber(starsIntoLevel)} / ${localizedNumber(15)} ⭐",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = SunYellow
                        )
                    }
                    LinearProgressIndicator(
                        progress = { levelProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = SunYellow,
                        trackColor = Color.White.copy(alpha = 0.26f),
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }

        // 2. Responsive Zero-Gap Content Area (fits Phone, Tablet, and Chromebook cleanly)
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val isWide = maxWidth >= 680.dp

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Stats Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DashboardStatCard(
                            modifier = Modifier.weight(1f),
                            emoji = "⭐",
                            value = localizedNumber(profile.totalStars.toInt()),
                            label = tr("जम्मा स्टार", "Total Stars"),
                            accent = SunYellow
                        )
                        DashboardStatCard(
                            modifier = Modifier.weight(1f),
                            emoji = "🎮",
                            value = localizedNumber(profile.gamesPlayed.toInt()),
                            label = tr("खेलेका खेल", "Games Played"),
                            accent = SkyBlue
                        )
                        DashboardStatCard(
                            modifier = Modifier.weight(1f),
                            emoji = "✅",
                            value = localizedNumber(profile.correctAnswers.toInt()),
                            label = tr("सही उत्तर", "Correct"),
                            accent = FreshMint
                        )
                    }
                }

                // Hero + Daily Challenge (side-by-side on Tablet/Chromebook, stacked tightly on Phone)
                item {
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            PlayZoneHeroCard(
                                modifier = Modifier.weight(1.35f),
                                snakeGame = snakeGame,
                                ludoGame = ludoGame,
                                onOpenPlayZone = onOpenPlayZone,
                                onStartGame = onStartGame
                            )
                            DailyChallengeBanner(
                                modifier = Modifier.weight(1f),
                                progress = dailyProgress,
                                completed = dailyDone,
                                onPlayNow = onOpenPlayZone
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PlayZoneHeroCard(
                                modifier = Modifier.fillMaxWidth(),
                                snakeGame = snakeGame,
                                ludoGame = ludoGame,
                                onOpenPlayZone = onOpenPlayZone,
                                onStartGame = onStartGame
                            )
                            DailyChallengeBanner(
                                modifier = Modifier.fillMaxWidth(),
                                progress = dailyProgress,
                                completed = dailyDone,
                                onPlayNow = onOpenPlayZone
                            )
                        }
                    }
                }

                // MY SMART SCHOOL Curriculum & Lessons
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = tr("स्मार्ट किड्स गेम पाठ्यक्रम", "Smart Kids Game Lessons"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(GameCatalog.schoolLessons, key = { it.id }) { lesson ->
                                val isDone = lesson.id in profile.completedLessonIds
                                LessonCard(
                                    lesson = lesson,
                                    isEnglish = isEn,
                                    completed = isDone,
                                    onClick = { activeLesson = lesson }
                                )
                            }
                        }
                    }
                }

                // Achievement Collection Preview
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = SunYellow,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = tr("मेरो उपलब्धि ब्याज", "My Badges"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .testTag("see_all_badges_button")
                                    .clickable(onClick = onOpenRewards)
                            ) {
                                Text(
                                    text = tr(
                                        "${localizedNumber(profile.unlockedBadges.size)}/${localizedNumber(GameCatalog.badges.size)} हेर्नुहोस्",
                                        "See all ${localizedNumber(profile.unlockedBadges.size)}/${localizedNumber(GameCatalog.badges.size)}"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(GameCatalog.badges.take(8), key = { it.id }) { badge ->
                                val unlocked = badge.id in profile.unlockedBadges
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.Transparent,
                                    modifier = Modifier
                                        .width(104.dp)
                                        .liquidGlass(
                                            shape = RoundedCornerShape(16.dp),
                                            tintColor = if (unlocked) MaterialTheme.colorScheme.secondaryContainer else null,
                                            elevation = 3.dp,
                                            strong = unlocked
                                        )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (unlocked) badge.emoji else "🔒",
                                            fontSize = 24.sp
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = if (isEn) badge.titleEn else badge.titleNe,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Creator Branding Footer
                item {
                    CreatorFooterPill(onClick = { showAboutDialog = true })
                }
            }
        }
    }

    if (showAboutDialog) {
        AboutCreatorDialog(onDismiss = { showAboutDialog = false })
    }

    activeLesson?.let { lesson ->
        val isCompleted = lesson.id in profile.completedLessonIds
        AlertDialog(
            onDismissRequest = { activeLesson = null },
            shape = RoundedCornerShape(24.dp),
            icon = { Text(lesson.emoji, fontSize = 34.sp) },
            title = { Text(if (isEn) lesson.titleEn else lesson.titleNe, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(lesson.summaryNe, style = MaterialTheme.typography.bodyMedium)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            lesson.keyPointsNe.forEach { point ->
                                Text(
                                    text = "• $point",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!isCompleted) onCompleteLesson(lesson.id)
                        val linked = GameCatalog.findGame(lesson.linkedGameId)
                        activeLesson = null
                        if (linked != null) onStartGame(linked)
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        if (isCompleted) tr("खेल खेल्नुहोस्", "Play Game")
                        else tr("पूरा र खेल्नुहोस्", "Complete & Play")
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        if (!isCompleted) onCompleteLesson(lesson.id)
                        activeLesson = null
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (isCompleted) tr("बन्द", "Close") else tr("पूरा ✓", "Done ✓"))
                }
            }
        )
    }
}

@Composable
private fun PlayZoneHeroCard(
    modifier: Modifier = Modifier,
    snakeGame: PlayZoneGame?,
    ludoGame: PlayZoneGame?,
    onOpenPlayZone: () -> Unit,
    onStartGame: (PlayZoneGame) -> Unit,
) {
    Card(
        modifier = modifier
            .testTag("open_play_zone_hero_card")
            .clickable(onClick = onOpenPlayZone),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(BrandPink, Color(0xFFFF6F9F), Color(0xFFFF9800))
                    )
                )
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.28f)
                    ) {
                        Text(
                            text = tr(
                                "♾️ ${localizedNumber(GameCatalog.allGames.size)} अनलिमिटेड खेल",
                                "♾️ ${localizedNumber(GameCatalog.allGames.size)} Unlimited Games"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                    Text(text = "🐍🎲", fontSize = 22.sp)
                }
                Text(
                    text = "SMART KIDS PLAY ZONE",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = tr(
                        "सर्प (Snake), लुडो (Ludo), नेपाली, अङ्ग्रेजी, गणित र रमाइला खेलहरू!",
                        "Snake (4P), Ludo (4P), Nepali, English, Math & Fun Games!"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.95f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onOpenPlayZone,
                        modifier = Modifier
                            .weight(1.1f)
                            .height(44.dp)
                            .testTag("enter_play_zone_button"),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF9EDF2),
                            contentColor = BrandPinkDark
                        )
                    ) {
                        Icon(Icons.Default.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(tr("सबै खेल", "All Games"), style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }

                    if (snakeGame != null) {
                        Button(
                            onClick = { onStartGame(snakeGame) },
                            modifier = Modifier
                                .weight(0.95f)
                                .height(44.dp)
                                .testTag("quick_snake_button"),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SunYellow,
                                contentColor = Color(0xFF3E2700)
                            )
                        ) {
                            Text(tr("🐍 सर्प", "🐍 Snake"), style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }

                    if (ludoGame != null) {
                        Button(
                            onClick = { onStartGame(ludoGame) },
                            modifier = Modifier
                                .weight(0.95f)
                                .height(44.dp)
                                .testTag("quick_ludo_button"),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FreshMint,
                                contentColor = Color(0xFFF4FFF9)
                            )
                        ) {
                            Text(tr("🎲 लुडो", "🎲 Ludo"), style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardStatCard(
    modifier: Modifier = Modifier,
    emoji: String,
    value: String,
    label: String,
    accent: Color
) {
    Card(
        modifier = modifier.liquidGlass(shape = RoundedCornerShape(18.dp), elevation = 4.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 16.sp)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DailyChallengeBanner(
    progress: Int,
    completed: Boolean,
    onPlayNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlass(
                shape = RoundedCornerShape(20.dp),
                tintColor = if (completed) FreshMint.copy(alpha = 0.25f) else BrandPinkLight.copy(alpha = 0.22f),
                elevation = 4.dp,
                strong = true
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (completed) FreshMint else CoralPink),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (completed) Icons.Default.Verified else Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (completed) tr("आजको चुनौती पूरा भयो! 🎉", "Daily Challenge Complete! 🎉")
                    else tr("दैनिक चुनौती (+५ ⭐)", "Daily Challenge (+5 ⭐)"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tr(
                        "आज ३ खेल पूरा गर्नुहोस् (${localizedNumber(progress)}/३)",
                        "Play 3 games today (${localizedNumber(progress)}/3)"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (progress / 3f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (completed) FreshMint else CoralPink,
                    trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    strokeCap = StrokeCap.Round
                )
            }
            if (!completed) {
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onPlayNow,
                    modifier = Modifier
                        .height(42.dp)
                        .testTag("daily_challenge_play_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text(tr("खेल्नुहोस्", "Play"), style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun LessonCard(
    lesson: SchoolLesson,
    isEnglish: Boolean,
    completed: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(184.dp)
            .liquidGlass(shape = RoundedCornerShape(18.dp), elevation = 4.dp)
            .testTag("lesson_card_${lesson.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = lesson.emoji, fontSize = 26.sp)
                if (completed) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = FreshMint,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = lesson.subjectNe,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            maxLines = 1
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isEnglish) lesson.titleEn else lesson.titleNe,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isEnglish) lesson.titleNe else lesson.titleEn,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
