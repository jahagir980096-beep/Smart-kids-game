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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCategory
import com.example.data.GameDifficulty
import com.example.data.PlayZoneGame
import com.example.data.StudentProfile
import com.example.games.GameCatalog
import com.example.i18n.AppLanguage
import com.example.i18n.LanguageToggleChip
import com.example.i18n.localizedNumber
import com.example.i18n.tr
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BrandPink
import com.example.ui.theme.CoralPink
import com.example.ui.theme.FreshMint
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunYellow
import com.example.ui.theme.liquidGlass
import com.example.ui.theme.liquidHeaderBrush

@Composable
fun PlayZoneHomeScreen(
    profile: StudentProfile,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    selectedCategory: GameCategory?,
    selectedDifficulty: GameDifficulty,
    onCategorySelected: (GameCategory?) -> Unit,
    onDifficultySelected: (GameDifficulty) -> Unit,
    onStartGame: (PlayZoneGame) -> Unit,
) {
    val isEn = language == AppLanguage.EN
    val filteredGames = remember(selectedCategory) {
        if (selectedCategory == null) GameCatalog.allGames
        else GameCatalog.allGames.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Full-width seamless Liquid Glass top header (no side or top gaps)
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NavBackForwardButtons()
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("खेल क्षेत्र", "Play Zone"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFFF4F8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "⭐ ${localizedNumber(profile.totalStars.toInt())} • ${localizedNumber(GameCatalog.allGames.size)} " + tr("खेल", "games"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFF4F8).copy(alpha = 0.94f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    LanguageToggleChip(language = language, onToggle = onToggleLanguage)
                }

                // Compact difficulty selector row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr("स्तर:", "Level:"),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    GameDifficulty.entries.forEach { diff ->
                        val selected = diff == selectedDifficulty
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) SunYellow else Color.White.copy(alpha = 0.24f),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("difficulty_chip_${diff.code.lowercase()}")
                                .clickable { onDifficultySelected(diff) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (isEn) diff.labelEn else diff.labelNe,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color(0xFF3E2700) else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Category strip directly flush below header
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.32f)),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onCategorySelected(null) },
                    label = {
                        Text(
                            tr(
                                "✨ सबै (${localizedNumber(GameCatalog.allGames.size)})",
                                "✨ All (${localizedNumber(GameCatalog.allGames.size)})"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier
                        .height(42.dp)
                        .testTag("category_chip_all"),
                    shape = RoundedCornerShape(14.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandPink,
                        selectedLabelColor = Color.White
                    )
                )
            }
            items(GameCategory.entries) { cat ->
                val catColor = categoryColor(cat)
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onCategorySelected(cat) },
                    label = {
                        Text(
                            "${cat.emoji} ${if (isEn) cat.titleEn else cat.titleNe}",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier
                        .height(42.dp)
                        .testTag("category_chip_${cat.code.lowercase()}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = catColor,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        // Exact-fit responsive grid: 2 cols Phone | 3 cols Tablet | 4 cols Chromebook
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val columns = when {
                maxWidth >= 900.dp -> 4
                maxWidth >= 560.dp -> 3
                else -> 2
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredGames, key = { it.id }, contentType = { "game_card" }) { game ->
                    val completed = game.id in profile.completedGameIds
                    PlayZoneGameCard(
                        game = game,
                        isEnglish = isEn,
                        completed = completed,
                        onClick = { onStartGame(game) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayZoneGameCard(
    game: PlayZoneGame,
    isEnglish: Boolean,
    completed: Boolean,
    onClick: () -> Unit
) {
    val accent = categoryColor(game.category)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = RoundedCornerShape(20.dp), elevation = 4.dp)
            .testTag("game_card_${game.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = game.emoji, fontSize = 24.sp)
                }
                if (completed) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = tr("पूरा भएको खेल", "Completed Game"),
                        tint = FreshMint,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = tr("खेल्नुहोस्", "Play"),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = if (isEnglish) game.titleEn else game.titleNe,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (isEnglish) game.titleNe else game.subtitleNe,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (isEnglish) game.category.titleEn else game.category.titleNe,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (game.isUnlimited) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "♾️",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

fun categoryColor(category: GameCategory): Color = when (category) {
    GameCategory.ARCADE -> BrandPink
    GameCategory.NEPALI -> BerryPurple
    GameCategory.ENGLISH -> SkyBlue
    GameCategory.MATH -> FreshMint
    GameCategory.FUN -> CoralPink
}
