package com.karmas.rpglife.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.karmas.rpglife.RpgLifeApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TimerActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? RpgLifeApp
                if (app != null) {
                    when (intent.action) {
                        TimerNotificationHelper.ACTION_TOGGLE -> {
                            val timer = app.repository.getTimerOnce()
                            if (timer?.running == true) app.repository.pauseTimer() else app.repository.resumeTimer()
                        }
                        TimerNotificationHelper.ACTION_FINISH -> app.repository.finishTimer("")
                        TimerNotificationHelper.ACTION_CANCEL -> app.repository.cancelTimer()
                    }
                    TimerNotificationHelper.update(context)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
