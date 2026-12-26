package com.karmas.rpglife.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karmas.rpglife.domain.DayStat
import com.karmas.rpglife.domain.ExperienceManager
import com.karmas.rpglife.domain.JobSystem
import com.karmas.rpglife.domain.StatsCalculator
import com.karmas.rpglife.domain.StatsSnapshot
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.SectionTitle
import com.karmas.rpglife.ui.components.StatRow
import com.karmas.rpglife.ui.components.formatMinutes
import com.karmas.rpglife.ui.theme.PressStartFamily
import com.karmas.rpglife.ui.theme.RpgColors
import com.karmas.rpglife.ui.theme.VT323Family
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import kotlin.math.ceil

@Composable
fun StatsScreen(vm: GameViewModel) {
    val logs by vm.logs.collectAsStateWithLifecycle()
    val transactions by vm.transactions.collectAsStateWithLifecycle()
    val levelHistory by vm.levelHistory.collectAsStateWithLifecycle()
    val questProgress by vm.questProgress.collectAsStateWithLifecycle()
    val quests by vm.quests.collectAsStateWithLifecycle()
    val achievements by vm.achievements.collectAsStateWithLifecycle()
    val skills by vm.skills.collectAsStateWithLifecycle()
    val books by vm.books.collectAsStateWithLifecycle()
    val audiobooks by vm.audiobooks.collectAsStateWithLifecycle()
    val games by vm.games.collectAsStateWithLifecycle()
    val courses by vm.courses.collectAsStateWithLifecycle()
    val activities by vm.activities.collectAsStateWithLifecycle()
    val character by vm.character.collectAsStateWithLifecycle()
    val restDays by vm.restDays.collectAsStateWithLifecycle()

    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val stats: StatsSnapshot = remember(logs, transactions, today, restDays) {
        StatsCalculator.compute(logs, transactions, today, zone, restDays = restDays)
    }

    val questTypeById = quests.associate { it.id to it.type }
    val completedQuests = questProgress.filter { it.status == "COMPLETED" }
    val completedByType = completedQuests.groupingBy { questTypeById[it.questId] ?: "OTRA" }.eachCount()
    val booksCompleted = books.count { it.status == "COMPLETED" }
    val booksReading = books.count { it.status != "COMPLETED" }
    val pagesReadTotal = books.sumOf { it.pagesRead }
    val audiobooksCompleted = audiobooks.count { it.status == "COMPLETED" }
    val listenedMinutesTotal = audiobooks.sumOf { it.listenedMinutes }
    val gamesCompleted = games.count { it.status == "COMPLETED" }
    val gamesPlaying = games.count { it.status != "COMPLETED" }
    val coursesCompleted = courses.count { it.status == "COMPLETED" }
    val coursesAvgProgress = if (courses.isNotEmpty()) courses.sumOf { it.progress } / courses.size else 0
    val achievementsUnlocked = achievements.count { it.unlocked }

    val activityModality = activities.associate { it.id to it.modality }
    val pagesLogged = logs.filter { activityModality[it.activityId] == "PAGES" }.sumOf { it.quantity }
    val chaptersLogged = logs.filter { activityModality[it.activityId] == "CHAPTERS" }.sumOf { it.quantity }

    val c = character
    val job = c?.let { JobSystem.jobFor(it.characterClass, it.level, it.rebirths) }
    val xpForNext = c?.let { ExperienceManager.xpForLevel(it.level) } ?: 0
    val xpRemaining = if (c != null && c.level < ExperienceManager.MAX_LEVEL) (xpForNext - c.xp).coerceAtLeast(0) else 0
    val xpLast7 = stats.days.takeLast(7).sumOf { it.xp }
    val avgXpLast7 = xpLast7 / 7.0
    val daysToNext = if (c != null && c.level < ExperienceManager.MAX_LEVEL && avgXpLast7 > 0.0 && xpRemaining > 0) {
        ceil(xpRemaining / avgXpLast7).toInt().coerceAtLeast(1)
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Text("Estadísticas", style = MaterialTheme.typography.titleLarge, color = RpgColors.Gold)
        Text(
            "Minutos, sesiones y experiencia de toda tu aventura, con detalle por día, semana, mes, categoría, actividad y horario.",
            style = MaterialTheme.typography.bodySmall,
            color = RpgColors.Muted
        )
        Spacer(Modifier.height(10.dp))

        // ---------- Resumen general ----------
        SectionTitle("Resumen general")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard("XP total", stats.totalXp.toString(), RpgColors.Green, Modifier.weight(1f))
            StatCard("Minutos totales", formatMinutes(stats.totalMinutes), RpgColors.Cyan, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard("Sesiones", stats.totalSessions.toString(), RpgColors.Gold, Modifier.weight(1f))
            StatCard("Días activos", stats.activeDays.toString(), RpgColors.Gold, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard("Racha actual", "${stats.currentStreak} días", RpgColors.Green, Modifier.weight(1f))
            StatCard("Mejor racha", "${stats.bestStreak} días", RpgColors.Orange, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard("Promedio por sesión", formatMinutes(stats.avgSessionMinutes.toInt()), RpgColors.Cyan, Modifier.weight(1f))
            StatCard("Promedio por día activo", formatMinutes(stats.avgActiveDayMinutes.toInt()), RpgColors.Cyan, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard("Actividades manuales", stats.manualSessions.toString(), RpgColors.Gold, Modifier.weight(1f))
            StatCard("Con temporizador", stats.timerSessions.toString(), RpgColors.Gold, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                StatRow("Mejor día en minutos", stats.bestMinutesDay?.let { "${formatDate(it.date)} · ${formatMinutes(it.minutes)}" } ?: "—")
                StatRow("Mejor día en XP", stats.bestXpDay?.let { "${formatDate(it.date)} · ${it.xp} XP" } ?: "—")
                StatRow("Mejor semana en minutos", stats.bestWeek?.let { "Semana del ${formatDate(it.weekStart)} · ${formatMinutes(it.minutes)}" } ?: "—")
                StatRow("Mejor día de la semana", stats.bestWeekday?.let { "${dayName(it.day)} · ${formatMinutes(it.minutes)}" } ?: "—")
                StatRow("Promedio XP por día activo", "${stats.avgActiveDayXp.toInt()} XP")
                StatRow("Días de descanso marcados", restDays.size.toString())
            }
        }

        // ---------- Periodos ----------
        SectionTitle("Hoy, semana, mes y año")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                TableHeader("Periodo", "XP", "Minutos", "Sesiones")
                PeriodRow("Hoy", stats.xpToday, stats.minutesToday, stats.sessionsToday)
                PeriodRow("Semana (lun–hoy)", stats.xpWeek, stats.minutesWeek, stats.sessionsWeek)
                PeriodRow("Mes", stats.xpMonth, stats.minutesMonth, stats.sessionsMonth)
                PeriodRow("Año", stats.xpYear, stats.minutesYear, logs.count {
                    val d = java.time.Instant.ofEpochMilli(it.loggedAt).atZone(zone).toLocalDate()
                    d.year == today.year && !d.isAfter(today)
                })
            }
        }

        // ---------- Calendario ----------
        SectionTitle("Calendario de minutos (últimos 28 días)")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val byDate = stats.days.associateBy { it.date }
                for (row in 0 until 4) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        for (col in 0 until 7) {
                            val day = today.minusDays((27 - (row * 7 + col)).toLong())
                            val minutes = byDate[day]?.minutes ?: 0
                            val intensity = when {
                                minutes <= 0 -> 0f
                                minutes < 30 -> 0.25f
                                minutes < 60 -> 0.45f
                                minutes < 120 -> 0.7f
                                else -> 1f
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(1.dp)
                                    .height(30.dp)
                                    .background(
                                        if (intensity == 0f) RpgColors.Panel2
                                        else RpgColors.Cyan.copy(alpha = intensity)
                                    )
                                    .border(1.dp, RpgColors.Panel3),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(day.dayOfMonth.toString(), style = MaterialTheme.typography.labelSmall, color = RpgColors.Text)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Intensidad según minutos registrados: 0 · <30 · <60 · <120 · 120+ min",
                    style = MaterialTheme.typography.labelSmall,
                    color = RpgColors.Muted
                )
            }
        }

        // ---------- Día ----------
        SectionTitle("Minutos por día (últimos 30 días)")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                VerticalBars(stats.days.map { it.date.dayOfMonth.toString() to it.minutes }, RpgColors.Cyan)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Total del periodo: ${formatMinutes(stats.days.sumOf { it.minutes })} · promedio diario: ${formatMinutes(stats.days.sumOf { it.minutes } / stats.days.size.coerceAtLeast(1))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = RpgColors.Muted
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text("Detalle diario (últimos 14 días)", style = MaterialTheme.typography.titleSmall, color = RpgColors.Gold)
                Spacer(Modifier.height(6.dp))
                TableHeader("Fecha", "Minutos", "Ses.", "XP")
                stats.days.takeLast(14).reversed().forEach { day ->
                    DetailRow(formatDayShort(day.date), day.minutes, day.sessions, day.xp)
                }
            }
        }

        // ---------- Semana ----------
        SectionTitle("Minutos por semana (últimas 12 semanas)")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                VerticalBars(
                    stats.weeks.map { "${it.weekStart.dayOfMonth}/${it.weekStart.monthValue}" to it.minutes },
                    RpgColors.Green
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Promedio semanal: ${formatMinutes(stats.weeks.sumOf { it.minutes } / stats.weeks.size.coerceAtLeast(1))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = RpgColors.Muted
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text("Detalle semanal (últimas 8 semanas)", style = MaterialTheme.typography.titleSmall, color = RpgColors.Gold)
                Spacer(Modifier.height(6.dp))
                TableHeader("Semana", "Minutos", "Ses.", "XP")
                stats.weeks.takeLast(8).reversed().forEach { week ->
                    val end = week.weekStart.plusDays(6)
                    DetailRow("${formatDayShort(week.weekStart)}–${formatDayShort(end)}", week.minutes, week.sessions, week.xp)
                }
            }
        }

        // ---------- Mes ----------
        SectionTitle("Minutos y XP por mes (últimos 6 meses)")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                TableHeader("Mes", "Minutos", "Ses.", "XP")
                stats.months.reversed().forEach { month ->
                    val label = "${MONTH_NAMES[month.month.monthValue - 1]} ${month.month.year}"
                    DetailRow(label, month.minutes, month.sessions, month.xp)
                }
                Spacer(Modifier.height(4.dp))
                val maxMonth = stats.months.maxOfOrNull { it.minutes }?.coerceAtLeast(1) ?: 1
                stats.months.forEach { month ->
                    HorizontalBarRow(
                        label = "${MONTH_NAMES[month.month.monthValue - 1]} ${month.month.year}",
                        detail = formatMinutes(month.minutes),
                        fraction = month.minutes.toFloat() / maxMonth,
                        color = RpgColors.Purple
                    )
                }
            }
        }

        // ---------- Categorías ----------
        SectionTitle("Minutos por categoría")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (stats.categories.isEmpty()) {
                    Text("Aún no hay actividades registradas.", style = MaterialTheme.typography.bodySmall)
                }
                val totalMinutes = stats.totalMinutes.coerceAtLeast(1)
                val maxCat = stats.categories.maxOfOrNull { it.minutes }?.coerceAtLeast(1) ?: 1
                stats.categories.forEach { cat ->
                    val pct = (cat.minutes * 100 / totalMinutes)
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(cat.category, style = MaterialTheme.typography.bodyMedium, color = RpgColors.Text)
                            Text(
                                "${formatMinutes(cat.minutes)} · ${cat.sessions} ses. · $pct%",
                                style = MaterialTheme.typography.labelSmall,
                                color = RpgColors.Gold
                            )
                        }
                        HorizontalBar(fraction = cat.minutes.toFloat() / maxCat, color = RpgColors.Cyan)
                        Text("${cat.xp} XP ganados", style = MaterialTheme.typography.labelSmall, color = RpgColors.Muted)
                    }
                }
            }
        }

        // ---------- Actividades ----------
        SectionTitle("Actividades más realizadas (por minutos)")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val top = stats.activities.take(10)
                if (top.isEmpty()) Text("Sin actividades.", style = MaterialTheme.typography.bodySmall)
                val maxActivity = top.maxOfOrNull { it.minutes }?.coerceAtLeast(1) ?: 1
                top.forEachIndexed { index, act ->
                    val avg = if (act.sessions > 0) act.minutes / act.sessions else 0
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${index + 1}. ${act.name}", style = MaterialTheme.typography.bodyMedium, color = RpgColors.Text, modifier = Modifier.weight(1f))
                            Text(
                                "${formatMinutes(act.minutes)} · ${act.sessions}× · prom. ${avg} min",
                                style = MaterialTheme.typography.labelSmall,
                                color = RpgColors.Gold
                            )
                        }
                        HorizontalBar(
                            fraction = if (act.minutes > 0) act.minutes.toFloat() / maxActivity else act.sessions.toFloat() / (stats.activities.maxOfOrNull { it.sessions }?.coerceAtLeast(1) ?: 1),
                            color = RpgColors.Green
                        )
                        Text("${act.xp} XP · ${act.sessions} sesiones", style = MaterialTheme.typography.labelSmall, color = RpgColors.Muted)
                    }
                }
            }
        }

        // ---------- Día de la semana ----------
        SectionTitle("Minutos por día de la semana")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val maxDay = stats.weekdays.maxOfOrNull { it.minutes }?.coerceAtLeast(1) ?: 1
                stats.weekdays.forEach { day ->
                    HorizontalBarRow(
                        label = dayName(day.day),
                        detail = "${formatMinutes(day.minutes)} · ${day.sessions} ses.",
                        fraction = day.minutes.toFloat() / maxDay,
                        color = if (day.day == stats.bestWeekday?.day) RpgColors.Gold else RpgColors.Cyan
                    )
                }
            }
        }

        // ---------- Franjas horarias ----------
        SectionTitle("Minutos por franja horaria")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val maxSlot = stats.timeSlots.maxOfOrNull { it.minutes }?.coerceAtLeast(1) ?: 1
                stats.timeSlots.forEach { slot ->
                    HorizontalBarRow(
                        label = slot.label,
                        detail = "${formatMinutes(slot.minutes)} · ${slot.sessions} ses.",
                        fraction = slot.minutes.toFloat() / maxSlot,
                        color = RpgColors.Purple
                    )
                }
            }
        }

        // ---------- Biblioteca y objetivos ----------
        SectionTitle("Biblioteca y objetivos")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                StatRow("Libros terminados", "$booksCompleted (en curso: $booksReading)")
                StatRow("Páginas leídas (biblioteca)", pagesReadTotal.toString())
                StatRow("Audiolibros terminados", audiobooksCompleted.toString())
                StatRow("Minutos de audiolibro escuchados", formatMinutes(listenedMinutesTotal))
                StatRow("Videojuegos completados", "$gamesCompleted (en curso: $gamesPlaying)")
                StatRow("Cursos/proyectos terminados", "$coursesCompleted (avance prom. $coursesAvgProgress%)")
                StatRow("Páginas registradas en actividades", pagesLogged.toString())
                StatRow("Capítulos registrados en actividades", chaptersLogged.toString())
                StatRow("Misiones completadas", completedQuests.size.toString())
                StatRow(
                    "Misiones por tipo",
                    "Diarias ${completedByType["DAILY"] ?: 0} · Semanales ${completedByType["WEEKLY"] ?: 0} · Especiales ${completedByType["SPECIAL"] ?: 0} · Jefe ${completedByType["BOSS"] ?: 0} · Propias ${completedByType["CUSTOM"] ?: 0}"
                )
                StatRow("Logros desbloqueados", "$achievementsUnlocked / ${achievements.size}")
                StatRow("Niveles alcanzados", levelHistory.size.toString())
            }
        }

        // ---------- Nivel ----------
        SectionTitle("Nivel y progreso")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                StatRow("Profesión actual", job?.name ?: "—")
                StatRow("Renacimientos", c?.rebirths?.toString() ?: "0")
                StatRow("Nivel actual", c?.level?.toString() ?: "—")
                StatRow("XP en el nivel actual", if (c != null) "${c.xp} / ${if (c.level >= ExperienceManager.MAX_LEVEL) "MAX" else xpForNext.toString()}" else "—")
                StatRow("XP total", c?.totalXp?.toString() ?: "—")
                StatRow("XP últimos 7 días", xpLast7.toString())
                StatRow("Promedio XP diario (7 días)", avgXpLast7.toInt().toString())
                StatRow("Días estimados al siguiente nivel", daysToNext?.let { "$it días" } ?: if (c?.level == ExperienceManager.MAX_LEVEL) "Nivel máximo" else "—")
                StatRow("Habilidades con mayor XP", skills.sortedByDescending { it.totalXp }.take(3).joinToString(" · ") { "${it.name} Nv${it.level}" })
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

private val MONTH_NAMES = listOf(
    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
    "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
)

private fun dayName(day: DayOfWeek): String = when (day) {
    DayOfWeek.MONDAY -> "Lunes"
    DayOfWeek.TUESDAY -> "Martes"
    DayOfWeek.WEDNESDAY -> "Miércoles"
    DayOfWeek.THURSDAY -> "Jueves"
    DayOfWeek.FRIDAY -> "Viernes"
    DayOfWeek.SATURDAY -> "Sábado"
    DayOfWeek.SUNDAY -> "Domingo"
}

private fun formatDayShort(date: LocalDate): String =
    "%02d/%02d".format(date.dayOfMonth, date.monthValue)

private fun formatDate(date: LocalDate): String =
    "%02d/%02d/%d".format(date.dayOfMonth, date.monthValue, date.year)

@Composable
private fun StatCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(RpgColors.Panel2)
            .border(1.dp, RpgColors.Panel3)
            .padding(10.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = RpgColors.Muted)
        Spacer(Modifier.height(3.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, color = accent)
    }
}

@Composable
private fun TableHeader(a: String, b: String, c: String, d: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        Text(a, style = MaterialTheme.typography.labelSmall, color = RpgColors.Gold, modifier = Modifier.weight(1.4f))
        Text(b, style = MaterialTheme.typography.labelSmall, color = RpgColors.Gold, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
        Text(c, style = MaterialTheme.typography.labelSmall, color = RpgColors.Gold, modifier = Modifier.weight(0.8f), textAlign = TextAlign.End)
        Text(d, style = MaterialTheme.typography.labelSmall, color = RpgColors.Gold, modifier = Modifier.weight(0.9f), textAlign = TextAlign.End)
    }
}

@Composable
private fun PeriodRow(label: String, xp: Int, minutes: Int, sessions: Int) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = RpgColors.Text, modifier = Modifier.weight(1.4f))
        Text(xp.toString(), style = MaterialTheme.typography.bodySmall, color = RpgColors.Green, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
        Text(formatMinutes(minutes), style = MaterialTheme.typography.bodySmall, color = RpgColors.Cyan, modifier = Modifier.weight(0.8f), textAlign = TextAlign.End)
        Text(sessions.toString(), style = MaterialTheme.typography.bodySmall, color = RpgColors.Text, modifier = Modifier.weight(0.9f), textAlign = TextAlign.End)
    }
}

@Composable
private fun DetailRow(label: String, minutes: Int, sessions: Int, xp: Int) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = RpgColors.Text, modifier = Modifier.weight(1.4f))
        Text(formatMinutes(minutes), style = MaterialTheme.typography.bodySmall, color = RpgColors.Cyan, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
        Text(sessions.toString(), style = MaterialTheme.typography.bodySmall, color = RpgColors.Text, modifier = Modifier.weight(0.8f), textAlign = TextAlign.End)
        Text(xp.toString(), style = MaterialTheme.typography.bodySmall, color = RpgColors.Green, modifier = Modifier.weight(0.9f), textAlign = TextAlign.End)
    }
}

@Composable
private fun VerticalBars(items: List<Pair<String, Int>>, color: Color) {
    val max = items.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        items.forEach { (label, value) ->
            val fraction = if (value <= 0) 0f else (value.toFloat() / max.toFloat()).coerceIn(0.05f, 1f)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (value > 0) value.toString() else "",
                    fontFamily = VT323Family,
                    fontSize = 15.sp,
                    color = RpgColors.Muted
                )
                Box(
                    modifier = Modifier.height(84.dp).width(20.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height((84 * fraction).dp)
                            .background(if (value > 0) color else RpgColors.Panel3)
                            .border(1.dp, RpgColors.GoldDim)
                    )
                }
                Text(label, fontFamily = VT323Family, fontSize = 14.sp, color = RpgColors.Text, maxLines = 1)
            }
        }
    }
}

@Composable
private fun HorizontalBarRow(label: String, detail: String, fraction: Float, color: Color) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = RpgColors.Text)
            Text(detail, style = MaterialTheme.typography.labelSmall, color = RpgColors.Gold)
        }
        HorizontalBar(fraction, color)
    }
}

@Composable
private fun HorizontalBar(fraction: Float, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .background(RpgColors.Panel3)
            .border(1.dp, RpgColors.Panel3)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(8.dp)
                .background(color)
        )
    }
}
