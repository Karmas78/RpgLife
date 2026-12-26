package com.karmas.rpglife

import com.karmas.rpglife.data.QuestEntity
import com.karmas.rpglife.domain.QuestLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class QuestLogicTest {
    private val zone = ZoneId.of("America/Santiago")

    private fun millisOf(year: Int, month: Int, day: Int, hour: Int = 12): Long =
        ZonedDateTime.of(year, month, day, hour, 0, 0, 0, zone).toInstant().toEpochMilli()

    @Test
    fun `clave diaria usa fecha local`() {
        val now = millisOf(2026, 12, 25)
        assertEquals("daily-2026-12-25", QuestLogic.dailyKey(now, zone))
    }

    @Test
    fun `clave semanal iso por semana`() {
        val now = millisOf(2026, 12, 25)
        assertTrue(QuestLogic.weeklyKey(now, zone).startsWith("weekly-2026-W"))
    }

    @Test
    fun `misiones diarias y semanales cambian de periodo`() {
        val daily = QuestEntity("q", "q", "", "", "DAILY", "ACTIVITY", targetMinutes = 10, rewardXp = 10)
        val weekly = daily.copy(type = "WEEKLY")
        val special = daily.copy(type = "SPECIAL")
        val day1 = millisOf(2026, 12, 25)
        val day2 = millisOf(2026, 12, 26)
        assertEquals(QuestLogic.dailyKey(day1, zone), QuestLogic.periodKey(daily, day1, zone))
        assertTrue(QuestLogic.periodKey(daily, day1, zone) != QuestLogic.periodKey(daily, day2, zone))
        assertEquals(QuestLogic.weeklyKey(day1, zone), QuestLogic.periodKey(weekly, day1, zone))
        assertEquals("once", QuestLogic.periodKey(special, day1, zone))
    }

    @Test
    fun `coincidencia de actividad por categoria y habilidad`() {
        val q = QuestEntity("q", "q", "", "", "DAILY", "ACTIVITY", matchCategory = "Lectura", matchSkillId = "sabiduria", rewardXp = 10)
        assertTrue(QuestLogic.matchesActivity(q, "leer", "Lectura", "sabiduria"))
        assertFalse(QuestLogic.matchesActivity(q, "leer", "Aprendizaje", "sabiduria"))
        assertFalse(QuestLogic.matchesActivity(q, "leer", "Lectura", "intelecto"))
    }

    @Test
    fun `racha maxima de dias consecutivos`() {
        val dates = setOf(
            LocalDate.of(2026, 12, 20),
            LocalDate.of(2026, 12, 21),
            LocalDate.of(2026, 12, 22),
            LocalDate.of(2026, 12, 25)
        )
        assertEquals(3, QuestLogic.maxDailyStreak(dates))
        assertEquals(0, QuestLogic.maxDailyStreak(emptySet()))
    }

    @Test
    fun `objetivo usa minutos si existen y si no sesiones`() {
        val minutesQuest = QuestEntity("q", "q", "", "", "WEEKLY", "ACTIVITY", targetSessions = 3, targetMinutes = 90, rewardXp = 10)
        val sessionsQuest = minutesQuest.copy(targetMinutes = 0)
        assertEquals(90, QuestLogic.targetValue(minutesQuest))
        assertEquals(3, QuestLogic.targetValue(sessionsQuest))
    }
}
