package com.habiba.salonos.invoices.domain.model

import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.sync.SyncStatus
import java.time.LocalDateTime
import java.util.UUID

data class Invoice(
    val id: UUID,
    val invoiceNumber: String,
    val branchId: UUID,
    val customerId: UUID?,
    val appointmentId: UUID?,
    val employeeId: UUID,
    
    val status: InvoiceStatus,
    
    // Totals
    val subtotal: Money,
    val discountTotal: Money,
    val taxTotal: Money,
    val grandTotal: Money,
    
    // Payment Tracking
    val paidAmount: Money,
    val remainingAmount: Money,
    
    // Metadata
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val deletedAt: LocalDateTime?,
    val createdBy: UUID,
    val updatedBy: UUID,
    val syncState: SyncStatus,
    val notes: String?,

    // Future Extensibility
    val packageId: UUID? = null,
    val giftCardId: UUID? = null,
    val couponId: UUID? = null,
    val membershipId: UUID? = null,
    val loyaltyPointsUsed: Int? = null,
    val loyaltyPointsEarned: Int? = null,
    val salesChannel: String? = null,
    val deviceId: String? = null,
    val cashierId: UUID? = null
)
