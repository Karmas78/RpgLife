package com.karmas.rpglife.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CharacterEntity::class,
        SkillEntity::class,
        SkillProgressEntity::class,
        ActivityEntity::class,
        ActivityLogEntity::class,
        QuestEntity::class,
        QuestProgressEntity::class,
        InventoryItemEntity::class,
        AchievementEntity::class,
        AchievementProgressEntity::class,
        BookEntity::class,
        AudiobookEntity::class,
        GameEntity::class,
        CourseEntity::class,
        ExperienceTransactionEntity::class,
        LevelHistoryEntity::class,
        ActiveTimerEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "rpg_life.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
