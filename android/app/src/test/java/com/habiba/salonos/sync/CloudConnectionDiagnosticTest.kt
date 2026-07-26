package com.habiba.salonos.sync

import com.habiba.salonos.shared.supabase.SupabaseConfig
import com.habiba.salonos.sync.remote.CloudConnectionDiagnosticResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CloudConnectionDiagnosticTest {
    @Test
    fun normalizesSupabaseUrlWithoutAuthOrRestPath() {
        assertEquals(
            "https://example.supabase.co",
            SupabaseConfig.normalizeProjectUrl("  \"https://example.supabase.co/auth/v1\"  ")
        )
        assertEquals(
            "https://example.supabase.co",
            SupabaseConfig.normalizeProjectUrl("'https://example.supabase.co/rest/v1/'")
        )
    }

    @Test
    fun missingConfigurationDisplayIsSafe() {
        val result = CloudConnectionDiagnosticResult(
            configurationPresent = false,
            urlHost = null,
            dnsSuccess = null,
            connectivitySuccess = null,
            httpStatus = null,
            exceptionClass = null,
            authErrorCode = null,
            safeMessage = "Cloud configuration missing"
        )

        assertTrue(result.toSafeDisplayText().contains("Configuration present: no"))
        assertTrue(result.toSafeDisplayText().contains("Cloud configuration missing"))
    }

    @Test
    fun networkAndServerFailuresRemainDistinct() {
        val dnsFailure = CloudConnectionDiagnosticResult(
            configurationPresent = true,
            urlHost = "missing.example",
            dnsSuccess = false,
            connectivitySuccess = false,
            httpStatus = null,
            exceptionClass = "UnknownHostException",
            authErrorCode = null,
            safeMessage = "Cannot reach cloud service"
        )
        val serverFailure = CloudConnectionDiagnosticResult(
            configurationPresent = true,
            urlHost = "example.supabase.co",
            dnsSuccess = true,
            connectivitySuccess = true,
            httpStatus = 500,
            exceptionClass = null,
            authErrorCode = "unexpected_failure",
            safeMessage = "Cloud service returned HTTP 500"
        )

        assertTrue(dnsFailure.toSafeDisplayText().contains("DNS/connectivity: DNS failed"))
        assertTrue(serverFailure.toSafeDisplayText().contains("HTTP status: 500"))
        assertTrue(serverFailure.toSafeDisplayText().contains("Auth error code: unexpected_failure"))
    }
}
