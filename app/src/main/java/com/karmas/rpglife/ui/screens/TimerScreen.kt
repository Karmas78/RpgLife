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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karmas.rpglife.data.GameOutcome
import com.karmas.rpglife.domain.QuestLogic
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.OutcomeDialog
import com.karmas.rpglife.ui.components.PixelSprite
import com.karmas.rpglife.ui.components.RetroButton
import com.karmas.rpglife.ui.components.RetroOutlinedButton
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.categoryIcon
import com.karmas.rpglife.ui.theme.PressStartFamily
import com.karmas.rpglife.ui.theme.RpgColors
import kotlinx.coroutines.delay

@Composable
fun TimerScreen(
    vm: GameViewModel,
    activityId: String,
    onBack: () -> Unit
) {
    val timer by vm.timer.collectAsStateWithLifecycle()
    val activities by vm.activities.collectAsStateWithLifecycle()
    val activity = activities.firstOrNull { it.id == activityId }
    val active = timer?.takeIf { it.activityId == activityId }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var outcome by remember { mutableStateOf<GameOutcome?>(null) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(active?.running) {
        if (active?.running == true) {
            while (true) {
                now = System.currentTimeMillis()
                delay(500L)
            }
        } else {
            now = System.currentTimeMillis()
        }
    }

    val elapsedMs = if (active == null) 0L else active.accumulatedMs + if (active.running) (now - active.startedAt).coerceAtLeast(0L) else 0L
    val totalSeconds = elapsedMs / 1000
    val hh = totalSeconds / 3600
    val mm = (totalSeconds % 3600) / 60
    val ss = totalSeconds % 60
    val timeText = if (hh > 0) "%d:%02d:%02d".format(hh, mm, ss) else "%02d:%02d".format(mm, ss)
    val sinceNow = System.currentTimeMillis()
    val todayProgress = if (activity != null) {
        // Progreso de la misión diaria que coincida, solo informativo
        val quests = vm.quests.value
        val progress = vm.questProgress.value
        val dailyKey = QuestLogic.dailyKey(sinceNow)
        quests.filter { it.type == "DAILY" && QuestLogic.matchesActivity(it, activity.id, activity.category, activity.skillId) }
            .mapNotNull { q ->
                val p = progress.firstOrNull { it.id == QuestLogic.progressId(q.id, dailyKey) } ?: return@mapNotNull null
                q.name to "${p.progress}/${QuestLogic.targetValue(q)}"
            }
    } else emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("MODO CONCENTRACIÓN", style = MaterialTheme.typography.titleMedium, color = RpgColors.Cyan)
        Spacer(Modifier.height(16.dp))
        if (activity != null) {
            PixelSprite(
                resId = categoryIcon(activity.category),
                modifier = Modifier.size(96.dp),
                contentDescription = activity.name
            )
            Spacer(Modifier.height(8.dp))
            Text(activity.name, style = MaterialTheme.typography.titleLarge, color = RpgColors.Text)
            Text(
                "${activity.category} · ${activity.description}",
                style = MaterialTheme.typography.bodySmall,
                color = RpgColors.Muted,
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(24.dp))
        if (active != null) {
            Text(
                timeText,
                fontFamily = PressStartFamily,
                fontSize = 32.sp,
                lineHeight = 40.sp,
                color = RpgColors.Gold,
                modifier = Modifier
                    .background(RpgColors.Panel)
                    .border(2.dp, RpgColors.GoldDim)
                    .padding(horizontal = 26.dp, vertical = 18.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                if (active.running) "Aparta el teléfono y vive la actividad." else "Temporizador en pausa.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (active.running) RpgColors.Text else RpgColors.Orange
            )
            if (todayProgress.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                todayProgress.forEach { (name, value) ->
                    Text("$name: $value", style = MaterialTheme.typography.labelMedium, color = RpgColors.Cyan)
                }
            }
            Spacer(Modifier.height(22.dp))
            RetroPanel(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (active.running) {
                        RetroOutlinedButton(
                            "Pausar",
                            onClick = { vm.pauseTimer() },
                            modifier = Modifier.fillMaxWidth(),
                            color = RpgColors.Orange
                        )
                    } else {
                        RetroButton(
                            "Reanudar",
                            onClick = { vm.resumeTimer() },
                            modifier = Modifier.fillMaxWidth(),
                            color = RpgColors.Cyan
                        )
                    }
                    RetroButton(
                        text = "Terminar y registrar",
                        onClick = {
                            vm.finishTimer("") { result ->
                                outcome = result
                                finished = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    RetroOutlinedButton(
                        text = "Cancelar sin registrar",
                        onClick = {
                            vm.cancelTimer()
                            onBack()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        color = RpgColors.Red
                    )
                }
            }
        } else if (!finished) {
            Text(
                "No hay un temporizador activo para esta actividad.",
                style = MaterialTheme.typography.bodyLarge,
                color = RpgColors.Muted,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            RetroButton(
                "Iniciar temporizador",
                onClick = { vm.startTimer(activityId) },
                modifier = Modifier.fillMaxWidth(),
                enabled = activity != null
            )
            Spacer(Modifier.height(8.dp))
            RetroOutlinedButton("Volver", onClick = onBack, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(24.dp))
    }

    OutcomeDialog(
        outcome = outcome,
        onDismiss = {
            outcome = null
            onBack()
        },
        onUndo = outcome?.logId?.takeIf { it > 0 }?.let { id ->
            {
                vm.deleteLog(id) { result ->
                    outcome = result
                }
            }
        }
    )
}
