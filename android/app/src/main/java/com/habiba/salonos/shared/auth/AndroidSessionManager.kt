package com.habiba.salonos.shared.auth

import android.content.Context
import android.content.SharedPreferences
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.user.UserSession
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Persists the Supabase UserSession in Android SharedPreferences.
 * Used by Supabase GoTrue to automatically save, load, and delete sessions.
 */
class AndroidSessionManager(context: Context) : SessionManager {
    private val prefs: SharedPreferences = context.getSharedPreferences("supabase_session", Context.MODE_PRIVATE)
    
    override suspend fun saveSession(session: UserSession) {
        val sessionJson = Json.encodeToString(session)
        prefs.edit().putString("session", sessionJson).apply()
    }

    override suspend fun loadSession(): UserSession? {
        val sessionJson = prefs.getString("session", null) ?: return null
        return try {
            Json.decodeFromString<UserSession>(sessionJson)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun deleteSession() {
        prefs.edit().remove("session").apply()
    }
}
