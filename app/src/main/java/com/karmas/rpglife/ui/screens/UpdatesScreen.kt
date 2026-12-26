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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.RetroButton
import com.karmas.rpglife.ui.components.RetroOutlinedButton
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.components.RetroTextField
import com.karmas.rpglife.ui.components.SectionTitle
import com.karmas.rpglife.ui.components.StatRow
import com.karmas.rpglife.ui.components.XpBar
import com.karmas.rpglife.ui.components.formatDateTime
import com.karmas.rpglife.ui.theme.RpgColors

@Composable
fun UpdatesScreen(vm: GameViewModel) {
    val state by vm.updateState.collectAsStateWithLifecycle()
    val savedUrl by vm.updateUrl.collectAsStateWithLifecycle()
    var urlText by remember { mutableStateOf(savedUrl) }

    LaunchedEffect(savedUrl) { urlText = savedUrl }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Text("Actualizaciones", style = MaterialTheme.typography.titleLarge, color = RpgColors.Gold)
        Text(
            "Actualiza RPG Life desde la misma app, sin cable ni transferencia manual del APK.",
            style = MaterialTheme.typography.bodySmall,
            color = RpgColors.Muted
        )
        Spacer(Modifier.height(10.dp))

        SectionTitle("Versión instalada")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column {
                StatRow("Versión", "${state.currentVersionName} (código ${state.currentVersionCode})")
                val latest = state.latest
                if (latest != null) {
                    StatRow("Última disponible", "${latest.versionName} (código ${latest.versionCode})")
                }
                if (state.available) {
                    Text(
                        "Hay una actualización lista para instalar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RpgColors.Green,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        state.latest?.notes?.takeIf { it.isNotBlank() }?.let { notes ->
            SectionTitle("Novedades")
            RetroPanel(modifier = Modifier.fillMaxWidth()) {
                Text(notes, style = MaterialTheme.typography.bodyMedium, color = RpgColors.Text)
            }
        }

        if (state.message != null) {
            Spacer(Modifier.height(8.dp))
            RetroPanel(modifier = Modifier.fillMaxWidth(), borderColor = RpgColors.Cyan) {
                Text(state.message!!, style = MaterialTheme.typography.bodyMedium, color = RpgColors.Text)
            }
        }
        if (state.error != null) {
            Spacer(Modifier.height(8.dp))
            RetroPanel(modifier = Modifier.fillMaxWidth(), borderColor = RpgColors.Red) {
                Text(state.error!!, style = MaterialTheme.typography.bodyMedium, color = ColorRedText)
            }
        }

        if (state.checking) {
            Spacer(Modifier.height(8.dp))
            Text("Buscando actualización…", style = MaterialTheme.typography.bodyMedium, color = RpgColors.Gold)
        }
        if (state.downloading) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Descargando APK: ${(state.progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                color = RpgColors.Gold
            )
            Spacer(Modifier.height(4.dp))
            XpBar(current = (state.progress * 100).toInt(), max = 100, color = RpgColors.Cyan, height = 14.dp)
        }

        Spacer(Modifier.height(14.dp))
        RetroButton(
            text = "Buscar actualización",
            onClick = {
                vm.setUpdateUrl(urlText)
                vm.checkForUpdates()
            },
            enabled = !state.checking && !state.downloading,
            modifier = Modifier.fillMaxWidth()
        )
        if (state.available) {
            Spacer(Modifier.height(8.dp))
            RetroButton(
                text = if (state.downloading) "Descargando…" else "Descargar e instalar",
                onClick = { vm.downloadUpdate() },
                enabled = !state.downloading && !state.checking,
                color = RpgColors.Green,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (state.downloadedFile != null) {
            Spacer(Modifier.height(8.dp))
            RetroOutlinedButton(
                text = "Instalar actualización descargada",
                onClick = { vm.installDownloadedUpdate() },
                modifier = Modifier.fillMaxWidth(),
                color = RpgColors.Green
            )
            Spacer(Modifier.height(8.dp))
            RetroOutlinedButton(
                text = "Abrir permisos de instalación",
                onClick = { vm.openInstallPermissionSettings() },
                modifier = Modifier.fillMaxWidth(),
                color = RpgColors.Cyan
            )
        }

        SectionTitle("Canal de actualizaciones")
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "El manifiesto JSON indica la última versión, la URL del APK y su huella SHA-256. " +
                        "Al instalar, Android pedirá permiso una vez para permitir «Instalar apps desconocidas» a RPG Life. " +
                        "Tus datos se conservan porque la actualización se firma con la misma clave.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RpgColors.Muted
                )
                RetroTextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    label = "URL del manifiesto de actualización",
                    modifier = Modifier.fillMaxWidth()
                )
                RetroOutlinedButton(
                    text = "Guardar URL",
                    onClick = { vm.setUpdateUrl(urlText) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        RetroPanel(modifier = Modifier.fillMaxWidth()) {
            Text(
                "La descarga se hace por HTTPS desde el canal configurado (por defecto, el repositorio público " +
                    "de actualizaciones de RPG Life). Solo se instala un APK cuya huella SHA-256 coincida con la del manifiesto. " +
                    "El instalador del sistema muestra la versión nueva y pide confirmación.",
                style = MaterialTheme.typography.bodySmall,
                color = RpgColors.Muted
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

private val ColorRedText = androidx.compose.ui.graphics.Color(0xFFFF9B9B)
