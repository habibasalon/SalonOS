package com.habiba.salonos.appointments.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habiba.salonos.appointments.domain.AppointmentColor
import com.habiba.salonos.appointments.domain.AppointmentStatus
import com.habiba.salonos.appointments.domain.BookingSource
import com.habiba.salonos.appointments.domain.SyncPriority
import com.habiba.salonos.sync.SyncStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

@Entity(
    tableName = "appointments",
    indices = [
        Index(value = ["branchId", "appointmentNumber"], unique = true),
        Index(value = ["customerId"]),
        Index(value = ["date", "employeeId"]),
        Index(value = ["date"]),
        Index(value = ["status"]),
        Index(value = ["source"]),
        Index(value = ["employeeId"]),
        Index(value = ["branchId"]),
        Index(value = ["syncState"]),
        Index(value = ["deletedAt"])
    ]
)
data class AppointmentEntity(
    @PrimaryKey val id: UUID,
    val appointmentNumber: String,
    val customerId: UUID,
    val branchId: UUID,
    val resourceId: UUID?,
    val employeeId: UUID,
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
    val syncPriority: SyncPriority
)
