package com.habiba.salonos.appointments.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habiba.salonos.appointments.domain.AppointmentStatus
import java.time.LocalDateTime
import java.util.UUID

@Entity(
    tableName = "appointment_timeline",
    foreignKeys = [
        ForeignKey(
            entity = AppointmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["appointmentId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [Index(value = ["appointmentId"])]
)
data class AppointmentTimelineEntity(
    @PrimaryKey val id: UUID,
    val appointmentId: UUID,
    val oldStatus: AppointmentStatus?,
    val newStatus: AppointmentStatus,
    val changedBy: UUID?,
    val timestamp: LocalDateTime
)
