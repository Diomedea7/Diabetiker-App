package de.diabetesapp.android

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import de.diabetesapp.android.data.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class FoodRepositoryTest {
    @Test fun bundledCatalogLoadsOfflineAndReseedingPreservesFavorites() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, FoodDatabase::class.java).build()
        try {
            val repository = FoodRepository(context, database)
            repository.initialize()
            val foods = repository.foods.first()
            assertEquals(300, foods.size)
            assertEquals(12, foods.map { it.category }.toSet().size)
            assertEquals(81, foods.count { it.gi != null })
            assertEquals(5, repository.sources.value.size)
            val lychee = foods.single { it.fdcId == 169086L }
            assertEquals(47.9, lychee.gi!!, 0.0001)
            assertEquals("chen2011", lychee.giSourceId)
            assertTrue(lychee.giMatchNoteDe.isNotBlank())
            assertTrue(lychee.giMatchNoteEn.isNotBlank())
            val apple = foods.single { it.fdcId == 171688L }
            assertEquals(52.0, apple.kcal, 0.0)
            assertEquals(11.41, apple.carbsAvailable, 0.0001)
            repository.setFavorite(apple.id, true)
            database.foods().setMetadata(CatalogMetadata("revision", "old-test-revision"))
            repository.initialize()
            assertEquals(setOf(apple.id), repository.favorites.first())
            repository.setFavorite(apple.id, false)
            assertTrue(repository.favorites.first().isEmpty())
        } finally { database.close() }
    }
}
