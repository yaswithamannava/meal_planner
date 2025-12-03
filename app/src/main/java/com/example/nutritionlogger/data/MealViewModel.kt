package com.example.nutritionlogger.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.time.LocalDate
import androidx.lifecycle.switchMap
class MealViewModel(private val repository: MealRepository) : ViewModel() {

    // Meals for today
    val meals: LiveData<List<MealEntity>> = repository.getMealsToday()

    // Selected date for the top calendar strip
    private val _selectedDate = MutableLiveData(LocalDate.now())
    val selectedDate: LiveData<LocalDate> = _selectedDate

    fun setSelectedDate(date: LocalDate) {
        _selectedDate.value = date
    }

    // Meals for the selected date
    val mealsForSelectedDate: LiveData<List<MealEntity>> =
        _selectedDate.switchMap { date ->
            repository.getMealsForDateLive(date)
        }

    // Insert
    fun addMeal(meal: MealEntity) {
        viewModelScope.launch {
            repository.insertMeal(meal)
        }
    }

    // Delete
    fun deleteMeal(meal: MealEntity) {
        viewModelScope.launch {
            repository.deleteMeal(meal)
        }
    }

    // Query meal by id
    suspend fun getMealById(id: Int): MealEntity? {
        return repository.getMealById(id)
    }

    // Firebase sync (if you use this)
    fun syncFromFirebase() {
        viewModelScope.launch {
            repository.syncMealsFromFirebase()
        }
    }
}

// --------- Factory ----------

class MealViewModelFactory(private val repository: MealRepository) :
    ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MealViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MealViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}