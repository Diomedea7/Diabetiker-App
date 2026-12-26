package de.diabetesapp.android.domain

import org.junit.Assert.*
import org.junit.Test
import java.util.Locale

class FoodLogicTest {
    private fun food(id: String, de: String, en: String, gi: Double?, carbs: Double = 20.0,
        portion: Double = 100.0, category: FoodCategory = FoodCategory.FRUIT, prep: String = "raw") = Food(
        id, de, en, category, prep, portion, 100.0, carbs + 2, carbs, 2.0, 3.0, 1.0, gi,
        "", "", "", 1, "Test fixture",
    )

    @Test fun glycemicLoadUsesCarbohydrateInTheSelectedPortion() {
        val apple = food("1", "Apfel", "Apple", 50.0, carbs = 20.0, portion = 150.0)
        assertEquals(15.0, apple.glycemicLoad()!!, 0.00001)
        assertEquals(30.0, apple.glycemicLoad(300.0)!!, 0.00001)
    }

    @Test fun missingGiRemainsMissingEvenForZeroCarbohydrate() {
        assertNull(food("1", "Öl", "Oil", null, carbs = 0.0).glycemicLoad())
        assertEquals(0.0, food("2", "Test", "Test", 0.0).glycemicLoad()!!, 0.0)
    }

    @Test fun numericSortsAlwaysPlaceMissingValuesLast() {
        val low = food("low", "Z", "Z", 20.0)
        val high = food("high", "B", "B", 80.0)
        val missing = food("missing", "A", "A", null)
        assertEquals(listOf("low","high","missing"), FoodSearch.select(listOf(missing,high,low), sort = FoodSort.GI_ASC).map { it.id })
        assertEquals(listOf("high","low","missing"), FoodSearch.select(listOf(missing,low,high), sort = FoodSort.GI_DESC).map { it.id })
        assertEquals("missing", FoodSearch.select(listOf(missing,low,high), sort = FoodSort.GL_ASC).last().id)
        assertEquals("missing", FoodSearch.select(listOf(missing,low,high), sort = FoodSort.GL_DESC).last().id)
    }

    @Test fun glSortingUsesTheSuggestedPortionNotJustGiOrCarbsPer100g() {
        val smallHighGi = food("small", "A", "A", 80.0, carbs = 20.0, portion = 10.0)
        val largeLowGi = food("large", "B", "B", 30.0, carbs = 10.0, portion = 200.0)
        assertEquals(listOf("small","large"), FoodSearch.select(listOf(largeLowGi,smallHighGi), sort = FoodSort.GL_ASC).map { it.id })
        assertEquals(listOf("large","small"), FoodSearch.select(listOf(smallHighGi,largeLowGi), sort = FoodSort.GL_DESC).map { it.id })
    }

    @Test fun searchIsBilingualIgnoresCaseAndSupportsGermanAlternateSpellings() {
        val items = listOf(food("1", "Möhre, roh", "Carrot, raw", null), food("2", "Apfel", "Apple", 36.0))
        assertEquals("1", FoodSearch.select(items, query = "MOEHRE").single().id)
        assertEquals("1", FoodSearch.select(items, query = "raw carr").single().id)
        assertEquals("2", FoodSearch.select(items, query = " APP ").single().id)
        assertEquals("strasse", FoodSearch.normalize("Straße"))
    }

    @Test fun categoryPreparationFavoritesAndGiFiltersCombineWithSearch() {
        val a = food("1", "Bohnen, gekocht", "Beans, cooked", 24.0, category = FoodCategory.VEGETABLES, prep = "prepared")
        val b = food("2", "Bohnen, trocken", "Beans, dry", null, category = FoodCategory.VEGETABLES)
        val c = food("3", "Apfel", "Apple", 36.0)
        val items = listOf(c,b,a)
        assertEquals(listOf(a), FoodSearch.select(items, query = "bohnen", category = FoodCategory.VEGETABLES,
            preparation = PreparationFilter.PREPARED, favoritesOnly = true, favorites = setOf("1"), knownGiOnly = true))
        assertTrue(FoodSearch.select(items, query = "apfel", category = FoodCategory.VEGETABLES).isEmpty())
        assertEquals(listOf(c,b), FoodSearch.select(items, preparation = PreparationFilter.RAW, locale = Locale.ENGLISH))
    }

    @Test fun portionInputAcceptsGermanAndEnglishDecimalsAndRejectsInvalidAmounts() {
        assertEquals(150.5, parsePortion(" 150,5 ")!!, 0.0)
        assertEquals(150.5, parsePortion("150.5")!!, 0.0)
        assertEquals(10_000.0, parsePortion("10000")!!, 0.0)
        listOf("", "abc", "0", "-1", "10001", "NaN", "Infinity", "1,2,3").forEach { assertNull(it, parsePortion(it)) }
    }

    @Test(expected = IllegalArgumentException::class) fun invalidPortionCannotProduceGl() {
        food("1", "Apfel", "Apple", 36.0).glycemicLoad(-100.0)
    }
}
