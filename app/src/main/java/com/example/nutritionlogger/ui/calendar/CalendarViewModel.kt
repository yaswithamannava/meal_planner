package com.example.nutritionlogger.ui.calendar

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateMapOf
import java.time.LocalDate

class CalendarViewModel : ViewModel() {

    val daySelection = mutableMapOf<LocalDate, Boolean>()

    fun setDaySelection(date: LocalDate, isYes: Boolean){
        daySelection[date] = isYes
    }

    private val _text = MutableLiveData<String>().apply {
        value = "This is calendar Fragment"
    }
    val text: LiveData<String> = _text
}