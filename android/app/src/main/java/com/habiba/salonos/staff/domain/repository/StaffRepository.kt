package com.habiba.salonos.staff.domain.repository

import com.habiba.salonos.staff.domain.model.Permission
import com.habiba.salonos.staff.domain.model.Role
import com.habiba.salonos.staff.domain.model.StaffAuditEvent
import com.habiba.salonos.staff.domain.model.StaffMember
import com.habiba.salonos.staff.domain.model.StaffSession
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface StaffRepository {
    fun observeStaff(): Flow<List<StaffMember>>
    fun observeActiveStaff(): Flow<List<StaffMember>>
    fun observeStaffById(id: UUID): Flow<StaffMember?>
    fun searchStaff(query: String): Flow<List<StaffMember>>
    suspend fun createStaff(staff: StaffMember)
    suspend fun updateStaff(staff: StaffMember)
    suspend fun archiveStaff(id: UUID)
    fun observeRoles(): Flow<List<Role>>
    suspend fun createRole(role: Role)
    suspend fun updateRole(role: Role)
    suspend fun archiveRole(id: UUID)
    suspend fun setupFirstOwner(firstName: String, lastName: String, pin: CharArray): StaffMember
    suspend fun setStaffPin(staffId: UUID, pin: CharArray)
    suspend fun loginWithPin(employeeNumber: String, pin: CharArray): StaffMember
    suspend fun logout()
    fun observeActiveSession(): Flow<StaffSession?>
    suspend fun getCurrentStaff(): StaffMember?
    suspend fun hasPermission(permission: Permission): Boolean
    suspend fun requirePermission(permission: Permission)
    suspend fun recordAuditEvent(event: StaffAuditEvent)
}
