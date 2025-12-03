package com.example.nutritionlogger.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [MealEntity::class], version = 2, exportSchema = false)
//@TypeConverters(Converters::class)
@TypeConverters(LocalDateConverter::class)
abstract class MealDatabase : RoomDatabase() {

    abstract fun mealDao(): MealDao

    companion object {
        @Volatile
        private var INSTANCE: MealDatabase? = null

        fun getDatabase(context: Context): MealDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MealDatabase::class.java,
                    "meal_database"
                ).fallbackToDestructiveMigration() // Allow destructive migration for simplicity
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}