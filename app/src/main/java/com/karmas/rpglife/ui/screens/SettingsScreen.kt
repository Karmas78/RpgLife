package com.karmas.rpglife.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.RetroButton
import com.karmas.rpglife.ui.components.RetroOutlinedButton
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.RetroTextField
import com.karmas.rpglife.ui.components.RpgDialog
import com.karmas.rpglife.ui.components.SectionTitle
import com.karmas.rpglife.ui.components.parseNumber
import com.karmas.rpglife.ui.theme.RpgColors

@Composable
fun SettingsScreen(vm: GameViewModel) {
    val context = LocalContext.current
    val reminder by vm.reminderSettings.collectAsStateWithLifecycle()
    val soundEnabled by vm.soundEnabled.collectAsStateWithLifecycle()
    val updateState by vm.updateState.collectAsStateWithLifecycle()
    val lastAutoBackup by vm.lastAutoBackup.collectAsStateWithLifecycle()
    var hourText by remember { mutableStateOf(reminder.hour.toString()) }
    var minuteText by remember { mutableStateOf(reminder.minute.toString()) }
    var message by remember { mutableStateOf("") }
    var pendingImport by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(reminder.hour, reminder.minute) {
        hourText = reminder.hour.toString()
        minuteText = reminder.minute.toString()
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            vm.updateReminder(true, parseNumber(hourText, 20), parseNumber(minuteText, 0))
            message = "Recordatorio activado"
        } else {
            message = "Permiso de notificaciones denegado. Puedes activarlo desde los ajustes del sistema."
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            vm.exportBackup(uri) { ok ->
                message = if (ok) "Respaldo exportado correctamente." else "No se pudo exportar el respaldo."
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val text = try {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            } catch (e: Exception) {
                null
            }
            if (text == null) {
                message = "No se pudo leer el archivo seleccionado."
            } else {
                vm.checkBackup(text) { check ->
                    if (check.valid) {
                        pendingImport = text to check.summary
                    } else {
                        message = check.error ?: "Respaldo inválido."
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        SectionTitle("Recordatorios discretos")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Recordatorio diario", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Recordatorio inteligente: máximo un aviso silencioso al día y solo si llevas 2 días o más sin registrar.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(
                        checked = reminder.enabled,
                        onCheckedChange = { enabled ->
                            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                vm.updateReminder(enabled, parseNumber(hourText, 20), parseNumber(minuteText, 0))
                                message = if (enabled) "Recordatorio activado" else "Recordatorio desactivado"
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = RpgColors.Ink,
                            checkedTrackColor = RpgColors.Gold,
                            uncheckedThumbColor = RpgColors.Muted,
                            uncheckedTrackColor = RpgColors.Panel3
                        )
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RetroTextField(hourText, { hourText = it.filter(Char::isDigit).take(2) }, "Hora (0-23)", Modifier.weight(1f))
                    RetroTextField(minuteText, { minuteText = it.filter(Char::isDigit).take(2) }, "Minuto (0-59)", Modifier.weight(1f))
                }
                RetroOutlinedButton(
                    "Guardar hora",
                    onClick = {
                        val h = parseNumber(hourText, 20).coerceIn(0, 23)
                        val m = parseNumber(minuteText, 0).coerceIn(0, 59)
                        hourText = h.toString()
                        minuteText = m.toString()
                        vm.updateReminder(reminder.enabled, h, m)
                        message = "Hora del recordatorio guardada: %02d:%02d".format(h, m)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        SectionTitle("Sonidos")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Sonidos al subir de nivel y completar misiones", style = MaterialTheme.typography.bodyLarge)
                    Text("Efectos chiptune cortos. Puedes silenciarlos en cualquier momento.", style = MaterialTheme.typography.bodySmall)
                }
                Switch(
                    checked = soundEnabled,
                    onCheckedChange = { vm.setSoundEnabled(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = RpgColors.Ink,
                        checkedTrackColor = RpgColors.Gold,
                        uncheckedThumbColor = RpgColors.Muted,
                        uncheckedTrackColor = RpgColors.Panel3
                    )
                )
            }
        }

        SectionTitle("Respaldo de progreso")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Cada semana, al abrir la app, se crea automáticamente un respaldo local (se conservan los últimos 4). " +
                        "También puedes exportar todo tu progreso a un archivo JSON versionado. Al importar, se crea " +
                        "otra copia de seguridad previa en el almacenamiento de la aplicación.",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Último respaldo automático: " + if (lastAutoBackup > 0L) com.karmas.rpglife.ui.components.formatDateTime(lastAutoBackup) else "pendiente (se hará al abrir la app)",
                    style = MaterialTheme.typography.labelMedium,
                    color = RpgColors.Muted
                )
                RetroButton(
                    "Exportar respaldo",
                    onClick = { exportLauncher.launch("rpg-life-backup.json") },
                    modifier = Modifier.fillMaxWidth()
                )
                RetroOutlinedButton(
                    "Importar respaldo",
                    onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = Modifier.fillMaxWidth(),
                    color = RpgColors.Cyan
                )
            }
        }

        if (message.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            RetroPanel(modifier = Modifier.fillMaxWidth(), borderColor = RpgColors.Cyan) {
                Text(message, style = MaterialTheme.typography.bodyMedium, color = RpgColors.Text)
            }
        }

        SectionTitle("Privacidad y uso")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Text(
                "RPG Life funciona sin conexión. No requiere registro, no usa servidores, no incluye publicidad " +
                    "ni analítica, y toda tu información se guarda localmente en este dispositivo. " +
                    "No se pierde XP por inactividad, descanso o días sin actividades.",
                style = MaterialTheme.typography.bodySmall,
                color = RpgColors.Muted
            )
        }

        SectionTitle("Guía rápida")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("• Actividad: Actividades → elegir → «Registrar» (1 minuto ya cuenta) o «Temporizador».", style = MaterialTheme.typography.bodySmall)
                Text("• Libro, audiolibro, juego o curso: Más → Biblioteca → «+ Nuevo» y luego «Marcar terminado» / «Marcar completado».", style = MaterialTheme.typography.bodySmall)
                Text("• Misiones diarias y semanales: se renuevan solas y avanzan al registrar actividades o terminar elementos de la biblioteca.", style = MaterialTheme.typography.bodySmall)
                Text("• Profesiones: cambias automáticamente a los niveles 10, 30 y 70; al 99 puedes renacer en Personaje (y repetir).", style = MaterialTheme.typography.bodySmall)
                Text("• Estadísticas y minutos: Más → Estadísticas; el historial está en Más → Historial y las notas del día en Más → Diario de aventuras.", style = MaterialTheme.typography.bodySmall)
            }
        }

        SectionTitle("Acerca de")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text("RPG Life ${updateState.currentVersionName.ifBlank { "1.5" }}", style = MaterialTheme.typography.titleSmall, color = RpgColors.Text)
                Text(
                    "Tu progreso real convertido en una aventura RPG retro de 16 bits. " +
                        "Android nativo · Kotlin · Jetpack Compose · Room · datos locales.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        SectionTitle("Créditos gráficos")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(
                    "Personajes y retratos: arte de Charles Gabriel, compilado por Jorhlok " +
                        "(OpenGameArt.org), bajo licencia CC-BY 3.0. " +
                        "Art by Charles Gabriel. Commissioned by OpenGameArt.org (http://opengameart.org).",
                    style = MaterialTheme.typography.bodySmall,
                    color = RpgColors.Muted
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Iconos de la interfaz: RPG Icon Mega-Pack de DesignClarity, bajo licencia CC0 1.0 Universal " +
                        "(dominio público). Fondo de escena, aldeas, capas de evolución, sonidos e icono de la app: " +
                        "recursos originales de RPG Life. Tipografías: Press Start 2P y VT323 (Google Fonts).",
                    style = MaterialTheme.typography.bodySmall,
                    color = RpgColors.Muted
                )
            }
        }
        Spacer(Modifier.height(20.dp))
    }

    pendingImport?.let { (text, summary) ->
        RpgDialog(title = "Confirmar importación", onDismiss = { pendingImport = null }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Se reemplazarán tus datos actuales por el contenido del respaldo.", style = MaterialTheme.typography.bodyMedium)
                Text(summary, style = MaterialTheme.typography.bodySmall, color = RpgColors.Gold)
                Text("Antes de sobrescribir se guardará una copia de seguridad interna.", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RetroOutlinedButton("Cancelar", onClick = { pendingImport = null }, modifier = Modifier.weight(1f))
                    RetroButton(
                        "Importar",
                        onClick = {
                            val content = text
                            pendingImport = null
                            vm.importBackup(content) { result -> message = result.message }
                        },
                        modifier = Modifier.weight(1f),
                        color = RpgColors.Red,
                        textColor = RpgColors.Text
                    )
                }
            }
        }
    }
}
