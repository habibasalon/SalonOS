package com.habiba.salonos.appointments.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "appointment_services",
    foreignKeys = [
        ForeignKey(
            entity = AppointmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["appointmentId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [Index(value = ["appointmentId"]), Index(value = ["serviceId"])]
)
data class AppointmentServiceEntity(
    @androidx.room.PrimaryKey(autoGenerate = true) val id: Int = 0,
    val appointmentId: java.util.UUID,
    val serviceId: java.util.UUID,
    val price: String, // Stored as String for BigDecimal conversion
    val durationMinutes: Int
)
