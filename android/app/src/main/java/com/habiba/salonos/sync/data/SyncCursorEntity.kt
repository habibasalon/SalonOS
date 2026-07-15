package com.habiba.salonos.sync.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habiba.salonos.sync.domain.SyncEntityType
import java.time.LocalDateTime

@Entity(
    tableName = "sync_cursors",
    indices = [
        Index(value = ["entityType", "branchId", "organizationId"], unique = true),
        Index(value = ["branchId"]),
        Index(value = ["organizationId"]),
        Index(value = ["lastPulledAt"])
    ]
)
data class SyncCursorEntity(
    @PrimaryKey val id: String,
    val entityType: SyncEntityType,
    val branchId: String,
    val organizationId: String,
    val lastPulledAt: LocalDateTime?,
    val remoteCursor: String?,
    val updatedAt: LocalDateTime
)
