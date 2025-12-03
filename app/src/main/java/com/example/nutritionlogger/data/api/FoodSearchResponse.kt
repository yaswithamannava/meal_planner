package com.example.nutritionlogger.data.api

data class FoodSearchResponse(
    val foods: List<FoodItem>

)

data class FoodItem(
    val fdcId: Int,
    val description: String
)
