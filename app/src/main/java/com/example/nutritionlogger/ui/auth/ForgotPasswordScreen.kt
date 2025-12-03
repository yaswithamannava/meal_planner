package com.example.nutritionlogger.ui.auth

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch

@Composable
fun ForgotPasswordScreen(
    onBackToLoginClick: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    var email by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var emailSent by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            TextButton(onClick = onBackToLoginClick) {
                Text("← Back to Login")
            }
        }

        Spacer(Modifier.height(32.dp))

        if (!emailSent) {
            // Reset password form
            Text(
                text = "Reset Password",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Enter your email address and we'll send you a link to reset your password.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(24.dp))

            TextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    when {
                        email.isBlank() -> {
                            scope.launch {
                                snackbarHostState.showSnackbar("Please enter your email address")
                            }
                        }

                        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                            scope.launch {
                                snackbarHostState.showSnackbar("Please enter a valid email address")
                            }
                        }

                        else -> {
                            isLoading = true
                            val auth = Firebase.auth
                            auth.sendPasswordResetEmail(email)
                                .addOnSuccessListener {
                                    isLoading = false
                                    emailSent = true
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Password reset email sent successfully!")
                                    }
                                }
                                .addOnFailureListener { exception ->
                                    isLoading = false
                                    scope.launch {
                                        val errorMessage = when {
                                            exception.message?.contains("user-not-found") == true -> 
                                                "No account found with this email address"
                                            exception.message?.contains("invalid-email") == true -> 
                                                "Invalid email address format"
                                            exception.message?.contains("too-many-requests") == true -> 
                                                "Too many requests. Please try again later"
                                            else -> "Failed to send reset email: ${exception.localizedMessage}"
                                        }
                                        snackbarHostState.showSnackbar(errorMessage)
                                    }
                                }
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Sending...")
                    }
                } else {
                    Text("Send Reset Email")
                }
            }
        } else {
            // Success state
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Email Sent!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "We've sent a password reset link to:",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = email,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "Please check your email and follow the instructions to reset your password. If you don't see the email, check your spam folder.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(Modifier.height(32.dp))

                OutlinedButton(
                    onClick = {
                        // Reset state and send another email
                        emailSent = false
                        email = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Send Another Email")
                }

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = onBackToLoginClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back to Login")
                }
            }
        }
    }
}
