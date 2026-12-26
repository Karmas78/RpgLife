package com.karmas.rpglife.domain

import com.karmas.rpglife.data.QuestEntity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.WeekFields

/**
 * Reglas puras de misiones: fechas locales, claves de periodo y condiciones.
 */
object QuestLogic {

    fun dailyKey(now: Long, zone: ZoneId = ZoneId.systemDefault()): String {
        val date = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        return "daily-$date"
    }

    fun weeklyKey(now: Long, zone: ZoneId = ZoneId.systemDefault()): String {
        val date = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        val weekFields = WeekFields.ISO
        val week = date.get(weekFields.weekOfWeekBasedYear())
        val year = date.get(weekFields.weekBasedYear())
        return "weekly-$year-W" + week.toString().padStart(2, '0')
    }

    /** Clave del periodo vigente para misiones automáticas. */
    fun periodKey(quest: QuestEntity, now: Long, zone: ZoneId = ZoneId.systemDefault()): String = when (quest.type) {
        "DAILY" -> dailyKey(now, zone)
        "WEEKLY", "BOSS" -> weeklyKey(now, zone)
        else -> "once"
    }

    fun progressId(questId: String, periodKey: String): String = "$questId:$periodKey"

    fun targetValue(quest: QuestEntity): Int =
        if (quest.targetMinutes > 0) quest.targetMinutes else quest.targetSessions.coerceAtLeast(1)

    fun matchesActivity(quest: QuestEntity, activityId: String, category: String, skillId: String): Boolean {
        if (quest.conditionType != "ACTIVITY") return false
        if (quest.matchActivityId != null && quest.matchActivityId != activityId) return false
        if (quest.matchCategory != null && quest.matchCategory != category) return false
        if (quest.matchSkillId != null && quest.matchSkillId != skillId) return false
        return true
    }

    /** Días consecutivos más largos con al menos una misión completada. */
    fun maxDailyStreak(dates: Set<LocalDate>): Int {
        if (dates.isEmpty()) return 0
        val sorted = dates.sorted()
        var best = 1
        var current = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] == sorted[i - 1].plusDays(1)) {
                current += 1
                if (current > best) best = current
            } else if (sorted[i] != sorted[i - 1]) {
                current = 1
            }
        }
        return best
    }

    fun weekStart(date: LocalDate): LocalDate = date.with(DayOfWeek.MONDAY)
}
