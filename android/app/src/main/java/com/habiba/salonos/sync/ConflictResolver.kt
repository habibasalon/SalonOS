package com.habiba.salonos.sync

/**
 * Handles conflicts when the remote source of truth differs from the local pending change.
 * Implements Last-Write-Wins (LWW) or custom merge strategies.
 */
interface ConflictResolver {
    /**
     * Resolves a conflict between a local entity and a remote entity.
     * Returns the winning representation (usually JSON) or throws if unresolvable.
     */
    suspend fun resolveConflict(
        entityType: String,
        localPayloadJson: String,
        remotePayloadJson: String
    ): String
}

class DefaultConflictResolver : ConflictResolver {
    override suspend fun resolveConflict(
        entityType: String,
        localPayloadJson: String,
        remotePayloadJson: String
    ): String {
        // Implementation will depend on entityType.
        // For now, default to Last-Write-Wins (Server wins by default to avoid data corruption).
        return remotePayloadJson
    }
}
