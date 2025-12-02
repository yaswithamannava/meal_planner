package com.example.nutritionlogger.data

import androidx.lifecycle.LiveData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

class MealRepository(private val mealDao: MealDao) {

    private val firebaseService = FirebaseMealService()

    // 🔥 All meals (Live)
    val allMeals: LiveData<List<MealEntity>> =
        mealDao.getAllMealsLive()

    // 🔥 Meals for TODAY (Live) using LocalDate
    val mealsToday: LiveData<List<MealEntity>> =
        mealDao.getMealsForDate(LocalDate.now())

    // 🔥 Insert meal → ROOM + FIREBASE
    suspend fun insertMeal(meal: MealEntity) {
        mealDao.insertMeal(meal)
        firebaseService.uploadMeal(meal)
    }

    // 🔥 Delete meal → ROOM + FIREBASE
    suspend fun deleteMeal(meal: MealEntity) {
        mealDao.deleteMeal(meal)
        firebaseService.deleteMeal(meal.id)
    }

    // 🔥 Sync Firebase → Room (optional)
    suspend fun syncMealsFromFirebase() {
        val cloudMeals = firebaseService.getAllMeals()
        cloudMeals.forEach { mealDao.insertMeal(it) }
    }

    suspend fun getMealById(id: Int): MealEntity? {
        return mealDao.getMealById(id)
    }

    fun getMealsByDate(date: LocalDate): LiveData<List<MealEntity>> {
        return mealDao.getMealsByDate(date)
    }

    fun getMealsForDateLive(date: LocalDate): LiveData<List<MealEntity>> {
        return mealDao.getMealsByDateLive(date.toString())
    }

}






/*
class MealRepository(private val mealDao: MealDao) {
    private val firebaseService = FirebaseMealService()

    // Backing property to store meals
    private val _meals = MutableLiveData<List<MealEntity>>()
    val meals: LiveData<List<MealEntity>> get() = _meals

    // Insert meal locally + in Firebase
    suspend fun insertMeal(meal: MealEntity) {
        withContext(Dispatchers.IO) {
            mealDao.insertMeal(meal)
            firebaseService.uploadMeal(meal)
            loadMealsFromRoom()
        }
    }

    // Delete meal locally + from Firebase
    suspend fun deleteMeal(meal: MealEntity) {
        withContext(Dispatchers.IO) {
            mealDao.deleteMeal(meal)
            firebaseService.deleteMeal(meal.id)
            loadMealsFromRoom()
        }
    }

    // Load meals (Room → LiveData)
    suspend fun loadMealsFromRoom() {
        withContext(Dispatchers.IO) {
            val localMeals = mealDao.getAllMeals()
            _meals.postValue(localMeals)
        }
    }

    //Sync from Firebase (optional for future)

    suspend fun syncMealsFromFirebase() {
        withContext(Dispatchers.IO) {
            val mealsFromCloud = firebaseService.getAllMeals()
            _meals.postValue(mealsFromCloud)
        }
    }


}
*/