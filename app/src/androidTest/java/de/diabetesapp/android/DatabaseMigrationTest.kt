package de.diabetesapp.android

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import de.diabetesapp.android.data.FoodDatabase
import de.diabetesapp.android.data.MIGRATION_1_2
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class DatabaseMigrationTest {
    @Test fun upgradingFromVersionOnePreservesTheSavedFoods() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "gi-migration-${System.nanoTime()}.db"
        val schema = InstrumentationRegistry.getInstrumentation().context.assets
            .open("${FoodDatabase::class.java.name}/1.json")
            .bufferedReader().use { JSONObject(it.readText()).getJSONObject("database") }
        val catalog = context.assets.open("foods.json").bufferedReader()
            .use { JSONObject(it.readText()).getJSONArray("foods") }
        val apple = (0 until catalog.length()).map(catalog::getJSONObject)
            .single { it.getString("id") == "usda-171688" }
        val file = context.getDatabasePath(name)
        file.parentFile?.mkdirs()
        try {
            SQLiteDatabase.openOrCreateDatabase(file, null).use { old ->
                val entities = schema.getJSONArray("entities")
                for (i in 0 until entities.length()) {
                    val entity = entities.getJSONObject(i)
                    val table = entity.getString("tableName")
                    old.execSQL(entity.getString("createSql").replace("\${TABLE_NAME}", table))
                    if (table == "foods") {
                        val values = ContentValues()
                        val fields = entity.getJSONArray("fields")
                        for (j in 0 until fields.length()) {
                            val field = fields.getJSONObject(j)
                            val column = field.getString("columnName")
                            val key = if (column == "defaultPortionG") "portionG" else column
                            if (apple.isNull(key)) values.putNull(column)
                            else when (field.getString("affinity")) {
                                "INTEGER" -> values.put(column, apple.getLong(key))
                                "REAL" -> values.put(column, apple.getDouble(key))
                                else -> values.put(column, apple.getString(key))
                            }
                        }
                        old.insertOrThrow(table, null, values)
                    }
                }
                val setup = schema.getJSONArray("setupQueries")
                for (i in 0 until setup.length()) old.execSQL(setup.getString(i))
                old.execSQL("INSERT INTO favorites (foodId) VALUES ('usda-171688')")
                old.version = 1
            }
            // The production migration is checked by Room's generated schema validation on open.
            val upgraded = Room.databaseBuilder(context, FoodDatabase::class.java, name)
                .addMigrations(MIGRATION_1_2).build()
            try {
                assertEquals(setOf("usda-171688"), upgraded.foods().observeFavorites().first().toSet())
                val retained = upgraded.foods().observeFoods().first().single()
                assertEquals("usda-171688", retained.id)
                assertEquals(36.0, retained.gi!!, 0.0001)
                assertEquals("peach", retained.giSourceId)
                assertEquals("", retained.giMatchNoteDe)
            } finally { upgraded.close() }
        } finally { context.deleteDatabase(name) }
    }
}
