package com.habiba.salonos.settings.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habiba.salonos.settings.domain.model.BranchStatus
import com.habiba.salonos.settings.domain.model.BusinessStatus
import com.habiba.salonos.settings.domain.model.DeviceRole
import com.habiba.salonos.sync.SyncStatus
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

@Entity(
    tableName = "business_profiles",
    indices = [
        Index("organizationId"),
        Index("businessName"),
        Index("status"),
        Index("syncState"),
        Index("deletedAt"),
        Index(value = ["organizationId", "businessName"], unique = true)
    ]
)
data class BusinessProfileEntity(
    @PrimaryKey val id: UUID,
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

@Entity(
    tableName = "branches",
    indices = [
        Index("organizationId"),
        Index("branchCode"),
        Index("status"),
        Index("syncState"),
        Index("deletedAt"),
        Index(value = ["organizationId", "branchCode"], unique = true)
    ]
)
data class BranchEntity(
    @PrimaryKey val id: UUID,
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

@Entity(
    tableName = "business_hours",
    foreignKeys = [ForeignKey(entity = BranchEntity::class, parentColumns = ["id"], childColumns = ["branchId"], onDelete = ForeignKey.NO_ACTION)],
    indices = [
        Index("organizationId"),
        Index("branchId"),
        Index("syncState"),
        Index(value = ["branchId", "dayOfWeek"], unique = true)
    ]
)
data class BusinessHoursEntity(
    @PrimaryKey val id: UUID,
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

@Entity(tableName = "receipt_settings", foreignKeys = [ForeignKey(entity = BranchEntity::class, parentColumns = ["id"], childColumns = ["branchId"], onDelete = ForeignKey.NO_ACTION)], indices = [Index("organizationId"), Index(value = ["branchId"], unique = true), Index("syncState")])
data class ReceiptSettingsEntity(
    @PrimaryKey val id: UUID,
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

@Entity(tableName = "invoice_settings", foreignKeys = [ForeignKey(entity = BranchEntity::class, parentColumns = ["id"], childColumns = ["branchId"], onDelete = ForeignKey.NO_ACTION)], indices = [Index("organizationId"), Index(value = ["branchId"], unique = true), Index("syncState")])
data class InvoiceSettingsEntity(
    @PrimaryKey val id: UUID,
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

@Entity(tableName = "appointment_settings", foreignKeys = [ForeignKey(entity = BranchEntity::class, parentColumns = ["id"], childColumns = ["branchId"], onDelete = ForeignKey.NO_ACTION)], indices = [Index("organizationId"), Index(value = ["branchId"], unique = true), Index("syncState")])
data class AppointmentSettingsEntity(
    @PrimaryKey val id: UUID,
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

@Entity(tableName = "tax_settings", foreignKeys = [ForeignKey(entity = BranchEntity::class, parentColumns = ["id"], childColumns = ["branchId"], onDelete = ForeignKey.NO_ACTION)], indices = [Index("organizationId"), Index(value = ["branchId"], unique = true), Index("syncState")])
data class TaxSettingsEntity(
    @PrimaryKey val id: UUID,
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

@Entity(tableName = "device_settings", foreignKeys = [ForeignKey(entity = BranchEntity::class, parentColumns = ["id"], childColumns = ["branchId"], onDelete = ForeignKey.NO_ACTION)], indices = [Index("organizationId"), Index("branchId"), Index(value = ["deviceId"], unique = true), Index("syncState")])
data class DeviceSettingsEntity(
    @PrimaryKey val id: UUID,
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
