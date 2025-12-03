package com.example.nutritionlogger.utils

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

// Helper function for numeric validation (TC3)
fun isValidNumber(input: String): Boolean {
    return try {
        val number = input.toDouble()
        number > 0
    } catch (e: NumberFormatException) {
        false
    }
}

// Helper function to get current date string
fun getCurrentDateString(): String {
    return java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
}
