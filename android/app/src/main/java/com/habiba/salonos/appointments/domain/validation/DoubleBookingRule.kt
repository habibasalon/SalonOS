package com.habiba.salonos.appointments.domain.validation

import com.habiba.salonos.appointments.domain.Appointment
import com.habiba.salonos.appointments.domain.repository.AppointmentRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class DoubleBookingRule(
    private val appointmentRepository: AppointmentRepository
) : ValidationRule {
    override suspend fun validate(appointment: Appointment): ValidationResult {
        val existing = appointmentRepository.observeByDate(appointment.date).first()
        val overlapping = existing.any {
            it.id != appointment.id &&
            it.employeeId == appointment.employeeId &&
            it.status != com.habiba.salonos.appointments.domain.AppointmentStatus.CANCELLED &&
            (appointment.startTime.isBefore(it.endTime) && appointment.endTime.isAfter(it.startTime))
        }
        
        return if (overlapping) {
            ValidationResult.Invalid("This employee is already booked for the selected time")
        } else {
            ValidationResult.Valid
        }
    }
}
