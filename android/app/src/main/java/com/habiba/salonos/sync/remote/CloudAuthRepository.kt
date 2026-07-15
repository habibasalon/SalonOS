package com.habiba.salonos.sync.remote

import android.content.Context
import com.habiba.salonos.shared.supabase.SupabaseClientProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface SupabaseAuthRepository {
    suspend fun currentAccessToken(): String?
    suspend fun isCloudSessionAvailable(): Boolean = !currentAccessToken().isNullOrBlank()
}

interface CloudAuthRepository : SupabaseAuthRepository {
    suspend fun signInOwner(email: String, password: String): CloudAuthResult
    suspend fun restoreAccessToken(): CloudAuthResult
    suspend fun signOut()
}

sealed interface CloudAuthResult {
    data class Authenticated(val accessToken: String) : CloudAuthResult
    data object NeedsLogin : CloudAuthResult
    data class Error(val safeMessage: String) : CloudAuthResult
}

class SupabaseAuthDataSource(
    private val supabaseClient: SupabaseClient
) : CloudAuthRepository {
    constructor(context: Context) : this(SupabaseClientProvider.initialize(context.applicationContext))

    override suspend fun signInOwner(email: String, password: String): CloudAuthResult = withContext(Dispatchers.IO) {
        runCatching {
            supabaseClient.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            restoreAccessToken()
        }.getOrElse {
            CloudAuthResult.Error("Cloud login failed.")
        }
    }

    override suspend fun restoreAccessToken(): CloudAuthResult = withContext(Dispatchers.IO) {
        runCatching {
            supabaseClient.auth.loadFromStorage(true)
            val token = supabaseClient.auth.currentAccessTokenOrNull()
            if (token.isNullOrBlank()) {
                CloudAuthResult.NeedsLogin
            } else {
                CloudAuthResult.Authenticated(token)
            }
        }.getOrElse {
            CloudAuthResult.NeedsLogin
        }
    }

    override suspend fun currentAccessToken(): String? {
        return when (val result = restoreAccessToken()) {
            is CloudAuthResult.Authenticated -> result.accessToken
            is CloudAuthResult.Error,
            CloudAuthResult.NeedsLogin -> null
        }
    }

    override suspend fun signOut() {
        withContext(Dispatchers.IO) {
            runCatching { supabaseClient.auth.signOut() }
            runCatching { supabaseClient.auth.clearSession() }
        }
    }
}
