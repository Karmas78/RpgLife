package com.karmas.rpglife.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karmas.rpglife.data.Categories
import com.karmas.rpglife.data.QuestEntity
import com.karmas.rpglife.data.QuestProgressEntity
import com.karmas.rpglife.domain.QuestLogic
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.RetroButton
import com.karmas.rpglife.ui.components.RetroOutlinedButton
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.RetroTextField
import com.karmas.rpglife.ui.components.RpgDialog
import com.karmas.rpglife.ui.components.SectionTitle
import com.karmas.rpglife.ui.components.Tag
import com.karmas.rpglife.ui.components.XpBar
import com.karmas.rpglife.ui.components.parseNumber
import com.karmas.rpglife.ui.theme.RpgColors
import java.time.LocalDate
import java.time.ZoneId

private data class ChallengeTemplate(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val matchCategory: String?,
    val matchSkillId: String?,
    val targetSessions: Int,
    val rewardXp: Int
)

private val CHALLENGE_TEMPLATES = listOf(
    ChallengeTemplate("move7", "Reto: 7 días en movimiento", "Completa 7 sesiones de actividad física en 7 días.", Categories.FISICA, Categories.FISICA, null, 7, 150),
    ChallengeTemplate("read7", "Reto: 7 días de lectura", "Lee en 7 sesiones distintas durante la semana.", Categories.LECTURA, Categories.LECTURA, null, 7, 120),
    ChallengeTemplate("learn7", "Reto: 7 días de aprendizaje", "Suma 7 sesiones de estudio o práctica en 7 días.", Categories.APRENDIZAJE, Categories.APRENDIZAJE, null, 7, 160),
    ChallengeTemplate("focus7", "Reto: 7 días de concentración", "Completa 7 sesiones de actividades de concentración.", "Concentración", null, "concentracion", 7, 130)
)

@Composable
fun QuestsScreen(vm: GameViewModel) {
    val quests by vm.quests.collectAsStateWithLifecycle()
    val questProgress by vm.questProgress.collectAsStateWithLifecycle()
    var showCreate by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.refreshPeriodicQuests() }

    val now = System.currentTimeMillis()
    val progressById = questProgress.associateBy { it.id }
    val groups = listOf(
        "DAILY" to "Misiones diarias",
        "WEEKLY" to "Misiones semanales",
        "BOSS" to "Jefe semanal",
        "CHALLENGE" to "Retos de 7 días activos",
        "SPECIAL" to "Misiones especiales",
        "CUSTOM" to "Misiones personalizadas"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Misiones", style = MaterialTheme.typography.titleLarge, color = RpgColors.Gold)
            RetroButton("+ Nueva", onClick = { showCreate = true })
        }
        Spacer(Modifier.height(6.dp))

        // Retos de 7 días
        SectionTitle("Retos de 7 días (opcionales)")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Un reto dura 7 días y no tiene penalización si no se completa. Elige uno o varios.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RpgColors.Muted
                )
                val activeChallengeNames = quests.filter { it.type == "CHALLENGE" && it.active }.filter { q ->
                    val p = progressById[QuestLogic.progressId(q.id, "once")]
                    p?.status != "COMPLETED" && p?.status != "ARCHIVED"
                }.map { it.name }.toSet()
                CHALLENGE_TEMPLATES.forEach { template ->
                    val active = template.name in activeChallengeNames
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(template.name, style = MaterialTheme.typography.bodyMedium, color = RpgColors.Text)
                            Text(
                                "${template.description} · ${template.targetSessions} sesiones · ${template.rewardXp} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = RpgColors.Muted
                            )
                        }
                        RetroButton(
                            text = if (active) "Activo" else "Iniciar",
                            onClick = {
                                vm.startChallenge(
                                    template.id, template.name, template.description, template.category,
                                    template.matchCategory, template.matchSkillId,
                                    template.targetSessions, template.rewardXp
                                )
                            },
                            enabled = !active
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        groups.forEach { (type, title) ->
            val list = quests.filter { it.type == type && it.active }
            if (list.isNotEmpty()) {
                SectionTitle(title)
                list.forEach { q ->
                    val key = QuestLogic.periodKey(q, now)
                    val p = progressById[QuestLogic.progressId(q.id, key)]
                    QuestCard(
                        quest = q,
                        progress = p,
                        onDelete = if (type == "CUSTOM") ({ vm.deleteCustomQuest(q) }) else null
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "Las misiones diarias se renuevan con la fecha local y las semanales cada lunes. " +
                "Completarlas nunca resta experiencia ni elimina tu historial.",
            style = MaterialTheme.typography.bodySmall,
            color = RpgColors.Muted
        )
        Spacer(Modifier.height(20.dp))
    }

    if (showCreate) {
        CreateQuestDialog(
            onDismiss = { showCreate = false },
            onSave = { name, desc, category, condition, matchCategory, sessions, minutes, reward ->
                vm.createCustomQuest(name, desc, category, condition, matchCategory, sessions, minutes, reward)
                showCreate = false
            }
        )
    }
}

@Composable
private fun QuestCard(quest: QuestEntity, progress: QuestProgressEntity?, onDelete: (() -> Unit)?) {
    val target = QuestLogic.targetValue(quest)
    val done = progress?.status == "COMPLETED"
    val archived = progress?.status == "ARCHIVED"
    val current = progress?.progress ?: 0
    val now = System.currentTimeMillis()
    val daysLeft = if (quest.type == "CHALLENGE" && quest.endAt != null) {
        ((quest.endAt - now + 86400000L - 1) / 86400000L).coerceAtLeast(0L).toInt()
    } else null
    RetroPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = when {
            done -> RpgColors.Green
            archived -> RpgColors.Panel3
            quest.type == "BOSS" -> RpgColors.Red
            quest.type == "CHALLENGE" -> RpgColors.Cyan
            else -> RpgColors.GoldDim
        }
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    quest.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (done) RpgColors.Green else RpgColors.Text,
                    modifier = Modifier.weight(1f)
                )
                if (quest.type == "BOSS") Tag("JEFE", RpgColors.Red)
                if (quest.type == "CHALLENGE") Tag("RETO", RpgColors.Cyan)
                if (done) {
                    Spacer(Modifier.padding(horizontal = 2.dp))
                    Tag("COMPLETADA", RpgColors.Green)
                } else if (archived) {
                    Spacer(Modifier.padding(horizontal = 2.dp))
                    Tag("FINALIZADO", RpgColors.Muted)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(quest.description, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(6.dp))
            Text(
                "Recompensa: ${quest.rewardXp} XP" + (quest.rewardItemId?.let { " + objeto especial" } ?: ""),
                style = MaterialTheme.typography.labelMedium,
                color = RpgColors.Gold
            )
            Spacer(Modifier.height(4.dp))
            XpBar(
                current = current,
                max = target,
                height = 10.dp,
                color = if (done) RpgColors.Gold else RpgColors.Cyan,
                showLabel = true
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val unit = if (quest.targetMinutes > 0) "minutos" else "sesiones"
                Text(
                    when {
                        done -> "Completada el ${progress?.completedAt?.let { com.karmas.rpglife.ui.components.formatDate(it) } ?: ""}"
                        archived -> "Finalizó sin completarse (sin penalización)"
                        daysLeft != null -> "En progreso · $current/$target $unit · quedan $daysLeft días"
                        current > 0 -> "En progreso · $current/$target $unit"
                        else -> "Pendiente · 0/$target $unit"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (done) RpgColors.Green else RpgColors.Muted
                )
                if (onDelete != null) {
                    RetroOutlinedButton("Eliminar", onClick = onDelete, color = RpgColors.Red)
                }
            }
        }
    }
}

@Composable
private fun CreateQuestDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String?, Int, Int, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var conditionType by remember { mutableStateOf("ACTIVITY") }
    var matchCategory by remember { mutableStateOf<String?>(null) }
    var sessionsText by remember { mutableStateOf("1") }
    var minutesText by remember { mutableStateOf("20") }
    var rewardText by remember { mutableStateOf("50") }
    val conditions = listOf(
        "ACTIVITY" to "Actividad",
        "BOOK" to "Libro terminado",
        "AUDIOBOOK" to "Audiolibro terminado",
        "GAME" to "Videojuego completado",
        "COURSE" to "Curso o proyecto terminado"
    )
    val isActivity = conditionType == "ACTIVITY"
    val sessions = parseNumber(sessionsText, 1).coerceAtLeast(0)
    val minutes = if (isActivity) parseNumber(minutesText, 0).coerceAtLeast(0) else 0
    val reward = parseNumber(rewardText, 50).coerceAtLeast(1)

    RpgDialog(title = "Crear misión propia", onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RetroTextField(name, { if (it.length <= 30) name = it }, "Nombre", Modifier.fillMaxWidth())
            RetroTextField(description, { if (it.length <= 120) description = it }, "Descripción", Modifier.fillMaxWidth())
            Text("Condición para completarla", style = MaterialTheme.typography.titleSmall)
            ChoiceRow(conditions, conditionType) {
                conditionType = it
                if (it == "ACTIVITY") {
                    sessionsText = "0"
                    minutesText = "20"
                } else {
                    sessionsText = "1"
                }
            }
            if (isActivity) {
                Text("Categoría de actividad (opcional)", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ChoiceTag("Cualquiera", matchCategory == null) { matchCategory = null }
                    Categories.all.forEach { cat ->
                        ChoiceTag(cat, matchCategory == cat) { matchCategory = cat }
                    }
                }
                RetroTextField(minutesText, { minutesText = it.filter(Char::isDigit) }, "Minutos objetivo (0 = contar sesiones)", Modifier.fillMaxWidth())
                if (minutes == 0) {
                    RetroTextField(sessionsText, { sessionsText = it.filter(Char::isDigit) }, "Sesiones objetivo", Modifier.fillMaxWidth())
                }
            } else {
                RetroTextField(sessionsText, { sessionsText = it.filter(Char::isDigit) }, "Cantidad objetivo", Modifier.fillMaxWidth())
            }
            RetroTextField(rewardText, { rewardText = it.filter(Char::isDigit) }, "Recompensa en XP", Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RetroOutlinedButton("Cancelar", onClick = onDismiss, modifier = Modifier.weight(1f))
                RetroButton(
                    "Crear",
                    onClick = {
                        val category = if (isActivity) (matchCategory ?: "Actividad") else "Biblioteca"
                        val targetSessions = if (isActivity && minutes == 0) sessions.coerceAtLeast(1) else if (isActivity) 0 else sessions.coerceAtLeast(1)
                        onSave(name, description, category, conditionType, if (isActivity) matchCategory else null, targetSessions, minutes, reward)
                    },
                    modifier = Modifier.weight(1f),
                    enabled = name.isNotBlank()
                )
            }
        }
    }
}
