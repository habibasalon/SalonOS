package com.habiba.salonos.staff.domain.permission

import com.habiba.salonos.staff.domain.model.Permission
import com.habiba.salonos.staff.domain.model.Role
import com.habiba.salonos.staff.domain.model.RoleType
import com.habiba.salonos.staff.domain.model.StaffMember
import com.habiba.salonos.staff.domain.model.StaffStatus

sealed class PermissionCheckResult {
    data object Allowed : PermissionCheckResult()
    data class Denied(val reason: String) : PermissionCheckResult()
}

class PermissionDeniedException(message: String) : IllegalStateException(message)

class PermissionEngine {
    fun hasPermission(staff: StaffMember?, role: Role?, permission: Permission): PermissionCheckResult {
        if (staff == null) return PermissionCheckResult.Denied("No active staff session")
        if (staff.status != StaffStatus.ACTIVE || staff.deletedAt != null) {
            return PermissionCheckResult.Denied("Staff member is not active")
        }
        if (role == null || role.status != StaffStatus.ACTIVE || role.deletedAt != null) {
            return PermissionCheckResult.Denied("Staff role is not active")
        }
        if (role.type == RoleType.OWNER) return PermissionCheckResult.Allowed
        if (permission in permissionsFor(role)) return PermissionCheckResult.Allowed
        return PermissionCheckResult.Denied("${role.name} cannot ${permission.name.lowercase().replace('_', ' ')}")
    }

    fun hasAnyPermission(staff: StaffMember?, role: Role?, permissions: Set<Permission>): PermissionCheckResult {
        return permissions.firstNotNullOfOrNull { permission ->
            hasPermission(staff, role, permission).takeIf { it is PermissionCheckResult.Allowed }
        } ?: PermissionCheckResult.Denied("Required permission is missing")
    }

    fun hasAllPermissions(staff: StaffMember?, role: Role?, permissions: Set<Permission>): PermissionCheckResult {
        permissions.forEach { permission ->
            val result = hasPermission(staff, role, permission)
            if (result is PermissionCheckResult.Denied) return result
        }
        return PermissionCheckResult.Allowed
    }

    fun requirePermission(staff: StaffMember?, role: Role?, permission: Permission) {
        val result = hasPermission(staff, role, permission)
        if (result is PermissionCheckResult.Denied) throw PermissionDeniedException(result.reason)
    }

    fun permissionsFor(role: Role): Set<Permission> = when (role.type) {
        RoleType.OWNER -> Permission.entries.toSet()
        RoleType.ADMIN -> Permission.entries.toSet() - Permission.RESOLVE_SYNC_CONFLICTS
        RoleType.MANAGER -> setOf(
            Permission.VIEW_DASHBOARD,
            Permission.VIEW_CUSTOMERS,
            Permission.MANAGE_CUSTOMERS,
            Permission.VIEW_APPOINTMENTS,
            Permission.MANAGE_APPOINTMENTS,
            Permission.CHECK_IN_APPOINTMENT,
            Permission.COMPLETE_APPOINTMENT,
            Permission.VIEW_CATALOG,
            Permission.MANAGE_CATALOG,
            Permission.VIEW_INVOICES,
            Permission.CREATE_INVOICE,
            Permission.VIEW_PAYMENTS,
            Permission.RECEIVE_PAYMENT,
            Permission.VIEW_RECEIPTS,
            Permission.PRINT_RECEIPT,
            Permission.VIEW_REPORTS,
            Permission.VIEW_CASH_DRAWER,
            Permission.OPEN_CASH_DRAWER,
            Permission.CLOSE_CASH_DRAWER,
            Permission.VIEW_STAFF,
            Permission.MANAGE_STAFF,
            Permission.VIEW_SETTINGS
        )
        RoleType.CASHIER -> setOf(
            Permission.VIEW_DASHBOARD,
            Permission.VIEW_CUSTOMERS,
            Permission.VIEW_APPOINTMENTS,
            Permission.VIEW_CATALOG,
            Permission.VIEW_INVOICES,
            Permission.CREATE_INVOICE,
            Permission.VIEW_PAYMENTS,
            Permission.RECEIVE_PAYMENT,
            Permission.VIEW_RECEIPTS,
            Permission.PRINT_RECEIPT,
            Permission.VIEW_CASH_DRAWER,
            Permission.OPEN_CASH_DRAWER,
            Permission.CLOSE_CASH_DRAWER
        )
        RoleType.STAFF,
        RoleType.BEAUTICIAN -> setOf(
            Permission.VIEW_DASHBOARD,
            Permission.VIEW_CUSTOMERS,
            Permission.VIEW_APPOINTMENTS,
            Permission.MANAGE_APPOINTMENTS,
            Permission.CHECK_IN_APPOINTMENT,
            Permission.COMPLETE_APPOINTMENT,
            Permission.VIEW_CATALOG,
            Permission.VIEW_RECEIPTS,
            Permission.PRINT_RECEIPT
        )
        RoleType.RECEPTIONIST -> setOf(
            Permission.VIEW_DASHBOARD,
            Permission.VIEW_CUSTOMERS,
            Permission.MANAGE_CUSTOMERS,
            Permission.VIEW_APPOINTMENTS,
            Permission.MANAGE_APPOINTMENTS,
            Permission.CHECK_IN_APPOINTMENT,
            Permission.VIEW_CATALOG,
            Permission.VIEW_INVOICES,
            Permission.CREATE_INVOICE,
            Permission.VIEW_PAYMENTS,
            Permission.RECEIVE_PAYMENT,
            Permission.VIEW_RECEIPTS,
            Permission.PRINT_RECEIPT
        )
        RoleType.ACCOUNTANT -> setOf(
            Permission.VIEW_DASHBOARD,
            Permission.VIEW_CUSTOMERS,
            Permission.VIEW_INVOICES,
            Permission.VIEW_PAYMENTS,
            Permission.VIEW_REPORTS,
            Permission.VIEW_CASH_DRAWER
        )
    } + role.permissions
}

object DefaultRoleTemplates {
    fun permissionsFor(type: RoleType): Set<Permission> = PermissionEngine().permissionsFor(
        Role(
            id = java.util.UUID.randomUUID(),
            organizationId = "",
            branchId = java.util.UUID.randomUUID(),
            name = type.name.lowercase().replaceFirstChar { it.uppercase() },
            description = null,
            type = type,
            isSystemRole = true,
            permissions = emptySet(),
            status = StaffStatus.ACTIVE,
            createdAt = java.time.LocalDateTime.MIN,
            updatedAt = java.time.LocalDateTime.MIN,
            deletedAt = null,
            syncState = com.habiba.salonos.sync.SyncStatus.PENDING,
            version = 1L
        )
    )
}
