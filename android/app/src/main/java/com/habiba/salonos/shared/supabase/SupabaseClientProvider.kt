package com.habiba.salonos.shared.supabase

import android.content.Context
import com.habiba.salonos.shared.auth.AndroidSessionManager

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest

/**
 * Provides a single, application-scoped instance of the SupabaseClient.
 * Initialization is lazy to ensure it's only created when first accessed.
 */
object SupabaseClientProvider {
    @Volatile
    private var instance: SupabaseClient? = null

    fun initialize(context: Context): SupabaseClient {
        return instance ?: synchronized(this) {
            instance ?: createSupabaseClient(
                supabaseUrl = SupabaseConfig.PROJECT_URL,
                supabaseKey = SupabaseConfig.ANON_KEY
            ) {
                install(Auth) {
                    sessionManager = AndroidSessionManager(context.applicationContext)
                    alwaysAutoRefresh = true
                    autoLoadFromStorage = true
                }
                install(Postgrest)
            }.also { instance = it }
        }
    }

    val client: SupabaseClient
        get() = instance ?: throw IllegalStateException("SupabaseClient is not initialized. Call initialize(context) first.")
}
