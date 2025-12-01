package com.example.myapplication2
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.google.firebase.FirebaseApp
import android.util.Patterns
import android.util.Log

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Firebase
        try {
            FirebaseApp.initializeApp(this)
            Log.d("Firebase", "Firebase initialized successfully")
        } catch (e: Exception) {
            Log.e("Firebase", "Firebase initialization failed: ${e.message}")
        }

        setContent {
            MyApp()
        }
    }
}

@Composable
fun MyApp() {

    var currentScreen by remember { mutableStateOf("login") }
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
                    onLoginSuccess = { currentScreen = "main" },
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

                "main" -> MainScreen(
                    onProfileClick = { currentScreen = "profile" },
                    onLogoutClick = { currentScreen = "login" },
                    snackbarHostState = snackbarHostState
                )

                "profile" -> ProfileScreen(
                    onBackClick = { currentScreen = "main" },
                    snackbarHostState = snackbarHostState
                )
            }
        }
    }
}

@Composable
fun LoginScreen(
    onRegisterClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onLoginSuccess: () -> Unit,
    snackbarHostState: SnackbarHostState
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text("Login", style = MaterialTheme.typography.headlineMedium)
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

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                when {
                    email.isBlank() || password.isBlank() -> {
                        scope.launch {
                            snackbarHostState.showSnackbar("Please fill all fields")
                        }
                    }

                    !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                        scope.launch {
                            snackbarHostState.showSnackbar("Please enter a valid email address")
                        }
                    }

                    else -> {
                        // Use Firebase Authentication for real login
                        val auth = Firebase.auth
                        auth.signInWithEmailAndPassword(email, password)
                            .addOnSuccessListener {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Login successful!")
                                }
                                onLoginSuccess()
                            }
                            .addOnFailureListener { exception ->
                                scope.launch {
                                    snackbarHostState.showSnackbar("Login failed: ${exception.localizedMessage}")
                                }
                            }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Login")
        }

        Spacer(Modifier.height(8.dp))

        TextButton(onClick = onForgotPasswordClick) {
            Text("Forgot Password?")
        }

        Spacer(Modifier.height(4.dp))

        TextButton(onClick = onRegisterClick) {
            Text("Don't have an account? Register")
        }
    }
}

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

// Data class for User Profile
data class UserProfile(
    val name: String = "",
    val age: String = "",
    val weight: String = "",
    val height: String = "",
    val dietaryPreference: String = ""
)

@Composable
fun MainScreen(
    onProfileClick: () -> Unit,
    onLogoutClick: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    val auth = Firebase.auth
    val currentUser = auth.currentUser

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome to Nutrition Planner!",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Logged in as: ${currentUser?.email ?: "Unknown"}",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = onProfileClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Profile")
        }

        Spacer(Modifier.height(16.dp))

        OutlinedButton(
            onClick = {
                auth.signOut()
                onLogoutClick()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Logout")
        }
    }
}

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

    // Load profile data when screen loads (TC4)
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
                    // Validation logic for TC1, TC2, TC3
                    when {
                        // TC2: Check for required fields
                        name.isBlank() || age.isBlank() || weight.isBlank() ||
                                height.isBlank() || dietaryPreference.isBlank() -> {
                            scope.launch {
                                snackbarHostState.showSnackbar("All required fields must be completed.")
                            }
                        }

                        // TC3: Validate numeric fields
                        !isValidNumber(age) || !isValidNumber(weight) || !isValidNumber(height) -> {
                            scope.launch {
                                snackbarHostState.showSnackbar("Invalid input format. Please enter numeric values.")
                            }
                        }

                        // TC1 & TC5: Save valid profile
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
                                            snackbarHostState.showSnackbar("Profile updated successfully.")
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

// Helper function for numeric validation (TC3)
fun isValidNumber(input: String): Boolean {
    return try {
        val number = input.toDouble()
        number > 0
    } catch (e: NumberFormatException) {
        false
    }
}

// Helper function for password validation
fun validatePassword(password: String): PasswordValidationResult {
    val minLength = 8
    val hasLetter = password.any { it.isLetter() }
    val hasDigit = password.any { it.isDigit() }
    val hasSymbol = password.any { !it.isLetterOrDigit() }
    val hasMinLength = password.length >= minLength

    val errors = mutableListOf<String>()

    if (!hasMinLength) errors.add("At least $minLength characters")
    if (!hasLetter) errors.add("At least one letter")
    if (!hasDigit) errors.add("At least one number")
    if (!hasSymbol) errors.add("At least one symbol (!@#$%^&*)")

    return PasswordValidationResult(
        isValid = errors.isEmpty(),
        errors = errors
    )
}

data class PasswordValidationResult(
    val isValid: Boolean,
    val errors: List<String>
)
