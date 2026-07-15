package com.habiba.salonos.appointments.mapper

import com.habiba.salonos.appointments.data.local.AppointmentEntity
import com.habiba.salonos.appointments.data.local.AppointmentReminderEntity
import com.habiba.salonos.appointments.data.local.AppointmentServiceEntity
import com.habiba.salonos.appointments.data.local.AppointmentStaffEntity
import com.habiba.salonos.appointments.data.local.AppointmentTimelineEntity
import com.habiba.salonos.appointments.data.local.AppointmentWithDetails
import com.habiba.salonos.appointments.domain.Appointment
import com.habiba.salonos.appointments.domain.AppointmentReminder
import com.habiba.salonos.appointments.domain.AppointmentService
import com.habiba.salonos.appointments.domain.AppointmentStaff
import com.habiba.salonos.appointments.domain.AppointmentTimeline
import java.math.BigDecimal

fun AppointmentWithDetails.toDomainModel(): Appointment {
    return Appointment(
        id = appointment.id,
        appointmentNumber = appointment.appointmentNumber,
        customerId = appointment.customerId,
        branchId = appointment.branchId,
        resourceId = appointment.resourceId,
        employeeId = appointment.employeeId,
        date = appointment.date,
        startTime = appointment.startTime,
        endTime = appointment.endTime,
        durationMinutes = appointment.durationMinutes,
        status = appointment.status,
        source = appointment.source,
        colorLabel = appointment.colorLabel,
        isWalkIn = appointment.isWalkIn,
        parentAppointmentId = appointment.parentAppointmentId,
        recurrenceRule = appointment.recurrenceRule,
        checkedInAt = appointment.checkedInAt,
        startedAt = appointment.startedAt,
        completedAt = appointment.completedAt,
        customerNotes = appointment.customerNotes,
        internalNotes = appointment.internalNotes,
        invoiceId = appointment.invoiceId,
        createdBy = appointment.createdBy,
        updatedBy = appointment.updatedBy,
        createdAt = appointment.createdAt,
        updatedAt = appointment.updatedAt,
        deletedAt = appointment.deletedAt,
        syncState = appointment.syncState,
        syncPriority = appointment.syncPriority,
        services = services.map { it.toDomainModel() },
        staff = staff.map { it.toDomainModel() },
        timeline = timeline.map { it.toDomainModel() },
        reminders = reminders.map { it.toDomainModel() }
    )
}

fun Appointment.toEntity(): AppointmentEntity {
    return AppointmentEntity(
        id = id,
        appointmentNumber = appointmentNumber,
        customerId = customerId,
        branchId = branchId,
        resourceId = resourceId,
        employeeId = employeeId,
        date = date,
        startTime = startTime,
        endTime = endTime,
        durationMinutes = durationMinutes,
        status = status,
        source = source,
        colorLabel = colorLabel,
        isWalkIn = isWalkIn,
        parentAppointmentId = parentAppointmentId,
        recurrenceRule = recurrenceRule,
        checkedInAt = checkedInAt,
        startedAt = startedAt,
        completedAt = completedAt,
        customerNotes = customerNotes,
        internalNotes = internalNotes,
        invoiceId = invoiceId,
        createdBy = createdBy,
        updatedBy = updatedBy,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        syncState = syncState,
        syncPriority = syncPriority
    )
}

fun AppointmentServiceEntity.toDomainModel(): AppointmentService {
    return AppointmentService(
        appointmentId = appointmentId,
        serviceId = serviceId,
        price = BigDecimal(price),
        durationMinutes = durationMinutes
    )
}

fun AppointmentService.toEntity(): AppointmentServiceEntity {
    return AppointmentServiceEntity(
        appointmentId = appointmentId,
        serviceId = serviceId,
        price = price.toPlainString(),
        durationMinutes = durationMinutes
    )
}

fun AppointmentStaffEntity.toDomainModel(): AppointmentStaff {
    return AppointmentStaff(
        appointmentId = appointmentId,
        employeeId = employeeId,
        role = role
    )
}

fun AppointmentStaff.toEntity(): AppointmentStaffEntity {
    return AppointmentStaffEntity(
        appointmentId = appointmentId,
        employeeId = employeeId,
        role = role
    )
}

fun AppointmentTimelineEntity.toDomainModel(): AppointmentTimeline {
    return AppointmentTimeline(
        id = id,
        appointmentId = appointmentId,
        oldStatus = oldStatus,
        newStatus = newStatus,
        changedBy = changedBy,
        timestamp = timestamp
    )
}

fun AppointmentTimeline.toEntity(): AppointmentTimelineEntity {
    return AppointmentTimelineEntity(
        id = id,
        appointmentId = appointmentId,
        oldStatus = oldStatus,
        newStatus = newStatus,
        changedBy = changedBy,
        timestamp = timestamp
    )
}

fun AppointmentReminderEntity.toDomainModel(): AppointmentReminder {
    return AppointmentReminder(
        id = id,
        appointmentId = appointmentId,
        channel = channel,
        scheduledAt = scheduledAt,
        sentAt = sentAt,
        status = status,
        attempts = attempts
    )
}

fun AppointmentReminder.toEntity(): AppointmentReminderEntity {
    return AppointmentReminderEntity(
        id = id,
        appointmentId = appointmentId,
        channel = channel,
        scheduledAt = scheduledAt,
        sentAt = sentAt,
        status = status,
        attempts = attempts
    )
}
