package com.habiba.salonos.sync.remote

import com.habiba.salonos.shared.supabase.SupabaseConfig
import com.habiba.salonos.sync.domain.SyncMutation
import com.habiba.salonos.sync.worker.RemoteChildRowsRequest
import com.habiba.salonos.sync.worker.RemoteChangeRequest
import com.habiba.salonos.sync.worker.RemoteChangeResult
import com.habiba.salonos.sync.worker.SyncPushResult
import com.habiba.salonos.sync.worker.SyncRemoteGateway
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

class SupabaseRemoteDataSource(
    private val syncApi: SupabaseSyncApi = SupabaseSyncApi(),
    private val authRepository: SupabaseAuthRepository
) : SyncRemoteGateway {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun pushMutation(mutation: SyncMutation): SyncPushResult {
        if (!SupabaseConfig.isConfigured) {
            return SyncPushResult.RetryableError("Supabase is not configured on this device", "SUPABASE_NOT_CONFIGURED")
        }
        val token = authRepository.currentAccessToken()
            ?: return SyncPushResult.AuthenticationRequired()

        return try {
            classifyPushResponse(syncApi.pushMutation(mutation, token))
        } catch (error: ClientRequestException) {
            classifyPushResponse(error.response)
        } catch (error: ServerResponseException) {
            SyncPushResult.RetryableError("Cloud service is temporarily unavailable", "REMOTE_${error.response.status.value}", error)
        } catch (error: Throwable) {
            SyncPushResult.RetryableError("Network is unavailable. Local changes remain pending.", "NETWORK_UNAVAILABLE", error)
        }
    }

    override suspend fun fetchRemoteChanges(request: RemoteChangeRequest): RemoteChangeResult {
        if (!SupabaseConfig.isConfigured) {
            return RemoteChangeResult.RetryableError("Supabase is not configured on this device", "SUPABASE_NOT_CONFIGURED")
        }
        val token = authRepository.currentAccessToken()
            ?: return RemoteChangeResult.AuthenticationRequired()

        return try {
            val response = syncApi.fetchRows(
                table = request.entityType.toRemoteTableName(),
                organizationId = request.organizationId,
                branchId = request.branchId,
                updatedAfterIso = request.cursorToken.cursorUpdatedAt() ?: request.lastPulledAt,
                updatedAfterId = request.cursorToken.cursorId(),
                accessToken = token,
                limit = request.limit
            )
            if (response.status != HttpStatusCode.OK) {
                return classifyPullFailure(response.status)
            }
            val body = response.body<String>()
            val rows = (json.parseToJsonElement(body) as? JsonArray).orEmpty().map { it.toString() }
            RemoteChangeResult.Page(rows = rows, nextCursorToken = rows.lastOrNull()?.remoteCursorToken(), lastRemoteVersion = rows.lastOrNull()?.remoteVersion())
        } catch (error: ClientRequestException) {
            classifyPullFailure(error.response.status)
        } catch (error: Throwable) {
            RemoteChangeResult.RetryableError("Network is unavailable. Pull sync will retry later.", "NETWORK_UNAVAILABLE")
        }
    }

    override suspend fun fetchRemoteChildRows(request: RemoteChildRowsRequest): RemoteChangeResult {
        if (!SupabaseConfig.isConfigured) {
            return RemoteChangeResult.RetryableError("Supabase is not configured on this device", "SUPABASE_NOT_CONFIGURED")
        }
        val token = authRepository.currentAccessToken()
            ?: return RemoteChangeResult.AuthenticationRequired()

        return try {
            val response = syncApi.fetchChildRows(
                table = request.table,
                organizationId = request.organizationId,
                branchId = request.branchId,
                parentColumn = request.parentColumn,
                parentId = request.parentId,
                accessToken = token,
                limit = request.limit
            )
            if (response.status != HttpStatusCode.OK) {
                return classifyPullFailure(response.status)
            }
            val body = response.body<String>()
            val rows = (json.parseToJsonElement(body) as? JsonArray).orEmpty().map { it.toString() }
            RemoteChangeResult.Page(rows = rows, nextCursorToken = null, lastRemoteVersion = rows.lastOrNull()?.remoteVersion())
        } catch (error: ClientRequestException) {
            classifyPullFailure(error.response.status)
        } catch (error: Throwable) {
            RemoteChangeResult.RetryableError("Network is unavailable. Pull sync will retry later.", "NETWORK_UNAVAILABLE")
        }
    }

    private suspend fun classifyPushResponse(response: HttpResponse): SyncPushResult {
        return when (response.status) {
            HttpStatusCode.Created, HttpStatusCode.OK -> SyncPushResult.Success(response.body<String>().remoteVersion())
            HttpStatusCode.Conflict -> SyncPushResult.Conflict("Remote version conflict", response.body<String>().remoteVersion())
            HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden -> SyncPushResult.AuthenticationRequired()
            HttpStatusCode.BadRequest, HttpStatusCode.UnprocessableEntity -> {
                val safeCode = response.safeFinancialErrorCode()
                when (safeCode) {
                    "FINALIZED_INVOICE_CONFLICT" -> SyncPushResult.PermanentError("Finalized invoice requires manual review", safeCode)
                    "PAYMENT_IDEMPOTENCY_MISMATCH" -> SyncPushResult.PermanentError("Payment idempotency mismatch requires manual review", safeCode)
                    "PAYMENT_EXCEEDS_OUTSTANDING" -> SyncPushResult.PermanentError("Payment exceeds outstanding invoice balance", safeCode)
                    "FINANCIAL_MANUAL_REVIEW" -> SyncPushResult.PermanentError("Financial sync requires manual review", safeCode)
                    else -> SyncPushResult.PermanentError("Cloud rejected the sync payload", safeCode ?: "REMOTE_VALIDATION_${response.status.value}")
                }
            }
            else -> {
                if (response.status.value in 500..599) {
                    SyncPushResult.RetryableError("Cloud service is temporarily unavailable", "REMOTE_${response.status.value}")
                } else {
                    SyncPushResult.PermanentError("Cloud rejected the sync request", "REMOTE_${response.status.value}")
                }
            }
        }
    }

    private fun classifyPullFailure(status: HttpStatusCode): RemoteChangeResult {
        return when (status) {
            HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden -> RemoteChangeResult.AuthenticationRequired()
            HttpStatusCode.BadRequest, HttpStatusCode.UnprocessableEntity -> RemoteChangeResult.PermanentError("Cloud rejected the pull request", "REMOTE_VALIDATION_${status.value}")
            else -> {
                if (status.value in 500..599) {
                    RemoteChangeResult.RetryableError("Cloud service is temporarily unavailable", "REMOTE_${status.value}")
                } else {
                    RemoteChangeResult.PermanentError("Cloud rejected the pull request", "REMOTE_${status.value}")
                }
            }
        }
    }

    private fun String.remoteVersion(): Long? {
        val parsed = runCatching { json.parseToJsonElement(this) }.getOrNull()
        return when (parsed) {
            is JsonObject -> (parsed["version"] as? JsonPrimitive)?.contentOrNull?.toLongOrNull()
            is JsonArray -> (parsed.lastOrNull() as? JsonObject)?.let { (it["version"] as? JsonPrimitive)?.contentOrNull?.toLongOrNull() }
            else -> null
        }
    }

    private fun String.remoteCursorToken(): String? {
        val parsed = runCatching { json.parseToJsonElement(this) as? JsonObject }.getOrNull() ?: return null
        val updatedAt = (parsed["updated_at"] as? JsonPrimitive)?.contentOrNull ?: return null
        val id = (parsed["id"] as? JsonPrimitive)?.contentOrNull ?: return null
        val version = (parsed["version"] as? JsonPrimitive)?.contentOrNull.orEmpty()
        return listOf(updatedAt, id, version).joinToString("|")
    }

    private fun String?.cursorUpdatedAt(): String? = this
        ?.takeIf { it.contains("|") }
        ?.substringBefore("|")
        ?.takeIf { it.isNotBlank() }

    private fun String?.cursorId(): String? = this
        ?.takeIf { it.contains("|") }
        ?.substringAfter("|")
        ?.substringBefore("|")
        ?.takeIf { it.isNotBlank() }

    private suspend fun HttpResponse.safeFinancialErrorCode(): String? {
        val body = runCatching { body<String>() }.getOrNull().orEmpty()
        return when {
            "FINALIZED_INVOICE_CONFLICT" in body -> "FINALIZED_INVOICE_CONFLICT"
            "PAYMENT_IDEMPOTENCY_MISMATCH" in body -> "PAYMENT_IDEMPOTENCY_MISMATCH"
            "PAYMENT_EXCEEDS_OUTSTANDING" in body -> "PAYMENT_EXCEEDS_OUTSTANDING"
            "FINANCIAL_MANUAL_REVIEW" in body -> "FINANCIAL_MANUAL_REVIEW"
            "RLS_DENIED" in body -> "RLS_DENIED"
            else -> null
        }
    }

    private fun String.toRemoteTableName(): String = when (uppercase()) {
        "CUSTOMER" -> "customers"
        "CATALOG_ITEM" -> "catalog_items"
        "CATALOG_CATEGORY" -> "catalog_categories"
        "STOCK_MOVEMENT" -> "stock_movements"
        "STAFF_MEMBER" -> "staff_members"
        "ROLE" -> "staff_roles"
        "BRANCH" -> "branches"
        "BUSINESS_PROFILE" -> "business_profiles"
        "BUSINESS_HOURS" -> "business_hours"
        "RECEIPT_SETTINGS" -> "receipt_settings"
        "INVOICE_SETTINGS" -> "invoice_settings"
        "APPOINTMENT_SETTINGS" -> "appointment_settings"
        "TAX_SETTINGS" -> "tax_settings"
        "DEVICE_SETTINGS" -> "device_settings"
        else -> lowercase()
    }
}
