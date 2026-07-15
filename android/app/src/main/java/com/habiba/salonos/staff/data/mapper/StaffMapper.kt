package com.habiba.salonos.staff.data.mapper

import com.habiba.salonos.staff.data.local.entity.RoleEntity
import com.habiba.salonos.staff.data.local.entity.StaffAuditEventEntity
import com.habiba.salonos.staff.data.local.entity.StaffMemberEntity
import com.habiba.salonos.staff.data.local.entity.StaffPinCredentialEntity
import com.habiba.salonos.staff.data.local.entity.StaffSessionEntity
import com.habiba.salonos.staff.domain.model.Permission
import com.habiba.salonos.staff.domain.model.Role
import com.habiba.salonos.staff.domain.model.StaffAuditEvent
import com.habiba.salonos.staff.domain.model.StaffMember
import com.habiba.salonos.staff.domain.model.StaffPinCredential
import com.habiba.salonos.staff.domain.model.StaffSession

fun StaffMemberEntity.toDomain(): StaffMember = StaffMember(
    id = id,
    organizationId = organizationId,
    branchId = branchId,
    employeeNumber = employeeNumber,
    firstName = firstName,
    lastName = lastName,
    fullName = fullName,
    phone = phone,
    email = email,
    roleId = roleId,
    status = status,
    jobTitle = jobTitle,
    specialties = specialtiesCsv.csvToList(),
    canTakeAppointments = canTakeAppointments,
    canReceivePayments = canReceivePayments,
    commissionEligible = commissionEligible,
    commissionRateBasisPoints = commissionRateBasisPoints,
    hireDate = hireDate,
    terminationDate = terminationDate,
    lastLoginAt = lastLoginAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    createdBy = createdBy,
    updatedBy = updatedBy,
    syncState = syncState,
    version = version
)

fun StaffMember.toEntity(): StaffMemberEntity = StaffMemberEntity(
    id = id,
    organizationId = organizationId,
    branchId = branchId,
    employeeNumber = employeeNumber,
    firstName = firstName,
    lastName = lastName,
    fullName = fullName.ifBlank { listOf(firstName, lastName).filter { it.isNotBlank() }.joinToString(" ") },
    phone = phone?.trim()?.takeIf { it.isNotBlank() },
    email = email?.trim()?.takeIf { it.isNotBlank() },
    roleId = roleId,
    status = status,
    jobTitle = jobTitle,
    specialtiesCsv = specialties.joinToStringCsv(),
    canTakeAppointments = canTakeAppointments,
    canReceivePayments = canReceivePayments,
    commissionEligible = commissionEligible,
    commissionRateBasisPoints = commissionRateBasisPoints,
    hireDate = hireDate,
    terminationDate = terminationDate,
    lastLoginAt = lastLoginAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    createdBy = createdBy,
    updatedBy = updatedBy,
    syncState = syncState,
    version = version
)

fun RoleEntity.toDomain(): Role = Role(
    id = id,
    organizationId = organizationId,
    branchId = branchId,
    name = name,
    description = description,
    type = type,
    isSystemRole = isSystemRole,
    permissions = permissionsCsv.csvToList().mapNotNull { name ->
        runCatching { Permission.valueOf(name) }.getOrNull()
    }.toSet(),
    status = status,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    syncState = syncState,
    version = version
)

fun Role.toEntity(): RoleEntity = RoleEntity(
    id = id,
    organizationId = organizationId,
    branchId = branchId,
    name = name,
    description = description,
    type = type,
    isSystemRole = isSystemRole,
    permissionsCsv = permissions.map { it.name }.sorted().joinToStringCsv(),
    status = status,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    syncState = syncState,
    version = version
)

fun StaffPinCredentialEntity.toDomain(): StaffPinCredential = StaffPinCredential(
    id = id,
    staffId = staffId,
    pinHash = pinHash,
    salt = salt,
    algorithm = algorithm,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun StaffPinCredential.toEntity(): StaffPinCredentialEntity = StaffPinCredentialEntity(
    id = id,
    staffId = staffId,
    pinHash = pinHash,
    salt = salt,
    algorithm = algorithm,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun StaffSessionEntity.toDomain(): StaffSession = StaffSession(
    id = id,
    staffId = staffId,
    branchId = branchId,
    organizationId = organizationId,
    startedAt = startedAt,
    endedAt = endedAt,
    deviceId = deviceId,
    status = status
)

fun StaffSession.toEntity(): StaffSessionEntity = StaffSessionEntity(
    id = id,
    staffId = staffId,
    branchId = branchId,
    organizationId = organizationId,
    startedAt = startedAt,
    endedAt = endedAt,
    deviceId = deviceId,
    status = status
)

fun StaffAuditEventEntity.toDomain(): StaffAuditEvent = StaffAuditEvent(
    id = id,
    organizationId = organizationId,
    branchId = branchId,
    staffId = staffId,
    eventType = eventType,
    entityType = entityType,
    entityId = entityId,
    description = description,
    createdAt = createdAt,
    deviceId = deviceId
)

fun StaffAuditEvent.toEntity(): StaffAuditEventEntity = StaffAuditEventEntity(
    id = id,
    organizationId = organizationId,
    branchId = branchId,
    staffId = staffId,
    eventType = eventType,
    entityType = entityType,
    entityId = entityId,
    description = description,
    createdAt = createdAt,
    deviceId = deviceId
)

private fun String.csvToList(): List<String> = split("|").map { it.trim() }.filter { it.isNotBlank() }
private fun List<String>.joinToStringCsv(): String = joinToString("|") { it.trim() }
