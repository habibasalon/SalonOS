package com.habiba.salonos.shared.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed class Screen {
    @Serializable data object Home : Screen(), NavKey
    @Serializable data object Customers : Screen(), NavKey
    @Serializable data object AddCustomer : Screen(), NavKey
    @Serializable data class CustomerDetail(val customerId: String) : Screen(), NavKey
    @Serializable data class EditCustomer(val customerId: String) : Screen(), NavKey
    @Serializable data object Appointments : Screen(), NavKey
    @Serializable data object CreateAppointment : Screen(), NavKey
    @Serializable data object CatalogServices : Screen(), NavKey
    @Serializable data object CatalogProducts : Screen(), NavKey
    @Serializable data object CreateInvoice : Screen(), NavKey
    @Serializable data class InvoiceDetail(val invoiceId: String) : Screen(), NavKey
    @Serializable data class ReceivePayment(val invoiceId: String? = null) : Screen(), NavKey
    @Serializable data class PaymentDetail(val paymentId: String) : Screen(), NavKey
    @Serializable data class ReceiptPreview(val paymentId: String) : Screen(), NavKey
    @Serializable data object Printer : Screen(), NavKey
    @Serializable data class ConnectedPrinter(val macAddress: String, val printerName: String?) : Screen(), NavKey
    @Serializable data object StaffLogin : Screen(), NavKey
    @Serializable data object StaffSetup : Screen(), NavKey
    @Serializable data object StaffList : Screen(), NavKey
    @Serializable data class StaffDetail(val staffId: String) : Screen(), NavKey
    @Serializable data class EditStaff(val staffId: String? = null) : Screen(), NavKey
    @Serializable data object Roles : Screen(), NavKey
    @Serializable data class RoleDetail(val roleId: String) : Screen(), NavKey
    @Serializable data object PermissionMatrix : Screen(), NavKey
    @Serializable data object ActiveSession : Screen(), NavKey
    @Serializable data object SettingsHome : Screen(), NavKey
    @Serializable data object CloudAccount : Screen(), NavKey
    @Serializable data object SyncStatus : Screen(), NavKey
    @Serializable data object SyncConflicts : Screen(), NavKey
    @Serializable data object BusinessProfile : Screen(), NavKey
    @Serializable data object Branches : Screen(), NavKey
    @Serializable data class BranchDetail(val branchId: String) : Screen(), NavKey
    @Serializable data class EditBranch(val branchId: String? = null) : Screen(), NavKey
    @Serializable data object BusinessHours : Screen(), NavKey
    @Serializable data object ReceiptSettings : Screen(), NavKey
    @Serializable data object InvoiceSettings : Screen(), NavKey
    @Serializable data object AppointmentSettings : Screen(), NavKey
    @Serializable data object TaxSettings : Screen(), NavKey
    @Serializable data object DeviceSettings : Screen(), NavKey
}

object NavigationBackPolicy {
    fun rootFallback(screen: Screen): NavKey? = when (screen) {
        is Screen.ConnectedPrinter -> Screen.Printer
        else -> null
    }
}
