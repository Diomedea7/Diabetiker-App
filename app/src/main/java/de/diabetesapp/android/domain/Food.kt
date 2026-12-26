package de.diabetesapp.android.domain

import java.text.Collator
import java.text.Normalizer
import java.util.Locale

enum class FoodCategory(val id: String) {
    FRUIT("fruit"), VEGETABLES("vegetables"), SALAD("salad"), MEAT("meat"),
    FISH("fish"), EGGS("eggs"), DAIRY("dairy"), GRAINS("grains"),
    NUTS("nuts"), OILS("oils"), SAUCES("sauces"), DRINKS("drinks");
    companion object { fun fromId(id: String) = entries.first { it.id == id } }
}

enum class FoodSort { NAME, GI_ASC, GI_DESC, GL_ASC, GL_DESC }
enum class PreparationFilter { ALL, RAW, PREPARED }

data class Food(
    val id: String,
    val nameDe: String,
    val nameEn: String,
    val category: FoodCategory,
    val preparation: String,
    val defaultPortionG: Double,
    val kcal: Double,
    val carbsTotal: Double,
    val carbsAvailable: Double,
    val fiber: Double,
    val protein: Double,
    val fat: Double,
    val gi: Double?,
    val giSourceFood: String,
    val giSourceNote: String,
    val giSourceUrl: String,
    val fdcId: Long,
    val sourceDescription: String,
    val generalInfoDe: String = "",
    val generalInfoEn: String = "",
    val diabetesInfoDe: String = "",
    val diabetesInfoEn: String = "",
    val preparationInfoDe: String = "",
    val preparationInfoEn: String = "",
    val practicalTipsDe: String = "",
    val practicalTipsEn: String = "",
    val giSourceId: String = "",
    val giMatchNoteDe: String = "",
    val giMatchNoteEn: String = "",
) {
    fun name(locale: Locale) = if (locale.language == "de") nameDe else nameEn
    fun glycemicLoad(portionG: Double = defaultPortionG): Double? {
        require(portionG.isFinite() && portionG > 0) { "Portion must be finite and positive" }
        return gi?.let { it * carbsAvailable * portionG / 10_000.0 }
    }
}

object FoodSearch {
    // Both German spellings are searchable: ae/ä, oe/ö, ue/ü and ss/ß.
    fun normalize(text: String): String {
        val expanded = text.lowercase(Locale.ROOT)
            .replace("ä", "ae").replace("ö", "oe").replace("ü", "ue").replace("ß", "ss")
        return Normalizer.normalize(expanded, Normalizer.Form.NFD)
            .replace("\\p{M}+".toRegex(), "")
    }

    fun select(
        foods: List<Food>, query: String = "", category: FoodCategory? = null,
        preparation: PreparationFilter = PreparationFilter.ALL,
        sort: FoodSort = FoodSort.NAME, locale: Locale = Locale.GERMAN,
        favoritesOnly: Boolean = false, favorites: Set<String> = emptySet(),
        knownGiOnly: Boolean = false,
    ): List<Food> {
        val words = normalize(query.trim()).split("\\s+".toRegex()).filter { it.isNotBlank() }
        val collator = Collator.getInstance(locale).apply { strength = Collator.PRIMARY }
        val byName = Comparator<Food> { a, b ->
            val comparison = collator.compare(a.name(locale), b.name(locale))
            if (comparison == 0) a.id.compareTo(b.id) else comparison
        }
        val comparator = if (sort == FoodSort.NAME) byName else Comparator { a, b ->
            val av = if (sort == FoodSort.GI_ASC || sort == FoodSort.GI_DESC) a.gi else a.glycemicLoad()
            val bv = if (sort == FoodSort.GI_ASC || sort == FoodSort.GI_DESC) b.gi else b.glycemicLoad()
            // Missing values always follow numeric values, including descending sorts.
            when {
                av == null && bv == null -> byName.compare(a, b)
                av == null -> 1
                bv == null -> -1
                else -> {
                    val result = if (sort == FoodSort.GI_DESC || sort == FoodSort.GL_DESC) bv.compareTo(av) else av.compareTo(bv)
                    if (result == 0) byName.compare(a, b) else result
                }
            }
        }
        return foods.asSequence().filter { food ->
            (category == null || food.category == category) &&
                (!favoritesOnly || food.id in favorites) &&
                (!knownGiOnly || food.gi != null) &&
                (preparation == PreparationFilter.ALL ||
                    preparation == PreparationFilter.RAW && food.preparation == "raw" ||
                    preparation == PreparationFilter.PREPARED && food.preparation == "prepared") &&
                (words.isEmpty() || normalize("${food.nameDe} ${food.nameEn}").let { haystack -> words.all { it in haystack } })
        }.sortedWith(comparator).toList()
    }
}

fun parsePortion(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()
    ?.takeIf { it.isFinite() && it > 0 && it <= 10_000 }
