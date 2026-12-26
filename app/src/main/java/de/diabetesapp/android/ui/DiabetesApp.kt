package de.diabetesapp.android.ui

import android.app.Activity
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.diabetesapp.android.R
import de.diabetesapp.android.domain.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiabetesApp(model: FoodViewModel = viewModel()) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("display", Context.MODE_PRIVATE) }
    var theme by rememberSaveable { mutableStateOf(prefs.getString("theme", "system") ?: "system") }
    val dark = when (theme) { "dark" -> true; "light" -> false; else -> isSystemInDarkTheme() }
    val locale = LocalConfiguration.current.locales[0]
    val catalog by model.catalog.collectAsStateWithLifecycle()
    val query by model.query.collectAsStateWithLifecycle()
    val categoryId by model.categoryId.collectAsStateWithLifecycle()
    val sortName by model.sortName.collectAsStateWithLifecycle()
    val preparationName by model.preparationName.collectAsStateWithLifecycle()
    val knownGiOnly by model.knownGiOnly.collectAsStateWithLifecycle()
    val category = categoryId?.let(FoodCategory::fromId)
    val sort = FoodSort.valueOf(sortName)
    val preparation = PreparationFilter.valueOf(preparationName)
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var languageMenu by remember { mutableStateOf(false) }
    val selectedFood = catalog.foods.firstOrNull { it.id == selectedId }
    BackHandler(selectedId != null) { selectedId = null }
    BackHandler(selectedId == null && tab != 0) { tab = 0 }
    SideEffect {
        (context as? Activity)?.window?.let { window ->
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    val changeLanguage: (String) -> Unit = { code ->
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))
    }

    DiabetesTheme(dark) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Outlined.Eco, null, Modifier.padding(8.dp).size(22.dp), tint = MaterialTheme.colorScheme.primary)
                            }
                            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 6.dp))
                        }
                    },
                    navigationIcon = {
                        if (selectedId != null) IconButton(onClick = { selectedId = null }) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.back))
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { languageMenu = true }) { Icon(Icons.Outlined.Language, stringResource(R.string.language)) }
                            DropdownMenu(expanded = languageMenu, onDismissRequest = { languageMenu = false }) {
                                listOf("" to stringResource(R.string.system_language), "de" to "Deutsch", "en" to "English").forEach { (code, label) ->
                                    DropdownMenuItem(text = { Text(label) }, onClick = { languageMenu = false; changeLanguage(code) })
                                }
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                )
            },
            bottomBar = {
                if (selectedId == null) NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                    val labels = listOf(R.string.catalog, R.string.favorites, R.string.about)
                    val icons = listOf(Icons.Outlined.GridView, Icons.Outlined.BookmarkBorder, Icons.Outlined.Info)
                    labels.forEachIndexed { index, label ->
                        NavigationBarItem(selected = tab == index, onClick = { tab = index },
                            icon = { Icon(icons[index], null) }, label = { Text(stringResource(label)) })
                    }
                }
            },
        ) { padding ->
            when {
                catalog.loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        CircularProgressIndicator(); Text(stringResource(R.string.loading))
                    }
                }
                catalog.error -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Column(Modifier.padding(24.dp), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.load_error))
                        Button(onClick = model::retry, modifier = Modifier.padding(top = 16.dp)) { Text(stringResource(R.string.retry)) }
                    }
                }
                selectedFood != null -> FoodDetailScreen(selectedFood, locale, selectedFood.id in catalog.favorites,
                    onFavorite = { model.favorite(selectedFood.id, it) }, source = catalog.sources[selectedFood.giSourceId], modifier = Modifier.padding(padding))
                tab == 2 -> AboutScreen(theme, catalog.foods.size, catalog.foods.count { it.gi != null }, catalog.sources.values.toList(),
                    onTheme = { theme = it; prefs.edit().putString("theme", it).apply() },
                    onLanguage = changeLanguage, modifier = Modifier.padding(padding))
                else -> CatalogScreen(
                    catalog, query, category, sort, preparation, knownGiOnly, locale, tab == 1,
                    onQuery = model::setQuery, onCategory = model::setCategory, onSort = model::setSort,
                    onPreparation = model::setPreparation, onKnownGi = model::setKnownGi,
                    onReset = model::resetFilters, onOpen = { selectedId = it.id }, onFavorite = model::favorite,
                    modifier = Modifier.padding(padding),
                )
            }
        }
    }
}
