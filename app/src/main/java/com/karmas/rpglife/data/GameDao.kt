package com.karmas.rpglife.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    // ---------- Personaje ----------
    @Query("SELECT * FROM characters WHERE id = 1")
    fun observeCharacter(): Flow<CharacterEntity?>

    @Query("SELECT * FROM characters WHERE id = 1")
    suspend fun getCharacter(): CharacterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCharacter(character: CharacterEntity)

    // ---------- Habilidades ----------
    @Query(
        "SELECT s.id AS id, s.name AS name, s.description AS description, s.icon AS icon, " +
            "s.category AS category, p.level AS level, p.xp AS xp, p.totalXp AS totalXp " +
            "FROM skills s JOIN skill_progress p ON s.id = p.skillId ORDER BY s.sortOrder"
    )
    fun observeSkills(): Flow<List<SkillProgressView>>

    @Query(
        "SELECT s.id AS id, s.name AS name, s.description AS description, s.icon AS icon, " +
            "s.category AS category, p.level AS level, p.xp AS xp, p.totalXp AS totalXp " +
            "FROM skills s JOIN skill_progress p ON s.id = p.skillId WHERE s.id = :skillId"
    )
    suspend fun getSkillView(skillId: String): SkillProgressView?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkill(skill: SkillEntity)

    @Query("SELECT * FROM skills ORDER BY sortOrder")
    suspend fun getSkills(): List<SkillEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkills(skills: List<SkillEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkillProgress(progress: SkillProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkillProgressList(list: List<SkillProgressEntity>)

    @Query("SELECT * FROM skill_progress WHERE skillId = :skillId")
    suspend fun getSkillProgress(skillId: String): SkillProgressEntity?

    @Query("SELECT * FROM skill_progress")
    suspend fun getSkillsProgress(): List<SkillProgressEntity>

    // ---------- Actividades ----------
    @Query("SELECT * FROM activities WHERE isActive = 1 ORDER BY sortOrder, name")
    fun observeActivities(): Flow<List<ActivityEntity>>

    @Query("SELECT * FROM activities WHERE isActive = 1 ORDER BY sortOrder, name")
    suspend fun getActiveActivities(): List<ActivityEntity>

    @Query("SELECT * FROM activities ORDER BY sortOrder, name")
    suspend fun getAllActivities(): List<ActivityEntity>

    @Query("SELECT * FROM activities WHERE id = :id")
    suspend fun getActivity(id: String): ActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActivity(activity: ActivityEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActivities(activities: List<ActivityEntity>)

    @Query("SELECT * FROM activity_logs ORDER BY loggedAt DESC")
    fun observeLogs(): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_logs ORDER BY loggedAt DESC")
    suspend fun getLogs(): List<ActivityLogEntity>

    @Query("SELECT * FROM activity_logs WHERE loggedAt >= :start AND loggedAt < :end")
    suspend fun getLogsBetween(start: Long, end: Long): List<ActivityLogEntity>

    @Insert
    suspend fun insertLog(log: ActivityLogEntity): Long

    @Delete
    suspend fun deleteLog(log: ActivityLogEntity)

    @Query("UPDATE activity_logs SET note = :note WHERE id = :id")
    suspend fun updateLogNote(id: Long, note: String)

    @Query("SELECT MAX(loggedAt) FROM activity_logs")
    suspend fun getLastLogTime(): Long?

    // ---------- Misiones ----------
    @Query(
        "SELECT * FROM quests ORDER BY CASE type WHEN 'DAILY' THEN 0 WHEN 'WEEKLY' THEN 1 " +
            "WHEN 'BOSS' THEN 2 WHEN 'SPECIAL' THEN 3 ELSE 4 END, name"
    )
    fun observeQuests(): Flow<List<QuestEntity>>

    @Query("SELECT * FROM quests")
    suspend fun getQuests(): List<QuestEntity>

    @Query("SELECT * FROM quests WHERE id = :id")
    suspend fun getQuest(id: String): QuestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuest(quest: QuestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuests(quests: List<QuestEntity>)

    @Delete
    suspend fun deleteQuest(quest: QuestEntity)

    @Query("SELECT * FROM quest_progress ORDER BY startedAt DESC")
    fun observeQuestProgress(): Flow<List<QuestProgressEntity>>

    @Query("SELECT * FROM quest_progress")
    suspend fun getQuestProgressList(): List<QuestProgressEntity>

    @Query("SELECT * FROM quest_progress WHERE id = :id")
    suspend fun getQuestProgress(id: String): QuestProgressEntity?

    @Query("SELECT * FROM quest_progress WHERE questId = :questId")
    suspend fun getQuestProgressByQuest(questId: String): List<QuestProgressEntity>

    @Query("SELECT * FROM quest_progress WHERE status = 'COMPLETED'")
    suspend fun getCompletedQuestProgress(): List<QuestProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestProgress(progress: QuestProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestProgressList(list: List<QuestProgressEntity>)

    @Query("DELETE FROM quest_progress WHERE questId = :questId")
    suspend fun deleteQuestProgressByQuest(questId: String)

    // ---------- Inventario ----------
    @Query("SELECT * FROM inventory_items ORDER BY type, rarity, name")
    fun observeInventory(): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM inventory_items")
    suspend fun getInventory(): List<InventoryItemEntity>

    @Query("SELECT * FROM inventory_items WHERE id = :id")
    suspend fun getItem(id: String): InventoryItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: InventoryItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItems(items: List<InventoryItemEntity>)

    // ---------- Logros ----------
    @Query(
        "SELECT a.id AS id, a.name AS name, a.description AS description, a.icon AS icon, " +
            "a.metric AS metric, a.target AS target, a.rewardItemId AS rewardItemId, " +
            "p.progress AS progress, p.unlocked AS unlocked, p.unlockedAt AS unlockedAt " +
            "FROM achievements a JOIN achievement_progress p ON a.id = p.achievementId " +
            "ORDER BY p.unlocked ASC, a.sortOrder"
    )
    fun observeAchievements(): Flow<List<AchievementView>>

    @Query("SELECT * FROM achievements ORDER BY sortOrder")
    suspend fun getAchievements(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievements(achievements: List<AchievementEntity>)

    @Query("SELECT * FROM achievement_progress")
    suspend fun getAchievementsProgress(): List<AchievementProgressEntity>

    @Query("SELECT * FROM achievement_progress WHERE achievementId = :id")
    suspend fun getAchievementProgress(id: String): AchievementProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievementProgress(progress: AchievementProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievementProgressList(list: List<AchievementProgressEntity>)

    // ---------- Biblioteca ----------
    @Query("SELECT * FROM books ORDER BY CASE status WHEN 'READING' THEN 0 ELSE 1 END, startDate DESC")
    fun observeBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books")
    suspend fun getBooks(): List<BookEntity>

    @Insert
    suspend fun insertBook(book: BookEntity): Long

    @Update
    suspend fun updateBook(book: BookEntity)

    @Delete
    suspend fun deleteBook(book: BookEntity)

    @Query("SELECT * FROM audiobooks ORDER BY CASE status WHEN 'LISTENING' THEN 0 ELSE 1 END, startDate DESC")
    fun observeAudiobooks(): Flow<List<AudiobookEntity>>

    @Query("SELECT * FROM audiobooks")
    suspend fun getAudiobooks(): List<AudiobookEntity>

    @Insert
    suspend fun insertAudiobook(audiobook: AudiobookEntity): Long

    @Update
    suspend fun updateAudiobook(audiobook: AudiobookEntity)

    @Delete
    suspend fun deleteAudiobook(audiobook: AudiobookEntity)

    @Query("SELECT * FROM games ORDER BY CASE status WHEN 'PLAYING' THEN 0 ELSE 1 END, startDate DESC")
    fun observeGames(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games")
    suspend fun getGames(): List<GameEntity>

    @Insert
    suspend fun insertGame(game: GameEntity): Long

    @Update
    suspend fun updateGame(game: GameEntity)

    @Delete
    suspend fun deleteGame(game: GameEntity)

    @Query("SELECT * FROM courses ORDER BY CASE status WHEN 'IN_PROGRESS' THEN 0 ELSE 1 END, startDate DESC")
    fun observeCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses")
    suspend fun getCourses(): List<CourseEntity>

    @Insert
    suspend fun insertCourse(course: CourseEntity): Long

    @Update
    suspend fun updateCourse(course: CourseEntity)

    @Delete
    suspend fun deleteCourse(course: CourseEntity)

    // ---------- Historial ----------
    @Query("SELECT * FROM xp_transactions ORDER BY timestamp DESC")
    fun observeTransactions(): Flow<List<ExperienceTransactionEntity>>

    @Query("SELECT * FROM xp_transactions ORDER BY timestamp DESC")
    suspend fun getTransactions(): List<ExperienceTransactionEntity>

    @Insert
    suspend fun insertTransaction(transaction: ExperienceTransactionEntity)

    @Insert
    suspend fun insertTransactions(transactions: List<ExperienceTransactionEntity>)

    @Query("SELECT * FROM level_history ORDER BY reachedAt DESC")
    fun observeLevelHistory(): Flow<List<LevelHistoryEntity>>

    @Query("SELECT * FROM level_history ORDER BY reachedAt DESC")
    suspend fun getLevelHistory(): List<LevelHistoryEntity>

    @Insert
    suspend fun insertLevelHistory(entry: LevelHistoryEntity): Long

    @Query("DELETE FROM level_history")
    suspend fun clearLevelHistory()

    @Insert
    suspend fun insertLevelHistoryList(list: List<LevelHistoryEntity>)

    // ---------- Temporizador ----------
    @Query("SELECT * FROM active_timer WHERE id = 1")
    fun observeTimer(): Flow<ActiveTimerEntity?>

    @Query("SELECT * FROM active_timer WHERE id = 1")
    suspend fun getTimer(): ActiveTimerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTimer(timer: ActiveTimerEntity)

    @Query("DELETE FROM active_timer")
    suspend fun clearTimer()

    // ---------- Limpieza para importar respaldo ----------
    @Query("DELETE FROM characters")
    suspend fun clearCharacters()

    @Query("DELETE FROM skill_progress")
    suspend fun clearSkillProgress()

    @Query("DELETE FROM skills")
    suspend fun clearSkills()

    @Query("DELETE FROM activities")
    suspend fun clearActivities()

    @Query("DELETE FROM activity_logs")
    suspend fun clearActivityLogs()

    @Query("DELETE FROM quests")
    suspend fun clearQuests()

    @Query("DELETE FROM quest_progress")
    suspend fun clearQuestProgress()

    @Query("DELETE FROM inventory_items")
    suspend fun clearInventory()

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()

    @Query("DELETE FROM achievement_progress")
    suspend fun clearAchievementProgress()

    @Query("DELETE FROM books")
    suspend fun clearBooks()

    @Query("DELETE FROM audiobooks")
    suspend fun clearAudiobooks()

    @Query("DELETE FROM games")
    suspend fun clearGames()

    @Query("DELETE FROM courses")
    suspend fun clearCourses()

    @Query("DELETE FROM xp_transactions")
    suspend fun clearTransactions()

    @Query("DELETE FROM active_timer")
    suspend fun clearTimerTable()
}
