package com.habiba.salonos.sync.domain

object IdempotencyKeyFactory {
    fun create(
        organizationId: String,
        branchId: String,
        deviceId: String,
        entityType: SyncEntityType,
        entityId: String,
        operation: SyncOperation,
        entityVersion: Long
    ): String {
        return listOf(
            organizationId,
            branchId,
            deviceId,
            entityType.name,
            entityId,
            operation.name,
            entityVersion.toString()
        ).joinToString(separator = ":")
    }
}
