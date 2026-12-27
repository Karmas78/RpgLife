package com.karmas.rpglife

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.karmas.rpglife.ui.GameViewModel
import com.karmas.rpglife.ui.components.PixelSprite
import com.karmas.rpglife.ui.components.RetroOutlinedButton
import com.karmas.rpglife.ui.screens.*
import com.karmas.rpglife.ui.theme.RpgColors
import com.karmas.rpglife.ui.theme.RpgLifeTheme

class MainActivity : ComponentActivity() {
    private val pendingNav = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingNav.value = resolveTarget(intent)
        setContent {
            RpgLifeTheme {
                RpgLifeRoot(pendingNav)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingNav.value = resolveTarget(intent)
    }

    private fun resolveTarget(intent: Intent?): String? {
        if (intent == null) return null
        return when (intent.action) {
            "com.karmas.rpglife.action.OPEN_ACTIVITIES" -> "activities"
            "com.karmas.rpglife.action.OPEN_TIMER" -> "timer"
            "com.karmas.rpglife.action.OPEN_QUESTS" -> "quests"
            "com.karmas.rpglife.action.OPEN_STATS" -> "stats"
            "com.karmas.rpglife.action.OPEN_HOME" -> "home"
            else -> intent.getStringExtra("open_target")?.takeIf { it.isNotBlank() }
        }
    }
}

@Composable
fun RpgLifeRoot(pendingNav: MutableState<String?>) {
    val vm: GameViewModel = viewModel()
    val character by vm.character.collectAsStateWithLifecycle()
    if (character == null) {
        CreateCharacterScreen(vm)
    } else {
        MainNavigation(vm, pendingNav)
    }
}

private data class TabInfo(val route: String, val label: String, val icon: Int)

/**
 * Navegación por estado (sin NavController): evita que el botón Inicio quede
 * atrapado en un back stack restaurado y garantiza que siempre responda.
 */
@Composable
fun MainNavigation(vm: GameViewModel, pendingNav: MutableState<String?>) {
    var tab by rememberSaveable { mutableStateOf("home") }
    var sub by rememberSaveable { mutableStateOf<String?>(null) }
    var timerActivityId by rememberSaveable { mutableStateOf<String?>(null) }
    val stateHolder = rememberSaveableStateHolder()

    val requested by pendingNav
    LaunchedEffect(requested) {
        val request = requested ?: return@LaunchedEffect
        when (request) {
            "activities" -> {
                tab = "activities"; sub = null; timerActivityId = null
            }
            "quests" -> {
                tab = "quests"; sub = null; timerActivityId = null
            }
            "home" -> {
                tab = "home"; sub = null; timerActivityId = null
            }
            "stats" -> {
                tab = "more"; sub = "stats"; timerActivityId = null
            }
            "updates" -> {
                tab = "more"; sub = "updates"; timerActivityId = null
            }
            "diary" -> {
                tab = "more"; sub = "diary"; timerActivityId = null
            }
            "health" -> {
                tab = "more"; sub = "health"; timerActivityId = null
            }
            "timer" -> {
                val activeTimer = vm.timer.value
                if (activeTimer != null) {
                    timerActivityId = activeTimer.activityId
                    sub = null
                } else {
                    tab = "activities"; sub = null; timerActivityId = null
                }
            }
        }
        pendingNav.value = null
    }

    val tabs = listOf(
        TabInfo("home", "Inicio", R.drawable.ic_tab_home),
        TabInfo("quests", "Misiones", R.drawable.ic_tab_quests),
        TabInfo("activities", "Actividades", R.drawable.ic_tab_activities),
        TabInfo("character", "Personaje", R.drawable.ic_tab_character),
        TabInfo("more", "Más", R.drawable.ic_tab_more)
    )

    BackHandler(enabled = timerActivityId != null) { timerActivityId = null }
    BackHandler(enabled = timerActivityId == null && sub != null) { sub = null }
    BackHandler(enabled = timerActivityId == null && sub == null && tab != "home") { tab = "home" }

    Scaffold(
        containerColor = RpgColors.Background,
        topBar = {
            if (timerActivityId == null && sub != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RpgColors.Panel)
                        .border(1.dp, RpgColors.GoldDim)
                        .padding(8.dp)
                ) {
                    RetroOutlinedButton(
                        text = "< Volver",
                        onClick = { sub = null }
                    )
                }
            }
        },
        bottomBar = {
            if (timerActivityId == null && sub == null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RpgColors.Panel)
                        .border(1.dp, RpgColors.GoldDim)
                ) {
                    tabs.forEach { item ->
                        val selected = tab == item.route
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (selected) RpgColors.Panel2 else RpgColors.Panel)
                                .clickable {
                                    timerActivityId = null
                                    sub = null
                                    tab = item.route
                                }
                                .padding(vertical = 8.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PixelSprite(resId = item.icon, modifier = Modifier.size(28.dp), contentDescription = item.label)
                            Text(
                                item.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) RpgColors.Gold else RpgColors.Muted
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val activeTimer = timerActivityId
            val activeSub = sub
            when {
                activeTimer != null -> {
                    TimerScreen(
                        vm = vm,
                        activityId = activeTimer,
                        onBack = { timerActivityId = null }
                    )
                }
                activeSub != null -> {
                    stateHolder.SaveableStateProvider("sub-$activeSub") {
                        when (activeSub) {
                            "skills" -> SkillsScreen(vm)
                            "inventory" -> InventoryScreen(vm)
                            "achievements" -> AchievementsScreen(vm)
                            "history" -> HistoryScreen(vm)
                            "stats" -> StatsScreen(vm)
                            "diary" -> DiaryScreen(vm)
                            "health" -> HealthScreen(vm)
                            "library" -> LibraryScreen(vm)
                            "settings" -> SettingsScreen(vm)
                            "updates" -> UpdatesScreen(vm)
                            else -> MoreScreenPlaceholder()
                        }
                    }
                }
                else -> {
                    stateHolder.SaveableStateProvider("tab-$tab") {
                        when (tab) {
                            "home" -> HomeScreen(
                                vm = vm,
                                onOpenActivities = { tab = "activities" },
                                onOpenQuests = { tab = "quests" },
                                onOpenStats = { tab = "more"; sub = "stats" },
                                onOpenCharacter = { tab = "character" },
                                onOpenLibrary = { tab = "more"; sub = "library" },
                                onContinueTimer = { id -> timerActivityId = id }
                            )
                            "quests" -> QuestsScreen(vm)
                            "activities" -> ActivitiesScreen(
                                vm = vm,
                                onOpenTimer = { id -> timerActivityId = id }
                            )
                            "character" -> CharacterScreen(
                                vm = vm,
                                onOpenInventory = { sub = "inventory" }
                            )
                            else -> MoreScreen(
                                vm = vm,
                                onOpenSkills = { sub = "skills" },
                                onOpenInventory = { sub = "inventory" },
                                onOpenAchievements = { sub = "achievements" },
                                onOpenHistory = { sub = "history" },
                                onOpenStats = { sub = "stats" },
                                onOpenDiary = { sub = "diary" },
                                onOpenHealth = { sub = "health" },
                                onOpenLibrary = { sub = "library" },
                                onOpenSettings = { sub = "settings" },
                                onOpenUpdates = { sub = "updates" }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreScreenPlaceholder() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Sección no encontrada", style = MaterialTheme.typography.bodyLarge, color = RpgColors.Muted)
    }
}
