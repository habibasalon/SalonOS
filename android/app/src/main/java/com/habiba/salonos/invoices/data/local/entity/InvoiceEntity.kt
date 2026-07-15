package com.habiba.salonos.invoices.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habiba.salonos.invoices.domain.model.InvoiceStatus
import com.habiba.salonos.sync.SyncStatus
import java.time.LocalDateTime
import java.util.UUID

@Entity(
    tableName = "invoices",
    indices = [
        Index(value = ["branchId", "invoiceNumber"], unique = true),
        Index(value = ["customerId", "createdAt", "status"]),
        Index(value = ["createdAt"]),
        Index(value = ["status"]),
        Index(value = ["branchId"]),
        Index(value = ["appointmentId"]),
        Index(value = ["syncState"]),
        Index(value = ["deletedAt"])
    ]
)
data class InvoiceEntity(
    @PrimaryKey
    val id: UUID,
    val invoiceNumber: String,
    val branchId: UUID,
    val customerId: UUID?,
    val appointmentId: UUID?,
    val employeeId: UUID,
    
    val status: InvoiceStatus,
    
    // Totals - Stored as Strings (via converters)
    val subtotalAmount: String,
    val subtotalCurrency: String,
    val discountTotalAmount: String,
    val discountTotalCurrency: String,
    val taxTotalAmount: String,
    val taxTotalCurrency: String,
    val grandTotalAmount: String,
    val grandTotalCurrency: String,
    
    // Payment Tracking
    val paidAmountAmount: String,
    val paidAmountCurrency: String,
    val remainingAmountAmount: String,
    val remainingAmountCurrency: String,
    
    // Metadata
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val deletedAt: LocalDateTime?,
    val createdBy: UUID,
    val updatedBy: UUID,
    val syncState: SyncStatus,
    val notes: String?,

    // Future Extensibility
    val packageId: UUID?,
    val giftCardId: UUID?,
    val couponId: UUID?,
    val membershipId: UUID?,
    val loyaltyPointsUsed: Int?,
    val loyaltyPointsEarned: Int?,
    val salesChannel: String?,
    val deviceId: String?,
    val cashierId: UUID?
)
