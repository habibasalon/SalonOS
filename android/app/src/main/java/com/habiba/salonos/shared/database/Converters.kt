package com.habiba.salonos.shared.database

import androidx.room.TypeConverter
import com.habiba.salonos.customers.domain.CustomerStatus
import com.habiba.salonos.sync.SyncStatus
import java.time.LocalDateTime
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import com.habiba.salonos.appointments.domain.AppointmentStatus
import com.habiba.salonos.appointments.domain.BookingSource
import com.habiba.salonos.appointments.domain.AppointmentColor
import com.habiba.salonos.appointments.domain.SyncPriority
import com.habiba.salonos.invoices.domain.model.InvoiceStatus
import com.habiba.salonos.invoices.domain.model.InvoiceItemType
import com.habiba.salonos.invoices.domain.model.DiscountTarget
import com.habiba.salonos.invoices.domain.model.TaxTarget
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncMutationStatus
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.domain.SyncPriority as OutboxSyncPriority
import com.habiba.salonos.catalog.domain.model.CatalogItemStatus
import com.habiba.salonos.catalog.domain.model.CatalogItemType
import com.habiba.salonos.catalog.domain.model.StockMovementType
import com.habiba.salonos.staff.domain.model.RoleType
import com.habiba.salonos.staff.domain.model.StaffAuditEventType
import com.habiba.salonos.staff.domain.model.StaffSessionStatus
import com.habiba.salonos.staff.domain.model.StaffStatus
import com.habiba.salonos.settings.domain.model.BranchStatus
import com.habiba.salonos.settings.domain.model.BusinessStatus
import com.habiba.salonos.settings.domain.model.DeviceRole
import java.time.DayOfWeek

class Converters {
    @TypeConverter
    fun fromTimestamp(value: String?): LocalDateTime? {
        return value?.let { LocalDateTime.parse(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: LocalDateTime?): String? {
        return date?.toString()
    }

    @TypeConverter
    fun fromUUID(uuid: UUID?): String? {
        return uuid?.toString()
    }

    @TypeConverter
    fun toUUID(uuid: String?): UUID? {
        return uuid?.let { UUID.fromString(it) }
    }

    @TypeConverter
    fun fromCustomerStatus(status: CustomerStatus): String {
        return status.name
    }

    @TypeConverter
    fun toCustomerStatus(status: String): CustomerStatus {
        return CustomerStatus.valueOf(status)
    }

    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String {
        return status.name
    }

    @TypeConverter
    fun toSyncStatus(status: String): SyncStatus {
        return SyncStatus.valueOf(status)
    }

    @TypeConverter
    fun fromLocalDate(value: String?): LocalDate? {
        return value?.let { LocalDate.parse(it) }
    }

    @TypeConverter
    fun dateToLocalDate(date: LocalDate?): String? {
        return date?.toString()
    }

    @TypeConverter
    fun fromLocalTime(value: String?): LocalTime? {
        return value?.let { LocalTime.parse(it) }
    }

    @TypeConverter
    fun dateToLocalTime(time: LocalTime?): String? {
        return time?.toString()
    }

    @TypeConverter
    fun fromAppointmentStatus(status: AppointmentStatus): String {
        return status.name
    }

    @TypeConverter
    fun toAppointmentStatus(status: String): AppointmentStatus {
        return AppointmentStatus.valueOf(status)
    }

    @TypeConverter
    fun fromBookingSource(source: BookingSource): String {
        return source.name
    }

    @TypeConverter
    fun toBookingSource(source: String): BookingSource {
        return BookingSource.valueOf(source)
    }

    @TypeConverter
    fun fromAppointmentColor(color: AppointmentColor): String {
        return color.name
    }

    @TypeConverter
    fun toAppointmentColor(color: String): AppointmentColor {
        return AppointmentColor.valueOf(color)
    }

    @TypeConverter
    fun fromSyncPriority(priority: SyncPriority): String {
        return priority.name
    }

    @TypeConverter
    fun toSyncPriority(priority: String): SyncPriority {
        return SyncPriority.valueOf(priority)
    }

    @TypeConverter
    fun fromInvoiceStatus(status: InvoiceStatus): String {
        return status.name
    }

    @TypeConverter
    fun toInvoiceStatus(status: String): InvoiceStatus {
        return InvoiceStatus.valueOf(status)
    }

    @TypeConverter
    fun fromInvoiceItemType(type: InvoiceItemType): String {
        return type.name
    }

    @TypeConverter
    fun toInvoiceItemType(type: String): InvoiceItemType {
        return InvoiceItemType.valueOf(type)
    }

    @TypeConverter
    fun fromDiscountTarget(target: DiscountTarget): String {
        return target.name
    }

    @TypeConverter
    fun toDiscountTarget(target: String): DiscountTarget {
        return DiscountTarget.valueOf(target)
    }

    @TypeConverter
    fun fromTaxTarget(target: TaxTarget): String {
        return target.name
    }

    @TypeConverter
    fun toTaxTarget(target: String): TaxTarget {
        return TaxTarget.valueOf(target)
    }

    @TypeConverter
    fun fromSyncEntityType(type: SyncEntityType): String {
        return type.name
    }

    @TypeConverter
    fun toSyncEntityType(type: String): SyncEntityType {
        return SyncEntityType.valueOf(type)
    }

    @TypeConverter
    fun fromSyncOperation(operation: SyncOperation): String {
        return operation.name
    }

    @TypeConverter
    fun toSyncOperation(operation: String): SyncOperation {
        return SyncOperation.valueOf(operation)
    }

    @TypeConverter
    fun fromOutboxSyncPriority(priority: OutboxSyncPriority): String {
        return priority.name
    }

    @TypeConverter
    fun toOutboxSyncPriority(priority: String): OutboxSyncPriority {
        return OutboxSyncPriority.valueOf(priority)
    }

    @TypeConverter
    fun fromSyncMutationStatus(status: SyncMutationStatus): String {
        return status.name
    }

    @TypeConverter
    fun toSyncMutationStatus(status: String): SyncMutationStatus {
        return SyncMutationStatus.valueOf(status)
    }

    @TypeConverter
    fun fromCatalogItemType(type: CatalogItemType?): String? {
        return type?.name
    }

    @TypeConverter
    fun toCatalogItemType(type: String?): CatalogItemType? {
        return type?.let { CatalogItemType.valueOf(it) }
    }

    @TypeConverter
    fun fromCatalogItemStatus(status: CatalogItemStatus): String {
        return status.name
    }

    @TypeConverter
    fun toCatalogItemStatus(status: String): CatalogItemStatus {
        return CatalogItemStatus.valueOf(status)
    }

    @TypeConverter
    fun fromStockMovementType(type: StockMovementType): String {
        return type.name
    }

    @TypeConverter
    fun toStockMovementType(type: String): StockMovementType {
        return StockMovementType.valueOf(type)
    }

    @TypeConverter
    fun fromStaffStatus(status: StaffStatus): String {
        return status.name
    }

    @TypeConverter
    fun toStaffStatus(status: String): StaffStatus {
        return StaffStatus.valueOf(status)
    }

    @TypeConverter
    fun fromRoleType(type: RoleType): String {
        return type.name
    }

    @TypeConverter
    fun toRoleType(type: String): RoleType {
        return RoleType.valueOf(type)
    }

    @TypeConverter
    fun fromStaffSessionStatus(status: StaffSessionStatus): String {
        return status.name
    }

    @TypeConverter
    fun toStaffSessionStatus(status: String): StaffSessionStatus {
        return StaffSessionStatus.valueOf(status)
    }

    @TypeConverter
    fun fromStaffAuditEventType(type: StaffAuditEventType): String {
        return type.name
    }

    @TypeConverter
    fun toStaffAuditEventType(type: String): StaffAuditEventType {
        return StaffAuditEventType.valueOf(type)
    }

    @TypeConverter
    fun fromBusinessStatus(status: BusinessStatus): String = status.name

    @TypeConverter
    fun toBusinessStatus(status: String): BusinessStatus = BusinessStatus.valueOf(status)

    @TypeConverter
    fun fromBranchStatus(status: BranchStatus): String = status.name

    @TypeConverter
    fun toBranchStatus(status: String): BranchStatus = BranchStatus.valueOf(status)

    @TypeConverter
    fun fromDeviceRole(role: DeviceRole): String = role.name

    @TypeConverter
    fun toDeviceRole(role: String): DeviceRole = DeviceRole.valueOf(role)

    @TypeConverter
    fun fromDayOfWeek(day: DayOfWeek): String = day.name

    @TypeConverter
    fun toDayOfWeek(day: String): DayOfWeek = DayOfWeek.valueOf(day)
}
