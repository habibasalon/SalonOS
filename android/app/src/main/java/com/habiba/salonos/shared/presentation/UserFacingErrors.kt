package com.habiba.salonos.shared.presentation

object UserFacingErrors {
    fun saveFailure(error: Throwable, fallback: String = "Could not save the record. Please try again."): String {
        val message = error.message.orEmpty()
        return if (
            message.contains("sync payload", ignoreCase = true) ||
            message.contains("foreign key", ignoreCase = true) ||
            message.contains("SQLITE_CONSTRAINT_FOREIGNKEY", ignoreCase = true)
        ) {
            fallback
        } else {
            error.message ?: fallback
        }
    }

    fun loginFailure(error: Throwable): String {
        return if (error.message?.contains("sync payload", ignoreCase = true) == true) {
            "Could not complete setup. Please try again."
        } else {
            error.message ?: "Login failed"
        }
    }
}
