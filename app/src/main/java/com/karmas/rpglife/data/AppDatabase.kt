package com.karmas.rpglife.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE characters ADD COLUMN rebirths INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "rpg_life.db")
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
