package com.karmas.rpglife.notify

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.karmas.rpglife.RpgLifeApp
import com.karmas.rpglife.settings.SettingsKeys
import com.karmas.rpglife.settings.dataStore
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

class ReminderWorker(private val appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val prefs = appContext.dataStore.data.first()
        if (prefs[SettingsKeys.REMINDER_ENABLED] != true) return Result.success()
        // Recordatorio inteligente: máximo un aviso al día y solo si llevas 2 días o más sin registrar.
        val app = appContext as? RpgLifeApp
        val lastLog = app?.repository?.getLastLogTime()
        val daysWithout = if (lastLog == null) 999L else {
            val zone = ZoneId.systemDefault()
            val lastDate = Instant.ofEpochMilli(lastLog).atZone(zone).toLocalDate()
            ChronoUnit.DAYS.between(lastDate, LocalDate.now(zone))
        }
        if (daysWithout >= 2) NotificationHelper.showReminder(appContext)
        val hour = prefs[SettingsKeys.REMINDER_HOUR] ?: 20
        val minute = prefs[SettingsKeys.REMINDER_MINUTE] ?: 0
        ReminderScheduler.scheduleNext(appContext, hour, minute)
        return Result.success()
    }
}
