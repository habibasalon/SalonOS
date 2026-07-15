package com.habiba.salonos.appointments.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDateTime
import java.util.UUID

@Entity(
    tableName = "appointment_reminders",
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
data class AppointmentReminderEntity(
    @PrimaryKey val id: UUID,
    val appointmentId: UUID,
    val channel: String,
    val scheduledAt: LocalDateTime,
    val sentAt: LocalDateTime?,
    val status: String,
    val attempts: Int
)
