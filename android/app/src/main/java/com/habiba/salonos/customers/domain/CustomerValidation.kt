package com.habiba.salonos.customers.domain

object CustomerValidation {

    data class ValidationResult(
        val isSuccessful: Boolean,
        val errorMessage: String? = null
    )

    fun validateFirstName(firstName: String): ValidationResult {
        if (firstName.isBlank()) {
            return ValidationResult(
                isSuccessful = false,
                errorMessage = "First name is required"
            )
        }
        return ValidationResult(isSuccessful = true)
    }

    fun normalizePhone(phone: String?): String? {
        if (phone.isNullOrBlank()) return null
        return phone.replace(Regex("[^0-9+]"), "")
    }

    fun validate(
        firstName: String,
        phone: String?,
        email: String?
    ): ValidationResult {
        if (firstName.isBlank()) {
            return ValidationResult(
                isSuccessful = false,
                errorMessage = "First name is required"
            )
        }
        
        if (!email.isNullOrBlank()) {
            val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")
            if (!emailRegex.matches(email)) {
                return ValidationResult(
                    isSuccessful = false,
                    errorMessage = "Invalid email format"
                )
            }
        }

        return ValidationResult(isSuccessful = true)
    }
}
