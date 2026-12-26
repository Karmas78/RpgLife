package com.karmas.rpglife.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karmas.rpglife.data.ActivityEntity
import com.karmas.rpglife.data.ActivityLogEntity
import com.karmas.rpglife.data.Categories
import com.karmas.rpglife.data.GameOutcome
import com.karmas.rpglife.domain.RewardEngine
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.OutcomeDialog
import com.karmas.rpglife.ui.components.PixelSprite
import com.karmas.rpglife.ui.components.RetroButton
import com.karmas.rpglife.ui.components.RetroOutlinedButton
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.RetroTextField
import com.karmas.rpglife.ui.components.RpgDialog
import com.karmas.rpglife.ui.components.SectionTitle
import com.karmas.rpglife.ui.components.Tag
import com.karmas.rpglife.ui.components.categoryIcon
import com.karmas.rpglife.ui.components.parseNumber
import com.karmas.rpglife.ui.theme.PressStartFamily
import com.karmas.rpglife.ui.theme.RpgColors
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun ActivitiesScreen(
    vm: GameViewModel,
    onOpenTimer: (String) -> Unit
) {
    val activities by vm.activities.collectAsStateWithLifecycle()
    val skills by vm.skills.collectAsStateWithLifecycle()
    val logs by vm.logs.collectAsStateWithLifecycle()
    var categoryFilter by remember { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf<ActivityEntity?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    var outcome by remember { mutableStateOf<GameOutcome?>(null) }

    val filtered = activities.filter { categoryFilter == null || it.category == categoryFilter }
    val skillNames = skills.associate { it.id to it.name }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Actividades", style = MaterialTheme.typography.titleLarge, color = RpgColors.Gold)
                RetroButton("+ Nueva", onClick = { showCreate = true })
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ChoiceTag("Todas", categoryFilter == null) { categoryFilter = null }
                Categories.all.forEach { cat ->
                    ChoiceTag(cat, categoryFilter == cat) { categoryFilter = cat }
                }
            }
        }
        items(filtered, key = { it.id }) { activity ->
            RetroPanel(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PixelSprite(
                            resId = categoryIcon(activity.category),
                            modifier = Modifier.size(42.dp),
                            contentDescription = null
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    activity.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RpgColors.Text,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (activity.isCustom) Tag("PROPIA", RpgColors.Cyan)
                            }
                            Text(
                                "${activity.category} · ${skillNames[activity.skillId] ?: activity.skillId}",
                                style = MaterialTheme.typography.labelMedium,
                                color = RpgColors.Gold
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(activity.description, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        RewardEngine.activityReward(activity, 1, 1, 0).breakdown +
                            (activity.dailyLimitXp?.let { " · Límite ${it} XP/día" } ?: ""),
                        style = MaterialTheme.typography.labelSmall,
                        color = RpgColors.Muted
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RetroButton(
                            text = if (activity.modality == "COMPLETION") "Completar" else "Registrar",
                            onClick = { selected = activity },
                            modifier = Modifier.weight(1f)
                        )
                        if (activity.timerEnabled) {
                            RetroOutlinedButton(
                                text = "Temporizador",
                                onClick = {
                                    vm.startTimer(activity.id)
                                    onOpenTimer(activity.id)
                                },
                                modifier = Modifier.weight(1f),
                                color = RpgColors.Cyan
                            )
                        }
                    }
                }
            }
        }
    }

    selected?.let { activity ->
        RegisterActivityDialog(
            activity = activity,
            lastLog = logs.firstOrNull { it.activityId == activity.id },
            alreadyToday = logs.filter {
                it.activityId == activity.id &&
                    it.loggedAt >= LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            }.sumOf { it.xpAwarded },
            onDismiss = { selected = null },
            onConfirm = { minutes, quantity, note ->
                vm.logActivity(activity.id, minutes, quantity, note) { outcome = it }
                selected = null
            }
        )
    }

    if (showCreate) {
        CreateActivityDialog(
            skills = skills.map { it.id to it.name },
            onDismiss = { showCreate = false },
            onSave = { name, desc, category, skillId, modality, baseXp, xpPerUnit, limit ->
                vm.saveCustomActivity(name, desc, category, skillId, modality, baseXp, xpPerUnit, limit)
                showCreate = false
            }
        )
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
fun ChoiceTag(text: String, selected: Boolean, color: androidx.compose.ui.graphics.Color = RpgColors.Gold, onClick: () -> Unit) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = if (selected) RpgColors.Ink else color,
        modifier = Modifier
            .background(if (selected) color else RpgColors.Panel)
            .border(1.dp, if (selected) color else RpgColors.GoldDim)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 7.dp),
        maxLines = 1
    )
}

@Composable
private fun RegisterActivityDialog(
    activity: ActivityEntity,
    lastLog: ActivityLogEntity?,
    alreadyToday: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int, String) -> Unit
) {
    var minutesText by remember(activity.id) {
        mutableStateOf(
            (lastLog?.durationMinutes?.takeIf { it > 0 } ?: activity.minDurationMinutes ?: 10).toString()
        )
    }
    var quantityText by remember(activity.id) {
        mutableStateOf((lastLog?.quantity?.takeIf { it > 0 } ?: 1).toString())
    }
    var note by remember(activity.id) { mutableStateOf("") }
    val minutes = parseNumber(minutesText, 1).coerceAtLeast(1)
    val quantity = parseNumber(quantityText, 1).coerceAtLeast(1)
    val preview = RewardEngine.activityReward(activity, quantity, minutes, alreadyToday)
    val unitLabel = RewardEngine.modalityUnitLabel(activity.modality)

    RpgDialog(title = activity.name, onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(activity.description, style = MaterialTheme.typography.bodySmall)
            when (activity.modality) {
                "TIME" -> {
                    RetroTextField(
                        value = minutesText,
                        onValueChange = { minutesText = it.filter { ch -> ch.isDigit() } },
                        label = "Minutos",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(1, 5, 10, 15, 30, 60).forEach { value ->
                            ChoiceTag("$value min", minutesText == value.toString()) { minutesText = value.toString() }
                        }
                    }
                    Text("Día mínimo: 1 minuto también cuenta.", style = MaterialTheme.typography.labelSmall, color = RpgColors.Muted)
                }
                "COMPLETION" -> Text(
                    "Al confirmar se registrará como objetivo completado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RpgColors.Gold
                )
                else -> RetroTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it.filter { ch -> ch.isDigit() } },
                    label = "Cantidad ($unitLabel)",
                    modifier = Modifier.fillMaxWidth()
                )
            }
            RetroTextField(
                value = note,
                onValueChange = { if (it.length <= 160) note = it },
                label = "Nota (opcional)",
                modifier = Modifier.fillMaxWidth()
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RpgColors.Panel2)
                    .border(1.dp, RpgColors.Panel3)
                    .padding(8.dp)
            ) {
                Text("Recompensa estimada", style = MaterialTheme.typography.titleSmall, color = RpgColors.Gold)
                Text(preview.breakdown, style = MaterialTheme.typography.bodySmall)
                Text(
                    "+${preview.totalXp} XP personaje · +${preview.skillXp} XP habilidad",
                    fontFamily = PressStartFamily,
                    fontSize = 8.sp,
                    lineHeight = 13.sp,
                    color = RpgColors.Green
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RetroOutlinedButton("Cancelar", onClick = onDismiss, modifier = Modifier.weight(1f))
                RetroButton(
                    "Registrar",
                    onClick = { onConfirm(minutes, quantity, note) },
                    modifier = Modifier.weight(1f),
                    enabled = preview.totalXp > 0
                )
            }
        }
    }
}

@Composable
private fun CreateActivityDialog(
    skills: List<Pair<String, String>>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, Int, Int, Int?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(Categories.FISICA) }
    var skillId by remember { mutableStateOf(skills.firstOrNull()?.first ?: "vitalidad") }
    var modality by remember { mutableStateOf("TIME") }
    var baseXp by remember { mutableStateOf("10") }
    var xpPerUnit by remember { mutableStateOf("2") }
    var limit by remember { mutableStateOf("240") }
    val modalities = listOf("TIME" to "Tiempo", "QUANTITY" to "Cantidad", "PAGES" to "Páginas", "CHAPTERS" to "Capítulos", "COMPLETION" to "Completado")

    RpgDialog(title = "Nueva actividad", onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RetroTextField(name, { if (it.length <= 30) name = it }, "Nombre", Modifier.fillMaxWidth())
            RetroTextField(description, { if (it.length <= 120) description = it }, "Descripción", Modifier.fillMaxWidth())
            Text("Categoría", style = MaterialTheme.typography.titleSmall)
            ChoiceRow(Categories.all.map { it to it }, category) { category = it }
            Text("Habilidad", style = MaterialTheme.typography.titleSmall)
            ChoiceRow(skills, skillId) { skillId = it }
            Text("Modalidad", style = MaterialTheme.typography.titleSmall)
            ChoiceRow(modalities, modality) { modality = it }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RetroTextField(baseXp, { baseXp = it.filter(Char::isDigit) }, "XP base", Modifier.weight(1f))
                RetroTextField(xpPerUnit, { xpPerUnit = it.filter(Char::isDigit) }, "XP/unidad", Modifier.weight(1f))
            }
            RetroTextField(limit, { limit = it.filter(Char::isDigit) }, "Límite diario XP (vacío = sin límite)", Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RetroOutlinedButton("Cancelar", onClick = onDismiss, modifier = Modifier.weight(1f))
                RetroButton(
                    "Guardar",
                    onClick = {
                        onSave(
                            name, description, category, skillId, modality,
                            parseNumber(baseXp, 10), parseNumber(xpPerUnit, 0),
                            limit.takeIf { it.isNotBlank() }?.let { parseNumber(it, 0) }
                        )
                    },
                    modifier = Modifier.weight(1f),
                    enabled = name.isNotBlank()
                )
            }
        }
    }
}

@Composable
fun ChoiceRow(options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { (key, label) ->
            ChoiceTag(label, selected == key) { onSelect(key) }
        }
    }
}
