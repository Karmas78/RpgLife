package com.karmas.rpglife.domain

import com.karmas.rpglife.data.ActivityLogEntity
import com.karmas.rpglife.data.ExperienceTransactionEntity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

data class DayStat(
    val date: LocalDate,
    val xp: Int,
    val minutes: Int,
    val sessions: Int
)

data class WeekStat(
    val weekStart: LocalDate,
    val xp: Int,
    val minutes: Int,
    val sessions: Int
)

data class MonthStat(
    val month: YearMonth,
    val xp: Int,
    val minutes: Int,
    val sessions: Int
)

data class CategoryStat(
    val category: String,
    val minutes: Int,
    val sessions: Int,
    val xp: Int
)

data class ActivityStat(
    val activityId: String,
    val name: String,
    val minutes: Int,
    val sessions: Int,
    val xp: Int
)

data class WeekdayStat(
    val day: DayOfWeek,
    val minutes: Int,
    val sessions: Int
)

data class TimeSlotStat(
    val label: String,
    val minutes: Int,
    val sessions: Int
)

data class StatsSnapshot(
    val totalXp: Long,
    val totalMinutes: Int,
    val totalSessions: Int,
    val activeDays: Int,
    val xpToday: Int,
    val xpWeek: Int,
    val xpMonth: Int,
    val xpYear: Int,
    val minutesToday: Int,
    val minutesWeek: Int,
    val minutesMonth: Int,
    val minutesYear: Int,
    val sessionsToday: Int,
    val sessionsWeek: Int,
    val sessionsMonth: Int,
    val days: List<DayStat>,
    val weeks: List<WeekStat>,
    val months: List<MonthStat>,
    val categories: List<CategoryStat>,
    val activities: List<ActivityStat>,
    val weekdays: List<WeekdayStat>,
    val timeSlots: List<TimeSlotStat>,
    val currentStreak: Int,
    val bestStreak: Int,
    val avgSessionMinutes: Double,
    val avgActiveDayMinutes: Double,
    val avgActiveDayXp: Double,
    val bestMinutesDay: DayStat?,
    val bestXpDay: DayStat?,
    val bestWeek: WeekStat?,
    val bestWeekday: WeekdayStat?,
    val manualSessions: Int,
    val timerSessions: Int
)

/**
 * Cálculo puro de estadísticas exhaustivas: minutos, sesiones y XP por día,
 * semana, mes, categoría, actividad, día de la semana y franja horaria.
 */
object StatsCalculator {

    fun compute(
        logs: List<ActivityLogEntity>,
        transactions: List<ExperienceTransactionEntity>,
        today: LocalDate,
        zone: ZoneId,
        dayWindow: Int = 30,
        weekWindow: Int = 12,
        monthWindow: Int = 6,
        restDays: Set<LocalDate> = emptySet()
    ): StatsSnapshot {
        fun logDate(log: ActivityLogEntity): LocalDate =
            Instant.ofEpochMilli(log.loggedAt).atZone(zone).toLocalDate()

        fun txDate(tx: ExperienceTransactionEntity): LocalDate =
            Instant.ofEpochMilli(tx.timestamp).atZone(zone).toLocalDate()

        val logsByDay = logs.groupBy { logDate(it) }
        val txByDay = transactions.groupBy { txDate(it) }
        // Los movimientos de XP incluyen actividades, misiones y biblioteca.
        // Si el historial no tuviera movimientos (datos antiguos/importados) se usa la XP de los registros.
        val useTransactions = transactions.isNotEmpty()
        fun xpOn(date: LocalDate): Int =
            if (useTransactions) txByDay[date]?.sumOf { it.amount } ?: 0
            else logsByDay[date]?.sumOf { it.xpAwarded } ?: 0
        fun minutesOn(date: LocalDate): Int = logsByDay[date]?.sumOf { it.durationMinutes } ?: 0
        fun sessionsOn(date: LocalDate): Int = logsByDay[date]?.size ?: 0

        val weekStart = today.with(DayOfWeek.MONDAY)
        val monthStart = today.withDayOfMonth(1)
        val yearStart = today.withDayOfYear(1)
        val tomorrow = today.plusDays(1)
        val allDataDates = logsByDay.keys + txByDay.keys

        fun inRange(date: LocalDate, start: LocalDate, endExclusive: LocalDate): Boolean =
            !date.isBefore(start) && date.isBefore(endExclusive)

        fun xpInRange(start: LocalDate, endExclusive: LocalDate): Int =
            allDataDates.filter { inRange(it, start, endExclusive) }.sumOf { xpOn(it) }

        val xpToday = xpOn(today)
        val xpWeek = xpInRange(weekStart, tomorrow)
        val xpMonth = xpInRange(monthStart, tomorrow)
        val xpYear = xpInRange(yearStart, tomorrow)

        val minutesToday = minutesOn(today)
        val sessionsToday = sessionsOn(today)
        val minutesWeek = logsByDay.filterKeys { inRange(it, weekStart, tomorrow) }.values.sumOf { list -> list.sumOf { it.durationMinutes } }
        val sessionsWeek = logsByDay.filterKeys { inRange(it, weekStart, tomorrow) }.values.sumOf { it.size }
        val minutesMonth = logsByDay.filterKeys { inRange(it, monthStart, tomorrow) }.values.sumOf { list -> list.sumOf { it.durationMinutes } }
        val sessionsMonth = logsByDay.filterKeys { inRange(it, monthStart, tomorrow) }.values.sumOf { it.size }
        val minutesYear = logsByDay.filterKeys { inRange(it, yearStart, tomorrow) }.values.sumOf { list -> list.sumOf { it.durationMinutes } }

        val days = (dayWindow - 1 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            DayStat(date, xpOn(date), minutesOn(date), sessionsOn(date))
        }

        val weeks = (weekWindow - 1 downTo 0).map { offset ->
            val start = weekStart.minusWeeks(offset.toLong())
            var xp = 0
            var minutes = 0
            var sessions = 0
            for (i in 0 until 7) {
                val date = start.plusDays(i.toLong())
                xp += xpOn(date)
                minutes += minutesOn(date)
                sessions += sessionsOn(date)
            }
            WeekStat(start, xp, minutes, sessions)
        }

        val currentMonth = YearMonth.from(today)
        val months = (monthWindow - 1 downTo 0).map { offset ->
            val month = currentMonth.minusMonths(offset.toLong())
            var xp = 0
            var minutes = 0
            var sessions = 0
            for (day in 1..month.lengthOfMonth()) {
                val date = month.atDay(day)
                if (date.isAfter(today)) break
                xp += xpOn(date)
                minutes += minutesOn(date)
                sessions += sessionsOn(date)
            }
            MonthStat(month, xp, minutes, sessions)
        }

        val categories = logs.groupBy { it.category }
            .map { (category, list) ->
                CategoryStat(category, list.sumOf { it.durationMinutes }, list.size, list.sumOf { it.xpAwarded })
            }
            .sortedByDescending { it.minutes }

        val activities = logs.groupBy { it.activityId }
            .map { (id, list) ->
                ActivityStat(
                    activityId = id,
                    name = list.lastOrNull()?.activityName ?: id,
                    minutes = list.sumOf { it.durationMinutes },
                    sessions = list.size,
                    xp = list.sumOf { it.xpAwarded }
                )
            }
            .sortedWith(compareByDescending<ActivityStat> { it.minutes }.thenByDescending { it.sessions })

        val weekdays = DayOfWeek.values().map { day ->
            val list = logs.filter { logDate(it).dayOfWeek == day }
            WeekdayStat(day, list.sumOf { it.durationMinutes }, list.size)
        }

        val slotMinutes = IntArray(4)
        val slotSessions = IntArray(4)
        for (log in logs) {
            val hour = Instant.ofEpochMilli(log.loggedAt).atZone(zone).hour
            val slot = (hour / 6).coerceIn(0, 3)
            slotMinutes[slot] += log.durationMinutes
            slotSessions[slot] += 1
        }
        val slotLabels = listOf("00–05 h", "06–11 h", "12–17 h", "18–23 h")
        val timeSlots = (0..3).map { TimeSlotStat(slotLabels[it], slotMinutes[it], slotSessions[it]) }

        val activityDates = logsByDay.keys
        // Racha flexible: los días de descanso mantienen la racha sin contar como día activo.
        val streakDates = activityDates + restDays
        val sortedDates = streakDates.sorted()
        var best = 0
        var run = 0
        var previous: LocalDate? = null
        for (date in sortedDates) {
            run = if (previous != null && date == previous.plusDays(1)) run + 1 else 1
            if (run > best) best = run
            previous = date
        }
        var currentStreak = 0
        var cursor = if (today in streakDates) today else today.minusDays(1)
        while (cursor in streakDates) {
            currentStreak += 1
            cursor = cursor.minusDays(1)
        }

        val bestMinutesDay = allDataDates
            .map { date -> DayStat(date, xpOn(date), minutesOn(date), sessionsOn(date)) }
            .maxByOrNull { it.minutes }
            ?.takeIf { it.minutes > 0 }
        val bestXpDay = allDataDates
            .map { date -> DayStat(date, xpOn(date), minutesOn(date), sessionsOn(date)) }
            .maxByOrNull { it.xp }
            ?.takeIf { it.xp > 0 }
        val bestWeek = weeks.maxByOrNull { it.minutes }?.takeIf { it.minutes > 0 }
        val bestWeekday = weekdays.maxByOrNull { it.minutes }?.takeIf { it.minutes > 0 }

        val totalXp = allDataDates.sumOf { xpOn(it).toLong() }
        val totalMinutes = logs.sumOf { it.durationMinutes }
        val totalSessions = logs.size
        val activeDays = activityDates.size

        return StatsSnapshot(
            totalXp = totalXp,
            totalMinutes = totalMinutes,
            totalSessions = totalSessions,
            activeDays = activeDays,
            xpToday = xpToday,
            xpWeek = xpWeek,
            xpMonth = xpMonth,
            xpYear = xpYear,
            minutesToday = minutesToday,
            minutesWeek = minutesWeek,
            minutesMonth = minutesMonth,
            minutesYear = minutesYear,
            sessionsToday = sessionsToday,
            sessionsWeek = sessionsWeek,
            sessionsMonth = sessionsMonth,
            days = days,
            weeks = weeks,
            months = months,
            categories = categories,
            activities = activities,
            weekdays = weekdays,
            timeSlots = timeSlots,
            currentStreak = currentStreak,
            bestStreak = best,
            avgSessionMinutes = if (totalSessions > 0) totalMinutes.toDouble() / totalSessions else 0.0,
            avgActiveDayMinutes = if (activeDays > 0) totalMinutes.toDouble() / activeDays else 0.0,
            avgActiveDayXp = if (activeDays > 0) totalXp.toDouble() / activeDays else 0.0,
            bestMinutesDay = bestMinutesDay,
            bestXpDay = bestXpDay,
            bestWeek = bestWeek,
            bestWeekday = bestWeekday,
            manualSessions = logs.count { it.source != "TIMER" },
            timerSessions = logs.count { it.source == "TIMER" }
        )
    }
}
