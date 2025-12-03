package com.example.nutritionlogger.data.api

data class FoodDetailsResponse(
    val description: String,
    val foodNutrients: List<FoodNutrient>?
)

data class FoodNutrient(
    val nutrient: Nutrient?,
    val amount: Double?
)

data class Nutrient(
    val id: Int?,
    val name: String?
)
