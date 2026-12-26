package de.diabetesapp.android.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE foods ADD COLUMN giSourceId TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE foods ADD COLUMN giMatchNoteDe TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE foods ADD COLUMN giMatchNoteEn TEXT NOT NULL DEFAULT ''")
        db.execSQL("UPDATE foods SET giSourceId = 'peach' WHERE gi IS NOT NULL")
    }
}
