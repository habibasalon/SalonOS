package com.habiba.salonos.shared.supabase

import com.habiba.salonos.BuildConfig

/**
 * Contains configuration parameters for connecting to the Supabase backend.
 * Values are securely injected via BuildConfig.
 */
object SupabaseConfig {
    val PROJECT_URL: String = normalizeProjectUrl(BuildConfig.SUPABASE_URL)
    val ANON_KEY: String = cleanConfigValue(BuildConfig.SUPABASE_ANON_KEY)

    val isConfigured: Boolean
        get() = PROJECT_URL.isNotBlank() &&
            ANON_KEY.isNotBlank() &&
            PROJECT_URL != "PLACEHOLDER_URL" &&
            ANON_KEY != "PLACEHOLDER_KEY"

    fun cleanConfigValue(value: String): String {
        return value.trim()
            .removeSurrounding("\"")
            .removeSurrounding("'")
            .trim()
    }

    fun normalizeProjectUrl(value: String): String {
        val cleaned = cleanConfigValue(value)
            .removeSuffix("/")
            .substringBefore("/rest/v1")
            .substringBefore("/auth/v1")
            .removeSuffix("/")
        return cleaned
    }
}
