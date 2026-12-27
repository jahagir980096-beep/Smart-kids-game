package com.example

import com.example.data.GameCategory
import com.example.data.GameDifficulty
import com.example.data.GameEngineType
import com.example.data.PlayZoneRepository
import com.example.games.GameCatalog
import com.example.games.GameQuestionGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayZoneUnitTest {

    @Test
    fun catalogHasAllThirtyThreeGamesAcrossFiveCategories() {
        assertEquals(33, GameCatalog.allGames.size)
        assertEquals(11, GameCatalog.allGames.count { it.category == GameCategory.ARCADE })
        assertEquals(5, GameCatalog.allGames.count { it.category == GameCategory.NEPALI })
        assertEquals(5, GameCatalog.allGames.count { it.category == GameCategory.ENGLISH })
        assertEquals(5, GameCatalog.allGames.count { it.category == GameCategory.MATH })
        assertEquals(7, GameCatalog.allGames.count { it.category == GameCategory.FUN })
        assertEquals(33, GameCatalog.allGames.map { it.id }.distinct().size)
    }

    @Test
    fun everyGameGeneratesValidPlayableContentForAllDifficulties() {
        for (game in GameCatalog.allGames) {
            for (difficulty in GameDifficulty.entries) {
                when (game.engineType) {
                    GameEngineType.QUIZ -> {
                        val quiz = GameQuestionGenerator.generateQuiz(game.id, difficulty)
                        assertTrue("Quiz empty for ${game.id}", quiz.isNotEmpty())
                        quiz.forEach { q ->
                            assertEquals(4, q.options.size)
                            assertTrue(q.correctIndex in 0..3)
                        }
                    }
                    GameEngineType.SPELLING_BUILDER -> {
                        val spelling = GameQuestionGenerator.generateSpellingChallenges(game.id, difficulty)
                        assertTrue("Spelling empty for ${game.id}", spelling.isNotEmpty())
                        spelling.forEach { s ->
                            assertTrue(s.targetUnits.isNotEmpty())
                        }
                    }
                    GameEngineType.MATCH_PAIRS -> {
                        val pairs = GameQuestionGenerator.generateMatchPairs(game.id, difficulty)
                        assertTrue("Pairs empty for ${game.id}", pairs.size >= 4)
                    }
                    GameEngineType.MEMORY_MATCH -> {
                        val deck = GameQuestionGenerator.generateMemoryDeck(difficulty)
                        assertTrue("Deck must be even for ${game.id}", deck.size % 2 == 0 && deck.size >= 8)
                    }
                    GameEngineType.PICTURE_PUZZLE -> {
                        val spec = GameQuestionGenerator.generatePuzzleSpec(game.id, difficulty)
                        assertEquals(spec.gridColumns * spec.gridColumns, spec.orderedTiles.size)
                    }
                    GameEngineType.SNAKE,
                    GameEngineType.BALLOON_POP,
                    GameEngineType.TIC_TAC_TOE,
                    GameEngineType.CATCH_GAME,
                    GameEngineType.ENDLESS_QUIZ,
                    GameEngineType.MUSIC_PIANO,
                    GameEngineType.LUDO -> {
                        assertTrue("Arcade game ${game.id} should be marked unlimited", game.isUnlimited)
                    }
                }
            }
        }
    }

    @Test
    fun levelAndBadgeProgressionWorksCorrectly() {
        assertEquals(1L, PlayZoneRepository.computeLevel(0L))
        assertEquals(1L, PlayZoneRepository.computeLevel(14L))
        assertEquals(2L, PlayZoneRepository.computeLevel(15L))
        assertEquals(6L, PlayZoneRepository.computeLevel(75L))

        val badges = PlayZoneRepository.computeUnlockedBadges(
            currentBadges = emptyList(),
            totalStars = 155L,
            gamesPlayed = 3L,
            completedGameIds = listOf("nepali_swar_vyanjan", "english_abc", "arcade_fruit_snake"),
            completedLessonIds = listOf("lesson_nepali_1"),
            dailyChallengeCompleted = true,
            lastCategory = GameCategory.ARCADE,
            perfectSession = true
        )
        assertTrue("first_star" in badges)
        assertTrue("first_game" in badges)
        assertTrue("perfect_score" in badges)
        assertTrue("daily_champion" in badges)
        assertTrue("smart_reader" in badges)
        assertTrue("arcade_champ" in badges)
        assertTrue("star_collector_25" in badges)
        assertTrue("super_scholar_75" in badges)
        assertTrue("legend_150" in badges)
    }

    @Test
    fun nepaliNumberConversionMatchesDevanagariDigits() {
        assertEquals("०", GameQuestionGenerator.toNepaliNumber(0))
        assertEquals("१२३", GameQuestionGenerator.toNepaliNumber(123))
        assertEquals("१००", GameQuestionGenerator.toNepaliNumber(100))
    }

    @Test
    fun githubAutoUpdaterResolvesRepoAndComparesVersions() {
        assertEquals(
            "https://api.github.com/repos/jahagir/my-smart-school/releases/latest",
            com.example.update.AppUpdateManager.resolveUpdateEndpoint("jahagir/my-smart-school")
        )
        assertEquals(
            "https://api.github.com/repos/jahagir/my-smart-school/releases/latest",
            com.example.update.AppUpdateManager.resolveUpdateEndpoint("https://github.com/jahagir/my-smart-school")
        )
        assertEquals(
            "https://raw.githubusercontent.com/jahagir/app/main/update.json",
            com.example.update.AppUpdateManager.resolveUpdateEndpoint("https://raw.githubusercontent.com/jahagir/app/main/update.json")
        )
        assertEquals(
            "https://api.github.com/repos/jahagir/my-smart-school/releases/latest",
            com.example.update.AppUpdateManager.resolveUpdateEndpoint("https://github.com/jahagir/my-smart-school/releases")
        )
        assertTrue(com.example.update.AppUpdateManager.isRemoteVersionNewer("v2.2.0", "2.1.0"))
        assertTrue(com.example.update.AppUpdateManager.isRemoteVersionNewer("v2.10.0", "2.2.0"))
        assertTrue(com.example.update.AppUpdateManager.isRemoteVersionNewer("3.0.0", "2.9.9"))
        assertTrue(!com.example.update.AppUpdateManager.isRemoteVersionNewer("2.2.0", "2.2.0"))
        assertTrue(!com.example.update.AppUpdateManager.isRemoteVersionNewer("1.9.0", "2.1.0"))
        assertTrue(
            com.example.update.AppUpdateManager.estimateBuildCode("2.10.0") >
                com.example.update.AppUpdateManager.estimateBuildCode("2.2.0")
        )
        assertTrue(
            com.example.update.AppUpdateManager.estimateBuildCode("3.0.0") >
                com.example.update.AppUpdateManager.estimateBuildCode("2.10.0")
        )
        assertTrue(com.example.update.AppUpdateManager.isHtmlPayload("<!DOCTYPE html><html></html>"))
        assertTrue(com.example.update.AppUpdateManager.isHtmlPayload("  <html><body>Error</body></html>"))
        assertTrue(com.example.update.AppUpdateManager.isHtmlPayload("{}", "text/html; charset=utf-8"))
        assertTrue(!com.example.update.AppUpdateManager.isHtmlPayload("{\"tag_name\":\"v2.2.0\"}", "application/json"))
    }
}
