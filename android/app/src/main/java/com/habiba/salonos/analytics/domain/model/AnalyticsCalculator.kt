package com.habiba.salonos.analytics.domain.model

import com.habiba.salonos.analytics.domain.filter.ReportDateRange
import com.habiba.salonos.shared.domain.money.CurrencyCode
import com.habiba.salonos.shared.domain.money.Money
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class AnalyticsCalculator(
    private val businessCurrency: CurrencyCode = Money.BUSINESS_CURRENCY,
    private val zoneId: ZoneId = ZoneId.systemDefault()
) {
    fun dashboard(
        dateRange: ReportDateRange,
        invoices: List<InvoiceAnalyticsRow>,
        payments: List<PaymentAnalyticsRow>,
        refunds: List<RefundAnalyticsRow>,
        appointments: List<AppointmentAnalyticsRow>,
        activeCustomers: List<CustomerAnalyticsRow>,
        newCustomers: List<CustomerAnalyticsRow>,
        invoiceItems: List<InvoiceItemAnalyticsRow>,
        lowStockItems: List<LowStockAnalyticsRow>
    ): DashboardSummary {
        val capturedPayments = payments.filter { it.status == "CAPTURED" }
        val paymentReceived = capturedPayments.moneySum { Money.fromMinor(it.totalAmountMinor, currency(it.currency)) }
        val refundTotal = validRefunds(refunds).moneySum { Money.fromMinor(it.totalAmountMinor, currency(it.currency)) }
        val grossSales = nonVoidInvoices(invoices).moneySum { decimalMoney(it.grandTotalAmount, it.currency) }
        val netSales = paymentReceived - refundTotal
        val completedAppointments = appointments.count { it.status == "COMPLETED" }
        val paidInvoices = invoices.count { it.status == "PAID" }
        val topService = topItems(invoiceItems, "SERVICE", 1).firstOrNull()?.itemName
        val topProduct = topItems(invoiceItems, "PRODUCT", 1).firstOrNull()?.itemName

        return DashboardSummary(
            dateRange = dateRange,
            grossSales = grossSales,
            netSales = netSales,
            discountTotal = nonVoidInvoices(invoices).moneySum { decimalMoney(it.discountTotalAmount, it.currency) },
            taxTotal = nonVoidInvoices(invoices).moneySum { decimalMoney(it.taxTotalAmount, it.currency) },
            refundTotal = refundTotal,
            paymentReceived = paymentReceived,
            outstandingBalance = invoices.filter { it.status in setOf("PENDING_PAYMENT", "PARTIALLY_PAID") }
                .moneySum { decimalMoney(it.remainingAmountAmount, it.currency) },
            invoiceCount = nonVoidInvoices(invoices).size,
            paidInvoiceCount = paidInvoices,
            partialInvoiceCount = invoices.count { it.status == "PARTIALLY_PAID" },
            voidInvoiceCount = invoices.count { it.status == "VOID" },
            customerCount = activeCustomers.size,
            newCustomerCount = newCustomers.size,
            appointmentCount = appointments.size,
            completedAppointmentCount = completedAppointments,
            cancelledAppointmentCount = appointments.count { it.status == "CANCELLED" },
            noShowCount = appointments.count { it.status == "NO_SHOW" },
            averageTicketSize = average(paymentReceived, capturedPayments.size),
            topServiceName = topService,
            topProductName = topProduct,
            lowStockCount = lowStockItems.size,
            blockedMetrics = dashboardBlockedMetrics()
        )
    }

    fun salesReport(
        dateRange: ReportDateRange,
        invoices: List<InvoiceAnalyticsRow>,
        payments: List<PaymentAnalyticsRow>,
        paymentMethods: List<PaymentMethodAnalyticsRow>,
        refunds: List<RefundAnalyticsRow>,
        invoiceItems: List<InvoiceItemAnalyticsRow>
    ): SalesReport {
        val capturedPayments = payments.filter { it.status == "CAPTURED" }
        val paymentReceived = capturedPayments.moneySum { Money.fromMinor(it.totalAmountMinor, currency(it.currency)) }
        val refundTotal = validRefunds(refunds).moneySum { Money.fromMinor(it.totalAmountMinor, currency(it.currency)) }
        val invoicesForSales = nonVoidInvoices(invoices)
        return SalesReport(
            dateRange = dateRange,
            grossSales = invoicesForSales.moneySum { decimalMoney(it.grandTotalAmount, it.currency) },
            netSales = paymentReceived - refundTotal,
            refundTotal = refundTotal,
            discountTotal = invoicesForSales.moneySum { decimalMoney(it.discountTotalAmount, it.currency) },
            taxTotal = invoicesForSales.moneySum { decimalMoney(it.taxTotalAmount, it.currency) },
            invoiceCount = invoicesForSales.size,
            averageTicketSize = average(paymentReceived, capturedPayments.size),
            salesByPaymentMethod = paymentMethods.groupMoney({ it.method }) { Money.fromMinor(it.amountMinor, currency(it.currency)) },
            salesByDay = capturedPayments.groupMoneyByDate({ epochDate(it.receivedAt) }) { Money.fromMinor(it.totalAmountMinor, currency(it.currency)) },
            salesByCategory = invoiceItems.groupMoney({ it.type }) { decimalMoney(it.lineTotalAmount, it.currency) },
            salesByStaff = invoiceItems.groupMoney({ it.employeeId ?: "unassigned" }) { decimalMoney(it.lineTotalAmount, it.currency) },
            blockedMetrics = listOf(
                BlockedMetric("salesByCategory", "Uses invoice item type until catalog category joins are mature."),
                BlockedMetric("staffName", "Staff profile table is not present yet.")
            )
        )
    }

    fun paymentReport(
        dateRange: ReportDateRange,
        payments: List<PaymentAnalyticsRow>,
        paymentMethods: List<PaymentMethodAnalyticsRow>,
        refunds: List<RefundAnalyticsRow>
    ): PaymentReport {
        fun total(method: String): Money = paymentMethods.filter { it.method == method }
            .moneySum { Money.fromMinor(it.amountMinor, currency(it.currency)) }

        return PaymentReport(
            dateRange = dateRange,
            cashTotal = total("CASH"),
            cardTotal = total("CARD"),
            bankTransferTotal = total("BANK_TRANSFER"),
            jazzCashTotal = total("JAZZCASH"),
            easyPaisaTotal = total("EASYPAISA"),
            advanceAppliedTotal = total("ADVANCE_BALANCE"),
            refundTotal = validRefunds(refunds).moneySum { Money.fromMinor(it.totalAmountMinor, currency(it.currency)) },
            splitPaymentCount = paymentMethods.groupBy { it.paymentId }.values.count { it.size > 1 },
            failedPaymentCount = payments.count { it.status == "FAILED" }
        )
    }

    fun appointmentReport(dateRange: ReportDateRange, appointments: List<AppointmentAnalyticsRow>): AppointmentReport {
        val completed = appointments.filter { it.status == "COMPLETED" }
        return AppointmentReport(
            dateRange = dateRange,
            totalAppointments = appointments.size,
            completed = completed.size,
            cancelled = appointments.count { it.status == "CANCELLED" },
            noShow = appointments.count { it.status == "NO_SHOW" },
            walkIns = appointments.count { it.isWalkIn || it.source == "WalkIn" },
            confirmed = appointments.count { it.status == "CONFIRMED" },
            averageDuration = if (completed.isEmpty()) 0 else completed.sumOf { it.durationMinutes } / completed.size,
            appointmentsByStatus = appointments.groupingBy { it.status }.eachCount(),
            appointmentsBySource = appointments.groupingBy { it.source }.eachCount(),
            appointmentsByStaff = appointments.groupingBy { it.employeeId }.eachCount(),
            appointmentsByHour = appointments.groupingBy { it.startTime.substringBefore(":").toIntOrNull() ?: 0 }.eachCount()
        )
    }

    fun customerReport(
        dateRange: ReportDateRange,
        activeCustomers: List<CustomerAnalyticsRow>,
        newCustomers: List<CustomerAnalyticsRow>,
        topLimit: Int
    ): CustomerReport {
        val currentMonth = dateRange.startDate.monthValue
        return CustomerReport(
            dateRange = dateRange,
            totalCustomers = activeCustomers.size,
            newCustomers = newCustomers.size,
            returningCustomers = activeCustomers.count { it.totalVisits > 1 },
            topCustomersBySpend = topCustomers(activeCustomers, topLimit),
            topCustomersByVisits = topCustomersByVisits(activeCustomers, topLimit),
            inactiveCustomers = activeCustomers.count { it.totalVisits == 0 },
            birthdayCustomers = activeCustomers.count { customer ->
                customer.birthday?.let { LocalDateTime.parse(it).monthValue == currentMonth } ?: false
            },
            customerRetentionEstimate = null,
            blockedMetrics = listOf(BlockedMetric("customerRetentionEstimate", "Retention needs visit cohort definitions before it can be trusted."))
        )
    }

    fun inventoryReport(
        dateRange: ReportDateRange,
        totalProducts: Int,
        lowStockItems: List<LowStockAnalyticsRow>,
        outOfStockItems: List<LowStockAnalyticsRow>,
        stockMovements: List<StockMovementAnalyticsRow>,
        invoiceItems: List<InvoiceItemAnalyticsRow>
    ): InventoryReport {
        val wastage = stockMovements.filter { it.movementType == "WASTAGE" }
            .moneySum { Money.fromMinor((it.unitCostMinor ?: 0L) * kotlin.math.abs(it.quantity).toLong(), currency(it.unitCostCurrency ?: businessCurrency.name)) }
        val stockValue = stockMovements.moneySum { Money.fromMinor((it.unitCostMinor ?: 0L) * kotlin.math.abs(it.quantity).toLong(), currency(it.unitCostCurrency ?: businessCurrency.name)) }
        return InventoryReport(
            dateRange = dateRange,
            totalProducts = totalProducts,
            lowStockItems = lowStockItems.map { LowStockMetric(it.itemId, it.itemName, it.stockQuantity, it.lowStockThreshold) },
            outOfStockItems = outOfStockItems.map { LowStockMetric(it.itemId, it.itemName, it.stockQuantity, it.lowStockThreshold) },
            stockMovements = stockMovements.groupBy { it.movementType }.map { (type, rows) ->
                StockMovementMetric(type, rows.sumOf { it.quantity }, rows.size)
            },
            wastageTotal = wastage,
            stockValueEstimate = stockValue,
            topSellingProducts = topItems(invoiceItems, "PRODUCT", 5),
            blockedMetrics = listOf(BlockedMetric("stockValueEstimate", "Uses available movement unit costs; current stock valuation method is not finalized."))
        )
    }

    fun staffReports(dateRange: ReportDateRange, appointments: List<AppointmentAnalyticsRow>, invoiceItems: List<InvoiceItemAnalyticsRow>): List<StaffReport> {
        val staffIds = (appointments.map { it.employeeId } + invoiceItems.mapNotNull { it.employeeId }).toSet()
        return staffIds.map { staffId ->
            val staffAppointments = appointments.filter { it.employeeId == staffId }
            val staffItems = invoiceItems.filter { it.employeeId == staffId }
            val serviceRevenue = staffItems.filter { it.type == "SERVICE" }.moneySum { decimalMoney(it.lineTotalAmount, it.currency) }
            val productRevenue = staffItems.filter { it.type == "PRODUCT" }.moneySum { decimalMoney(it.lineTotalAmount, it.currency) }
            val tickets = staffItems.groupBy { it.employeeId ?: staffId }.size
            StaffReport(
                dateRange = dateRange,
                staffId = staffId,
                staffName = staffId,
                appointmentsCompleted = staffAppointments.count { it.status == "COMPLETED" },
                serviceRevenue = serviceRevenue,
                productRevenue = productRevenue,
                commissionEstimate = zero(),
                averageTicketSize = average(serviceRevenue + productRevenue, tickets),
                customerCount = staffAppointments.map { it.customerId }.toSet().size,
                blockedMetrics = listOf(
                    BlockedMetric("staffName", "Staff profile table is not present yet."),
                    BlockedMetric("commissionEstimate", "Commission rules need staff/catalog policy joins before reporting.")
                )
            )
        }
    }

    fun cashDrawerReport(
        session: CashDrawerAnalyticsRow,
        paymentMethods: List<PaymentMethodAnalyticsRow>,
        refunds: List<RefundAnalyticsRow>
    ): CashDrawerReport {
        val opening = Money.fromMinor(session.openingBalanceMinor, currency(session.currency))
        val cashPayments = paymentMethods.filter { it.method == "CASH" }.moneySum { Money.fromMinor(it.amountMinor, currency(it.currency)) }
        val cashRefunds = validRefunds(refunds).moneySum { Money.fromMinor(it.totalAmountMinor, currency(it.currency)) }
        val expected = opening + cashPayments - cashRefunds
        return CashDrawerReport(
            sessionId = session.sessionId,
            branchId = session.branchId,
            openedAt = epochDateTime(session.openedAt),
            closedAt = session.closedAt?.let(::epochDateTime),
            openingBalance = opening,
            cashPayments = cashPayments,
            cashRefunds = cashRefunds,
            expectedClosingBalance = expected,
            actualClosingBalance = null,
            difference = null,
            blockedMetrics = listOf(BlockedMetric("actualClosingBalance", "Cash drawer entity does not store counted closing balance yet."))
        )
    }

    fun topCustomers(customers: List<CustomerAnalyticsRow>, limit: Int): List<TopCustomerMetric> {
        return customers.sortedByDescending { it.totalSpentMinor }.take(limit).map {
            TopCustomerMetric(it.id, it.name, Money.fromMinor(it.totalSpentMinor, currency(it.totalSpentCurrency)), it.totalVisits)
        }
    }

    fun topItems(items: List<InvoiceItemAnalyticsRow>, type: String, limit: Int): List<TopItemMetric> {
        return items.filter { it.type == type }
            .groupBy { it.referenceId to it.name }
            .map { (key, rows) ->
                TopItemMetric(
                    itemId = key.first,
                    itemName = key.second,
                    quantity = rows.sumOf { it.quantity },
                    revenue = rows.moneySum { decimalMoney(it.lineTotalAmount, it.currency) }
                )
            }
            .sortedByDescending { it.revenue.amountMinor }
            .take(limit)
    }

    private fun topCustomersByVisits(customers: List<CustomerAnalyticsRow>, limit: Int): List<TopCustomerMetric> {
        return customers.sortedByDescending { it.totalVisits }.take(limit).map {
            TopCustomerMetric(it.id, it.name, Money.fromMinor(it.totalSpentMinor, currency(it.totalSpentCurrency)), it.totalVisits)
        }
    }

    private fun dashboardBlockedMetrics(): List<BlockedMetric> = listOf(
        BlockedMetric("topServiceName", "Falls back to invoice item names until catalog references are consistently used."),
        BlockedMetric("topProductName", "Falls back to invoice item names until catalog references are consistently used.")
    )

    private fun nonVoidInvoices(invoices: List<InvoiceAnalyticsRow>): List<InvoiceAnalyticsRow> {
        return invoices.filter { it.status !in setOf("VOID", "CANCELLED") }
    }

    private fun validRefunds(refunds: List<RefundAnalyticsRow>): List<RefundAnalyticsRow> {
        return refunds.filter { it.status !in setOf("FAILED", "VOIDED", "CANCELLED") }
    }

    private fun decimalMoney(value: String, currency: String): Money = Money.fromDecimalString(value, currency(currency))

    private fun currency(value: String): CurrencyCode = CurrencyCode.valueOf(value)

    private fun zero(): Money = Money.zero(businessCurrency)

    private fun average(total: Money, count: Int): Money {
        return if (count <= 0) Money.zero(total.currency) else Money.fromMinor(total.amountMinor / count, total.currency)
    }

    private fun epochDate(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()

    private fun epochDateTime(millis: Long): LocalDateTime = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDateTime()

    private fun <T> List<T>.moneySum(selector: (T) -> Money): Money {
        return fold(zero()) { total, row -> total + selector(row) }
    }

    private fun <T> List<T>.groupMoney(key: (T) -> String, selector: (T) -> Money): Map<String, Money> {
        return groupBy(key).mapValues { (_, rows) -> rows.moneySum(selector) }
    }

    private fun <T> List<T>.groupMoneyByDate(key: (T) -> LocalDate, selector: (T) -> Money): Map<LocalDate, Money> {
        return groupBy(key).mapValues { (_, rows) -> rows.moneySum(selector) }
    }
}
