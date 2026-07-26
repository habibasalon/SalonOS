package com.habiba.salonos.appointments.sync

import com.habiba.salonos.appointments.domain.Appointment
import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.serializer.CanonicalSyncPayload
import com.habiba.salonos.sync.serializer.putNullable
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.math.RoundingMode

object AppointmentSyncPayloads {
    fun aggregatePayload(
        appointment: Appointment,
        operation: SyncOperation,
        organizationId: String,
        entityVersion: Long
    ): String {
        return CanonicalSyncPayload.encode(
            entityType = SyncEntityType.APPOINTMENT,
            entityId = appointment.id.toString(),
            operation = operation,
            entityVersion = entityVersion,
            organizationId = organizationId,
            branchId = appointment.branchId.toString(),
            updatedAt = appointment.updatedAt.toString(),
            deletedAt = appointment.deletedAt?.toString(),
            data = buildJsonObject {
                put("appointmentNumber", appointment.appointmentNumber)
                put("customerId", appointment.customerId.toString())
                putNullable("resourceId", appointment.resourceId?.toString())
                put("employeeId", appointment.employeeId.toString())
                put("date", appointment.date.toString())
                put("startTime", appointment.startTime.toString())
                put("endTime", appointment.endTime.toString())
                put("durationMinutes", appointment.durationMinutes)
                put("status", appointment.status.name)
                put("source", appointment.source.name)
                put("colorLabel", appointment.colorLabel.name)
                put("isWalkIn", appointment.isWalkIn)
                putNullable("parentAppointmentId", appointment.parentAppointmentId?.toString())
                putNullable("recurrenceRule", appointment.recurrenceRule)
                putNullable("checkedInAt", appointment.checkedInAt?.toString())
                putNullable("startedAt", appointment.startedAt?.toString())
                putNullable("completedAt", appointment.completedAt?.toString())
                putNullable("customerNotes", appointment.customerNotes)
                putNullable("internalNotes", appointment.internalNotes)
                putNullable("invoiceId", appointment.invoiceId?.toString())
                putNullable("createdBy", appointment.createdBy?.toString())
                putNullable("updatedBy", appointment.updatedBy?.toString())
                put("createdAt", appointment.createdAt.toString())
                put("services", buildJsonArray {
                    appointment.services.forEachIndexed { index, service ->
                        add(buildJsonObject {
                            put("id", stableServiceLineId(appointment.id.toString(), service.serviceId.toString(), index))
                            put("serviceId", service.serviceId.toString())
                            put("priceMinor", service.price.setScale(Money.BUSINESS_CURRENCY.decimalPlaces, RoundingMode.HALF_UP).movePointRight(Money.BUSINESS_CURRENCY.decimalPlaces).longValueExact())
                            put("priceCurrency", Money.BUSINESS_CURRENCY.code)
                            put("durationMinutes", service.durationMinutes)
                        })
                    }
                })
            }
        )
    }

    private fun stableServiceLineId(appointmentId: String, serviceId: String, index: Int): String {
        return java.util.UUID.nameUUIDFromBytes("$appointmentId:$serviceId:$index".toByteArray()).toString()
    }
}
