package com.karmas.rpglife.ui.screens

import androidx.compose.foundation.background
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
import com.karmas.rpglife.R
import com.karmas.rpglife.domain.SkillManager
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.PixelSprite
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.SectionTitle
import com.karmas.rpglife.ui.components.XpBar
import com.karmas.rpglife.ui.theme.RpgColors

@Composable
fun SkillsScreen(vm: GameViewModel) {
    val skills by vm.skills.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        SectionTitle("Habilidades")
        Text(
            "Cada actividad desarrolla una habilidad propia. Su experiencia es independiente de tu nivel general.",
            style = MaterialTheme.typography.bodySmall,
            color = RpgColors.Muted
        )
        Spacer(Modifier.height(10.dp))
        skills.forEach { skill ->
            RetroPanel(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PixelSprite(
                            resId = skillIconRes(skill.id),
                            modifier = Modifier.size(40.dp),
                            contentDescription = skill.name
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(skill.name, style = MaterialTheme.typography.titleSmall, color = RpgColors.Text)
                            Text(skill.description, style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Nv ${skill.level}", style = MaterialTheme.typography.titleSmall, color = RpgColors.Gold)
                            Text("${skill.totalXp} XP total", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    XpBar(
                        current = skill.xp,
                        max = SkillManager.xpForLevel(skill.level),
                        color = RpgColors.Cyan,
                        showLabel = true,
                        height = 12.dp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Categoría: ${skill.category}", style = MaterialTheme.typography.labelSmall, color = RpgColors.Muted)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(20.dp))
    }
}

fun skillIconRes(id: String): Int = when (id) {
    "vitalidad" -> R.drawable.ic_skill_vitalidad
    "intelecto" -> R.drawable.ic_skill_intelecto
    "sabiduria" -> R.drawable.ic_skill_sabiduria
    "disciplina" -> R.drawable.ic_skill_disciplina
    "creatividad" -> R.drawable.ic_skill_creatividad
    "exploracion" -> R.drawable.ic_skill_exploracion
    else -> R.drawable.ic_skill_concentracion
}
