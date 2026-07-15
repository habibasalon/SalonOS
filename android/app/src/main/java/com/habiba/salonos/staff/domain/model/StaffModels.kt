package com.habiba.salonos.staff.domain.model

import com.habiba.salonos.sync.SyncStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class StaffMember(
    val id: UUID,
    val organizationId: String,
    val branchId: UUID,
    val employeeNumber: String,
    val firstName: String,
    val lastName: String,
    val fullName: String,
    val phone: String?,
    val email: String?,
    val roleId: UUID,
    val status: StaffStatus,
    val jobTitle: String?,
    val specialties: List<String>,
    val canTakeAppointments: Boolean,
    val canReceivePayments: Boolean,
    val commissionEligible: Boolean,
    val commissionRateBasisPoints: Int?,
    val hireDate: LocalDate?,
    val terminationDate: LocalDate?,
    val lastLoginAt: LocalDateTime?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val deletedAt: LocalDateTime?,
    val createdBy: UUID?,
    val updatedBy: UUID?,
    val syncState: SyncStatus,
    val version: Long
)

enum class StaffStatus {
    ACTIVE,
    INACTIVE,
    SUSPENDED,
    ARCHIVED
}

data class Role(
    val id: UUID,
    val organizationId: String,
    val branchId: UUID,
    val name: String,
    val description: String?,
    val type: RoleType,
    val isSystemRole: Boolean,
    val permissions: Set<Permission>,
    val status: StaffStatus,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val deletedAt: LocalDateTime?,
    val syncState: SyncStatus,
    val version: Long
)

enum class RoleType {
    OWNER,
    ADMIN,
    MANAGER,
    CASHIER,
    STAFF,
    RECEPTIONIST,
    BEAUTICIAN,
    ACCOUNTANT
}

enum class Permission {
    VIEW_DASHBOARD,
    VIEW_CUSTOMERS,
    MANAGE_CUSTOMERS,
    VIEW_APPOINTMENTS,
    MANAGE_APPOINTMENTS,
    CHECK_IN_APPOINTMENT,
    COMPLETE_APPOINTMENT,
    VIEW_CATALOG,
    MANAGE_CATALOG,
    VIEW_INVOICES,
    CREATE_INVOICE,
    VOID_INVOICE,
    VIEW_PAYMENTS,
    RECEIVE_PAYMENT,
    REFUND_PAYMENT,
    VIEW_RECEIPTS,
    PRINT_RECEIPT,
    VIEW_REPORTS,
    VIEW_CASH_DRAWER,
    OPEN_CASH_DRAWER,
    CLOSE_CASH_DRAWER,
    VIEW_STAFF,
    MANAGE_STAFF,
    MANAGE_ROLES,
    VIEW_SETTINGS,
    MANAGE_SETTINGS,
    RESOLVE_SYNC_CONFLICTS
}

data class StaffSession(
    val id: UUID,
    val staffId: UUID,
    val branchId: UUID,
    val organizationId: String,
    val startedAt: LocalDateTime,
    val endedAt: LocalDateTime?,
    val deviceId: String,
    val status: StaffSessionStatus
)

enum class StaffSessionStatus {
    ACTIVE,
    ENDED,
    EXPIRED
}

data class StaffPinCredential(
    val id: UUID,
    val staffId: UUID,
    val pinHash: String,
    val salt: String,
    val algorithm: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

data class StaffAuditEvent(
    val id: UUID,
    val organizationId: String,
    val branchId: UUID,
    val staffId: UUID?,
    val eventType: StaffAuditEventType,
    val entityType: String?,
    val entityId: String?,
    val description: String,
    val createdAt: LocalDateTime,
    val deviceId: String
)

enum class StaffAuditEventType {
    LOGIN,
    LOGOUT,
    CREATE_CUSTOMER,
    UPDATE_CUSTOMER,
    CREATE_APPOINTMENT,
    UPDATE_APPOINTMENT,
    CREATE_INVOICE,
    VOID_INVOICE,
    RECEIVE_PAYMENT,
    REFUND_PAYMENT,
    PRINT_RECEIPT,
    OPEN_CASH_DRAWER,
    CLOSE_CASH_DRAWER,
    MANAGE_STAFF,
    MANAGE_ROLE,
    SETTINGS_CHANGE
}
