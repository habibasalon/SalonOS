package com.habiba.salonos.analytics.data.repository

import com.habiba.salonos.analytics.data.local.dao.AnalyticsDao
import com.habiba.salonos.analytics.domain.filter.ReportDateRange
import com.habiba.salonos.analytics.domain.model.AnalyticsCalculator
import com.habiba.salonos.analytics.domain.model.AppointmentReport
import com.habiba.salonos.analytics.domain.model.CashDrawerReport
import com.habiba.salonos.analytics.domain.model.CustomerReport
import com.habiba.salonos.analytics.domain.model.DashboardSummary
import com.habiba.salonos.analytics.domain.model.InventoryReport
import com.habiba.salonos.analytics.domain.model.LowStockMetric
import com.habiba.salonos.analytics.domain.model.PaymentReport
import com.habiba.salonos.analytics.domain.model.SalesReport
import com.habiba.salonos.analytics.domain.model.StaffReport
import com.habiba.salonos.analytics.domain.model.TopCustomerMetric
import com.habiba.salonos.analytics.domain.model.TopItemMetric
import com.habiba.salonos.analytics.domain.repository.AnalyticsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.time.ZoneId

class RoomAnalyticsRepository(
    private val analyticsDao: AnalyticsDao,
    private val calculator: AnalyticsCalculator = AnalyticsCalculator(),
    private val zoneId: ZoneId = ZoneId.systemDefault()
) : AnalyticsRepository {
    override fun observeDashboardSummary(dateRange: ReportDateRange): Flow<DashboardSummary> = analyticsFlow {
        calculator.dashboard(
            dateRange = dateRange,
            invoices = invoices(dateRange),
            payments = payments(dateRange),
            refunds = refunds(dateRange),
            appointments = appointments(dateRange),
            activeCustomers = analyticsDao.activeCustomers(),
            newCustomers = customersCreated(dateRange),
            invoiceItems = invoiceItems(dateRange),
            lowStockItems = analyticsDao.lowStockItems()
        )
    }

    override fun observeSalesReport(dateRange: ReportDateRange): Flow<SalesReport> = analyticsFlow {
        calculator.salesReport(
            dateRange = dateRange,
            invoices = invoices(dateRange),
            payments = payments(dateRange),
            paymentMethods = paymentMethods(dateRange),
            refunds = refunds(dateRange),
            invoiceItems = invoiceItems(dateRange)
        )
    }

    override fun observePaymentReport(dateRange: ReportDateRange): Flow<PaymentReport> = analyticsFlow {
        calculator.paymentReport(
            dateRange = dateRange,
            payments = payments(dateRange),
            paymentMethods = paymentMethods(dateRange),
            refunds = refunds(dateRange)
        )
    }

    override fun observeAppointmentReport(dateRange: ReportDateRange): Flow<AppointmentReport> = analyticsFlow {
        calculator.appointmentReport(dateRange, appointments(dateRange))
    }

    override fun observeCustomerReport(dateRange: ReportDateRange): Flow<CustomerReport> = analyticsFlow {
        calculator.customerReport(
            dateRange = dateRange,
            activeCustomers = analyticsDao.activeCustomers(),
            newCustomers = customersCreated(dateRange),
            topLimit = 5
        )
    }

    override fun observeInventoryReport(dateRange: ReportDateRange): Flow<InventoryReport> = analyticsFlow {
        calculator.inventoryReport(
            dateRange = dateRange,
            totalProducts = analyticsDao.activeProductCount(),
            lowStockItems = analyticsDao.lowStockItems(),
            outOfStockItems = analyticsDao.outOfStockItems(),
            stockMovements = stockMovements(dateRange),
            invoiceItems = invoiceItems(dateRange)
        )
    }

    override fun observeStaffReport(dateRange: ReportDateRange): Flow<List<StaffReport>> = analyticsFlow {
        calculator.staffReports(dateRange, appointments(dateRange), invoiceItems(dateRange))
    }

    override fun observeCashDrawerReport(sessionId: String): Flow<CashDrawerReport?> = analyticsFlow {
        val session = analyticsDao.cashDrawerSession(sessionId) ?: return@analyticsFlow null
        val endMillis = session.closedAt ?: System.currentTimeMillis()
        calculator.cashDrawerReport(
            session = session,
            paymentMethods = analyticsDao.paymentMethodsForDrawer(session.branchId, session.openedAt, endMillis),
            refunds = analyticsDao.refundsForDrawer(session.branchId, session.openedAt, endMillis)
        )
    }

    override fun observeTopCustomers(dateRange: ReportDateRange, limit: Int): Flow<List<TopCustomerMetric>> = analyticsFlow {
        calculator.topCustomers(analyticsDao.activeCustomers(), limit)
    }

    override fun observeTopItems(dateRange: ReportDateRange, limit: Int): Flow<List<TopItemMetric>> = analyticsFlow {
        val items = invoiceItems(dateRange)
        calculator.topItems(items, "SERVICE", limit) + calculator.topItems(items, "PRODUCT", limit)
    }

    override fun observeLowStockItems(): Flow<List<LowStockMetric>> = analyticsFlow {
        analyticsDao.lowStockItems().map { LowStockMetric(it.itemId, it.itemName, it.stockQuantity, it.lowStockThreshold) }
    }

    private suspend fun invoices(dateRange: ReportDateRange) = analyticsDao.invoicesInRange(
        startIso = dateRange.startIsoDateTime(),
        endIso = dateRange.endIsoDateTimeExclusive()
    )

    private suspend fun payments(dateRange: ReportDateRange) = analyticsDao.paymentsInRange(
        startMillis = dateRange.startEpochMillis(zoneId),
        endMillis = dateRange.endEpochMillisExclusive(zoneId)
    )

    private suspend fun paymentMethods(dateRange: ReportDateRange) = analyticsDao.paymentMethodsInRange(
        startMillis = dateRange.startEpochMillis(zoneId),
        endMillis = dateRange.endEpochMillisExclusive(zoneId)
    )

    private suspend fun refunds(dateRange: ReportDateRange) = analyticsDao.refundsInRange(
        startMillis = dateRange.startEpochMillis(zoneId),
        endMillis = dateRange.endEpochMillisExclusive(zoneId)
    )

    private suspend fun appointments(dateRange: ReportDateRange) = analyticsDao.appointmentsInRange(
        startDate = dateRange.startIsoDate(),
        endDate = dateRange.endIsoDateExclusive()
    )

    private suspend fun customersCreated(dateRange: ReportDateRange) = analyticsDao.customersCreatedInRange(
        startIso = dateRange.startIsoDateTime(),
        endIso = dateRange.endIsoDateTimeExclusive()
    )

    private suspend fun invoiceItems(dateRange: ReportDateRange) = analyticsDao.invoiceItemsInRange(
        startIso = dateRange.startIsoDateTime(),
        endIso = dateRange.endIsoDateTimeExclusive()
    )

    private suspend fun stockMovements(dateRange: ReportDateRange) = analyticsDao.stockMovementsInRange(
        startIso = dateRange.startIsoDateTime(),
        endIso = dateRange.endIsoDateTimeExclusive()
    )

    private fun <T> analyticsFlow(block: suspend () -> T): Flow<T> {
        return flow { emit(block()) }.flowOn(Dispatchers.IO)
    }
}
