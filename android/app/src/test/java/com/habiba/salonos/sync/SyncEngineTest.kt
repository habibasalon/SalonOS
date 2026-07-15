package com.habiba.salonos.sync

import com.habiba.salonos.sync.data.SyncCursorEntity
import com.habiba.salonos.sync.data.SyncConflictEntity
import com.habiba.salonos.sync.data.SyncDao
import com.habiba.salonos.sync.data.SyncMutationEntity
import com.habiba.salonos.sync.data.toEntity
import com.habiba.salonos.sync.conflict.ConflictResolution
import com.habiba.salonos.sync.conflict.SyncConflictStatus
import com.habiba.salonos.sync.domain.IdempotencyKeyFactory
import com.habiba.salonos.sync.domain.SyncContext
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncMutation
import com.habiba.salonos.sync.domain.SyncMutationStatus
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.domain.SyncPriority
import com.habiba.salonos.sync.domain.SyncRetryPolicy
import com.habiba.salonos.sync.repository.EnqueueMutationResult
import com.habiba.salonos.sync.repository.RoomSyncRepository
import com.habiba.salonos.sync.serializer.SyncPayloadSerializer
import com.habiba.salonos.sync.worker.SyncProcessor
import com.habiba.salonos.sync.worker.SyncPushResult
import com.habiba.salonos.sync.worker.SyncRemoteGateway
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.util.UUID

class SyncEngineTest {
    private val now: LocalDateTime = LocalDateTime.parse("2026-07-12T10:00:00")
    private val context = SyncContext(
        organizationId = "org-1",
        branchId = "branch-1",
        deviceId = "device-1"
    )

    @Test
    fun `creates deterministic idempotency key`() {
        val first = IdempotencyKeyFactory.create(
            organizationId = "org",
            branchId = "branch",
            deviceId = "device",
            entityType = SyncEntityType.CUSTOMER,
            entityId = "customer",
            operation = SyncOperation.UPDATE,
            entityVersion = 7
        )
        val second = IdempotencyKeyFactory.create("org", "branch", "device", SyncEntityType.CUSTOMER, "customer", SyncOperation.UPDATE, 7)

        assertEquals("org:branch:device:CUSTOMER:customer:UPDATE:7", first)
        assertEquals(first, second)
    }

    @Test
    fun `rejects empty payload`() {
        val serializer = SyncPayloadSerializer()
        val failure = runCatching { serializer.requireValidPayload("{}") }.exceptionOrNull()
        assertNotNull(failure)
        assertTrue(failure is IllegalArgumentException)
    }

    @Test
    fun `rejects missing and blank entityId`() {
        val serializer = SyncPayloadSerializer()
        val missing = validPayload("customer-1", SyncOperation.CREATE).replace("\"entityId\": \"customer-1\",", "")
        val blank = validPayload("", SyncOperation.CREATE)

        assertTrue(runCatching { serializer.requireValidPayload(missing) }.exceptionOrNull() is IllegalArgumentException)
        assertTrue(runCatching { serializer.requireValidPayload(blank) }.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun `mutation metadata must match payload envelope`() {
        val serializer = SyncPayloadSerializer()
        val payload = validPayload("customer-1", SyncOperation.CREATE)

        serializer.requireValidMutationPayload(payload, SyncEntityType.CUSTOMER, "customer-1", SyncOperation.CREATE)

        assertTrue(
            runCatching {
                serializer.requireValidMutationPayload(payload, SyncEntityType.CUSTOMER, "customer-2", SyncOperation.CREATE)
            }.exceptionOrNull() is IllegalArgumentException
        )
        val deleteMismatch = validPayload("customer-1", SyncOperation.DELETE)
        assertTrue(runCatching { serializer.requireValidMutationPayload(deleteMismatch, SyncEntityType.CUSTOMER, "customer-1", SyncOperation.UPDATE) }.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun `canonical upsert requires nested non-empty data`() {
        val valid = validPayload("customer-1", SyncOperation.CREATE)
        val missingData = """
            {
              "entityId": "customer-1",
              "entityType": "CUSTOMER",
              "operation": "UPSERT",
              "schemaVersion": 1,
              "updatedAt": "$now",
              "deletedAt": null,
              "branchId": "branch-1",
              "organizationId": "org-1",
              "entityVersion": 1
            }
        """.trimIndent()

        SyncPayloadSerializer().requireValidPayload(valid)
        assertEquals("UPSERT", valid.jsonObject().stringValue("operation"))
        assertTrue(runCatching { SyncPayloadSerializer().requireValidPayload(missingData) }.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun `pin credential fields are rejected from sync payload`() {
        val payload = """
            {
              "entityId": "staff-1",
              "entityType": "STAFF_MEMBER",
              "operation": "UPSERT",
              "schemaVersion": 1,
              "updatedAt": "$now",
              "branchId": "branch-1",
              "organizationId": "org-1",
              "entityVersion": 1,
              "data": {
                "profile": {
                  "pinHash": "forbidden"
                }
              }
            }
        """.trimIndent()

        assertTrue(runCatching { SyncPayloadSerializer().requireValidPayload(payload) }.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun `delete tombstone payload still contains entityId`() {
        val payload = SyncPayloadSerializer().tombstonePayload(
            entityId = "customer-1",
            entityType = SyncEntityType.CUSTOMER,
            branchId = "branch-1",
            organizationId = "org-1",
            deletedAt = now,
            entityVersion = 2
        )
        val parsed = payload.jsonObject()

        assertEquals("customer-1", parsed.stringValue("entityId"))
        assertEquals("DELETE", parsed.stringValue("operation"))
        assertEquals("2", parsed["entityVersion"].toString())
    }

    @Test
    fun `enqueues mutation and prevents duplicate idempotency`() = runTest {
        val dao = FakeSyncDao()
        val repository = RoomSyncRepository(dao)
        val payload = validPayload("customer-1", SyncOperation.CREATE)

        val first = repository.enqueueMutation(
            entityType = SyncEntityType.CUSTOMER,
            entityId = "customer-1",
            operation = SyncOperation.CREATE,
            priority = SyncPriority.HIGH,
            payloadJson = payload,
            context = context,
            entityVersion = 1,
            now = now
        )
        val second = repository.enqueueMutation(
            entityType = SyncEntityType.CUSTOMER,
            entityId = "customer-1",
            operation = SyncOperation.CREATE,
            priority = SyncPriority.HIGH,
            payloadJson = payload,
            context = context,
            entityVersion = 1,
            now = now
        )

        assertTrue(first is EnqueueMutationResult.Enqueued)
        assertTrue(second is EnqueueMutationResult.Duplicate)
        assertEquals(1, dao.rows.size)
    }

    @Test
    fun `orders pending mutations by priority then creation time`() = runTest {
        val dao = FakeSyncDao()
        dao.insertMutation(testMutation("low-old", SyncPriority.LOW, now.minusMinutes(10)).toEntity())
        dao.insertMutation(testMutation("critical-new", SyncPriority.CRITICAL, now).toEntity())
        dao.insertMutation(testMutation("high-old", SyncPriority.HIGH, now.minusMinutes(30)).toEntity())

        val ordered = dao.pendingDueMutations(now.plusMinutes(1), 10)

        assertEquals(listOf("critical-new", "high-old", "low-old"), ordered.map { it.entityId })
    }

    @Test
    fun `retry policy uses exponential backoff and max attempts`() {
        val policy = SyncRetryPolicy(maxAttempts = 3)

        assertEquals(now.plusSeconds(15), policy.nextAttemptAt(now, attemptCount = 1))
        assertEquals(now.plusSeconds(30), policy.nextAttemptAt(now, attemptCount = 2))
        assertTrue(policy.shouldBecomePermanent(attemptCount = 3))
    }

    @Test
    fun `successful push marks mutation synced and keeps row`() = runTest {
        val dao = FakeSyncDao()
        dao.insertMutation(testMutation("customer-1", SyncPriority.HIGH, now).toEntity())
        val processor = SyncProcessor(dao, StaticGateway(SyncPushResult.Success()))

        val result = processor.processDueMutations(now = now)

        assertEquals(1, result.pushed)
        assertEquals(SyncMutationStatus.SUCCEEDED, dao.rows.single().status)
        assertEquals(1, dao.rows.size)
    }

    @Test
    fun `retryable failure schedules retry and does not delete row`() = runTest {
        val dao = FakeSyncDao()
        dao.insertMutation(testMutation("customer-1", SyncPriority.HIGH, now).toEntity())
        val processor = SyncProcessor(dao, StaticGateway(SyncPushResult.RetryableError("network down")))

        val result = processor.processDueMutations(now = now)

        assertEquals(1, result.retried)
        assertEquals(SyncMutationStatus.FAILED_RETRYABLE, dao.rows.single().status)
        assertNotNull(dao.rows.single().nextAttemptAt)
        assertEquals(1, dao.rows.size)
    }

    @Test
    fun `retryable failure becomes permanent at max attempts`() = runTest {
        val dao = FakeSyncDao()
        dao.insertMutation(testMutation("customer-1", SyncPriority.HIGH, now, attemptCount = 5, maxAttempts = 6).toEntity())
        val processor = SyncProcessor(dao, StaticGateway(SyncPushResult.RetryableError("still down")))

        val result = processor.processDueMutations(now = now)

        assertEquals(1, result.permanentFailures)
        assertEquals(SyncMutationStatus.FAILED_PERMANENT, dao.rows.single().status)
    }

    @Test
    fun `permanent failure marks permanent`() = runTest {
        val dao = FakeSyncDao()
        dao.insertMutation(testMutation("customer-1", SyncPriority.HIGH, now).toEntity())
        val processor = SyncProcessor(dao, StaticGateway(SyncPushResult.PermanentError("schema invalid")))

        processor.processDueMutations(now = now)

        assertEquals(SyncMutationStatus.FAILED_PERMANENT, dao.rows.single().status)
    }

    @Test
    fun `conflict result marks conflict`() = runTest {
        val dao = FakeSyncDao()
        dao.insertMutation(testMutation("customer-1", SyncPriority.HIGH, now).toEntity())
        val processor = SyncProcessor(dao, StaticGateway(SyncPushResult.Conflict("remote newer")))

        processor.processDueMutations(now = now)

        assertEquals(SyncMutationStatus.CONFLICT, dao.rows.single().status)
    }

    @Test
    fun `dependency group processes first mutation before dependent sibling`() = runTest {
        val dao = FakeSyncDao()
        dao.insertMutation(testMutation("invoice-1", SyncPriority.CRITICAL, now.minusSeconds(2), dependencyKey = "invoice-1").toEntity())
        dao.insertMutation(testMutation("payment-1", SyncPriority.CRITICAL, now.minusSeconds(1), dependencyKey = "invoice-1").toEntity())
        val processor = SyncProcessor(dao, StaticGateway(SyncPushResult.Success()))

        val result = processor.processDueMutations(batchSize = 2, now = now)

        assertEquals(1, result.pushed)
        assertEquals(1, result.skippedForDependency)
    }

    @Test
    fun `cursor update replaces prior cursor`() = runTest {
        val dao = FakeSyncDao()
        val first = SyncCursorEntity("CUSTOMER:branch-1:org-1", SyncEntityType.CUSTOMER, "branch-1", "org-1", now, "c1", now)
        val second = first.copy(lastPulledAt = now.plusMinutes(1), remoteCursor = "c2", updatedAt = now.plusMinutes(1))

        dao.upsertCursor(first)
        dao.upsertCursor(second)

        val cursor = dao.getCursor(SyncEntityType.CUSTOMER, "branch-1", "org-1")
        assertEquals("c2", cursor?.remoteCursor)
        assertNotEquals("c1", cursor?.remoteCursor)
    }

    private fun validPayload(entityId: String, operation: SyncOperation): String {
        return """
            {
              "entityId": "$entityId",
              "entityType": "CUSTOMER",
              "operation": "${if (operation == SyncOperation.DELETE) "DELETE" else "UPSERT"}",
              "schemaVersion": 1,
              "updatedAt": "$now",
              "deletedAt": ${if (operation == SyncOperation.DELETE) "\"$now\"" else "null"},
              "branchId": "branch-1",
              "organizationId": "org-1",
              "entityVersion": 1,
              "data": {
                "firstName": "A",
                "lastName": "Customer"
              }
            }
        """.trimIndent()
    }

    private fun testMutation(
        entityId: String,
        priority: SyncPriority,
        createdAt: LocalDateTime,
        attemptCount: Int = 0,
        maxAttempts: Int = 6,
        dependencyKey: String? = null
    ): SyncMutation {
        return SyncMutation(
            id = UUID.randomUUID(),
            entityType = SyncEntityType.CUSTOMER,
            entityId = entityId,
            operation = SyncOperation.UPDATE,
            priority = priority,
            status = SyncMutationStatus.PENDING,
            payloadJson = validPayload(entityId, SyncOperation.UPDATE),
            idempotencyKey = "org-1:branch-1:device-1:CUSTOMER:$entityId:UPDATE:1",
            dependencyKey = dependencyKey,
            attemptCount = attemptCount,
            maxAttempts = maxAttempts,
            lastAttemptAt = null,
            nextAttemptAt = null,
            lastError = null,
            lastErrorCode = null,
            remoteVersion = null,
            createdAt = createdAt,
            updatedAt = createdAt,
            processedAt = null,
            branchId = "branch-1",
            organizationId = "org-1",
            deviceId = "device-1",
            schemaVersion = 1,
            entityVersion = 1
        )
    }
}

private fun String.jsonObject(): JsonObject {
    return Json.parseToJsonElement(this) as JsonObject
}

private fun JsonObject.stringValue(name: String): String? {
    return (this[name] as? JsonPrimitive)?.contentOrNull
}

private class StaticGateway(private val result: SyncPushResult) : SyncRemoteGateway {
    override suspend fun pushMutation(mutation: SyncMutation): SyncPushResult = result
}

private class FakeSyncDao : SyncDao {
    val rows = mutableListOf<SyncMutationEntity>()
    val conflicts = mutableListOf<SyncConflictEntity>()
    private val cursors = mutableMapOf<String, SyncCursorEntity>()

    override fun insertMutation(mutation: SyncMutationEntity): Long {
        if (rows.any { it.idempotencyKey == mutation.idempotencyKey }) return -1L
        rows += mutation
        return 1L
    }

    override suspend fun getMutation(id: UUID): SyncMutationEntity? = rows.firstOrNull { it.id == id }

    override suspend fun getMutationByIdempotencyKey(idempotencyKey: String): SyncMutationEntity? {
        return rows.firstOrNull { it.idempotencyKey == idempotencyKey }
    }

    override suspend fun pendingDueMutations(now: LocalDateTime, limit: Int): List<SyncMutationEntity> {
        return rows
            .filter {
                it.status in setOf(SyncMutationStatus.PENDING, SyncMutationStatus.FAILED_RETRYABLE) &&
                    (it.nextAttemptAt == null || !it.nextAttemptAt.isAfter(now))
            }
            .sortedWith(compareBy<SyncMutationEntity> { it.priorityRank }.thenBy { it.createdAt })
            .take(limit)
    }

    override suspend fun pendingMutationsByEntity(entityType: SyncEntityType, entityId: String): List<SyncMutationEntity> {
        return rows.filter { it.entityType == entityType && it.entityId == entityId }.sortedBy { it.createdAt }
    }

    override suspend fun failedRetryable(limit: Int): List<SyncMutationEntity> {
        return rows.filter { it.status == SyncMutationStatus.FAILED_RETRYABLE }.sortedBy { it.nextAttemptAt }.take(limit)
    }

    override suspend fun unfinishedDependencyCount(dependencyKey: String): Int {
        return rows.count { it.dependencyKey == dependencyKey && it.status !in setOf(SyncMutationStatus.SUCCEEDED, SyncMutationStatus.SYNCED, SyncMutationStatus.CANCELLED) }
    }

    override suspend fun oldestUnfinishedDependency(dependencyKey: String): SyncMutationEntity? {
        return rows.filter { it.dependencyKey == dependencyKey && it.status !in setOf(SyncMutationStatus.SUCCEEDED, SyncMutationStatus.SYNCED, SyncMutationStatus.CANCELLED) }.minByOrNull { it.createdAt }
    }

    override suspend fun markInProgress(id: UUID, now: LocalDateTime): Int {
        return update(id) {
            if (it.status !in setOf(SyncMutationStatus.PENDING, SyncMutationStatus.FAILED_RETRYABLE)) {
                it
            } else {
                it.copy(status = SyncMutationStatus.PROCESSING, attemptCount = it.attemptCount + 1, lastAttemptAt = now, updatedAt = now, lastError = null, lastErrorCode = null)
            }
        }
    }

    override suspend fun markSucceeded(id: UUID, now: LocalDateTime, remoteVersion: Long?): Int {
        return update(id) { it.copy(status = SyncMutationStatus.SUCCEEDED, processedAt = now, updatedAt = now, lastError = null, lastErrorCode = null, remoteVersion = remoteVersion) }
    }

    override suspend fun markFailedRetryable(id: UUID, now: LocalDateTime, nextAttemptAt: LocalDateTime, error: String, errorCode: String?): Int {
        return update(id) { it.copy(status = SyncMutationStatus.FAILED_RETRYABLE, nextAttemptAt = nextAttemptAt, updatedAt = now, lastError = error, lastErrorCode = errorCode) }
    }

    override suspend fun markFailedPermanent(id: UUID, now: LocalDateTime, error: String, errorCode: String?): Int {
        return update(id) { it.copy(status = SyncMutationStatus.FAILED_PERMANENT, updatedAt = now, lastError = error, lastErrorCode = errorCode) }
    }

    override suspend fun markConflict(id: UUID, now: LocalDateTime, error: String, errorCode: String?, remoteVersion: Long?): Int {
        return update(id) { it.copy(status = SyncMutationStatus.CONFLICT, updatedAt = now, lastError = error, lastErrorCode = errorCode, remoteVersion = remoteVersion) }
    }

    override suspend fun cancelMutation(id: UUID, now: LocalDateTime, reason: String?): Int {
        return update(id) { if (it.status in setOf(SyncMutationStatus.SUCCEEDED, SyncMutationStatus.SYNCED)) it else it.copy(status = SyncMutationStatus.CANCELLED, updatedAt = now, lastError = reason) }
    }

    override suspend fun updateNextAttemptAt(id: UUID, now: LocalDateTime, nextAttemptAt: LocalDateTime): Int {
        return update(id) { it.copy(nextAttemptAt = nextAttemptAt, updatedAt = now) }
    }

    override suspend fun deleteSafeProcessedOlderThan(olderThan: LocalDateTime): Int {
        val before = rows.size
        rows.removeAll { it.status in setOf(SyncMutationStatus.SUCCEEDED, SyncMutationStatus.SYNCED, SyncMutationStatus.CANCELLED) && it.updatedAt.isBefore(olderThan) }
        return before - rows.size
    }

    override suspend fun activeMutationCount(): Int {
        return rows.count { it.status in setOf(SyncMutationStatus.PENDING, SyncMutationStatus.FAILED_RETRYABLE, SyncMutationStatus.PROCESSING, SyncMutationStatus.IN_PROGRESS) }
    }

    override suspend fun conflictCount(): Int {
        return rows.count { it.status == SyncMutationStatus.CONFLICT }
    }

    override suspend fun lastSuccessfulSyncAt(): LocalDateTime? {
        return rows.filter { it.status in setOf(SyncMutationStatus.SUCCEEDED, SyncMutationStatus.SYNCED) }.mapNotNull { it.processedAt }.maxOrNull()
    }

    override fun upsertConflict(conflict: SyncConflictEntity) {
        conflicts.removeAll { it.id == conflict.id }
        conflicts += conflict
    }

    override fun observeUnresolvedConflicts(): Flow<List<SyncConflictEntity>> {
        return flowOf(conflicts.filter { it.status == SyncConflictStatus.UNRESOLVED })
    }

    override suspend fun unresolvedConflictCount(): Int {
        return conflicts.count { it.status == SyncConflictStatus.UNRESOLVED }
    }

    override suspend fun resolveConflict(id: UUID, status: SyncConflictStatus, resolution: ConflictResolution, resolvedAt: LocalDateTime): Int {
        val index = conflicts.indexOfFirst { it.id == id && it.status == SyncConflictStatus.UNRESOLVED }
        if (index == -1) return 0
        conflicts[index] = conflicts[index].copy(status = status, resolution = resolution, resolvedAt = resolvedAt)
        return 1
    }

    override fun upsertCursor(cursor: SyncCursorEntity) {
        cursors["${cursor.entityType}:${cursor.branchId}:${cursor.organizationId}"] = cursor
    }

    override suspend fun getCursor(entityType: SyncEntityType, branchId: String, organizationId: String): SyncCursorEntity? {
        return cursors["$entityType:$branchId:$organizationId"]
    }

    private fun update(id: UUID, block: (SyncMutationEntity) -> SyncMutationEntity): Int {
        val index = rows.indexOfFirst { it.id == id }
        if (index == -1) return 0
        rows[index] = block(rows[index])
        return 1
    }
}
