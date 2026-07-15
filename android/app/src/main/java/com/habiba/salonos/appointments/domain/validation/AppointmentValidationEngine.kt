package com.habiba.salonos.appointments.domain.validation

import com.habiba.salonos.appointments.domain.Appointment

class AppointmentValidationEngine(
    private val rules: List<ValidationRule>
) {
    suspend fun validate(appointment: Appointment): ValidationResult {
        for (rule in rules) {
            val result = rule.validate(appointment)
            if (result is ValidationResult.Invalid) {
                return result
            }
        }
        return ValidationResult.Valid
    }
}
