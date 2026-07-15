package com.habiba.salonos.settings.domain.defaults

import com.habiba.salonos.settings.domain.model.*
import com.habiba.salonos.shared.di.LocalAppIdentity
import com.habiba.salonos.sync.SyncStatus
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

class DefaultSettingsFactory {
    fun businessProfile(now: LocalDateTime = LocalDateTime.now()): BusinessProfile = BusinessProfile(
        id = UUID.randomUUID(),
        organizationId = LocalAppIdentity.organizationId,
        businessName = "Habiba Salon",
        legalName = null,
        ownerName = null,
        phone = null,
        alternatePhone = null,
        email = null,
        website = null,
        addressLine1 = null,
        addressLine2 = null,
        city = null,
        province = null,
        country = "Pakistan",
        postalCode = null,
        taxRegistrationNumber = null,
        logoUri = null,
        brandColor = "#8B5CF6",
        status = BusinessStatus.ACTIVE,
        createdAt = now,
        updatedAt = now,
        deletedAt = null,
        syncState = SyncStatus.PENDING,
        version = 1L
    )

    fun primaryBranch(now: LocalDateTime = LocalDateTime.now()): Branch = Branch(
        id = LocalAppIdentity.branchId,
        organizationId = LocalAppIdentity.organizationId,
        branchCode = "MAIN",
        branchName = "Main Branch",
        phone = null,
        email = null,
        addressLine1 = null,
        addressLine2 = null,
        city = null,
        province = null,
        country = "Pakistan",
        postalCode = null,
        timezone = "Asia/Karachi",
        currencyCode = "PKR",
        isPrimary = true,
        status = BranchStatus.ACTIVE,
        createdAt = now,
        updatedAt = now,
        deletedAt = null,
        syncState = SyncStatus.PENDING,
        version = 1L
    )

    fun businessHours(branchId: UUID = LocalAppIdentity.branchId, now: LocalDateTime = LocalDateTime.now()): List<BusinessHours> =
        DayOfWeek.entries.map { day ->
            val open = day != DayOfWeek.SUNDAY
            BusinessHours(
                id = UUID.randomUUID(),
                organizationId = LocalAppIdentity.organizationId,
                branchId = branchId,
                dayOfWeek = day,
                isOpen = open,
                openTime = if (open) LocalTime.of(10, 0) else null,
                closeTime = if (open) LocalTime.of(20, 0) else null,
                breakStartTime = null,
                breakEndTime = null,
                createdAt = now,
                updatedAt = now,
                syncState = SyncStatus.PENDING,
                version = 1L
            )
        }

    fun receiptSettings(branchId: UUID = LocalAppIdentity.branchId, now: LocalDateTime = LocalDateTime.now()): ReceiptSettings = ReceiptSettings(
        id = UUID.randomUUID(),
        organizationId = LocalAppIdentity.organizationId,
        branchId = branchId,
        showLogo = false,
        showBusinessName = true,
        showBranchAddress = true,
        showPhone = true,
        showTaxNumber = false,
        footerMessage = null,
        thankYouMessage = "Thank you",
        showCustomerName = true,
        showStaffName = true,
        showAppointmentInfo = true,
        showPaymentBreakdown = true,
        showQrCode = false,
        googleReviewUrl = null,
        whatsappNumber = null,
        paperWidth = 58,
        charactersPerLine = 32,
        cutterEnabled = false,
        defaultCopies = 1,
        templateName = "standard-58mm",
        createdAt = now,
        updatedAt = now,
        syncState = SyncStatus.PENDING,
        version = 1L
    )

    fun invoiceSettings(branchId: UUID = LocalAppIdentity.branchId, now: LocalDateTime = LocalDateTime.now()): InvoiceSettings = InvoiceSettings(
        id = UUID.randomUUID(),
        organizationId = LocalAppIdentity.organizationId,
        branchId = branchId,
        invoicePrefix = "INV",
        nextInvoiceSequence = 1L,
        showTaxBreakdown = true,
        allowDraftInvoices = true,
        allowVoidInvoices = true,
        requireCustomerForInvoice = true,
        defaultInvoiceNotes = null,
        createdAt = now,
        updatedAt = now,
        syncState = SyncStatus.PENDING,
        version = 1L
    )

    fun appointmentSettings(branchId: UUID = LocalAppIdentity.branchId, now: LocalDateTime = LocalDateTime.now()): AppointmentSettings = AppointmentSettings(
        id = UUID.randomUUID(),
        organizationId = LocalAppIdentity.organizationId,
        branchId = branchId,
        slotDurationMinutes = 30,
        defaultAppointmentDurationMinutes = 60,
        allowWalkIns = true,
        allowPastAppointments = false,
        preventDoubleBooking = true,
        workingHoursEnforced = false,
        defaultReminderMinutes = 60,
        createdAt = now,
        updatedAt = now,
        syncState = SyncStatus.PENDING,
        version = 1L
    )

    fun taxSettings(branchId: UUID = LocalAppIdentity.branchId, now: LocalDateTime = LocalDateTime.now()): TaxSettings = TaxSettings(
        id = UUID.randomUUID(),
        organizationId = LocalAppIdentity.organizationId,
        branchId = branchId,
        taxName = "Tax",
        taxRateBasisPoints = 0,
        taxInclusivePricing = false,
        taxEnabled = false,
        createdAt = now,
        updatedAt = now,
        syncState = SyncStatus.PENDING,
        version = 1L
    )

    fun deviceSettings(branchId: UUID = LocalAppIdentity.branchId, now: LocalDateTime = LocalDateTime.now()): DeviceSettings = DeviceSettings(
        id = UUID.randomUUID(),
        organizationId = LocalAppIdentity.organizationId,
        branchId = branchId,
        deviceId = LocalAppIdentity.deviceId,
        deviceName = "Local POS",
        deviceRole = DeviceRole.POS,
        printerProfileId = "RPP02N_MP210",
        isPrimaryPos = true,
        createdAt = now,
        updatedAt = now,
        syncState = SyncStatus.PENDING,
        version = 1L
    )
}
