package com.karmas.rpglife

import android.app.Application
import com.karmas.rpglife.data.AppDatabase
import com.karmas.rpglife.data.GameRepository
import com.karmas.rpglife.notify.NotificationHelper

class RpgLifeApp : Application() {
    lateinit var database: AppDatabase
        private set
    lateinit var repository: GameRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.build(this)
        repository = GameRepository(database)
        NotificationHelper.createChannel(this)
    }
}
