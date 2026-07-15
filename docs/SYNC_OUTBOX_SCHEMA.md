# SalonOS Sync Outbox Schema

Phase 14 adds a durable Room-backed outbox. It replaces the unsafe in-memory/empty-payload sync path for customers and gives future Supabase sync a local-first queue to drain.

## Tables

### `sync_mutations`

Each row is one durable local mutation.

Important fields:

- `id`: local UUID primary key.
- `entityType`: canonical entity enum such as `CUSTOMER`, `INVOICE`, `PAYMENT`.
- `entityId`: local entity id as text so both UUID and string ids are supported.
- `operation`: `CREATE`, `UPDATE`, `DELETE`, `UPSERT`, `VOID`, `REFUND`, or `APPLY_CREDIT`.
- `priority`: business priority.
- `priorityRank`: numeric sort key; lower means earlier processing.
- `status`: `PENDING`, `IN_PROGRESS`, `FAILED_RETRYABLE`, `FAILED_PERMANENT`, `SYNCED`, `CANCELLED`, or `CONFLICT`.
- `payloadJson`: non-empty JSON payload with the remote write envelope.
- `idempotencyKey`: deterministic unique key.
- `dependencyKey`: optional ordering key for dependent mutations.
- `attemptCount`, `maxAttempts`, `lastAttemptAt`, `nextAttemptAt`, `lastError`: retry state.
- `processedAt`: set after success; rows are not deleted immediately.
- `branchId`, `organizationId`, `deviceId`: sync scope and origin metadata.
- `schemaVersion`, `entityVersion`: payload/schema evolution metadata.

Indexes:

- `status`
- `priorityRank, createdAt`
- `entityType, entityId`
- unique `idempotencyKey`
- `dependencyKey`
- `nextAttemptAt`
- `branchId`
- `organizationId`
- `createdAt`

### `sync_cursors`

Pull-sync cursor foundation.

Important fields:

- `id`
- `entityType`
- `branchId`
- `organizationId`
- `lastPulledAt`
- `remoteCursor`
- `updatedAt`

Unique scope:

- `entityType, branchId, organizationId`

## Safety rules

- Unsynced rows must not be hard-deleted.
- Successful rows become `SYNCED` but remain available for audit/cleanup later.
- Duplicate local enqueue attempts are prevented by the unique idempotency key.
- Empty payloads are rejected by `SyncPayloadSerializer`.
