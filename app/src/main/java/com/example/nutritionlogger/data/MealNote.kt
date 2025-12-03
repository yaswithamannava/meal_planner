package com.example.nutritionlogger.data

data class MealNote(
    val id: String = "",
    val text: String = "",
    val uid: String = "",
    val date: String = "", // Format: yyyy-MM-dd for associating with specific dates
    val timestamp: Long = System.currentTimeMillis(),
    val lastUpdated: Long = System.currentTimeMillis()
)