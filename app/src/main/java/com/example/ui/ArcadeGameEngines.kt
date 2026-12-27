package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundAndVoiceManager
import com.example.data.GameDifficulty
import com.example.games.GameQuestionGenerator
import com.example.games.GameQuestionGenerator.toNepaliNumber
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BrandPink
import com.example.ui.theme.CoralPink
import com.example.ui.theme.FreshMint
import com.example.ui.theme.FreshMintContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunYellow
import com.example.ui.theme.SunYellowContainer
import com.example.ui.theme.liquidGlass
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

private enum class SnakeDir { UP, DOWN, LEFT, RIGHT }

private enum class SnakeSeatMode(val labelNe: String) {
    HUMAN("👤 मान्छे"),
    BOT("🤖 बोट"),
    OFF("✖ बन्द");

    fun next(): SnakeSeatMode = when (this) {
        HUMAN -> BOT
        BOT -> OFF
        OFF -> HUMAN
    }
}

private enum class SnakeColorSeat(val nameNe: String, val emoji: String, val head: Color, val body: Color) {
    RED("रातो", "❤️", Color(0xFFE03E62), Color(0xFFF07894)),
    GREEN("हरियो", "💚", Color(0xFF149E72), Color(0xFF4CD4A8)),
    YELLOW("पहेँलो", "💛", Color(0xFFDFA000), Color(0xFFF5C84B)),
    BLUE("नीलो", "💙", Color(0xFF2280DC), Color(0xFF6BB2F5)),
}

private data class SnakeRunner(
    val seat: SnakeColorSeat,
    val segments: List<Pair<Int, Int>>,
    val dir: SnakeDir,
    val score: Int = 0,
    val alive: Boolean = true,
)

private fun oppositeOf(d: SnakeDir): SnakeDir = when (d) {
    SnakeDir.UP -> SnakeDir.DOWN
    SnakeDir.DOWN -> SnakeDir.UP
    SnakeDir.LEFT -> SnakeDir.RIGHT
    SnakeDir.RIGHT -> SnakeDir.LEFT
}

private fun stepPoint(head: Pair<Int, Int>, dir: SnakeDir, gridSize: Int, wrap: Boolean): Pair<Int, Int> {
    val raw = when (dir) {
        SnakeDir.UP -> head.first to (head.second - 1)
        SnakeDir.DOWN -> head.first to (head.second + 1)
        SnakeDir.LEFT -> (head.first - 1) to head.second
        SnakeDir.RIGHT -> (head.first + 1) to head.second
    }
    return if (wrap) {
        ((raw.first + gridSize) % gridSize) to ((raw.second + gridSize) % gridSize)
    } else raw
}

// =========================================================================
// 6. SNAKE ARCADE ENGINE (1–4 Players: Solo, Live 4-Snake VS Bots, & Pass-and-Play!)
// =========================================================================
@Composable
fun SnakeGameEngineView(
    gameId: String,
    difficulty: GameDifficulty,
    audio: SoundAndVoiceManager,
    onGameFinished: (score: Int, total: Int) -> Unit,
) {
    val gridSize = 12
    val baseTickMs = when (difficulty) {
        GameDifficulty.EASY -> 165L
        GameDifficulty.MEDIUM -> 125L
        GameDifficulty.HARD -> 92L
    }
    val wrapWalls = difficulty == GameDifficulty.EASY

    var seats by remember {
        mutableStateOf(
            mapOf(
                SnakeColorSeat.RED to SnakeSeatMode.HUMAN,
                SnakeColorSeat.GREEN to SnakeSeatMode.OFF,
                SnakeColorSeat.YELLOW to SnakeSeatMode.OFF,
                SnakeColorSeat.BLUE to SnakeSeatMode.OFF,
            )
        )
    }
    var showSetup by remember { mutableStateOf(false) }

    val humanSeats = remember(seats) { SnakeColorSeat.entries.filter { seats[it] == SnakeSeatMode.HUMAN } }
    val botSeats = remember(seats) { SnakeColorSeat.entries.filter { seats[it] == SnakeSeatMode.BOT } }
    val isTournamentMode = humanSeats.size >= 2

    var currentHumanIdx by remember { mutableIntStateOf(0) }
    var tournamentScores by remember { mutableStateOf(mapOf<SnakeColorSeat, Int>()) }
    var tournamentDone by remember { mutableStateOf(false) }

    fun buildInitialRunners(activeHuman: SnakeColorSeat?, includeBots: Boolean): List<SnakeRunner> {
        val list = mutableListOf<SnakeRunner>()
        if (activeHuman != null) {
            list.add(
                SnakeRunner(
                    seat = activeHuman,
                    segments = listOf(4 to 6, 3 to 6, 2 to 6),
                    dir = SnakeDir.RIGHT,
                )
            )
        }
        if (includeBots) {
            val botSpawns = listOf(
                listOf(8 to 2, 9 to 2, 10 to 2) to SnakeDir.LEFT,
                listOf(8 to 9, 9 to 9, 10 to 9) to SnakeDir.LEFT,
                listOf(2 to 2, 2 to 1, 2 to 0) to SnakeDir.DOWN,
            )
            botSeats.forEachIndexed { idx, botSeat ->
                val (segs, startDir) = botSpawns[idx % botSpawns.size]
                list.add(SnakeRunner(seat = botSeat, segments = segs, dir = startDir))
            }
        }
        return list
    }

    var runners by remember { mutableStateOf(buildInitialRunners(SnakeColorSeat.RED, includeBots = false)) }
    val dirQueue = remember { ArrayDeque<SnakeDir>() }
    var food by remember { mutableStateOf(8 to 6) }
    var highScore by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var isGameOver by remember { mutableStateOf(false) }
    var eatCount by remember { mutableIntStateOf(0) }

    val activeHuman = if (isTournamentMode) humanSeats.getOrNull(currentHumanIdx) else humanSeats.firstOrNull()
    val leadScore = runners.firstOrNull { it.seat == activeHuman }?.score ?: runners.maxOfOrNull { it.score } ?: 0

    val foodLabel = remember(gameId, eatCount) {
        when (gameId) {
            "arcade_abc_snake" -> (('A' + (eatCount % 26)).toString())
            "arcade_number_snake" -> toNepaliNumber((eatCount % 100) + 1)
            else -> listOf("🍎", "🍓", "🍌", "🥭", "🍇", "🍉")[eatCount % 6]
        }
    }

    fun spawnFood(allRunners: List<SnakeRunner>): Pair<Int, Int> {
        val occupied = allRunners.filter { it.alive }.flatMap { it.segments }.toSet()
        val open = mutableListOf<Pair<Int, Int>>()
        for (y in 0 until gridSize) {
            for (x in 0 until gridSize) {
                if ((x to y) !in occupied) open.add(x to y)
            }
        }
        return if (open.isNotEmpty()) open.random() else 0 to 0
    }

    fun resetRound(
        newSeats: Map<SnakeColorSeat, SnakeSeatMode> = seats,
        resetTournament: Boolean = true,
    ) {
        seats = newSeats
        val humans = SnakeColorSeat.entries.filter { newSeats[it] == SnakeSeatMode.HUMAN }
        val bots = SnakeColorSeat.entries.filter { newSeats[it] == SnakeSeatMode.BOT }
        if (resetTournament) {
            currentHumanIdx = 0
            tournamentScores = emptyMap()
            tournamentDone = false
        }
        val activeH = if (humans.size >= 2) humans.getOrNull(if (resetTournament) 0 else currentHumanIdx) else humans.firstOrNull()
        val showBotsNow = bots.isNotEmpty() && humans.size <= 1
        val built = mutableListOf<SnakeRunner>()
        if (activeH != null) {
            built.add(SnakeRunner(activeH, listOf(4 to 6, 3 to 6, 2 to 6), SnakeDir.RIGHT))
        }
        if (showBotsNow) {
            val botSpawns = listOf(
                listOf(8 to 2, 9 to 2, 10 to 2) to SnakeDir.LEFT,
                listOf(8 to 9, 9 to 9, 10 to 9) to SnakeDir.LEFT,
                listOf(2 to 2, 2 to 1, 2 to 0) to SnakeDir.DOWN,
            )
            bots.forEachIndexed { i, bs ->
                val (segs, sd) = botSpawns[i % botSpawns.size]
                built.add(SnakeRunner(bs, segs, sd))
            }
        }
        runners = built
        dirQueue.clear()
        food = spawnFood(built)
        eatCount = 0
        isPaused = false
        isGameOver = false
    }

    var pressedDir by remember { mutableStateOf<SnakeDir?>(null) }
    val uiScope = rememberCoroutineScope()

    fun queueDirection(next: SnakeDir) {
        if (isGameOver || tournamentDone || showSetup) return
        if (isPaused) isPaused = false
        pressedDir = next
        uiScope.launch {
            delay(140)
            if (pressedDir == next) pressedDir = null
        }
        val lastPlanned = dirQueue.lastOrNull()
            ?: runners.firstOrNull { it.seat == activeHuman }?.dir
            ?: SnakeDir.RIGHT
        if (next != lastPlanned && next != oppositeOf(lastPlanned) && dirQueue.size < 3) {
            dirQueue.addLast(next)
            audio.playTapSound()
        }
    }

    fun pickBotDir(bot: SnakeRunner, allRunners: List<SnakeRunner>): SnakeDir {
        val blocked = allRunners.filter { it.alive }.flatMap { it.segments.dropLast(1) }.toSet()
        val head = bot.segments.first()
        val candidates = SnakeDir.entries.filter { it != oppositeOf(bot.dir) }
        val safe = candidates.filter { cand ->
            val nxt = stepPoint(head, cand, gridSize, wrapWalls)
            nxt.first in 0 until gridSize && nxt.second in 0 until gridSize && nxt !in blocked
        }
        val pool = safe.ifEmpty { candidates }
        return pool.minByOrNull { cand ->
            val nxt = stepPoint(head, cand, gridSize, wrapWalls)
            abs(nxt.first - food.first) + abs(nxt.second - food.second)
        } ?: bot.dir
    }

    LaunchedEffect(isPaused, isGameOver, tournamentDone, showSetup) {
        while (!isPaused && !isGameOver && !tournamentDone && !showSetup) {
            val topScore = runners.maxOfOrNull { it.score } ?: 0
            val dynamicTick = (baseTickMs - (topScore * 3L)).coerceAtLeast(72L)
            delay(dynamicTick)

            val snapshot = runners
            var foodEaten = false
            val updated = mutableListOf<SnakeRunner>()

            val occupiedAll = snapshot.filter { it.alive }.flatMap { it.segments.dropLast(1) }.toSet()
            for (r in snapshot) {
                if (!r.alive) {
                    updated.add(r)
                    continue
                }
                val isHumanRunner = r.seat == activeHuman
                val nextDir = if (isHumanRunner) {
                    if (dirQueue.isNotEmpty()) dirQueue.removeFirst() else r.dir
                } else {
                    pickBotDir(r, snapshot)
                }
                val newHead = stepPoint(r.segments.first(), nextDir, gridSize, wrapWalls)
                val hitWall = newHead.first !in 0 until gridSize || newHead.second !in 0 until gridSize
                val hitSelf = newHead in r.segments.dropLast(1)
                val hitOther = snapshot.size > 1 && newHead in occupiedAll && newHead !in r.segments

                if (hitWall || hitSelf || hitOther) {
                    updated.add(r.copy(dir = nextDir, alive = false))
                } else if (!foodEaten && newHead == food) {
                    foodEaten = true
                    eatCount++
                    val newScore = r.score + 1
                    if (isHumanRunner && newScore > highScore) highScore = newScore
                    updated.add(r.copy(segments = listOf(newHead) + r.segments, dir = nextDir, score = newScore))
                    audio.playCorrectSound()
                } else {
                    updated.add(r.copy(segments = listOf(newHead) + r.segments.dropLast(1), dir = nextDir))
                }
            }

            runners = updated
            if (foodEaten) {
                food = spawnFood(updated)
            }

            val humanAlive = activeHuman == null || updated.any { it.seat == activeHuman && it.alive }
            val anyAlive = updated.any { it.alive }
            if (!humanAlive || !anyAlive) {
                isGameOver = true
                audio.playWrongSound()
                if (isTournamentMode && activeHuman != null) {
                    val runScore = updated.firstOrNull { it.seat == activeHuman }?.score ?: 0
                    val merged = tournamentScores + (activeHuman to runScore)
                    tournamentScores = merged
                    if (currentHumanIdx >= humanSeats.lastIndex) {
                        tournamentDone = true
                        audio.playCelebrationSound()
                    }
                }
            }
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(Modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1–4 Player Quick Presets + Customizer Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "१ जना" to mapOf(
                    SnakeColorSeat.RED to SnakeSeatMode.HUMAN, SnakeColorSeat.GREEN to SnakeSeatMode.OFF,
                    SnakeColorSeat.YELLOW to SnakeSeatMode.OFF, SnakeColorSeat.BLUE to SnakeSeatMode.OFF
                ),
                "२ जना" to mapOf(
                    SnakeColorSeat.RED to SnakeSeatMode.HUMAN, SnakeColorSeat.GREEN to SnakeSeatMode.HUMAN,
                    SnakeColorSeat.YELLOW to SnakeSeatMode.OFF, SnakeColorSeat.BLUE to SnakeSeatMode.OFF
                ),
                "४ VS बोट" to mapOf(
                    SnakeColorSeat.RED to SnakeSeatMode.HUMAN, SnakeColorSeat.GREEN to SnakeSeatMode.BOT,
                    SnakeColorSeat.YELLOW to SnakeSeatMode.BOT, SnakeColorSeat.BLUE to SnakeSeatMode.BOT
                ),
            ).forEach { (label, preset) ->
                val selected = seats == preset
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .liquidGlass(
                            shape = RoundedCornerShape(14.dp),
                            tintColor = if (selected) primaryColor else null,
                            elevation = if (selected) 3.dp else 1.dp
                        )
                        .clickable {
                            showSetup = false
                            resetRound(preset, resetTournament = true)
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .height(48.dp)
                    .liquidGlass(shape = RoundedCornerShape(14.dp), elevation = 1.dp)
                    .testTag("snake_setup_toggle")
                    .clickable { showSetup = !showSetup }
                    .padding(horizontal = 10.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("⚙️", fontSize = 18.sp)
                }
            }
        }

        // Expandable 4-Player Seat Customizer (Human / Bot / Off)
        if (showSetup) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(shape = RoundedCornerShape(18.dp), strong = true)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "सर्प खेल: ४ खेलाडी सेटअप (मान्छे / बोट / बन्द)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SnakeColorSeat.entries.forEach { sc ->
                        val mode = seats[sc] ?: SnakeSeatMode.OFF
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (mode == SnakeSeatMode.OFF) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            else sc.head.copy(alpha = 0.22f),
                            border = BorderStroke(1.5.dp, if (mode == SnakeSeatMode.OFF) Color.Gray.copy(alpha = 0.3f) else sc.head),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clickable {
                                    val candidate = seats.toMutableMap().apply { put(sc, mode.next()) }
                                    if (candidate.values.any { it != SnakeSeatMode.OFF }) {
                                        resetRound(candidate, resetTournament = true)
                                    }
                                }
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Text("${sc.emoji} ${sc.nameNe}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Text(mode.labelNe, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
                            }
                        }
                    }
                }
                Button(
                    onClick = { showSetup = false },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("सुरु गरौँ 🐍")
                }
            }
        }

        // Compact Score Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = RoundedCornerShape(16.dp), elevation = 2.dp)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isTournamentMode && activeHuman != null) {
                Text(
                    text = "${activeHuman.emoji} ${activeHuman.nameNe} को पालो • स्कोर: ${toNepaliNumber(leadScore)}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = activeHuman.head
                )
            } else if (runners.size > 1) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    runners.forEach { r ->
                        Text(
                            text = "${r.seat.emoji}${toNepaliNumber(r.score)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Text(
                    text = "स्कोर: ${toNepaliNumber(leadScore)}  •  रेकर्ड: ${toNepaliNumber(highScore)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = primaryColor
                )
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("snake_pause_button")
                    .clickable(enabled = !isGameOver) { isPaused = !isPaused }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = "पज वा सुरु",
                        tint = primaryColor
                    )
                }
            }
        }

        // Lush Garden 3D Snake Arena Board
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF15803D),
            shadowElevation = 6.dp,
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .padding(4.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFBCEB8A))
                .pointerInput(Unit) {
                    var totalDragX = 0f
                    var totalDragY = 0f
                    detectDragGestures(
                        onDragStart = { totalDragX = 0f; totalDragY = 0f },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            totalDragX += dragAmount.x
                            totalDragY += dragAmount.y
                            if (abs(totalDragX) > 14f || abs(totalDragY) > 14f) {
                                if (abs(totalDragX) > abs(totalDragY)) {
                                    queueDirection(if (totalDragX > 0) SnakeDir.RIGHT else SnakeDir.LEFT)
                                } else {
                                    queueDirection(if (totalDragY > 0) SnakeDir.DOWN else SnakeDir.UP)
                                }
                                totalDragX = 0f
                                totalDragY = 0f
                            }
                        }
                    )
                }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val cellSize = maxWidth / gridSize
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cellW = size.width / gridSize
                    val cellH = size.height / gridSize
                    // Lush Garden Grass Checkerboard
                    for (y in 0 until gridSize) {
                        for (x in 0 until gridSize) {
                            drawRect(
                                color = if ((x + y) % 2 == 0) Color(0xFFBCEB8A) else Color(0xFFA9DF72),
                                topLeft = Offset(x * cellW, y * cellH),
                                size = Size(cellW + 0.5f, cellH + 0.5f)
                            )
                        }
                    }

                    // Glowing Food Halo
                    val fx = (food.first + 0.5f) * cellW
                    val fy = (food.second + 0.5f) * cellH
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFF9C4), Color(0x66FACC15), Color.Transparent),
                            center = Offset(fx, fy),
                            radius = cellW * 0.72f
                        ),
                        radius = cellW * 0.72f,
                        center = Offset(fx, fy)
                    )

                    // Smooth Connected 3D Glossy Snakes
                    runners.filter { it.alive && it.segments.isNotEmpty() }.forEach { r ->
                        val segCount = r.segments.size
                        for (idx in segCount - 1 downTo 0) {
                            val (sx, sy) = r.segments[idx]
                            val isHead = idx == 0
                            val tTail = if (segCount > 1) idx.toFloat() / (segCount - 1) else 0f
                            val radius = if (isHead) cellW * 0.44f else cellW * (0.41f - tTail * 0.12f)
                            val cx = (sx + 0.5f) * cellW
                            val cy = (sy + 0.5f) * cellH

                            if (idx > 0) {
                                val prev = r.segments[idx - 1]
                                if (abs(prev.first - sx) <= 1 && abs(prev.second - sy) <= 1) {
                                    drawLine(
                                        color = r.seat.body,
                                        start = Offset(cx, cy),
                                        end = Offset((prev.first + 0.5f) * cellW, (prev.second + 0.5f) * cellH),
                                        strokeWidth = radius * 1.88f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }

                            // Drop shadow
                            drawCircle(
                                color = Color(0x3814532D),
                                radius = radius,
                                center = Offset(cx, cy + cellH * 0.08f)
                            )

                            // 3D Glossy Sphere
                            val baseCol = if (isHead) r.seat.head else r.seat.body
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color.White,
                                        0.28f to baseCol,
                                        1.0f to r.seat.head
                                    ),
                                    center = Offset(cx - radius * 0.30f, cy - radius * 0.32f),
                                    radius = radius * 1.15f
                                ),
                                radius = radius,
                                center = Offset(cx, cy)
                            )

                            if (!isHead && idx % 2 == 1) {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.32f),
                                    radius = radius * 0.30f,
                                    center = Offset(cx, cy)
                                )
                            }

                            if (isHead) {
                                val (dirX, dirY) = when (r.dir) {
                                    SnakeDir.RIGHT -> 1f to 0f
                                    SnakeDir.LEFT -> -1f to 0f
                                    SnakeDir.UP -> 0f to -1f
                                    SnakeDir.DOWN -> 0f to 1f
                                }
                                val perpX = -dirY
                                val perpY = dirX

                                // Cute red tongue
                                drawLine(
                                    color = Color(0xFFFF2A55),
                                    start = Offset(cx + dirX * radius * 0.9f, cy + dirY * radius * 0.9f),
                                    end = Offset(cx + dirX * radius * 1.38f, cy + dirY * radius * 1.38f),
                                    strokeWidth = (cellW * 0.08f).coerceAtLeast(2f),
                                    cap = StrokeCap.Round
                                )

                                // Expressive directional eyes
                                val eyeFwd = radius * 0.28f
                                val eyeSide = radius * 0.44f
                                val eyeR = radius * 0.30f
                                listOf(-1f, 1f).forEach { side ->
                                    val ex = cx + dirX * eyeFwd + perpX * eyeSide * side
                                    val ey = cy + dirY * eyeFwd + perpY * eyeSide * side
                                    drawCircle(Color.White, radius = eyeR, center = Offset(ex, ey))
                                    drawCircle(
                                        Color(0xFF181024),
                                        radius = eyeR * 0.55f,
                                        center = Offset(ex + dirX * eyeR * 0.28f, ey + dirY * eyeR * 0.28f)
                                    )
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .offset(x = cellSize * food.first, y = cellSize * food.second)
                        .size(cellSize)
                        .clip(CircleShape)
                        .background(
                            if (gameId == "arcade_fruit_snake") Color.Transparent
                            else Color(0xFFF59E0B)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = foodLabel,
                        fontSize = if (gameId == "arcade_fruit_snake") 20.sp else 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (gameId == "arcade_fruit_snake") Color(0xFF3E2200) else Color.White
                    )
                }

                if (isGameOver) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.68f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(14.dp)
                        ) {
                            if (isTournamentMode && !tournamentDone && currentHumanIdx < humanSeats.lastIndex) {
                                val nextHuman = humanSeats[currentHumanIdx + 1]
                                Text("${activeHuman?.emoji} स्कोर: ${toNepaliNumber(leadScore)}", style = MaterialTheme.typography.headlineSmall, color = SunYellow)
                                Text("अब ${nextHuman.emoji} ${nextHuman.nameNe} को पालो!", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Button(
                                    onClick = {
                                        currentHumanIdx++
                                        resetRound(seats, resetTournament = false)
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("${nextHuman.nameNe} सुरु गरौँ ▶")
                                }
                            } else if (tournamentDone) {
                                val ranked = tournamentScores.entries.sortedByDescending { it.value }
                                Text("🏆 विजेता तालिका", style = MaterialTheme.typography.headlineSmall, color = SunYellow)
                                ranked.forEachIndexed { i, entry ->
                                    Text(
                                        "${toNepaliNumber(i + 1)}. ${entry.key.emoji} ${entry.key.nameNe}: ${toNepaliNumber(entry.value)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { resetRound(seats, resetTournament = true) }, modifier = Modifier.height(48.dp)) {
                                        Text("फेरि खेलौँ")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val best = (ranked.firstOrNull()?.value ?: 1).coerceAtLeast(1)
                                            onGameFinished(best, best)
                                        },
                                        modifier = Modifier.height(48.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                    ) {
                                        Text("स्टार सेभ ⭐")
                                    }
                                }
                            } else {
                                Text("खेल सकियो! 🐍", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                                Text("स्कोर: ${toNepaliNumber(leadScore)}", style = MaterialTheme.typography.titleLarge, color = SunYellow)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { resetRound(seats, resetTournament = true) },
                                        modifier = Modifier.height(48.dp).testTag("snake_retry_button")
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("फेरि खेलौँ")
                                    }
                                    OutlinedButton(
                                        onClick = { onGameFinished(leadScore.coerceAtLeast(1), leadScore.coerceAtLeast(1)) },
                                        modifier = Modifier.height(48.dp).testTag("snake_save_button"),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                    ) {
                                        Text("स्टार सेभ ⭐")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Instant Touch-Down 3D D-Pad Controls (fires immediately on finger touch!)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            DPadButton(Icons.Default.KeyboardArrowUp, "माथि", "snake_up", pressed = pressedDir == SnakeDir.UP) {
                queueDirection(SnakeDir.UP)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                DPadButton(Icons.Default.KeyboardArrowLeft, "बायाँ", "snake_left", pressed = pressedDir == SnakeDir.LEFT) {
                    queueDirection(SnakeDir.LEFT)
                }
                DPadButton(Icons.Default.KeyboardArrowDown, "तल", "snake_down", pressed = pressedDir == SnakeDir.DOWN) {
                    queueDirection(SnakeDir.DOWN)
                }
                DPadButton(Icons.Default.KeyboardArrowRight, "दायाँ", "snake_right", pressed = pressedDir == SnakeDir.RIGHT) {
                    queueDirection(SnakeDir.RIGHT)
                }
            }
        }

        OutlinedButton(
            onClick = { onGameFinished(leadScore.coerceAtLeast(1), leadScore.coerceAtLeast(1)) },
            enabled = leadScore > 0 && !isGameOver,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("अहिलेको स्कोर सेभ गर्नुहोस् (⭐ +${toNepaliNumber(leadScore.coerceAtMost(20))})")
        }
    }
}

@Composable
private fun DPadButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tag: String,
    pressed: Boolean = false,
    onClick: () -> Unit
) {
    val bgColor = if (pressed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val iconTint = if (pressed) Color.White else MaterialTheme.colorScheme.primary
    Surface(
        modifier = Modifier
            .width(74.dp)
            .height(58.dp)
            .testTag(tag)
            .pointerInput(onClick) {
                detectTapGestures(
                    onPress = {
                        onClick()
                    }
                )
            },
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        shadowElevation = if (pressed) 1.dp else 6.dp,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

// =========================================================================
// 7. BALLOON POP ARCADE ENGINE (Unlimited Rounds!)
// =========================================================================
private data class BalloonItem(
    val id: Int,
    val label: String,
    val color: Color,
    val isTarget: Boolean,
)

@Composable
fun BalloonPopEngineView(
    gameId: String,
    difficulty: GameDifficulty,
    audio: SoundAndVoiceManager,
    onGameFinished: (score: Int, total: Int) -> Unit,
) {
    val totalTime = when (difficulty) {
        GameDifficulty.EASY -> 40
        GameDifficulty.MEDIUM -> 35
        GameDifficulty.HARD -> 30
    }
    var secondsLeft by remember { mutableIntStateOf(totalTime) }
    var score by remember { mutableIntStateOf(0) }
    var round by remember { mutableIntStateOf(0) }
    var targetPrompt by remember { mutableStateOf("") }
    var balloons by remember { mutableStateOf<List<BalloonItem>>(emptyList()) }
    var roundOver by remember { mutableStateOf(false) }

    val colorChoices = remember {
        listOf(
            "रातो" to Color(0xFFEF5350),
            "गुलाबी" to BrandPink,
            "नीलो" to SkyBlue,
            "हरियो" to FreshMint,
            "पहेँलो" to SunYellow,
            "बैजनी" to BerryPurple
        )
    }

    fun generateWave() {
        round++
        if (gameId == "arcade_color_balloon") {
            val target = colorChoices.random()
            targetPrompt = "‘${target.first}’ रङको बेलुन फुटाल्नुहोस्!"
            val list = MutableList(9) { idx ->
                val chosen = if (idx < 3) target else colorChoices.filter { it.first != target.first }.random()
                BalloonItem(round * 10 + idx, "🎈", chosen.second, chosen.first == target.first)
            }.shuffled()
            balloons = list
        } else {
            val targetNum = Random.nextInt(1, if (difficulty == GameDifficulty.EASY) 15 else 50)
            targetPrompt = "‘${toNepaliNumber(targetNum)} ($targetNum)’ भएको बेलुन फुटाल्नुहोस्!"
            val list = MutableList(9) { idx ->
                val isT = idx < 2
                val n = if (isT) targetNum else {
                    var other = Random.nextInt(1, 55)
                    while (other == targetNum) other = Random.nextInt(1, 55)
                    other
                }
                BalloonItem(round * 10 + idx, toNepaliNumber(n), colorChoices[idx % colorChoices.size].second, isT)
            }.shuffled()
            balloons = list
        }
    }

    LaunchedEffect(Unit) {
        generateWave()
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
        roundOver = true
        audio.playCelebrationSound()
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("⏱️ ${toNepaliNumber(secondsLeft)} से", style = MaterialTheme.typography.titleMedium, color = CoralPink)
            Text("🎈 स्कोर: ${toNepaliNumber(score)}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = targetPrompt,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(14.dp)
            )
        }
        Spacer(Modifier.height(16.dp))

        if (roundOver) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("समय सकियो! 🎉", style = MaterialTheme.typography.headlineSmall)
                    Text("जम्मा बेलुन: ${toNepaliNumber(score)}", style = MaterialTheme.typography.titleLarge, color = BrandPink)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                score = 0
                                secondsLeft = totalTime
                                roundOver = false
                                generateWave()
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("फेरि खेल्नुहोस्")
                        }
                        OutlinedButton(
                            onClick = { onGameFinished(score.coerceAtLeast(1), score.coerceAtLeast(1)) },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("स्टार सेभ ⭐")
                        }
                    }
                }
            }
        } else {
            val rows = balloons.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { balloon ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.95f)
                                    .testTag("balloon_${balloon.id}")
                                    .clickable {
                                        if (balloon.isTarget) {
                                            score++
                                            audio.playCorrectSound()
                                            generateWave()
                                        } else {
                                            audio.playWrongSound()
                                        }
                                    },
                                shape = CircleShape,
                                color = balloon.color,
                                shadowElevation = 4.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = balloon.label,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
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

// =========================================================================
// 8. TIC-TAC-TOE (vs Smart Buddy Bot - Unlimited Matches!)
// =========================================================================
@Composable
fun TicTacToeEngineView(
    difficulty: GameDifficulty,
    audio: SoundAndVoiceManager,
    onGameFinished: (score: Int, total: Int) -> Unit,
) {
    var board by remember { mutableStateOf(List(9) { "" }) }
    var wins by remember { mutableIntStateOf(0) }
    var losses by remember { mutableIntStateOf(0) }
    var draws by remember { mutableIntStateOf(0) }
    var statusText by remember { mutableStateOf("तपाईंको पालो (❌)") }
    var roundEnded by remember { mutableStateOf(false) }

    val winLines = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
        listOf(0, 4, 8), listOf(2, 4, 6)
    )

    fun checkWinner(b: List<String>): String? {
        for (line in winLines) {
            if (b[line[0]].isNotEmpty() && b[line[0]] == b[line[1]] && b[line[1]] == b[line[2]]) {
                return b[line[0]]
            }
        }
        return if (b.none { it.isEmpty() }) "DRAW" else null
    }

    fun pickBotMove(b: List<String>): Int {
        val empty = b.indices.filter { b[it].isEmpty() }
        if (empty.isEmpty()) return -1
        if (difficulty != GameDifficulty.EASY) {
            // Try winning move
            for (idx in empty) {
                val copy = b.toMutableList().apply { this[idx] = "O" }
                if (checkWinner(copy) == "O") return idx
            }
            // Block player
            for (idx in empty) {
                val copy = b.toMutableList().apply { this[idx] = "X" }
                if (checkWinner(copy) == "X") return idx
            }
        }
        if (4 in empty && difficulty == GameDifficulty.HARD) return 4
        return empty.random()
    }

    val scope = rememberCoroutineScope()

    fun resetBoard() {
        board = List(9) { "" }
        roundEnded = false
        statusText = "तपाईंको पालो (❌)"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Text("जित: ${toNepaliNumber(wins)}", style = MaterialTheme.typography.titleMedium, color = FreshMint)
            Text("बराबरी: ${toNepaliNumber(draws)}", style = MaterialTheme.typography.titleMedium, color = SunYellow)
            Text("हार: ${toNepaliNumber(losses)}", style = MaterialTheme.typography.titleMedium, color = CoralPink)
        }
        Spacer(Modifier.height(10.dp))
        Text(text = statusText, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (r in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (c in 0 until 3) {
                        val idx = r * 3 + c
                        val mark = board[idx]
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .testTag("ttt_cell_$idx")
                                .clickable(enabled = mark.isEmpty() && !roundEnded) {
                                    val afterPlayer = board.toMutableList().apply { this[idx] = "X" }
                                    board = afterPlayer
                                    audio.playTapSound()
                                    val result = checkWinner(afterPlayer)
                                    if (result == "X") {
                                        wins++
                                        roundEnded = true
                                        statusText = "स्याबास! तपाईंले जित्नुभयो! 🏆"
                                        audio.playCelebrationSound()
                                    } else if (result == "DRAW") {
                                        draws++
                                        roundEnded = true
                                        statusText = "खेल बराबरी भयो! 🤝"
                                    } else {
                                        statusText = "साथीको पालो..."
                                        scope.launch {
                                            delay(150L)
                                            val botIdx = pickBotMove(afterPlayer)
                                            if (botIdx >= 0) {
                                                val afterBot = afterPlayer.toMutableList().apply { this[botIdx] = "O" }
                                                board = afterBot
                                                when (checkWinner(afterBot)) {
                                                    "O" -> {
                                                        losses++
                                                        roundEnded = true
                                                        statusText = "फेरि प्रयास गरौँ! (O जित्यो)"
                                                        audio.playWrongSound()
                                                    }
                                                    "DRAW" -> {
                                                        draws++
                                                        roundEnded = true
                                                        statusText = "खेल बराबरी भयो! 🤝"
                                                    }
                                                    else -> statusText = "तपाईंको पालो (❌)"
                                                }
                                            }
                                        }
                                    }
                                },
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = when (mark) {
                                        "X" -> "❌"
                                        "O" -> "⭕"
                                        else -> ""
                                    },
                                    fontSize = 42.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { resetBoard() },
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Text("नयाँ म्याच")
            }
            OutlinedButton(
                onClick = { onGameFinished(wins.coerceAtLeast(1), (wins + losses + draws).coerceAtLeast(1)) },
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Text("स्टार सेभ ⭐")
            }
        }
    }
}

// =========================================================================
// 9. CATCH FALLING FRUITS / STARS GAME
// =========================================================================
private data class FallingItem(
    val id: Int,
    val xFraction: Float,
    val yFraction: Float,
    val emoji: String,
    val isGood: Boolean,
)

@Composable
fun CatchGameEngineView(
    gameId: String,
    difficulty: GameDifficulty,
    audio: SoundAndVoiceManager,
    onGameFinished: (score: Int, total: Int) -> Unit,
) {
    var basketX by remember { mutableFloatStateOf(0.5f) }
    var score by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    val items = remember { mutableStateListOf<FallingItem>() }
    var nextId by remember { mutableIntStateOf(1) }
    var gameOver by remember { mutableStateOf(false) }

    val speed = when (difficulty) {
        GameDifficulty.EASY -> 0.025f
        GameDifficulty.MEDIUM -> 0.036f
        GameDifficulty.HARD -> 0.048f
    }
    val goodEmojis = if (gameId == "arcade_catch_stars") listOf("⭐", "🌟", "✨", "💎") else listOf("🍎", "🍌", "🥭", "🍓")

    LaunchedEffect(gameOver) {
        var ticks = 0
        while (!gameOver) {
            delay(45L)
            ticks++
            if (ticks % 16 == 0) {
                val isGood = Random.nextFloat() > 0.22f
                items.add(
                    FallingItem(
                        id = nextId++,
                        xFraction = Random.nextFloat() * 0.84f + 0.08f,
                        yFraction = 0.0f,
                        emoji = if (isGood) goodEmojis.random() else "💣",
                        isGood = isGood
                    )
                )
            }
            val updated = mutableListOf<FallingItem>()
            for (item in items) {
                val ny = item.yFraction + speed
                if (ny >= 0.82f && ny <= 0.94f && abs(item.xFraction - basketX) < 0.14f) {
                    if (item.isGood) {
                        score++
                        audio.playCorrectSound()
                    } else {
                        lives--
                        audio.playWrongSound()
                        if (lives <= 0) gameOver = true
                    }
                } else if (ny <= 1.0f) {
                    updated.add(item.copy(yFraction = ny))
                }
            }
            items.clear()
            items.addAll(updated)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("❤️".repeat(lives.coerceAtLeast(0)), fontSize = 20.sp)
            Text("स्कोर: ${toNepaliNumber(score)}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        basketX = (basketX + dragAmount.x / size.width.toFloat()).coerceIn(0.1f, 0.9f)
                    }
                }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val w = maxWidth
                val h = maxHeight
                items.forEach { item ->
                    Text(
                        text = item.emoji,
                        fontSize = 28.sp,
                        modifier = Modifier.offset {
                            IntOffset(
                                ((item.xFraction * w.toPx()) - 14.dp.toPx()).roundToInt(),
                                (item.yFraction * h.toPx()).roundToInt()
                            )
                        }
                    )
                }
                // Basket
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                ((basketX * w.toPx()) - 34.dp.toPx()).roundToInt(),
                                (0.84f * h.toPx()).roundToInt()
                            )
                        }
                        .size(width = 68.dp, height = 42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🧺", fontSize = 24.sp)
                }

                if (gameOver) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("खेल सकियो!", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                            Text("स्कोर: ${toNepaliNumber(score)}", style = MaterialTheme.typography.titleLarge, color = SunYellow)
                            Spacer(Modifier.height(10.dp))
                            Button(onClick = {
                                score = 0
                                lives = 3
                                items.clear()
                                gameOver = false
                            }) {
                                Text("फेरि खेल्नुहोस्")
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            DPadButton(Icons.Default.KeyboardArrowLeft, "बायाँ", "catch_left") {
                basketX = (basketX - 0.14f).coerceAtLeast(0.1f)
            }
            OutlinedButton(
                onClick = { onGameFinished(score.coerceAtLeast(1), score.coerceAtLeast(1)) },
                modifier = Modifier.height(54.dp)
            ) {
                Text("स्टार सेभ ⭐")
            }
            DPadButton(Icons.Default.KeyboardArrowRight, "दायाँ", "catch_right") {
                basketX = (basketX + 0.14f).coerceAtMost(0.9f)
            }
        }
    }
}

// =========================================================================
// 10. ENDLESS QUIZ STREAK ENGINE (Infinite procedural questions!)
// =========================================================================
@Composable
fun EndlessQuizEngineView(
    gameId: String,
    difficulty: GameDifficulty,
    audio: SoundAndVoiceManager,
    onGameFinished: (score: Int, total: Int) -> Unit,
) {
    val generatorId = when (gameId) {
        "nepali_endless_quiz" -> listOf("nepali_swar_vyanjan", "nepali_akshar_chinne").random()
        "english_endless_quiz" -> "english_abc"
        else -> listOf("math_add_sub", "math_counting", "math_multiplication").random()
    }
    var roundSeed by remember { mutableIntStateOf(0) }
    var currentQ by remember(roundSeed) {
        mutableStateOf(GameQuestionGenerator.generateQuiz(generatorId, difficulty).first())
    }
    var lives by remember { mutableIntStateOf(3) }
    var streak by remember { mutableIntStateOf(0) }
    var totalAnswered by remember { mutableIntStateOf(0) }
    var chosen by remember(roundSeed) { mutableStateOf<Int?>(null) }

    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("❤️".repeat(lives.coerceAtLeast(0)), fontSize = 20.sp)
            Text("♾️ स्कोर: ${toNepaliNumber(streak)}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(14.dp))

        if (lives <= 0) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("अनलिमिटेड दौड सकियो! 🏆", style = MaterialTheme.typography.headlineSmall)
                    Text("सही उत्तर: ${toNepaliNumber(streak)} / ${toNepaliNumber(totalAnswered)}", style = MaterialTheme.typography.titleLarge, color = FreshMint)
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { onGameFinished(streak, totalAnswered.coerceAtLeast(1)) },
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text("स्टार सेभ गर्नुहोस् ⭐")
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (currentQ.visualEmoji.isNotBlank()) {
                        Text(currentQ.visualEmoji, fontSize = 42.sp)
                        Spacer(Modifier.height(8.dp))
                    }
                    Text(currentQ.promptNe, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(16.dp))
            currentQ.options.chunked(2).forEachIndexed { rIdx, rowOpts ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowOpts.forEachIndexed { cIdx, opt ->
                        val idx = rIdx * 2 + cIdx
                        val isCorrect = idx == currentQ.correctIndex
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 76.dp)
                                .clickable(enabled = chosen == null) {
                                    chosen = idx
                                    totalAnswered++
                                    if (isCorrect) {
                                        streak++
                                        audio.playCorrectSound()
                                    } else {
                                        lives--
                                        audio.playWrongSound()
                                    }
                                    scope.launch {
                                        delay(260L)
                                        if (lives > 0) roundSeed++
                                    }
                                },
                            shape = RoundedCornerShape(20.dp),
                            color = when {
                                chosen != null && isCorrect -> FreshMintContainer
                                chosen == idx && !isCorrect -> CoralPink.copy(alpha = 0.25f)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                                Text(opt, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = { onGameFinished(streak.coerceAtLeast(1), totalAnswered.coerceAtLeast(1)) },
                enabled = totalAnswered > 0,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("दौड रोकेर स्टार सेभ गरौँ ⭐")
            }
        }
    }
}

// =========================================================================
// 11. RAINBOW PIANO / MELODY MEMORY ENGINE
// =========================================================================
@Composable
fun MusicPianoEngineView(
    audio: SoundAndVoiceManager,
    onGameFinished: (score: Int, total: Int) -> Unit,
) {
    val keys = remember {
        listOf(
            "सा" to BrandPink,
            "रे" to SunYellow,
            "ग" to FreshMint,
            "म" to SkyBlue,
            "प" to BerryPurple,
            "ध" to CoralPink,
        )
    }
    var sequence by remember { mutableStateOf(listOf(Random.nextInt(keys.size))) }
    var playerIdx by remember { mutableIntStateOf(0) }
    var litKey by remember { mutableStateOf<Int?>(null) }
    var isPlayingBack by remember { mutableStateOf(true) }
    var level by remember { mutableIntStateOf(1) }
    var status by remember { mutableStateOf("धुन ध्यान दिएर हेर्नुहोस्...") }
    var gameOver by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(sequence) {
        if (gameOver) return@LaunchedEffect
        isPlayingBack = true
        status = "धुन ध्यान दिएर हेर्नुहोस्..."
        delay(220L)
        for (note in sequence) {
            litKey = note
            audio.playTapSound()
            delay(200L)
            litKey = null
            delay(90L)
        }
        isPlayingBack = false
        status = "अब उही क्रममा बटन थिच्नुहोस्!"
    }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("🎹 स्तर: ${toNepaliNumber(level)}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(6.dp))
        Text(status, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(18.dp))

        keys.chunked(3).forEachIndexed { rIdx, rowKeys ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowKeys.forEachIndexed { cIdx, (label, color) ->
                    val kIdx = rIdx * 3 + cIdx
                    val active = litKey == kIdx
                    val bg by animateColorAsState(
                        targetValue = if (active) Color.White else color,
                        label = "pianoKey"
                    )
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp)
                            .testTag("piano_key_$kIdx")
                            .clickable(enabled = !isPlayingBack && !gameOver) {
                                audio.playTapSound()
                                scope.launch {
                                    litKey = kIdx
                                    delay(80L)
                                    litKey = null
                                }
                                if (sequence[playerIdx] == kIdx) {
                                    playerIdx++
                                    if (playerIdx >= sequence.size) {
                                        level++
                                        playerIdx = 0
                                        audio.playCorrectSound()
                                        sequence = sequence + Random.nextInt(keys.size)
                                    }
                                } else {
                                    audio.playWrongSound()
                                    gameOver = true
                                    status = "राम्रो प्रयास! तपाईं स्तर ${toNepaliNumber(level)} सम्म पुग्नुभयो!"
                                }
                            },
                        shape = RoundedCornerShape(22.dp),
                        color = bg,
                        border = BorderStroke(3.dp, color.copy(alpha = 0.8f)),
                        shadowElevation = if (active) 8.dp else 3.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (active) color else Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (gameOver) {
                Button(
                    onClick = {
                        level = 1
                        playerIdx = 0
                        gameOver = false
                        sequence = listOf(Random.nextInt(keys.size))
                    },
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Text("फेरि खेलौँ")
                }
            }
            OutlinedButton(
                onClick = { onGameFinished(level, level) },
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Text("स्टार सेभ ⭐")
            }
        }
    }
}
