package com.habiba.salonos.appointments.domain.events

import java.time.LocalDateTime
import java.util.UUID

interface DomainEvent {
    val id: UUID
    val timestamp: LocalDateTime
}

data class AppointmentCreated(
    override val id: UUID = UUID.randomUUID(),
    val appointmentId: UUID,
    override val timestamp: LocalDateTime = LocalDateTime.now()
) : DomainEvent

data class CustomerCheckedIn(
    override val id: UUID = UUID.randomUUID(),
    val appointmentId: UUID,
    val customerId: UUID,
    override val timestamp: LocalDateTime = LocalDateTime.now()
) : DomainEvent

data class AppointmentCompleted(
    override val id: UUID = UUID.randomUUID(),
    val appointmentId: UUID,
    override val timestamp: LocalDateTime = LocalDateTime.now()
) : DomainEvent
