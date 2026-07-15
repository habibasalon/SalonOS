package com.habiba.salonos.navigation

import com.habiba.salonos.shared.navigation.NavigationBackPolicy
import com.habiba.salonos.shared.navigation.Screen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NavigationRoutesTest {
    @Test fun `all local MVP routes construct`() {
        val routes = listOf(Screen.Home, Screen.Customers, Screen.AddCustomer, Screen.CustomerDetail("id"), Screen.EditCustomer("id"), Screen.Appointments,
            Screen.CreateAppointment, Screen.CatalogServices, Screen.CatalogProducts, Screen.CreateInvoice, Screen.InvoiceDetail("id"),
            Screen.ReceivePayment("id"), Screen.PaymentDetail("id"), Screen.ReceiptPreview("id"), Screen.Printer, Screen.ConnectedPrinter("mac", "printer"),
            Screen.StaffLogin, Screen.StaffSetup, Screen.StaffList, Screen.StaffDetail("id"), Screen.EditStaff("id"),
            Screen.Roles, Screen.RoleDetail("id"), Screen.PermissionMatrix, Screen.ActiveSession,
            Screen.SettingsHome, Screen.BusinessProfile, Screen.Branches, Screen.BranchDetail("id"), Screen.EditBranch("id"),
            Screen.BusinessHours, Screen.ReceiptSettings, Screen.InvoiceSettings, Screen.AppointmentSettings, Screen.TaxSettings,
            Screen.DeviceSettings)
        assertEquals(36, routes.size)
    }

    @Test fun `connected printer root back falls back to printer setup`() {
        assertEquals(Screen.Printer, NavigationBackPolicy.rootFallback(Screen.ConnectedPrinter("mac", "printer")))
        assertNull(NavigationBackPolicy.rootFallback(Screen.Home))
    }
}
