package com.karmas.rpglife.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import com.karmas.rpglife.data.ActivityEntity
import com.karmas.rpglife.data.GameOutcome
import com.karmas.rpglife.settings.IfThenPlan
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.RetroButton
import com.karmas.rpglife.ui.components.RetroOutlinedButton
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.RetroTextField
import com.karmas.rpglife.ui.components.RpgDialog
import com.karmas.rpglife.ui.components.parseNumber
import com.karmas.rpglife.ui.theme.RpgColors
import java.time.LocalTime
import java.util.UUID

@Composable
fun IfThenPlanCard(
    vm: GameViewModel,
    plans: List<IfThenPlan>,
    activities: List<ActivityEntity>,
    onLogged: (GameOutcome) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    val nowHour = LocalTime.now().hour
    val activePlans = plans.filter { nowHour in it.startHour..it.endHour }
    val otherPlans = plans.filter { nowHour !in it.startHour..it.endHour }

    RetroPanel(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Planes si-entonces", style = MaterialTheme.typography.titleSmall, color = RpgColors.Gold)
                RetroOutlinedButton("Configurar", onClick = { showDialog = true })
            }
            Text(
                "Decide de antemano: «Cuando pase esto → haré aquello». Aparecen en su franja horaria.",
                style = MaterialTheme.typography.bodySmall,
                color = RpgColors.Muted
            )
            if (plans.isEmpty()) {
                Text(
                    "Ejemplo: «Cuando llegue a casa → leer 10 min». Pulsa Configurar para crear tu primer plan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RpgColors.Muted
                )
            }
            activePlans.forEach { plan ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Cuando ${plan.cue}", style = MaterialTheme.typography.bodyMedium, color = RpgColors.Text)
                        Text(
                            "→ ${plan.activityName} · ${plan.minutes} min · ${plan.startHour}:00–${plan.endHour}:00",
                            style = MaterialTheme.typography.labelSmall,
                            color = RpgColors.Gold
                        )
                    }
                    RetroButton(
                        text = "Registrar",
                        onClick = {
                            vm.logActivity(
                                plan.activityId, plan.minutes, 1,
                                "Plan si-entonces: ${plan.cue}", "PLAN"
                            ) { onLogged(it) }
                        }
                    )
                }
            }
            if (activePlans.isEmpty() && plans.isNotEmpty()) {
                Text("Ningún plan activo en esta franja horaria.", style = MaterialTheme.typography.labelSmall, color = RpgColors.Muted)
            }
            otherPlans.forEach { plan ->
                Text(
                    "• Cuando ${plan.cue} → ${plan.activityName} (${plan.startHour}:00–${plan.endHour}:00)",
                    style = MaterialTheme.typography.labelSmall,
                    color = RpgColors.Muted
                )
            }
        }
    }

    if (showDialog) {
        PlanDialog(vm, plans, activities, onDismiss = { showDialog = false })
    }
}

@Composable
private fun PlanDialog(
    vm: GameViewModel,
    plans: List<IfThenPlan>,
    activities: List<ActivityEntity>,
    onDismiss: () -> Unit
) {
    var cue by remember { mutableStateOf("Cuando llegue a casa") }
    var activityId by remember { mutableStateOf(activities.firstOrNull()?.id ?: "") }
    var startText by remember { mutableStateOf("18") }
    var endText by remember { mutableStateOf("22") }
    var minutesText by remember { mutableStateOf("10") }
    val selected = activities.firstOrNull { it.id == activityId }

    RpgDialog(title = "Planes si-entonces", onDismiss = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (plans.isNotEmpty()) {
                Text("Mis planes", style = MaterialTheme.typography.titleSmall, color = RpgColors.Gold)
                plans.forEach { plan ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Cuando ${plan.cue} → ${plan.activityName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RpgColors.Text,
                            modifier = Modifier.weight(1f)
                        )
                        RetroOutlinedButton("Quitar", onClick = { vm.deletePlan(plan.id) }, color = RpgColors.Red)
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
            Text("Nuevo plan", style = MaterialTheme.typography.titleSmall, color = RpgColors.Gold)
            RetroTextField(cue, { if (it.length <= 80) cue = it }, "Señal (¿cuándo?)", Modifier.fillMaxWidth())
            Text("Actividad", style = MaterialTheme.typography.labelMedium, color = RpgColors.Muted)
            ChoiceRow(activities.map { it.id to it.name }, activityId) { activityId = it }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RetroTextField(startText, { startText = it.filter(Char::isDigit).take(2) }, "Hora inicio (0-23)", Modifier.weight(1f))
                RetroTextField(endText, { endText = it.filter(Char::isDigit).take(2) }, "Hora fin (0-23)", Modifier.weight(1f))
            }
            RetroTextField(minutesText, { minutesText = it.filter(Char::isDigit) }, "Minutos (para actividades por tiempo)", Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RetroOutlinedButton("Cerrar", onClick = onDismiss, modifier = Modifier.weight(1f))
                RetroButton(
                    "Crear plan",
                    onClick = {
                        if (selected != null) {
                            val start = parseNumber(startText, 18).coerceIn(0, 23)
                            val end = parseNumber(endText, 22).coerceIn(0, 23)
                            vm.savePlan(
                                IfThenPlan(
                                    id = UUID.randomUUID().toString(),
                                    activityId = selected.id,
                                    activityName = selected.name,
                                    cue = cue.trim().ifBlank { "Cuando tenga un momento" },
                                    startHour = minOf(start, end),
                                    endHour = maxOf(start, end),
                                    minutes = parseNumber(minutesText, 10).coerceAtLeast(1)
                                )
                            )
                            onDismiss()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = selected != null && cue.isNotBlank()
                )
            }
        }
    }
}
