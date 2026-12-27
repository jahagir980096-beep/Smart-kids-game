package com.example.data

enum class GameCategory(
    val code: String,
    val titleNe: String,
    val titleEn: String,
    val emoji: String
) {
    ARCADE("ARCADE", "आर्केड र अनलिमिटेड", "Arcade & Unlimited", "🐍"),
    NEPALI("NEPALI", "नेपाली सिकाइ", "Nepali Learning", "अआ"),
    ENGLISH("ENGLISH", "अङ्ग्रेजी सिकाइ", "English Learning", "🔤"),
    MATH("MATH", "गणित खेल", "Mathematics", "🔢"),
    FUN("FUN", "रमाइलो सिकाइ", "Fun Learning", "🎨");

    companion object {
        fun fromCode(raw: String?): GameCategory =
            entries.firstOrNull { it.code == raw } ?: NEPALI
    }
}

enum class GameDifficulty(
    val code: String,
    val labelNe: String,
    val labelEn: String,
    val bonusStar: Int
) {
    EASY("EASY", "सजिलो", "Easy", 1),
    MEDIUM("MEDIUM", "मध्यम", "Medium", 2),
    HARD("HARD", "कठिन", "Hard", 3);

    companion object {
        fun fromCode(raw: String?): GameDifficulty =
            entries.firstOrNull { it.code == raw } ?: EASY
    }
}

enum class GameEngineType {
    QUIZ,
    MEMORY_MATCH,
    SPELLING_BUILDER,
    MATCH_PAIRS,
    PICTURE_PUZZLE,
    SNAKE,
    BALLOON_POP,
    TIC_TAC_TOE,
    CATCH_GAME,
    ENDLESS_QUIZ,
    MUSIC_PIANO,
    LUDO,
}

data class StudentProfile(
    val id: String = "local_student",
    val studentName: String = "सानो साथी",
    val gradeLevel: String = "कक्षा १",
    val avatarEmoji: String = "🦁",
    val totalStars: Long = 0L,
    val rewardPoints: Long = 0L,
    val gamesPlayed: Long = 0L,
    val correctAnswers: Long = 0L,
    val totalQuestions: Long = 0L,
    val learningTimeSeconds: Long = 0L,
    val currentLevel: Long = 1L,
    val dailyChallengeDate: String = "",
    val dailyChallengeProgress: Long = 0L,
    val dailyChallengeCompleted: Boolean = false,
    val unlockedBadges: List<String> = emptyList(),
    val completedGameIds: List<String> = emptyList(),
    val completedLessonIds: List<String> = emptyList(),
    val voiceEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val themeMode: String = "LIGHT",
    val autoUpdateEnabled: Boolean = true,
    val updateFeedUrl: String = "jahagir980096-beep/Smart-kids-game",
    val lastUpdateCheckMillis: Long = 0L,
)

data class GameSession(
    val id: String = "",
    val gameId: String = "",
    val gameTitle: String = "",
    val category: String = GameCategory.NEPALI.code,
    val difficulty: String = GameDifficulty.EASY.code,
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    val starsEarned: Long = 0L,
    val durationSeconds: Long = 0L,
    val completed: Boolean = true,
    val playedDate: String = "",
    val createdAtMillis: Long = 0L,
)

data class PlayZoneGame(
    val id: String,
    val titleNe: String,
    val titleEn: String,
    val subtitleNe: String,
    val emoji: String,
    val category: GameCategory,
    val engineType: GameEngineType,
    val voiceIntroNe: String,
    val isUnlimited: Boolean = false,
)

data class AchievementBadge(
    val id: String,
    val titleNe: String,
    val titleEn: String,
    val descriptionNe: String,
    val emoji: String,
)

data class SchoolLesson(
    val id: String,
    val subjectNe: String,
    val titleNe: String,
    val titleEn: String,
    val emoji: String,
    val summaryNe: String,
    val keyPointsNe: List<String>,
    val linkedGameId: String,
)

data class SubjectPerformance(
    val category: GameCategory,
    val sessionsCount: Int,
    val correctAnswers: Int,
    val totalQuestions: Int,
    val totalSeconds: Int,
) {
    val accuracyPercent: Int
        get() = if (totalQuestions > 0) ((correctAnswers * 100) / totalQuestions) else 0
}

data class ParentAnalytics(
    val totalLearningSeconds: Long,
    val overallAccuracyPercent: Int,
    val totalSessions: Int,
    val subjectBreakdown: List<SubjectPerformance>,
    val strongestSubject: SubjectPerformance?,
    val weakestSubject: SubjectPerformance?,
    val recentSessions: List<GameSession>,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
