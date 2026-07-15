package com.habiba.salonos.analytics.domain.repository

import com.habiba.salonos.analytics.domain.filter.ReportDateRange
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
import kotlinx.coroutines.flow.Flow

interface AnalyticsRepository {
    fun observeDashboardSummary(dateRange: ReportDateRange): Flow<DashboardSummary>
    fun observeSalesReport(dateRange: ReportDateRange): Flow<SalesReport>
    fun observePaymentReport(dateRange: ReportDateRange): Flow<PaymentReport>
    fun observeAppointmentReport(dateRange: ReportDateRange): Flow<AppointmentReport>
    fun observeCustomerReport(dateRange: ReportDateRange): Flow<CustomerReport>
    fun observeInventoryReport(dateRange: ReportDateRange): Flow<InventoryReport>
    fun observeStaffReport(dateRange: ReportDateRange): Flow<List<StaffReport>>
    fun observeCashDrawerReport(sessionId: String): Flow<CashDrawerReport?>
    fun observeTopCustomers(dateRange: ReportDateRange, limit: Int): Flow<List<TopCustomerMetric>>
    fun observeTopItems(dateRange: ReportDateRange, limit: Int): Flow<List<TopItemMetric>>
    fun observeLowStockItems(): Flow<List<LowStockMetric>>
}
