package com.habiba.salonos.appointments.domain

import java.time.LocalDateTime
import java.util.UUID

data class AppointmentTimeline(
    val id: UUID,
    val appointmentId: UUID,
    val oldStatus: AppointmentStatus?,
    val newStatus: AppointmentStatus,
    val changedBy: UUID?,
    val timestamp: LocalDateTime
)
