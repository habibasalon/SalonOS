package com.habiba.salonos.analytics.domain.model

import com.habiba.salonos.analytics.domain.filter.ReportDateRange
import com.habiba.salonos.shared.domain.money.Money
import java.time.LocalDate
import java.time.LocalDateTime

data class TopCustomerMetric(
    val customerId: String,
    val customerName: String,
    val totalSpend: Money,
    val visitCount: Int
)

data class TopItemMetric(
    val itemId: String?,
    val itemName: String,
    val quantity: Int,
    val revenue: Money
)

data class LowStockMetric(
    val itemId: String,
    val itemName: String,
    val stockQuantity: Int,
    val lowStockThreshold: Int?
)

data class StockMovementMetric(
    val movementType: String,
    val quantity: Int,
    val movementCount: Int
)

data class BlockedMetric(
    val name: String,
    val reason: String
)

data class DashboardSummary(
    val dateRange: ReportDateRange,
    val grossSales: Money,
    val netSales: Money,
    val discountTotal: Money,
    val taxTotal: Money,
    val refundTotal: Money,
    val paymentReceived: Money,
    val outstandingBalance: Money,
    val invoiceCount: Int,
    val paidInvoiceCount: Int,
    val partialInvoiceCount: Int,
    val voidInvoiceCount: Int,
    val customerCount: Int,
    val newCustomerCount: Int,
    val appointmentCount: Int,
    val completedAppointmentCount: Int,
    val cancelledAppointmentCount: Int,
    val noShowCount: Int,
    val averageTicketSize: Money,
    val topServiceName: String?,
    val topProductName: String?,
    val lowStockCount: Int,
    val blockedMetrics: List<BlockedMetric>
)

data class SalesReport(
    val dateRange: ReportDateRange,
    val grossSales: Money,
    val netSales: Money,
    val refundTotal: Money,
    val discountTotal: Money,
    val taxTotal: Money,
    val invoiceCount: Int,
    val averageTicketSize: Money,
    val salesByPaymentMethod: Map<String, Money>,
    val salesByDay: Map<LocalDate, Money>,
    val salesByCategory: Map<String, Money>,
    val salesByStaff: Map<String, Money>,
    val blockedMetrics: List<BlockedMetric>
)

data class PaymentReport(
    val dateRange: ReportDateRange,
    val cashTotal: Money,
    val cardTotal: Money,
    val bankTransferTotal: Money,
    val jazzCashTotal: Money,
    val easyPaisaTotal: Money,
    val advanceAppliedTotal: Money,
    val refundTotal: Money,
    val splitPaymentCount: Int,
    val failedPaymentCount: Int
)

data class AppointmentReport(
    val dateRange: ReportDateRange,
    val totalAppointments: Int,
    val completed: Int,
    val cancelled: Int,
    val noShow: Int,
    val walkIns: Int,
    val confirmed: Int,
    val averageDuration: Int,
    val appointmentsByStatus: Map<String, Int>,
    val appointmentsBySource: Map<String, Int>,
    val appointmentsByStaff: Map<String, Int>,
    val appointmentsByHour: Map<Int, Int>
)

data class CustomerReport(
    val dateRange: ReportDateRange,
    val totalCustomers: Int,
    val newCustomers: Int,
    val returningCustomers: Int,
    val topCustomersBySpend: List<TopCustomerMetric>,
    val topCustomersByVisits: List<TopCustomerMetric>,
    val inactiveCustomers: Int,
    val birthdayCustomers: Int,
    val customerRetentionEstimate: Int?,
    val blockedMetrics: List<BlockedMetric>
)

data class InventoryReport(
    val dateRange: ReportDateRange,
    val totalProducts: Int,
    val lowStockItems: List<LowStockMetric>,
    val outOfStockItems: List<LowStockMetric>,
    val stockMovements: List<StockMovementMetric>,
    val wastageTotal: Money,
    val stockValueEstimate: Money,
    val topSellingProducts: List<TopItemMetric>,
    val blockedMetrics: List<BlockedMetric>
)

data class StaffReport(
    val dateRange: ReportDateRange,
    val staffId: String,
    val staffName: String,
    val appointmentsCompleted: Int,
    val serviceRevenue: Money,
    val productRevenue: Money,
    val commissionEstimate: Money,
    val averageTicketSize: Money,
    val customerCount: Int,
    val blockedMetrics: List<BlockedMetric>
)

data class CashDrawerReport(
    val sessionId: String,
    val branchId: String,
    val openedAt: LocalDateTime,
    val closedAt: LocalDateTime?,
    val openingBalance: Money,
    val cashPayments: Money,
    val cashRefunds: Money,
    val expectedClosingBalance: Money,
    val actualClosingBalance: Money?,
    val difference: Money?,
    val blockedMetrics: List<BlockedMetric>
)
