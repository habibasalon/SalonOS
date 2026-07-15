package com.habiba.salonos.customers.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habiba.salonos.customers.domain.CustomerStatus
import com.habiba.salonos.sync.SyncStatus
import java.time.LocalDateTime
import java.util.UUID

@Entity(
    tableName = "customers",
    indices = [
        Index(value = ["branchId"]),
        Index(value = ["createdAt"]),
        Index(value = ["status"]),
        Index(value = ["syncState"]),
        Index(value = ["deletedAt"]),
        Index(value = ["phone"])
    ]
)
data class CustomerEntity(
    @PrimaryKey
    val id: UUID,
    val branchId: UUID,
    val firstName: String,
    val lastName: String,
    val phone: String?,
    val alternatePhone: String?,
    val email: String?,
    val gender: String?,
    val birthday: LocalDateTime?,
    val anniversary: LocalDateTime?,
    val address: String?,
    val city: String?,
    val notes: String?,
    val referralSource: String?,
    val preferredStaffId: UUID?,
    val preferredLanguage: String?,
    val loyaltyPoints: Int,
    val totalVisits: Int,
    val totalSpentMinor: Long,
    val totalSpentCurrency: String,
    val lastVisit: LocalDateTime?,
    val status: CustomerStatus,
    val syncState: SyncStatus,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val deletedAt: LocalDateTime?
)
