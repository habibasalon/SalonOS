package com.habiba.salonos.appointments.domain

import java.util.UUID

data class AppointmentStaff(
    val appointmentId: UUID,
    val employeeId: UUID,
    val role: String
)
