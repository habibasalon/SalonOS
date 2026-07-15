package com.habiba.salonos.settings.domain.model

import com.habiba.salonos.sync.SyncStatus
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

data class BusinessProfile(
    val id: UUID,
    val organizationId: String,
    val businessName: String,
    val legalName: String?,
    val ownerName: String?,
    val phone: String?,
    val alternatePhone: String?,
    val email: String?,
    val website: String?,
    val addressLine1: String?,
    val addressLine2: String?,
    val city: String?,
    val province: String?,
    val country: String,
    val postalCode: String?,
    val taxRegistrationNumber: String?,
    val logoUri: String?,
    val brandColor: String?,
    val status: BusinessStatus,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val deletedAt: LocalDateTime?,
    val syncState: SyncStatus,
    val version: Long
)

enum class BusinessStatus { ACTIVE, INACTIVE, ARCHIVED }

data class Branch(
    val id: UUID,
    val organizationId: String,
    val branchCode: String,
    val branchName: String,
    val phone: String?,
    val email: String?,
    val addressLine1: String?,
    val addressLine2: String?,
    val city: String?,
    val province: String?,
    val country: String,
    val postalCode: String?,
    val timezone: String,
    val currencyCode: String,
    val isPrimary: Boolean,
    val status: BranchStatus,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val deletedAt: LocalDateTime?,
    val syncState: SyncStatus,
    val version: Long
)

enum class BranchStatus { ACTIVE, INACTIVE, ARCHIVED }

data class BusinessHours(
    val id: UUID,
    val organizationId: String,
    val branchId: UUID,
    val dayOfWeek: DayOfWeek,
    val isOpen: Boolean,
    val openTime: LocalTime?,
    val closeTime: LocalTime?,
    val breakStartTime: LocalTime?,
    val breakEndTime: LocalTime?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val syncState: SyncStatus,
    val version: Long
)

data class ReceiptSettings(
    val id: UUID,
    val organizationId: String,
    val branchId: UUID,
    val showLogo: Boolean,
    val showBusinessName: Boolean,
    val showBranchAddress: Boolean,
    val showPhone: Boolean,
    val showTaxNumber: Boolean,
    val footerMessage: String?,
    val thankYouMessage: String,
    val showCustomerName: Boolean,
    val showStaffName: Boolean,
    val showAppointmentInfo: Boolean,
    val showPaymentBreakdown: Boolean,
    val showQrCode: Boolean,
    val googleReviewUrl: String?,
    val whatsappNumber: String?,
    val paperWidth: Int,
    val charactersPerLine: Int,
    val cutterEnabled: Boolean,
    val defaultCopies: Int,
    val templateName: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val syncState: SyncStatus,
    val version: Long
)

data class InvoiceSettings(
    val id: UUID,
    val organizationId: String,
    val branchId: UUID,
    val invoicePrefix: String,
    val nextInvoiceSequence: Long,
    val showTaxBreakdown: Boolean,
    val allowDraftInvoices: Boolean,
    val allowVoidInvoices: Boolean,
    val requireCustomerForInvoice: Boolean,
    val defaultInvoiceNotes: String?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val syncState: SyncStatus,
    val version: Long
)

data class AppointmentSettings(
    val id: UUID,
    val organizationId: String,
    val branchId: UUID,
    val slotDurationMinutes: Int,
    val defaultAppointmentDurationMinutes: Int,
    val allowWalkIns: Boolean,
    val allowPastAppointments: Boolean,
    val preventDoubleBooking: Boolean,
    val workingHoursEnforced: Boolean,
    val defaultReminderMinutes: Int,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val syncState: SyncStatus,
    val version: Long
)

data class TaxSettings(
    val id: UUID,
    val organizationId: String,
    val branchId: UUID,
    val taxName: String,
    val taxRateBasisPoints: Int,
    val taxInclusivePricing: Boolean,
    val taxEnabled: Boolean,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val syncState: SyncStatus,
    val version: Long
)

data class DeviceSettings(
    val id: UUID,
    val organizationId: String,
    val branchId: UUID,
    val deviceId: String,
    val deviceName: String,
    val deviceRole: DeviceRole,
    val printerProfileId: String?,
    val isPrimaryPos: Boolean,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val syncState: SyncStatus,
    val version: Long
)

enum class DeviceRole { POS, RECEPTION, MANAGER, PRINTER_STATION, BACK_OFFICE }

data class BranchSettingsSnapshot(
    val businessProfile: BusinessProfile?,
    val branch: Branch?,
    val businessHours: List<BusinessHours>,
    val receiptSettings: ReceiptSettings?,
    val invoiceSettings: InvoiceSettings?,
    val appointmentSettings: AppointmentSettings?,
    val taxSettings: TaxSettings?,
    val deviceSettings: DeviceSettings?
)
