package com.habiba.salonos.sync.tenant

import android.content.Context
import com.habiba.salonos.shared.supabase.SupabaseConfig
import com.habiba.salonos.sync.domain.SyncContext
import com.habiba.salonos.sync.repository.SyncContextProvider
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.accept
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.url
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.util.UUID

class TenantSelectionRequiredException : IllegalStateException("TENANT_SELECTION_REQUIRED")

data class CloudTenantSelection(
    val organizationId: String,
    val branchId: String,
    val deviceId: String
)

sealed interface CloudTenantRefreshResult {
    data class Selected(val selection: CloudTenantSelection) : CloudTenantRefreshResult
    data object TenantSelectionRequired : CloudTenantRefreshResult
    data object AuthRequired : CloudTenantRefreshResult
    data class Error(val safeMessage: String) : CloudTenantRefreshResult
}

class CloudTenantContextStore(context: Context) : SyncContextProvider {
    private val preferences = context.applicationContext.getSharedPreferences("salonos_cloud_tenant", Context.MODE_PRIVATE)

    fun currentSelection(): CloudTenantSelection? {
        val organizationId = preferences.getString(KEY_ORGANIZATION_ID, null)?.takeIf { it.isNotBlank() }
        val branchId = preferences.getString(KEY_BRANCH_ID, null)?.takeIf { it.isNotBlank() }
        val deviceId = preferences.getString(KEY_DEVICE_ID, null)?.takeIf { it.isNotBlank() } ?: defaultDeviceId()
        return if (organizationId == null || branchId == null) null else CloudTenantSelection(organizationId, branchId, deviceId)
    }

    fun save(selection: CloudTenantSelection) {
        preferences.edit()
            .putString(KEY_ORGANIZATION_ID, selection.organizationId)
            .putString(KEY_BRANCH_ID, selection.branchId)
            .putString(KEY_DEVICE_ID, selection.deviceId)
            .apply()
    }

    fun clear() {
        preferences.edit().clear().apply()
    }

    override fun forBranch(branchId: String): SyncContext {
        return selectedContextOrNull(branchId) ?: throw TenantSelectionRequiredException()
    }

    override fun selectedContextOrNull(branchId: String): SyncContext? {
        val selection = currentSelection() ?: return null
        return SyncContext(
            organizationId = selection.organizationId,
            branchId = selection.branchId,
            deviceId = selection.deviceId
        )
    }

    override fun currentContextOrNull(): SyncContext? {
        val selection = currentSelection() ?: return null
        return SyncContext(
            organizationId = selection.organizationId,
            branchId = selection.branchId,
            deviceId = selection.deviceId
        )
    }

    companion object {
        private const val KEY_ORGANIZATION_ID = "organization_id"
        private const val KEY_BRANCH_ID = "branch_id"
        private const val KEY_DEVICE_ID = "device_id"

        fun defaultDeviceId(): String = "android-${UUID.nameUUIDFromBytes("salonos-device".toByteArray())}"
    }
}

class CloudTenantContextRepository(
    private val store: CloudTenantContextStore,
    private val httpClient: HttpClient = HttpClient(CIO),
    private val projectUrl: String = SupabaseConfig.PROJECT_URL,
    private val anonKey: String = SupabaseConfig.ANON_KEY
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun refresh(accessToken: String?): CloudTenantRefreshResult {
        if (accessToken.isNullOrBlank()) return CloudTenantRefreshResult.AuthRequired
        if (!SupabaseConfig.isConfigured) return CloudTenantRefreshResult.Error("Cloud configuration missing")

        return try {
            val memberships = fetchRows(
                accessToken = accessToken,
                table = "organization_memberships",
                parameters = mapOf(
                    "select" to "organization_id,status",
                    "status" to "eq.active"
                )
            )
            val organizationIds = memberships
                .mapNotNull { it.stringValue("organization_id") }
                .distinct()
            if (organizationIds.size != 1) {
                store.clear()
                return CloudTenantRefreshResult.TenantSelectionRequired
            }

            val branches = fetchRows(
                accessToken = accessToken,
                table = "branches",
                parameters = mapOf(
                    "select" to "id,organization_id",
                    "organization_id" to "eq.${organizationIds.single()}"
                )
            )
            val validBranches = branches
                .filter { it.stringValue("organization_id") == organizationIds.single() }
                .mapNotNull { it.stringValue("id") }
                .distinct()
            if (validBranches.size != 1) {
                store.clear()
                return CloudTenantRefreshResult.TenantSelectionRequired
            }

            val selection = CloudTenantSelection(
                organizationId = organizationIds.single(),
                branchId = validBranches.single(),
                deviceId = store.currentSelection()?.deviceId ?: CloudTenantContextStore.defaultDeviceId()
            )
            store.save(selection)
            CloudTenantRefreshResult.Selected(selection)
        } catch (error: ClientRequestException) {
            if (error.response.status == HttpStatusCode.Unauthorized || error.response.status == HttpStatusCode.Forbidden) {
                CloudTenantRefreshResult.AuthRequired
            } else {
                CloudTenantRefreshResult.Error("Cloud tenant lookup failed with HTTP ${error.response.status.value}")
            }
        } catch (error: ServerResponseException) {
            CloudTenantRefreshResult.Error("Cloud service returned HTTP ${error.response.status.value}")
        } catch (_: Throwable) {
            CloudTenantRefreshResult.Error("Cannot reach cloud service")
        }
    }

    fun clear() = store.clear()

    private suspend fun fetchRows(accessToken: String, table: String, parameters: Map<String, String>): List<JsonObject> {
        val response = httpClient.get {
            url("${projectUrl.trimEnd('/')}/rest/v1/$table")
            header("apikey", anonKey)
            bearerAuth(accessToken)
            accept(ContentType.Application.Json)
            parameters.forEach { (key, value) -> parameter(key, value) }
        }
        val parsed = json.parseToJsonElement(response.bodyAsText()) as? JsonArray ?: return emptyList()
        return parsed.mapNotNull { it as? JsonObject }
    }
}

private fun JsonObject.stringValue(name: String): String? = (this[name] as? JsonPrimitive)?.contentOrNull
