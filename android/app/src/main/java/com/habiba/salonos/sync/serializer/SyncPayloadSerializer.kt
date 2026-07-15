package com.habiba.salonos.sync.serializer

import com.habiba.salonos.customers.data.local.CustomerEntity
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncOperation
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.LocalDateTime

class SyncPayloadSerializer(
    private val json: Json = Json {
        explicitNulls = false
        encodeDefaults = true
    }
) {
    fun serializeCustomer(
        customer: CustomerEntity,
        operation: SyncOperation,
        organizationId: String,
        entityVersion: Long
    ): String {
        return CanonicalSyncPayload.encode(
            entityId = customer.id.toString(),
            entityType = SyncEntityType.CUSTOMER,
            operation = operation,
            updatedAt = customer.updatedAt.toString(),
            deletedAt = customer.deletedAt?.toString(),
            branchId = customer.branchId.toString(),
            organizationId = organizationId,
            entityVersion = entityVersion,
            data = buildJsonObject {
                put("firstName", customer.firstName)
                put("lastName", customer.lastName)
                putNullable("phone", customer.phone)
                putNullable("alternatePhone", customer.alternatePhone)
                putNullable("email", customer.email)
                putNullable("gender", customer.gender)
                putNullable("birthday", customer.birthday?.toString())
                putNullable("anniversary", customer.anniversary?.toString())
                putNullable("address", customer.address)
                putNullable("city", customer.city)
                putNullable("notes", customer.notes)
                putNullable("referralSource", customer.referralSource)
                putNullable("preferredStaffId", customer.preferredStaffId?.toString())
                putNullable("preferredLanguage", customer.preferredLanguage)
                put("loyaltyPoints", customer.loyaltyPoints)
                put("totalVisits", customer.totalVisits)
                put("totalSpentMinor", customer.totalSpentMinor)
                put("totalSpentCurrency", customer.totalSpentCurrency)
                putNullable("lastVisit", customer.lastVisit?.toString())
                put("status", customer.status.name)
                put("createdAt", customer.createdAt.toString())
            }
        )
    }

    fun tombstonePayload(
        entityId: String,
        entityType: SyncEntityType,
        branchId: String,
        organizationId: String,
        deletedAt: LocalDateTime,
        entityVersion: Long
    ): String {
        return CanonicalSyncPayload.encode(
            entityId = entityId,
            entityType = entityType,
            operation = SyncOperation.DELETE,
            updatedAt = deletedAt.toString(),
            deletedAt = deletedAt.toString(),
            branchId = branchId,
            organizationId = organizationId,
            entityVersion = entityVersion,
            data = buildJsonObject { put("tombstone", true) }
        )
    }

    fun requireValidPayload(payloadJson: String) {
        CanonicalSyncPayload.requireValidPayload(payloadJson)
    }

    fun requireValidMutationPayload(
        payloadJson: String,
        entityType: SyncEntityType,
        entityId: String,
        operation: SyncOperation
    ) {
        CanonicalSyncPayload.requireValidMutationPayload(payloadJson, entityType, entityId, operation)
    }
}
