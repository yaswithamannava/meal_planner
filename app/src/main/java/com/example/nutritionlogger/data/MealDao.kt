package com.example.nutritionlogger.data
import androidx.lifecycle.LiveData
import java.time.LocalDate

import androidx.room.*

@Dao

interface MealDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealEntity)

    @Delete
    suspend fun deleteMeal(meal: MealEntity)

    // LiveData version for automatic UI updates
    @Query("SELECT * FROM meals WHERE uid = :uid ORDER BY date DESC")
    fun getAllMealsLive(uid: String): LiveData<List<MealEntity>>

    @Query("SELECT * FROM meals WHERE uid = :uid ORDER BY date DESC")
    suspend fun getAllMeals(uid: String): List<MealEntity>

    @Query("SELECT * FROM meals WHERE id = :id LIMIT 1")
    suspend fun getMealById(id: Int): MealEntity?

    @Query("SELECT * FROM meals WHERE uid = :uid AND date = :date ORDER BY id DESC")
    fun getMealsForDate(uid: String, date: LocalDate): LiveData<List<MealEntity>>



    @Query("SELECT * FROM meals WHERE date = :date AND type = :type ORDER BY id DESC")
    fun getMealsByType(date: String, type: String): LiveData<List<MealEntity>>


    @Query("SELECT * FROM meals WHERE uid = :uid AND date = :date ORDER BY id DESC")
    fun getMealsByDate(uid: String, date: LocalDate): LiveData<List<MealEntity>>

    @Query("SELECT * FROM meals WHERE uid = :uid AND date = :date")
    fun getMealsByDateLive(uid: String, date: String): LiveData<List<MealEntity>>

}