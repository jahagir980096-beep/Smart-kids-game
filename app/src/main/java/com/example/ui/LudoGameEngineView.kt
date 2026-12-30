package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundAndVoiceManager
import com.example.data.GameDifficulty
import com.example.games.GameQuestionGenerator.toNepaliNumber
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.localizedNumber
import com.example.i18n.tr
import com.example.ui.theme.SunYellow
import com.example.ui.theme.liquidGlass
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Exact 52-cell outer loop on a 15x15 classic Ludo board.
 * Starts: Red=0 (13,6), Green=13 (6,1), Yellow=26 (1,8), Blue=39 (8,13).
 */
private val OUTER_TRACK: List<Pair<Int, Int>> = buildList {
    for (r in 13 downTo 9) add(r to 6)      // 0..4
    for (c in 5 downTo 0) add(8 to c)       // 5..10
    add(7 to 0); add(6 to 0)                // 11..12
    for (c in 1..5) add(6 to c)             // 13..17
    for (r in 5 downTo 0) add(r to 6)       // 18..23
    add(0 to 7); add(0 to 8)                // 24..25
    for (r in 1..5) add(r to 8)             // 26..30
    for (c in 9..14) add(6 to c)            // 31..36
    add(7 to 14); add(8 to 14)              // 37..38
    for (c in 13 downTo 9) add(8 to c)      // 39..43
    for (r in 9..14) add(r to 8)            // 44..49
    add(14 to 7); add(14 to 6)              // 50..51
}

private val SAFE_INDICES = setOf(0, 8, 13, 21, 26, 34, 39, 47)

private fun homeStretchFor(color: LudoColor): List<Pair<Int, Int>> = when (color) {
    LudoColor.RED -> listOf(13 to 7, 12 to 7, 11 to 7, 10 to 7, 9 to 7)
    LudoColor.GREEN -> listOf(7 to 1, 7 to 2, 7 to 3, 7 to 4, 7 to 5)
    LudoColor.YELLOW -> listOf(1 to 7, 2 to 7, 3 to 7, 4 to 7, 5 to 7)
    LudoColor.BLUE -> listOf(7 to 13, 7 to 12, 7 to 11, 7 to 10, 7 to 9)
}

private fun yardSpotsFor(color: LudoColor): List<Pair<Float, Float>> = when (color) {
    LudoColor.RED -> listOf(10.5f to 1.5f, 10.5f to 3.5f, 12.5f to 1.5f, 12.5f to 3.5f)
    LudoColor.GREEN -> listOf(1.5f to 1.5f, 1.5f to 3.5f, 3.5f to 1.5f, 3.5f to 3.5f)
    LudoColor.YELLOW -> listOf(1.5f to 10.5f, 1.5f to 12.5f, 3.5f to 10.5f, 3.5f to 12.5f)
    LudoColor.BLUE -> listOf(10.5f to 10.5f, 10.5f to 12.5f, 12.5f to 10.5f, 12.5f to 12.5f)
}

private fun finishedSpotFor(color: LudoColor, tokenIdx: Int): Pair<Float, Float> {
    val d1 = if (tokenIdx % 2 == 0) -0.25f else 0.25f
    val d2 = if (tokenIdx / 2 == 0) 0f else 0.36f
    return when (color) {
        LudoColor.RED -> (8.15f - d2) to (7.0f + d1)
        LudoColor.GREEN -> (7.0f + d1) to (5.85f + d2)
        LudoColor.YELLOW -> (5.85f + d2) to (7.0f + d1)
        LudoColor.BLUE -> (7.0f + d1) to (8.15f - d2)
    }
}

private const val MAX_STEPS = 56

private fun tokenBoardPosition(color: LudoColor, tokenIdx: Int, steps: Int): Pair<Float, Float> {
    if (steps < 0) return yardSpotsFor(color)[tokenIdx]
    if (steps >= MAX_STEPS) return finishedSpotFor(color, tokenIdx)
    if (steps in 51..55) {
        val (r, c) = homeStretchFor(color)[steps - 51]
        return r.toFloat() to c.toFloat()
    }
    val (r, c) = OUTER_TRACK[(color.startOffset + steps) % 52]
    return r.toFloat() to c.toFloat()
}

private fun outerIndexFor(color: LudoColor, steps: Int): Int? {
    if (steps !in 0..50) return null
    return (color.startOffset + steps) % 52
}

private fun canMoveToken(steps: Int, dice: Int): Boolean {
    if (steps >= MAX_STEPS) return false
    if (steps < 0) return dice == 6
    return steps + dice <= MAX_STEPS
}

@Composable
fun LudoGameEngineView(
    difficulty: GameDifficulty,
    audio: SoundAndVoiceManager,
    onGameFinished: (score: Int, total: Int) -> Unit,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.EN
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val boardCellColor = if (isDark) Color(0xFF241B30) else Color(0xFFF9EEF2)
    val boardLineColor = if (isDark) Color(0xFF56426E) else Color(0xFFD6B5C6)
    val yardInnerColor = if (isDark) Color(0xFF1A1324) else Color(0xFFFDF5F8)

    val scope = rememberCoroutineScope()
    val voiceStatus by audio.voiceStatusNe.collectAsState()

    // Always open Ludo on SETUP first so players pick 2/3/4 players and write their names!
    var screen by remember { mutableStateOf(LudoScreen.SETUP) }
    var canForwardToBoard by remember { mutableStateOf(false) }
    var setupWarning by remember { mutableStateOf<String?>(null) }

    val registerSubNav = LocalSubNavRegistrar.current
    DisposableEffect(screen, canForwardToBoard) {
        registerSubNav(
            SubNavHandler(
                canSubBack = screen == LudoScreen.PLAYING,
                canSubForward = screen == LudoScreen.SETUP && canForwardToBoard,
                onSubBack = {
                    if (screen == LudoScreen.PLAYING) {
                        canForwardToBoard = true
                        screen = LudoScreen.SETUP
                        true
                    } else false
                },
                onSubForward = {
                    if (screen == LudoScreen.SETUP && canForwardToBoard) {
                        canForwardToBoard = false
                        screen = LudoScreen.PLAYING
                        true
                    } else false
                }
            )
        )
        onDispose {
            registerSubNav(null)
        }
    }

    var seats by remember {
        mutableStateOf(
            mapOf(
                LudoColor.RED to SeatType.HUMAN,
                LudoColor.GREEN to SeatType.HUMAN,
                LudoColor.YELLOW to SeatType.BOT,
                LudoColor.BLUE to SeatType.BOT,
            )
        )
    }

    var playerNames by remember {
        mutableStateOf(
            mapOf(
                LudoColor.RED to "",
                LudoColor.GREEN to "",
                LudoColor.YELLOW to "",
                LudoColor.BLUE to "",
            )
        )
    }

    var tokens by remember {
        mutableStateOf(LudoColor.entries.associateWith { listOf(0, -1, -1, -1) })
    }
    var turnColor by remember { mutableStateOf(LudoColor.RED) }
    var diceValue by remember { mutableIntStateOf(0) }
    var awaitingMove by remember { mutableStateOf(false) }
    var isRolling by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("") }
    var totalCaptures by remember { mutableIntStateOf(0) }
    var turnCount by remember { mutableIntStateOf(0) }
    var winners by remember { mutableStateOf(listOf<LudoColor>()) }
    var sixStreak by remember { mutableIntStateOf(0) }
    var matchFinished by remember { mutableStateOf(false) }
    var isAnimatingMove by remember { mutableStateOf(false) }
    var movingToken by remember { mutableStateOf<Pair<LudoColor, Int>?>(null) }
    var lastMovedToken by remember { mutableStateOf<Pair<LudoColor, Int>?>(null) }

    val activeColors = remember(seats) {
        LudoColor.entries.filter { seats[it] != SeatType.OFF }
    }

    fun playerName(color: LudoColor, targetSeats: Map<LudoColor, SeatType> = seats): String {
        val seat = targetSeats[color] ?: SeatType.HUMAN
        return resolvePlayerDisplayName(color, playerNames[color].orEmpty(), seat, isEnglish)
    }

    fun startOrResetMatch(newSeats: Map<LudoColor, SeatType> = seats, announce: Boolean = true) {
        seats = newSeats
        val active = LudoColor.entries.filter { newSeats[it] != SeatType.OFF }
        tokens = LudoColor.entries.associateWith { c ->
            if (c in active) listOf(0, -1, -1, -1) else listOf(-1, -1, -1, -1)
        }
        turnColor = active.firstOrNull() ?: LudoColor.RED
        diceValue = 0
        awaitingMove = false
        isRolling = false
        isAnimatingMove = false
        movingToken = null
        lastMovedToken = null
        totalCaptures = 0
        turnCount = 0
        winners = emptyList()
        sixStreak = 0
        matchFinished = false
        canForwardToBoard = false
        screen = LudoScreen.PLAYING
        val firstName = playerName(turnColor, newSeats)
        statusText = if (isEnglish) {
            "${turnColor.emoji} $firstName's turn! Roll dice"
        } else {
            "${turnColor.emoji} $firstName को पालो! पासा घुमाउनुहोस्"
        }
        if (announce) {
            audio.playCorrectSound()
            audio.speak(
                neText = "$firstName को पालो!",
                enText = "$firstName's turn!",
                isEnglish = isEnglish
            )
        }
    }

    fun nextTurnColor(after: LudoColor, currentWinners: List<LudoColor>): LudoColor {
        val remaining = activeColors.filter { it !in currentWinners }
        if (remaining.isEmpty()) return after
        val order = activeColors
        var idx = (order.indexOf(after) + 1) % order.size
        repeat(order.size) {
            val candidate = order[idx]
            if (candidate in remaining) return candidate
            idx = (idx + 1) % order.size
        }
        return remaining.first()
    }

    suspend fun applyMove(color: LudoColor, tokenIdx: Int, roll: Int) {
        if (isAnimatingMove) return
        val startList = (tokens[color] ?: return).toMutableList()
        val oldSteps = startList[tokenIdx]
        if (!canMoveToken(oldSteps, roll)) return

        val actorName = playerName(color)
        val tokenNumLabel = if (isEnglish) "Token ${tokenIdx + 1}" else "गोटी ${toNepaliNumber(tokenIdx + 1)}"

        isAnimatingMove = true
        awaitingMove = false
        movingToken = color to tokenIdx

        val newSteps = if (oldSteps < 0) 0 else oldSteps + roll
        if (oldSteps < 0) {
            // Smooth exit from yard onto start square
            val stepList = startList.toMutableList()
            stepList[tokenIdx] = 0
            tokens = tokens.toMutableMap().apply { put(color, stepList) }
            statusText = if (isEnglish) {
                "${color.emoji} $actorName: $tokenNumLabel entered the board!"
            } else {
                "${color.emoji} $actorName: $tokenNumLabel घरबाट बाहिर निस्कियो!"
            }
            audio.playTokenStepSound()
            delay(280)
        } else {
            // Step-by-step hop animation so player clearly sees WHICH token moves and WHERE it goes!
            for (s in (oldSteps + 1)..newSteps) {
                val stepList = (tokens[color] ?: startList).toMutableList()
                stepList[tokenIdx] = s
                tokens = tokens.toMutableMap().apply { put(color, stepList) }
                val stepNow = s - oldSteps
                statusText = if (isEnglish) {
                    "${color.emoji} $actorName: $tokenNumLabel moving ($stepNow/$roll)..."
                } else {
                    "${color.emoji} $actorName: $tokenNumLabel चल्दै (${toNepaliNumber(stepNow)}/${toNepaliNumber(roll)})..."
                }
                audio.playTokenStepSound()
                delay(145)
            }
        }

        val curList = (tokens[color] ?: startList).toMutableList()
        curList[tokenIdx] = newSteps
        val mutableAll = tokens.toMutableMap()
        mutableAll[color] = curList

        var bonusTurn = roll == 6 && sixStreak < 2
        var capturedAny = false
        val landedOuter = outerIndexFor(color, newSteps)
        if (landedOuter != null && landedOuter !in SAFE_INDICES) {
            for (opp in activeColors) {
                if (opp == color) continue
                val oppList = (mutableAll[opp] ?: continue).toMutableList()
                var changed = false
                for (i in oppList.indices) {
                    if (outerIndexFor(opp, oppList[i]) == landedOuter) {
                        oppList[i] = -1
                        capturedAny = true
                        changed = true
                    }
                }
                if (changed) mutableAll[opp] = oppList
            }
        }
        if (capturedAny) {
            totalCaptures++
            bonusTurn = true
        }

        tokens = mutableAll
        lastMovedToken = color to tokenIdx
        movingToken = null
        diceValue = 0

        val reachedHome = newSteps == MAX_STEPS
        val updatedWinners = if (curList.all { it >= MAX_STEPS } && color !in winners) {
            winners + color
        } else winners
        winners = updatedWinners

        when {
            reachedHome -> {
                bonusTurn = color !in updatedWinners
                audio.playCelebrationSound()
                audio.speak(
                    neText = "स्याबास! $actorName को $tokenNumLabel घर पुग्यो!",
                    enText = "Awesome! $actorName's $tokenNumLabel reached home!",
                    isEnglish = isEnglish
                )
            }
            capturedAny -> {
                audio.playCaptureSound()
                audio.speak(
                    neText = "वाह! $actorName ले गोटी काट्यो!",
                    enText = "Boom! $actorName captured a token!",
                    isEnglish = isEnglish
                )
            }
            else -> {
                statusText = if (isEnglish) {
                    "${color.emoji} $actorName moved $tokenNumLabel ($roll steps)"
                } else {
                    "${color.emoji} $actorName: $tokenNumLabel चल्यो (${toNepaliNumber(roll)} कदम)"
                }
            }
        }

        // Brief pause so player clearly sees the final landing cell before turn switches
        delay(360)
        isAnimatingMove = false

        val stillPlaying = activeColors.filter { it !in updatedWinners }
        if (stillPlaying.size <= 1) {
            val finalRanking = updatedWinners + stillPlaying
            winners = finalRanking
            matchFinished = true
            val first = finalRanking.first()
            val winnerName = playerName(first)
            statusText = if (isEnglish) "🏆 $winnerName won!" else "🏆 $winnerName विजयी!"
            audio.playCelebrationSound()
            audio.speak(
                neText = "बधाई छ! $winnerName ले लुडो जित्यो!",
                enText = "Congratulations! $winnerName won the Ludo match!",
                isEnglish = isEnglish
            )
            return
        }

        if (bonusTurn) {
            statusText = when {
                capturedAny -> if (isEnglish) "${color.emoji} $actorName captured! Roll again!" else "${color.emoji} $actorName ले काट्यो! फेरि पालो!"
                reachedHome -> if (isEnglish) "${color.emoji} $actorName home! Roll again!" else "${color.emoji} $actorName घर पुग्यो! फेरि पालो!"
                else -> if (isEnglish) "Rolled 6! $actorName rolls again!" else "६ आयो! $actorName को फेरि पालो!"
            }
        } else {
            sixStreak = 0
            val nxt = nextTurnColor(color, updatedWinners)
            turnColor = nxt
            val nxtName = playerName(nxt)
            statusText = if (isEnglish) {
                "${nxt.emoji} $nxtName's turn!"
            } else {
                "${nxt.emoji} $nxtName को पालो!"
            }
        }
    }

    suspend fun performRoll(color: LudoColor) {
        if (isRolling || awaitingMove || isAnimatingMove || matchFinished || screen != LudoScreen.PLAYING) return
        val seat = seats[color] ?: SeatType.OFF
        val actorName = playerName(color)
        isRolling = true
        audio.playDiceRollSound()
        // Crisp rapid dice rattle (~140ms)
        repeat(4) {
            diceValue = Random.nextInt(1, 7)
            delay(36)
        }
        val activeTokens = tokens[color] ?: listOf(-1, -1, -1, -1)
        val roll = if (seat == SeatType.HUMAN && difficulty == GameDifficulty.EASY && activeTokens.all { it < 0 } && Random.nextFloat() < 0.45f) {
            6
        } else {
            Random.nextInt(1, 7)
        }
        diceValue = roll
        isRolling = false
        turnCount++
        sixStreak = if (roll == 6) sixStreak + 1 else 0

        if (sixStreak >= 3) {
            sixStreak = 0
            audio.playWrongSound()
            statusText = if (isEnglish) "Three 6s — turn skipped!" else "लगातार तीन ६ — पालो अर्कोलाई!"
            delay(360)
            diceValue = 0
            val nxt = nextTurnColor(color, winners)
            turnColor = nxt
            val nxtName = playerName(nxt)
            statusText = if (isEnglish) "${nxt.emoji} $nxtName's turn!" else "${nxt.emoji} $nxtName को पालो!"
            return
        }

        val validMoves = activeTokens.indices.filter { canMoveToken(activeTokens[it], roll) }
        if (validMoves.isEmpty()) {
            statusText = if (isEnglish) {
                "${color.emoji} $actorName rolled $roll — no moves."
            } else {
                "${color.emoji} $actorName: ${toNepaliNumber(roll)} आयो — चल्ने गोटी छैन।"
            }
            audio.playWrongSound()
            delay(480)
            diceValue = 0
            sixStreak = 0
            val nxt = nextTurnColor(color, winners)
            turnColor = nxt
            val nxtName = playerName(nxt)
            statusText = if (isEnglish) "${nxt.emoji} $nxtName's turn!" else "${nxt.emoji} $nxtName को पालो!"
        } else if (seat == SeatType.HUMAN) {
            // Always let the human player manually choose which token (1-4) to move!
            awaitingMove = true
            statusText = if (isEnglish) {
                "${color.emoji} $actorName rolled $roll! Choose Token 1–4."
            } else {
                "${color.emoji} $actorName: ${toNepaliNumber(roll)} आयो! गोटी छान्नुहोस्।"
            }
        } else {
            awaitingMove = true
            statusText = if (isEnglish) {
                "🤖 $actorName rolled $roll..."
            } else {
                "🤖 $actorName ले ${toNepaliNumber(roll)} ल्यायो..."
            }
            delay(340)
            val chosen = validMoves.maxByOrNull { idx ->
                val cur = activeTokens[idx]
                val target = if (cur < 0) 0 else cur + roll
                var score = target
                val tgtOuter = outerIndexFor(color, target)
                if (cur < 0) score += 32
                if (target == MAX_STEPS) score += 90
                if (tgtOuter != null && tgtOuter !in SAFE_INDICES &&
                    activeColors.any { opp -> opp != color && (tokens[opp]?.any { outerIndexFor(opp, it) == tgtOuter } == true) }
                ) {
                    score += if (difficulty == GameDifficulty.HARD) 110 else 65
                }
                if (difficulty == GameDifficulty.EASY) Random.nextInt(0, 100) else score
            } ?: validMoves.first()
            applyMove(color, chosen, roll)
        }
    }

    // Automatic clear turn for Bot seats (waits until move animation finishes)
    LaunchedEffect(turnColor, awaitingMove, isRolling, isAnimatingMove, matchFinished, screen, seats) {
        if (screen == LudoScreen.PLAYING && !matchFinished && !awaitingMove && !isRolling && !isAnimatingMove && seats[turnColor] == SeatType.BOT) {
            delay(460)
            performRoll(turnColor)
        }
    }

    val diceScale by animateFloatAsState(
        targetValue = if (isRolling) 1.18f else 1f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 1500f),
        label = "ludo_dice_scale"
    )
    val diceAngle by animateFloatAsState(
        targetValue = if (isRolling) 22f else 0f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 1500f),
        label = "ludo_dice_angle"
    )

    val turnGlowTransition = rememberInfiniteTransition(label = "ludo_turn_glow")
    val turnGlowAlpha by turnGlowTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 620, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "turn_glow_alpha"
    )

    val activeTokens = tokens[turnColor] ?: emptyList()
    val movableSet = if (awaitingMove && diceValue > 0 && seats[turnColor] == SeatType.HUMAN) {
        activeTokens.indices.filter { canMoveToken(activeTokens[it], diceValue) }.toSet()
    } else emptySet()

    // FIRST SCREEN: Player Count & Custom Name Entry
    if (screen == LudoScreen.SETUP) {
        LudoSetupScreen(
            seats = seats,
            playerNames = playerNames,
            isEnglish = isEnglish,
            warningText = setupWarning,
            voiceStatusText = voiceStatus,
            onSelectPreset = { preset ->
                audio.playTapSound()
                setupWarning = null
                seats = preset
            },
            onToggleSeat = { lc ->
                val cur = seats[lc] ?: SeatType.OFF
                val next = cur.next()
                val candidate = seats.toMutableMap().apply { put(lc, next) }
                if (candidate.values.count { it != SeatType.OFF } < 2) {
                    audio.playWrongSound()
                    setupWarning = if (isEnglish) {
                        "At least 2 players are required to play Ludo."
                    } else {
                        "लुडो खेल्न कम्तिमा २ जना खेलाडी चाहिन्छ।"
                    }
                } else {
                    audio.playTapSound()
                    setupWarning = null
                    seats = candidate
                }
            },
            onNameChange = { lc, value ->
                playerNames = playerNames.toMutableMap().apply { put(lc, value) }
            },
            onTestSound = {
                audio.testVoice()
            },
            onStartGame = {
                setupWarning = null
                startOrResetMatch(seats, announce = true)
            }
        )
        return
    }

    // PLAYING / CELEBRATION SCREEN
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Show full animated confetti Winner Celebration prominently when match finishes!
        if (matchFinished && winners.isNotEmpty()) {
            LudoWinnerCelebrationOverlay(
                winners = winners,
                seats = seats,
                playerNames = playerNames,
                isEnglish = isEnglish,
                onRematch = { startOrResetMatch(seats, announce = true) },
                onEditNames = {
                    audio.playTapSound()
                    canForwardToBoard = true
                    screen = LudoScreen.SETUP
                },
                onSaveAndExit = {
                    val humanScore = (activeColors.count { seats[it] == SeatType.HUMAN } * 3 + totalCaptures).coerceAtLeast(3)
                    onGameFinished(humanScore.coerceAtMost(12), 12)
                }
            )
            return
        }

        // Color-Coded Player Name Strip (shows EVERY active player's name, color & home count!)
        LudoPlayerChipStrip(
            activeColors = activeColors,
            seats = seats,
            playerNames = playerNames,
            tokens = tokens,
            turnColor = turnColor,
            winners = winners,
            isEnglish = isEnglish
        )

        // Compact Status Banner with Custom Active Player Name
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = RoundedCornerShape(14.dp), tintColor = turnColor.color, elevation = 2.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = statusText.ifBlank {
                    val name = playerName(turnColor)
                    if (isEnglish) "${turnColor.emoji} $name's turn!" else "${turnColor.emoji} $name को पालो!"
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "${turnColor.colorName(isEnglish)} ${turnColor.emoji}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 15x15 Interactive Classic Ludo Board WITH Yard Name Badges & Active Turn Glow
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .liquidGlass(shape = RoundedCornerShape(18.dp), elevation = 6.dp)
                .padding(4.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(boardCellColor)
        ) {
            val boardEdge = maxWidth
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("ludo_board_canvas")
                    .pointerInput(tokens, turnColor, movableSet, isAnimatingMove, diceValue) {
                        detectTapGestures { offset ->
                            if (movableSet.isEmpty() || isAnimatingMove) return@detectTapGestures
                            val cell = size.width / 15f
                            val tapR = offset.y / cell - 0.5f
                            val tapC = offset.x / cell - 0.5f
                            val nowTokens = tokens[turnColor] ?: return@detectTapGestures
                            val nearest = movableSet.minByOrNull { idx ->
                                val (tr, tc) = tokenBoardPosition(turnColor, idx, nowTokens[idx])
                                hypot((tapR - tr).toDouble(), (tapC - tc).toDouble())
                            }
                            if (nearest != null) {
                                val (tr, tc) = tokenBoardPosition(turnColor, nearest, nowTokens[nearest])
                                if (hypot((tapR - tr).toDouble(), (tapC - tc).toDouble()) <= 1.9) {
                                    val chosenRoll = diceValue
                                    scope.launch { applyMove(turnColor, nearest, chosenRoll) }
                                }
                            }
                        }
                    }
            ) {
                val cell = size.width / 15f

                // Draw all 4 corner yards
                drawYard(0, 0, cell, LudoColor.GREEN, yardInnerColor, seats[LudoColor.GREEN] != SeatType.OFF, turnColor == LudoColor.GREEN, turnGlowAlpha)
                drawYard(0, 9, cell, LudoColor.YELLOW, yardInnerColor, seats[LudoColor.YELLOW] != SeatType.OFF, turnColor == LudoColor.YELLOW, turnGlowAlpha)
                drawYard(9, 0, cell, LudoColor.RED, yardInnerColor, seats[LudoColor.RED] != SeatType.OFF, turnColor == LudoColor.RED, turnGlowAlpha)
                drawYard(9, 9, cell, LudoColor.BLUE, yardInnerColor, seats[LudoColor.BLUE] != SeatType.OFF, turnColor == LudoColor.BLUE, turnGlowAlpha)

                LudoColor.entries.forEach { lc ->
                    val stretchColor = lc.color.copy(alpha = 0.78f)
                    homeStretchFor(lc).forEach { (r, c) -> drawCellRect(r, c, cell, stretchColor) }
                    val (sr, sc) = OUTER_TRACK[lc.startOffset]
                    drawCellRect(sr, sc, cell, stretchColor)
                }

                for (r in 0..14) {
                    for (c in 0..14) {
                        val inYard = (r < 6 && c < 6) || (r < 6 && c > 8) || (r > 8 && c < 6) || (r > 8 && c > 8)
                        val inCenter = r in 6..8 && c in 6..8
                        if (!inYard && !inCenter) {
                            drawRect(
                                color = boardLineColor,
                                topLeft = Offset(c * cell, r * cell),
                                size = Size(cell, cell),
                                style = Stroke(width = 1.2f)
                            )
                        }
                    }
                }

                SAFE_INDICES.forEach { idx ->
                    val (r, c) = OUTER_TRACK[idx]
                    val isStartSquare = idx == 0 || idx == 13 || idx == 26 || idx == 39
                    drawStar(
                        cx = (c + 0.5f) * cell,
                        cy = (r + 0.5f) * cell,
                        outerR = cell * 0.34f,
                        innerR = cell * 0.15f,
                        fillColor = if (isStartSquare) Color.White else Color(0xFFF59E0B),
                        strokeColor = if (isStartSquare) Color.Black.copy(alpha = 0.25f) else Color(0xFFB45309)
                    )
                }

                val cx = 7.5f * cell
                val cy = 7.5f * cell
                val left = 6f * cell
                val top = 6f * cell
                val right = 9f * cell
                val bottom = 9f * cell
                listOf(
                    Triple(Offset(left, bottom), Offset(right, bottom), LudoColor.RED.color),
                    Triple(Offset(left, top), Offset(right, top), LudoColor.YELLOW.color),
                    Triple(Offset(left, top), Offset(left, bottom), LudoColor.GREEN.color),
                    Triple(Offset(right, top), Offset(right, bottom), LudoColor.BLUE.color),
                ).forEach { (p1, p2, col) ->
                    val tri = Path().apply { moveTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(cx, cy); close() }
                    drawPath(tri, col)
                    drawPath(tri, Color.White, style = Stroke(width = 1.4f))
                }
                drawCircle(color = Color(0xFFFFFBEB), radius = cell * 0.52f, center = Offset(cx, cy))
                drawCircle(color = Color(0xFFF59E0B), radius = cell * 0.52f, center = Offset(cx, cy), style = Stroke(width = 2.2f))
                drawStar(cx, cy, cell * 0.32f, cell * 0.14f, Color(0xFFF59E0B), Color(0xFFB45309))

                // Group tokens sharing a cell so stacked tokens fan out cleanly and stay clearly visible
                val cellGroups = linkedMapOf<String, MutableList<LudoTokenDrawItem>>()
                val drawOrder = activeColors.filter { it != turnColor } + listOfNotNull(turnColor.takeIf { it in activeColors })
                drawOrder.forEach { lc ->
                    val list = tokens[lc] ?: return@forEach
                    list.forEachIndexed { idx, steps ->
                        val (r, c) = tokenBoardPosition(lc, idx, steps)
                        val key = if (steps in 0..55) "${(r * 10).toInt()},${(c * 10).toInt()}" else "yard_${lc.name}_$idx"
                        cellGroups.getOrPut(key) { mutableListOf() }.add(LudoTokenDrawItem(lc, idx, r, c))
                    }
                }
                val fanOffsets = listOf(-0.20f to -0.18f, 0.20f to -0.18f, -0.20f to 0.18f, 0.20f to 0.18f)
                cellGroups.values.forEach { group ->
                    val multi = group.size > 1
                    val scale = if (multi) 0.80f else 1.06f
                    group.forEachIndexed { gIdx, item ->
                        val (ox, oy) = if (multi) fanOffsets[gIdx % fanOffsets.size] else 0f to 0f
                        val isCurrentlyMoving = movingToken == (item.lc to item.idx)
                        val isJustMoved = lastMovedToken == (item.lc to item.idx)
                        val highlight = !isAnimatingMove && item.lc == turnColor && item.idx in movableSet
                        drawLudoToken(
                            r = item.r + oy,
                            c = item.c + ox,
                            cell = cell,
                            color = item.lc.color,
                            tokenNumber = item.idx + 1,
                            highlight = highlight,
                            isMoving = isCurrentlyMoving,
                            isLastMoved = isJustMoved,
                            pulseAlpha = turnGlowAlpha,
                            scaleFactor = if (isCurrentlyMoving) 1.18f else scale
                        )
                    }
                }
            }

            // Crisp Overlay Name Badges anchored directly inside each active player's corner yard!
            val yardWidth = boardEdge * 0.40f
            listOf(
                Triple(LudoColor.GREEN, Alignment.TopStart, true),
                Triple(LudoColor.YELLOW, Alignment.TopEnd, true),
                Triple(LudoColor.RED, Alignment.BottomStart, false),
                Triple(LudoColor.BLUE, Alignment.BottomEnd, false),
            ).forEach { (lc, align, isTop) ->
                val seat = seats[lc] ?: SeatType.OFF
                if (seat != SeatType.OFF) {
                    Box(
                        modifier = Modifier
                            .align(align)
                            .width(yardWidth)
                            .padding(
                                top = if (isTop) 2.dp else 0.dp,
                                bottom = if (!isTop) 2.dp else 0.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        LudoYardNameBadge(
                            color = lc,
                            name = playerName(lc),
                            seat = seat,
                            isActiveTurn = lc == turnColor,
                            rankIndex = winners.indexOf(lc)
                        )
                    }
                }
            }
        }

        // Dice + Clear Manual Token Control Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val canRollNow = !isRolling && !awaitingMove && !isAnimatingMove && !matchFinished && seats[turnColor] == SeatType.HUMAN
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = turnColor.color,
                shadowElevation = if (canRollNow) 7.dp else 2.dp,
                border = if (canRollNow) BorderStroke(2.5.dp, SunYellow) else null,
                modifier = Modifier
                    .size(68.dp)
                    .scale(diceScale)
                    .rotate(diceAngle)
                    .testTag("ludo_roll_dice_button")
                    .clickable(enabled = canRollNow) {
                        scope.launch { performRoll(turnColor) }
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    DiceFaceCanvas(value = diceValue.coerceIn(1, 6), showQuestion = diceValue == 0)
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val curName = playerName(turnColor)
                Button(
                    onClick = { scope.launch { performRoll(turnColor) } },
                    enabled = canRollNow,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = turnColor.color,
                        contentColor = turnColor.textOnColor
                    )
                ) {
                    Text(
                        text = when {
                            isAnimatingMove -> tr("✨ गोटी चल्दैछ...", "✨ Moving token...")
                            awaitingMove -> tr("👇 तलबाट गोटी १–४ छान्नुहोस्", "👇 Choose Token 1–4 below")
                            isRolling -> tr("🎲 पासा घुम्दैछ...", "🎲 Rolling...")
                            else -> tr("🎲 $curName: पासा घुमाउनुहोस्", "🎲 $curName: Roll Dice")
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Clear Manual 4-Token Selector (Token 1, 2, 3, 4) so player always knows EXACTLY which token moves!
        if (awaitingMove && !isAnimatingMove && seats[turnColor] == SeatType.HUMAN && movableSet.isNotEmpty()) {
            val myTokens = tokens[turnColor] ?: listOf(-1, -1, -1, -1)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (idx in 0 until 4) {
                    val steps = myTokens.getOrElse(idx) { -1 }
                    val canMove = idx in movableSet
                    val subLabel = when {
                        steps >= MAX_STEPS -> tr("✅ पुग्यो", "✅ Home")
                        canMove && steps < 0 -> tr("🚪 बाहिर", "🚪 Exit")
                        canMove -> tr("▶ चल्नुहोस्", "▶ Move")
                        steps < 0 -> tr("🔒 ६ चाहिन्छ", "🔒 Need 6")
                        else -> tr("✖ मिल्दैन", "✖ Blocked")
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (canMove) turnColor.color else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shadowElevation = if (canMove) 5.dp else 0.dp,
                        border = if (canMove) BorderStroke(2.dp, SunYellow) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("ludo_token_btn_${idx}")
                            .clickable(enabled = canMove) {
                                val chosenRoll = diceValue
                                scope.launch { applyMove(turnColor, idx, chosenRoll) }
                            }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = tr("गोटी ${localizedNumber(idx + 1)}", "Token ${idx + 1}"),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (canMove) turnColor.textOnColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            Text(
                                text = subLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = if (canMove) turnColor.textOnColor.copy(alpha = 0.92f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Quick Action Row: Edit Names / Restart / Save Stars
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(
                onClick = {
                    audio.playTapSound()
                    canForwardToBoard = true
                    screen = LudoScreen.SETUP
                },
                modifier = Modifier.weight(1.1f).height(48.dp).testTag("ludo_edit_names_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(tr("👥 नाम बदल्नुहोस्", "👥 Names"), maxLines = 1)
            }
            OutlinedButton(
                onClick = { startOrResetMatch(seats, announce = true) },
                modifier = Modifier.weight(0.95f).height(48.dp).testTag("ludo_restart_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(tr("🔄 रिस्टार्ट", "🔄 Restart"), maxLines = 1)
            }
            if (turnCount >= 3) {
                OutlinedButton(
                    onClick = {
                        val homeTotal = activeColors.sumOf { lc -> tokens[lc]?.count { it >= MAX_STEPS } ?: 0 }
                        val score = (homeTotal + totalCaptures + 1).coerceAtLeast(1)
                        onGameFinished(score, (score + 2).coerceAtLeast(4))
                    },
                    modifier = Modifier.weight(0.95f).height(48.dp).testTag("ludo_save_stars_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(tr("⭐ सेभ", "⭐ Save"), maxLines = 1)
                }
            }
        }
    }
}

private fun DrawScope.drawYard(
    startR: Int,
    startC: Int,
    cell: Float,
    ludoColor: LudoColor,
    innerColor: Color,
    isActiveSeat: Boolean,
    isCurrentTurn: Boolean,
    turnGlowAlpha: Float,
) {
    val yardColor = if (isActiveSeat) ludoColor.color else ludoColor.color.copy(alpha = 0.30f)
    drawRect(
        color = yardColor,
        topLeft = Offset(startC * cell, startR * cell),
        size = Size(6f * cell, 6f * cell)
    )
    drawRect(
        color = Color.White.copy(alpha = 0.42f),
        topLeft = Offset(startC * cell + 1.5f, startR * cell + 1.5f),
        size = Size(6f * cell - 3f, 6f * cell - 3f),
        style = Stroke(width = 2f)
    )
    drawRoundRect(
        color = if (isActiveSeat) innerColor else innerColor.copy(alpha = 0.55f),
        topLeft = Offset((startC + 0.85f) * cell, (startR + 0.85f) * cell),
        size = Size(4.3f * cell, 4.3f * cell),
        cornerRadius = CornerRadius(cell * 0.55f, cell * 0.55f)
    )
    listOf(1.5f to 1.5f, 1.5f to 3.5f, 3.5f to 1.5f, 3.5f to 3.5f).forEach { (dr, dc) ->
        val center = Offset((startC + dc + 0.5f) * cell, (startR + dr + 0.5f) * cell)
        drawCircle(
            color = ludoColor.soft.copy(alpha = if (isActiveSeat) 0.92f else 0.35f),
            radius = cell * 0.54f,
            center = center
        )
        drawCircle(
            color = yardColor,
            radius = cell * 0.54f,
            center = center,
            style = Stroke(width = (cell * 0.09f).coerceAtLeast(1.8f))
        )
    }
    // Bright animated golden border around the active player's corner yard!
    if (isActiveSeat && isCurrentTurn) {
        drawRect(
            color = SunYellow.copy(alpha = turnGlowAlpha),
            topLeft = Offset(startC * cell + cell * 0.11f, startR * cell + cell * 0.11f),
            size = Size(6f * cell - cell * 0.22f, 6f * cell - cell * 0.22f),
            style = Stroke(width = cell * 0.22f)
        )
    }
}

private fun DrawScope.drawCellRect(r: Int, c: Int, cell: Float, color: Color) {
    drawRect(color = color, topLeft = Offset(c * cell, r * cell), size = Size(cell, cell))
}

private fun DrawScope.drawStar(
    cx: Float,
    cy: Float,
    outerR: Float,
    innerR: Float,
    fillColor: Color,
    strokeColor: Color,
) {
    val path = Path()
    for (i in 0 until 10) {
        val rad = if (i % 2 == 0) outerR else innerR
        val angle = (PI / 5.0) * i - (PI / 2.0)
        val x = cx + (cos(angle) * rad).toFloat()
        val y = cy + (sin(angle) * rad).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = fillColor)
    drawPath(path = path, color = strokeColor, style = Stroke(width = 1.2f))
}

private data class LudoTokenDrawItem(
    val lc: LudoColor,
    val idx: Int,
    val r: Float,
    val c: Float,
)

private fun DrawScope.drawLudoToken(
    r: Float,
    c: Float,
    cell: Float,
    color: Color,
    tokenNumber: Int,
    highlight: Boolean,
    isMoving: Boolean = false,
    isLastMoved: Boolean = false,
    pulseAlpha: Float = 1f,
    scaleFactor: Float = 1f,
) {
    val cx = (c + 0.5f) * cell
    val cy = (r + 0.5f) * cell
    val rad = cell * 0.39f * scaleFactor
    val lift = when {
        isMoving -> cell * 0.24f
        highlight -> (pulseAlpha - 0.5f).coerceAtLeast(0f) * cell * 0.22f
        else -> 0f
    }
    val py = cy - lift

    // Animated golden halo for movable tokens, bright cyan-gold halo for currently moving token
    if (isMoving) {
        drawCircle(
            color = Color(0xFF06B6D4).copy(alpha = 0.85f),
            radius = cell * 0.56f,
            center = Offset(cx, cy),
            style = Stroke(width = cell * 0.16f)
        )
    } else if (highlight) {
        drawCircle(
            color = SunYellow.copy(alpha = pulseAlpha),
            radius = cell * (0.48f + (pulseAlpha - 0.5f) * 0.08f),
            center = Offset(cx, cy),
            style = Stroke(width = cell * 0.14f)
        )
    } else if (isLastMoved) {
        drawCircle(
            color = Color(0xFF10B981).copy(alpha = 0.72f),
            radius = cell * 0.46f,
            center = Offset(cx, cy),
            style = Stroke(width = cell * 0.10f)
        )
    }

    // Soft elliptical ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.32f),
        topLeft = Offset(cx - rad * 0.85f, cy + rad * 0.28f),
        size = Size(rad * 1.70f, rad * 0.68f)
    )

    // Crisp 3D Teardrop / Pawn Silhouette
    val pawn = Path().apply {
        moveTo(cx, py + rad * 0.72f)
        cubicTo(
            cx - rad * 1.05f, py + rad * 0.12f,
            cx - rad * 0.95f, py - rad * 0.95f,
            cx, py - rad * 0.95f
        )
        cubicTo(
            cx + rad * 0.95f, py - rad * 0.95f,
            cx + rad * 1.05f, py + rad * 0.12f,
            cx, py + rad * 0.72f
        )
        close()
    }

    val glossyBrush = Brush.radialGradient(
        colorStops = arrayOf(
            0.0f to Color.White,
            0.24f to color,
            0.85f to color,
            1.0f to Color.Black.copy(alpha = 0.55f)
        ),
        center = Offset(cx - rad * 0.30f, py - rad * 0.42f),
        radius = rad * 1.25f
    )
    drawPath(path = pawn, brush = glossyBrush)

    // Crisp white border + dark hairline so pieces stand out sharply on every tile
    drawPath(path = pawn, color = Color.White, style = Stroke(width = (cell * 0.09f * scaleFactor).coerceAtLeast(1.8f)))
    drawPath(path = pawn, color = Color.Black.copy(alpha = 0.38f), style = Stroke(width = 0.9f))

    // Bright white center medallion with crisp 1–4 number matching the manual buttons!
    val headCy = py - rad * 0.20f
    drawCircle(color = Color.White, radius = rad * 0.50f, center = Offset(cx, headCy))
    val numPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        this.color = if (color == LudoColor.YELLOW.color) Color(0xFF78350F).toArgb() else color.toArgb()
        textSize = (rad * 0.86f).coerceAtLeast(12f)
        textAlign = AndroidPaint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    val textY = headCy - (numPaint.descent() + numPaint.ascent()) / 2f
    drawContext.canvas.nativeCanvas.drawText(tokenNumber.toString(), cx, textY, numPaint)
}

@Composable
private fun DiceFaceCanvas(value: Int, showQuestion: Boolean) {
    if (showQuestion) {
        Text("🎲", fontSize = 30.sp)
        return
    }
    Canvas(
        modifier = Modifier
            .size(52.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(Color.White)
            .padding(5.dp)
    ) {
        val pipColor = if (value == 1 || value == 6) Color(0xFFE11D48) else Color(0xFF1E1028)
        val r = size.minDimension * 0.115f
        val left = size.width * 0.22f
        val right = size.width * 0.78f
        val top = size.height * 0.22f
        val bottom = size.height * 0.78f
        val midX = size.width * 0.5f
        val midY = size.height * 0.5f

        val pips = when (value) {
            1 -> listOf(Offset(midX, midY))
            2 -> listOf(Offset(left, top), Offset(right, bottom))
            3 -> listOf(Offset(left, top), Offset(midX, midY), Offset(right, bottom))
            4 -> listOf(Offset(left, top), Offset(right, top), Offset(left, bottom), Offset(right, bottom))
            5 -> listOf(Offset(left, top), Offset(right, top), Offset(midX, midY), Offset(left, bottom), Offset(right, bottom))
            else -> listOf(
                Offset(left, top), Offset(right, top),
                Offset(left, midY), Offset(right, midY),
                Offset(left, bottom), Offset(right, bottom)
            )
        }
        pips.forEach { drawCircle(color = pipColor, radius = r, center = it) }
    }
}
