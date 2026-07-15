package com.habiba.salonos.analytics.domain.model

data class InvoiceAnalyticsRow(
    val id: String,
    val status: String,
    val customerId: String?,
    val employeeId: String,
    val subtotalAmount: String,
    val discountTotalAmount: String,
    val taxTotalAmount: String,
    val grandTotalAmount: String,
    val paidAmountAmount: String,
    val remainingAmountAmount: String,
    val currency: String,
    val createdAt: String
)

data class PaymentAnalyticsRow(
    val id: String,
    val totalAmountMinor: Long,
    val currency: String,
    val receivedAt: Long,
    val status: String
)

data class PaymentMethodAnalyticsRow(
    val paymentId: String,
    val method: String,
    val amountMinor: Long,
    val currency: String
)

data class RefundAnalyticsRow(
    val id: String,
    val totalAmountMinor: Long,
    val currency: String,
    val status: String,
    val createdAt: Long
)

data class AppointmentAnalyticsRow(
    val id: String,
    val status: String,
    val source: String,
    val employeeId: String,
    val customerId: String,
    val date: String,
    val startTime: String,
    val durationMinutes: Int,
    val isWalkIn: Boolean
)

data class CustomerAnalyticsRow(
    val id: String,
    val name: String,
    val createdAt: String,
    val birthday: String?,
    val totalVisits: Int,
    val totalSpentMinor: Long,
    val totalSpentCurrency: String
)

data class InvoiceItemAnalyticsRow(
    val referenceId: String?,
    val name: String,
    val type: String,
    val employeeId: String?,
    val quantity: Int,
    val lineTotalAmount: String,
    val currency: String
)

data class LowStockAnalyticsRow(
    val itemId: String,
    val itemName: String,
    val stockQuantity: Int,
    val lowStockThreshold: Int?
)

data class StockMovementAnalyticsRow(
    val movementType: String,
    val quantity: Int,
    val unitCostMinor: Long?,
    val unitCostCurrency: String?,
    val createdAt: String
)

data class CashDrawerAnalyticsRow(
    val sessionId: String,
    val branchId: String,
    val openedAt: Long,
    val closedAt: Long?,
    val openingBalanceMinor: Long,
    val currency: String
)
