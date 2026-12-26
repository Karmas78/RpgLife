package com.karmas.rpglife.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.karmas.rpglife.MainActivity
import com.karmas.rpglife.R
import com.karmas.rpglife.data.ActivityLogEntity
import com.karmas.rpglife.data.CharacterEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class RpgLifeWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    companion object {
        private const val PREFS = "rpg_widget"

        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val name = prefs.getString("name", "RPG Life") ?: "RPG Life"
            val level = prefs.getInt("level", 1)
            val totalXp = prefs.getLong("totalXp", 0L)
            val minutes = prefs.getInt("todayMinutes", 0)
            val sessions = prefs.getInt("todaySessions", 0)
            val views = RemoteViews(context.packageName, R.layout.widget_rpg_life)
            views.setTextViewText(R.id.widget_title, "$name · Nv $level")
            views.setTextViewText(R.id.widget_subtitle, "Hoy: $minutes min · $sessions ses. · $totalXp XP")
            views.setOnClickPendingIntent(R.id.widget_root, openIntent(context, "com.karmas.rpglife.action.OPEN_HOME", 100))
            views.setOnClickPendingIntent(R.id.widget_action, openIntent(context, "com.karmas.rpglife.action.OPEN_ACTIVITIES", 101))
            manager.updateAppWidget(widgetId, views)
        }

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, RpgLifeWidgetProvider::class.java))
            ids.forEach { id -> updateWidget(context, manager, id) }
        }

        private fun openIntent(context: Context, action: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                this.action = action
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            return PendingIntent.getActivity(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}

object WidgetUpdater {
    fun update(context: Context, character: CharacterEntity?, logs: List<ActivityLogEntity>) {
        val prefs = context.getSharedPreferences("rpg_widget", Context.MODE_PRIVATE)
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val todayLogs = logs.filter { Instant.ofEpochMilli(it.loggedAt).atZone(zone).toLocalDate() == today }
        prefs.edit()
            .putString("name", character?.name ?: "RPG Life")
            .putInt("level", character?.level ?: 1)
            .putLong("totalXp", character?.totalXp ?: 0L)
            .putInt("todayMinutes", todayLogs.sumOf { it.durationMinutes })
            .putInt("todaySessions", todayLogs.size)
            .apply()
        RpgLifeWidgetProvider.updateAll(context)
    }
}
