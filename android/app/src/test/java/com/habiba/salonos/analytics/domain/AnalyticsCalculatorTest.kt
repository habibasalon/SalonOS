package com.habiba.salonos.analytics.domain

import com.habiba.salonos.analytics.domain.filter.ReportDateRange
import com.habiba.salonos.analytics.domain.model.AnalyticsCalculator
import com.habiba.salonos.analytics.domain.model.AppointmentAnalyticsRow
import com.habiba.salonos.analytics.domain.model.CashDrawerAnalyticsRow
import com.habiba.salonos.analytics.domain.model.CustomerAnalyticsRow
import com.habiba.salonos.analytics.domain.model.InvoiceAnalyticsRow
import com.habiba.salonos.analytics.domain.model.InvoiceItemAnalyticsRow
import com.habiba.salonos.analytics.domain.model.LowStockAnalyticsRow
import com.habiba.salonos.analytics.domain.model.PaymentAnalyticsRow
import com.habiba.salonos.analytics.domain.model.PaymentMethodAnalyticsRow
import com.habiba.salonos.analytics.domain.model.RefundAnalyticsRow
import com.habiba.salonos.analytics.domain.model.StockMovementAnalyticsRow
import com.habiba.salonos.shared.domain.money.Money
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class AnalyticsCalculatorTest {
    private val calculator = AnalyticsCalculator(zoneId = ZoneOffset.UTC)
    private val range = ReportDateRange.custom(LocalDate.parse("2026-07-01"), LocalDate.parse("2026-07-31"))

    @Test
    fun `refund reduces net sales`() {
        val report = calculator.salesReport(
            dateRange = range,
            invoices = listOf(invoice(grandTotal = "1000")),
            payments = listOf(payment(amount = 1000)),
            paymentMethods = listOf(method(paymentId = "p1", method = "CASH", amount = 1000)),
            refunds = listOf(refund(amount = 200)),
            invoiceItems = emptyList()
        )
        assertEquals(Money.local(800), report.netSales)
    }

    @Test
    fun `void invoices are excluded from sales totals`() {
        val report = calculator.salesReport(
            dateRange = range,
            invoices = listOf(invoice(grandTotal = "1000"), invoice(status = "VOID", grandTotal = "5000")),
            payments = listOf(payment(amount = 1000)),
            paymentMethods = emptyList(),
            refunds = emptyList(),
            invoiceItems = emptyList()
        )
        assertEquals(Money.local(1000), report.grossSales)
        assertEquals(1, report.invoiceCount)
    }

    @Test
    fun `payment method totals and split count are calculated`() {
        val report = calculator.paymentReport(
            dateRange = range,
            payments = listOf(payment(id = "p1"), payment(id = "p2", status = "FAILED")),
            paymentMethods = listOf(
                method(paymentId = "p1", method = "CASH", amount = 600),
                method(paymentId = "p1", method = "CARD", amount = 400)
            ),
            refunds = emptyList()
        )
        assertEquals(Money.local(600), report.cashTotal)
        assertEquals(Money.local(400), report.cardTotal)
        assertEquals(1, report.splitPaymentCount)
        assertEquals(1, report.failedPaymentCount)
    }

    @Test
    fun `appointment counts exclude cancelled and no-show from completed`() {
        val report = calculator.appointmentReport(
            range,
            listOf(
                appointment(status = "COMPLETED"),
                appointment(status = "CANCELLED"),
                appointment(status = "NO_SHOW")
            )
        )
        assertEquals(1, report.completed)
        assertEquals(1, report.cancelled)
        assertEquals(1, report.noShow)
    }

    @Test
    fun `low stock and wastage are reported`() {
        val report = calculator.inventoryReport(
            dateRange = range,
            totalProducts = 2,
            lowStockItems = listOf(LowStockAnalyticsRow("i1", "Shampoo", 1, 2)),
            outOfStockItems = listOf(LowStockAnalyticsRow("i2", "Wax", 0, 1)),
            stockMovements = listOf(stockMovement(type = "WASTAGE", quantity = -2, unitCostMinor = 150)),
            invoiceItems = listOf(item(type = "PRODUCT", name = "Shampoo", quantity = 3, lineTotal = "900"))
        )
        assertEquals(1, report.lowStockItems.size)
        assertEquals(1, report.outOfStockItems.size)
        assertEquals(Money.local(300), report.wastageTotal)
        assertEquals("Shampoo", report.topSellingProducts.first().itemName)
    }

    @Test
    fun `cash drawer expected balance uses cash payments and refunds`() {
        val report = calculator.cashDrawerReport(
            session = CashDrawerAnalyticsRow("s1", "b1", 0L, null, 1000, "PKR"),
            paymentMethods = listOf(method(method = "CASH", amount = 500), method(method = "CARD", amount = 700)),
            refunds = listOf(refund(amount = 200))
        )
        assertEquals(Money.local(1300), report.expectedClosingBalance)
        assertTrue(report.blockedMetrics.any { it.name == "actualClosingBalance" })
    }

    @Test
    fun `empty inputs return zero dashboard summary`() {
        val summary = calculator.dashboard(
            dateRange = range,
            invoices = emptyList(),
            payments = emptyList(),
            refunds = emptyList(),
            appointments = emptyList(),
            activeCustomers = emptyList(),
            newCustomers = emptyList(),
            invoiceItems = emptyList(),
            lowStockItems = emptyList()
        )
        assertEquals(Money.local(0), summary.netSales)
        assertEquals(0, summary.invoiceCount)
        assertEquals(0, summary.customerCount)
    }

    @Test
    fun `blocked metrics are surfaced`() {
        val report = calculator.customerReport(range, activeCustomers = listOf(customer()), newCustomers = emptyList(), topLimit = 5)
        assertTrue(report.blockedMetrics.any { it.name == "customerRetentionEstimate" })
    }

    private fun invoice(status: String = "PAID", grandTotal: String = "1000") = InvoiceAnalyticsRow(
        id = "i$status$grandTotal",
        status = status,
        customerId = "c1",
        employeeId = "e1",
        subtotalAmount = grandTotal,
        discountTotalAmount = "0",
        taxTotalAmount = "0",
        grandTotalAmount = grandTotal,
        paidAmountAmount = grandTotal,
        remainingAmountAmount = "0",
        currency = "PKR",
        createdAt = "2026-07-10T10:00"
    )

    private fun payment(id: String = "p1", amount: Long = 1000, status: String = "CAPTURED") = PaymentAnalyticsRow(
        id = id,
        totalAmountMinor = amount,
        currency = "PKR",
        receivedAt = 0L,
        status = status
    )

    private fun method(paymentId: String = "p1", method: String = "CASH", amount: Long = 1000) = PaymentMethodAnalyticsRow(
        paymentId = paymentId,
        method = method,
        amountMinor = amount,
        currency = "PKR"
    )

    private fun refund(amount: Long = 100) = RefundAnalyticsRow(
        id = "r1",
        totalAmountMinor = amount,
        currency = "PKR",
        status = "CAPTURED",
        createdAt = 0L
    )

    private fun appointment(status: String = "COMPLETED") = AppointmentAnalyticsRow(
        id = "a$status",
        status = status,
        source = "WalkIn",
        employeeId = "e1",
        customerId = "c1",
        date = "2026-07-10",
        startTime = "10:00",
        durationMinutes = 30,
        isWalkIn = true
    )

    private fun customer() = CustomerAnalyticsRow(
        id = "c1",
        name = "Test Customer",
        createdAt = "2026-07-10T10:00",
        birthday = null,
        totalVisits = 2,
        totalSpentMinor = 1000,
        totalSpentCurrency = "PKR"
    )

    private fun item(type: String = "SERVICE", name: String = "Haircut", quantity: Int = 1, lineTotal: String = "1000") = InvoiceItemAnalyticsRow(
        referenceId = "item1",
        name = name,
        type = type,
        employeeId = "e1",
        quantity = quantity,
        lineTotalAmount = lineTotal,
        currency = "PKR"
    )

    private fun stockMovement(type: String, quantity: Int, unitCostMinor: Long) = StockMovementAnalyticsRow(
        movementType = type,
        quantity = quantity,
        unitCostMinor = unitCostMinor,
        unitCostCurrency = "PKR",
        createdAt = "2026-07-10T10:00"
    )
}
