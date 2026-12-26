package com.karmas.rpglife

import com.karmas.rpglife.data.ActivityLogEntity
import com.karmas.rpglife.data.ExperienceTransactionEntity
import com.karmas.rpglife.domain.StatsCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class StatsCalculatorTest {
    private val zone = ZoneId.of("America/Santiago")
    private fun at(date: LocalDate, hour: Int, minute: Int = 0): Long =
        ZonedDateTime.of(date, LocalTime.of(hour, minute), zone).toInstant().toEpochMilli()

    private fun log(
        day: LocalDate, hour: Int, minutes: Int, category: String, activityId: String,
        name: String, xp: Int, source: String = "MANUAL"
    ) = ActivityLogEntity(
        id = 0, activityId = activityId, activityName = name, category = category,
        skillId = "vitalidad", loggedAt = at(day, hour), durationMinutes = minutes,
        quantity = 1, xpAwarded = xp, skillXpAwarded = xp / 2, source = source
    )

    private fun tx(day: LocalDate, hour: Int, amount: Int) = ExperienceTransactionEntity(
        id = 0, amount = amount, reason = "prueba", sourceType = "ACTIVITY",
        timestamp = at(day, hour), balanceAfter = 0
    )

    @Test
    fun `calcula totales y periodos de minutos, sesiones y xp`() {
        val day1 = LocalDate.of(2026, 12, 25)
        val day2 = LocalDate.of(2026, 12, 26)
        val logs = listOf(
            log(day1, 10, 30, "Actividad física", "bicicleta", "Bicicleta", 70, "TIMER"),
            log(day1, 11, 15, "Lectura", "leer", "Leer", 25),
            log(day2, 19, 60, "Actividad física", "bicicleta", "Bicicleta", 80)
        )
        val transactions = listOf(tx(day1, 10, 70), tx(day2, 19, 130))
        val stats = StatsCalculator.compute(logs, transactions, day2, zone, dayWindow = 7, weekWindow = 4, monthWindow = 2)

        assertEquals(105, stats.totalMinutes)
        assertEquals(3, stats.totalSessions)
        assertEquals(2, stats.activeDays)
        assertEquals(200L, stats.totalXp)
        assertEquals(60, stats.minutesToday)
        assertEquals(130, stats.xpToday)
        assertEquals(105, stats.minutesWeek)
        assertEquals(200, stats.xpWeek)
        assertEquals(200, stats.xpMonth)
        assertEquals(1, stats.sessionsToday)
        assertEquals(3, stats.sessionsWeek)
        assertEquals(2, stats.currentStreak)
        assertEquals(2, stats.bestStreak)
        assertEquals(105.0 / 3.0, stats.avgSessionMinutes, 0.01)
        assertEquals(52.5, stats.avgActiveDayMinutes, 0.01)
        assertEquals(1, stats.timerSessions)
        assertEquals(2, stats.manualSessions)
        assertEquals(7, stats.days.size)
        assertEquals(day2, stats.days.last().date)
        assertEquals(60, stats.days.last().minutes)
        assertEquals(130, stats.days.last().xp)
        assertEquals(4, stats.weeks.size)
        assertEquals(2, stats.months.size)
        assertEquals(LocalDate.of(2026, 12, 21), stats.weeks.last().weekStart)
        assertEquals(105, stats.weeks.last().minutes)
    }

    @Test
    fun `dias de descanso mantienen la racha sin contar como dia activo`() {
        val day1 = LocalDate.of(2026, 12, 24)
        val day2 = LocalDate.of(2026, 12, 25)
        val day3 = LocalDate.of(2026, 12, 26)
        val logs = listOf(
            log(day1, 10, 20, "Lectura", "leer", "Leer", 30),
            log(day3, 10, 25, "Lectura", "leer", "Leer", 35)
        )
        val stats = StatsCalculator.compute(
            logs = logs, transactions = emptyList(), today = day3, zone = zone,
            dayWindow = 7, weekWindow = 2, monthWindow = 2, restDays = setOf(day2)
        )
        assertEquals(2, stats.activeDays)
        assertEquals(3, stats.currentStreak)
        assertEquals(3, stats.bestStreak)
        assertEquals(45, stats.totalMinutes)
    }

    @Test
    fun `agrupa por categoria, actividad, dia de semana y franja horaria`() {
        val day1 = LocalDate.of(2026, 12, 25) // viernes
        val day2 = LocalDate.of(2026, 12, 26) // sábado
        val logs = listOf(
            log(day1, 10, 30, "Actividad física", "bicicleta", "Bicicleta", 70),
            log(day1, 11, 15, "Lectura", "leer", "Leer", 25),
            log(day2, 19, 60, "Actividad física", "bicicleta", "Bicicleta", 80)
        )
        val stats = StatsCalculator.compute(logs, emptyList(), day2, zone)

        val bike = stats.activities.first { it.activityId == "bicicleta" }
        assertEquals(90, bike.minutes)
        assertEquals(2, bike.sessions)
        assertEquals(150, bike.xp)
        val fisica = stats.categories.first { it.category == "Actividad física" }
        assertEquals(90, fisica.minutes)
        assertEquals(2, fisica.sessions)
        assertEquals(150, fisica.xp)
        assertEquals(45, stats.weekdays.first { it.day == DayOfWeek.FRIDAY }.minutes)
        assertEquals(60, stats.weekdays.first { it.day == DayOfWeek.SATURDAY }.minutes)
        assertEquals(45, stats.timeSlots.first { it.label == "06–11 h" }.minutes)
        assertEquals(60, stats.timeSlots.first { it.label == "18–23 h" }.minutes)
        assertEquals(DayOfWeek.SATURDAY, stats.bestWeekday?.day)
        assertEquals(60, stats.bestMinutesDay?.minutes)
        assertEquals(day2, stats.bestMinutesDay?.date)
        assertTrue(stats.bestXpDay != null)
    }
}
