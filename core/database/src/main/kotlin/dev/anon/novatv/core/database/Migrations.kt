package dev.anon.novatv.core.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * v1 → v2: akış başlıkları ve senkron hatası.
 *
 * - `playlist.referer`, `playlist.lastError`
 * - `channel.streamUserAgent`, `channel.streamReferer`
 *
 * Hepsi nullable; mevcut kayıtlar başlıksız olarak çalışmaya devam eder.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE playlist ADD COLUMN referer TEXT")
        db.execSQL("ALTER TABLE playlist ADD COLUMN lastError TEXT")
        db.execSQL("ALTER TABLE channel ADD COLUMN streamUserAgent TEXT")
        db.execSQL("ALTER TABLE channel ADD COLUMN streamReferer TEXT")
    }
}

/**
 * v2 → v3: +18 işareti.
 *
 * `channel.isAdult` ebeveyn kilidinin canlı kanalda da çalışmasını sağlar.
 * Eski kayıtlar 0 (yetişkin değil) olarak kalır; ilk senkron işareti yazar.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE channel ADD COLUMN isAdult INTEGER NOT NULL DEFAULT 0")
    }
}
