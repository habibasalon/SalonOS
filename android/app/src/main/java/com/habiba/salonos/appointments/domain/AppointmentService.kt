package com.habiba.salonos.appointments.domain

import java.math.BigDecimal
import java.util.UUID

data class AppointmentService(
    val appointmentId: UUID,
    val serviceId: UUID,
    val price: BigDecimal,
    val durationMinutes: Int
)
