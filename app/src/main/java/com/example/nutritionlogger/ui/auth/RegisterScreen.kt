package com.example.nutritionlogger.ui.auth

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.example.nutritionlogger.utils.validatePassword
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(
    onLoginClick: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    val db = Firebase.firestore

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text("Register", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        TextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        TextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Password must have: At least 8 characters, one letter, one number, and one symbol (!@#$%^&*)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                when {
                    email.isBlank() || password.isBlank() || confirmPassword.isBlank() -> {
                        scope.launch { snackbarHostState.showSnackbar("Please fill all fields") }
                    }

                    !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                        scope.launch {
                            snackbarHostState.showSnackbar("Please enter a valid email address")
                        }
                    }

                    password != confirmPassword -> {
                        scope.launch { snackbarHostState.showSnackbar("Passwords do not match") }
                    }

                    else -> {
                        val passwordValidation = validatePassword(password)
                        if (!passwordValidation.isValid) {
                            scope.launch { 
                                snackbarHostState.showSnackbar("Password must have: ${passwordValidation.errors.joinToString(", ")}")
                            }
                            return@Button
                        }
                        
                        // Use Firebase Authentication for real registration
                        val auth = Firebase.auth
                        auth.createUserWithEmailAndPassword(email, password)
                            .addOnSuccessListener { result ->
                                // Save additional user data to Firestore after successful auth
                                val user = hashMapOf(
                                    "uid" to result.user?.uid,
                                    "email" to email,
                                    "createdAt" to System.currentTimeMillis()
                                )

                                db.collection("users")
                                    .document(result.user?.uid ?: "")
                                    .set(user)
                                    .addOnSuccessListener {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("User saved ✅")
                                        }
                                        onLoginClick()
                                    }
                                    .addOnFailureListener { firestoreError ->
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Registration successful but profile save failed: ${firestoreError.message}")
                                        }
                                        onLoginClick() // Still navigate since auth succeeded
                                    }
                            }
                            .addOnFailureListener { authError ->
                                scope.launch {
                                    snackbarHostState.showSnackbar("Registration failed: ${authError.localizedMessage}")
                                }
                            }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Register")
        }

        Spacer(Modifier.height(8.dp))

        TextButton(onClick = onLoginClick) {
            Text("Already have an account? Login")
        }
    }
}
