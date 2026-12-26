package com.karmas.rpglife.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karmas.rpglife.data.ActivityLogEntity
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.RetroButton
import com.karmas.rpglife.ui.components.RetroOutlinedButton
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.RetroTextField
import com.karmas.rpglife.ui.components.RpgDialog
import com.karmas.rpglife.ui.components.SectionTitle
import com.karmas.rpglife.ui.components.formatDate
import com.karmas.rpglife.ui.components.formatMinutes
import com.karmas.rpglife.ui.theme.PressStartFamily
import com.karmas.rpglife.ui.theme.RpgColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun DiaryScreen(vm: GameViewModel) {
    val logs by vm.logs.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<ActivityLogEntity?>(null) }
    var noteText by remember { mutableStateOf("") }
    val zone = ZoneId.systemDefault()
    val grouped = logs.groupBy { Instant.ofEpochMilli(it.loggedAt).atZone(zone).toLocalDate() }
        .toList()
        .sortedByDescending { it.first }
    val dateFormat = remember { DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", java.util.Locale("es", "CL")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Text("Diario de aventuras", style = MaterialTheme.typography.titleLarge, color = RpgColors.Gold)
        Text(
            "Cada actividad registrada puede llevar una nota. Toca cualquier entrada para escribir o cambiar la nota.",
            style = MaterialTheme.typography.bodySmall,
            color = RpgColors.Muted
        )
        Spacer(Modifier.height(10.dp))
        if (logs.isEmpty()) {
            RetroPanel(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Tu diario está vacío. Cuando registres una actividad, aparecerá aquí y podrás contarle cómo fue.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RpgColors.Muted
                )
            }
        } else {
            grouped.forEach { (date, dayLogs) ->
                SectionTitle(date.format(dateFormat).replaceFirstChar { it.uppercase() })
                dayLogs.forEach { log ->
                    val time = remember(log.loggedAt) {
                        DateTimeFormatter.ofPattern("HH:mm").format(Instant.ofEpochMilli(log.loggedAt).atZone(zone))
                    }
                    RetroPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editing = log
                                noteText = log.note
                            },
                        borderColor = if (log.note.isNotBlank()) RpgColors.Gold else RpgColors.GoldDim
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(log.activityName, style = MaterialTheme.typography.titleSmall, color = RpgColors.Text, modifier = Modifier.weight(1f))
                                Text("+${log.xpAwarded} XP", fontFamily = PressStartFamily, fontSize = 9.sp, color = RpgColors.Green)
                            }
                            val duration = if (log.durationMinutes > 0) " · ${formatMinutes(log.durationMinutes)}" else ""
                            val quantity = if (log.durationMinutes == 0 && log.quantity > 1) " · ${log.quantity} uds." else ""
                            Text(
                                "$time$duration$quantity · ${log.category}",
                                style = MaterialTheme.typography.labelSmall,
                                color = RpgColors.Muted
                            )
                            Spacer(Modifier.height(4.dp))
                            if (log.note.isNotBlank()) {
                                Text("“${log.note}”", style = MaterialTheme.typography.bodyMedium, color = RpgColors.Text)
                            } else {
                                Text("Sin nota — toca para escribir", style = MaterialTheme.typography.labelSmall, color = RpgColors.Muted)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Spacer(Modifier.height(4.dp))
            }
        }
        Spacer(Modifier.height(20.dp))
    }

    editing?.let { log ->
        RpgDialog(title = "Nota de ${log.activityName}", onDismiss = { editing = null }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(formatDate(log.loggedAt), style = MaterialTheme.typography.labelMedium, color = RpgColors.Muted)
                RetroTextField(
                    value = noteText,
                    onValueChange = { if (it.length <= 300) noteText = it },
                    label = "¿Cómo fue? (máx. 300)",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RetroOutlinedButton("Cancelar", onClick = { editing = null }, modifier = Modifier.weight(1f))
                    RetroButton(
                        "Guardar nota",
                        onClick = {
                            vm.updateLogNote(log.id, noteText)
                            editing = null
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                RetroOutlinedButton(
                    "Eliminar este registro",
                    onClick = {
                        vm.deleteLog(log.id)
                        editing = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    color = RpgColors.Red
                )
                Text(
                    "Eliminar el registro descuenta su XP general y de habilidad, y corrige las estadísticas. " +
                        "Las recompensas de misiones y logros ya obtenidas se conservan.",
                    style = MaterialTheme.typography.labelSmall,
                    color = RpgColors.Muted
                )
            }
        }
    }
}
