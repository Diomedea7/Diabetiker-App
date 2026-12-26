package de.diabetesapp.android.data

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import de.diabetesapp.android.domain.GiSource
import org.json.JSONArray
import kotlinx.coroutines.withContext
import org.json.JSONObject

class FoodRepository(private val context: Context, private val database: FoodDatabase) {
    private val dao = database.foods()
    val foods = dao.observeFoods().map { rows -> rows.map(FoodEntity::toDomain) }
    val favorites = dao.observeFavorites().map { it.toSet() }
    private val sourceState = MutableStateFlow<Map<String, GiSource>>(emptyMap())
    val sources = sourceState.asStateFlow()

    suspend fun initialize() = withContext(Dispatchers.IO) {
        val sourceArray = context.assets.open("gi_sources.json").bufferedReader().use { JSONArray(it.readText()) }
        sourceState.value = (0 until sourceArray.length()).associate { i ->
            val source = sourceArray.getJSONObject(i)
            source.getString("id") to GiSource(source.getString("id"), source.getString("name"),
                source.getString("citation"), source.getString("url"), source.getString("license"), source.getString("licenseUrl"))
        }
        val root = context.assets.open("foods.json").bufferedReader().use { JSONObject(it.readText()) }
        val revision = root.getString("revision")
        if (dao.revision() == revision) return@withContext
        val array = root.getJSONArray("foods")
        val foods = (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            FoodEntity(
                id = item.getString("id"), nameDe = item.getString("nameDe"), nameEn = item.getString("nameEn"),
                category = item.getString("category"), preparation = item.getString("preparation"),
                defaultPortionG = item.getDouble("portionG"), kcal = item.getDouble("kcal"),
                carbsTotal = item.getDouble("carbsTotal"), carbsAvailable = item.getDouble("carbsAvailable"),
                fiber = item.getDouble("fiber"), protein = item.getDouble("protein"), fat = item.getDouble("fat"),
                gi = if (item.isNull("gi")) null else item.getDouble("gi"),
                giSourceFood = item.optString("giSourceFood"), giSourceNote = item.optString("giSourceNote"),
                giSourceUrl = item.optString("giSourceUrl"), fdcId = item.getLong("fdcId"),
                sourceDescription = item.getString("sourceDescription"),
                generalInfoDe = item.optString("generalInfoDe"), generalInfoEn = item.optString("generalInfoEn"),
                diabetesInfoDe = item.optString("diabetesInfoDe"), diabetesInfoEn = item.optString("diabetesInfoEn"),
                preparationInfoDe = item.optString("preparationInfoDe"), preparationInfoEn = item.optString("preparationInfoEn"),
                practicalTipsDe = item.optString("practicalTipsDe"), practicalTipsEn = item.optString("practicalTipsEn"),
                giSourceId = item.optString("giSourceId"), giMatchNoteDe = item.optString("giMatchNoteDe"),
                giMatchNoteEn = item.optString("giMatchNoteEn"),
            )
        }
        database.withTransaction {
            dao.clearFoods()
            dao.insertFoods(foods)
            dao.setMetadata(CatalogMetadata("revision", revision))
        }
    }

    suspend fun setFavorite(id: String, favorite: Boolean) {
        if (favorite) dao.addFavorite(FavoriteEntity(id)) else dao.removeFavorite(id)
    }
}
