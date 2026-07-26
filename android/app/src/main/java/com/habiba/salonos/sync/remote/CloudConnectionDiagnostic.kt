package com.habiba.salonos.sync.remote

import com.habiba.salonos.BuildConfig
import com.habiba.salonos.shared.supabase.SupabaseConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URI
import java.net.URL
import java.net.UnknownHostException

data class CloudConnectionDiagnosticResult(
    val configurationPresent: Boolean,
    val urlHost: String?,
    val dnsSuccess: Boolean?,
    val connectivitySuccess: Boolean?,
    val httpStatus: Int?,
    val exceptionClass: String?,
    val authErrorCode: String?,
    val safeMessage: String
) {
    fun toSafeDisplayText(): String = buildString {
        appendLine(safeMessage)
        appendLine("Configuration present: ${if (configurationPresent) "yes" else "no"}")
        appendLine("URL host: ${urlHost ?: "-"}")
        appendLine("DNS/connectivity: ${connectivityLabel()}")
        appendLine("HTTP status: ${httpStatus ?: "-"}")
        appendLine("Exception class: ${exceptionClass ?: "-"}")
        append("Auth error code: ${authErrorCode ?: "-"}")
    }

    private fun connectivityLabel(): String = when {
        dnsSuccess == false -> "DNS failed"
        connectivitySuccess == true -> "connected"
        connectivitySuccess == false -> "failed"
        else -> "-"
    }
}

class CloudConnectionDiagnostic {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun test(): CloudConnectionDiagnosticResult = withContext(Dispatchers.IO) {
        if (!BuildConfig.DEBUG) {
            return@withContext CloudConnectionDiagnosticResult(
                configurationPresent = false,
                urlHost = null,
                dnsSuccess = null,
                connectivitySuccess = null,
                httpStatus = null,
                exceptionClass = null,
                authErrorCode = null,
                safeMessage = "Cloud diagnostics are available in debug builds only."
            )
        }

        if (!SupabaseConfig.isConfigured) {
            return@withContext CloudConnectionDiagnosticResult(
                configurationPresent = false,
                urlHost = hostOrNull(SupabaseConfig.PROJECT_URL),
                dnsSuccess = null,
                connectivitySuccess = null,
                httpStatus = null,
                exceptionClass = null,
                authErrorCode = null,
                safeMessage = "Cloud configuration missing"
            )
        }

        val host = hostOrNull(SupabaseConfig.PROJECT_URL)
        if (host.isNullOrBlank()) {
            return@withContext CloudConnectionDiagnosticResult(
                configurationPresent = true,
                urlHost = null,
                dnsSuccess = false,
                connectivitySuccess = false,
                httpStatus = null,
                exceptionClass = IllegalArgumentException::class.java.simpleName,
                authErrorCode = null,
                safeMessage = "Cannot reach cloud service"
            )
        }

        try {
            InetAddress.getByName(host)
        } catch (error: UnknownHostException) {
            return@withContext CloudConnectionDiagnosticResult(
                configurationPresent = true,
                urlHost = host,
                dnsSuccess = false,
                connectivitySuccess = false,
                httpStatus = null,
                exceptionClass = error.javaClass.simpleName,
                authErrorCode = null,
                safeMessage = "Cannot reach cloud service"
            )
        }

        runCatching {
            val connection = URL("${SupabaseConfig.PROJECT_URL}/auth/v1/settings").openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 8_000
            connection.readTimeout = 8_000
            connection.setRequestProperty("apikey", SupabaseConfig.ANON_KEY)
            connection.setRequestProperty("Accept", "application/json")
            val status = connection.responseCode
            val authErrorCode = connection.safeErrorCode(status)
            connection.disconnect()
            CloudConnectionDiagnosticResult(
                configurationPresent = true,
                urlHost = host,
                dnsSuccess = true,
                connectivitySuccess = true,
                httpStatus = status,
                exceptionClass = null,
                authErrorCode = authErrorCode,
                safeMessage = status.toSafeMessage(authErrorCode)
            )
        }.getOrElse { error ->
            CloudConnectionDiagnosticResult(
                configurationPresent = true,
                urlHost = host,
                dnsSuccess = true,
                connectivitySuccess = false,
                httpStatus = null,
                exceptionClass = error.javaClass.simpleName,
                authErrorCode = null,
                safeMessage = "Cannot reach cloud service"
            )
        }
    }

    private fun hostOrNull(url: String): String? {
        return runCatching { URI(url).host }.getOrNull()
    }

    private fun HttpURLConnection.safeErrorCode(status: Int): String? {
        val body = runCatching {
            val source = if (status >= 400) errorStream else inputStream
            source?.bufferedReader()?.use { it.readText().take(2_048) }
        }.getOrNull().orEmpty()
        val parsed = runCatching { json.parseToJsonElement(body) as? JsonObject }.getOrNull()
        return (parsed?.get("error_code") as? JsonPrimitive)?.contentOrNull
            ?: (parsed?.get("code") as? JsonPrimitive)?.contentOrNull
    }

    private fun Int.toSafeMessage(authErrorCode: String?): String = when {
        this in 200..299 -> "Cloud connection reachable"
        this == 401 || this == 403 -> "Cloud credentials rejected"
        this >= 500 -> "Cloud service returned HTTP $this"
        authErrorCode != null -> "Cloud service returned auth error"
        else -> "Cloud service returned HTTP $this"
    }
}
