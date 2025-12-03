package com.example.nutritionlogger

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.example.nutritionlogger.ui.auth.LoginScreen
import com.example.nutritionlogger.ui.auth.RegisterScreen
import com.example.nutritionlogger.ui.auth.ForgotPasswordScreen
import com.example.nutritionlogger.ui.profile.ProfileScreen

class AuthActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Firebase
        try {
            FirebaseApp.initializeApp(this)
            Log.d("Firebase", "Firebase initialized successfully")
        } catch (e: Exception) {
            Log.e("Firebase", "Firebase initialization failed: ${e.message}")
        }

        val startScreen = intent.getStringExtra("start_screen") ?: "login"

        // Check if user is already logged in and not trying to access profile
        val currentUser = Firebase.auth.currentUser
        if (currentUser != null && startScreen == "login") {
            // User is signed in and trying to access login, check profile and navigate
            checkUserProfileAndNavigate()
            return
        }

        setContent {
            AuthApp(startScreen)
        }
    }

    private fun navigateToMealPlanner() {
        val intent = Intent(this, MealPlannerActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun checkUserProfileAndNavigate() {
        val currentUser = Firebase.auth.currentUser
        if (currentUser != null) {
            val db = Firebase.firestore
            db.collection("profiles")
                .document(currentUser.uid)
                .get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val name = document.getString("name") ?: ""
                        val age = document.getString("age") ?: ""
                        val weight = document.getString("weight") ?: ""
                        val height = document.getString("height") ?: ""
                        val dietaryPreference = document.getString("dietaryPreference") ?: ""

                        // Check if profile is complete
                        if (name.isNotBlank() && age.isNotBlank() && weight.isNotBlank() &&
                            height.isNotBlank() && dietaryPreference.isNotBlank()) {
                            // Profile is complete, go directly to meal planner
                            navigateToMealPlanner()
                        } else {
                            // Profile is incomplete, show profile screen
                            setContent {
                                AuthApp("profile")
                            }
                        }
                    } else {
                        // No profile exists, show profile screen
                        setContent {
                            AuthApp("profile")
                        }
                    }
                }
                .addOnFailureListener {
                    // Error loading profile, show profile screen to be safe
                    setContent {
                        AuthApp("profile")
                    }
                }
        }
    }

    @Composable
    fun AuthApp(initialScreen: String = "login") {
        var currentScreen by remember { mutableStateOf(initialScreen) }
        val snackbarHostState = remember { SnackbarHostState() }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { paddingValues ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when (currentScreen) {
                    "login" -> LoginScreen(
                        onRegisterClick = { currentScreen = "register" },
                        onForgotPasswordClick = { currentScreen = "forgot_password" },
                        onLoginSuccess = { checkUserProfileAndNavigate() },
                        snackbarHostState = snackbarHostState
                    )

                    "register" -> RegisterScreen(
                        onLoginClick = { currentScreen = "login" },
                        snackbarHostState = snackbarHostState
                    )

                    "forgot_password" -> ForgotPasswordScreen(
                        onBackToLoginClick = { currentScreen = "login" },
                        snackbarHostState = snackbarHostState
                    )

                    "profile" -> ProfileScreen(
                        onBackClick = { navigateToMealPlanner() },
                        snackbarHostState = snackbarHostState
                    )
                }
            }
        }
    }
}