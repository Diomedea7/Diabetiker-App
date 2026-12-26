package de.diabetesapp.android.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.diabetesapp.android.R
import de.diabetesapp.android.domain.*
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    state: CatalogState, query: String, category: FoodCategory?, sort: FoodSort,
    preparation: PreparationFilter, knownGiOnly: Boolean, locale: Locale, favoritesOnly: Boolean,
    onQuery: (String) -> Unit, onCategory: (FoodCategory?) -> Unit, onSort: (FoodSort) -> Unit,
    onPreparation: (PreparationFilter) -> Unit, onKnownGi: (Boolean) -> Unit, onReset: () -> Unit,
    onOpen: (Food) -> Unit, onFavorite: (String, Boolean) -> Unit, modifier: Modifier = Modifier,
) {
    var filtersOpen by remember { mutableStateOf(false) }
    var sortingOpen by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val foods = remember(state.foods, state.favorites, query, category, preparation, sort, locale, favoritesOnly, knownGiOnly) {
        FoodSearch.select(state.foods, query, category, preparation, sort, locale, favoritesOnly, state.favorites, knownGiOnly)
    }
    // Keep search controls in reach when the result set changes.
    val listState = rememberLazyListState()
    LaunchedEffect(query, category, sort, preparation, knownGiOnly, favoritesOnly) {
        if (listState.firstVisibleItemIndex > 1) listState.scrollToItem(1)
    }
    LazyColumn(state = listState, modifier = modifier.fillMaxSize().testTag("catalog_list"), contentPadding = PaddingValues(bottom = 24.dp)) {
        item(key = "hero") {
            if (favoritesOnly) {
                Column(Modifier.padding(horizontal = 22.dp, vertical = 18.dp)) {
                    Text(stringResource(R.string.favorites_title), style = MaterialTheme.typography.headlineMedium)
                    Text(stringResource(R.string.favorites_subtitle), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                }
            } else Hero(state.foods.size)
        }
        stickyHeader(key = "search") {
            Column(Modifier.background(MaterialTheme.colorScheme.background).padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 10.dp)) {
                OutlinedTextField(
                    value = query, onValueChange = onQuery, singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("food_search"),
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { onQuery("") }) { Icon(Icons.Outlined.Close, stringResource(R.string.clear_search)) } },
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
                )
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val active = category != null || preparation != PreparationFilter.ALL || knownGiOnly
                    OutlinedButton(onClick = { focus.clearFocus(); filtersOpen = true }, modifier = Modifier.weight(1f).testTag("filter_button"),
                        shape = RoundedCornerShape(13.dp), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)) {
                        Icon(Icons.Outlined.Tune, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
                        Text(category?.label() ?: stringResource(R.string.filter), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        if (active) Box(Modifier.size(6.dp).clip(RoundedCornerShape(3.dp)).background(MaterialTheme.colorScheme.primary))
                        else Icon(Icons.Outlined.ExpandMore, null, Modifier.size(17.dp))
                    }
                    OutlinedButton(onClick = { focus.clearFocus(); sortingOpen = true }, modifier = Modifier.weight(1f).testTag("sort_button"),
                        shape = RoundedCornerShape(13.dp), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Icon(Icons.Outlined.SwapVert, null, Modifier.size(18.dp)); Spacer(Modifier.width(5.dp))
                        Text(sort.label(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        item(key = "count") {
            Column(Modifier.padding(horizontal = 22.dp).padding(bottom = 14.dp)) {
                Text(stringResource(R.string.results_of, foods.size, state.foods.size), style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.testTag("result_count"))
                Text(stringResource(R.string.gl_basis), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            }
        }
        if (foods.isEmpty()) item(key = "empty") {
            val noSaved = favoritesOnly && state.favorites.isEmpty()
            Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(if (noSaved) Icons.Outlined.BookmarkBorder else Icons.Outlined.SearchOff, null,
                    Modifier.padding(16.dp).size(44.dp), tint = MaterialTheme.colorScheme.primary)
                Text(stringResource(if (noSaved) R.string.no_favorites else R.string.no_results), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(if (noSaved) R.string.no_favorites_body else R.string.no_results_body),
                    style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 10.dp))
                if (!noSaved) TextButton(onClick = onReset) { Text(stringResource(R.string.reset_filters)) }
            }
        }
        items(foods, key = { it.id }) { food ->
            FoodCard(food, locale, food.id in state.favorites, { onOpen(food) }, { onFavorite(food.id, it) },
                Modifier.padding(horizontal = 20.dp, vertical = 5.dp).animateItem())
        }
    }
    if (sortingOpen) ModalBottomSheet(onDismissRequest = { sortingOpen = false }) {
        Text(stringResource(R.string.sort), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp))
        FoodSort.entries.forEach { option ->
            Row(Modifier.fillMaxWidth().clickable { onSort(option); sortingOpen = false }.padding(horizontal = 16.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = sort == option, onClick = { onSort(option); sortingOpen = false })
                Text(option.label(), modifier = Modifier.padding(start = 8.dp))
            }
        }
        Spacer(Modifier.height(24.dp))
    }
    if (filtersOpen) FilterSheet(category, preparation, knownGiOnly,
        onCategory, onPreparation, onKnownGi, onReset, { filtersOpen = false })
}

@Composable private fun Hero(count: Int) {
    Column(Modifier.padding(horizontal = 20.dp).padding(top = 6.dp)
        .fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Navy).padding(22.dp)) {
        Text(stringResource(R.string.hero_eyebrow), color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(stringResource(R.string.hero_title), color = Color.White, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 10.dp))
        Text(stringResource(R.string.hero_subtitle), color = Color(0xFFCEDDEF), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 10.dp))
        Row(Modifier.padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.food_count, count), color = Color.White, style = MaterialTheme.typography.labelMedium)
            Box(Modifier.size(4.dp).clip(RoundedCornerShape(2.dp)).background(Mint))
            Icon(Icons.Outlined.CheckCircle, null, tint = Mint, modifier = Modifier.size(14.dp))
            Text(stringResource(R.string.offline), color = Color(0xFFCEDDEF), style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable private fun FoodCard(food: Food, locale: Locale, favorite: Boolean, onOpen: () -> Unit, onFavorite: (Boolean) -> Unit, modifier: Modifier) {
    Card(onClick = onOpen, shape = RoundedCornerShape(20.dp), modifier = modifier.fillMaxWidth().testTag("food_${food.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))) {
        Row(Modifier.padding(start = 14.dp, top = 14.dp, bottom = 14.dp, end = 6.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(food.category.icon(), null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(23.dp))
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(food.name(locale), style = MaterialTheme.typography.titleMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                Text("${food.preparationLabel()} · ${number(food.defaultPortionG, locale)} g", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 3.dp))
                Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricBadge("GI ≈", number(food.gi, locale), false)
                    MetricBadge("GL ≈", number(food.glycemicLoad(), locale), true)
                }
            }
            IconButton(onClick = { onFavorite(!favorite) }, modifier = Modifier.size(48.dp)) {
                Icon(if (favorite) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                    stringResource(if (favorite) R.string.unsave_food else R.string.save_food),
                    tint = if (favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(21.dp))
            }
        }
    }
}

@Composable private fun MetricBadge(label: String, value: String, secondary: Boolean) {
    val color = if (secondary) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
    val textColor = if (secondary) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer
    Row(Modifier.clip(RoundedCornerShape(8.dp)).background(color).padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = textColor, style = MaterialTheme.typography.labelSmall)
        Text(value, color = textColor, style = MaterialTheme.typography.labelLarge)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun FilterSheet(
    category: FoodCategory?, preparation: PreparationFilter, knownGiOnly: Boolean,
    onCategory: (FoodCategory?) -> Unit, onPreparation: (PreparationFilter) -> Unit,
    onKnownGi: (Boolean) -> Unit, onReset: () -> Unit, onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp).padding(bottom = 26.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.filter), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                TextButton(onClick = onReset) { Text(stringResource(R.string.reset_filters)) }
            }
            FilterChip(selected = category == null, onClick = { onCategory(null) }, label = { Text(stringResource(R.string.all_categories)) }, leadingIcon = { Icon(Icons.Outlined.GridView, null, Modifier.size(18.dp)) })
            FoodCategory.entries.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { option -> FilterChip(selected = category == option, onClick = { onCategory(option) },
                        label = { Text(option.label(), maxLines = 2, style = MaterialTheme.typography.labelMedium) },
                        leadingIcon = { Icon(option.icon(), null, Modifier.size(18.dp)) }, modifier = Modifier.weight(1f).heightIn(min = 46.dp)) }
                }
            }
            Text(stringResource(R.string.preparation), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 18.dp, bottom = 6.dp))
            PreparationFilter.entries.forEach { option ->
                Row(Modifier.fillMaxWidth().clickable { onPreparation(option) }, verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(preparation == option, { onPreparation(option) })
                    Text(stringResource(when(option) { PreparationFilter.ALL -> R.string.preparation_all; PreparationFilter.RAW -> R.string.raw; PreparationFilter.PREPARED -> R.string.prepared }))
                }
            }
            Row(Modifier.fillMaxWidth().clickable { onKnownGi(!knownGiOnly) }, verticalAlignment = Alignment.CenterVertically) {
                Checkbox(knownGiOnly, onCheckedChange = onKnownGi); Text(stringResource(R.string.known_gi_only))
            }
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().padding(top = 12.dp), shape = RoundedCornerShape(14.dp)) {
                Text(stringResource(R.string.apply_filters))
            }
        }
    }
}
