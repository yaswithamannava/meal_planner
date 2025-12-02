package com.example.nutritionlogger.data.api


import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface FoodApiService {

    // Search foods
    @GET("foods/search")
    suspend fun searchFoods(
        @Query("query") query: String,
        @Query("api_key") apiKey: String = "SjpCdtvPgd5CDXObh9DPlvdgnPJHYXzoYuIN4qxQ"
    ): FoodSearchResponse

    // Get full food details
    @GET("food/{fdcId}")
    suspend fun getFoodDetails(
        @Path("fdcId") fdcId: Int,
        @Query("api_key") apiKey: String = "SjpCdtvPgd5CDXObh9DPlvdgnPJHYXzoYuIN4qxQ"
    ): FoodDetailsResponse

}