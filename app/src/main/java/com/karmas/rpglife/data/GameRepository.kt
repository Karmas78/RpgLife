package com.karmas.rpglife.data

import android.content.Context
import androidx.room.withTransaction
import com.karmas.rpglife.domain.ExperienceManager
import com.karmas.rpglife.domain.JobSystem
import com.karmas.rpglife.domain.QuestLogic
import com.karmas.rpglife.domain.RewardEngine
import com.karmas.rpglife.domain.SkillManager
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar

data class GameOutcome(
    val logId: Long = 0,
    val xpAwarded: Int = 0,
    val breakdown: String = "",
    val leveledUp: Boolean = false,
    val newLevel: Int = 1,
    val questsCompleted: List<String> = emptyList(),
    val achievementsUnlocked: List<String> = emptyList(),
    val surpriseItem: String? = null,
    val jobChangedTo: String? = null,
    val message: String = ""
)

data class QuestAdvance(val character: CharacterEntity, val completed: Boolean, val leveledUp: Boolean)

data class ImportResult(val success: Boolean, val message: String)

data class ImportCheck(val valid: Boolean, val summary: String, val error: String? = null)

class GameRepository(private val db: AppDatabase) {
    private val dao = db.gameDao()

    val character: Flow<CharacterEntity?> = dao.observeCharacter()
    val skills: Flow<List<SkillProgressView>> = dao.observeSkills()
    val activities: Flow<List<ActivityEntity>> = dao.observeActivities()
    val logs: Flow<List<ActivityLogEntity>> = dao.observeLogs()
    val quests: Flow<List<QuestEntity>> = dao.observeQuests()
    val questProgress: Flow<List<QuestProgressEntity>> = dao.observeQuestProgress()
    val inventory: Flow<List<InventoryItemEntity>> = dao.observeInventory()
    val achievements: Flow<List<AchievementView>> = dao.observeAchievements()
    val books: Flow<List<BookEntity>> = dao.observeBooks()
    val audiobooks: Flow<List<AudiobookEntity>> = dao.observeAudiobooks()
    val games: Flow<List<GameEntity>> = dao.observeGames()
    val courses: Flow<List<CourseEntity>> = dao.observeCourses()
    val transactions: Flow<List<ExperienceTransactionEntity>> = dao.observeTransactions()
    val levelHistory: Flow<List<LevelHistoryEntity>> = dao.observeLevelHistory()
    val timer: Flow<ActiveTimerEntity?> = dao.observeTimer()

    private val zone: ZoneId get() = ZoneId.systemDefault()

    // ---------------- Semillas ----------------
    suspend fun ensureSeeded() {
        db.withTransaction {
            if (dao.getSkillsProgress().isEmpty()) {
                dao.upsertSkills(SeedData.skills)
                dao.upsertSkillProgressList(SeedData.skills.map { SkillProgressEntity(it.id) })
            }
            if (dao.getAllActivities().isEmpty()) dao.upsertActivities(SeedData.activities)
            if (dao.getQuests().isEmpty()) dao.upsertQuests(SeedData.quests)
            val existingItems = dao.getInventory().map { it.id }.toSet()
            val missingItems = SeedData.inventory.filter { it.id !in existingItems }
            if (missingItems.isNotEmpty()) dao.upsertItems(missingItems)
            if (dao.getAchievements().isEmpty()) {
                dao.upsertAchievements(SeedData.achievements)
                dao.upsertAchievementProgressList(SeedData.achievements.map { AchievementProgressEntity(it.id, 0, it.target) })
            }
        }
        ensurePeriodicQuests()
    }

    private suspend fun ensurePeriodicQuestsTx(now: Long) {
        val quests = dao.getQuests()
        for (q in quests) {
            if (!q.active || q.type == "CUSTOM") continue
            val key = QuestLogic.periodKey(q, now, zone)
            val pid = QuestLogic.progressId(q.id, key)
            if (q.type == "CHALLENGE" && q.endAt != null && now > q.endAt) {
                val existing = dao.getQuestProgress(pid)
                if (existing != null && existing.status != "COMPLETED" && existing.status != "ARCHIVED") {
                    dao.upsertQuestProgress(existing.copy(status = "ARCHIVED"))
                }
                continue
            }
            if (dao.getQuestProgress(pid) == null) {
                val target = QuestLogic.targetValue(q)
                dao.upsertQuestProgress(
                    QuestProgressEntity(
                        id = pid, questId = q.id, periodKey = key,
                        progress = 0, target = target, status = "PENDING", startedAt = now
                    )
                )
            }
        }
    }

    suspend fun ensurePeriodicQuests(now: Long = System.currentTimeMillis()) {
        db.withTransaction { ensurePeriodicQuestsTx(now) }
    }

    // ---------------- Personaje ----------------
    suspend fun createCharacter(name: String, characterClass: String, appearance: Int) {
        db.withTransaction {
            val now = System.currentTimeMillis()
            dao.upsertCharacter(
                CharacterEntity(
                    id = 1,
                    name = name.trim().ifBlank { "Aventurero" },
                    characterClass = characterClass,
                    level = 1, xp = 0, totalXp = 0L,
                    createdAt = now,
                    appearance = appearance,
                    equippedTitle = "title_novato",
                    equippedCosmetic = "cosmetic_aprendiz"
                )
            )
            unlockItemInternal("title_novato")
            unlockItemInternal("cosmetic_aprendiz")
        }
        ensurePeriodicQuests()
    }

    suspend fun setAppearance(index: Int) {
        db.withTransaction {
            val c = dao.getCharacter() ?: return@withTransaction
            dao.upsertCharacter(c.copy(appearance = index))
        }
    }

    // ---------------- Helpers de progresión ----------------
    private suspend fun grantXp(
        character: CharacterEntity,
        amount: Int,
        reason: String,
        sourceType: String,
        sourceId: String,
        now: Long
    ): Pair<CharacterEntity, List<Int>> {
        if (amount <= 0) return character to emptyList()
        val out = ExperienceManager.apply(character.level, character.xp, character.totalXp, amount)
        val updated = character.copy(level = out.level, xp = out.currentXp, totalXp = out.totalXp)
        dao.upsertCharacter(updated)
        dao.insertTransaction(
            ExperienceTransactionEntity(
                amount = amount, reason = reason, sourceType = sourceType,
                sourceId = sourceId, timestamp = now, balanceAfter = out.totalXp
            )
        )
        out.levelsGained.forEach { level -> dao.insertLevelHistory(LevelHistoryEntity(level = level, reachedAt = now)) }
        return updated to out.levelsGained
    }

    private suspend fun grantSkillXp(skillId: String, amount: Int) {
        if (amount <= 0) return
        val sp = dao.getSkillProgress(skillId) ?: SkillProgressEntity(skillId)
        val out = SkillManager.apply(sp.level, sp.xp, sp.totalXp, amount)
        dao.upsertSkillProgress(sp.copy(level = out.level, xp = out.currentXp, totalXp = out.totalXp))
    }

    private suspend fun unlockItemInternal(id: String): Boolean {
        val item = dao.getItem(id) ?: return false
        if (item.unlocked) return false
        dao.upsertItem(item.copy(unlocked = true))
        return true
    }

    private suspend fun advanceQuestInternal(
        q: QuestEntity, delta: Int, now: Long, character: CharacterEntity
    ): QuestAdvance {
        val key = QuestLogic.periodKey(q, now, zone)
        val pid = QuestLogic.progressId(q.id, key)
        val target = QuestLogic.targetValue(q)
        var p = dao.getQuestProgress(pid)
        if (p == null) {
            p = QuestProgressEntity(
                id = pid, questId = q.id, periodKey = key, progress = 0,
                target = target, status = "PENDING", startedAt = now
            )
        }
        if (p.status == "COMPLETED" || p.status == "ARCHIVED") return QuestAdvance(character, false, false)
        val newProgress = (p.progress + delta).coerceAtMost(target)
        if (newProgress >= target) {
            val (updatedChar, levels) = grantXp(
                character, q.rewardXp, "Misión: ${q.name}", "QUEST", "$pid", now
            )
            dao.upsertQuestProgress(
                p.copy(progress = newProgress, status = "COMPLETED", completedAt = now, claimed = true, claimedAt = now)
            )
            q.rewardItemId?.let { unlockItemInternal(it) }
            unlockItemInternal("medal_quest")
            if (q.type == "SPECIAL") unlockItemInternal("relic_cristal")
            return QuestAdvance(updatedChar, true, levels.isNotEmpty())
        } else {
            dao.upsertQuestProgress(p.copy(progress = newProgress, status = "IN_PROGRESS"))
            return QuestAdvance(character, false, false)
        }
    }

    private suspend fun maybeUnlockSurprise(): String? {
        val locked = dao.getInventory().filter { !it.unlocked && it.unlockCondition.startsWith("Sorpresa") }
        if (locked.isEmpty()) return null
        val pick = locked[kotlin.random.Random(System.currentTimeMillis()).nextInt(locked.size)]
        dao.upsertItem(pick.copy(unlocked = true))
        return pick.name
    }

    private suspend fun evaluateAchievements(now: Long): List<String> {
        val achievements = dao.getAchievements()
        val progress = dao.getAchievementsProgress().associateBy { it.achievementId }
        val logs = dao.getLogs()
        val books = dao.getBooks()
        val completedQuests = dao.getCompletedQuestProgress()
        val char = dao.getCharacter()
        val questDates: Set<LocalDate> = completedQuests.mapNotNull { it.completedAt }
            .map { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }.toSet()
        val streak = QuestLogic.maxDailyStreak(questDates)
        val unlocked = mutableListOf<String>()
        for (a in achievements) {
            val p = progress[a.id] ?: continue
            if (p.unlocked) continue
            val value: Int = when (a.metric) {
                "FIRST_ACTIVITY" -> logs.size
                "FIRST_BOOK" -> books.count { it.status == "COMPLETED" }
                "EXPLORATION_5" -> logs.count { it.category == Categories.EXPLORACION }
                "BIKE_10" -> logs.count { it.activityId == "bicicleta" }
                "STUDY_10" -> logs.count { it.category == Categories.APRENDIZAJE }
                "QUEST_STREAK_7" -> streak
                "COLLECTOR_10" -> dao.getInventory().count { it.unlocked }
                "VETERAN_10" -> char?.level ?: 1
                else -> 0
            }
            val newProgress = value.coerceAtMost(a.target)
            if (newProgress >= a.target) {
                dao.upsertAchievementProgress(p.copy(progress = newProgress, unlocked = true, unlockedAt = now))
                a.rewardItemId?.let { unlockItemInternal(it) }
                unlocked.add(a.name)
            } else if (newProgress != p.progress) {
                dao.upsertAchievementProgress(p.copy(progress = newProgress))
            }
        }
        if (char != null) {
            if (char.level >= 5) unlockItemInternal("cosmetic_manto")
            if (char.level >= 20) unlockItemInternal("cosmetic_armadura")
            if (char.level >= 25) unlockItemInternal("medal_lvl25")
        }
        return unlocked
    }

    // ---------------- Registro de actividades ----------------
    private fun dayBounds(now: Long): Pair<Long, Long> {
        val date = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return start to end
    }

    private suspend fun logActivityTx(
        activityId: String, minutes: Int, quantity: Int, note: String, source: String, now: Long
    ): GameOutcome {
        val activity = dao.getActivity(activityId)
            ?: return GameOutcome(message = "Actividad no encontrada")
        var character = dao.getCharacter()
            ?: return GameOutcome(message = "Primero crea tu personaje")
        val startLevel = character.level
        val startJobName = JobSystem.jobFor(character.characterClass, character.level, character.rebirths).name
        val (dayStart, dayEnd) = dayBounds(now)
        val alreadyToday = dao.getLogsBetween(dayStart, dayEnd)
            .filter { it.activityId == activityId }
            .sumOf { it.xpAwarded }
        val minutesEff = if (activity.modality == "TIME") minutes.coerceAtLeast(1) else 0
        val reward = RewardEngine.activityReward(activity, quantity, minutesEff, alreadyToday)
        val log = ActivityLogEntity(
            activityId = activity.id,
            activityName = activity.name,
            category = activity.category,
            skillId = activity.skillId,
            loggedAt = now,
            durationMinutes = minutesEff,
            quantity = when (activity.modality) {
                "TIME" -> minutesEff
                "COMPLETION" -> 1
                else -> quantity.coerceAtLeast(1)
            },
            xpAwarded = reward.totalXp,
            skillXpAwarded = reward.skillXp,
            note = note.trim(),
            source = source,
            breakdown = reward.breakdown
        )
        val logId = dao.insertLog(log)
        var leveled = false
        if (reward.totalXp > 0) {
            val (c, levels) = grantXp(
                character, reward.totalXp, "Actividad: ${activity.name}", "ACTIVITY", activity.id, now
            )
            character = c
            if (levels.isNotEmpty()) leveled = true
            grantSkillXp(activity.skillId, reward.skillXp)
        }
        val questsCompleted = mutableListOf<String>()
        val allQuests = dao.getQuests()
        for (q in allQuests) {
            if (!q.active) continue
            if (!QuestLogic.matchesActivity(q, activity.id, activity.category, activity.skillId)) continue
            val delta = if (q.targetMinutes > 0) minutesEff.coerceAtLeast(1) else 1
            val result = advanceQuestInternal(q, delta, now, character)
            character = result.character
            if (result.completed) questsCompleted.add(q.name)
            if (result.leveledUp) leveled = true
        }
        val totalSessions = dao.getLogs().size
        val surprise = if (totalSessions > 0 && totalSessions % 5 == 0) maybeUnlockSurprise() else null
        val unlocked = evaluateAchievements(now)
        val message = when {
            reward.totalXp == 0 -> "Sin XP nuevo: límite diario alcanzado"
            else -> "Actividad registrada"
        }
        return GameOutcome(
            logId = logId, xpAwarded = reward.totalXp, breakdown = reward.breakdown,
            leveledUp = leveled || character.level > startLevel, newLevel = character.level,
            questsCompleted = questsCompleted, achievementsUnlocked = unlocked,
            surpriseItem = surprise,
            jobChangedTo = JobSystem.jobFor(character.characterClass, character.level, character.rebirths).name.takeIf { it != startJobName },
            message = message
        )
    }

    suspend fun logActivity(activityId: String, minutes: Int, quantity: Int, note: String, source: String): GameOutcome =
        db.withTransaction {
            val now = System.currentTimeMillis()
            ensurePeriodicQuestsTx(now)
            logActivityTx(activityId, minutes, quantity, note, source, now)
        }

    // ---------------- Actividades personalizadas ----------------
    suspend fun saveCustomActivity(
        name: String, description: String, category: String, skillId: String,
        modality: String, baseXp: Int, xpPerUnit: Int, dailyLimitXp: Int?
    ) {
        db.withTransaction {
            val maxSort = dao.getAllActivities().maxOfOrNull { it.sortOrder } ?: 0
            val id = "custom_" + System.currentTimeMillis()
            dao.upsertActivity(
                ActivityEntity(
                    id = id, name = name.trim().ifBlank { "Actividad" },
                    description = description.trim(), category = category,
                    baseXp = baseXp.coerceAtLeast(0), skillId = skillId, modality = modality,
                    xpPerUnit = xpPerUnit.coerceAtLeast(0), minDurationMinutes = null,
                    dailyLimitXp = dailyLimitXp, isActive = true, isCustom = true,
                    timerEnabled = modality == "TIME", sortOrder = maxSort + 1
                )
            )
        }
    }

    // ---------------- Misiones personalizadas ----------------
    suspend fun createCustomQuest(
        name: String, description: String, category: String, conditionType: String,
        matchCategory: String?, targetSessions: Int, targetMinutes: Int, rewardXp: Int
    ): String {
        val id = "custom_" + System.currentTimeMillis()
        db.withTransaction {
            val q = QuestEntity(
                id = id, name = name.trim().ifBlank { "Misión personalizada" },
                description = description.trim(), category = category, type = "CUSTOM",
                conditionType = conditionType, matchCategory = matchCategory,
                targetSessions = targetSessions, targetMinutes = targetMinutes,
                rewardXp = rewardXp.coerceAtLeast(1), autoGenerated = false, active = true
            )
            dao.upsertQuest(q)
            val target = QuestLogic.targetValue(q)
            val now = System.currentTimeMillis()
            dao.upsertQuestProgress(
                QuestProgressEntity(
                    id = QuestLogic.progressId(id, "once"), questId = id, periodKey = "once",
                    progress = 0, target = target, status = "PENDING", startedAt = now
                )
            )
        }
        return id
    }

    suspend fun deleteCustomQuest(quest: QuestEntity) {
        db.withTransaction {
            dao.deleteQuestProgressByQuest(quest.id)
            dao.deleteQuest(quest)
        }
    }

    // ---------------- Registros, retos y extras ----------------
    suspend fun getLastLogTime(): Long? = dao.getLastLogTime()

    suspend fun getTimerOnce(): ActiveTimerEntity? = dao.getTimer()

    suspend fun getActivityName(activityId: String): String? = dao.getActivity(activityId)?.name

    suspend fun updateLogNote(logId: Long, note: String) {
        db.withTransaction { dao.updateLogNote(logId, note.trim()) }
    }

    suspend fun deleteLog(logId: Long): GameOutcome = db.withTransaction {
        val log = dao.getLogs().firstOrNull { it.id == logId }
            ?: return@withTransaction GameOutcome(message = "Registro no encontrado")
        val character = dao.getCharacter()
            ?: return@withTransaction GameOutcome(message = "Primero crea tu personaje")
        val startJobName = JobSystem.jobFor(character.characterClass, character.level, character.rebirths).name
        val newTotal = (character.totalXp - log.xpAwarded.toLong()).coerceAtLeast(0L)
        val levelOut = ExperienceManager.fromTotalXp(newTotal)
        val updatedCharacter = character.copy(level = levelOut.level, xp = levelOut.currentXp, totalXp = levelOut.totalXp)
        dao.upsertCharacter(updatedCharacter)
        val sp = dao.getSkillProgress(log.skillId)
        if (sp != null) {
            val newSkillTotal = (sp.totalXp - log.skillXpAwarded.toLong()).coerceAtLeast(0L)
            val skillOut = SkillManager.fromTotalXp(newSkillTotal)
            dao.upsertSkillProgress(sp.copy(level = skillOut.level, xp = skillOut.currentXp, totalXp = skillOut.totalXp))
        }
        if (log.xpAwarded > 0) {
            dao.insertTransaction(
                ExperienceTransactionEntity(
                    amount = -log.xpAwarded, reason = "Registro eliminado: ${log.activityName}",
                    sourceType = "CORRECTION", sourceId = log.activityId,
                    timestamp = log.loggedAt, balanceAfter = newTotal
                )
            )
        }
        dao.deleteLog(log)
        GameOutcome(
            xpAwarded = -log.xpAwarded,
            message = "Registro eliminado. La XP de ese registro fue descontada.",
            newLevel = updatedCharacter.level,
            jobChangedTo = JobSystem.jobFor(updatedCharacter.characterClass, updatedCharacter.level, updatedCharacter.rebirths).name.takeIf { it != startJobName }
        )
    }

    suspend fun rebirth(): GameOutcome = db.withTransaction {
        val character = dao.getCharacter()
            ?: return@withTransaction GameOutcome(message = "Primero crea tu personaje")
        if (character.level < JobSystem.MAX_LEVEL) {
            return@withTransaction GameOutcome(message = "Alcanza el nivel 99 para renacer.")
        }
        val now = System.currentTimeMillis()
        val newRebirths = character.rebirths + 1
        val updated = character.copy(level = 1, xp = 0, rebirths = newRebirths)
        dao.upsertCharacter(updated)
        dao.insertTransaction(
            ExperienceTransactionEntity(
                amount = 0, reason = "Renacimiento $newRebirths",
                sourceType = "REBIRTH", sourceId = "rebirth-$newRebirths",
                timestamp = now, balanceAfter = updated.totalXp
            )
        )
        val job = JobSystem.jobFor(updated.characterClass, 1, newRebirths)
        GameOutcome(
            newLevel = 1,
            jobChangedTo = job.name,
            message = "¡Has renacido! Comienzas una nueva vida como ${job.name}. Conservas tu XP total, habilidades, inventario, logros y misiones."
        )
    }

    suspend fun startChallenge(
        templateId: String, name: String, description: String, category: String,
        matchCategory: String?, matchSkillId: String?, targetSessions: Int, rewardXp: Int
    ) {
        db.withTransaction {
            val now = System.currentTimeMillis()
            val id = "challenge_${templateId}_$now"
            val quest = QuestEntity(
                id = id, name = name, description = description, category = category,
                type = "CHALLENGE", conditionType = "ACTIVITY",
                matchCategory = matchCategory, matchSkillId = matchSkillId,
                targetSessions = targetSessions.coerceAtLeast(1), targetMinutes = 0,
                rewardXp = rewardXp.coerceAtLeast(1), autoGenerated = false, active = true,
                startAt = now, endAt = now + 7L * 24L * 3600L * 1000L
            )
            dao.upsertQuest(quest)
            dao.upsertQuestProgress(
                QuestProgressEntity(
                    id = QuestLogic.progressId(id, "once"), questId = id, periodKey = "once",
                    progress = 0, target = QuestLogic.targetValue(quest), status = "PENDING", startedAt = now
                )
            )
        }
    }

    suspend fun createAutoBackup(context: Context): File {
        val dir = File(context.filesDir, "backups").apply { mkdirs() }
        val stamp = java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.US).format(Calendar.getInstance().time)
        val file = File(dir, "rpg-life-auto-$stamp.json")
        file.writeText(exportJson())
        val autos = dir.listFiles { f -> f.name.startsWith("rpg-life-auto-") }
            ?.sortedByDescending { it.name } ?: emptyList()
        autos.drop(4).forEach { it.delete() }
        return file
    }

    // ---------------- Inventario ----------------
    suspend fun equipItem(itemId: String) {
        db.withTransaction {
            val item = dao.getItem(itemId) ?: return@withTransaction
            if (!item.unlocked) return@withTransaction
            if (item.type != ItemType.TITLE && item.type != ItemType.COSMETIC) return@withTransaction
            val all = dao.getInventory()
            for (other in all) {
                if (other.type == item.type && other.equipped) dao.upsertItem(other.copy(equipped = false))
            }
            dao.upsertItem(item.copy(equipped = true))
            val c = dao.getCharacter() ?: return@withTransaction
            if (item.type == ItemType.TITLE) dao.upsertCharacter(c.copy(equippedTitle = item.id))
            else dao.upsertCharacter(c.copy(equippedCosmetic = item.id))
        }
    }

    suspend fun unequipItem(itemId: String) {
        db.withTransaction {
            val item = dao.getItem(itemId) ?: return@withTransaction
            dao.upsertItem(item.copy(equipped = false))
            val c = dao.getCharacter() ?: return@withTransaction
            if (item.type == ItemType.TITLE && c.equippedTitle == item.id) dao.upsertCharacter(c.copy(equippedTitle = null))
            if (item.type == ItemType.COSMETIC && c.equippedCosmetic == item.id) dao.upsertCharacter(c.copy(equippedCosmetic = null))
        }
    }

    // ---------------- Temporizador ----------------
    suspend fun startTimer(activityId: String) {
        db.withTransaction {
            dao.upsertTimer(
                ActiveTimerEntity(id = 1, activityId = activityId, startedAt = System.currentTimeMillis(), accumulatedMs = 0L, running = true)
            )
        }
    }

    suspend fun pauseTimer() {
        db.withTransaction {
            val t = dao.getTimer() ?: return@withTransaction
            if (!t.running) return@withTransaction
            val now = System.currentTimeMillis()
            dao.upsertTimer(t.copy(accumulatedMs = t.accumulatedMs + (now - t.startedAt).coerceAtLeast(0L), running = false))
        }
    }

    suspend fun resumeTimer() {
        db.withTransaction {
            val t = dao.getTimer() ?: return@withTransaction
            if (t.running) return@withTransaction
            dao.upsertTimer(t.copy(startedAt = System.currentTimeMillis(), running = true))
        }
    }

    suspend fun cancelTimer() {
        db.withTransaction { dao.clearTimer() }
    }

    suspend fun finishTimer(note: String): GameOutcome {
        return db.withTransaction {
            val t = dao.getTimer()
            if (t == null) return@withTransaction GameOutcome(message = "No hay temporizador activo")
            val now = System.currentTimeMillis()
            val elapsed = t.accumulatedMs + if (t.running) (now - t.startedAt).coerceAtLeast(0L) else 0L
            val minutes = kotlin.math.ceil(elapsed / 60000.0).toInt().coerceAtLeast(1)
            dao.clearTimer()
            ensurePeriodicQuestsTx(now)
            logActivityTx(t.activityId, minutes, 1, note, "TIMER", now)
        }
    }

    // ---------------- Biblioteca ----------------
    suspend fun addBook(title: String, author: String, totalPages: Int, notes: String) {
        db.withTransaction {
            dao.insertBook(BookEntity(title = title.trim(), author = author.trim(), totalPages = totalPages.coerceAtLeast(0), notes = notes.trim(), startDate = System.currentTimeMillis()))
        }
    }

    suspend fun updateBook(book: BookEntity) { db.withTransaction { dao.updateBook(book) } }

    suspend fun deleteBook(book: BookEntity) { db.withTransaction { dao.deleteBook(book) } }

    suspend fun completeBook(id: Long): GameOutcome = db.withTransaction {
        val book = dao.getBooks().firstOrNull { it.id == id }
            ?: return@withTransaction GameOutcome(message = "Libro no encontrado")
        if (book.rewardGranted) return@withTransaction GameOutcome(message = "Este libro ya otorgó su recompensa")
        val now = System.currentTimeMillis()
        val updated = book.copy(status = "COMPLETED", finishDate = now, rewardGranted = true,
            pagesRead = if (book.totalPages > 0) book.totalPages else book.pagesRead)
        dao.updateBook(updated)
        var character = dao.getCharacter() ?: return@withTransaction GameOutcome(message = "Primero crea tu personaje")
        val startLevel = character.level
        val startJobName = JobSystem.jobFor(character.characterClass, character.level, character.rebirths).name
        val reward = RewardEngine.libraryReward("BOOK")
        val (c, _) = grantXp(character, reward.xp, reward.label, "LIBRARY", "book:$id", now)
        character = c
        grantSkillXp(reward.skillId, (reward.xp / 2).coerceAtLeast(1))
        val questsCompleted = mutableListOf<String>()
        for (q in dao.getQuests()) {
            if (!q.active || q.conditionType != "BOOK") continue
            val r = advanceQuestInternal(q, 1, now, character)
            character = r.character
            if (r.completed) questsCompleted.add(q.name)
        }
        val unlocked = evaluateAchievements(now)
        GameOutcome(
            xpAwarded = reward.xp, breakdown = "${reward.label}: ${reward.xp} XP",
            leveledUp = character.level > startLevel, newLevel = character.level,
            questsCompleted = questsCompleted, achievementsUnlocked = unlocked,
            jobChangedTo = JobSystem.jobFor(character.characterClass, character.level, character.rebirths).name.takeIf { it != startJobName },
            message = "¡Libro terminado!"
        )
    }

    suspend fun addAudiobook(title: String, totalMinutes: Int) {
        db.withTransaction { dao.insertAudiobook(AudiobookEntity(title = title.trim(), totalMinutes = totalMinutes.coerceAtLeast(0), startDate = System.currentTimeMillis())) }
    }

    suspend fun updateAudiobook(audiobook: AudiobookEntity) { db.withTransaction { dao.updateAudiobook(audiobook) } }

    suspend fun deleteAudiobook(audiobook: AudiobookEntity) { db.withTransaction { dao.deleteAudiobook(audiobook) } }

    suspend fun completeAudiobook(id: Long): GameOutcome = db.withTransaction {
        val item = dao.getAudiobooks().firstOrNull { it.id == id }
            ?: return@withTransaction GameOutcome(message = "Audiolibro no encontrado")
        if (item.rewardGranted) return@withTransaction GameOutcome(message = "Ya otorgó su recompensa")
        val now = System.currentTimeMillis()
        dao.updateAudiobook(item.copy(status = "COMPLETED", finishDate = now, rewardGranted = true,
            listenedMinutes = if (item.totalMinutes > 0) item.totalMinutes else item.listenedMinutes))
        var character = dao.getCharacter() ?: return@withTransaction GameOutcome(message = "Primero crea tu personaje")
        val startLevel = character.level
        val startJobName = JobSystem.jobFor(character.characterClass, character.level, character.rebirths).name
        val reward = RewardEngine.libraryReward("AUDIOBOOK")
        val (c, _) = grantXp(character, reward.xp, reward.label, "LIBRARY", "audiobook:$id", now)
        character = c
        grantSkillXp(reward.skillId, (reward.xp / 2).coerceAtLeast(1))
        val questsCompleted = mutableListOf<String>()
        for (q in dao.getQuests()) {
            if (!q.active || q.conditionType != "AUDIOBOOK") continue
            val r = advanceQuestInternal(q, 1, now, character)
            character = r.character
            if (r.completed) questsCompleted.add(q.name)
        }
        val unlocked = evaluateAchievements(now)
        GameOutcome(
            xpAwarded = reward.xp, breakdown = "${reward.label}: ${reward.xp} XP",
            leveledUp = character.level > startLevel, newLevel = character.level,
            questsCompleted = questsCompleted, achievementsUnlocked = unlocked,
            jobChangedTo = JobSystem.jobFor(character.characterClass, character.level, character.rebirths).name.takeIf { it != startJobName },
            message = "¡Audiolibro terminado!"
        )
    }

    suspend fun addGame(title: String, platform: String, notes: String) {
        db.withTransaction { dao.insertGame(GameEntity(title = title.trim(), platform = platform.trim(), notes = notes.trim(), startDate = System.currentTimeMillis())) }
    }

    suspend fun updateGame(game: GameEntity) { db.withTransaction { dao.updateGame(game) } }

    suspend fun deleteGame(game: GameEntity) { db.withTransaction { dao.deleteGame(game) } }

    suspend fun completeGame(id: Long): GameOutcome = db.withTransaction {
        val game = dao.getGames().firstOrNull { it.id == id }
            ?: return@withTransaction GameOutcome(message = "Videojuego no encontrado")
        if (game.rewardGranted) return@withTransaction GameOutcome(message = "Ya otorgó su recompensa")
        val now = System.currentTimeMillis()
        dao.updateGame(game.copy(status = "COMPLETED", finishDate = now, rewardGranted = true))
        var character = dao.getCharacter() ?: return@withTransaction GameOutcome(message = "Primero crea tu personaje")
        val startLevel = character.level
        val startJobName = JobSystem.jobFor(character.characterClass, character.level, character.rebirths).name
        val reward = RewardEngine.libraryReward("GAME")
        val (c, _) = grantXp(character, reward.xp, reward.label, "LIBRARY", "game:$id", now)
        character = c
        grantSkillXp(reward.skillId, (reward.xp / 2).coerceAtLeast(1))
        val questsCompleted = mutableListOf<String>()
        for (q in dao.getQuests()) {
            if (!q.active || q.conditionType != "GAME") continue
            val r = advanceQuestInternal(q, 1, now, character)
            character = r.character
            if (r.completed) questsCompleted.add(q.name)
        }
        val unlocked = evaluateAchievements(now)
        GameOutcome(
            xpAwarded = reward.xp, breakdown = "${reward.label}: ${reward.xp} XP",
            leveledUp = character.level > startLevel, newLevel = character.level,
            questsCompleted = questsCompleted, achievementsUnlocked = unlocked,
            jobChangedTo = JobSystem.jobFor(character.characterClass, character.level, character.rebirths).name.takeIf { it != startJobName },
            message = "¡Videojuego completado!"
        )
    }

    suspend fun addCourse(title: String, description: String) {
        db.withTransaction { dao.insertCourse(CourseEntity(title = title.trim(), description = description.trim(), startDate = System.currentTimeMillis())) }
    }

    suspend fun updateCourse(course: CourseEntity) { db.withTransaction { dao.updateCourse(course) } }

    suspend fun deleteCourse(course: CourseEntity) { db.withTransaction { dao.deleteCourse(course) } }

    suspend fun completeCourse(id: Long): GameOutcome = db.withTransaction {
        val course = dao.getCourses().firstOrNull { it.id == id }
            ?: return@withTransaction GameOutcome(message = "Curso no encontrado")
        if (course.rewardGranted) return@withTransaction GameOutcome(message = "Ya otorgó su recompensa")
        val now = System.currentTimeMillis()
        dao.updateCourse(course.copy(progress = 100, status = "COMPLETED", rewardGranted = true))
        var character = dao.getCharacter() ?: return@withTransaction GameOutcome(message = "Primero crea tu personaje")
        val startLevel = character.level
        val startJobName = JobSystem.jobFor(character.characterClass, character.level, character.rebirths).name
        val reward = RewardEngine.libraryReward("COURSE")
        val (c, _) = grantXp(character, reward.xp, reward.label, "LIBRARY", "course:$id", now)
        character = c
        grantSkillXp(reward.skillId, (reward.xp / 2).coerceAtLeast(1))
        val questsCompleted = mutableListOf<String>()
        for (q in dao.getQuests()) {
            if (!q.active || q.conditionType != "COURSE") continue
            val r = advanceQuestInternal(q, 1, now, character)
            character = r.character
            if (r.completed) questsCompleted.add(q.name)
        }
        val unlocked = evaluateAchievements(now)
        GameOutcome(
            xpAwarded = reward.xp, breakdown = "${reward.label}: ${reward.xp} XP",
            leveledUp = character.level > startLevel, newLevel = character.level,
            questsCompleted = questsCompleted, achievementsUnlocked = unlocked,
            jobChangedTo = JobSystem.jobFor(character.characterClass, character.level, character.rebirths).name.takeIf { it != startJobName },
            message = "¡Curso o proyecto terminado!"
        )
    }

    // ---------------- Respaldo ----------------
    suspend fun exportJson(): String {
        val root = JSONObject()
        root.put("format", "rpg-life-backup")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("character", dao.getCharacter()?.let { characterToJson(it) } ?: JSONObject.NULL)
        root.put("skills", JSONArray().apply { dao.getSkills().forEach { put(skillToJson(it)) } })
        root.put("skillProgress", JSONArray().apply { dao.getSkillsProgress().forEach { put(skillProgressToJson(it)) } })
        root.put("activities", JSONArray().apply { dao.getAllActivities().forEach { put(activityToJson(it)) } })
        root.put("logs", JSONArray().apply { dao.getLogs().forEach { put(logToJson(it)) } })
        root.put("quests", JSONArray().apply { dao.getQuests().forEach { put(questToJson(it)) } })
        root.put("questProgress", JSONArray().apply { dao.getQuestProgressList().forEach { put(questProgressToJson(it)) } })
        root.put("inventory", JSONArray().apply { dao.getInventory().forEach { put(itemToJson(it)) } })
        root.put("achievements", JSONArray().apply { dao.getAchievements().forEach { put(achievementToJson(it)) } })
        root.put("achievementProgress", JSONArray().apply { dao.getAchievementsProgress().forEach { put(achProgressToJson(it)) } })
        root.put("books", JSONArray().apply { dao.getBooks().forEach { put(bookToJson(it)) } })
        root.put("audiobooks", JSONArray().apply { dao.getAudiobooks().forEach { put(audiobookToJson(it)) } })
        root.put("games", JSONArray().apply { dao.getGames().forEach { put(gameToJson(it)) } })
        root.put("courses", JSONArray().apply { dao.getCourses().forEach { put(courseToJson(it)) } })
        root.put("xpTransactions", JSONArray().apply { dao.getTransactions().forEach { put(transactionToJson(it)) } })
        root.put("levelHistory", JSONArray().apply { dao.getLevelHistory().forEach { put(levelHistoryToJson(it)) } })
        root.put("timer", dao.getTimer()?.let { timerToJson(it) } ?: JSONObject.NULL)
        return root.toString(2)
    }

    suspend fun validateBackup(json: String): ImportCheck {
        return try {
            val root = JSONObject(json)
            if (root.optString("format") != "rpg-life-backup") {
                return ImportCheck(false, "", "El archivo no es un respaldo de RPG Life")
            }
            val version = root.optInt("version", -1)
            if (version != 1) return ImportCheck(false, "", "Versión de respaldo no soportada: $version")
            val required = listOf(
                "skills", "skillProgress", "activities", "logs", "quests", "questProgress",
                "inventory", "achievements", "achievementProgress", "books", "audiobooks",
                "games", "courses", "xpTransactions", "levelHistory"
            )
            for (key in required) {
                if (!root.has(key) || root.get(key) !is JSONArray) {
                    return ImportCheck(false, "", "Falta la sección obligatoria: $key")
                }
            }
            // Validar personaje si existe
            if (root.has("character") && !root.isNull("character")) {
                val ch = root.getJSONObject("character")
                if (ch.optString("name").isBlank() || ch.optString("characterClass").isBlank()) {
                    return ImportCheck(false, "", "El personaje del respaldo está incompleto")
                }
            }
            val summary = "Personaje: ${if (root.isNull("character")) "ninguno" else root.getJSONObject("character").optString("name")} · " +
                "Actividades: ${root.getJSONArray("activities").length()} · " +
                "Registros: ${root.getJSONArray("logs").length()} · " +
                "Objetos: ${root.getJSONArray("inventory").length()} · " +
                "Misiones: ${root.getJSONArray("quests").length()}"
            ImportCheck(true, summary)
        } catch (e: JSONException) {
            ImportCheck(false, "", "JSON inválido: ${e.message}")
        } catch (e: Exception) {
            ImportCheck(false, "", "Archivo inválido: ${e.message}")
        }
    }

    private suspend fun createInternalBackup(context: Context): File {
        val dir = File(context.filesDir, "backups").apply { mkdirs() }
        val stamp = java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.US).format(Calendar.getInstance().time)
        val file = File(dir, "rpg-life-preimport-$stamp.json")
        file.writeText(exportJson())
        return file
    }

    suspend fun importBackup(context: Context, json: String): ImportResult {
        val check = validateBackup(json)
        if (!check.valid) return ImportResult(false, check.error ?: "Respaldo inválido")
        val backup = try {
            createInternalBackup(context)
        } catch (e: Exception) {
            return ImportResult(false, "No se pudo crear la copia de seguridad previa: ${e.message}")
        }
        return try {
            val root = JSONObject(json)
            db.withTransaction {
                clearAllTables()
                if (!root.isNull("character")) dao.upsertCharacter(characterFromJson(root.getJSONObject("character")))
                root.getJSONArray("skills").objects().forEach { dao.upsertSkill(skillFromJson(it)) }
                dao.upsertSkillProgressList(root.getJSONArray("skillProgress").objects().map { skillProgressFromJson(it) })
                dao.upsertActivities(root.getJSONArray("activities").objects().map { activityFromJson(it) })
                root.getJSONArray("logs").objects().forEach { val l = logFromJson(it); dao.insertLog(l) }
                dao.upsertQuests(root.getJSONArray("quests").objects().map { questFromJson(it) })
                dao.upsertQuestProgressList(root.getJSONArray("questProgress").objects().map { questProgressFromJson(it) })
                dao.upsertItems(root.getJSONArray("inventory").objects().map { itemFromJson(it) })
                dao.upsertAchievements(root.getJSONArray("achievements").objects().map { achievementFromJson(it) })
                root.getJSONArray("achievementProgress").objects().forEach { dao.upsertAchievementProgress(achProgressFromJson(it)) }
                root.getJSONArray("books").objects().forEach { dao.insertBook(bookFromJson(it)) }
                root.getJSONArray("audiobooks").objects().forEach { dao.insertAudiobook(audiobookFromJson(it)) }
                root.getJSONArray("games").objects().forEach { dao.insertGame(gameFromJson(it)) }
                root.getJSONArray("courses").objects().forEach { dao.insertCourse(courseFromJson(it)) }
                dao.insertTransactions(root.getJSONArray("xpTransactions").objects().map { transactionFromJson(it) })
                dao.insertLevelHistoryList(root.getJSONArray("levelHistory").objects().map { levelHistoryFromJson(it) })
                if (root.has("timer") && !root.isNull("timer")) dao.upsertTimer(timerFromJson(root.getJSONObject("timer")))
            }
            ensureSeeded()
            ImportResult(true, "Respaldo importado correctamente. Copia previa: ${backup.name}")
        } catch (e: Exception) {
            ImportResult(false, "No se pudo importar: ${e.message}")
        }
    }

    private suspend fun clearAllTables() {
        dao.clearCharacters()
        dao.clearSkillProgress()
        dao.clearSkills()
        dao.clearActivities()
        dao.clearActivityLogs()
        dao.clearQuests()
        dao.clearQuestProgress()
        dao.clearInventory()
        dao.clearAchievements()
        dao.clearAchievementProgress()
        dao.clearBooks()
        dao.clearAudiobooks()
        dao.clearGames()
        dao.clearCourses()
        dao.clearTransactions()
        dao.clearLevelHistory()
        dao.clearTimerTable()
    }

    // ---------------- JSON helpers ----------------
    private fun CharacterEntity.toJ() = JSONObject().apply {
        put("id", id); put("name", name); put("characterClass", characterClass)
        put("level", level); put("xp", xp); put("totalXp", totalXp); put("createdAt", createdAt)
        put("appearance", appearance); put("rebirths", rebirths)
        put("equippedTitle", equippedTitle ?: JSONObject.NULL)
        put("equippedCosmetic", equippedCosmetic ?: JSONObject.NULL)
    }
    private fun characterToJson(c: CharacterEntity) = c.toJ()
    private fun characterFromJson(o: JSONObject) = CharacterEntity(
        id = o.optInt("id", 1), name = o.getString("name"), characterClass = o.getString("characterClass"),
        level = o.optInt("level", 1), xp = o.optInt("xp", 0), totalXp = o.optLong("totalXp", 0),
        createdAt = o.optLong("createdAt", System.currentTimeMillis()), appearance = o.optInt("appearance", 0),
        rebirths = o.optInt("rebirths", 0),
        equippedTitle = o.strOrNull("equippedTitle"), equippedCosmetic = o.strOrNull("equippedCosmetic")
    )

    private fun skillToJson(s: SkillEntity) = JSONObject().apply {
        put("id", s.id); put("name", s.name); put("description", s.description); put("icon", s.icon)
        put("category", s.category); put("sortOrder", s.sortOrder)
    }
    private fun skillFromJson(o: JSONObject) = SkillEntity(
        id = o.getString("id"), name = o.getString("name"), description = o.optString("description"),
        icon = o.optString("icon"), category = o.optString("category"), sortOrder = o.optInt("sortOrder")
    )
    private fun skillProgressToJson(p: SkillProgressEntity) = JSONObject().apply {
        put("skillId", p.skillId); put("level", p.level); put("xp", p.xp); put("totalXp", p.totalXp)
    }
    private fun skillProgressFromJson(o: JSONObject) = SkillProgressEntity(
        skillId = o.getString("skillId"), level = o.optInt("level", 1), xp = o.optInt("xp", 0), totalXp = o.optLong("totalXp", 0)
    )
    private fun activityToJson(a: ActivityEntity) = JSONObject().apply {
        put("id", a.id); put("name", a.name); put("description", a.description); put("category", a.category)
        put("baseXp", a.baseXp); put("skillId", a.skillId); put("modality", a.modality); put("xpPerUnit", a.xpPerUnit)
        put("minDurationMinutes", a.minDurationMinutes ?: JSONObject.NULL); put("dailyLimitXp", a.dailyLimitXp ?: JSONObject.NULL)
        put("isActive", a.isActive); put("isCustom", a.isCustom); put("timerEnabled", a.timerEnabled); put("sortOrder", a.sortOrder)
    }
    private fun activityFromJson(o: JSONObject) = ActivityEntity(
        id = o.getString("id"), name = o.getString("name"), description = o.optString("description"),
        category = o.optString("category"), baseXp = o.optInt("baseXp", 10), skillId = o.optString("skillId", "disciplina"),
        modality = o.optString("modality", "TIME"), xpPerUnit = o.optInt("xpPerUnit", 0),
        minDurationMinutes = o.optIntOrNull("minDurationMinutes"), dailyLimitXp = o.optIntOrNull("dailyLimitXp"),
        isActive = o.optBoolean("isActive", true), isCustom = o.optBoolean("isCustom", false),
        timerEnabled = o.optBoolean("timerEnabled", true), sortOrder = o.optInt("sortOrder", 0)
    )
    private fun logToJson(l: ActivityLogEntity) = JSONObject().apply {
        put("id", l.id); put("activityId", l.activityId); put("activityName", l.activityName); put("category", l.category)
        put("skillId", l.skillId); put("loggedAt", l.loggedAt); put("durationMinutes", l.durationMinutes)
        put("quantity", l.quantity); put("xpAwarded", l.xpAwarded); put("skillXpAwarded", l.skillXpAwarded)
        put("note", l.note); put("source", l.source); put("breakdown", l.breakdown)
    }
    private fun logFromJson(o: JSONObject) = ActivityLogEntity(
        id = o.optLong("id", 0), activityId = o.getString("activityId"), activityName = o.optString("activityName"),
        category = o.optString("category"), skillId = o.optString("skillId"), loggedAt = o.optLong("loggedAt"),
        durationMinutes = o.optInt("durationMinutes", 0), quantity = o.optInt("quantity", 1),
        xpAwarded = o.optInt("xpAwarded", 0), skillXpAwarded = o.optInt("skillXpAwarded", 0),
        note = o.optString("note"), source = o.optString("source", "MANUAL"), breakdown = o.optString("breakdown")
    )
    private fun questToJson(q: QuestEntity) = JSONObject().apply {
        put("id", q.id); put("name", q.name); put("description", q.description); put("category", q.category)
        put("type", q.type); put("conditionType", q.conditionType); put("matchActivityId", q.matchActivityId ?: JSONObject.NULL)
        put("matchCategory", q.matchCategory ?: JSONObject.NULL); put("matchSkillId", q.matchSkillId ?: JSONObject.NULL)
        put("targetSessions", q.targetSessions); put("targetMinutes", q.targetMinutes); put("rewardXp", q.rewardXp)
        put("rewardItemId", q.rewardItemId ?: JSONObject.NULL); put("autoGenerated", q.autoGenerated)
        put("active", q.active); put("startAt", q.startAt ?: JSONObject.NULL); put("endAt", q.endAt ?: JSONObject.NULL)
    }
    private fun questFromJson(o: JSONObject) = QuestEntity(
        id = o.getString("id"), name = o.getString("name"), description = o.optString("description"),
        category = o.optString("category"), type = o.optString("type", "CUSTOM"), conditionType = o.optString("conditionType", "ACTIVITY"),
        matchActivityId = o.strOrNull("matchActivityId"), matchCategory = o.strOrNull("matchCategory"),
        matchSkillId = o.strOrNull("matchSkillId"), targetSessions = o.optInt("targetSessions", 0),
        targetMinutes = o.optInt("targetMinutes", 0), rewardXp = o.optInt("rewardXp", 10),
        rewardItemId = o.strOrNull("rewardItemId"), autoGenerated = o.optBoolean("autoGenerated", false),
        active = o.optBoolean("active", true), startAt = o.optLongOrNull("startAt"), endAt = o.optLongOrNull("endAt")
    )
    private fun questProgressToJson(p: QuestProgressEntity) = JSONObject().apply {
        put("id", p.id); put("questId", p.questId); put("periodKey", p.periodKey); put("progress", p.progress)
        put("target", p.target); put("status", p.status); put("startedAt", p.startedAt)
        put("completedAt", p.completedAt ?: JSONObject.NULL); put("claimed", p.claimed)
        put("claimedAt", p.claimedAt ?: JSONObject.NULL)
    }
    private fun questProgressFromJson(o: JSONObject) = QuestProgressEntity(
        id = o.getString("id"), questId = o.getString("questId"), periodKey = o.optString("periodKey", "once"),
        progress = o.optInt("progress", 0), target = o.optInt("target", 1), status = o.optString("status", "PENDING"),
        startedAt = o.optLong("startedAt", System.currentTimeMillis()), completedAt = o.optLongOrNull("completedAt"),
        claimed = o.optBoolean("claimed", false), claimedAt = o.optLongOrNull("claimedAt")
    )
    private fun itemToJson(i: InventoryItemEntity) = JSONObject().apply {
        put("id", i.id); put("name", i.name); put("description", i.description); put("type", i.type)
        put("rarity", i.rarity); put("image", i.image); put("unlockCondition", i.unlockCondition)
        put("unlocked", i.unlocked); put("equipped", i.equipped)
    }
    private fun itemFromJson(o: JSONObject) = InventoryItemEntity(
        id = o.getString("id"), name = o.getString("name"), description = o.optString("description"),
        type = o.optString("type"), rarity = o.optString("rarity"), image = o.optString("image"),
        unlockCondition = o.optString("unlockCondition"), unlocked = o.optBoolean("unlocked", false),
        equipped = o.optBoolean("equipped", false)
    )
    private fun achievementToJson(a: AchievementEntity) = JSONObject().apply {
        put("id", a.id); put("name", a.name); put("description", a.description); put("icon", a.icon)
        put("metric", a.metric); put("target", a.target); put("rewardItemId", a.rewardItemId ?: JSONObject.NULL)
        put("sortOrder", a.sortOrder)
    }
    private fun achievementFromJson(o: JSONObject) = AchievementEntity(
        id = o.getString("id"), name = o.getString("name"), description = o.optString("description"),
        icon = o.optString("icon"), metric = o.optString("metric"), target = o.optInt("target", 1),
        rewardItemId = o.strOrNull("rewardItemId"), sortOrder = o.optInt("sortOrder", 0)
    )
    private fun achProgressToJson(p: AchievementProgressEntity) = JSONObject().apply {
        put("achievementId", p.achievementId); put("progress", p.progress); put("target", p.target)
        put("unlocked", p.unlocked); put("unlockedAt", p.unlockedAt ?: JSONObject.NULL)
    }
    private fun achProgressFromJson(o: JSONObject) = AchievementProgressEntity(
        achievementId = o.getString("achievementId"), progress = o.optInt("progress", 0),
        target = o.optInt("target", 1), unlocked = o.optBoolean("unlocked", false),
        unlockedAt = o.optLongOrNull("unlockedAt")
    )
    private fun bookToJson(b: BookEntity) = JSONObject().apply {
        put("id", b.id); put("title", b.title); put("author", b.author)
        put("startDate", b.startDate ?: JSONObject.NULL); put("finishDate", b.finishDate ?: JSONObject.NULL)
        put("totalPages", b.totalPages); put("pagesRead", b.pagesRead); put("status", b.status)
        put("notes", b.notes); put("rewardGranted", b.rewardGranted)
    }
    private fun bookFromJson(o: JSONObject) = BookEntity(
        id = o.optLong("id", 0), title = o.getString("title"), author = o.optString("author"),
        startDate = o.optLongOrNull("startDate"), finishDate = o.optLongOrNull("finishDate"),
        totalPages = o.optInt("totalPages", 0), pagesRead = o.optInt("pagesRead", 0),
        status = o.optString("status", "READING"), notes = o.optString("notes"),
        rewardGranted = o.optBoolean("rewardGranted", false)
    )
    private fun audiobookToJson(a: AudiobookEntity) = JSONObject().apply {
        put("id", a.id); put("title", a.title); put("totalMinutes", a.totalMinutes); put("listenedMinutes", a.listenedMinutes)
        put("status", a.status); put("startDate", a.startDate ?: JSONObject.NULL); put("finishDate", a.finishDate ?: JSONObject.NULL)
        put("rewardGranted", a.rewardGranted)
    }
    private fun audiobookFromJson(o: JSONObject) = AudiobookEntity(
        id = o.optLong("id", 0), title = o.getString("title"), totalMinutes = o.optInt("totalMinutes", 0),
        listenedMinutes = o.optInt("listenedMinutes", 0), status = o.optString("status", "LISTENING"),
        startDate = o.optLongOrNull("startDate"), finishDate = o.optLongOrNull("finishDate"),
        rewardGranted = o.optBoolean("rewardGranted", false)
    )
    private fun gameToJson(g: GameEntity) = JSONObject().apply {
        put("id", g.id); put("title", g.title); put("platform", g.platform)
        put("startDate", g.startDate ?: JSONObject.NULL); put("finishDate", g.finishDate ?: JSONObject.NULL)
        put("status", g.status); put("notes", g.notes); put("rewardGranted", g.rewardGranted)
    }
    private fun gameFromJson(o: JSONObject) = GameEntity(
        id = o.optLong("id", 0), title = o.getString("title"), platform = o.optString("platform"),
        startDate = o.optLongOrNull("startDate"), finishDate = o.optLongOrNull("finishDate"),
        status = o.optString("status", "PLAYING"), notes = o.optString("notes"),
        rewardGranted = o.optBoolean("rewardGranted", false)
    )
    private fun courseToJson(c: CourseEntity) = JSONObject().apply {
        put("id", c.id); put("title", c.title); put("description", c.description); put("progress", c.progress)
        put("startDate", c.startDate ?: JSONObject.NULL); put("status", c.status); put("rewardGranted", c.rewardGranted)
    }
    private fun courseFromJson(o: JSONObject) = CourseEntity(
        id = o.optLong("id", 0), title = o.getString("title"), description = o.optString("description"),
        progress = o.optInt("progress", 0), startDate = o.optLongOrNull("startDate"),
        status = o.optString("status", "IN_PROGRESS"), rewardGranted = o.optBoolean("rewardGranted", false)
    )
    private fun transactionToJson(t: ExperienceTransactionEntity) = JSONObject().apply {
        put("id", t.id); put("amount", t.amount); put("reason", t.reason); put("sourceType", t.sourceType)
        put("sourceId", t.sourceId); put("timestamp", t.timestamp); put("balanceAfter", t.balanceAfter)
    }
    private fun transactionFromJson(o: JSONObject) = ExperienceTransactionEntity(
        id = o.optLong("id", 0), amount = o.optInt("amount", 0), reason = o.optString("reason"),
        sourceType = o.optString("sourceType"), sourceId = o.optString("sourceId"),
        timestamp = o.optLong("timestamp", System.currentTimeMillis()), balanceAfter = o.optLong("balanceAfter", 0)
    )
    private fun levelHistoryToJson(l: LevelHistoryEntity) = JSONObject().apply {
        put("id", l.id); put("level", l.level); put("reachedAt", l.reachedAt)
    }
    private fun levelHistoryFromJson(o: JSONObject) = LevelHistoryEntity(
        id = o.optLong("id", 0), level = o.optInt("level", 1), reachedAt = o.optLong("reachedAt", System.currentTimeMillis())
    )
    private fun timerToJson(t: ActiveTimerEntity) = JSONObject().apply {
        put("id", t.id); put("activityId", t.activityId); put("startedAt", t.startedAt)
        put("accumulatedMs", t.accumulatedMs); put("running", t.running)
    }
    private fun timerFromJson(o: JSONObject) = ActiveTimerEntity(
        id = o.optInt("id", 1), activityId = o.getString("activityId"),
        startedAt = o.optLong("startedAt", System.currentTimeMillis()),
        accumulatedMs = o.optLong("accumulatedMs", 0), running = o.optBoolean("running", true)
    )

    private fun JSONArray.objects(): List<JSONObject> {
        val list = ArrayList<JSONObject>(length())
        for (i in 0 until length()) list.add(getJSONObject(i))
        return list
    }

    private fun JSONObject.strOrNull(key: String): String? = if (isNull(key)) null else optString(key)
    private fun JSONObject.optLongOrNull(key: String): Long? = if (isNull(key)) null else optLong(key)
    private fun JSONObject.optIntOrNull(key: String): Int? = if (isNull(key)) null else optInt(key)
}
