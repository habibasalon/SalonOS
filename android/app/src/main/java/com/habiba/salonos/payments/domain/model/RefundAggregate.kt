package com.habiba.salonos.payments.domain.model

import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.shared.domain.money.Money

data class RefundAggregate(
    val refund: Refund,
    val items: List<RefundItem>
)

data class Refund(
    val id: String,
    val refundNumber: String,
    val invoiceId: String?,
    val paymentId: String?,
    val totalAmount: Money,
    val reason: String?,
    val status: PaymentStatus,
    val createdAt: Long,
    val createdBy: String,
    val deviceId: String,
    val branchId: String,
    val syncState: SyncStatus,
    val version: Int
)

data class RefundItem(
    val id: String,
    val refundId: String,
    val invoiceItemId: String,
    val amount: Money,
    val reason: String?
)
