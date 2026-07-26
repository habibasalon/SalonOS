package com.habiba.salonos.sync.remote

import android.content.Context
import com.habiba.salonos.shared.supabase.SupabaseClientProvider
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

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
            CloudAuthResult.Error(it.toSafeCloudAuthMessage())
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

    private fun Throwable.toSafeCloudAuthMessage(): String = when (this) {
        is UnknownHostException,
        is SocketTimeoutException,
        is ConnectException,
        is SSLException -> "Cannot reach cloud service"
        is ClientRequestException -> when (response.status.value) {
            400, 401, 403 -> "Cloud credentials rejected"
            in 500..599 -> "Cloud service returned HTTP ${response.status.value}"
            else -> "Cloud login failed with HTTP ${response.status.value}"
        }
        is ServerResponseException -> "Cloud service returned HTTP ${response.status.value}"
        else -> "Cloud login failed."
    }
}
