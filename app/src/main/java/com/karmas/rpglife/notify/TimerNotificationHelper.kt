package com.karmas.rpglife.notify

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.karmas.rpglife.MainActivity
import com.karmas.rpglife.R
import com.karmas.rpglife.RpgLifeApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object TimerNotificationHelper {
    const val CHANNEL_ID = "rpg_life_timer"
    const val NOTIFICATION_ID = 1002
    const val ACTION_TOGGLE = "com.karmas.rpglife.action.TIMER_TOGGLE"
    const val ACTION_FINISH = "com.karmas.rpglife.action.TIMER_FINISH"
    const val ACTION_CANCEL = "com.karmas.rpglife.action.TIMER_CANCEL"
    const val ACTION_OPEN_TIMER = "com.karmas.rpglife.action.OPEN_TIMER"

    suspend fun update(context: Context) {
        withContext(Dispatchers.IO) {
            val app = context.applicationContext as? RpgLifeApp ?: return@withContext
            val manager = NotificationManagerCompat.from(context)
            val timer = app.repository.getTimerOnce()
            if (timer == null) {
                manager.cancel(NOTIFICATION_ID)
                return@withContext
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) return@withContext
            val activityName = app.repository.getActivityName(timer.activityId) ?: "Actividad"
            val openIntent = Intent(context, MainActivity::class.java).apply {
                action = ACTION_OPEN_TIMER
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context, 1, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher)
                .setContentTitle("Modo concentración · $activityName")
                .setContentText(if (timer.running) "Temporizador en curso. Puedes cerrar la app." else "Temporizador en pausa.")
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
                .setContentIntent(openPending)
                .addAction(0, if (timer.running) "Pausar" else "Reanudar", broadcast(context, ACTION_TOGGLE, 2))
                .addAction(0, "Terminar", broadcast(context, ACTION_FINISH, 3))
                .addAction(0, "Cancelar", broadcast(context, ACTION_CANCEL, 4))
                .build()
            try {
                manager.notify(NOTIFICATION_ID, notification)
            } catch (_: SecurityException) {
            }
        }
    }

    private fun broadcast(context: Context, action: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, TimerActionReceiver::class.java).apply { this.action = action }
        return PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
