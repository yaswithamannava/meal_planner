package com.example.nutritionlogger.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class MealRepository(private val mealDao: MealDao) {

    private val firebaseService = FirebaseMealService()

    // Get current user UID
    private fun getCurrentUserUid(): String {
        return Firebase.auth.currentUser?.uid ?: ""
    }

    // 🔥 All meals (Live) - for current user only
    fun getAllMealsLive(): LiveData<List<MealEntity>> {
        val uid = getCurrentUserUid()
        return if (uid.isNotEmpty()) {
            mealDao.getAllMealsLive(uid)
        } else {
            MutableLiveData(emptyList())
        }
    }

    // 🔥 Meals for TODAY (Live) using LocalDate - for current user only
    fun getMealsToday(): LiveData<List<MealEntity>> {
        val uid = getCurrentUserUid()
        return if (uid.isNotEmpty()) {
            mealDao.getMealsForDate(uid, LocalDate.now())
        } else {
            MutableLiveData(emptyList())
        }
    }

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
        val uid = getCurrentUserUid()
        return if (uid.isNotEmpty()) {
            mealDao.getMealsByDate(uid, date)
        } else {
            MutableLiveData(emptyList())
        }
    }

    fun getMealsForDateLive(date: LocalDate): LiveData<List<MealEntity>> {
        val uid = getCurrentUserUid()
        return if (uid.isNotEmpty()) {
            mealDao.getMealsForDate(uid, date)
        } else {
            MutableLiveData(emptyList())
        }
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