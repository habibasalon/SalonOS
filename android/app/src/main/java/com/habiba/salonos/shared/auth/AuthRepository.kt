package com.habiba.salonos.shared.auth

import com.habiba.salonos.shared.network.Result
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

/**
 * Repository layer handling authentication operations via Supabase.
 */
class AuthRepository(
    private val supabaseClient: SupabaseClient
) {
    /**
     * Reactive state of the current session.
     * Can be observed by ViewModels to auto-navigate on logout/login.
     */
    val sessionStatus: StateFlow<SessionStatus> = supabaseClient.auth.sessionStatus

    suspend fun login(email: String, password: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            supabaseClient.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e, "Login failed: ${e.message}")
        }
    }

    suspend fun logout(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            supabaseClient.auth.signOut()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e, "Logout failed: ${e.message}")
        }
    }

    suspend fun refreshSession(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            supabaseClient.auth.refreshCurrentSession()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e, "Failed to refresh session: ${e.message}")
        }
    }

    fun currentUser() = supabaseClient.auth.currentUserOrNull()
}
