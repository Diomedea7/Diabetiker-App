package de.diabetesapp.android.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import de.diabetesapp.android.R
import de.diabetesapp.android.domain.*
import java.text.NumberFormat
import java.util.Locale

fun number(value: Double?, locale: Locale, decimals: Int = 1): String = value?.let {
    NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = decimals }.format(it)
} ?: "—"

@Composable fun FoodCategory.label(): String = stringResource(when (this) {
    FoodCategory.FRUIT -> R.string.category_fruit
    FoodCategory.VEGETABLES -> R.string.category_vegetables
    FoodCategory.SALAD -> R.string.category_salad
    FoodCategory.MEAT -> R.string.category_meat
    FoodCategory.FISH -> R.string.category_fish
    FoodCategory.EGGS -> R.string.category_eggs
    FoodCategory.DAIRY -> R.string.category_dairy
    FoodCategory.GRAINS -> R.string.category_grains
    FoodCategory.NUTS -> R.string.category_nuts
    FoodCategory.OILS -> R.string.category_oils
    FoodCategory.SAUCES -> R.string.category_sauces
    FoodCategory.DRINKS -> R.string.category_drinks
})

fun FoodCategory.icon(): ImageVector = when (this) {
    FoodCategory.FRUIT -> Icons.Outlined.Eco
    FoodCategory.VEGETABLES -> Icons.Outlined.Grass
    FoodCategory.SALAD -> Icons.Outlined.LocalFlorist
    FoodCategory.MEAT -> Icons.Outlined.Restaurant
    FoodCategory.FISH -> Icons.Outlined.SetMeal
    FoodCategory.EGGS -> Icons.Outlined.Egg
    FoodCategory.DAIRY -> Icons.Outlined.LocalDrink
    FoodCategory.GRAINS -> Icons.Outlined.BakeryDining
    FoodCategory.NUTS -> Icons.Outlined.Grain
    FoodCategory.OILS -> Icons.Outlined.Opacity
    FoodCategory.SAUCES -> Icons.Outlined.RamenDining
    FoodCategory.DRINKS -> Icons.Outlined.Coffee
}

@Composable fun FoodSort.label(): String = stringResource(when (this) {
    FoodSort.NAME -> R.string.sort_name
    FoodSort.GI_ASC -> R.string.sort_gi_asc
    FoodSort.GI_DESC -> R.string.sort_gi_desc
    FoodSort.GL_ASC -> R.string.sort_gl_asc
    FoodSort.GL_DESC -> R.string.sort_gl_desc
})

@Composable fun Food.preparationLabel(): String = stringResource(when (preparation) {
    "raw" -> R.string.raw
    "prepared" -> R.string.prepared
    else -> R.string.other_preparation
})
