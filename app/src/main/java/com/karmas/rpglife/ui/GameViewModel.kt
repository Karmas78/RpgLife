package com.karmas.rpglife.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.karmas.rpglife.RpgLifeApp
import com.karmas.rpglife.data.*
import com.karmas.rpglife.notify.ReminderScheduler
import com.karmas.rpglife.notify.TimerNotificationHelper
import com.karmas.rpglife.settings.DEFAULT_UPDATE_URL
import com.karmas.rpglife.settings.IfThenPlan
import com.karmas.rpglife.settings.PlansCodec
import com.karmas.rpglife.settings.ReminderSettings
import com.karmas.rpglife.settings.SettingsKeys
import com.karmas.rpglife.settings.dataStore
import com.karmas.rpglife.update.UpdateManager
import com.karmas.rpglife.widget.WidgetUpdater
import com.karmas.rpglife.update.UpdateState
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as RpgLifeApp).repository
    private val appContext = application.applicationContext

    val character = repo.character.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val skills = repo.skills.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val activities = repo.activities.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val logs = repo.logs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val quests = repo.quests.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val questProgress = repo.questProgress.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val inventory = repo.inventory.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val achievements = repo.achievements.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val books = repo.books.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val audiobooks = repo.audiobooks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val games = repo.games.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val courses = repo.courses.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val transactions = repo.transactions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val levelHistory = repo.levelHistory.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val timer = repo.timer.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val reminderSettings = appContext.dataStore.data
        .map { prefs ->
            ReminderSettings(
                enabled = prefs[SettingsKeys.REMINDER_ENABLED] ?: false,
                hour = prefs[SettingsKeys.REMINDER_HOUR] ?: 20,
                minute = prefs[SettingsKeys.REMINDER_MINUTE] ?: 0
            )
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ReminderSettings())

    val restDays = appContext.dataStore.data
        .map { prefs ->
            (prefs[SettingsKeys.REST_DAYS] ?: emptySet())
                .mapNotNull { it.toLongOrNull() }
                .map { LocalDate.ofEpochDay(it) }
                .toSet()
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val ifThenPlans = appContext.dataStore.data
        .map { prefs -> PlansCodec.decode(prefs[SettingsKeys.IF_THEN_PLANS]) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val soundEnabled = appContext.dataStore.data
        .map { prefs -> prefs[SettingsKeys.SOUND_ENABLED] ?: true }
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val lastAutoBackup = appContext.dataStore.data
        .map { prefs -> prefs[SettingsKeys.LAST_AUTO_BACKUP] ?: 0L }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0L)

    private val updateManager = UpdateManager(appContext)
    private val _updateState = MutableStateFlow(UpdateState())
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()
    val updateUrl = appContext.dataStore.data
        .map { it[SettingsKeys.UPDATE_URL] ?: DEFAULT_UPDATE_URL }
        .stateIn(viewModelScope, SharingStarted.Eagerly, DEFAULT_UPDATE_URL)

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            maybeAutoBackup()
        }
        viewModelScope.launch { soundEnabled.collect { SoundHelper.enabled = it } }
        viewModelScope.launch { repo.timer.collect { TimerNotificationHelper.update(appContext) } }
        viewModelScope.launch {
            combine(character, logs) { c, l -> c to l }.collect { (c, l) ->
                WidgetUpdater.update(appContext, c, l)
            }
        }
        val (code, name) = updateManager.currentVersion()
        _updateState.update { it.copy(currentVersionCode = code, currentVersionName = name) }
        checkForUpdates(silent = true)
    }

    private suspend fun maybeAutoBackup() {
        val last = appContext.dataStore.data.first()[SettingsKeys.LAST_AUTO_BACKUP] ?: 0L
        val weekMs = 7L * 24L * 3600L * 1000L
        if (System.currentTimeMillis() - last >= weekMs) {
            try {
                repo.createAutoBackup(appContext)
                appContext.dataStore.edit { it[SettingsKeys.LAST_AUTO_BACKUP] = System.currentTimeMillis() }
            } catch (_: Exception) {
            }
        }
    }

    fun refreshPeriodicQuests() {
        viewModelScope.launch { repo.ensurePeriodicQuests() }
    }

    fun createCharacter(name: String, characterClass: String, appearance: Int) {
        viewModelScope.launch { repo.createCharacter(name, characterClass, appearance) }
    }

    fun setAppearance(index: Int) {
        viewModelScope.launch { repo.setAppearance(index) }
    }

    fun logActivity(
        activityId: String, minutes: Int, quantity: Int, note: String,
        source: String = "MANUAL", onResult: (GameOutcome) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repo.logActivity(activityId, minutes, quantity, note, source)
            onResult(result)
        }
    }

    fun toggleRestDay(date: LocalDate = LocalDate.now()) {
        viewModelScope.launch {
            appContext.dataStore.edit { prefs ->
                val current = prefs[SettingsKeys.REST_DAYS] ?: emptySet()
                val key = date.toEpochDay().toString()
                prefs[SettingsKeys.REST_DAYS] = if (key in current) current - key else current + key
            }
        }
    }

    fun savePlan(plan: IfThenPlan) {
        viewModelScope.launch {
            appContext.dataStore.edit { prefs ->
                val current = PlansCodec.decode(prefs[SettingsKeys.IF_THEN_PLANS])
                val updated = current.filter { it.id != plan.id } + plan
                prefs[SettingsKeys.IF_THEN_PLANS] = PlansCodec.encode(updated)
            }
        }
    }

    fun deletePlan(planId: String) {
        viewModelScope.launch {
            appContext.dataStore.edit { prefs ->
                val current = PlansCodec.decode(prefs[SettingsKeys.IF_THEN_PLANS])
                prefs[SettingsKeys.IF_THEN_PLANS] = PlansCodec.encode(current.filter { it.id != planId })
            }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            appContext.dataStore.edit { prefs -> prefs[SettingsKeys.SOUND_ENABLED] = enabled }
        }
    }

    fun updateLogNote(logId: Long, note: String) {
        viewModelScope.launch { repo.updateLogNote(logId, note) }
    }

    fun rebirth(onResult: (GameOutcome) -> Unit = {}) {
        viewModelScope.launch { onResult(repo.rebirth()) }
    }

    fun deleteLog(logId: Long, onResult: (GameOutcome) -> Unit = {}) {
        viewModelScope.launch { onResult(repo.deleteLog(logId)) }
    }

    fun startChallenge(
        templateId: String, name: String, description: String, category: String,
        matchCategory: String?, matchSkillId: String?, targetSessions: Int, rewardXp: Int
    ) {
        viewModelScope.launch {
            repo.startChallenge(templateId, name, description, category, matchCategory, matchSkillId, targetSessions, rewardXp)
        }
    }

    fun saveCustomActivity(
        name: String, description: String, category: String, skillId: String,
        modality: String, baseXp: Int, xpPerUnit: Int, dailyLimitXp: Int?
    ) {
        viewModelScope.launch { repo.saveCustomActivity(name, description, category, skillId, modality, baseXp, xpPerUnit, dailyLimitXp) }
    }

    fun createCustomQuest(
        name: String, description: String, category: String, conditionType: String,
        matchCategory: String?, targetSessions: Int, targetMinutes: Int, rewardXp: Int
    ) {
        viewModelScope.launch {
            repo.createCustomQuest(name, description, category, conditionType, matchCategory, targetSessions, targetMinutes, rewardXp)
        }
    }

    fun deleteCustomQuest(quest: QuestEntity) {
        viewModelScope.launch { repo.deleteCustomQuest(quest) }
    }

    fun equipItem(itemId: String) { viewModelScope.launch { repo.equipItem(itemId) } }
    fun unequipItem(itemId: String) { viewModelScope.launch { repo.unequipItem(itemId) } }

    fun startTimer(activityId: String) { viewModelScope.launch { repo.startTimer(activityId) } }
    fun pauseTimer() { viewModelScope.launch { repo.pauseTimer() } }
    fun resumeTimer() { viewModelScope.launch { repo.resumeTimer() } }
    fun cancelTimer() { viewModelScope.launch { repo.cancelTimer() } }
    fun finishTimer(note: String, onResult: (GameOutcome) -> Unit) {
        viewModelScope.launch { onResult(repo.finishTimer(note)) }
    }

    fun addBook(title: String, author: String, totalPages: Int, notes: String) { viewModelScope.launch { repo.addBook(title, author, totalPages, notes) } }
    fun updateBook(book: BookEntity) { viewModelScope.launch { repo.updateBook(book) } }
    fun deleteBook(book: BookEntity) { viewModelScope.launch { repo.deleteBook(book) } }
    fun completeBook(id: Long, onResult: (GameOutcome) -> Unit) { viewModelScope.launch { onResult(repo.completeBook(id)) } }

    fun addAudiobook(title: String, totalMinutes: Int) { viewModelScope.launch { repo.addAudiobook(title, totalMinutes) } }
    fun updateAudiobook(item: AudiobookEntity) { viewModelScope.launch { repo.updateAudiobook(item) } }
    fun deleteAudiobook(item: AudiobookEntity) { viewModelScope.launch { repo.deleteAudiobook(item) } }
    fun completeAudiobook(id: Long, onResult: (GameOutcome) -> Unit) { viewModelScope.launch { onResult(repo.completeAudiobook(id)) } }

    fun addGame(title: String, platform: String, notes: String) { viewModelScope.launch { repo.addGame(title, platform, notes) } }
    fun updateGame(game: GameEntity) { viewModelScope.launch { repo.updateGame(game) } }
    fun deleteGame(game: GameEntity) { viewModelScope.launch { repo.deleteGame(game) } }
    fun completeGame(id: Long, onResult: (GameOutcome) -> Unit) { viewModelScope.launch { onResult(repo.completeGame(id)) } }

    fun addCourse(title: String, description: String) { viewModelScope.launch { repo.addCourse(title, description) } }
    fun updateCourse(course: CourseEntity) { viewModelScope.launch { repo.updateCourse(course) } }
    fun deleteCourse(course: CourseEntity) { viewModelScope.launch { repo.deleteCourse(course) } }
    fun completeCourse(id: Long, onResult: (GameOutcome) -> Unit) { viewModelScope.launch { onResult(repo.completeCourse(id)) } }

    fun updateReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            val h = hour.coerceIn(0, 23)
            val m = minute.coerceIn(0, 59)
            appContext.dataStore.edit { prefs ->
                prefs[SettingsKeys.REMINDER_ENABLED] = enabled
                prefs[SettingsKeys.REMINDER_HOUR] = h
                prefs[SettingsKeys.REMINDER_MINUTE] = m
            }
            if (enabled) ReminderScheduler.scheduleNext(appContext, h, m) else ReminderScheduler.cancel(appContext)
        }
    }

    fun exportBackup(uri: Uri, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                try {
                    val json = repo.exportJson()
                    appContext.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                        out.flush()
                    } ?: return@withContext false
                    true
                } catch (e: Exception) {
                    false
                }
            }
            onResult(ok)
        }
    }

    fun checkBackup(json: String, onResult: (ImportCheck) -> Unit) {
        viewModelScope.launch { onResult(repo.validateBackup(json)) }
    }

    fun importBackup(json: String, onResult: (ImportResult) -> Unit) {
        viewModelScope.launch {
            val result = repo.importBackup(appContext, json)
            onResult(result)
        }
    }
    // ---------------- Actualizaciones ----------------
    fun setUpdateUrl(url: String) {
        viewModelScope.launch {
            appContext.dataStore.edit { it[SettingsKeys.UPDATE_URL] = url.trim() }
        }
    }

    fun checkForUpdates(silent: Boolean = false, urlOverride: String? = null) {
        viewModelScope.launch {
            val current = _updateState.value
            if (current.checking || current.downloading) return@launch
            val (code, name) = updateManager.currentVersion()
            val target = (urlOverride ?: updateUrl.value).trim().ifBlank { DEFAULT_UPDATE_URL }
            _updateState.update {
                it.copy(
                    currentVersionCode = code, currentVersionName = name, checking = true,
                    error = null, message = if (silent) it.message else "Buscando actualizaciones…"
                )
            }
            updateManager.fetchManifest(target)
                .onSuccess { info ->
                    val available = info.versionCode > code
                    _updateState.update {
                        it.copy(
                            checking = false, latest = info, available = available,
                            message = if (available) "Nueva versión ${info.versionName} disponible (tienes $name)."
                            else "Ya tienes la última versión disponible ($name).",
                            error = null
                        )
                    }
                }
                .onFailure { e ->
                    _updateState.update {
                        it.copy(
                            checking = false, message = if (silent) it.message else null,
                            error = if (silent) null else "No se pudo buscar actualización: ${e.message ?: "sin conexión"}"
                        )
                    }
                }
        }
    }

    fun downloadUpdate() {
        val state = _updateState.value
        val info = state.latest
        if (info == null || !state.available) {
            _updateState.update { it.copy(message = "No hay una actualización disponible.", error = null) }
            return
        }
        viewModelScope.launch {
            if (_updateState.value.downloading) return@launch
            _updateState.update {
                it.copy(downloading = true, progress = 0f, error = null, message = "Descargando versión ${info.versionName}…")
            }
            updateManager.downloadApk(info) { progress ->
                _updateState.update { it.copy(progress = progress) }
            }.onSuccess { file ->
                _updateState.update {
                    it.copy(
                        downloading = false, progress = 1f, downloadedFile = file.absolutePath,
                        message = "Descarga completada. Se verificó el archivo; abriendo el instalador…", error = null
                    )
                }
                installDownloadedUpdate()
            }.onFailure { e ->
                _updateState.update {
                    it.copy(downloading = false, error = "Error al descargar: ${e.message}")
                }
            }
        }
    }

    fun installDownloadedUpdate() {
        val path = _updateState.value.downloadedFile
        if (path == null) {
            _updateState.update { it.copy(message = "Primero descarga la actualización.", error = null) }
            return
        }
        val file = File(path)
        if (!file.exists()) {
            _updateState.update { it.copy(downloadedFile = null, error = "El archivo descargado ya no existe. Vuelve a descargarlo.") }
            return
        }
        if (!updateManager.canInstallPackages()) {
            _updateState.update {
                it.copy(
                    message = "Activa «Instalar apps desconocidas» para RPG Life, vuelve a la app y pulsa Instalar actualización.",
                    error = null
                )
            }
            updateManager.openInstallPermissionSettings()
            return
        }
        updateManager.installApk(file)
            .onSuccess {
                _updateState.update { it.copy(message = "Se abrió el instalador del sistema. Confirma la actualización.", error = null) }
            }
            .onFailure { e ->
                _updateState.update { it.copy(error = "No se pudo abrir el instalador: ${e.message}") }
            }
    }

    fun openInstallPermissionSettings() {
        updateManager.openInstallPermissionSettings()
    }
}
