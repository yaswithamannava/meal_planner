package com.example.nutritionlogger.data

import androidx.room.*
import java.time.LocalDate

@Entity(tableName = "meals")

data class MealEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val uid: String, // User ID for data isolation
    val date: LocalDate,
    val type: MealType,
    val name: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fats: Int
)

enum class MealType{ BREAKFAST, LUNCH,DINNER,SNACKS}