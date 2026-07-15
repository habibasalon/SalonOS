package com.habiba.salonos.customers.domain

import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.shared.domain.money.Money
import java.time.LocalDateTime
import java.util.UUID

data class Customer(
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
    val totalSpent: Money,
    val lastVisit: LocalDateTime?,
    val status: CustomerStatus,
    val syncState: SyncStatus,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val deletedAt: LocalDateTime?
) {
    val fullName: String
        get() = "$firstName $lastName".trim()
}
