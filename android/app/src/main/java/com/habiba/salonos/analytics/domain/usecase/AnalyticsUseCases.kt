package com.habiba.salonos.analytics.domain.usecase

import com.habiba.salonos.analytics.domain.filter.ReportDateRange
import com.habiba.salonos.analytics.domain.repository.AnalyticsRepository

class GetDashboardSummaryUseCase(private val repository: AnalyticsRepository) {
    operator fun invoke(dateRange: ReportDateRange) = repository.observeDashboardSummary(dateRange)
}

class GetSalesReportUseCase(private val repository: AnalyticsRepository) {
    operator fun invoke(dateRange: ReportDateRange) = repository.observeSalesReport(dateRange)
}

class GetPaymentReportUseCase(private val repository: AnalyticsRepository) {
    operator fun invoke(dateRange: ReportDateRange) = repository.observePaymentReport(dateRange)
}

class GetAppointmentReportUseCase(private val repository: AnalyticsRepository) {
    operator fun invoke(dateRange: ReportDateRange) = repository.observeAppointmentReport(dateRange)
}

class GetCustomerReportUseCase(private val repository: AnalyticsRepository) {
    operator fun invoke(dateRange: ReportDateRange) = repository.observeCustomerReport(dateRange)
}

class GetInventoryReportUseCase(private val repository: AnalyticsRepository) {
    operator fun invoke(dateRange: ReportDateRange) = repository.observeInventoryReport(dateRange)
}

class GetStaffReportUseCase(private val repository: AnalyticsRepository) {
    operator fun invoke(dateRange: ReportDateRange) = repository.observeStaffReport(dateRange)
}

class GetCashDrawerReportUseCase(private val repository: AnalyticsRepository) {
    operator fun invoke(sessionId: String) = repository.observeCashDrawerReport(sessionId)
}
