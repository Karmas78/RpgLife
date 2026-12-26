package com.karmas.rpglife.ui.screens

import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.karmas.rpglife.data.GameOutcome
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.OutcomeDialog
import com.karmas.rpglife.ui.components.RetroButton
import com.karmas.rpglife.ui.components.RetroOutlinedButton
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.SectionTitle
import com.karmas.rpglife.ui.theme.RpgColors
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class HealthExercise(
    val title: String,
    val minutes: Int,
    val activityId: String,
    val detail: String
)

@Composable
fun HealthScreen(vm: GameViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val permissions = remember {
        setOf(
            HealthPermission.getReadPermission(StepsRecord::class),
            HealthPermission.getReadPermission(ExerciseSessionRecord::class)
        )
    }
    var status by remember { mutableStateOf("Pulsa «Conectar Health Connect» para leer tus pasos y ejercicios de hoy.") }
    var steps by remember { mutableStateOf<Long?>(null) }
    var exercises by remember { mutableStateOf<List<HealthExercise>>(emptyList()) }
    var outcome by remember { mutableStateOf<GameOutcome?>(null) }
    val available = remember {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE
    }

    fun readHealth() {
        scope.launch {
            try {
                val client = HealthConnectClient.getOrCreate(context)
                val granted = client.permissionController.getGrantedPermissions()
                if (!granted.containsAll(permissions)) {
                    status = "Faltan permisos de Health Connect. Vuelve a pulsar «Conectar Health Connect»."
                    return@launch
                }
                val zone = ZoneId.systemDefault()
                val start = LocalDate.now(zone).atStartOfDay(zone).toInstant()
                val end = Instant.now()
                val stepsResponse = client.readRecords(
                    ReadRecordsRequest(
                        recordType = StepsRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(start, end)
                    )
                )
                steps = stepsResponse.records.sumOf { it.count }
                val exerciseResponse = client.readRecords(
                    ReadRecordsRequest(
                        recordType = ExerciseSessionRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(start, end)
                    )
                )
                exercises = exerciseResponse.records.map { record ->
                    val minutes = Duration.between(record.startTime, record.endTime).toMinutes().toInt().coerceAtLeast(1)
                    val (title, activityId) = when (record.exerciseType) {
                        ExerciseSessionRecord.EXERCISE_TYPE_BIKING -> "Bicicleta" to "bicicleta"
                        ExerciseSessionRecord.EXERCISE_TYPE_WALKING -> "Caminar" to "caminar"
                        ExerciseSessionRecord.EXERCISE_TYPE_RUNNING -> "Ejercicio" to "ejercicio"
                        ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING -> "Ejercicio" to "ejercicio"
                        else -> "Ejercicio" to "ejercicio"
                    }
                    HealthExercise(
                        title = title,
                        minutes = minutes,
                        activityId = activityId,
                        detail = "${record.exerciseType} · $minutes min"
                    )
                }.sortedByDescending { it.minutes }
                status = "Datos de hoy leídos. Confirma lo que quieras registrar."
            } catch (e: Exception) {
                status = "No se pudo leer Health Connect: ${e.message ?: "error desconocido"}"
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (granted.containsAll(permissions)) {
            status = "Permisos concedidos. Leyendo datos de hoy…"
            readHealth()
        } else {
            status = "No se concedieron los permisos. Puedes intentarlo de nuevo cuando quieras."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Text("Salud (Health Connect)", style = MaterialTheme.typography.titleLarge, color = RpgColors.Gold)
        Text(
            "Sugerencias opcionales desde Health Connect. Nada se registra automáticamente: tú confirmas cada actividad.",
            style = MaterialTheme.typography.bodySmall,
            color = RpgColors.Muted
        )
        Spacer(Modifier.height(10.dp))
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(status, style = MaterialTheme.typography.bodyMedium, color = RpgColors.Text)
                if (!available) {
                    Text(
                        "Health Connect no está disponible en este dispositivo o requiere Android 9+. " +
                            "Puedes seguir registrando actividades manualmente.",
                        style = MaterialTheme.typography.bodySmall,
                        color = RpgColors.Orange
                    )
                }
                RetroButton(
                    text = "Conectar Health Connect",
                    onClick = { permissionLauncher.launch(permissions) },
                    enabled = available,
                    modifier = Modifier.fillMaxWidth()
                )
                if (available) {
                    RetroOutlinedButton(
                        text = "Actualizar datos de hoy",
                        onClick = { readHealth() },
                        modifier = Modifier.fillMaxWidth(),
                        color = RpgColors.Cyan
                    )
                }
            }
        }

        val currentSteps = steps
        if (currentSteps != null) {
            SectionTitle("Pasos de hoy")
            RetroPanel(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("$currentSteps pasos detectados hoy", style = MaterialTheme.typography.titleSmall, color = RpgColors.Text)
                    val minutes = (currentSteps / 100).toInt().coerceAtLeast(1).coerceAtMost(240)
                    Text(
                        "Sugerencia: registrar una caminata de $minutes minutos (≈100 pasos por minuto).",
                        style = MaterialTheme.typography.bodySmall,
                        color = RpgColors.Muted
                    )
                    RetroButton(
                        text = "Registrar caminata ($minutes min)",
                        onClick = {
                            vm.logActivity(
                                "caminar", minutes, 1,
                                "Health Connect: $currentSteps pasos", "HEALTH"
                            ) { outcome = it }
                        },
                        enabled = currentSteps > 0,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (exercises.isNotEmpty()) {
            SectionTitle("Ejercicios de hoy")
            exercises.forEach { exercise ->
                RetroPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exercise.title, style = MaterialTheme.typography.titleSmall, color = RpgColors.Text)
                            Text(exercise.detail, style = MaterialTheme.typography.bodySmall, color = RpgColors.Muted)
                        }
                        RetroButton(
                            text = "Registrar",
                            onClick = {
                                vm.logActivity(
                                    exercise.activityId, exercise.minutes, 1,
                                    "Health Connect: sesión de ${exercise.minutes} min", "HEALTH"
                                ) { outcome = it }
                            }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        Spacer(Modifier.height(10.dp))
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Text(
                "RPG Life solo lee pasos y sesiones de ejercicio cuando tú lo pides. No sube nada a Internet " +
                    "por esta función y no registra actividades sin tu confirmación. Los datos se guardan localmente.",
                style = MaterialTheme.typography.bodySmall,
                color = RpgColors.Muted
            )
        }
        Spacer(Modifier.height(24.dp))
    }

    OutcomeDialog(outcome, onDismiss = { outcome = null }, onUndo = outcome?.logId?.takeIf { it > 0 }?.let { id ->
        { vm.deleteLog(id) { outcome = it } }
    })
}
