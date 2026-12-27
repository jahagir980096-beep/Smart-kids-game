package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameCategory
import com.example.data.GameDifficulty
import com.example.data.GameSession
import com.example.data.ParentAnalytics
import com.example.data.PlayZoneGame
import com.example.data.PlayZoneRepository
import com.example.data.StudentProfile
import com.example.data.SubjectPerformance
import com.example.data.UiState
import com.example.update.AppUpdateManager
import com.example.update.UpdateCheckResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlayZoneViewModel(
    private val repository: PlayZoneRepository,
) : ViewModel() {

    private val _selectedDifficulty = MutableStateFlow(GameDifficulty.EASY)
    val selectedDifficulty: StateFlow<GameDifficulty> = _selectedDifficulty.asStateFlow()

    private val _selectedCategory = MutableStateFlow<GameCategory?>(null)
    val selectedCategory: StateFlow<GameCategory?> = _selectedCategory.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _newlyUnlockedBadges = MutableStateFlow<List<String>>(emptyList())
    val newlyUnlockedBadges: StateFlow<List<String>> = _newlyUnlockedBadges.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateCheckResult>(UpdateCheckResult.Idle)
    val updateState: StateFlow<UpdateCheckResult> = _updateState.asStateFlow()

    private val committedSessionIds = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            repository.ensureStudentProfile()
            val prof = repository.observeStudentProfile().firstOrNull()
            if (prof != null && prof.autoUpdateEnabled && prof.updateFeedUrl.isNotBlank()) {
                checkForUpdates(prof.updateFeedUrl, silent = true)
            }
        }
    }

    val profileState: StateFlow<UiState<StudentProfile>> = repository.observeStudentProfile()
        .map<StudentProfile?, UiState<StudentProfile>> { profile ->
            UiState.Success(
                profile ?: StudentProfile(dailyChallengeDate = repository.todayDateString())
            )
        }
        .catch { error ->
            emit(UiState.Error(error.localizedMessage ?: "डाटा लोड गर्न सकिएन।"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val sessionsState: StateFlow<UiState<List<GameSession>>> = repository.observeGameSessions()
        .map<List<GameSession>, UiState<List<GameSession>>> { UiState.Success(it) }
        .catch { error ->
            emit(UiState.Error(error.localizedMessage ?: "खेल इतिहास लोड गर्न सकिएन।"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val parentAnalytics: StateFlow<ParentAnalytics> = combine(profileState, sessionsState) { profState, sessState ->
        val profile = (profState as? UiState.Success)?.data ?: StudentProfile()
        val sessions = (sessState as? UiState.Success)?.data ?: emptyList()
        computeParentAnalytics(profile, sessions)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = ParentAnalytics(
            totalLearningSeconds = 0L,
            overallAccuracyPercent = 0,
            totalSessions = 0,
            subjectBreakdown = emptyList(),
            strongestSubject = null,
            weakestSubject = null,
            recentSessions = emptyList()
        )
    )

    fun setDifficulty(difficulty: GameDifficulty) {
        _selectedDifficulty.value = difficulty
    }

    fun setCategoryFilter(category: GameCategory?) {
        _selectedCategory.value = category
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun clearNewlyUnlockedBadges() {
        _newlyUnlockedBadges.value = emptyList()
    }

    fun todayDate(): String = repository.todayDateString()

    fun setThemeMode(themeMode: String) {
        viewModelScope.launch {
            repository.updateThemeMode(themeMode)
        }
    }

    fun saveAutoUpdateSettings(enabled: Boolean, feedUrl: String) {
        viewModelScope.launch {
            repository.updateAutoUpdateSettings(enabled, feedUrl)
                .onSuccess {
                    _statusBanner.value = "अटो-अपडेट सेटिङ सुरक्षित भयो।"
                }
        }
    }

    fun checkForUpdates(feedUrl: String, silent: Boolean = false) {
        viewModelScope.launch {
            _updateState.value = UpdateCheckResult.Checking
            val result = AppUpdateManager.checkForUpdate(feedUrl)
            _updateState.value = result
            val currentProf = (profileState.value as? UiState.Success)?.data
            repository.updateAutoUpdateSettings(
                enabled = currentProf?.autoUpdateEnabled ?: true,
                feedUrl = feedUrl,
                lastCheckMillis = System.currentTimeMillis()
            )
            if (!silent) {
                when (result) {
                    is UpdateCheckResult.UpdateAvailable ->
                        _statusBanner.value = "नयाँ भर्सन v${result.release.versionName} (Build ${result.release.versionCode}) उपलब्ध छ!"
                    is UpdateCheckResult.UpToDate ->
                        _statusBanner.value = "तपाईंको एप नयाँ भर्सनमा छ (v${result.currentVersion})।"
                    is UpdateCheckResult.NeedsFeedConfig ->
                        _statusBanner.value = "नयाँ भर्सन जाँच्न HTTPS अपडेट लिङ्क (Manifest URL) राख्नुहोस्।"
                    is UpdateCheckResult.Error ->
                        _statusBanner.value = result.messageNe
                    else -> Unit
                }
            }
        }
    }

    fun saveGameResult(
        sessionId: String,
        game: PlayZoneGame,
        difficulty: GameDifficulty,
        score: Int,
        totalQuestions: Int,
        durationSeconds: Int
    ) {
        if (!committedSessionIds.add(sessionId)) return
        val currentProfile = (profileState.value as? UiState.Success)?.data ?: StudentProfile()
        viewModelScope.launch {
            val res = repository.recordGameSession(
                sessionId = sessionId,
                currentProfile = currentProfile,
                game = game,
                difficulty = difficulty,
                score = score,
                totalQuestions = totalQuestions,
                durationSeconds = durationSeconds
            )
            res.onSuccess { unlocked ->
                if (unlocked.isNotEmpty()) {
                    _newlyUnlockedBadges.value = unlocked
                }
            }.onFailure { err ->
                committedSessionIds.remove(sessionId)
                _statusBanner.value = err.localizedMessage ?: "प्रगति सुरक्षित गर्न समस्या आयो।"
            }
        }
    }

    fun markLessonCompleted(lessonId: String) {
        val currentProfile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.completeLesson(currentProfile, lessonId)
                .onSuccess {
                    _statusBanner.value = "स्याबास! पाठ पूरा भयो (+२ स्टार ⭐)"
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "पाठ सुरक्षित गर्न सकिएन।"
                }
        }
    }

    fun updateSettings(
        studentName: String,
        gradeLevel: String,
        avatarEmoji: String,
        voiceEnabled: Boolean,
        soundEnabled: Boolean
    ) {
        viewModelScope.launch {
            repository.updateProfileSettings(
                studentName = studentName,
                gradeLevel = gradeLevel,
                avatarEmoji = avatarEmoji,
                voiceEnabled = voiceEnabled,
                soundEnabled = soundEnabled
            ).onSuccess {
                _statusBanner.value = "प्रोफाइल र सेटिङ सुरक्षित भयो।"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "सेटिङ सुरक्षित गर्न सकिएन।"
            }
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetPlayZoneProgress()
                .onSuccess {
                    committedSessionIds.clear()
                    _statusBanner.value = "सबै खेल प्रगति रिसेट गरियो।"
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "रिसेट गर्न सकिएन।"
                }
        }
    }

    private fun computeParentAnalytics(
        profile: StudentProfile,
        sessions: List<GameSession>
    ): ParentAnalytics {
        val breakdown = GameCategory.entries.map { cat ->
            val catSessions = sessions.filter { GameCategory.fromCode(it.category) == cat }
            SubjectPerformance(
                category = cat,
                sessionsCount = catSessions.size,
                correctAnswers = catSessions.sumOf { it.score.toInt() },
                totalQuestions = catSessions.sumOf { it.totalQuestions.toInt() },
                totalSeconds = catSessions.sumOf { it.durationSeconds.toInt() }
            )
        }
        val activeSubjects = breakdown.filter { it.sessionsCount > 0 }
        val strongest = activeSubjects.maxByOrNull { it.accuracyPercent }
        val weakest = if (activeSubjects.size >= 2) {
            activeSubjects.minByOrNull { it.accuracyPercent }
        } else {
            activeSubjects.firstOrNull()?.takeIf { it.accuracyPercent < 70 }
        }
        val overallAccuracy = if (profile.totalQuestions > 0) {
            ((profile.correctAnswers * 100L) / profile.totalQuestions).toInt()
        } else 0

        return ParentAnalytics(
            totalLearningSeconds = profile.learningTimeSeconds,
            overallAccuracyPercent = overallAccuracy,
            totalSessions = sessions.size.coerceAtLeast(profile.gamesPlayed.toInt()),
            subjectBreakdown = breakdown,
            strongestSubject = strongest,
            weakestSubject = weakest,
            recentSessions = sessions.take(15)
        )
    }
}
