package com.habiba.salonos.catalog.domain.model

import com.habiba.salonos.sync.SyncStatus
import java.time.LocalDateTime
import java.util.UUID

data class CatalogCategory(
    val id: UUID,
    val organizationId: String,
    val branchId: UUID,
    val name: String,
    val description: String?,
    val type: CatalogItemType?,
    val sortOrder: Int,
    val status: CatalogItemStatus,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val deletedAt: LocalDateTime?,
    val syncState: SyncStatus,
    val version: Long
)
