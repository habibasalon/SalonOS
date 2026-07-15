package com.habiba.salonos.shared.supabase

import com.habiba.salonos.BuildConfig

/**
 * Contains configuration parameters for connecting to the Supabase backend.
 * Values are securely injected via BuildConfig.
 */
object SupabaseConfig {
    val PROJECT_URL: String = BuildConfig.SUPABASE_URL
    val ANON_KEY: String = BuildConfig.SUPABASE_ANON_KEY

    val isConfigured: Boolean
        get() = PROJECT_URL.isNotBlank() &&
            ANON_KEY.isNotBlank() &&
            PROJECT_URL != "PLACEHOLDER_URL" &&
            ANON_KEY != "PLACEHOLDER_KEY"
}
