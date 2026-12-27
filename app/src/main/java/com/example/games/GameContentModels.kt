package com.example.games

data class QuizQuestion(
    val promptNe: String,
    val visualEmoji: String = "",
    val options: List<String>,
    val correctIndex: Int,
    val voicePromptNe: String = promptNe,
)

data class MemoryCardItem(
    val uniqueId: Int,
    val pairKey: String,
    val emoji: String,
    val label: String,
)

data class SpellingChallenge(
    val promptNe: String,
    val visualEmoji: String,
    val targetUnits: List<String>,
    val decoyUnits: List<String>,
    val voicePromptNe: String = promptNe,
)

data class MatchPairItem(
    val id: String,
    val leftLabel: String,
    val leftEmoji: String,
    val rightLabel: String,
    val rightEmoji: String = "",
)

data class PuzzleTileItem(
    val correctIndex: Int,
    val label: String,
    val emoji: String,
)

data class PuzzleBoardSpec(
    val titleNe: String,
    val hintNe: String,
    val gridColumns: Int,
    val orderedTiles: List<PuzzleTileItem>,
)
