package com.habiba.salonos.staff.sync

import com.habiba.salonos.staff.data.local.entity.RoleEntity
import com.habiba.salonos.staff.data.local.entity.StaffAuditEventEntity
import com.habiba.salonos.staff.data.local.entity.StaffMemberEntity
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.serializer.CanonicalSyncPayload
import com.habiba.salonos.sync.serializer.putNullable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object StaffSyncPayloads {
    fun staffMember(staff: StaffMemberEntity, operation: SyncOperation): String = CanonicalSyncPayload.encode(
        entityType = SyncEntityType.STAFF_MEMBER,
        entityId = staff.id.toString(),
        operation = operation,
        entityVersion = staff.version,
        organizationId = staff.organizationId,
        branchId = staff.branchId.toString(),
        updatedAt = staff.updatedAt.toString(),
        deletedAt = staff.deletedAt?.toString(),
        data = buildJsonObject {
            put("id", staff.id.toString())
            put("roleId", staff.roleId.toString())
            put("employeeNumber", staff.employeeNumber)
            put("firstName", staff.firstName)
            put("lastName", staff.lastName)
            put("fullName", staff.fullName)
            putNullable("phone", staff.phone)
            putNullable("email", staff.email)
            putNullable("jobTitle", staff.jobTitle)
            put("status", staff.status.name)
            put("canTakeAppointments", staff.canTakeAppointments)
            put("canReceivePayments", staff.canReceivePayments)
            put("commissionEligible", staff.commissionEligible)
            staff.commissionRateBasisPoints?.let { put("commissionRateBasisPoints", it) }
            put("createdAt", staff.createdAt.toString())
            put("updatedAt", staff.updatedAt.toString())
            put("version", staff.version)
        }
    )

    fun role(role: RoleEntity, operation: SyncOperation): String = CanonicalSyncPayload.encode(
        entityType = SyncEntityType.ROLE,
        entityId = role.id.toString(),
        operation = operation,
        entityVersion = role.version,
        organizationId = role.organizationId,
        branchId = role.branchId.toString(),
        updatedAt = role.updatedAt.toString(),
        deletedAt = role.deletedAt?.toString(),
        data = buildJsonObject {
            put("id", role.id.toString())
            put("name", role.name)
            putNullable("description", role.description)
            put("type", role.type.name)
            put("isSystemRole", role.isSystemRole)
            put("permissions", role.permissionsCsv)
            put("status", role.status.name)
            put("createdAt", role.createdAt.toString())
            put("updatedAt", role.updatedAt.toString())
            put("version", role.version)
        }
    )

    fun auditEvent(event: StaffAuditEventEntity): String = CanonicalSyncPayload.encode(
        entityType = SyncEntityType.STAFF_AUDIT_EVENT,
        entityId = event.id.toString(),
        operation = SyncOperation.UPSERT,
        entityVersion = 1L,
        organizationId = event.organizationId,
        branchId = event.branchId.toString(),
        updatedAt = event.createdAt.toString(),
        data = buildJsonObject {
            put("id", event.id.toString())
            putNullable("staffId", event.staffId?.toString())
            put("eventType", event.eventType.name)
            putNullable("targetEntityType", event.entityType)
            putNullable("targetEntityId", event.entityId)
            put("description", event.description)
            put("createdAt", event.createdAt.toString())
            put("deviceId", event.deviceId)
        }
    )
}
