package com.habiba.salonos.sync.domain

import java.time.LocalDateTime
import java.util.UUID

data class SyncMutation(
    val id: UUID,
    val entityType: SyncEntityType,
    val entityId: String,
    val operation: SyncOperation,
    val priority: SyncPriority,
    val status: SyncMutationStatus,
    val payloadJson: String,
    val idempotencyKey: String,
    val dependencyKey: String?,
    val attemptCount: Int,
    val maxAttempts: Int,
    val lastAttemptAt: LocalDateTime?,
    val nextAttemptAt: LocalDateTime?,
    val lastError: String?,
    val lastErrorCode: String?,
    val remoteVersion: Long?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val processedAt: LocalDateTime?,
    val branchId: String,
    val organizationId: String,
    val deviceId: String,
    val schemaVersion: Int,
    val entityVersion: Long
)

enum class SyncEntityType {
    CUSTOMER,
    APPOINTMENT,
    INVOICE,
    PAYMENT,
    PAYMENT_SPLIT,
    REFUND,
    CUSTOMER_CREDIT,
    CASH_DRAWER,
    RECEIPT,
    PRINT_JOB,
    CATALOG_ITEM,
    CATALOG_CATEGORY,
    STOCK_MOVEMENT,
    STAFF_MEMBER,
    ROLE,
    STAFF_SESSION,
    STAFF_AUDIT_EVENT,
    BUSINESS_PROFILE,
    BRANCH,
    BUSINESS_HOURS,
    RECEIPT_SETTINGS,
    INVOICE_SETTINGS,
    APPOINTMENT_SETTINGS,
    TAX_SETTINGS,
    DEVICE_SETTINGS
}

enum class SyncOperation {
    CREATE,
    UPDATE,
    DELETE,
    UPSERT,
    VOID,
    REFUND,
    APPLY_CREDIT
}

enum class SyncPriority {
    CRITICAL,
    HIGH,
    NORMAL,
    LOW
}

enum class SyncMutationStatus {
    PENDING,
    PROCESSING,
    SUCCEEDED,
    IN_PROGRESS,
    FAILED_RETRYABLE,
    FAILED_PERMANENT,
    SYNCED,
    CANCELLED,
    CONFLICT
}

enum class SyncHealthState {
    OFFLINE,
    PENDING,
    SYNCING,
    UP_TO_DATE,
    NEEDS_LOGIN,
    CONFLICT,
    ERROR
}

enum class ConflictStrategy {
    LOCAL_WINS,
    REMOTE_WINS,
    MERGE,
    MANUAL_REVIEW
}

data class SyncContext(
    val organizationId: String,
    val branchId: String,
    val deviceId: String
)

object SyncSchema {
    const val CURRENT_VERSION = 1
    const val DEVELOPMENT_ORGANIZATION_ID = "local-dev-organization"
    const val DEFAULT_ENTITY_VERSION = 1L
}

fun SyncPriority.rank(): Int = when (this) {
    SyncPriority.CRITICAL -> 0
    SyncPriority.HIGH -> 1
    SyncPriority.NORMAL -> 2
    SyncPriority.LOW -> 3
}
