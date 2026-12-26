package com.karmas.rpglife.ui.screens

import androidx.compose.foundation.background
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
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.PixelSprite
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.SectionTitle
import com.karmas.rpglife.ui.components.Tag
import com.karmas.rpglife.ui.components.XpBar
import com.karmas.rpglife.ui.components.formatDate
import com.karmas.rpglife.ui.theme.RpgColors

@Composable
fun AchievementsScreen(vm: GameViewModel) {
    val achievements by vm.achievements.collectAsStateWithLifecycle()
    val inventory by vm.inventory.collectAsStateWithLifecycle()
    val itemNames = inventory.associate { it.id to it.name }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        SectionTitle("Logros")
        Text(
            "Desbloqueados: ${achievements.count { it.unlocked }} / ${achievements.size}",
            style = MaterialTheme.typography.bodySmall,
            color = RpgColors.Muted
        )
        Spacer(Modifier.height(10.dp))
        achievements.forEach { ach ->
            RetroPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (ach.unlocked) RpgColors.Gold else RpgColors.Panel3
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PixelSprite(
                            resId = com.karmas.rpglife.R.drawable.ic_achievement,
                            modifier = Modifier.size(36.dp),
                            contentDescription = null
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ach.name, style = MaterialTheme.typography.titleSmall, color = if (ach.unlocked) RpgColors.Gold else RpgColors.Text)
                            Text(ach.description, style = MaterialTheme.typography.bodySmall)
                        }
                        if (ach.unlocked) Tag("LOGRO", RpgColors.Gold)
                    }
                    Spacer(Modifier.height(8.dp))
                    XpBar(
                        current = ach.progress,
                        max = ach.target,
                        height = 10.dp,
                        color = if (ach.unlocked) RpgColors.Gold else RpgColors.Cyan,
                        showLabel = true
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (ach.unlocked) "Desbloqueado el ${ach.unlockedAt?.let { formatDate(it) } ?: ""}"
                        else "En progreso",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (ach.unlocked) RpgColors.Green else RpgColors.Muted
                    )
                    ach.rewardItemId?.let { id ->
                        Text(
                            "Recompensa: ${itemNames[id] ?: id}",
                            style = MaterialTheme.typography.labelMedium,
                            color = RpgColors.Gold
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(20.dp))
    }
}
