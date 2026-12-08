package com.example.application.data.local


import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Versión 2 -> 3: agrega a las recetas los datos que muestra el Home (calificación, personas que
 * calificaron y personas que guardaron). Las recetas existentes conservan todo y empiezan en 0.
 */
internal val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE posts ADD COLUMN rating REAL NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE posts ADD COLUMN ratingCount INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE posts ADD COLUMN savesCount INTEGER NOT NULL DEFAULT 0")
    }
}