package com.habiba.salonos.appointments.domain

import com.habiba.salonos.sync.SyncStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

data class Appointment(
    val id: UUID = UUID.randomUUID(),
    val appointmentNumber: String,
    val customerId: UUID,
    val branchId: UUID,
    val resourceId: UUID?,
    val employeeId: UUID, // Kept for legacy compatibility
    val date: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val durationMinutes: Int,
    val status: AppointmentStatus,
    val source: BookingSource,
    val colorLabel: AppointmentColor,
    val isWalkIn: Boolean,
    val parentAppointmentId: UUID?,
    val recurrenceRule: String?,
    val checkedInAt: LocalDateTime?,
    val startedAt: LocalDateTime?,
    val completedAt: LocalDateTime?,
    val customerNotes: String?,
    val internalNotes: String?,
    val invoiceId: UUID?,
    val createdBy: UUID?,
    val updatedBy: UUID?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val deletedAt: LocalDateTime?,
    val syncState: SyncStatus,
    val syncPriority: SyncPriority,
    val services: List<AppointmentService>,
    val staff: List<AppointmentStaff>,
    val timeline: List<AppointmentTimeline>,
    val reminders: List<AppointmentReminder>
) {
    val estimatedTotal: BigDecimal
        get() = services.fold(BigDecimal.ZERO) { acc, service -> acc + service.price }
}
