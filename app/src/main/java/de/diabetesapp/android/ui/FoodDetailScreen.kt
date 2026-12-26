package de.diabetesapp.android.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.diabetesapp.android.R
import de.diabetesapp.android.domain.*
import java.util.Locale

@Composable
fun FoodDetailScreen(food: Food, locale: Locale, favorite: Boolean, onFavorite: (Boolean) -> Unit, source: GiSource?, modifier: Modifier = Modifier) {
    var portionText by rememberSaveable(food.id) { mutableStateOf(food.defaultPortionG.toInt().toString()) }
    val portion = parsePortion(portionText)
    val focus = LocalFocusManager.current
    var showOriginal by rememberSaveable(food.id) { mutableStateOf(false) }
    val german = locale.language == "de"
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).testTag("food_detail")
        .padding(horizontal = 20.dp).padding(top = 8.dp, bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Surface(shape = RoundedCornerShape(24.dp), color = Navy) {
            Column(Modifier.fillMaxWidth().padding(22.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(food.category.icon(), null, tint = Mint, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { onFavorite(!favorite) }) {
                        Icon(if (favorite) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                            stringResource(if (favorite) R.string.unsave_food else R.string.save_food), tint = Color.White)
                    }
                }
                Text(food.category.label(), color = Mint, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
                Text(food.name(locale), color = Color.White, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 8.dp))
                Text(food.preparationLabel(), color = Color(0xFFCEDDEF), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 10.dp))
            }
        }
        SectionCard {
            Text(stringResource(R.string.your_portion), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.portion_help), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
            OutlinedTextField(value = portionText, onValueChange = { portionText = it },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp).testTag("portion_input"),
                label = { Text(stringResource(R.string.portion_input)) }, suffix = { Text("g") }, singleLine = true,
                isError = portion == null, shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
                supportingText = { Text(if (portion == null) stringResource(R.string.portion_invalid) else stringResource(R.string.suggested_portion, number(food.defaultPortionG, locale))) },
            )
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(100.0, food.defaultPortionG, 200.0).distinct().sorted().forEach { grams ->
                    SuggestionChip(onClick = { portionText = grams.toInt().toString(); focus.clearFocus() }, label = { Text("${number(grams, locale)} g") })
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DetailMetric(stringResource(R.string.gi_reference), food.gi?.let { "≈ ${number(it, locale)}" } ?: "—", false, Modifier.weight(1f).testTag("detail_gi"))
            DetailMetric(stringResource(R.string.gl_portion), portion?.let { food.glycemicLoad(it) }?.let { "≈ ${number(it, locale)}" } ?: "—", true, Modifier.weight(1f).testTag("detail_gl"))
        }
        Text(stringResource(if (food.gi == null) R.string.gi_missing else R.string.gi_caution), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val matchNote = if (german) food.giMatchNoteDe else food.giMatchNoteEn
        if (matchNote.isNotBlank()) SectionCard {
            Text(stringResource(R.string.gi_match_details), style = MaterialTheme.typography.titleMedium)
            Text(matchNote, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
        }
        SectionCard {
            Text(stringResource(R.string.nutrients), style = MaterialTheme.typography.titleLarge)
            Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 12.dp), verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Spacer(Modifier.weight(1.7f))
                Text(stringResource(R.string.per_100g), style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                Text(stringResource(R.string.your_portion_short), style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f), textAlign = TextAlign.End, color = MaterialTheme.colorScheme.primary)
            }
            val rows = listOf(
                Triple(R.string.energy, food.kcal, "kcal"), Triple(R.string.carbs, food.carbsAvailable, "g"),
                Triple(R.string.fiber, food.fiber, "g"), Triple(R.string.protein, food.protein, "g"), Triple(R.string.fat, food.fat, "g"),
            )
            rows.forEach { (label, amount, unit) ->
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth().padding(vertical = 13.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(label), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1.7f).padding(end = 8.dp))
                    Text("${number(amount, locale)} $unit", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                    Text(portion?.let { "${number(amount * it / 100, locale)} $unit" } ?: "—",
                        style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                }
            }
        }
        SectionCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Calculate, null, tint = MaterialTheme.colorScheme.secondary)
                Text(stringResource(R.string.gl_full), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 10.dp))
            }
            Text(stringResource(R.string.gl_formula), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 10.dp))
            Text(stringResource(R.string.carb_explanation), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 12.dp))
        }
        val descriptions = listOf(
            R.string.general_info to if(german) food.generalInfoDe else food.generalInfoEn,
            R.string.diabetes_info to if(german) food.diabetesInfoDe else food.diabetesInfoEn,
            R.string.preparation_info to if(german) food.preparationInfoDe else food.preparationInfoEn,
            R.string.practical_tips to if(german) food.practicalTipsDe else food.practicalTipsEn,
        )
        descriptions.filter { it.second.isNotBlank() }.forEach { (title,text) -> SectionCard {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
            Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
        } }
        SectionCard {
            Text(stringResource(R.string.source), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.nutrient_source), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 14.dp))
            Text(stringResource(R.string.source_original), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 10.dp))
            Text(food.sourceDescription, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 3.dp))
            Text("FDC ID: ${food.fdcId} · CC0 1.0", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 6.dp))
            SourceButton(stringResource(R.string.view_usda), "https://fdc.nal.usda.gov/food-details/${food.fdcId}/nutrients")
            if (food.gi != null) {
                HorizontalDivider(Modifier.padding(vertical = 10.dp))
                Text(source?.name ?: stringResource(R.string.gi_reference), style = MaterialTheme.typography.titleSmall)
                source?.let {
                    Text(it.citation, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                    Text(it.license, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 8.dp))
                }
                Text("${stringResource(R.string.gi_matched_food)}: ${food.giSourceFood}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                TextButton(onClick = { showOriginal = !showOriginal }, contentPadding = PaddingValues(0.dp)) {
                    Text(stringResource(R.string.original_note), modifier = Modifier.weight(1f, fill = false))
                    Spacer(Modifier.width(4.dp))
                    Icon(if (showOriginal) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null)
                }
                if (showOriginal) Text(food.giSourceNote, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 10.dp))
                SourceButton(stringResource(R.string.view_gi), food.giSourceUrl)
                source?.let { SourceButton(stringResource(R.string.license), it.licenseUrl) }
            }
        }
    }
}

@Composable internal fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))) {
        Column(Modifier.fillMaxWidth().padding(20.dp), content = content)
    }
}

@Composable private fun DetailMetric(label: String, value: String, secondary: Boolean, modifier: Modifier) {
    Surface(modifier = modifier.semantics(mergeDescendants = true) {}, shape = RoundedCornerShape(18.dp), color = if(secondary) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer) {
        Column(Modifier.padding(18.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium,
                color = if (secondary) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer)
            Text(value, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(top = 8.dp),
                color = if (secondary) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}

@Composable internal fun SourceButton(label: String, url: String) {
    val handler = LocalUriHandler.current
    TextButton(onClick = { runCatching { handler.openUri(url) } }, contentPadding = PaddingValues(horizontal = 0.dp)) {
        Text(label); Spacer(Modifier.width(6.dp)); Icon(Icons.AutoMirrored.Outlined.OpenInNew, null, Modifier.size(16.dp))
    }
}
