package com.example.nutritionlogger

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.nutritionlogger.ui.profile.ProfileScreen
import com.example.nutritionlogger.ui.theme.MyApplicationTheme
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class ProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if user is authenticated
        val currentUser = Firebase.auth.currentUser
        if (currentUser == null) {
            // User not logged in, redirect to AuthActivity
            val intent = Intent(this, AuthActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        setContent {
            MyApplicationTheme {
                val snackbarHostState = remember { SnackbarHostState() }

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { paddingValues ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        ProfileScreen(
                            onBackClick = {
                                // Navigate back to MealPlannerActivity
                                val intent = Intent(this@ProfileActivity, MealPlannerActivity::class.java)
                                startActivity(intent)
                                finish()
                            },
                            snackbarHostState = snackbarHostState
                        )
                    }
                }
            }
        }
    }
}