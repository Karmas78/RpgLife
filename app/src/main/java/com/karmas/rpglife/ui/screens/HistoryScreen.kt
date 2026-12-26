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
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.PixelSprite
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.SectionTitle
import com.karmas.rpglife.ui.components.categoryIcon
import com.karmas.rpglife.ui.components.formatDateTime
import com.karmas.rpglife.ui.components.formatMinutes
import com.karmas.rpglife.ui.theme.RpgColors

@Composable
fun HistoryScreen(vm: GameViewModel) {
    val logs by vm.logs.collectAsStateWithLifecycle()
    val transactions by vm.transactions.collectAsStateWithLifecycle()
    val levelHistory by vm.levelHistory.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        SectionTitle("Historial de niveles")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                if (levelHistory.isEmpty()) {
                    Text("Todavía no has subido de nivel. Cada actividad te acerca.", style = MaterialTheme.typography.bodySmall)
                }
                levelHistory.forEach { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Nivel ${entry.level}", style = MaterialTheme.typography.bodyLarge, color = RpgColors.Gold)
                        Text(formatDateTime(entry.reachedAt), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        SectionTitle("Actividades registradas")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (logs.isEmpty()) Text("Sin registros todavía.", style = MaterialTheme.typography.bodySmall)
                logs.forEach { log ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PixelSprite(resId = categoryIcon(log.category), modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.activityName, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                formatDateTime(log.loggedAt) +
                                    (if (log.durationMinutes > 0) " · ${formatMinutes(log.durationMinutes)}" else "") +
                                    (if (log.note.isNotBlank()) " · ${log.note}" else ""),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(log.breakdown, style = MaterialTheme.typography.labelSmall)
                        }
                        Text("+${log.xpAwarded} XP", style = MaterialTheme.typography.labelMedium, color = RpgColors.Green)
                    }
                }
            }
        }

        SectionTitle("Movimientos de XP")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (transactions.isEmpty()) Text("Sin movimientos.", style = MaterialTheme.typography.bodySmall)
                transactions.forEach { tx ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.reason, style = MaterialTheme.typography.bodyMedium)
                            Text(formatDateTime(tx.timestamp), style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("+${tx.amount} XP", style = MaterialTheme.typography.labelMedium, color = RpgColors.Green)
                            Text("Total ${tx.balanceAfter}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}
