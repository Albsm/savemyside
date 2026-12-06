package com.savemyside.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.savemyside.data.local.dao.RecordDao
import com.savemyside.data.local.dao.UserSettingsDao
import com.savemyside.data.local.entity.RecordEntity
import com.savemyside.data.local.entity.UserSettingsEntity

internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE records ADD COLUMN encrypted_details TEXT")
    }
}

internal val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE user_settings ADD COLUMN day_theme_palette TEXT NOT NULL DEFAULT 'pink'")
        db.execSQL("ALTER TABLE user_settings ADD COLUMN theme_mode TEXT NOT NULL DEFAULT 'system'")
        db.execSQL("ALTER TABLE user_settings ADD COLUMN privacy_disguise_enabled INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE user_settings ADD COLUMN gender_preset TEXT NOT NULL DEFAULT 'universal'")
        db.execSQL("ALTER TABLE user_settings ADD COLUMN anatomy_penis INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE user_settings ADD COLUMN anatomy_clitoris INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE user_settings ADD COLUMN anatomy_vagina INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE user_settings ADD COLUMN anatomy_anal_prostate INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE user_settings ADD COLUMN custom_tags_json TEXT NOT NULL DEFAULT '{}'")
    }
}

@Database(entities = [RecordEntity::class, UserSettingsEntity::class], version = 3, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recordDao(): RecordDao
    abstract fun userSettingsDao(): UserSettingsDao
}
