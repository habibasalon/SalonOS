package com.habiba.salonos.sync.remote

import com.habiba.salonos.shared.supabase.SupabaseConfig
import com.habiba.salonos.sync.domain.SyncMutation
import com.habiba.salonos.sync.serializer.CanonicalSyncPayload
import com.habiba.salonos.sync.serializer.remoteEnvelopeName
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.accept
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put

class SupabaseSyncApi(
    private val httpClient: HttpClient = HttpClient(CIO),
    private val projectUrl: String = SupabaseConfig.PROJECT_URL,
    private val anonKey: String = SupabaseConfig.ANON_KEY
) {
    suspend fun pushMutation(mutation: SyncMutation, accessToken: String): HttpResponse {
        val payload = CanonicalSyncPayload.requireValidPayload(mutation.payloadJson)
        mutation.entityType.name.toAggregateRpcName()?.let { rpcName ->
            return postAggregateRpc(rpcName, payload, mutation.idempotencyKey, accessToken)
        }
        val remoteTable = mutation.entityType.name.toRemoteTableName()
        val remoteRow = payload.toRemoteRow()
        if (remoteTable != null && remoteRow != null) {
            postRemoteRow(remoteTable, remoteRow, accessToken)
        }
        val receiptBody = CanonicalSyncPayload.json.encodeToString(
            kotlinx.serialization.json.JsonObject.serializer(),
            buildJsonObject {
                put("organization_id", mutation.organizationId)
                put("entity_type", mutation.entityType.name)
                put("entity_id", mutation.entityId)
                put("entity_version", mutation.entityVersion)
                put("operation", mutation.operation.remoteEnvelopeName())
                put("idempotency_key", mutation.idempotencyKey)
                put("payload", payload)
            }
        )

        return httpClient.post {
            url("${projectUrl.trimEnd('/')}/rest/v1/sync_mutation_receipts")
            header("apikey", anonKey)
            header("Idempotency-Key", mutation.idempotencyKey)
            header("Prefer", "resolution=ignore-duplicates,return=representation")
            bearerAuth(accessToken)
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(receiptBody)
        }
    }

    private suspend fun postAggregateRpc(rpcName: String, payload: JsonObject, idempotencyKey: String, accessToken: String): HttpResponse {
        val body = CanonicalSyncPayload.json.encodeToString(
            JsonObject.serializer(),
            buildJsonObject {
                put("payload", payload)
                put("idempotency_key", idempotencyKey)
            }
        )
        return httpClient.post {
            url("${projectUrl.trimEnd('/')}/rest/v1/rpc/$rpcName")
            header("apikey", anonKey)
            header("Idempotency-Key", idempotencyKey)
            bearerAuth(accessToken)
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(body)
        }
    }

    private suspend fun postRemoteRow(table: String, row: JsonObject, accessToken: String): HttpResponse {
        return httpClient.post {
            url("${projectUrl.trimEnd('/')}/rest/v1/$table")
            header("apikey", anonKey)
            header("Prefer", "resolution=merge-duplicates,return=representation")
            bearerAuth(accessToken)
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(CanonicalSyncPayload.json.encodeToString(JsonObject.serializer(), row))
        }
    }

    suspend fun fetchRows(
        table: String,
        organizationId: String,
        branchId: String?,
        updatedAfterIso: String?,
        updatedAfterId: String?,
        accessToken: String,
        limit: Int
    ): HttpResponse {
        return httpClient.get {
            url("${projectUrl.trimEnd('/')}/rest/v1/$table")
            header("apikey", anonKey)
            bearerAuth(accessToken)
            accept(ContentType.Application.Json)
            parameter("organization_id", "eq.$organizationId")
            branchId?.let { parameter("branch_id", "eq.$it") }
            if (updatedAfterIso != null && updatedAfterId != null) {
                parameter("or", "(updated_at.gt.$updatedAfterIso,and(updated_at.eq.$updatedAfterIso,id.gt.$updatedAfterId))")
            } else {
                updatedAfterIso?.let { parameter("updated_at", "gt.$it") }
            }
            parameter("order", "updated_at.asc,id.asc")
            parameter("limit", limit.toString())
        }
    }

    suspend fun fetchChildRows(
        table: String,
        organizationId: String,
        branchId: String,
        parentColumn: String,
        parentId: String,
        accessToken: String,
        limit: Int
    ): HttpResponse {
        return httpClient.get {
            url("${projectUrl.trimEnd('/')}/rest/v1/$table")
            header("apikey", anonKey)
            bearerAuth(accessToken)
            accept(ContentType.Application.Json)
            parameter("organization_id", "eq.$organizationId")
            parameter("branch_id", "eq.$branchId")
            parameter(parentColumn, "eq.$parentId")
            parameter("order", "created_at.asc,id.asc")
            parameter("limit", limit.toString())
        }
    }

    private fun String.toRemoteTableName(): String? = when (uppercase()) {
        "CUSTOMER" -> "customers"
        "CATALOG_ITEM" -> "catalog_items"
        "CATALOG_CATEGORY" -> "catalog_categories"
        "STOCK_MOVEMENT" -> "stock_movements"
        "BRANCH" -> "branches"
        else -> null
    }

    private fun String.toAggregateRpcName(): String? = when (uppercase()) {
        "APPOINTMENT" -> "upsert_appointment_aggregate"
        "INVOICE" -> "upsert_invoice_aggregate"
        "PAYMENT" -> "post_payment_aggregate"
        else -> null
    }

    private fun JsonObject.toRemoteRow(): JsonObject? {
        val entityType = stringValue("entityType") ?: return null
        val data = this["data"] as? JsonObject ?: return null
        return when (entityType) {
            "CUSTOMER" -> baseRemoteRow().plusJson {
                put("first_name", data.stringValue("firstName").orEmpty())
                put("last_name", data.stringValue("lastName").orEmpty())
                data.stringValue("phone")?.let { put("phone", it) }
                data.stringValue("email")?.let { put("email", it) }
                data.stringValue("notes")?.let { put("notes", it) }
                put("loyalty_points", data.longValue("loyaltyPoints") ?: 0L)
                put("total_visits", data.longValue("totalVisits") ?: 0L)
                put("total_spent_minor", data.longValue("totalSpentMinor") ?: 0L)
                put("total_spent_currency", data.stringValue("totalSpentCurrency") ?: "PKR")
                put("status", data.stringValue("status")?.lowercase() ?: "active")
            }
            "CATALOG_CATEGORY" -> baseRemoteRow().plusJson {
                put("name", data.stringValue("name").orEmpty())
                data.stringValue("description")?.let { put("description", it) }
                data.stringValue("type")?.let { put("type", it.lowercase()) }
                put("sort_order", data.longValue("sortOrder") ?: 0L)
                put("status", data.stringValue("status")?.lowercase() ?: "active")
            }
            "CATALOG_ITEM" -> baseRemoteRow().plusJson {
                put("item_type", data.stringValue("type")?.lowercase() ?: "service")
                data.stringValue("categoryId")?.let { put("category_id", it) }
                data.stringValue("sku")?.let { put("sku", it) }
                data.stringValue("barcode")?.let { put("barcode", it) }
                put("name", data.stringValue("name").orEmpty())
                data.stringValue("description")?.let { put("description", it) }
                put("status", data.stringValue("status")?.lowercase() ?: "active")
                put("base_price_minor", data.longValue("basePriceMinor") ?: 0L)
                put("base_price_currency", data.stringValue("basePriceCurrency") ?: "PKR")
                data.longValue("costPriceMinor")?.let { put("cost_price_minor", it) }
                data.stringValue("costPriceCurrency")?.let { put("cost_price_currency", it) }
                put("tax_rate_basis_points", data.longValue("taxRateBasisPoints") ?: 0L)
                put("track_inventory", data.booleanValue("trackInventory") ?: false)
                put("stock_quantity", data.longValue("stockQuantity") ?: 0L)
                data.longValue("lowStockThreshold")?.let { put("low_stock_threshold", it) }
            }
            "STOCK_MOVEMENT" -> baseRemoteRow().plusJson {
                put("catalog_item_id", data.stringValue("catalogItemId").orEmpty())
                put("movement_type", data.stringValue("movementType")?.lowercase() ?: "adjustment")
                put("quantity_delta", data.longValue("quantity") ?: 0L)
                data.stringValue("reason")?.let { put("reason", it) }
                data.stringValue("referenceType")?.let { put("reference_type", it) }
                data.stringValue("referenceId")?.let { put("reference_id", it) }
            }
            else -> null
        }
    }

    private fun JsonObject.baseRemoteRow(): JsonObject = buildJsonObject {
        put("id", requireNotNull(stringValue("entityId")))
        put("organization_id", requireNotNull(stringValue("organizationId")))
        put("branch_id", requireNotNull(stringValue("branchId")))
        put("version", requireNotNull(longValue("entityVersion")))
        put("updated_at", requireNotNull(stringValue("updatedAt")))
        stringValue("deletedAt")?.let { put("deleted_at", it) }
    }

    private fun JsonObject.plusJson(block: kotlinx.serialization.json.JsonObjectBuilder.() -> Unit): JsonObject {
        val original = this
        return buildJsonObject {
            original.forEach { (key, value) -> put(key, value) }
            block()
        }
    }

    private fun JsonObject.stringValue(name: String): String? = (this[name] as? JsonPrimitive)?.contentOrNull

    private fun JsonObject.longValue(name: String): Long? = (this[name] as? JsonPrimitive)?.contentOrNull?.toLongOrNull()

    private fun JsonObject.booleanValue(name: String): Boolean? = (this[name] as? JsonPrimitive)?.contentOrNull?.toBooleanStrictOrNull()
}
