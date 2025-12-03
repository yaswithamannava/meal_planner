package com.example.nutritionlogger.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object FoodApiClient {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.nal.usda.gov/fdc/v1/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: FoodApiService = retrofit.create(FoodApiService::class.java)



}