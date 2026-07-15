package com.habiba.salonos.sync.serializer

import com.habiba.salonos.shared.security.ForbiddenSyncFields
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncOperation
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put

object CanonicalSyncPayload {
    const val SCHEMA_VERSION = 1

    val json: Json = Json {
        explicitNulls = false
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun encode(
        entityType: SyncEntityType,
        entityId: String,
        operation: SyncOperation,
        entityVersion: Long,
        organizationId: String,
        branchId: String,
        updatedAt: String,
        deletedAt: String? = null,
        data: JsonObject? = null
    ): String {
        val remoteOperation = operation.remoteEnvelopeName()
        val payload = buildJsonObject {
            put("entityType", entityType.name)
            put("entityId", entityId)
            put("operation", remoteOperation)
            put("schemaVersion", SCHEMA_VERSION)
            put("entityVersion", entityVersion)
            put("organizationId", organizationId)
            put("branchId", branchId)
            put("updatedAt", updatedAt)
            putNullable("deletedAt", deletedAt)
            if (remoteOperation == SyncOperation.DELETE.name) {
                put("data", data ?: buildJsonObject { put("tombstone", true) })
            } else {
                put("data", requireNotNull(data) { "UPSERT sync payload requires data" })
            }
        }
        return json.encodeToString(JsonElement.serializer(), payload).also(::requireValidPayload)
    }

    fun requireValidPayload(payloadJson: String): JsonObject {
        val parsed = runCatching { json.parseToJsonElement(payloadJson) }
            .getOrElse { throw IllegalArgumentException("Sync payload must be valid JSON", it) }
        require(parsed is JsonObject) { "Sync payload must be a JSON object" }
        require(parsed.isNotEmpty()) { "Sync payload must not be empty" }
        requireNoForbiddenPinFields(parsed)

        val entityId = parsed.stringValue("entityId")
        val operation = parsed.stringValue("operation")
        val schemaVersion = parsed.longValue("schemaVersion")?.toInt()
        require(!entityId.isNullOrBlank()) { "Sync payload missing entityId" }
        require(!parsed.stringValue("entityType").isNullOrBlank()) { "Sync payload missing entityType" }
        require(operation == SyncOperation.UPSERT.name || operation == SyncOperation.DELETE.name) {
            "Sync payload operation must be UPSERT or DELETE"
        }
        require(schemaVersion == SCHEMA_VERSION) { "Unsupported sync schema version" }
        require(!parsed.stringValue("updatedAt").isNullOrBlank()) { "Sync payload missing updatedAt" }
        require(!parsed.stringValue("branchId").isNullOrBlank()) { "Sync payload missing branchId" }
        require(!parsed.stringValue("organizationId").isNullOrBlank()) { "Sync payload missing organizationId" }
        require(parsed.longValue("entityVersion") != null) { "Sync payload missing entityVersion" }

        val data = parsed["data"]
        if (operation == SyncOperation.UPSERT.name) {
            require(data is JsonObject && data.isNotEmpty()) { "UPSERT sync payload requires non-empty data" }
        } else {
            require(!parsed.stringValue("deletedAt").isNullOrBlank()) { "DELETE sync payload requires deletedAt" }
        }
        return parsed
    }

    fun requireValidMutationPayload(
        payloadJson: String,
        entityType: SyncEntityType,
        entityId: String,
        operation: SyncOperation
    ) {
        require(entityId.isNotBlank()) { "Sync mutation missing entityId" }
        val parsed = requireValidPayload(payloadJson)
        require(parsed.stringValue("entityId") == entityId) {
            "Sync mutation entityId does not match payload entityId"
        }
        require(parsed.stringValue("entityType") == entityType.name) {
            "Sync mutation entityType does not match payload entityType"
        }
        require(parsed.stringValue("operation") == operation.remoteEnvelopeName()) {
            "Sync mutation operation does not match payload operation"
        }
    }

    fun JsonObject.stringValue(name: String): String? {
        return (this[name] as? JsonPrimitive)?.contentOrNull
    }

    fun JsonObject.longValue(name: String): Long? {
        return (this[name] as? JsonPrimitive)?.contentOrNull?.toLongOrNull()
    }
}

fun SyncOperation.remoteEnvelopeName(): String = when (this) {
    SyncOperation.CREATE,
    SyncOperation.UPDATE,
    SyncOperation.UPSERT,
    SyncOperation.VOID,
    SyncOperation.REFUND,
    SyncOperation.APPLY_CREDIT -> SyncOperation.UPSERT.name
    SyncOperation.DELETE -> SyncOperation.DELETE.name
}

fun JsonObjectBuilder.putNullable(name: String, value: String?) {
    if (value == null) put(name, JsonNull) else put(name, value)
}

fun JsonObjectBuilder.putNullableInt(name: String, value: Int?) {
    if (value == null) put(name, JsonNull) else put(name, value)
}

fun JsonObjectBuilder.putNullableLong(name: String, value: Long?) {
    if (value == null) put(name, JsonNull) else put(name, value)
}

private fun requireNoForbiddenPinFields(element: JsonElement) {
    when (element) {
        is JsonObject -> {
            element.keys.forEach { key ->
                require(key !in ForbiddenSyncFields.pinCredentialNames) {
                    "PIN credential fields must never enter sync payloads"
                }
            }
            element.values.forEach(::requireNoForbiddenPinFields)
        }
        is JsonArray -> element.forEach(::requireNoForbiddenPinFields)
        else -> Unit
    }
}
