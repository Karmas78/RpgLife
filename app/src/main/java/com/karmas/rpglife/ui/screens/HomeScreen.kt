package com.karmas.rpglife.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karmas.rpglife.R
import com.karmas.rpglife.data.CharacterClass
import com.karmas.rpglife.data.GameOutcome
import com.karmas.rpglife.domain.ExperienceManager
import com.karmas.rpglife.domain.JobSystem
import com.karmas.rpglife.domain.QuestLogic
import com.karmas.rpglife.domain.SkillManager
import com.karmas.rpglife.domain.StatsCalculator
import com.karmas.rpglife.settings.IfThenPlan
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.ShareCard
import com.karmas.rpglife.ui.components.HeroSprite
import com.karmas.rpglife.ui.components.OutcomeDialog
import com.karmas.rpglife.ui.components.PixelSprite
import com.karmas.rpglife.ui.components.RetroButton
import com.karmas.rpglife.ui.components.RetroOutlinedButton
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.SectionTitle
import com.karmas.rpglife.ui.components.StatRow
import com.karmas.rpglife.ui.components.Tag
import com.karmas.rpglife.ui.components.XpBar
import com.karmas.rpglife.ui.components.categoryIcon
import com.karmas.rpglife.ui.components.evolutionTier
import com.karmas.rpglife.ui.components.evolutionTierColor
import com.karmas.rpglife.ui.components.evolutionTierName
import com.karmas.rpglife.ui.components.formatDateTime
import com.karmas.rpglife.ui.components.formatMinutes
import com.karmas.rpglife.ui.components.villageLevelFor
import com.karmas.rpglife.ui.components.villageNextThreshold
import com.karmas.rpglife.ui.components.villageSprite
import com.karmas.rpglife.ui.components.villageThresholds
import com.karmas.rpglife.ui.theme.PressStartFamily
import com.karmas.rpglife.ui.theme.RpgColors
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

@Composable
fun HomeScreen(
    vm: GameViewModel,
    onOpenActivities: () -> Unit,
    onOpenQuests: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenCharacter: () -> Unit,
    onOpenLibrary: () -> Unit,
    onContinueTimer: (String) -> Unit
) {
    val character by vm.character.collectAsStateWithLifecycle()
    val skills by vm.skills.collectAsStateWithLifecycle()
    val logs by vm.logs.collectAsStateWithLifecycle()
    val quests by vm.quests.collectAsStateWithLifecycle()
    val questProgress by vm.questProgress.collectAsStateWithLifecycle()
    val inventory by vm.inventory.collectAsStateWithLifecycle()
    val activities by vm.activities.collectAsStateWithLifecycle()
    val timer by vm.timer.collectAsStateWithLifecycle()
    val transactions by vm.transactions.collectAsStateWithLifecycle()
    val restDays by vm.restDays.collectAsStateWithLifecycle()
    val ifThenPlans by vm.ifThenPlans.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var outcome by remember { mutableStateOf<GameOutcome?>(null) }
    var shareMessage by remember { mutableStateOf<String?>(null) }

    val c = character ?: return
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val stats = remember(logs, transactions, today, restDays) {
        StatsCalculator.compute(logs, transactions, today, zone, restDays = restDays)
    }
    val now = System.currentTimeMillis()
    val dailyQuests = quests.filter { it.type == "DAILY" && it.active }
    val progressById = questProgress.associateBy { it.id }
    val titleName = inventory.firstOrNull { it.id == c.equippedTitle }?.name
    val needed = ExperienceManager.xpForLevel(c.level)
    val activeTimer = timer
    val activeTimerActivity = activeTimer?.let { t -> activities.firstOrNull { it.id == t.activityId } }
    val yesterdayLogs = logs.filter {
        Instant.ofEpochMilli(it.loggedAt).atZone(zone).toLocalDate() == today.minusDays(1)
    }
    val lastYesterday = yesterdayLogs.firstOrNull()
    val currentHour = LocalTime.now().hour
    val activePlans = ifThenPlans.filter { currentHour in it.startHour..it.endHour }
    val nextPlan = activePlans.firstOrNull()
    val primaryQuest = dailyQuests.mapNotNull { q ->
        val p = progressById[QuestLogic.progressId(q.id, QuestLogic.dailyKey(now))]
        if (p?.status != "COMPLETED") Triple(q, p, QuestLogic.targetValue(q)) else null
    }.sortedByDescending { (_, p, target) -> (p?.progress ?: 0).toFloat() / target.coerceAtLeast(1) }.firstOrNull()

    val tier = evolutionTier(c.level)
    val job = JobSystem.jobFor(c.characterClass, c.level, c.rebirths)
    val nextJob = JobSystem.nextJob(c.characterClass, c.level, c.rebirths)
    val nextTierLevel = when (tier) {
        0 -> 10
        1 -> 25
        2 -> 50
        3 -> 75
        else -> null
    }

    // Próximo paso sugerido
    val nextTitle: String
    val nextDesc: String
    val nextCta: String
    val nextAction: () -> Unit
    when {
        activeTimer != null -> {
            nextTitle = "Temporizador en curso"
            nextDesc = "Sigue con ${activeTimerActivity?.name ?: "tu actividad"} o vuelve cuando termines. Puedes cerrar la app."
            nextCta = "Continuar temporizador"
            nextAction = { onContinueTimer(activeTimer.activityId) }
        }
        c.level >= JobSystem.MAX_LEVEL -> {
            val rebornJob = JobSystem.jobFor(c.characterClass, 1, c.rebirths + 1)
            nextTitle = "Has llegado al nivel 99"
            nextDesc = "Renace para comenzar una nueva vida como ${rebornJob.name}. Conservas tu XP total, habilidades, inventario, logros y misiones."
            nextCta = "Ir a Renacer"
            nextAction = onOpenCharacter
        }
        primaryQuest != null -> {
            val (q, p, target) = primaryQuest
            val progress = p?.progress ?: 0
            val remaining = (target - progress).coerceAtLeast(1)
            nextTitle = "Tu próximo paso"
            nextDesc = if (q.targetMinutes > 0) {
                "Misión «${q.name}»: te faltan $remaining min. Un poco cuenta."
            } else {
                "Misión «${q.name}»: faltan $remaining ${if (remaining == 1) "sesión" else "sesiones"}."
            }
            nextCta = "Elegir actividad"
            nextAction = onOpenActivities
        }
        nextPlan != null -> {
            nextTitle = "Plan activo"
            nextDesc = "Cuando ${nextPlan.cue} → ${nextPlan.activityName} · ${nextPlan.minutes} min"
            nextCta = "Registrar ${nextPlan.minutes} min"
            nextAction = {
                vm.logActivity(nextPlan.activityId, nextPlan.minutes, 1, "Plan si-entonces: ${nextPlan.cue}", "PLAN") { outcome = it }
            }
        }
        lastYesterday != null -> {
            val minutes = lastYesterday.durationMinutes.coerceAtLeast(1)
            nextTitle = "¿Repetir lo de ayer?"
            nextDesc = "${lastYesterday.activityName} · ${formatMinutes(minutes)}. Un pequeño paso mantiene el ritmo."
            nextCta = "Repetir"
            nextAction = {
                vm.logActivity(
                    lastYesterday.activityId, minutes, lastYesterday.quantity,
                    "", "REPEAT"
                ) { outcome = it }
            }
        }
        else -> {
            nextTitle = "Empieza con algo mínimo"
            nextDesc = "1 minuto también cuenta. Elige una actividad y registra lo que hagas hoy."
            nextCta = "Elegir actividad"
            nextAction = onOpenActivities
        }
    }

    val villageLevel = villageLevelFor(c.totalXp)
    val villageNext = villageNextThreshold(c.totalXp)
    val thresholds = villageThresholds()
    val currentThreshold = thresholds.getOrElse(villageLevel - 1) { 0L }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .border(2.dp, evolutionTierColor(tier))
        ) {
            Image(
                painter = painterResource(R.drawable.bg_scene),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(RpgColors.Background.copy(alpha = 0.25f), RpgColors.Background.copy(alpha = 0.92f))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                HeroSprite(
                    characterClass = c.characterClass,
                    level = c.level,
                    rebirths = c.rebirths,
                    modifier = Modifier.size(116.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                    Text(c.name, style = MaterialTheme.typography.titleLarge, color = RpgColors.Text)
                    Text(
                        job.name + (titleName?.let { " · $it" } ?: ""),
                        style = MaterialTheme.typography.bodyMedium,
                        color = RpgColors.Gold
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Tag("NIVEL ${c.level}")
                        if (c.rebirths > 0) Tag("RENACIDO ${c.rebirths}", RpgColors.Orange)
                        Tag(evolutionTierName(tier).uppercase(), evolutionTierColor(tier))
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Próximo paso
        RetroPanel(modifier = Modifier.fillMaxWidth(), borderColor = RpgColors.Gold) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(nextTitle.uppercase(), style = MaterialTheme.typography.titleSmall, color = RpgColors.Gold)
                Text(nextDesc, style = MaterialTheme.typography.bodyMedium, color = RpgColors.Text)
                RetroButton(nextCta, onClick = nextAction, modifier = Modifier.fillMaxWidth())
                if (lastYesterday != null && activeTimer == null && nextPlan == null && primaryQuest == null && c.level < JobSystem.MAX_LEVEL) {
                    // ya es la acción principal
                } else if (lastYesterday != null) {
                    RetroOutlinedButton(
                        "Repetir lo de ayer: ${lastYesterday.activityName}",
                        onClick = {
                            vm.logActivity(
                                lastYesterday.activityId,
                                lastYesterday.durationMinutes.coerceAtLeast(1),
                                lastYesterday.quantity, "", "REPEAT"
                            ) { outcome = it }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        color = RpgColors.Cyan
                    )
                }
            }
        }

        // Progreso
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Nivel ${c.level}", style = MaterialTheme.typography.titleMedium, color = RpgColors.Gold)
                    Text("XP total: ${c.totalXp}", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(6.dp))
                if (c.level >= ExperienceManager.MAX_LEVEL) {
                    XpBar(current = 1, max = 1, color = RpgColors.Gold, showLabel = false)
                    Text("Nivel máximo alcanzado. Cada XP sigue sumando a tu historia.", style = MaterialTheme.typography.bodySmall)
                } else {
                    XpBar(current = c.xp, max = needed, color = RpgColors.Green, showLabel = true, height = 14.dp)
                    if (nextTierLevel != null) {
                        val nextTier = evolutionTier(nextTierLevel)
                        Text(
                            "Próxima evolución: ${evolutionTierName(nextTier)} al nivel $nextTierLevel",
                            style = MaterialTheme.typography.labelSmall,
                            color = evolutionTierColor(nextTier),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Text(
                        when {
                            nextJob != null -> "Próximo cambio de profesión: ${nextJob.name} al nivel ${job.nextLevel}"
                            c.level >= JobSystem.MAX_LEVEL -> "Nivel 99 alcanzado: puedes renacer en tu ficha de Personaje."
                            else -> "Profesión máxima del ciclo: renace al nivel 99 para continuar."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = RpgColors.Purple,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        // Aldea
        SectionTitle("Tu aldea")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                PixelSprite(
                    resId = villageSprite(villageLevel),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                    contentDescription = "Aldea nivel $villageLevel"
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Aldea nivel $villageLevel / 10", style = MaterialTheme.typography.bodyMedium, color = RpgColors.Gold)
                    Text(
                        if (villageNext != null) "Próxima mejora: ${villageNext} XP" else "Aldea completa",
                        style = MaterialTheme.typography.labelSmall,
                        color = RpgColors.Muted
                    )
                }
                if (villageNext != null) {
                    XpBar(
                        current = (c.totalXp - currentThreshold).toInt().coerceAtLeast(0),
                        max = (villageNext - currentThreshold).toInt().coerceAtLeast(1),
                        color = RpgColors.Purple,
                        height = 8.dp
                    )
                }
                Text(
                    "La aldea crece con tu experiencia total y nunca se pierde por descansar.",
                    style = MaterialTheme.typography.labelSmall,
                    color = RpgColors.Muted,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Resumen semanal
        SectionTitle("Resumen de la semana")
        val thisWeek = stats.weeks.last()
        val bestDayThisWeek = stats.days.takeLast(7).maxByOrNull { it.minutes }
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    WeekStatBox("Minutos", formatMinutes(thisWeek.minutes), RpgColors.Cyan, Modifier.weight(1f))
                    WeekStatBox("Sesiones", thisWeek.sessions.toString(), RpgColors.Gold, Modifier.weight(1f))
                    WeekStatBox("XP", thisWeek.xp.toString(), RpgColors.Green, Modifier.weight(1f))
                }
                Spacer(Modifier.height(4.dp))
                StatRow("Racha flexible", "${stats.currentStreak} días")
                StatRow("Mejor día de la semana", bestDayThisWeek?.let { "${it.minutes} min" } ?: "—")
                StatRow("Mejor racha histórica", "${stats.bestStreak} días")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RetroButton(
                        "Compartir resumen",
                        onClick = {
                            ShareCard.shareWeekly(context, c, stats)
                                .onFailure { shareMessage = "No se pudo compartir: ${it.message}" }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    RetroOutlinedButton("Ver estadísticas", onClick = onOpenStats, modifier = Modifier.weight(1f), color = RpgColors.Cyan)
                }
                if (shareMessage != null) {
                    Text(shareMessage!!, style = MaterialTheme.typography.labelSmall, color = RpgColors.Orange)
                }
                Spacer(Modifier.height(4.dp))
                val restToday = today in restDays
                RetroOutlinedButton(
                    text = if (restToday) "Quitar hoy de descanso" else "Marcar hoy como descanso",
                    onClick = { vm.toggleRestDay(today) },
                    modifier = Modifier.fillMaxWidth(),
                    color = if (restToday) RpgColors.Orange else RpgColors.Green
                )
                Text(
                    "Los días de descanso mantienen la racha sin contar como día activo. Sin castigos.",
                    style = MaterialTheme.typography.labelSmall,
                    color = RpgColors.Muted
                )
            }
        }

        // Planes si-entonces
        SectionTitle("Planificación")
        IfThenPlanCard(
            vm = vm,
            plans = ifThenPlans,
            activities = activities,
            onLogged = { outcome = it }
        )

        // Habilidades
        SectionTitle("Habilidades")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            skills.forEach { skill ->
                Column(
                    modifier = Modifier
                        .width(118.dp)
                        .background(RpgColors.Panel)
                        .border(1.dp, RpgColors.GoldDim)
                        .padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PixelSprite(
                            resId = skill.iconRes(),
                            modifier = Modifier.size(26.dp),
                            contentDescription = skill.name
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(skill.name, style = MaterialTheme.typography.titleSmall, color = RpgColors.Text, maxLines = 1)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Nv ${skill.level}", style = MaterialTheme.typography.bodyMedium, color = RpgColors.Gold)
                    XpBar(
                        current = skill.xp,
                        max = SkillManager.xpForLevel(skill.level),
                        height = 7.dp,
                        color = RpgColors.Cyan
                    )
                }
            }
        }

        // Misiones de hoy
        SectionTitle("Misiones de hoy")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (dailyQuests.isEmpty()) {
                    Text("No hay misiones diarias activas.", style = MaterialTheme.typography.bodySmall)
                }
                dailyQuests.forEach { q ->
                    val p = progressById[QuestLogic.progressId(q.id, QuestLogic.dailyKey(now))]
                    val target = QuestLogic.targetValue(q)
                    val done = p?.status == "COMPLETED"
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(q.name, style = MaterialTheme.typography.bodyLarge, color = if (done) RpgColors.Green else RpgColors.Text)
                            Text(
                                if (done) "Completada" else "${p?.progress ?: 0}/$target " + (if (q.targetMinutes > 0) "min" else ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (done) RpgColors.Green else RpgColors.Muted
                            )
                        }
                        XpBar(
                            current = p?.progress ?: 0,
                            max = target,
                            height = 8.dp,
                            color = if (done) RpgColors.Gold else RpgColors.Green
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RetroOutlinedButton("Ver misiones", onClick = onOpenQuests, modifier = Modifier.weight(1f))
                }
            }
        }

        // Últimas actividades
        SectionTitle("Últimas actividades")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (logs.isEmpty()) {
                    Text(
                        "Aún no registras actividades. Empieza con una pequeña: leer 10 minutos, caminar o cocinar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RpgColors.Muted
                    )
                }
                logs.take(4).forEach { log ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PixelSprite(
                            resId = categoryIcon(log.category),
                            modifier = Modifier.size(26.dp),
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.activityName, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(formatDateTime(log.loggedAt), style = MaterialTheme.typography.labelSmall)
                        }
                        Text(
                            if (log.xpAwarded > 0) "+${log.xpAwarded} XP" else "0 XP",
                            fontFamily = PressStartFamily,
                            fontSize = 9.sp,
                            color = if (log.xpAwarded > 0) RpgColors.Green else RpgColors.Muted
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        RetroPanel(modifier = Modifier.fillMaxWidth(), borderColor = RpgColors.Cyan) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Biblioteca", style = MaterialTheme.typography.titleSmall, color = RpgColors.Cyan)
                Text(
                    "¿Terminaste un libro, audiolibro, juego o curso? Márcalo como terminado para recibir su XP y avanzar las misiones especiales.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RpgColors.Text
                )
                RetroOutlinedButton(
                    "Abrir Biblioteca",
                    onClick = onOpenLibrary,
                    modifier = Modifier.fillMaxWidth(),
                    color = RpgColors.Cyan
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RetroButton("Registrar actividad", onClick = onOpenActivities, modifier = Modifier.weight(1f))
            RetroOutlinedButton("Misiones", onClick = onOpenQuests, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
    }

    OutcomeDialog(
        outcome = outcome,
        onDismiss = { outcome = null },
        onUndo = outcome?.logId?.takeIf { it > 0 }?.let { id ->
            { vm.deleteLog(id) { outcome = it } }
        }
    )
}

@Composable
private fun WeekStatBox(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(RpgColors.Panel2)
            .border(1.dp, RpgColors.Panel3)
            .padding(8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = RpgColors.Muted)
        Text(value, style = MaterialTheme.typography.titleSmall, color = color)
    }
}

private fun com.karmas.rpglife.data.SkillProgressView.iconRes(): Int = skillIconRes(id)
