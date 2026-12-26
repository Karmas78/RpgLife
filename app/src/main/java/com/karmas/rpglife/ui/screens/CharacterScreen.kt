package com.karmas.rpglife.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karmas.rpglife.data.CharacterClass
import com.karmas.rpglife.data.GameOutcome
import com.karmas.rpglife.domain.ExperienceManager
import com.karmas.rpglife.domain.JobSystem
import com.karmas.rpglife.domain.SkillManager
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.HeroSprite
import com.karmas.rpglife.ui.components.OutcomeDialog
import com.karmas.rpglife.ui.components.RetroButton
import com.karmas.rpglife.ui.components.RetroOutlinedButton
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.RpgDialog
import com.karmas.rpglife.ui.components.SectionTitle
import com.karmas.rpglife.ui.components.StatRow
import com.karmas.rpglife.ui.components.Tag
import com.karmas.rpglife.ui.components.XpBar
import com.karmas.rpglife.ui.components.evolutionTier
import com.karmas.rpglife.ui.components.evolutionTierColor
import com.karmas.rpglife.ui.components.evolutionTierName
import com.karmas.rpglife.ui.theme.RpgColors

@Composable
fun CharacterScreen(vm: GameViewModel, onOpenInventory: () -> Unit) {
    val character by vm.character.collectAsStateWithLifecycle()
    val skills by vm.skills.collectAsStateWithLifecycle()
    val inventory by vm.inventory.collectAsStateWithLifecycle()
    val logs by vm.logs.collectAsStateWithLifecycle()
    val questProgress by vm.questProgress.collectAsStateWithLifecycle()
    val achievements by vm.achievements.collectAsStateWithLifecycle()
    val books by vm.books.collectAsStateWithLifecycle()
    val c = character ?: return
    var outcome by remember { mutableStateOf<GameOutcome?>(null) }
    var showRebirthDialog by remember { mutableStateOf(false) }

    val titleName = inventory.firstOrNull { it.id == c.equippedTitle && it.unlocked }?.name ?: "Sin título"
    val cosmeticName = inventory.firstOrNull { it.id == c.equippedCosmetic && it.unlocked }?.name ?: "Sin cosmético"
    val needed = ExperienceManager.xpForLevel(c.level)
    val tier = evolutionTier(c.level)
    val job = JobSystem.jobFor(c.characterClass, c.level, c.rebirths)
    val nextJob = JobSystem.nextJob(c.characterClass, c.level, c.rebirths)
    val jobPath = JobSystem.jobPath(c.characterClass, c.rebirths)
    val canRebirth = JobSystem.canRebirth(c.level)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Text("Personaje", style = MaterialTheme.typography.titleLarge, color = RpgColors.Gold)
        Spacer(Modifier.height(8.dp))
        RetroPanel(modifier = Modifier.fillMaxWidth(), borderColor = evolutionTierColor(tier)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(128.dp)
                        .background(RpgColors.Panel2)
                        .border(2.dp, evolutionTierColor(tier))
                        .padding(4.dp)
                ) {
                    HeroSprite(
                        characterClass = c.characterClass,
                        level = c.level,
                        rebirths = c.rebirths,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(c.name, style = MaterialTheme.typography.titleLarge, color = RpgColors.Text)
                    Text(job.name, style = MaterialTheme.typography.titleSmall, color = RpgColors.Gold)
                    Text(
                        "Rama: ${CharacterClass.displayName(c.characterClass)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = RpgColors.Muted
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Tag("NIVEL ${c.level}")
                        if (c.rebirths > 0) Tag("RENACIDO ${c.rebirths}", RpgColors.Orange)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Tag(evolutionTierName(tier).uppercase(), evolutionTierColor(tier))
                    }
                    if (c.level >= ExperienceManager.MAX_LEVEL) {
                        Spacer(Modifier.height(4.dp))
                        Text("Nivel máximo alcanzado", style = MaterialTheme.typography.bodySmall, color = RpgColors.Gold)
                    } else {
                        Spacer(Modifier.height(6.dp))
                        XpBar(current = c.xp, max = needed, showLabel = true, height = 12.dp)
                    }
                }
            }
        }

        SectionTitle("Profesión")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                StatRow("Profesión actual", job.name)
                StatRow("Siguiente cambio", nextJob?.let { "${it.name} (nivel ${job.nextLevel})" } ?: "—")
                StatRow("Renacimientos", c.rebirths.toString())
                Text(job.description, style = MaterialTheme.typography.bodySmall, color = RpgColors.Muted)
                Spacer(Modifier.height(8.dp))
                Text("Camino de este ciclo", style = MaterialTheme.typography.titleSmall, color = RpgColors.Gold)
                Spacer(Modifier.height(4.dp))
                jobPath.forEach { stageJob ->
                    val isCurrent = stageJob.stage == job.stage
                    val passed = stageJob.stage < job.stage
                    val color = when {
                        isCurrent -> RpgColors.Gold
                        passed -> RpgColors.Green
                        else -> RpgColors.Muted
                    }
                    val range = "Niv. ${stageJob.minLevel}–${stageJob.nextLevel?.minus(1) ?: 99}"
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            (if (isCurrent) "▶ " else "• ") + stageJob.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = color
                        )
                        Text(range, style = MaterialTheme.typography.labelSmall, color = color)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    if (c.rebirths > 0) "Ciclo renacido: los cambios de profesión son al nivel 10 y 50."
                    else "Ciclo normal: cambios de profesión al nivel 10, 30 y 70.",
                    style = MaterialTheme.typography.labelSmall,
                    color = RpgColors.Muted
                )
            }
        }

        SectionTitle("Renacimiento")
        RetroPanel(modifier = Modifier.fillMaxWidth(), borderColor = if (canRebirth) RpgColors.Orange else RpgColors.GoldDim) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Al llegar al nivel 99 puedes renacer: vuelves al nivel 1 como Alto Aprendiz y comienzas un nuevo árbol de profesiones. " +
                        "Conservas tu XP total, habilidades, inventario, logros, misiones, diario y estadísticas. " +
                        "Puedes renacer todas las veces que vuelvas a alcanzar el nivel 99.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RpgColors.Muted
                )
                if (canRebirth) {
                    RetroButton(
                        text = "Renacer ahora",
                        onClick = { showRebirthDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        color = RpgColors.Orange,
                        textColor = RpgColors.Ink
                    )
                } else {
                    Text(
                        "Te faltan ${JobSystem.MAX_LEVEL - c.level} niveles para poder renacer.",
                        style = MaterialTheme.typography.labelMedium,
                        color = RpgColors.Muted
                    )
                }
            }
        }

        SectionTitle("Equipamiento")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                StatRow("Título equipado", titleName)
                StatRow("Cosmético equipado", cosmeticName)
                Spacer(Modifier.height(8.dp))
                RetroOutlinedButton("Abrir inventario", onClick = onOpenInventory, modifier = Modifier.fillMaxWidth())
            }
        }

        SectionTitle("Estadísticas")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                StatRow("Nivel", c.level.toString())
                StatRow("XP actual del nivel", if (c.level >= ExperienceManager.MAX_LEVEL) c.xp.toString() else "${c.xp} / $needed")
                StatRow("XP total acumulada", c.totalXp.toString())
                StatRow("Renacimientos", c.rebirths.toString())
                StatRow("Actividades registradas", logs.size.toString())
                StatRow("Misiones completadas", questProgress.count { it.status == "COMPLETED" }.toString())
                StatRow("Logros desbloqueados", "${achievements.count { it.unlocked }} / ${achievements.size}")
                StatRow("Libros terminados", books.count { it.status == "COMPLETED" }.toString())
                StatRow("Objetos desbloqueados", "${inventory.count { it.unlocked }} / ${inventory.size}")
            }
        }

        SectionTitle("Habilidades")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                skills.forEach { skill ->
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(skill.name, style = MaterialTheme.typography.bodyLarge, color = RpgColors.Text)
                            Text("Nv ${skill.level} · ${skill.totalXp} XP", style = MaterialTheme.typography.labelMedium, color = RpgColors.Gold)
                        }
                        XpBar(
                            current = skill.xp,
                            max = SkillManager.xpForLevel(skill.level),
                            height = 8.dp,
                            color = RpgColors.Cyan
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }

    if (showRebirthDialog) {
        RpgDialog(title = "¿Renacer?", onDismiss = { showRebirthDialog = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Volverás al nivel 1 como ${JobSystem.jobFor(c.characterClass, 1, c.rebirths + 1).name} " +
                        "y comenzarás un nuevo ciclo de profesiones.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = RpgColors.Text
                )
                Text(
                    "Se conservan: XP total, habilidades, inventario, logros, misiones, diario, estadísticas y objetos. " +
                        "Se reinician: nivel actual y XP del nivel (vuelves a 1).",
                    style = MaterialTheme.typography.bodySmall,
                    color = RpgColors.Muted
                )
                Text(
                    "Nuevo ciclo: cambios de profesión al nivel 10 y 50; nivel máximo 99.",
                    style = MaterialTheme.typography.labelMedium,
                    color = RpgColors.Gold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RetroOutlinedButton("Cancelar", onClick = { showRebirthDialog = false }, modifier = Modifier.weight(1f))
                    RetroButton(
                        "Renacer",
                        onClick = {
                            showRebirthDialog = false
                            vm.rebirth { outcome = it }
                        },
                        modifier = Modifier.weight(1f),
                        color = RpgColors.Orange,
                        textColor = RpgColors.Ink
                    )
                }
            }
        }
    }

    OutcomeDialog(outcome, onDismiss = { outcome = null })
}
