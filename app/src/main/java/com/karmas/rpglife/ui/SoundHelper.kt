package com.karmas.rpglife.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.karmas.rpglife.R
import com.karmas.rpglife.data.GameOutcome

object SoundHelper {
    @Volatile
    var enabled: Boolean = true

    private var pool: SoundPool? = null
    private var levelUpId = 0
    private var questId = 0
    private var achievementId = 0

    private fun ensure(context: Context) {
        if (pool != null) return
        val appContext = context.applicationContext
        val soundPool = SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
        levelUpId = soundPool.load(appContext, R.raw.level_up, 1)
        questId = soundPool.load(appContext, R.raw.quest_complete, 1)
        achievementId = soundPool.load(appContext, R.raw.achievement, 1)
        pool = soundPool
    }

    fun playOutcome(context: Context, outcome: GameOutcome) {
        if (!enabled) return
        try {
            ensure(context)
            val soundPool = pool ?: return
            when {
                outcome.leveledUp || outcome.jobChangedTo != null -> soundPool.play(levelUpId, 0.8f, 0.8f, 1, 0, 1f)
                outcome.achievementsUnlocked.isNotEmpty() -> soundPool.play(achievementId, 0.8f, 0.8f, 1, 0, 1f)
                outcome.questsCompleted.isNotEmpty() -> soundPool.play(questId, 0.8f, 0.8f, 1, 0, 1f)
            }
        } catch (_: Exception) {
        }
    }
}
