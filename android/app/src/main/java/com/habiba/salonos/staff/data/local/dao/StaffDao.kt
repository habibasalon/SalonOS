package com.habiba.salonos.staff.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.habiba.salonos.staff.data.local.entity.RoleEntity
import com.habiba.salonos.staff.data.local.entity.StaffAuditEventEntity
import com.habiba.salonos.staff.data.local.entity.StaffMemberEntity
import com.habiba.salonos.staff.data.local.entity.StaffPinCredentialEntity
import com.habiba.salonos.staff.data.local.entity.StaffSessionEntity
import com.habiba.salonos.staff.domain.model.RoleType
import com.habiba.salonos.staff.domain.model.StaffSessionStatus
import com.habiba.salonos.staff.domain.model.StaffStatus
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime
import java.util.UUID

@Dao
interface StaffDao {
    @Query("SELECT * FROM staff_members WHERE deletedAt IS NULL ORDER BY firstName, lastName")
    fun observeStaff(): Flow<List<StaffMemberEntity>>

    @Query("SELECT * FROM staff_members WHERE status = 'ACTIVE' AND deletedAt IS NULL ORDER BY firstName, lastName")
    fun observeActiveStaff(): Flow<List<StaffMemberEntity>>

    @Query("SELECT * FROM staff_members WHERE id = :id")
    fun observeById(id: UUID): Flow<StaffMemberEntity?>

    @Query("SELECT * FROM staff_members WHERE id = :id")
    fun getById(id: UUID): StaffMemberEntity?

    @Query("SELECT * FROM staff_members WHERE roleId = :roleId AND deletedAt IS NULL ORDER BY firstName, lastName")
    fun observeByRole(roleId: UUID): Flow<List<StaffMemberEntity>>

    @Query(
        """
        SELECT * FROM staff_members
        WHERE deletedAt IS NULL
        AND (
            firstName LIKE '%' || :query || '%'
            OR lastName LIKE '%' || :query || '%'
            OR fullName LIKE '%' || :query || '%'
            OR employeeNumber LIKE '%' || :query || '%'
            OR phone LIKE '%' || :query || '%'
            OR email LIKE '%' || :query || '%'
        )
        ORDER BY firstName, lastName
        """
    )
    fun searchStaff(query: String): Flow<List<StaffMemberEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertStaff(staff: StaffMemberEntity)

    @Update
    fun updateStaff(staff: StaffMemberEntity)

    @Query("UPDATE staff_members SET status = 'ARCHIVED', deletedAt = :deletedAt, updatedAt = :deletedAt, version = version + 1 WHERE id = :id")
    fun softDeleteStaff(id: UUID, deletedAt: LocalDateTime)

    @Query("SELECT * FROM staff_roles WHERE deletedAt IS NULL ORDER BY isSystemRole DESC, name")
    fun observeRoles(): Flow<List<RoleEntity>>

    @Query("SELECT * FROM staff_roles WHERE id = :id")
    fun getRoleById(id: UUID): RoleEntity?

    @Query("SELECT * FROM staff_roles WHERE type = :type AND branchId = :branchId AND deletedAt IS NULL LIMIT 1")
    fun getRoleByType(type: RoleType, branchId: UUID): RoleEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertRole(role: RoleEntity)

    @Update
    fun updateRole(role: RoleEntity)

    @Query("UPDATE staff_roles SET status = 'ARCHIVED', deletedAt = :deletedAt, updatedAt = :deletedAt, version = version + 1 WHERE id = :id")
    fun softDeleteRole(id: UUID, deletedAt: LocalDateTime)

    @Query("SELECT * FROM staff_pin_credentials WHERE staffId = :staffId LIMIT 1")
    fun getPinCredentialForStaff(staffId: UUID): StaffPinCredentialEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertPinCredential(credential: StaffPinCredentialEntity)

    @Update
    fun updatePinCredential(credential: StaffPinCredentialEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun createSession(session: StaffSessionEntity)

    @Query("UPDATE staff_sessions SET endedAt = :endedAt, status = :status WHERE status = 'ACTIVE' AND deviceId = :deviceId")
    fun endActiveSessions(deviceId: String, endedAt: LocalDateTime, status: StaffSessionStatus)

    @Query("SELECT * FROM staff_sessions WHERE status = 'ACTIVE' ORDER BY startedAt DESC LIMIT 1")
    fun observeActiveSession(): Flow<StaffSessionEntity?>

    @Query("SELECT * FROM staff_sessions WHERE status = 'ACTIVE' AND deviceId = :deviceId ORDER BY startedAt DESC LIMIT 1")
    fun getActiveSession(deviceId: String): StaffSessionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertAuditEvent(event: StaffAuditEventEntity)

    @Query("SELECT * FROM staff_audit_events ORDER BY createdAt DESC")
    fun observeAuditEvents(): Flow<List<StaffAuditEventEntity>>

    @Query("SELECT COUNT(*) FROM staff_members WHERE deletedAt IS NULL")
    fun countStaff(): Int

    @Query("SELECT COUNT(*) FROM staff_members WHERE roleId = :roleId AND deletedAt IS NULL")
    fun countStaffForRole(roleId: UUID): Int

    @Query("SELECT COUNT(*) FROM staff_members WHERE branchId = :branchId AND employeeNumber = :employeeNumber AND id != :exceptId AND deletedAt IS NULL")
    fun countEmployeeNumber(branchId: UUID, employeeNumber: String, exceptId: UUID): Int

    @Query("SELECT COUNT(*) FROM staff_members WHERE branchId = :branchId AND phone = :phone AND id != :exceptId AND deletedAt IS NULL")
    fun countPhone(branchId: UUID, phone: String, exceptId: UUID): Int

    @Query("SELECT COUNT(*) FROM staff_members WHERE branchId = :branchId AND email = :email AND id != :exceptId AND deletedAt IS NULL")
    fun countEmail(branchId: UUID, email: String, exceptId: UUID): Int

    @Query(
        """
        SELECT COUNT(*) FROM staff_members
        INNER JOIN staff_roles ON staff_members.roleId = staff_roles.id
        WHERE staff_members.status = :status
        AND staff_members.deletedAt IS NULL
        AND staff_roles.type = :roleType
        """
    )
    fun countActiveByRoleType(status: StaffStatus, roleType: RoleType): Int

    @Query("SELECT * FROM staff_members WHERE employeeNumber = :employeeNumber AND deletedAt IS NULL LIMIT 1")
    fun getByEmployeeNumber(employeeNumber: String): StaffMemberEntity?
}
