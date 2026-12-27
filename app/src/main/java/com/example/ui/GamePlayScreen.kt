package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundAndVoiceManager
import com.example.data.GameDifficulty
import com.example.data.GameEngineType
import com.example.data.PlayZoneGame
import com.example.games.GameCatalog
import com.example.games.GameQuestionGenerator
import com.example.i18n.AppLanguage
import com.example.i18n.LanguageToggleChip
import com.example.i18n.localizedNumber
import com.example.i18n.tr
import com.example.ui.theme.BrandPink
import com.example.ui.theme.FreshMint
import com.example.ui.theme.SunYellow
import com.example.ui.theme.SunYellowContainer
import com.example.ui.theme.liquidGlass
import java.util.UUID

@Composable
fun GamePlayScreen(
    game: PlayZoneGame,
    difficulty: GameDifficulty,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    audio: SoundAndVoiceManager,
    newlyUnlockedBadges: List<String>,
    onBack: () -> Unit,
    onGameCompleted: (sessionId: String, score: Int, total: Int, durationSeconds: Int) -> Unit,
    onClearNewBadges: () -> Unit,
) {
    val isEn = language == AppLanguage.EN
    BackHandler {
        onClearNewBadges()
        onBack()
    }

    var roundKey by remember(game.id, difficulty) { mutableIntStateOf(0) }
    var startTimeMs by remember(game.id, difficulty, roundKey) { mutableLongStateOf(System.currentTimeMillis()) }
    var sessionId by remember(game.id, difficulty, roundKey) {
        mutableStateOf("sess_${game.id}_${UUID.randomUUID().toString().replace("-", "").take(12)}")
    }
    var finishedResult by remember(game.id, difficulty, roundKey) { mutableStateOf<Pair<Int, Int>?>(null) }
    var soundOn by remember { mutableStateOf(audio.soundEnabled) }
    var lastSpokenText by remember(game.id) { mutableStateOf(game.voiceIntroNe) }

    val accent = categoryColor(game.category)

    LaunchedEffect(game.id, roundKey, isEn) {
        audio.speak(game.voiceIntroNe, game.titleEn, isEn)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = accent.copy(alpha = 0.90f),
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NavBackForwardButtons()

                    Text(
                        text = "${game.emoji} ${if (isEn) game.titleEn else game.titleNe}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    LanguageToggleChip(language = language, onToggle = onToggleLanguage)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${if (isEn) game.category.titleEn else game.category.titleNe} • ${if (isEn) difficulty.labelEn else difficulty.labelNe}" +
                            if (game.isUnlimited) " • ♾️" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(start = 4.dp)
                    )

                    IconButton(
                        onClick = { audio.speak(lastSpokenText, game.titleEn, isEn) },
                        modifier = Modifier.testTag("game_voice_replay_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = tr("आवाजमा सुन्नुहोस्", "Listen"),
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = {
                            soundOn = !soundOn
                            audio.soundEnabled = soundOn
                        },
                        modifier = Modifier.testTag("game_sound_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (soundOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = tr("ध्वनि अन वा अफ", "Toggle sound"),
                            tint = Color.White
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
                val result = finishedResult
                if (result != null) {
                    GameCelebrationCard(
                        game = game,
                        difficulty = difficulty,
                        score = result.first,
                        total = result.second,
                        newlyUnlockedBadges = newlyUnlockedBadges,
                        onPlayAgain = {
                            onClearNewBadges()
                            roundKey++
                        },
                        onGoHome = {
                            onClearNewBadges()
                            onBack()
                        }
                    )
                } else {
                    val finishHandler: (Int, Int) -> Unit = { score, total ->
                        val durationSec = ((System.currentTimeMillis() - startTimeMs) / 1000L)
                            .toInt().coerceAtLeast(3)
                        finishedResult = score to total
                        onGameCompleted(sessionId, score, total, durationSec)
                    }

                    when (game.engineType) {
                        GameEngineType.QUIZ -> {
                            val questions = remember(game.id, difficulty, roundKey) {
                                GameQuestionGenerator.generateQuiz(game.id, difficulty)
                            }
                            QuizEngineView(
                                questions = questions,
                                audio = audio,
                                onSpeakTextChanged = { lastSpokenText = it },
                                onGameFinished = finishHandler
                            )
                        }

                        GameEngineType.MEMORY_MATCH -> {
                            val deck = remember(game.id, difficulty, roundKey) {
                                GameQuestionGenerator.generateMemoryDeck(difficulty)
                            }
                            MemoryMatchEngineView(
                                deck = deck,
                                audio = audio,
                                onGameFinished = finishHandler
                            )
                        }

                        GameEngineType.SPELLING_BUILDER -> {
                            val challenges = remember(game.id, difficulty, roundKey) {
                                GameQuestionGenerator.generateSpellingChallenges(game.id, difficulty)
                            }
                            SpellingBuilderEngineView(
                                challenges = challenges,
                                audio = audio,
                                onSpeakTextChanged = { lastSpokenText = it },
                                onGameFinished = finishHandler
                            )
                        }

                        GameEngineType.MATCH_PAIRS -> {
                            val pairs = remember(game.id, difficulty, roundKey) {
                                GameQuestionGenerator.generateMatchPairs(game.id, difficulty)
                            }
                            MatchPairsEngineView(
                                pairs = pairs,
                                isDragDropMode = game.id == "fun_drag_drop",
                                audio = audio,
                                onGameFinished = finishHandler
                            )
                        }

                        GameEngineType.PICTURE_PUZZLE -> {
                            val spec = remember(game.id, difficulty, roundKey) {
                                GameQuestionGenerator.generatePuzzleSpec(game.id, difficulty)
                            }
                            TilePuzzleEngineView(
                                spec = spec,
                                audio = audio,
                                onGameFinished = finishHandler
                            )
                        }

                        GameEngineType.SNAKE -> {
                            SnakeGameEngineView(
                                gameId = game.id,
                                difficulty = difficulty,
                                audio = audio,
                                onGameFinished = finishHandler
                            )
                        }

                        GameEngineType.BALLOON_POP -> {
                            BalloonPopEngineView(
                                gameId = game.id,
                                difficulty = difficulty,
                                audio = audio,
                                onGameFinished = finishHandler
                            )
                        }

                        GameEngineType.TIC_TAC_TOE -> {
                            TicTacToeEngineView(
                                difficulty = difficulty,
                                audio = audio,
                                onGameFinished = finishHandler
                            )
                        }

                        GameEngineType.CATCH_GAME -> {
                            CatchGameEngineView(
                                gameId = game.id,
                                difficulty = difficulty,
                                audio = audio,
                                onGameFinished = finishHandler
                            )
                        }

                        GameEngineType.ENDLESS_QUIZ -> {
                            EndlessQuizEngineView(
                                gameId = game.id,
                                difficulty = difficulty,
                                audio = audio,
                                onGameFinished = finishHandler
                            )
                        }

                        GameEngineType.MUSIC_PIANO -> {
                            MusicPianoEngineView(
                                audio = audio,
                                onGameFinished = finishHandler
                            )
                        }

                        GameEngineType.LUDO -> {
                            LudoGameEngineView(
                                difficulty = difficulty,
                                audio = audio,
                                onGameFinished = finishHandler
                            )
                        }
                    }
                }
            }
        }
}

@Composable
private fun GameCelebrationCard(
    game: PlayZoneGame,
    difficulty: GameDifficulty,
    score: Int,
    total: Int,
    newlyUnlockedBadges: List<String>,
    onPlayAgain: () -> Unit,
    onGoHome: () -> Unit,
) {
    val starsEarned = score.coerceAtMost(20) + if (score == total && total > 0) difficulty.bonusStar else 0
    val accuracy = if (total > 0) (score * 100) / total else 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = RoundedCornerShape(30.dp), elevation = 8.dp, strong = true),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(SunYellow, SunYellowContainer))),
                contentAlignment = Alignment.Center
            ) {
                Text(text = if (accuracy >= 80) "🏆" else "🎉", fontSize = 48.sp)
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = tr("धेरै राम्रो! खेल पूरा भयो!", "Awesome! Game Completed!"),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = tr(
                    "${game.titleNe} (${difficulty.labelNe})",
                    "${game.titleEn} (${difficulty.labelEn})"
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DashboardStatCard(
                    modifier = Modifier.weight(1f),
                    emoji = "⭐",
                    value = "+${localizedNumber(starsEarned)}",
                    label = tr("स्टार जिते", "Stars Won"),
                    accent = SunYellow
                )
                DashboardStatCard(
                    modifier = Modifier.weight(1f),
                    emoji = "✅",
                    value = "${localizedNumber(score)}/${localizedNumber(total)}",
                    label = tr("सही उत्तर", "Correct"),
                    accent = FreshMint
                )
                DashboardStatCard(
                    modifier = Modifier.weight(1f),
                    emoji = "🎯",
                    value = "${localizedNumber(accuracy)}%",
                    label = tr("शुद्धता", "Accuracy"),
                    accent = BrandPink
                )
            }

            if (newlyUnlockedBadges.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = tr("🎊 नयाँ उपलब्धि ब्याज अनलक भयो!", "🎊 New Badge Unlocked!"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(Modifier.height(6.dp))
                        newlyUnlockedBadges.forEach { badgeId ->
                            val badge = GameCatalog.findBadge(badgeId)
                            if (badge != null) {
                                Text(
                                    text = "${badge.emoji} ${tr(badge.titleNe, badge.titleEn)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Button(
                onClick = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("play_again_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Replay, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(tr("फेरि खेल्नुहोस् (नयाँ प्रश्न)", "Play Again"), style = MaterialTheme.typography.titleMedium)
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = onGoHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("return_play_zone_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Home, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(tr("खेल क्षेत्रमा फर्कनुहोस्", "Back to Play Zone"), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
