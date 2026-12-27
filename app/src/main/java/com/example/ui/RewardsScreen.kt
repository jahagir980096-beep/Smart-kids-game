package com.example.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudentProfile
import com.example.games.GameCatalog
import com.example.i18n.AppLanguage
import com.example.i18n.LanguageToggleChip
import com.example.i18n.localizedNumber
import com.example.i18n.tr
import com.example.ui.theme.FreshMint
import com.example.ui.theme.liquidGlass
import com.example.ui.theme.liquidHeaderBrush

@Composable
fun RewardsScreen(
    profile: StudentProfile,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    todayDate: String,
    onPlayNow: () -> Unit,
) {
    val isEn = language == AppLanguage.EN
    val dailyProgress = if (profile.dailyChallengeDate == todayDate) {
        profile.dailyChallengeProgress.toInt().coerceAtMost(3)
    } else 0
    val dailyDone = profile.dailyChallengeDate == todayDate && profile.dailyChallengeCompleted
    val completedGamesCount = profile.completedGameIds.size
    val totalGamesCount = GameCatalog.allGames.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Flush full-width seamless Liquid Glass top header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(liquidHeaderBrush())
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NavBackForwardButtons()
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("🏆 उपलब्धि", "🏆 Badges"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFFF5F8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = tr(
                                "तह ${localizedNumber(profile.currentLevel.toInt())} • ${localizedNumber(profile.rewardPoints.toInt())} अंक",
                                "Level ${localizedNumber(profile.currentLevel.toInt())} • ${localizedNumber(profile.rewardPoints.toInt())} pts"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFF5F8).copy(alpha = 0.94f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    LanguageToggleChip(language = language, onToggle = onToggleLanguage)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RewardPill(
                        modifier = Modifier.weight(1f),
                        label = tr("जम्मा स्टार", "Total Stars"),
                        value = "⭐ ${localizedNumber(profile.totalStars.toInt())}"
                    )
                    RewardPill(
                        modifier = Modifier.weight(1f),
                        label = tr("पूरा खेल", "Completed"),
                        value = "${localizedNumber(completedGamesCount)}/${localizedNumber(totalGamesCount)}"
                    )
                    RewardPill(
                        modifier = Modifier.weight(1f),
                        label = tr("जितेका ब्याज", "Badges"),
                        value = "${localizedNumber(profile.unlockedBadges.size)}/${localizedNumber(GameCatalog.badges.size)}"
                    )
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val cols = when {
                maxWidth >= 900.dp -> 3
                maxWidth >= 600.dp -> 2
                else -> 1
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(cols),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(span = { GridItemSpan(cols) }) {
                    DailyChallengeBanner(
                        progress = dailyProgress,
                        completed = dailyDone,
                        onPlayNow = onPlayNow
                    )
                }

                item(span = { GridItemSpan(cols) }) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(shape = RoundedCornerShape(20.dp), elevation = 4.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = tr("खेल क्षेत्र पूरा गर्ने यात्रा", "Play Zone Journey"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { completedGamesCount.toFloat() / totalGamesCount.coerceAtLeast(1) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                strokeCap = StrokeCap.Round
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = tr(
                                    "तपाईंले ${localizedNumber(totalGamesCount)} मध्ये ${localizedNumber(completedGamesCount)} फरक खेलहरू खेलिसक्नुभयो!",
                                    "You have completed ${localizedNumber(completedGamesCount)} of ${localizedNumber(totalGamesCount)} games!"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item(span = { GridItemSpan(cols) }) {
                    Text(
                        text = tr("उपलब्धि ब्याज संग्रह", "Achievement Badges"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }

                items(GameCatalog.badges, key = { it.id }) { badge ->
                    val unlocked = badge.id in profile.unlockedBadges
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (unlocked) 1f else 0.78f)
                            .liquidGlass(
                                shape = RoundedCornerShape(18.dp),
                                tintColor = if (unlocked) MaterialTheme.colorScheme.secondaryContainer else null,
                                elevation = 4.dp,
                                strong = unlocked
                            ),
                        shape = RoundedCornerShape(18.dp),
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
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (unlocked) MaterialTheme.colorScheme.surface
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (unlocked) badge.emoji else "🔒",
                                    fontSize = 24.sp
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEn) badge.titleEn else badge.titleNe,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isEn) badge.titleNe else badge.descriptionNe,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (unlocked) FreshMint else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = if (unlocked) tr("प्राप्त ✓", "Unlocked") else tr("लक", "Locked"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardPill(
    modifier: Modifier = Modifier,
    label: String,
    value: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.24f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.92f), maxLines = 1)
        }
    }
}
