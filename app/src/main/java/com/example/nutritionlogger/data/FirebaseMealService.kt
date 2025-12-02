package com.example.nutritionlogger.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlin.toString

class FirebaseMealService {

    private val firestore = FirebaseFirestore.getInstance()
    private val mealsCollection = firestore.collection("meals")

    suspend fun uploadMeal(meal: MealEntity) {
        mealsCollection.add(meal).await()
    }


    suspend fun deleteMeal(mealId: Int) {
        // Delete ALL Firebase docs whose "id" field matches mealId
        val snapshot = mealsCollection.whereEqualTo("id", mealId).get().await()
        for (doc in snapshot.documents) {
            doc.reference.delete().await()
        }
    }


    suspend fun getAllMeals(): List<MealEntity> {
        return mealsCollection.get().await().toObjects(MealEntity::class.java)
    }



}