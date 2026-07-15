package com.habiba.salonos.appointments.domain.validation

import com.habiba.salonos.appointments.domain.Appointment

class TimeRule : ValidationRule {
    override suspend fun validate(appointment: Appointment): ValidationResult {
        if (!appointment.endTime.isAfter(appointment.startTime)) {
            return ValidationResult.Invalid("Appointment end time must be after start time")
        }
        if (appointment.durationMinutes <= 0) {
            return ValidationResult.Invalid("Appointment duration must be greater than zero")
        }
        return ValidationResult.Valid
    }
}
