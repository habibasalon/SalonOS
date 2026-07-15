package com.habiba.salonos.staff.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habiba.salonos.staff.domain.model.RoleType
import com.habiba.salonos.staff.domain.model.StaffAuditEventType
import com.habiba.salonos.staff.domain.model.StaffSessionStatus
import com.habiba.salonos.staff.domain.model.StaffStatus
import com.habiba.salonos.sync.SyncStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Entity(
    tableName = "staff_roles",
    indices = [
        Index("organizationId"),
        Index("branchId"),
        Index("status"),
        Index("syncState"),
        Index("deletedAt")
    ]
)
data class RoleEntity(
    @PrimaryKey val id: UUID,
    val organizationId: String,
    val branchId: UUID,
    val name: String,
    val description: String?,
    val type: RoleType,
    val isSystemRole: Boolean,
    val permissionsCsv: String,
    val status: StaffStatus,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val deletedAt: LocalDateTime?,
    val syncState: SyncStatus,
    val version: Long
)

@Entity(
    tableName = "staff_members",
    foreignKeys = [
        ForeignKey(
            entity = RoleEntity::class,
            parentColumns = ["id"],
            childColumns = ["roleId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [
        Index("organizationId"),
        Index("branchId"),
        Index("roleId"),
        Index("employeeNumber"),
        Index("phone"),
        Index("email"),
        Index("status"),
        Index("syncState"),
        Index("deletedAt"),
        Index(value = ["branchId", "employeeNumber"], unique = true),
        Index(value = ["branchId", "phone"], unique = true),
        Index(value = ["branchId", "email"], unique = true)
    ]
)
data class StaffMemberEntity(
    @PrimaryKey val id: UUID,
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
    val specialtiesCsv: String,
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

@Entity(
    tableName = "staff_pin_credentials",
    foreignKeys = [
        ForeignKey(
            entity = StaffMemberEntity::class,
            parentColumns = ["id"],
            childColumns = ["staffId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["staffId"], unique = true)]
)
data class StaffPinCredentialEntity(
    @PrimaryKey val id: UUID,
    val staffId: UUID,
    val pinHash: String,
    val salt: String,
    val algorithm: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

@Entity(
    tableName = "staff_sessions",
    foreignKeys = [
        ForeignKey(
            entity = StaffMemberEntity::class,
            parentColumns = ["id"],
            childColumns = ["staffId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [
        Index("organizationId"),
        Index("branchId"),
        Index("staffId"),
        Index("status")
    ]
)
data class StaffSessionEntity(
    @PrimaryKey val id: UUID,
    val staffId: UUID,
    val branchId: UUID,
    val organizationId: String,
    val startedAt: LocalDateTime,
    val endedAt: LocalDateTime?,
    val deviceId: String,
    val status: StaffSessionStatus
)

@Entity(
    tableName = "staff_audit_events",
    foreignKeys = [
        ForeignKey(
            entity = StaffMemberEntity::class,
            parentColumns = ["id"],
            childColumns = ["staffId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [
        Index("organizationId"),
        Index("branchId"),
        Index("staffId"),
        Index("eventType"),
        Index("createdAt")
    ]
)
data class StaffAuditEventEntity(
    @PrimaryKey val id: UUID,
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
