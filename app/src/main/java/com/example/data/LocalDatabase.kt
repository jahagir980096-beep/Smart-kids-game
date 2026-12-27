package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "student_profile")
data class StudentProfileEntity(
    @PrimaryKey val id: String = "local_student",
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
    val unlockedBadgesCsv: String = "",
    val completedGameIdsCsv: String = "",
    val completedLessonIdsCsv: String = "",
    val voiceEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val themeMode: String = "LIGHT",
    val autoUpdateEnabled: Boolean = true,
    val updateFeedUrl: String = "",
    val lastUpdateCheckMillis: Long = 0L,
) {
    fun toDomain(): StudentProfile = StudentProfile(
        id = id,
        studentName = studentName,
        gradeLevel = gradeLevel,
        avatarEmoji = avatarEmoji,
        totalStars = totalStars,
        rewardPoints = rewardPoints,
        gamesPlayed = gamesPlayed,
        correctAnswers = correctAnswers,
        totalQuestions = totalQuestions,
        learningTimeSeconds = learningTimeSeconds,
        currentLevel = currentLevel,
        dailyChallengeDate = dailyChallengeDate,
        dailyChallengeProgress = dailyChallengeProgress,
        dailyChallengeCompleted = dailyChallengeCompleted,
        unlockedBadges = splitCsv(unlockedBadgesCsv),
        completedGameIds = splitCsv(completedGameIdsCsv),
        completedLessonIds = splitCsv(completedLessonIdsCsv),
        voiceEnabled = voiceEnabled,
        soundEnabled = soundEnabled,
        themeMode = themeMode.ifBlank { "LIGHT" },
        autoUpdateEnabled = autoUpdateEnabled,
        updateFeedUrl = updateFeedUrl,
        lastUpdateCheckMillis = lastUpdateCheckMillis,
    )

    companion object {
        fun fromDomain(profile: StudentProfile): StudentProfileEntity = StudentProfileEntity(
            id = profile.id.ifBlank { "local_student" },
            studentName = profile.studentName,
            gradeLevel = profile.gradeLevel,
            avatarEmoji = profile.avatarEmoji,
            totalStars = profile.totalStars,
            rewardPoints = profile.rewardPoints,
            gamesPlayed = profile.gamesPlayed,
            correctAnswers = profile.correctAnswers,
            totalQuestions = profile.totalQuestions,
            learningTimeSeconds = profile.learningTimeSeconds,
            currentLevel = profile.currentLevel,
            dailyChallengeDate = profile.dailyChallengeDate,
            dailyChallengeProgress = profile.dailyChallengeProgress,
            dailyChallengeCompleted = profile.dailyChallengeCompleted,
            unlockedBadgesCsv = profile.unlockedBadges.distinct().joinToString(","),
            completedGameIdsCsv = profile.completedGameIds.distinct().joinToString(","),
            completedLessonIdsCsv = profile.completedLessonIds.distinct().joinToString(","),
            voiceEnabled = profile.voiceEnabled,
            soundEnabled = profile.soundEnabled,
            themeMode = profile.themeMode.ifBlank { "LIGHT" },
            autoUpdateEnabled = profile.autoUpdateEnabled,
            updateFeedUrl = profile.updateFeedUrl,
            lastUpdateCheckMillis = profile.lastUpdateCheckMillis,
        )

        private fun splitCsv(csv: String): List<String> =
            csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
}

@Entity(tableName = "game_sessions")
data class GameSessionEntity(
    @PrimaryKey val id: String,
    val gameId: String,
    val gameTitle: String,
    val category: String,
    val difficulty: String,
    val score: Long,
    val totalQuestions: Long,
    val starsEarned: Long,
    val durationSeconds: Long,
    val completed: Boolean,
    val playedDate: String,
    val createdAtMillis: Long,
) {
    fun toDomain(): GameSession = GameSession(
        id = id,
        gameId = gameId,
        gameTitle = gameTitle,
        category = category,
        difficulty = difficulty,
        score = score,
        totalQuestions = totalQuestions,
        starsEarned = starsEarned,
        durationSeconds = durationSeconds,
        completed = completed,
        playedDate = playedDate,
        createdAtMillis = createdAtMillis,
    )
}

@Dao
interface PlayZoneDao {
    @Query("SELECT * FROM student_profile WHERE id = :profileId LIMIT 1")
    fun observeProfile(profileId: String = "local_student"): Flow<StudentProfileEntity?>

    @Query("SELECT * FROM student_profile WHERE id = :profileId LIMIT 1")
    suspend fun getProfileOnce(profileId: String = "local_student"): StudentProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: StudentProfileEntity)

    @Query("SELECT * FROM game_sessions ORDER BY createdAtMillis DESC LIMIT 100")
    fun observeSessions(): Flow<List<GameSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSessionIfAbsent(session: GameSessionEntity): Long

    @Query("DELETE FROM game_sessions")
    suspend fun clearAllSessions()
}

@Database(
    entities = [StudentProfileEntity::class, GameSessionEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playZoneDao(): PlayZoneDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE student_profile ADD COLUMN themeMode TEXT NOT NULL DEFAULT 'LIGHT'")
                db.execSQL("ALTER TABLE student_profile ADD COLUMN autoUpdateEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE student_profile ADD COLUMN updateFeedUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE student_profile ADD COLUMN lastUpdateCheckMillis INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "my_smart_school_play_zone.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
