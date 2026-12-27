package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PlayZoneRepository(
    private val dao: PlayZoneDao
) {
    fun todayDateString(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date())
    }

    fun observeStudentProfile(): Flow<StudentProfile?> =
        dao.observeProfile().map { it?.toDomain() }

    fun observeGameSessions(): Flow<List<GameSession>> =
        dao.observeSessions().map { list -> list.map { it.toDomain() } }

    suspend fun ensureStudentProfile(): Result<Unit> = runCatching {
        val existing = dao.getProfileOnce()
        if (existing == null) {
            dao.upsertProfile(
                StudentProfileEntity(
                    id = LOCAL_PROFILE_ID,
                    studentName = "सानो साथी",
                    gradeLevel = "कक्षा १",
                    avatarEmoji = "🦁",
                    dailyChallengeDate = todayDateString(),
                    themeMode = "LIGHT",
                    autoUpdateEnabled = true,
                )
            )
        }
    }

    suspend fun updateProfileSettings(
        studentName: String,
        gradeLevel: String,
        avatarEmoji: String,
        voiceEnabled: Boolean,
        soundEnabled: Boolean
    ): Result<Unit> = runCatching {
        val current = dao.getProfileOnce()?.toDomain() ?: StudentProfile(dailyChallengeDate = todayDateString())
        val updated = current.copy(
            studentName = studentName.trim().ifBlank { "सानो साथी" }.take(60),
            gradeLevel = gradeLevel.trim().ifBlank { "कक्षा १" }.take(30),
            avatarEmoji = avatarEmoji.trim().ifBlank { "🦁" }.take(16),
            voiceEnabled = voiceEnabled,
            soundEnabled = soundEnabled
        )
        dao.upsertProfile(StudentProfileEntity.fromDomain(updated))
    }

    suspend fun updateThemeMode(themeMode: String): Result<Unit> = runCatching {
        val current = dao.getProfileOnce()?.toDomain() ?: StudentProfile(dailyChallengeDate = todayDateString())
        dao.upsertProfile(StudentProfileEntity.fromDomain(current.copy(themeMode = themeMode)))
    }

    suspend fun updateAutoUpdateSettings(
        enabled: Boolean,
        feedUrl: String,
        lastCheckMillis: Long? = null
    ): Result<Unit> = runCatching {
        val current = dao.getProfileOnce()?.toDomain() ?: StudentProfile(dailyChallengeDate = todayDateString())
        dao.upsertProfile(
            StudentProfileEntity.fromDomain(
                current.copy(
                    autoUpdateEnabled = enabled,
                    updateFeedUrl = feedUrl.trim(),
                    lastUpdateCheckMillis = lastCheckMillis ?: current.lastUpdateCheckMillis
                )
            )
        )
    }

    suspend fun completeLesson(
        currentProfile: StudentProfile,
        lessonId: String
    ): Result<Unit> = runCatching {
        if (lessonId in currentProfile.completedLessonIds) return@runCatching
        val updatedLessons = (currentProfile.completedLessonIds + lessonId).distinct().take(40)
        val newStars = (currentProfile.totalStars + 2L).coerceAtMost(1_000_000L)
        val newPoints = (currentProfile.rewardPoints + 25L).coerceAtMost(10_000_000L)
        val newLevel = computeLevel(newStars)
        val newBadges = computeUnlockedBadges(
            currentBadges = currentProfile.unlockedBadges,
            totalStars = newStars,
            gamesPlayed = currentProfile.gamesPlayed,
            completedGameIds = currentProfile.completedGameIds,
            completedLessonIds = updatedLessons,
            dailyChallengeCompleted = currentProfile.dailyChallengeCompleted,
            lastCategory = null,
            perfectSession = false
        )
        val updated = currentProfile.copy(
            totalStars = newStars,
            rewardPoints = newPoints,
            currentLevel = newLevel,
            completedLessonIds = updatedLessons,
            unlockedBadges = newBadges
        )
        dao.upsertProfile(StudentProfileEntity.fromDomain(updated))
    }

    suspend fun recordGameSession(
        sessionId: String,
        currentProfile: StudentProfile,
        game: PlayZoneGame,
        difficulty: GameDifficulty,
        score: Int,
        totalQuestions: Int,
        durationSeconds: Int
    ): Result<List<String>> = runCatching {
        val safeSessionId = sessionId.replace(Regex("[^a-zA-Z0-9_\\-]"), "").take(100)
            .ifBlank { "sess_${System.currentTimeMillis()}" }
        val safeTotal = totalQuestions.coerceIn(1, 500)
        val safeScore = score.coerceIn(0, safeTotal)
        val safeDuration = durationSeconds.coerceIn(1, 7200)
        val today = todayDateString()

        val baseStars = (safeScore.coerceAtMost(20)) + if (safeScore == safeTotal && safeTotal > 0) difficulty.bonusStar else 0
        val todayProgress = if (currentProfile.dailyChallengeDate == today) {
            currentProfile.dailyChallengeProgress + 1L
        } else {
            1L
        }.coerceAtMost(100L)
        val wasChallengeDoneToday =
            currentProfile.dailyChallengeDate == today && currentProfile.dailyChallengeCompleted
        val newlyCompletedChallenge = !wasChallengeDoneToday && todayProgress >= 3L
        val challengeBonusStars = if (newlyCompletedChallenge) 5 else 0
        val totalStarsEarned = (baseStars + challengeBonusStars).coerceIn(0, 100)

        val insertedRowId = dao.insertSessionIfAbsent(
            GameSessionEntity(
                id = safeSessionId,
                gameId = game.id.take(60),
                gameTitle = game.titleNe.take(100),
                category = game.category.code,
                difficulty = difficulty.code,
                score = safeScore.toLong(),
                totalQuestions = safeTotal.toLong(),
                starsEarned = totalStarsEarned.toLong(),
                durationSeconds = safeDuration.toLong(),
                completed = true,
                playedDate = today,
                createdAtMillis = System.currentTimeMillis()
            )
        )
        if (insertedRowId == -1L) {
            return@runCatching emptyList()
        }

        val newTotalStars = (currentProfile.totalStars + totalStarsEarned).coerceAtMost(1_000_000L)
        val newRewardPoints = (currentProfile.rewardPoints + (safeScore * 15L) + (totalStarsEarned * 10L))
            .coerceAtMost(10_000_000L)
        val newGamesPlayed = (currentProfile.gamesPlayed + 1L).coerceAtMost(1_000_000L)
        val newCorrect = (currentProfile.correctAnswers + safeScore).coerceAtMost(10_000_000L)
        val newQuestions = (currentProfile.totalQuestions + safeTotal).coerceAtMost(10_000_000L)
        val newLearningTime = (currentProfile.learningTimeSeconds + safeDuration).coerceAtMost(100_000_000L)
        val newLevel = computeLevel(newTotalStars)
        val updatedGames = (currentProfile.completedGameIds + game.id).distinct().take(60)
        val isDailyDone = wasChallengeDoneToday || newlyCompletedChallenge

        val allBadges = computeUnlockedBadges(
            currentBadges = currentProfile.unlockedBadges,
            totalStars = newTotalStars,
            gamesPlayed = newGamesPlayed,
            completedGameIds = updatedGames,
            completedLessonIds = currentProfile.completedLessonIds,
            dailyChallengeCompleted = isDailyDone,
            lastCategory = game.category,
            perfectSession = safeScore == safeTotal && safeTotal >= 3
        )
        val newlyUnlocked = allBadges.filter { it !in currentProfile.unlockedBadges }

        val updatedProfile = currentProfile.copy(
            totalStars = newTotalStars,
            rewardPoints = newRewardPoints,
            gamesPlayed = newGamesPlayed,
            correctAnswers = newCorrect,
            totalQuestions = newQuestions,
            learningTimeSeconds = newLearningTime,
            currentLevel = newLevel,
            dailyChallengeDate = today,
            dailyChallengeProgress = todayProgress,
            dailyChallengeCompleted = isDailyDone,
            unlockedBadges = allBadges,
            completedGameIds = updatedGames
        )
        dao.upsertProfile(StudentProfileEntity.fromDomain(updatedProfile))

        newlyUnlocked
    }

    suspend fun resetPlayZoneProgress(): Result<Unit> = runCatching {
        val current = dao.getProfileOnce()?.toDomain() ?: StudentProfile()
        dao.clearAllSessions()
        dao.upsertProfile(
            StudentProfileEntity(
                id = LOCAL_PROFILE_ID,
                studentName = current.studentName,
                gradeLevel = current.gradeLevel,
                avatarEmoji = current.avatarEmoji,
                voiceEnabled = current.voiceEnabled,
                soundEnabled = current.soundEnabled,
                themeMode = current.themeMode,
                autoUpdateEnabled = current.autoUpdateEnabled,
                updateFeedUrl = current.updateFeedUrl,
                lastUpdateCheckMillis = current.lastUpdateCheckMillis,
                dailyChallengeDate = todayDateString()
            )
        )
    }

    companion object {
        const val LOCAL_PROFILE_ID = "local_student"

        fun computeLevel(totalStars: Long): Long = ((totalStars / 15L) + 1L).coerceIn(1L, 999L)

        fun computeUnlockedBadges(
            currentBadges: List<String>,
            totalStars: Long,
            gamesPlayed: Long,
            completedGameIds: List<String>,
            completedLessonIds: List<String>,
            dailyChallengeCompleted: Boolean,
            lastCategory: GameCategory?,
            perfectSession: Boolean
        ): List<String> {
            val badges = currentBadges.toMutableSet()
            if (totalStars >= 1L) badges.add("first_star")
            if (gamesPlayed >= 1L) badges.add("first_game")
            if (perfectSession) badges.add("perfect_score")
            if (totalStars >= 25L) badges.add("star_collector_25")
            if (totalStars >= 75L) badges.add("super_scholar_75")
            if (totalStars >= 150L) badges.add("legend_150")
            if (dailyChallengeCompleted) badges.add("daily_champion")
            if (completedLessonIds.isNotEmpty()) badges.add("smart_reader")
            if (lastCategory == GameCategory.NEPALI) badges.add("nepali_hero")
            if (lastCategory == GameCategory.ENGLISH) badges.add("abc_explorer")
            if (lastCategory == GameCategory.MATH) badges.add("math_wizard")
            if (lastCategory == GameCategory.ARCADE) badges.add("arcade_champ")
            if (completedGameIds.size >= 8) badges.add("all_rounder")
            return badges.toList().take(32)
        }
    }
}
