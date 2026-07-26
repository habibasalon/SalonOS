package com.habiba.salonos.staff.data.repository

import androidx.room.withTransaction
import com.habiba.salonos.shared.database.SalonDatabase
import com.habiba.salonos.shared.di.LocalAppIdentity
import com.habiba.salonos.staff.data.local.dao.StaffDao
import com.habiba.salonos.staff.data.mapper.toDomain
import com.habiba.salonos.staff.data.mapper.toEntity
import com.habiba.salonos.staff.domain.model.Permission
import com.habiba.salonos.staff.domain.model.Role
import com.habiba.salonos.staff.domain.model.RoleType
import com.habiba.salonos.staff.domain.model.StaffAuditEvent
import com.habiba.salonos.staff.domain.model.StaffAuditEventType
import com.habiba.salonos.staff.domain.model.StaffMember
import com.habiba.salonos.staff.domain.model.StaffPinCredential
import com.habiba.salonos.staff.domain.model.StaffSession
import com.habiba.salonos.staff.domain.model.StaffSessionStatus
import com.habiba.salonos.staff.domain.model.StaffStatus
import com.habiba.salonos.staff.domain.permission.PermissionCheckResult
import com.habiba.salonos.staff.domain.permission.PermissionEngine
import com.habiba.salonos.staff.domain.repository.StaffRepository
import com.habiba.salonos.staff.domain.session.StaffPinHasher
import com.habiba.salonos.staff.domain.validation.StaffValidator
import com.habiba.salonos.staff.sync.StaffSyncPayloads
import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.domain.SyncPriority
import com.habiba.salonos.sync.repository.SyncContextProvider
import com.habiba.salonos.sync.repository.SyncRepository
import com.habiba.salonos.sync.tenant.TenantSelectionRequiredException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.util.UUID

class OfflineFirstStaffRepository(
    private val database: SalonDatabase,
    private val staffDao: StaffDao,
    private val syncRepository: SyncRepository,
    private val syncContextProvider: SyncContextProvider,
    private val permissionEngine: PermissionEngine = PermissionEngine(),
    private val validator: StaffValidator = StaffValidator(),
    private val pinHasher: StaffPinHasher = StaffPinHasher()
) : StaffRepository {
    override fun observeStaff(): Flow<List<StaffMember>> = staffDao.observeStaff().map { rows -> rows.map { it.toDomain() } }

    override fun observeActiveStaff(): Flow<List<StaffMember>> = staffDao.observeActiveStaff().map { rows -> rows.map { it.toDomain() } }

    override fun observeStaffById(id: UUID): Flow<StaffMember?> = staffDao.observeById(id).map { it?.toDomain() }

    override fun searchStaff(query: String): Flow<List<StaffMember>> = staffDao.searchStaff(query).map { rows -> rows.map { it.toDomain() } }

    override suspend fun createStaff(staff: StaffMember) = withContext(Dispatchers.IO) {
        database.withTransaction {
            validateStaff(staff)
            val entity = staff.toEntity()
            staffDao.insertStaff(entity)
            enqueueStaff(entity, SyncOperation.CREATE)
            audit(StaffAuditEventType.MANAGE_STAFF, "staff_members", staff.id.toString(), "Created staff ${staff.fullName}")
        }
        Unit
    }

    override suspend fun updateStaff(staff: StaffMember) = withContext(Dispatchers.IO) {
        database.withTransaction {
            validateStaff(staff)
            val entity = staff.copy(updatedAt = LocalDateTime.now(), version = staff.version + 1).toEntity()
            staffDao.updateStaff(entity)
            enqueueStaff(entity, SyncOperation.UPDATE)
            audit(StaffAuditEventType.MANAGE_STAFF, "staff_members", staff.id.toString(), "Updated staff ${staff.fullName}")
        }
        Unit
    }

    override suspend fun archiveStaff(id: UUID) = withContext(Dispatchers.IO) {
        val now = LocalDateTime.now()
        database.withTransaction {
            val existing = requireNotNull(staffDao.getById(id)) { "Staff member $id does not exist" }.toDomain()
            val role = requireNotNull(staffDao.getRoleById(existing.roleId)) { "Staff role ${existing.roleId} does not exist" }
            val isOnlyOwner = role.type == RoleType.OWNER && staffDao.countActiveByRoleType(StaffStatus.ACTIVE, RoleType.OWNER) <= 1
            validator.validateArchiveStaff(existing, isOnlyOwner).throwIfInvalid()
            staffDao.softDeleteStaff(id, now)
            val archived = requireNotNull(staffDao.getById(id))
            enqueueStaff(archived, SyncOperation.UPDATE)
            audit(StaffAuditEventType.MANAGE_STAFF, "staff_members", id.toString(), "Archived staff ${existing.fullName}")
        }
        Unit
    }

    override fun observeRoles(): Flow<List<Role>> = staffDao.observeRoles().map { rows -> rows.map { it.toDomain() } }

    override suspend fun createRole(role: Role) = withContext(Dispatchers.IO) {
        database.withTransaction {
            validator.validateRole(role).throwIfInvalid()
            val entity = role.toEntity()
            staffDao.insertRole(entity)
            enqueueRole(entity, SyncOperation.CREATE)
            audit(StaffAuditEventType.MANAGE_ROLE, "staff_roles", role.id.toString(), "Created role ${role.name}")
        }
        Unit
    }

    override suspend fun updateRole(role: Role) = withContext(Dispatchers.IO) {
        database.withTransaction {
            validator.validateRole(role).throwIfInvalid()
            val entity = role.copy(updatedAt = LocalDateTime.now(), version = role.version + 1).toEntity()
            staffDao.updateRole(entity)
            enqueueRole(entity, SyncOperation.UPDATE)
            audit(StaffAuditEventType.MANAGE_ROLE, "staff_roles", role.id.toString(), "Updated role ${role.name}")
        }
        Unit
    }

    override suspend fun archiveRole(id: UUID) = withContext(Dispatchers.IO) {
        val now = LocalDateTime.now()
        database.withTransaction {
            val role = requireNotNull(staffDao.getRoleById(id)) { "Role $id does not exist" }.toDomain()
            if (staffDao.countStaffForRole(id) > 0) error("Cannot archive a role that is assigned to staff")
            val isOnlyOwnerRole = role.type == RoleType.OWNER && observeRoles().first().count { it.type == RoleType.OWNER && it.deletedAt == null } <= 1
            validator.validateRole(role.copy(deletedAt = now), isOnlyOwnerRole).throwIfInvalid()
            staffDao.softDeleteRole(id, now)
            val archived = requireNotNull(staffDao.getRoleById(id))
            enqueueRole(archived, SyncOperation.UPDATE)
            audit(StaffAuditEventType.MANAGE_ROLE, "staff_roles", id.toString(), "Archived role ${role.name}")
        }
        Unit
    }

    override suspend fun setupFirstOwner(firstName: String, lastName: String, pin: CharArray): StaffMember = withContext(Dispatchers.IO) {
        validator.validatePin(pin).throwIfInvalid()
        database.withTransaction {
            check(staffDao.countStaff() == 0) { "First owner setup is only available before staff exists" }
            val context = syncContextProvider.currentContextOrNull() ?: error("TENANT_SELECTION_REQUIRED")
            val branchId = UUID.fromString(context.branchId)
            val now = LocalDateTime.now()
            val role = defaultRole(RoleType.OWNER, "Owner", now, context.organizationId, branchId)
            staffDao.insertRole(role.toEntity())
            val owner = StaffMember(
                id = UUID.randomUUID(),
                organizationId = context.organizationId,
                branchId = branchId,
                employeeNumber = "OWNER-001",
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                fullName = listOf(firstName.trim(), lastName.trim()).filter { it.isNotBlank() }.joinToString(" "),
                phone = null,
                email = null,
                roleId = role.id,
                status = StaffStatus.ACTIVE,
                jobTitle = "Owner",
                specialties = emptyList(),
                canTakeAppointments = true,
                canReceivePayments = true,
                commissionEligible = false,
                commissionRateBasisPoints = null,
                hireDate = now.toLocalDate(),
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
            staffDao.insertStaff(owner.toEntity())
            upsertPin(owner.id, pin, now)
            enqueueRole(role.toEntity(), SyncOperation.CREATE)
            enqueueStaff(owner.toEntity(), SyncOperation.CREATE)
            audit(StaffAuditEventType.MANAGE_STAFF, "staff_members", owner.id.toString(), "First owner setup completed")
            owner
        }
    }

    override suspend fun setStaffPin(staffId: UUID, pin: CharArray) = withContext(Dispatchers.IO) {
        validator.validatePin(pin).throwIfInvalid()
        database.withTransaction {
            requireNotNull(staffDao.getById(staffId)) { "Staff member $staffId does not exist" }
            upsertPin(staffId, pin, LocalDateTime.now())
            audit(StaffAuditEventType.MANAGE_STAFF, "staff_members", staffId.toString(), "Updated staff PIN")
        }
        Unit
    }

    override suspend fun loginWithPin(employeeNumber: String, pin: CharArray): StaffMember = withContext(Dispatchers.IO) {
        database.withTransaction {
            val staff = requireNotNull(staffDao.getByEmployeeNumber(employeeNumber.trim())) { "Staff member not found" }
            if (staff.status != StaffStatus.ACTIVE || staff.deletedAt != null) error("Inactive or suspended staff cannot log in")
            val credential = requireNotNull(staffDao.getPinCredentialForStaff(staff.id)) { "PIN is not configured" }
            if (!pinHasher.verify(pin, credential.pinHash, credential.salt)) error("Invalid PIN")
            val now = LocalDateTime.now()
            staffDao.endActiveSessions(LocalAppIdentity.deviceId, now, StaffSessionStatus.ENDED)
            staffDao.updateStaff(staff.copy(lastLoginAt = now, updatedAt = now))
            staffDao.createSession(
                StaffSession(
                    id = UUID.randomUUID(),
                    staffId = staff.id,
                    branchId = staff.branchId,
                    organizationId = staff.organizationId,
                    startedAt = now,
                    endedAt = null,
                    deviceId = LocalAppIdentity.deviceId,
                    status = StaffSessionStatus.ACTIVE
                ).toEntity()
            )
            audit(StaffAuditEventType.LOGIN, "staff_members", staff.id.toString(), "Staff login")
            requireNotNull(staffDao.getById(staff.id)).toDomain()
        }
    }

    override suspend fun logout() = withContext(Dispatchers.IO) {
        database.withTransaction {
            val session = staffDao.getActiveSession(LocalAppIdentity.deviceId)
            staffDao.endActiveSessions(LocalAppIdentity.deviceId, LocalDateTime.now(), StaffSessionStatus.ENDED)
            if (session != null) {
                audit(StaffAuditEventType.LOGOUT, "staff_sessions", session.id.toString(), "Staff logout", session.staffId)
            }
        }
        Unit
    }

    override fun observeActiveSession(): Flow<StaffSession?> = staffDao.observeActiveSession().map { it?.toDomain() }

    override suspend fun getCurrentStaff(): StaffMember? = withContext(Dispatchers.IO) {
        val session = staffDao.getActiveSession(LocalAppIdentity.deviceId) ?: return@withContext null
        staffDao.getById(session.staffId)?.toDomain()
    }

    override suspend fun hasPermission(permission: Permission): Boolean = withContext(Dispatchers.IO) {
        val staff = getCurrentStaff() ?: return@withContext false
        val role = staffDao.getRoleById(staff.roleId)?.toDomain()
        permissionEngine.hasPermission(staff, role, permission) is PermissionCheckResult.Allowed
    }

    override suspend fun requirePermission(permission: Permission) = withContext(Dispatchers.IO) {
        val staff = getCurrentStaff()
        val role = staff?.let { staffDao.getRoleById(it.roleId)?.toDomain() }
        permissionEngine.requirePermission(staff, role, permission)
    }

    override suspend fun recordAuditEvent(event: StaffAuditEvent) = withContext(Dispatchers.IO) {
        staffDao.insertAuditEvent(event.toEntity())
    }

    private suspend fun validateStaff(staff: StaffMember) {
        validator.validateStaff(
            staff = staff,
            employeeNumberExists = staffDao.countEmployeeNumber(staff.branchId, staff.employeeNumber, staff.id) > 0,
            phoneExists = staff.phone?.let { staffDao.countPhone(staff.branchId, it, staff.id) > 0 } ?: false,
            emailExists = staff.email?.let { staffDao.countEmail(staff.branchId, it, staff.id) > 0 } ?: false
        ).throwIfInvalid()
    }

    private suspend fun upsertPin(staffId: UUID, pin: CharArray, now: LocalDateTime) {
        val hashed = pinHasher.hash(pin)
        val existing = staffDao.getPinCredentialForStaff(staffId)
        if (existing == null) {
            staffDao.insertPinCredential(
                StaffPinCredential(
                    id = UUID.randomUUID(),
                    staffId = staffId,
                    pinHash = hashed.hash,
                    salt = hashed.salt,
                    algorithm = hashed.algorithm,
                    createdAt = now,
                    updatedAt = now
                ).toEntity()
            )
        } else {
            staffDao.updatePinCredential(existing.copy(pinHash = hashed.hash, salt = hashed.salt, algorithm = hashed.algorithm, updatedAt = now))
        }
    }

    private suspend fun audit(
        type: StaffAuditEventType,
        entityType: String?,
        entityId: String?,
        description: String,
        staffId: UUID? = null
    ) {
        val session = staffDao.getActiveSession(LocalAppIdentity.deviceId)
        val context = syncContextProvider.currentContextOrNull()
        staffDao.insertAuditEvent(
            StaffAuditEvent(
                id = UUID.randomUUID(),
                organizationId = session?.organizationId ?: context?.organizationId ?: throw TenantSelectionRequiredException(),
                branchId = session?.branchId ?: context?.branchId?.let(UUID::fromString) ?: throw TenantSelectionRequiredException(),
                staffId = staffId ?: session?.staffId,
                eventType = type,
                entityType = entityType,
                entityId = entityId,
                description = description,
                createdAt = LocalDateTime.now(),
                deviceId = LocalAppIdentity.deviceId
            ).toEntity()
        )
    }

    private fun defaultRole(
        type: RoleType,
        name: String,
        now: LocalDateTime,
        organizationId: String,
        branchId: UUID
    ): Role = Role(
        id = UUID.randomUUID(),
        organizationId = organizationId,
        branchId = branchId,
        name = name,
        description = "System ${name.lowercase()} role",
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

    private suspend fun enqueueStaff(entity: com.habiba.salonos.staff.data.local.entity.StaffMemberEntity, operation: SyncOperation) {
        val context = syncContextProvider.selectedContextOrNull(entity.branchId.toString()) ?: return
        syncRepository.enqueueMutation(
            entityType = SyncEntityType.STAFF_MEMBER,
            entityId = entity.id.toString(),
            operation = operation,
            priority = SyncPriority.NORMAL,
            payloadJson = StaffSyncPayloads.staffMember(entity, operation),
            context = context,
            entityVersion = entity.version
        )
    }

    private suspend fun enqueueRole(entity: com.habiba.salonos.staff.data.local.entity.RoleEntity, operation: SyncOperation) {
        val context = syncContextProvider.selectedContextOrNull(entity.branchId.toString()) ?: return
        syncRepository.enqueueMutation(
            entityType = SyncEntityType.ROLE,
            entityId = entity.id.toString(),
            operation = operation,
            priority = SyncPriority.NORMAL,
            payloadJson = StaffSyncPayloads.role(entity, operation),
            context = context,
            entityVersion = entity.version
        )
    }
}
