package com.karmas.rpglife.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karmas.rpglife.data.CharacterClass
import com.karmas.rpglife.domain.ExperienceManager
import com.karmas.rpglife.domain.SkillManager
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.HeroSprite
import com.karmas.rpglife.ui.components.PixelSprite
import com.karmas.rpglife.ui.components.RetroOutlinedButton
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.SectionTitle
import com.karmas.rpglife.ui.components.StatRow
import com.karmas.rpglife.ui.components.Tag
import com.karmas.rpglife.ui.components.XpBar
import com.karmas.rpglife.ui.components.appearanceSprite
import com.karmas.rpglife.ui.components.evolutionTier
import com.karmas.rpglife.ui.components.evolutionTierColor
import com.karmas.rpglife.ui.components.evolutionTierName
import com.karmas.rpglife.ui.components.portraitSprite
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
    val titleName = inventory.firstOrNull { it.id == c.equippedTitle && it.unlocked }?.name ?: "Sin título"
    val cosmeticName = inventory.firstOrNull { it.id == c.equippedCosmetic && it.unlocked }?.name ?: "Sin cosmético"
    val needed = ExperienceManager.xpForLevel(c.level)
    val tier = evolutionTier(c.level)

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
                        .size(116.dp)
                        .background(RpgColors.Panel2)
                        .border(2.dp, evolutionTierColor(tier))
                        .padding(3.dp)
                ) {
                    PixelSprite(
                        resId = portraitSprite(c.appearance),
                        modifier = Modifier.fillMaxSize(),
                        contentDescription = c.name
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(RpgColors.Panel2)
                                .border(1.dp, evolutionTierColor(tier))
                                .padding(2.dp)
                        ) {
                            HeroSprite(
                                appearance = c.appearance,
                                level = c.level,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(c.name, style = MaterialTheme.typography.titleLarge, color = RpgColors.Text)
                            Text(CharacterClass.displayName(c.characterClass), style = MaterialTheme.typography.titleSmall, color = RpgColors.Gold)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(CharacterClass.description(c.characterClass), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Tag("NIVEL ${c.level}")
                        Tag(evolutionTierName(tier).uppercase(), evolutionTierColor(tier))
                    }
                    if (c.level >= ExperienceManager.MAX_LEVEL) {
                        Spacer(Modifier.height(4.dp))
                        Text("Nivel máximo", style = MaterialTheme.typography.bodySmall, color = RpgColors.Gold)
                    } else {
                        Spacer(Modifier.height(6.dp))
                        XpBar(current = c.xp, max = needed, showLabel = true, height = 12.dp)
                    }
                }
            }
        }

        SectionTitle("Apariencia")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 0..3) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(RpgColors.Panel2)
                                .border(if (c.appearance == i) 2.dp else 1.dp, if (c.appearance == i) RpgColors.Gold else RpgColors.Panel3)
                                .clickable { vm.setAppearance(i) }
                                .padding(4.dp)
                        ) {
                            PixelSprite(resId = appearanceSprite(i), modifier = Modifier.fillMaxSize())
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Elige la apariencia disponible que prefieras.", style = MaterialTheme.typography.bodySmall)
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
}
