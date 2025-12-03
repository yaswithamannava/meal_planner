package com.example.nutritionlogger.data

data class CalendarTask(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val date: String = "", // Format: yyyy-MM-dd
    val isCompleted: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val uid: String = ""
)

enum class CalendarViewMode {
    DAILY, WEEKLY, MONTHLY
}
