package com.habiba.salonos.catalog.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habiba.salonos.catalog.domain.model.CatalogItemStatus
import com.habiba.salonos.catalog.domain.model.CatalogItemType
import com.habiba.salonos.sync.SyncStatus
import java.time.LocalDateTime
import java.util.UUID

@Entity(
    tableName = "catalog_categories",
    indices = [
        Index(value = ["organizationId"]),
        Index(value = ["branchId"]),
        Index(value = ["type"]),
        Index(value = ["name"]),
        Index(value = ["status"]),
        Index(value = ["syncState"]),
        Index(value = ["deletedAt"])
    ]
)
data class CatalogCategoryEntity(
    @PrimaryKey val id: UUID,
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
