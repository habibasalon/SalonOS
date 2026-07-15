package com.habiba.salonos.settings.domain

import com.habiba.salonos.settings.domain.defaults.DefaultSettingsFactory
import com.habiba.salonos.settings.domain.model.*
import com.habiba.salonos.settings.domain.validation.SettingsValidator
import com.habiba.salonos.settings.sync.SettingsSyncPayloads
import com.habiba.salonos.staff.domain.model.Permission
import com.habiba.salonos.staff.domain.model.Role
import com.habiba.salonos.staff.domain.model.RoleType
import com.habiba.salonos.staff.domain.model.StaffMember
import com.habiba.salonos.staff.domain.model.StaffStatus
import com.habiba.salonos.staff.domain.permission.PermissionCheckResult
import com.habiba.salonos.staff.domain.permission.PermissionEngine
import com.habiba.salonos.sync.SyncStatus
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

class SettingsFoundationTest {
    private val defaults = DefaultSettingsFactory()
    private val validator = SettingsValidator()

    @Test fun `default settings creation uses safe local values`() {
        val branch = defaults.primaryBranch(now)
        val receipt = defaults.receiptSettings(branch.id, now)
        val appointment = defaults.appointmentSettings(branch.id, now)
        val tax = defaults.taxSettings(branch.id, now)

        assertEquals("Habiba Salon", defaults.businessProfile(now).businessName)
        assertEquals("PKR", branch.currencyCode)
        assertEquals("Asia/Karachi", branch.timezone)
        assertEquals(32, receipt.charactersPerLine)
        assertFalse(receipt.cutterEnabled)
        assertEquals(30, appointment.slotDurationMinutes)
        assertFalse(tax.taxEnabled)
    }

    @Test fun `default settings do not require overwrite to be valid`() {
        val existing = defaults.receiptSettings(branchId, now).copy(charactersPerLine = 42, thankYouMessage = "Custom")
        val candidateDefault = defaults.receiptSettings(branchId, now)

        assertEquals(42, existing.charactersPerLine)
        assertEquals(32, candidateDefault.charactersPerLine)
    }

    @Test fun `business name validation`() {
        assertFalse(validator.validateBusinessProfile(defaults.businessProfile(now).copy(businessName = "")).isValid)
    }

    @Test fun `branch code validation and primary rule`() {
        assertFalse(validator.validateBranch(defaults.primaryBranch(now).copy(branchCode = "")).isValid)
        assertFalse(validator.validateBranch(defaults.primaryBranch(now).copy(isPrimary = false), hasOtherPrimaryBranch = false).isValid)
    }

    @Test fun `business hours open before close and break inside working hours`() {
        val badHours = hours(openTime = LocalTime.of(18, 0), closeTime = LocalTime.of(10, 0))
        val badBreak = hours(breakStartTime = LocalTime.of(9, 0), breakEndTime = LocalTime.of(9, 30))

        assertFalse(validator.validateBusinessHours(badHours).isValid)
        assertFalse(validator.validateBusinessHours(badBreak).isValid)
        assertTrue(validator.validateBusinessHours(hours()).isValid)
    }

    @Test fun `receipt characters and cutter validation`() {
        assertFalse(validator.validateReceiptSettings(defaults.receiptSettings(branchId, now).copy(charactersPerLine = 0)).isValid)
        assertFalse(validator.validateReceiptSettings(defaults.receiptSettings(branchId, now).copy(cutterEnabled = true)).isValid)
    }

    @Test fun `invoice prefix validation and prefix formatting`() {
        val settings = defaults.invoiceSettings(branchId, now).copy(invoicePrefix = "HB", nextInvoiceSequence = 12)

        assertFalse(validator.validateInvoiceSettings(settings.copy(invoicePrefix = "")).isValid)
        assertEquals("HB-0012", "${settings.invoicePrefix}-${settings.nextInvoiceSequence.toString().padStart(4, '0')}")
    }

    @Test fun `appointment slot duration validation`() {
        assertFalse(validator.validateAppointmentSettings(defaults.appointmentSettings(branchId, now).copy(slotDurationMinutes = 0)).isValid)
    }

    @Test fun `tax basis points validation`() {
        assertFalse(validator.validateTaxSettings(defaults.taxSettings(branchId, now).copy(taxRateBasisPoints = 10_001)).isValid)
        assertFalse(validator.validateTaxSettings(defaults.taxSettings(branchId, now).copy(taxRateBasisPoints = 500, taxEnabled = false)).isValid)
    }

    @Test fun `device settings validation`() {
        assertFalse(validator.validateDeviceSettings(defaults.deviceSettings(branchId, now).copy(deviceId = "")).isValid)
        assertFalse(validator.validateDeviceSettings(defaults.deviceSettings(branchId, now).copy(deviceName = "")).isValid)
    }

    @Test fun `permission denies settings edit for cashier and allows owner admin`() {
        val engine = PermissionEngine()
        assertTrue(engine.hasPermission(staff(cashierRoleId), role(RoleType.CASHIER, cashierRoleId), Permission.MANAGE_SETTINGS) is PermissionCheckResult.Denied)
        assertTrue(engine.hasPermission(staff(ownerRoleId), role(RoleType.OWNER, ownerRoleId), Permission.MANAGE_SETTINGS) is PermissionCheckResult.Allowed)
        assertTrue(engine.hasPermission(staff(adminRoleId), role(RoleType.ADMIN, adminRoleId), Permission.MANAGE_SETTINGS) is PermissionCheckResult.Allowed)
    }

    @Test fun `receipt settings snapshot maps to printer profile`() {
        val profile = defaults.receiptSettings(branchId, now).copy(charactersPerLine = 40, paperWidth = 80, cutterEnabled = true).toPrinterProfile()

        assertEquals(40, profile.charactersPerLine)
        assertEquals(80, profile.paperWidthMm)
        assertTrue(profile.cutterSupported)
    }

    @Test fun `sync payload does not come out empty`() {
        val payload = SettingsSyncPayloads.payload("BRANCH", branchId.toString(), 1, branchId.toString(), "org", mapOf("branchName" to "Main"))
        val parsed = Json.parseToJsonElement(payload) as JsonObject

        assertTrue(payload.contains("BRANCH"))
        assertTrue(payload.contains("Main"))
        assertEquals(branchId.toString(), parsed.stringValue("entityId"))
        assertEquals(branchId.toString(), (parsed["data"] as JsonObject).stringValue("id"))
        assertEquals("UPSERT", parsed.stringValue("operation"))
        assertEquals("1", parsed["entityVersion"].toString())
        assertEquals("Main", (parsed["data"] as JsonObject).stringValue("branchName"))
    }

    private fun hours(
        openTime: LocalTime = LocalTime.of(10, 0),
        closeTime: LocalTime = LocalTime.of(18, 0),
        breakStartTime: LocalTime? = LocalTime.of(13, 0),
        breakEndTime: LocalTime? = LocalTime.of(14, 0)
    ) = BusinessHours(UUID.randomUUID(), "org", branchId, DayOfWeek.MONDAY, true, openTime, closeTime, breakStartTime, breakEndTime, now, now, SyncStatus.PENDING, 1)

    private fun staff(roleId: UUID): StaffMember = StaffMember(UUID.randomUUID(), "org", branchId, "EMP", "A", "B", "A B", null, null, roleId, StaffStatus.ACTIVE, null, emptyList(), true, true, false, null, null, null, null, now, now, null, null, null, SyncStatus.PENDING, 1)

    private fun role(type: RoleType, id: UUID): Role = Role(id, "org", branchId, type.name, null, type, true, emptySet(), StaffStatus.ACTIVE, now, now, null, SyncStatus.PENDING, 1)

    private companion object {
        val now: LocalDateTime = LocalDateTime.of(2026, 7, 14, 10, 0)
        val branchId: UUID = UUID.fromString("00000000-0000-0000-0000-000000000001")
        val ownerRoleId: UUID = UUID.fromString("00000000-0000-0000-0000-000000000002")
        val adminRoleId: UUID = UUID.fromString("00000000-0000-0000-0000-000000000003")
        val cashierRoleId: UUID = UUID.fromString("00000000-0000-0000-0000-000000000004")
    }
}

private fun JsonObject.stringValue(name: String): String? = (this[name] as? JsonPrimitive)?.contentOrNull
