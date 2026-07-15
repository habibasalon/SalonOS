package com.habiba.salonos.appointments.domain

import java.time.LocalDateTime
import java.util.UUID

data class AppointmentReminder(
    val id: UUID,
    val appointmentId: UUID,
    val channel: String,
    val scheduledAt: LocalDateTime,
    val sentAt: LocalDateTime?,
    val status: String,
    val attempts: Int
)
