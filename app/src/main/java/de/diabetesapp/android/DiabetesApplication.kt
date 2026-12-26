package de.diabetesapp.android

import android.app.Application
import androidx.room.Room
import de.diabetesapp.android.data.FoodDatabase
import de.diabetesapp.android.data.FoodRepository
import de.diabetesapp.android.data.MIGRATION_1_2

class DiabetesApplication : Application() {
    val repository by lazy {
        FoodRepository(this, Room.databaseBuilder(this, FoodDatabase::class.java, "diabetes-foods.db")
            .addMigrations(MIGRATION_1_2).build())
    }
}
