package com.example.nutritionlogger.data

import androidx.room.TypeConverter
import java.time.LocalDate

class Converters {
    @TypeConverter fun fromDate(d: LocalDate): String = d.toString()
    @TypeConverter fun toDate(s: String): LocalDate = LocalDate.parse(s)
    @TypeConverter fun fromMealType(t: MealType): String = t.name
    @TypeConverter fun toMealType(s: String): MealType = MealType.valueOf(s)


}