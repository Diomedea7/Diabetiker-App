package de.diabetesapp.android.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import de.diabetesapp.android.DiabetesApplication
import de.diabetesapp.android.domain.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CatalogState(
    val foods: List<Food> = emptyList(), val favorites: Set<String> = emptySet(),
    val loading: Boolean = true, val error: Boolean = false,
    val sources: Map<String, GiSource> = emptyMap(),
)

class FoodViewModel(application: Application, private val savedState: SavedStateHandle) : AndroidViewModel(application) {
    private val repository = (application as DiabetesApplication).repository
    private val initialized = MutableStateFlow(false)
    private val error = MutableStateFlow(false)
    val query = savedState.getStateFlow("query", "")
    val categoryId = savedState.getStateFlow<String?>("category", null)
    val sortName = savedState.getStateFlow("sort", FoodSort.NAME.name)
    val preparationName = savedState.getStateFlow("preparation", PreparationFilter.ALL.name)
    val knownGiOnly = savedState.getStateFlow("knownGiOnly", false)
    val catalog = combine(repository.foods, repository.favorites, initialized, error, repository.sources) { foods, favorites, ready, failed, sources ->
        CatalogState(foods, favorites, loading = !ready && !failed, error = failed, sources = sources)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CatalogState())

    init { retry() }
    fun retry() { viewModelScope.launch {
        error.value = false
        try { repository.initialize(); initialized.value = true }
        catch (exception: Exception) {
            if (exception is kotlinx.coroutines.CancellationException) throw exception
            android.util.Log.e("FoodCatalog", "Cannot initialize bundled food catalog", exception)
            error.value = true
        }
    } }
    fun setQuery(value: String) { savedState["query"] = value }
    fun setCategory(value: FoodCategory?) { savedState["category"] = value?.id }
    fun setSort(value: FoodSort) { savedState["sort"] = value.name }
    fun setPreparation(value: PreparationFilter) { savedState["preparation"] = value.name }
    fun setKnownGi(value: Boolean) { savedState["knownGiOnly"] = value }
    fun resetFilters() {
        setQuery(""); setCategory(null); setSort(FoodSort.NAME)
        setPreparation(PreparationFilter.ALL); setKnownGi(false)
    }
    fun favorite(id: String, enabled: Boolean) { viewModelScope.launch { repository.setFavorite(id, enabled) } }
}
