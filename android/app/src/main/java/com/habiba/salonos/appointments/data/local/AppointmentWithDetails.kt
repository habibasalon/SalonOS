package com.habiba.salonos.appointments.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class AppointmentWithDetails(
    @Embedded val appointment: AppointmentEntity,
    
    @Relation(
        parentColumn = "id",
        entityColumn = "appointmentId"
    )
    val services: List<AppointmentServiceEntity>,
    
    @Relation(
        parentColumn = "id",
        entityColumn = "appointmentId"
    )
    val staff: List<AppointmentStaffEntity>,

    @Relation(
        parentColumn = "id",
        entityColumn = "appointmentId"
    )
    val timeline: List<AppointmentTimelineEntity>,

    @Relation(
        parentColumn = "id",
        entityColumn = "appointmentId"
    )
    val reminders: List<AppointmentReminderEntity>
)
