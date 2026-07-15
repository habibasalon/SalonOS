package com.habiba.salonos.appointments.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "appointment_staff",
    foreignKeys = [
        ForeignKey(
            entity = AppointmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["appointmentId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [Index(value = ["appointmentId"]), Index(value = ["employeeId"])]
)
data class AppointmentStaffEntity(
    @androidx.room.PrimaryKey(autoGenerate = true) val id: Int = 0,
    val appointmentId: java.util.UUID,
    val employeeId: java.util.UUID,
    val role: String
)
