package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.localizedNumber
import com.example.i18n.tr
import com.example.ui.theme.FreshMint
import com.example.ui.theme.SunYellow
import com.example.ui.theme.liquidGlass
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

internal enum class LudoScreen {
    SETUP,
    PLAYING,
}

internal enum class LudoColor(
    val nameNe: String,
    val nameEn: String,
    val emoji: String,
    val startOffset: Int,
    val color: Color,
    val soft: Color,
    val ring: Color,
    val textOnColor: Color,
    val defaultNameNe: String,
    val defaultNameEn: String,
) {
    RED(
        nameNe = "रातो",
        nameEn = "Red",
        emoji = "❤️",
        startOffset = 0,
        color = Color(0xFFE03E62),
        soft = Color(0xFFF6C2CE),
        ring = Color(0xFFFFF4F8),
        textOnColor = Color(0xFFFFF4F8),
        defaultNameNe = "खेलाडी १",
        defaultNameEn = "Player 1",
    ),
    GREEN(
        nameNe = "हरियो",
        nameEn = "Green",
        emoji = "💚",
        startOffset = 13,
        color = Color(0xFF18A679),
        soft = Color(0xFFC2ECE0),
        ring = Color(0xFFF2FFF9),
        textOnColor = Color(0xFFF2FFF9),
        defaultNameNe = "खेलाडी २",
        defaultNameEn = "Player 2",
    ),
    YELLOW(
        nameNe = "पहेँलो",
        nameEn = "Yellow",
        emoji = "💛",
        startOffset = 26,
        color = Color(0xFFEBAA00),
        soft = Color(0xFFF9E5A5),
        ring = Color(0xFF422A00),
        textOnColor = Color(0xFF3E2600),
        defaultNameNe = "बोट १",
        defaultNameEn = "Bot 1",
    ),
    BLUE(
        nameNe = "नीलो",
        nameEn = "Blue",
        emoji = "💙",
        startOffset = 39,
        color = Color(0xFF2882E0),
        soft = Color(0xFFC7E0FA),
        ring = Color(0xFFF2F8FF),
        textOnColor = Color(0xFFF2F8FF),
        defaultNameNe = "बोट २",
        defaultNameEn = "Bot 2",
    );

    fun colorName(isEnglish: Boolean): String = if (isEnglish) nameEn else nameNe
}

internal enum class SeatType(
    val shortIcon: String,
    val labelNe: String,
    val labelEn: String,
) {
    HUMAN("👤", "मान्छे", "Human"),
    BOT("🤖", "बोट", "Bot"),
    OFF("✖", "बन्द", "Off");

    fun next(): SeatType = when (this) {
        HUMAN -> BOT
        BOT -> OFF
        OFF -> HUMAN
    }
}

internal fun resolvePlayerDisplayName(
    color: LudoColor,
    rawName: String,
    seat: SeatType,
    isEnglish: Boolean,
): String {
    val trimmed = rawName.trim()
    if (trimmed.isNotEmpty()) return trimmed
    return if (seat == SeatType.BOT) {
        if (isEnglish) "Bot ${color.nameEn}" else "बोट ${color.nameNe}"
    } else {
        if (isEnglish) color.defaultNameEn else color.defaultNameNe
    }
}

@Composable
internal fun LudoSetupScreen(
    seats: Map<LudoColor, SeatType>,
    playerNames: Map<LudoColor, String>,
    isEnglish: Boolean,
    warningText: String?,
    voiceStatusText: String,
    onSelectPreset: (Map<LudoColor, SeatType>) -> Unit,
    onToggleSeat: (LudoColor) -> Unit,
    onNameChange: (LudoColor, String) -> Unit,
    onTestSound: () -> Unit,
    onStartGame: () -> Unit,
) {
    val activeCount = seats.values.count { it != SeatType.OFF }

    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .liquidGlass(shape = RoundedCornerShape(24.dp), strong = true, elevation = 5.dp)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title Banner
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "🎲 " + tr("लुडो खेलाडी सेटअप", "Ludo Player Setup"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Text(
                text = tr(
                    "खेलाडी संख्या छान्नुहोस् र सबैको नाम लेख्नुहोस् (ताकि कुन गोटी कसको हो सजिलै चिनियोस्!)",
                    "Choose players and enter names so everyone clearly knows their color!"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        // Quick 2 / 3 / 4 Player Presets
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val presets = listOf(
                Triple(2, tr("२ जना", "2 Players"), mapOf(
                    LudoColor.RED to SeatType.HUMAN, LudoColor.GREEN to SeatType.OFF,
                    LudoColor.YELLOW to SeatType.HUMAN, LudoColor.BLUE to SeatType.OFF
                )),
                Triple(3, tr("३ जना", "3 Players"), mapOf(
                    LudoColor.RED to SeatType.HUMAN, LudoColor.GREEN to SeatType.HUMAN,
                    LudoColor.YELLOW to SeatType.HUMAN, LudoColor.BLUE to SeatType.OFF
                )),
                Triple(4, tr("४ जना", "4 Players"), mapOf(
                    LudoColor.RED to SeatType.HUMAN, LudoColor.GREEN to SeatType.HUMAN,
                    LudoColor.YELLOW to SeatType.HUMAN, LudoColor.BLUE to SeatType.HUMAN
                )),
            )
            presets.forEach { (count, label, presetSeats) ->
                val selected = activeCount == count
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    border = BorderStroke(
                        1.5.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ludo_preset_${count}p")
                        .clickable { onSelectPreset(presetSeats) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Per-Color Name Input Rows
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LudoColor.entries.forEach { lc ->
                val seat = seats[lc] ?: SeatType.OFF
                val enabled = seat != SeatType.OFF
                val currentName = playerNames[lc].orEmpty()

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (enabled) lc.color.copy(alpha = 0.14f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        width = if (enabled) 1.5.dp else 1.dp,
                        color = if (enabled) lc.color.copy(alpha = 0.85f) else Color.Gray.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Color Swatch + Name Label
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(50.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (enabled) lc.color else lc.color.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (enabled) seat.shortIcon else "✖",
                                    fontSize = 13.sp
                                )
                            }
                            Text(
                                text = lc.colorName(isEnglish),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }

                        // Editable Custom Name Field
                        OutlinedTextField(
                            value = currentName,
                            onValueChange = { if (it.length <= 14) onNameChange(lc, it) },
                            enabled = enabled,
                            singleLine = true,
                            label = {
                                Text(
                                    text = if (enabled) {
                                        tr("${lc.nameNe} नाम", "${lc.nameEn} Name")
                                    } else {
                                        tr("बन्द छ", "Disabled")
                                    },
                                    maxLines = 1
                                )
                            },
                            placeholder = {
                                Text(
                                    text = if (seat == SeatType.BOT) {
                                        tr("बोट ${lc.nameNe}", "Bot ${lc.nameEn}")
                                    } else {
                                        tr(lc.defaultNameNe, lc.defaultNameEn)
                                    },
                                    maxLines = 1
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = lc.color,
                                focusedLabelColor = lc.color,
                                cursorColor = lc.color,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ludo_name_input_${lc.name.lowercase()}")
                        )

                        // Seat Type Cycle Pill (Human / Bot / Off)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when (seat) {
                                SeatType.HUMAN -> lc.color
                                SeatType.BOT -> SunYellow
                                SeatType.OFF -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("ludo_seat_${lc.name.lowercase()}")
                                .clickable { onToggleSeat(lc) }
                                .padding(horizontal = 10.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${seat.shortIcon} ${tr(seat.labelNe, seat.labelEn)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = when (seat) {
                                        SeatType.HUMAN -> lc.textOnColor
                                        SeatType.BOT -> Color(0xFF3E2600)
                                        SeatType.OFF -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!warningText.isNullOrBlank()) {
            Text(
                text = warningText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        // Quick Sound Test + Media Volume Hint Row
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ludo_test_sound_button")
                .clickable(onClick = onTestSound)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = tr("आवाज जाँच", "Test Sound"),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (voiceStatusText.contains("शून्य") || voiceStatusText.contains("0")) {
                        voiceStatusText
                    } else {
                        tr("🔊 आवाज जाँच्न यहाँ ट्याप गर्नुहोस्", "🔊 Tap here to test game sound & voice")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f),
                    maxLines = 2
                )
            }
        }

        // Big Start Game Button
        Button(
            onClick = onStartGame,
            enabled = activeCount >= 2,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("ludo_start_game_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = FreshMint, contentColor = Color(0xFF042B20))
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(
                text = tr(
                    "खेल सुरु गर्नुहोस्! (${localizedNumber(activeCount)} जना)",
                    "Start Game! (${activeCount} Players)"
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
internal fun LudoPlayerChipStrip(
    activeColors: List<LudoColor>,
    seats: Map<LudoColor, SeatType>,
    playerNames: Map<LudoColor, String>,
    tokens: Map<LudoColor, List<Int>>,
    turnColor: LudoColor,
    winners: List<LudoColor>,
    isEnglish: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        activeColors.forEach { lc ->
            val seat = seats[lc] ?: SeatType.OFF
            val isTurn = lc == turnColor && winners.size < activeColors.size
            val homeCount = tokens[lc]?.count { it >= 56 } ?: 0
            val rankIndex = winners.indexOf(lc)
            val displayName = resolvePlayerDisplayName(lc, playerNames[lc].orEmpty(), seat, isEnglish)
            val scale by animateFloatAsState(
                targetValue = if (isTurn) 1.05f else 1f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = 700f),
                label = "player_chip_scale_${lc.name}"
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = if (isTurn) lc.color else lc.color.copy(alpha = 0.16f),
                border = BorderStroke(
                    width = if (isTurn) 2.5.dp else 1.2.dp,
                    color = if (isTurn) SunYellow else lc.color.copy(alpha = 0.7f)
                ),
                modifier = Modifier.scale(scale)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(if (isTurn) lc.textOnColor else lc.color)
                    )
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isTurn) FontWeight.ExtraBold else FontWeight.Bold,
                        color = if (isTurn) lc.textOnColor else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 86.dp)
                    )
                    Text(
                        text = when {
                            rankIndex >= 0 -> if (rankIndex == 0) "🥇" else if (rankIndex == 1) "🥈" else "🥉"
                            else -> "${localizedNumber(homeCount)}/4"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isTurn) lc.textOnColor.copy(alpha = 0.95f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
internal fun LudoYardNameBadge(
    color: LudoColor,
    name: String,
    seat: SeatType,
    isActiveTurn: Boolean,
    rankIndex: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isActiveTurn) SunYellow else Color.Black.copy(alpha = 0.62f),
        border = BorderStroke(
            width = if (isActiveTurn) 1.8.dp else 1.dp,
            color = if (isActiveTurn) color.color else Color.White.copy(alpha = 0.85f)
        ),
        shadowElevation = if (isActiveTurn) 4.dp else 1.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = when {
                    rankIndex == 0 -> "🏆"
                    rankIndex == 1 -> "🥈"
                    rankIndex == 2 -> "🥉"
                    else -> seat.shortIcon
                },
                fontSize = 10.sp
            )
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = if (isActiveTurn) Color(0xFF3A2400) else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 88.dp)
            )
        }
    }
}

private data class ConfettiParticle(
    val xFraction: Float,
    val speed: Float,
    val sizeDp: Float,
    val phase: Float,
    val swayAmp: Float,
    val spinSpeed: Float,
    val color: Color,
    val isCircle: Boolean,
)

@Composable
internal fun LudoWinnerCelebrationOverlay(
    winners: List<LudoColor>,
    seats: Map<LudoColor, SeatType>,
    playerNames: Map<LudoColor, String>,
    isEnglish: Boolean,
    onRematch: () -> Unit,
    onEditNames: () -> Unit,
    onSaveAndExit: () -> Unit,
) {
    val firstWinner = winners.firstOrNull() ?: return
    val firstName = resolvePlayerDisplayName(
        color = firstWinner,
        rawName = playerNames[firstWinner].orEmpty(),
        seat = seats[firstWinner] ?: SeatType.HUMAN,
        isEnglish = isEnglish
    )

    val particles = remember {
        val palette = listOf(
            Color(0xFFFFD54F),
            Color(0xFFFF4F79),
            Color(0xFF2ED5A8),
            Color(0xFF42A5F5),
            Color(0xFFAB47BC),
            Color(0xFFFF7043),
            Color(0xFFFFFFFF),
        )
        val rng = Random(2026)
        List(58) {
            ConfettiParticle(
                xFraction = rng.nextFloat(),
                speed = 0.35f + rng.nextFloat() * 0.75f,
                sizeDp = 5f + rng.nextFloat() * 7f,
                phase = rng.nextFloat(),
                swayAmp = 0.02f + rng.nextFloat() * 0.045f,
                spinSpeed = (if (rng.nextBoolean()) 1f else -1f) * (120f + rng.nextFloat() * 260f),
                color = palette[rng.nextInt(palette.size)],
                isCircle = rng.nextFloat() < 0.35f
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "ludo_celebration")
    val confettiTime by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_fall"
    )
    val trophyBounce by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 580, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "trophy_bounce"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = RoundedCornerShape(26.dp), tintColor = firstWinner.color, strong = true, elevation = 10.dp)
            .clip(RoundedCornerShape(26.dp))
    ) {
        // Confetti Celebration Burst Canvas Behind Card Content
        Canvas(
            modifier = Modifier
                .matchParentSize()
        ) {
            particles.forEach { p ->
                val yProg = (p.phase + confettiTime * p.speed * 1.4f) % 1.15f - 0.08f
                val sway = sin(confettiTime * 2f * PI + p.phase * 12f).toFloat() * p.swayAmp
                val px = (p.xFraction + sway).coerceIn(0f, 1f) * size.width
                val py = yProg * size.height
                val pxSize = p.sizeDp.dp.toPx()
                val angle = (confettiTime * p.spinSpeed + p.phase * 360f) % 360f

                rotate(degrees = angle, pivot = Offset(px, py)) {
                    if (p.isCircle) {
                        drawCircle(
                            color = p.color.copy(alpha = 0.9f),
                            radius = pxSize * 0.45f,
                            center = Offset(px, py)
                        )
                    } else {
                        drawRect(
                            color = p.color.copy(alpha = 0.9f),
                            topLeft = Offset(px - pxSize / 2f, py - pxSize * 0.32f),
                            size = Size(pxSize, pxSize * 0.64f)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.14f))
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Bouncing Trophy + Pulsing Radiant Glow
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .scale(trophyBounce),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    SunYellow.copy(alpha = glowPulse),
                                    firstWinner.color.copy(alpha = glowPulse * 0.5f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Surface(
                    shape = CircleShape,
                    color = firstWinner.color,
                    border = BorderStroke(3.dp, SunYellow),
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(76.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("👑", fontSize = 36.sp)
                    }
                }
            }

            // Winner Headline
            Surface(
                shape = RoundedCornerShape(50),
                color = SunYellow,
                shadowElevation = 3.dp
            ) {
                Text(
                    text = tr("🏆 विजेता घोषणा! 🏆", "🏆 CHAMPION! 🏆"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF3A2400),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                )
            }

            Text(
                text = firstName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = tr(
                    "बधाई छ! ${firstWinner.nameNe} गोटीका ${firstName} ले लुडो जित्नुभयो! 🎉",
                    "Congratulations! ${firstName} (${firstWinner.nameEn}) won the Ludo match! 🎉"
                ),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            // Podium Rankings Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = tr("अन्तिम नतिजा", "Final Rankings"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    winners.forEachIndexed { idx, lc ->
                        val seat = seats[lc] ?: SeatType.HUMAN
                        val pName = resolvePlayerDisplayName(lc, playerNames[lc].orEmpty(), seat, isEnglish)
                        val medal = when (idx) {
                            0 -> "🥇"
                            1 -> "🥈"
                            2 -> "🥉"
                            else -> "🏅"
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = lc.color.copy(alpha = if (idx == 0) 0.24f else 0.12f),
                            border = BorderStroke(
                                if (idx == 0) 1.5.dp else 1.dp,
                                lc.color.copy(alpha = if (idx == 0) 0.9f else 0.4f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(medal, fontSize = 20.sp)
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(lc.color)
                                    )
                                    Text(
                                        text = pName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (idx == 0) FontWeight.ExtraBold else FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "${localizedNumber(idx + 1)}. ${lc.colorName(isEnglish)} ${seat.shortIcon}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Rematch & Edit Names Buttons
            Button(
                onClick = onRematch,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("ludo_rematch_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FreshMint, contentColor = Color(0xFF042B20))
            ) {
                Icon(Icons.Default.Replay, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(
                    tr("फेरि खेल्नुहोस्", "Play Again"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEditNames,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ludo_edit_names_after_win_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(tr("नाम बदल्नुहोस्", "Edit Names"), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onSaveAndExit,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ludo_save_stars_after_win_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = SunYellow, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(tr("स्टार सेभ", "Save Stars"), maxLines = 1)
                }
            }
        }
    }
}
