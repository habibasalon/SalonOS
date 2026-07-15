package com.habiba.salonos.staff.domain

import com.habiba.salonos.staff.data.mapper.toEntity
import com.habiba.salonos.staff.domain.model.Permission
import com.habiba.salonos.staff.domain.model.Role
import com.habiba.salonos.staff.domain.model.RoleType
import com.habiba.salonos.staff.domain.model.StaffAuditEvent
import com.habiba.salonos.staff.domain.model.StaffAuditEventType
import com.habiba.salonos.staff.domain.model.StaffMember
import com.habiba.salonos.staff.domain.model.StaffStatus
import com.habiba.salonos.staff.domain.permission.PermissionCheckResult
import com.habiba.salonos.staff.domain.permission.PermissionDeniedException
import com.habiba.salonos.staff.domain.permission.PermissionEngine
import com.habiba.salonos.staff.domain.session.StaffPinHasher
import com.habiba.salonos.staff.domain.validation.StaffValidator
import com.habiba.salonos.staff.sync.StaffSyncPayloads
import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.sync.domain.SyncOperation
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.util.UUID

class StaffFoundationTest {
    private val engine = PermissionEngine()

    @Test
    fun `PIN hashing does not store plaintext`() {
        val pin = "1234".toCharArray()
        val hashed = StaffPinHasher(iterations = 1_000).hash(pin)

        assertNotEquals("1234", hashed.hash)
        assertNotEquals("1234", hashed.salt)
        assertTrue(hashed.hash.isNotBlank())
        assertTrue(hashed.salt.isNotBlank())
    }

    @Test
    fun `correct PIN login check succeeds`() {
        val hasher = StaffPinHasher(iterations = 1_000)
        val hashed = hasher.hash("2468".toCharArray())

        assertTrue(hasher.verify("2468".toCharArray(), hashed.hash, hashed.salt))
    }

    @Test
    fun `wrong PIN login check fails`() {
        val hasher = StaffPinHasher(iterations = 1_000)
        val hashed = hasher.hash("2468".toCharArray())

        assertFalse(hasher.verify("1357".toCharArray(), hashed.hash, hashed.salt))
    }

    @Test
    fun `OWNER has all permissions`() {
        val result = engine.hasAllPermissions(staff(), role(RoleType.OWNER), Permission.entries.toSet())

        assertTrue(result is PermissionCheckResult.Allowed)
    }

    @Test
    fun `CASHIER cannot manage roles`() {
        val result = engine.hasPermission(staff(roleId = cashierRoleId), role(RoleType.CASHIER, cashierRoleId), Permission.MANAGE_ROLES)

        assertTrue(result is PermissionCheckResult.Denied)
    }

    @Test
    fun `BEAUTICIAN cannot refund payments`() {
        val result = engine.hasPermission(staff(roleId = beauticianRoleId), role(RoleType.BEAUTICIAN, beauticianRoleId), Permission.REFUND_PAYMENT)

        assertTrue(result is PermissionCheckResult.Denied)
    }

    @Test
    fun `MANAGER can manage appointments and catalog`() {
        val manager = role(RoleType.MANAGER, managerRoleId)

        assertTrue(engine.hasPermission(staff(roleId = managerRoleId), manager, Permission.MANAGE_APPOINTMENTS) is PermissionCheckResult.Allowed)
        assertTrue(engine.hasPermission(staff(roleId = managerRoleId), manager, Permission.MANAGE_CATALOG) is PermissionCheckResult.Allowed)
    }

    @Test
    fun `suspended staff has no permissions`() {
        val result = engine.hasPermission(staff(status = StaffStatus.SUSPENDED), role(RoleType.OWNER), Permission.MANAGE_SETTINGS)

        assertTrue(result is PermissionCheckResult.Denied)
    }

    @Test(expected = PermissionDeniedException::class)
    fun `permission check blocks protected action`() {
        engine.requirePermission(staff(roleId = cashierRoleId), role(RoleType.CASHIER, cashierRoleId), Permission.MANAGE_ROLES)
    }

    @Test
    fun `inactive staff login is invalid for permission use`() {
        val result = engine.hasPermission(staff(status = StaffStatus.INACTIVE), role(RoleType.ADMIN), Permission.VIEW_DASHBOARD)

        assertTrue(result is PermissionCheckResult.Denied)
    }

    @Test
    fun `staff validation catches required and duplicate fields`() {
        val result = StaffValidator().validateStaff(
            staff = staff(firstName = ""),
            employeeNumberExists = true,
            phoneExists = true,
            emailExists = true
        )

        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.contains("First name") })
        assertTrue(result.errors.any { it.contains("Employee number") })
        assertTrue(result.errors.any { it.contains("Phone") })
        assertTrue(result.errors.any { it.contains("Email") })
    }

    @Test
    fun `role validation blocks archiving only owner role`() {
        val result = StaffValidator().validateRole(role(RoleType.OWNER).copy(deletedAt = LocalDateTime.now()), isOnlyOwnerRole = true)

        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.contains("owner role") })
    }

    @Test
    fun `cannot archive only active owner`() {
        val result = StaffValidator().validateArchiveStaff(staff(), isOnlyActiveOwner = true)

        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.contains("only active owner") })
    }

    @Test
    fun `audit event creation model is append-only compatible`() {
        val event = StaffAuditEvent(
            id = UUID.randomUUID(),
            organizationId = "org",
            branchId = branchId,
            staffId = staffId,
            eventType = StaffAuditEventType.RECEIVE_PAYMENT,
            entityType = "payments",
            entityId = "payment-1",
            description = "Received payment",
            createdAt = LocalDateTime.now(),
            deviceId = "device"
        )

        assertTrue(event.id.toString().isNotBlank())
        assertTrue(event.description.contains("payment"))
    }

    @Test
    fun `staff sync payload excludes PIN fields`() {
        val payload = StaffSyncPayloads.staffMember(staff().toEntity(), SyncOperation.CREATE)
        val parsed = Json.parseToJsonElement(payload) as JsonObject

        assertFalse(payload.contains("pin", ignoreCase = true))
        assertFalse(payload.contains("hash", ignoreCase = true))
        assertFalse(payload.contains("salt", ignoreCase = true))
        assertTrue(payload.contains("STAFF_MEMBER"))
        assertTrue(parsed.stringValue("entityId") == staffId.toString())
        assertTrue(parsed.stringValue("operation") == "UPSERT")
        assertTrue(parsed["entityVersion"].toString() == "1")
        assertTrue((parsed["data"] as JsonObject).stringValue("firstName") == "Habiba")
    }

    @Test
    fun `role sync payload contains envelope entityId`() {
        val payload = StaffSyncPayloads.role(role(RoleType.OWNER).toEntity(), SyncOperation.CREATE)
        val parsed = Json.parseToJsonElement(payload) as JsonObject

        assertTrue(parsed.stringValue("entityId") == ownerRoleId.toString())
        assertTrue(parsed.stringValue("entityType") == "ROLE")
        assertTrue(parsed.stringValue("operation") == "UPSERT")
        assertTrue((parsed["data"] as JsonObject).stringValue("name") == "OWNER")
    }

    private fun staff(
        firstName: String = "Habiba",
        roleId: UUID = ownerRoleId,
        status: StaffStatus = StaffStatus.ACTIVE
    ): StaffMember {
        val now = LocalDateTime.now()
        return StaffMember(
            id = staffId,
            organizationId = "org",
            branchId = branchId,
            employeeNumber = "EMP-1",
            firstName = firstName,
            lastName = "Owner",
            fullName = "$firstName Owner",
            phone = "03000000000",
            email = "owner@example.com",
            roleId = roleId,
            status = status,
            jobTitle = null,
            specialties = emptyList(),
            canTakeAppointments = true,
            canReceivePayments = true,
            commissionEligible = false,
            commissionRateBasisPoints = null,
            hireDate = null,
            terminationDate = null,
            lastLoginAt = null,
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            createdBy = null,
            updatedBy = null,
            syncState = SyncStatus.PENDING,
            version = 1L
        )
    }

    private fun role(type: RoleType, id: UUID = ownerRoleId): Role {
        val now = LocalDateTime.now()
        return Role(
            id = id,
            organizationId = "org",
            branchId = branchId,
            name = type.name,
            description = null,
            type = type,
            isSystemRole = true,
            permissions = emptySet(),
            status = StaffStatus.ACTIVE,
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            syncState = SyncStatus.PENDING,
            version = 1L
        )
    }

    private companion object {
        val branchId: UUID = UUID.fromString("00000000-0000-0000-0000-000000000001")
        val staffId: UUID = UUID.fromString("00000000-0000-0000-0000-000000000002")
        val ownerRoleId: UUID = UUID.fromString("00000000-0000-0000-0000-000000000003")
        val cashierRoleId: UUID = UUID.fromString("00000000-0000-0000-0000-000000000004")
        val beauticianRoleId: UUID = UUID.fromString("00000000-0000-0000-0000-000000000005")
        val managerRoleId: UUID = UUID.fromString("00000000-0000-0000-0000-000000000006")
    }
}

private fun JsonObject.stringValue(name: String): String? = (this[name] as? JsonPrimitive)?.contentOrNull
