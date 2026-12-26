package de.diabetesapp.android.data

import androidx.room.*
import de.diabetesapp.android.domain.Food
import de.diabetesapp.android.domain.FoodCategory
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "foods")
data class FoodEntity(
    @PrimaryKey val id: String,
    val nameDe: String, val nameEn: String, val category: String,
    val preparation: String, val defaultPortionG: Double,
    val kcal: Double, val carbsTotal: Double, val carbsAvailable: Double,
    val fiber: Double, val protein: Double, val fat: Double, val gi: Double?,
    val giSourceFood: String, val giSourceNote: String, val giSourceUrl: String,
    val fdcId: Long, val sourceDescription: String,
    val generalInfoDe: String = "", val generalInfoEn: String = "",
    val diabetesInfoDe: String = "", val diabetesInfoEn: String = "",
    val preparationInfoDe: String = "", val preparationInfoEn: String = "",
    val practicalTipsDe: String = "", val practicalTipsEn: String = "",
    @ColumnInfo(defaultValue = "''") val giSourceId: String = "",
    @ColumnInfo(defaultValue = "''") val giMatchNoteDe: String = "",
    @ColumnInfo(defaultValue = "''") val giMatchNoteEn: String = "",
) {
    fun toDomain() = Food(
        id, nameDe, nameEn, FoodCategory.fromId(category), preparation, defaultPortionG,
        kcal, carbsTotal, carbsAvailable, fiber, protein, fat, gi,
        giSourceFood, giSourceNote, giSourceUrl, fdcId, sourceDescription,
        generalInfoDe, generalInfoEn, diabetesInfoDe, diabetesInfoEn,
        preparationInfoDe, preparationInfoEn, practicalTipsDe, practicalTipsEn,
        giSourceId, giMatchNoteDe, giMatchNoteEn,
    )
}

@Entity(tableName = "favorites")
data class FavoriteEntity(@PrimaryKey val foodId: String)

@Entity(tableName = "catalog_metadata")
data class CatalogMetadata(@PrimaryKey val key: String, val value: String)

@Dao
interface FoodDao {
    @Query("SELECT * FROM foods") fun observeFoods(): Flow<List<FoodEntity>>
    @Query("SELECT foodId FROM favorites") fun observeFavorites(): Flow<List<String>>
    @Query("SELECT value FROM catalog_metadata WHERE `key` = 'revision'") suspend fun revision(): String?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertFoods(foods: List<FoodEntity>)
    @Query("DELETE FROM foods") suspend fun clearFoods()
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun setMetadata(metadata: CatalogMetadata)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun addFavorite(favorite: FavoriteEntity)
    @Query("DELETE FROM favorites WHERE foodId = :foodId") suspend fun removeFavorite(foodId: String)
}

@Database(entities = [FoodEntity::class, FavoriteEntity::class, CatalogMetadata::class], version = 2, exportSchema = true)
abstract class FoodDatabase : RoomDatabase() { abstract fun foods(): FoodDao }
