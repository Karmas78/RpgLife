package com.karmas.rpglife.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karmas.rpglife.R
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.PixelSprite
import com.karmas.rpglife.ui.components.RetroPanel
import com.karmas.rpglife.ui.theme.RpgColors

@Composable
fun MoreScreen(
    vm: GameViewModel,
    onOpenSkills: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenDiary: () -> Unit,
    onOpenHealth: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenUpdates: () -> Unit
) {
    val updateState by vm.updateState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.checkForUpdates(silent = true) }
    val updateSubtitle = when {
        updateState.available -> "¡Nueva versión ${updateState.latest?.versionName} disponible! Toca para actualizar"
        updateState.checking -> "Buscando actualizaciones…"
        else -> "Versión ${updateState.currentVersionName.ifBlank { "actual" }} · actualizar sin cable"
    }
    val entries = listOf(
        Triple("Habilidades", "Niveles y progreso de tus siete habilidades", R.drawable.ic_skill_vitalidad) to onOpenSkills,
        Triple("Inventario", "Títulos, cosméticos, medallas y reliquias", R.drawable.ic_backpack) to onOpenInventory,
        Triple("Logros", "Objetivos verificables y recompensas", R.drawable.ic_achievement) to onOpenAchievements,
        Triple("Historial", "Actividades, XP y niveles anteriores", R.drawable.ic_quest) to onOpenHistory,
        Triple("Estadísticas", "Gráficos, calendario y resumen", R.drawable.ic_star) to onOpenStats,
        Triple("Diario de aventuras", "Notas de tus actividades, día a día", R.drawable.ic_tab_quests) to onOpenDiary,
        Triple("Salud (Health Connect)", "Sugerencias de pasos y ejercicios", R.drawable.ic_skill_vitalidad) to onOpenHealth,
        Triple("Biblioteca", "Libros, audiolibros, juegos y cursos · cómo marcarlos terminados", R.drawable.ic_book) to onOpenLibrary,
        Triple("Configuración", "Recordatorios, respaldos y privacidad", R.drawable.ic_skill_disciplina) to onOpenSettings,
        Triple("Actualizaciones", updateSubtitle, R.drawable.ic_star) to onOpenUpdates
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RpgColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Más", style = MaterialTheme.typography.titleLarge, color = RpgColors.Gold)
        entries.forEach { (data, onClick) ->
            RetroPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClick() }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PixelSprite(resId = data.third, modifier = Modifier.size(38.dp), contentDescription = data.first)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(data.first, style = MaterialTheme.typography.titleSmall, color = RpgColors.Text)
                        Text(data.second, style = MaterialTheme.typography.bodySmall)
                    }
                    Text(">", style = MaterialTheme.typography.titleSmall, color = RpgColors.Gold)
                }
            }
        }
    }
}
