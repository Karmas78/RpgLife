package com.karmas.rpglife.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rpg_life_settings")

object SettingsKeys {
    val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
    val REMINDER_HOUR = intPreferencesKey("reminder_hour")
    val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
    val UPDATE_URL = stringPreferencesKey("update_url")
    val REST_DAYS = stringSetPreferencesKey("rest_days")
    val IF_THEN_PLANS = stringPreferencesKey("if_then_plans")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val LAST_AUTO_BACKUP = longPreferencesKey("last_auto_backup")
}

const val DEFAULT_UPDATE_URL = "https://github.com/Karmas78/RpgLife/releases/latest/download/update.json"

data class ReminderSettings(val enabled: Boolean = false, val hour: Int = 20, val minute: Int = 0)

data class IfThenPlan(
    val id: String,
    val activityId: String,
    val activityName: String,
    val cue: String,
    val startHour: Int,
    val endHour: Int,
    val minutes: Int = 10
)
