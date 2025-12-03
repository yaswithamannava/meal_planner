package com.example.nutritionlogger.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.example.nutritionlogger.utils.isValidNumber
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var dietaryPreference by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var profileLoaded by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val db = Firebase.firestore
    val auth = Firebase.auth
    val currentUser = auth.currentUser

    // Load profile data when screen loads
    LaunchedEffect(Unit) {
        if (!profileLoaded && currentUser != null) {
            isLoading = true
            db.collection("profiles")
                .document(currentUser.uid)
                .get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        name = document.getString("name") ?: ""
                        age = document.getString("age") ?: ""
                        weight = document.getString("weight") ?: ""
                        height = document.getString("height") ?: ""
                        dietaryPreference = document.getString("dietaryPreference") ?: ""
                    }
                    profileLoaded = true
                    isLoading = false
                }
                .addOnFailureListener {
                    isLoading = false
                    profileLoaded = true
                    scope.launch {
                        snackbarHostState.showSnackbar("Failed to load profile data")
                    }
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBackClick) {
                Text("← Back")
            }

            Text(
                text = "Profile",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.width(48.dp)) // Balance the layout
        }

        Spacer(Modifier.height(24.dp))

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            // Profile form fields
            TextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name *") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            TextField(
                value = age,
                onValueChange = { age = it },
                label = { Text("Age *") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            TextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text("Weight (kg) *") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            TextField(
                value = height,
                onValueChange = { height = it },
                label = { Text("Height (cm) *") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            TextField(
                value = dietaryPreference,
                onValueChange = { dietaryPreference = it },
                label = { Text("Dietary Preference *") },
                placeholder = { Text("e.g., Vegetarian, Vegan, None") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    // Validation logic
                    when {
                        // Check for required fields
                        name.isBlank() || age.isBlank() || weight.isBlank() ||
                                height.isBlank() || dietaryPreference.isBlank() -> {
                            scope.launch {
                                snackbarHostState.showSnackbar("All required fields must be completed.")
                            }
                        }

                        // Validate numeric fields
                        !isValidNumber(age) || !isValidNumber(weight) || !isValidNumber(height) -> {
                            scope.launch {
                                snackbarHostState.showSnackbar("Invalid input format. Please enter numeric values.")
                            }
                        }

                        // Save valid profile
                        else -> {
                            if (currentUser != null) {
                                val profileData = hashMapOf(
                                    "uid" to currentUser.uid,
                                    "name" to name.trim(),
                                    "age" to age.trim(),
                                    "weight" to weight.trim(),
                                    "height" to height.trim(),
                                    "dietaryPreference" to dietaryPreference.trim(),
                                    "updatedAt" to System.currentTimeMillis()
                                )

                                db.collection("profiles")
                                    .document(currentUser.uid)
                                    .set(profileData)
                                    .addOnSuccessListener {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Profile updated successfully. Redirecting to meal planner...")
                                            // Delay briefly to show the message, then navigate
                                            kotlinx.coroutines.delay(1500)
                                            onBackClick()
                                        }
                                    }
                                    .addOnFailureListener { e ->
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Failed to save profile: ${e.message}")
                                        }
                                    }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Profile")
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "* Required fields",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}