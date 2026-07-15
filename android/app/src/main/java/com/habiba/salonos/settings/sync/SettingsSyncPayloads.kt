package com.habiba.salonos.settings.sync

import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.serializer.CanonicalSyncPayload
import com.habiba.salonos.sync.serializer.putNullable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.LocalDateTime

object SettingsSyncPayloads {
    fun payload(
        entityType: String,
        id: String,
        version: Long,
        branchId: String,
        organizationId: String,
        fields: Map<String, String?>,
        operation: SyncOperation = SyncOperation.UPSERT,
        updatedAt: LocalDateTime = LocalDateTime.now(),
        deletedAt: LocalDateTime? = null
    ): String = CanonicalSyncPayload.encode(
        entityType = SyncEntityType.valueOf(entityType),
        entityId = id,
        operation = operation,
        entityVersion = version,
        organizationId = organizationId,
        branchId = branchId,
        updatedAt = updatedAt.toString(),
        deletedAt = deletedAt?.toString(),
        data = buildJsonObject {
            put("id", id)
            put("version", version)
            fields.forEach { (key, value) -> putNullable(key, value) }
        }
    )
}
