package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.audio.SoundAndVoiceManager
import com.example.games.GameQuestionGenerator.toNepaliNumber
import com.example.games.MatchPairItem
import com.example.games.MemoryCardItem
import com.example.games.PuzzleBoardSpec
import com.example.games.PuzzleTileItem
import com.example.games.QuizQuestion
import com.example.games.SpellingChallenge
import com.example.ui.theme.BrandPink
import com.example.ui.theme.CoralPink
import com.example.ui.theme.CoralPinkContainer
import com.example.ui.theme.FreshMint
import com.example.ui.theme.FreshMintContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunYellow
import com.example.ui.theme.SunYellowContainer
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

// =========================================================================
// 1. QUIZ ENGINE (Large 2x2 Cartoon Buttons + Instant Feedback + Voice)
// =========================================================================
@Composable
fun QuizEngineView(
    questions: List<QuizQuestion>,
    audio: SoundAndVoiceManager,
    onSpeakTextChanged: (String) -> Unit,
    onGameFinished: (score: Int, total: Int) -> Unit,
) {
    var currentIndex by remember(questions) { mutableIntStateOf(0) }
    var selectedOption by remember(questions) { mutableStateOf<Int?>(null) }
    var score by remember(questions) { mutableIntStateOf(0) }

    val question = questions.getOrNull(currentIndex) ?: return

    LaunchedEffect(currentIndex, questions) {
        onSpeakTextChanged(question.voicePromptNe)
        audio.speakNepali(question.voicePromptNe)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Progress Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "प्रश्न ${toNepaliNumber(currentIndex + 1)} / ${toNepaliNumber(questions.size)}",
                style = MaterialTheme.typography.titleMedium,
                color = BrandPink
            )
            Text(
                text = "⭐ ${toNepaliNumber(score)}",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFD98A00)
            )
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (currentIndex + 1f) / questions.size.coerceAtLeast(1) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50)),
            color = BrandPink,
            trackColor = MaterialTheme.colorScheme.primaryContainer,
            strokeCap = StrokeCap.Round
        )

        Spacer(Modifier.height(18.dp))

        // Question Prompt Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (question.visualEmoji.isNotBlank()) {
                    Text(
                        text = question.visualEmoji,
                        fontSize = if (question.visualEmoji.length > 6) 30.sp else 48.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                }
                Text(
                    text = question.promptNe,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // 2x2 Large Kid-Friendly Answer Grid
        val rows = question.options.chunked(2)
        rows.forEachIndexed { rIdx, rowOptions ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowOptions.forEachIndexed { cIdx, optionText ->
                    val optIndex = rIdx * 2 + cIdx
                    val isAnswered = selectedOption != null
                    val isSelected = selectedOption == optIndex
                    val isCorrectOption = optIndex == question.correctIndex

                    val bgColor by animateColorAsState(
                        targetValue = when {
                            isAnswered && isCorrectOption -> FreshMintContainer
                            isAnswered && isSelected && !isCorrectOption -> CoralPinkContainer
                            else -> MaterialTheme.colorScheme.surface
                        },
                        label = "optionBg"
                    )
                    val borderColor by animateColorAsState(
                        targetValue = when {
                            isAnswered && isCorrectOption -> FreshMint
                            isAnswered && isSelected && !isCorrectOption -> CoralPink
                            else -> MaterialTheme.colorScheme.outline
                        },
                        label = "optionBorder"
                    )
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 0.97f else 1f,
                        animationSpec = spring(stiffness = Spring.StiffnessHigh),
                        label = "optionScale"
                    )

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 82.dp)
                            .scale(scale)
                            .testTag("quiz_option_$optIndex")
                            .clickable(enabled = !isAnswered) {
                                selectedOption = optIndex
                                if (isCorrectOption) {
                                    score++
                                    audio.playCorrectSound()
                                    audio.speakNepali("स्याबास! एकदम सही उत्तर!")
                                } else {
                                    audio.playWrongSound()
                                    audio.speakNepali("राम्रो प्रयास! अर्को प्रश्नमा कोसिस गरौँ।")
                                }
                            },
                        shape = RoundedCornerShape(22.dp),
                        color = bgColor,
                        border = BorderStroke(2.5.dp, borderColor),
                        shadowElevation = if (isAnswered) 0.dp else 2.dp
                    ) {
                        Box(
                            modifier = Modifier.padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Instant Feedback Banner
        val feedbackText = when {
            selectedOption == null -> ""
            selectedOption == question.correctIndex -> "🌟 स्याबास! एकदम सही उत्तर! (+१ स्टार)"
            else -> "💡 राम्रो प्रयास! सही उत्तर: ${question.options[question.correctIndex]}"
        }
        if (feedbackText.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (selectedOption == question.correctIndex) FreshMintContainer else SunYellowContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = feedbackText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (currentIndex < questions.lastIndex) {
                    currentIndex++
                    selectedOption = null
                } else {
                    audio.playCelebrationSound()
                    onGameFinished(score, questions.size)
                }
            },
            enabled = selectedOption != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("quiz_next_button"),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(
                text = if (currentIndex == questions.lastIndex) "खेल पूरा गर्नुहोस् 🎉" else "अर्को प्रश्न",
                style = MaterialTheme.typography.titleMedium
            )
            if (currentIndex < questions.lastIndex) {
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}

// =========================================================================
// 2. MEMORY CARD MATCHING ENGINE (Flip Cards & Match Pairs)
// =========================================================================
@Composable
fun MemoryMatchEngineView(
    deck: List<MemoryCardItem>,
    audio: SoundAndVoiceManager,
    onGameFinished: (score: Int, total: Int) -> Unit,
) {
    var flippedIds by remember(deck) { mutableStateOf<List<Int>>(emptyList()) }
    var matchedKeys by remember(deck) { mutableStateOf<Set<String>>(emptySet()) }
    var moves by remember(deck) { mutableIntStateOf(0) }
    var isEvaluating by remember(deck) { mutableStateOf(false) }

    val totalPairs = deck.size / 2
    val columns = if (deck.size <= 8) 2 else 4

    LaunchedEffect(flippedIds) {
        if (flippedIds.size == 2) {
            isEvaluating = true
            moves++
            val first = deck.first { it.uniqueId == flippedIds[0] }
            val second = deck.first { it.uniqueId == flippedIds[1] }
            if (first.pairKey == second.pairKey) {
                audio.playCorrectSound()
                delay(130)
                val updated = matchedKeys + first.pairKey
                matchedKeys = updated
                flippedIds = emptyList()
                isEvaluating = false
                if (updated.size == totalPairs) {
                    audio.playCelebrationSound()
                    audio.speakNepali("स्याबास! सबै जोडी कार्ड मिल्यो!")
                    delay(200)
                    onGameFinished(totalPairs, totalPairs)
                }
            } else {
                audio.playWrongSound()
                delay(340)
                flippedIds = emptyList()
                isEvaluating = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "मिलेका जोडी: ${toNepaliNumber(matchedKeys.size)} / ${toNepaliNumber(totalPairs)}",
                style = MaterialTheme.typography.titleMedium,
                color = BrandPink
            )
            Text(
                text = "प्रयास: ${toNepaliNumber(moves)}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(14.dp))

        val rows = deck.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowCards ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowCards.forEach { card ->
                        val isRevealed = card.uniqueId in flippedIds || card.pairKey in matchedKeys
                        val isMatched = card.pairKey in matchedKeys
                        val cardScale by animateFloatAsState(
                            targetValue = if (isRevealed) 1f else 0.96f,
                            animationSpec = spring(stiffness = Spring.StiffnessHigh),
                            label = "memCardScale"
                        )

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(if (columns == 2) 1.2f else 0.9f)
                                .scale(cardScale)
                                .testTag("memory_card_${card.uniqueId}")
                                .clickable(enabled = !isEvaluating && !isRevealed) {
                                    audio.playTapSound()
                                    flippedIds = flippedIds + card.uniqueId
                                },
                            shape = RoundedCornerShape(20.dp),
                            color = when {
                                isMatched -> FreshMintContainer
                                isRevealed -> SunYellowContainer
                                else -> BrandPink
                            },
                            border = BorderStroke(
                                2.dp,
                                if (isMatched) FreshMint else Color.White.copy(alpha = 0.4f)
                            ),
                            shadowElevation = 3.dp
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isRevealed) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = card.emoji, fontSize = if (columns == 2) 40.sp else 30.sp)
                                        Text(
                                            text = card.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                } else {
                                    Text(text = "❓", fontSize = if (columns == 2) 34.sp else 26.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 3. SPELLING & WORD BUILDER ENGINE (Nepali शब्द मिलाउने + English Spelling)
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpellingBuilderEngineView(
    challenges: List<SpellingChallenge>,
    audio: SoundAndVoiceManager,
    onSpeakTextChanged: (String) -> Unit,
    onGameFinished: (score: Int, total: Int) -> Unit,
) {
    var index by remember(challenges) { mutableIntStateOf(0) }
    var score by remember(challenges) { mutableIntStateOf(0) }
    val challenge = challenges.getOrNull(index) ?: return

    val letterPool = remember(index, challenges) {
        (challenge.targetUnits + challenge.decoyUnits).mapIndexed { i, unit -> i to unit }.shuffled()
    }
    var pickedIndices by remember(index, challenges) { mutableStateOf<List<Int>>(emptyList()) }
    var checkedCorrect by remember(index, challenges) { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(index, challenges) {
        onSpeakTextChanged(challenge.voicePromptNe)
        audio.speakNepali(challenge.voicePromptNe)
    }

    val builtUnits = pickedIndices.mapNotNull { idx -> letterPool.firstOrNull { it.first == idx }?.second }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "शब्द ${toNepaliNumber(index + 1)} / ${toNepaliNumber(challenges.size)}",
                style = MaterialTheme.typography.titleMedium,
                color = BrandPink
            )
            Text(
                text = "⭐ ${toNepaliNumber(score)}",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFD98A00)
            )
        }
        Spacer(Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = challenge.visualEmoji, fontSize = 54.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = challenge.promptNe,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))

                // Answer Slots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(challenge.targetUnits.size) { slotIdx ->
                        val unitText = builtUnits.getOrNull(slotIdx) ?: ""
                        Surface(
                            modifier = Modifier.size(width = 56.dp, height = 58.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = when (checkedCorrect) {
                                true -> FreshMintContainer
                                false -> CoralPinkContainer
                                null -> if (unitText.isNotEmpty()) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = BorderStroke(
                                2.dp,
                                when (checkedCorrect) {
                                    true -> FreshMint
                                    false -> CoralPink
                                    null -> BrandPink
                                }
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = unitText,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Scrambled Tile Keyboard
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            letterPool.forEach { (tileId, unit) ->
                val used = tileId in pickedIndices
                Surface(
                    modifier = Modifier
                        .size(width = 66.dp, height = 60.dp)
                        .testTag("spelling_tile_$tileId")
                        .clickable(enabled = !used && checkedCorrect == null && pickedIndices.size < challenge.targetUnits.size) {
                            audio.playTapSound()
                            pickedIndices = pickedIndices + tileId
                        },
                    shape = RoundedCornerShape(18.dp),
                    color = if (used) MaterialTheme.colorScheme.surfaceVariant else SunYellowContainer,
                    border = BorderStroke(2.dp, if (used) Color.Transparent else SunYellow)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = unit,
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (used) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        if (checkedCorrect != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (checkedCorrect == true) FreshMintContainer else CoralPinkContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (checkedCorrect == true) "🌟 स्याबास! सही शब्द बनाउनुभयो!"
                    else "💡 सही शब्द: ${challenge.targetUnits.joinToString("")}",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (checkedCorrect == null) {
                OutlinedButton(
                    onClick = {
                        if (pickedIndices.isNotEmpty()) {
                            pickedIndices = pickedIndices.dropLast(1)
                        }
                    },
                    enabled = pickedIndices.isNotEmpty(),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("spelling_undo_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "मेटाउनुहोस्")
                    Spacer(Modifier.width(6.dp))
                    Text("मेटाऔँ")
                }

                Button(
                    onClick = {
                        val isMatch = builtUnits == challenge.targetUnits
                        checkedCorrect = isMatch
                        if (isMatch) {
                            score++
                            audio.playCorrectSound()
                            audio.speakNepali("स्याबास! एकदम सही शब्द!")
                        } else {
                            audio.playWrongSound()
                            audio.speakNepali("राम्रो प्रयास! अर्को शब्द बनाऔँ।")
                        }
                    },
                    enabled = pickedIndices.size == challenge.targetUnits.size,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("spelling_check_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("जाँच गर्नुहोस्", style = MaterialTheme.typography.titleMedium)
                }
            } else {
                Button(
                    onClick = {
                        if (index < challenges.lastIndex) {
                            index++
                        } else {
                            audio.playCelebrationSound()
                            onGameFinished(score, challenges.size)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("spelling_next_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (index == challenges.lastIndex) "खेल पूरा गर्नुहोस् 🎉" else "अर्को शब्द →",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

// =========================================================================
// 4. MATCH PAIRS & DRAG-AND-DROP ENGINE
// =========================================================================
@Composable
fun MatchPairsEngineView(
    pairs: List<MatchPairItem>,
    isDragDropMode: Boolean,
    audio: SoundAndVoiceManager,
    onGameFinished: (score: Int, total: Int) -> Unit,
) {
    val rightItems = remember(pairs) { pairs.shuffled() }
    var selectedLeftId by remember(pairs) { mutableStateOf<String?>(null) }
    var matchedIds by remember(pairs) { mutableStateOf<Set<String>>(emptySet()) }
    var mistakes by remember(pairs) { mutableIntStateOf(0) }
    var feedback by remember(pairs) { mutableStateOf<String?>(null) }

    val targetBounds = remember(pairs) { mutableStateMapOf<String, Rect>() }
    val leftBounds = remember(pairs) { mutableStateMapOf<String, Rect>() }
    var draggingId by remember(pairs) { mutableStateOf<String?>(null) }
    var dragOffset by remember(pairs) { mutableStateOf(Offset.Zero) }

    fun evaluatePair(leftId: String, rightId: String) {
        if (leftId == rightId) {
            val updated = matchedIds + leftId
            matchedIds = updated
            selectedLeftId = null
            feedback = "⭐ स्याबास! सही जोडी मिल्यो!"
            audio.playCorrectSound()
            if (updated.size == pairs.size) {
                audio.playCelebrationSound()
                audio.speakNepali("अद्भुत! सबै जोडी सही मिल्यो!")
                val earnedScore = (pairs.size - (mistakes / 2)).coerceIn(1, pairs.size)
                onGameFinished(earnedScore, pairs.size)
            }
        } else {
            mistakes++
            selectedLeftId = null
            feedback = "💡 फेरि कोसिस गर्नुहोस्!"
            audio.playWrongSound()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isDragDropMode) "बायाँ कार्डलाई तानेर (Drag) वा थिचेर दायाँ मिल्ने बाकसमा जोड्नुहोस्!"
            else "बायाँ कार्ड छान्नुहोस् र दायाँ मिल्ने उत्तरमा थिच्नुहोस्!",
            style = MaterialTheme.typography.titleMedium,
            color = BrandPink,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "मिलेका जोडी: ${toNepaliNumber(matchedIds.size)} / ${toNepaliNumber(pairs.size)}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Column (Draggable / Selectable Cards)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pairs.forEach { item ->
                    val isMatched = item.id in matchedIds
                    val isSelected = selectedLeftId == item.id
                    val isDragging = draggingId == item.id

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp)
                            .zIndex(if (isDragging) 10f else 1f)
                            .offset {
                                if (isDragging) IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt())
                                else IntOffset.Zero
                            }
                            .onGloballyPositioned { coords ->
                                leftBounds[item.id] = coords.boundsInRoot()
                            }
                            .pointerInput(item.id, isMatched) {
                                if (!isMatched) {
                                    detectDragGestures(
                                        onDragStart = {
                                            draggingId = item.id
                                            dragOffset = Offset.Zero
                                            audio.playTapSound()
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            dragOffset += dragAmount
                                        },
                                        onDragCancel = {
                                            draggingId = null
                                            dragOffset = Offset.Zero
                                        },
                                        onDragEnd = {
                                            val startRect = leftBounds[item.id]
                                            if (startRect != null) {
                                                val dropCenter = startRect.center + dragOffset
                                                val hitTarget = targetBounds.entries.firstOrNull { (id, rect) ->
                                                    id !in matchedIds && rect.contains(dropCenter)
                                                }
                                                if (hitTarget != null) {
                                                    evaluatePair(item.id, hitTarget.key)
                                                }
                                            }
                                            draggingId = null
                                            dragOffset = Offset.Zero
                                        }
                                    )
                                }
                            }
                            .testTag("match_left_${item.id}")
                            .clickable(enabled = !isMatched) {
                                audio.playTapSound()
                                selectedLeftId = if (isSelected) null else item.id
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = when {
                            isMatched -> FreshMintContainer
                            isSelected || isDragging -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            2.5.dp,
                            when {
                                isMatched -> FreshMint
                                isSelected || isDragging -> BrandPink
                                else -> MaterialTheme.colorScheme.outline
                            }
                        ),
                        shadowElevation = if (isDragging) 8.dp else 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(text = item.leftEmoji, fontSize = 26.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = item.leftLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Right Column (Target Slots / Baskets)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rightItems.forEach { item ->
                    val isMatched = item.id in matchedIds
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp)
                            .onGloballyPositioned { coords ->
                                targetBounds[item.id] = coords.boundsInRoot()
                            }
                            .testTag("match_right_${item.id}")
                            .clickable(enabled = !isMatched && selectedLeftId != null) {
                                val chosenLeft = selectedLeftId ?: return@clickable
                                evaluatePair(chosenLeft, item.id)
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = if (isMatched) FreshMintContainer else SunYellowContainer.copy(alpha = 0.7f),
                        border = BorderStroke(
                            2.5.dp,
                            if (isMatched) FreshMint else SunYellow
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (item.rightEmoji.isNotEmpty()) {
                                Text(text = item.rightEmoji, fontSize = 20.sp)
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(
                                text = item.rightLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            if (isMatched) {
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "मिल्यो",
                                    tint = FreshMint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (feedback != null) {
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = feedback!!,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

// =========================================================================
// 5. INTERACTIVE TILE PUZZLE ENGINE (Number Puzzle & Picture Puzzle)
// =========================================================================
@Composable
fun TilePuzzleEngineView(
    spec: PuzzleBoardSpec,
    audio: SoundAndVoiceManager,
    onGameFinished: (score: Int, total: Int) -> Unit,
) {
    var tiles by remember(spec) {
        val shuffled = spec.orderedTiles.shuffled().toMutableList()
        // Guarantee the puzzle starts scrambled
        if (shuffled.map { it.correctIndex } == spec.orderedTiles.map { it.correctIndex } && shuffled.size >= 2) {
            val first = shuffled[0]
            shuffled[0] = shuffled[1]
            shuffled[1] = first
        }
        mutableStateOf<List<PuzzleTileItem>>(shuffled)
    }
    var selectedPos by remember(spec) { mutableStateOf<Int?>(null) }
    var swaps by remember(spec) { mutableIntStateOf(0) }

    val correctCount = tiles.indices.count { idx -> tiles[idx].correctIndex == idx }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = spec.titleNe,
            style = MaterialTheme.typography.titleLarge,
            color = BrandPink,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = spec.hintNe,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "सही स्थानमा: ${toNepaliNumber(correctCount)} / ${toNepaliNumber(tiles.size)}",
                style = MaterialTheme.typography.titleMedium,
                color = FreshMint
            )
            Text(
                text = "साटासाट: ${toNepaliNumber(swaps)}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(14.dp))

        val rows = tiles.chunked(spec.gridColumns)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEachIndexed { rIdx, rowTiles ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowTiles.forEachIndexed { cIdx, tile ->
                        val pos = rIdx * spec.gridColumns + cIdx
                        val isInPlace = tile.correctIndex == pos
                        val isSelected = selectedPos == pos

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .testTag("puzzle_tile_$pos")
                                .clickable {
                                    audio.playTapSound()
                                    val prev = selectedPos
                                    if (prev == null) {
                                        selectedPos = pos
                                    } else if (prev == pos) {
                                        selectedPos = null
                                    } else {
                                        val updated = tiles.toMutableList()
                                        val tmp = updated[prev]
                                        updated[prev] = updated[pos]
                                        updated[pos] = tmp
                                        tiles = updated
                                        selectedPos = null
                                        swaps++
                                        val nowSolved = updated.indices.all { i -> updated[i].correctIndex == i }
                                        if (nowSolved) {
                                            audio.playCelebrationSound()
                                            audio.speakNepali("स्याबास! पजल पूरा भयो!")
                                            onGameFinished(updated.size, updated.size)
                                        } else if (updated[pos].correctIndex == pos || updated[prev].correctIndex == prev) {
                                            audio.playCorrectSound()
                                        }
                                    }
                                },
                            shape = RoundedCornerShape(20.dp),
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                isInPlace -> FreshMintContainer
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = if (isSelected) 3.dp else 2.dp,
                                color = when {
                                    isSelected -> BrandPink
                                    isInPlace -> FreshMint
                                    else -> SkyBlue.copy(alpha = 0.5f)
                                }
                            ),
                            shadowElevation = if (isSelected) 6.dp else 2.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = tile.emoji,
                                    fontSize = if (spec.gridColumns == 2) 38.sp else 28.sp
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = tile.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        OutlinedButton(
            onClick = {
                selectedPos = null
                tiles = tiles.shuffled()
            },
            modifier = Modifier
                .height(48.dp)
                .testTag("puzzle_reshuffle_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = "फेरि मिसाउनुहोस्")
            Spacer(Modifier.width(6.dp))
            Text("फेरि मिसाऔँ")
        }
    }
}
