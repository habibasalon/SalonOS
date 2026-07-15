package com.habiba.salonos.appointments.domain.validation

import com.habiba.salonos.appointments.domain.Appointment

interface ValidationRule {
    suspend fun validate(appointment: Appointment): ValidationResult
}

sealed class ValidationResult {
    object Valid : ValidationResult()
    data class Invalid(val reason: String) : ValidationResult()
}
