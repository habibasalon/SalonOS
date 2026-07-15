# Phase 14 — Offline Sync Engine

## Executive summary

Phase 14 now has a durable local sync/outbox foundation instead of the prior in-memory scaffold. Customer create/update/soft-delete writes are integrated with a Room transaction that writes the customer mutation and the `sync_mutations` outbox row together.

This phase does not implement live Supabase sync. That is intentionally deferred until DTO/model parity, credentials, and conflict rules are production-safe.

Final recommendation: **CONDITIONAL GO**.

## Files created

- `android/app/src/main/java/com/habiba/salonos/sync/domain/SyncModels.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/domain/IdempotencyKeyFactory.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/domain/SyncRetryPolicy.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/data/SyncMutationEntity.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/data/SyncCursorEntity.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/data/SyncDao.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/repository/SyncRepository.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/repository/RoomSyncRepository.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/repository/SyncContextProvider.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/serializer/SyncPayloadSerializer.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/worker/SyncRemoteGateway.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/worker/SyncProcessor.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/worker/SyncWorkerContract.md`
- `android/app/src/main/java/com/habiba/salonos/sync/conflict/SyncConflict.kt`
- `android/app/src/test/java/com/habiba/salonos/sync/SyncEngineTest.kt`
- `android/app/schemas/com.habiba.salonos.shared.database.SalonDatabase/4.json`
- `docs/SYNC_OUTBOX_SCHEMA.md`
- `docs/PULL_SYNC_PLAN.md`
- `docs/SYNC_CONFLICT_STRATEGY.md`
- `docs/PHASE_14_SYNC_ENGINE.md`

## Files modified

- `android/app/src/main/java/com/habiba/salonos/shared/database/SalonDatabase.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/database/Converters.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/di/AppContainer.kt`
- `android/app/src/main/java/com/habiba/salonos/customers/data/local/CustomerDao.kt`
- `android/app/src/main/java/com/habiba/salonos/customers/data/repository/CustomerRepositoryImpl.kt`
- `android/app/src/main/java/com/habiba/salonos/invoices/data/local/repository/OfflineFirstInvoiceRepository.kt`

## Sync architecture

Local-first write path:

```text
UI
↓
Repository
↓
Room transaction
↓
Business table write
↓
sync_mutations outbox insert
↓
future worker / SyncProcessor
↓
future Supabase gateway
```

`SyncProcessor` is gateway-agnostic. It loads due mutations, claims them as `IN_PROGRESS`, calls `SyncRemoteGateway`, and then marks rows as `SYNCED`, `FAILED_RETRYABLE`, `FAILED_PERMANENT`, or `CONFLICT`.

## Outbox schema

See `docs/SYNC_OUTBOX_SCHEMA.md`.

Database version moved from 3 to 4 with a non-destructive migration that creates:

- `sync_mutations`
- `sync_cursors`

## Sync status lifecycle

Primary flow:

```text
PENDING
→ IN_PROGRESS
→ SYNCED
```

Retry flow:

```text
PENDING / FAILED_RETRYABLE
→ IN_PROGRESS
→ FAILED_RETRYABLE
→ PENDING when due by nextAttemptAt
```

Terminal/problem states:

- `FAILED_PERMANENT`
- `CONFLICT`
- `CANCELLED`

## Retry policy

`SyncRetryPolicy` starts with a short retry delay and uses exponential backoff. Max attempts default to 6. Retryable failures become permanent once max attempts are reached.

Current result handling:

- `Success` → `SYNCED`
- `RetryableError` → `FAILED_RETRYABLE` or `FAILED_PERMANENT` at max attempts
- `PermanentError` → `FAILED_PERMANENT`
- `Conflict` → `CONFLICT`

## Idempotency strategy

Keys are deterministic:

```text
organizationId:branchId:deviceId:entityType:entityId:operation:entityVersion
```

Current development placeholder:

- `organizationId = local-dev-organization`
- `entityVersion = 1`
- `deviceId = local-android-device`

This is acceptable for local Phase 14 foundation only. Production sync requires real organization scope and entity versions on synced models.

## Conflict strategy

See `docs/SYNC_CONFLICT_STRATEGY.md`.

## Pull sync foundation

See `docs/PULL_SYNC_PLAN.md`.

## Modules integrated

### Customers — ready for Phase 14 outbox

Integrated operations:

- Create
- Update
- Soft delete / tombstone

Customer writes now:

1. Convert the domain customer to a Room entity.
2. Write the customer table.
3. Serialize a non-empty JSON payload or tombstone.
4. Insert a durable outbox mutation in the same Room transaction.

## Modules blocked or deferred

### Appointments — blocked

Reason: the appointment repository writes aggregate detail tables, but it lacks production organization/entity version metadata and has not been audited for a stable remote payload contract.

Missing requirement: module-specific serializer and atomic outbox integration after DTO/model parity is confirmed.

### Invoices — blocked

Reason: prior code enqueued empty `{}` payloads into the in-memory sync queue. Phase 14 removed that fake enqueue path. Invoice aggregate serialization is not yet safe because invoice item/discount/tax/history payload contracts need a DTO parity audit.

Missing requirement: append-safe invoice payload schema and atomic DAO/repository transaction that includes outbox insert.

### Payments/refunds/customer credit — blocked

Reason: payment posting is financially sensitive. The posting engine exists, but repository outbox integration must include payment, splits, history, transaction ledger, refunds, and customer-credit ledger entries atomically.

Missing requirement: append-only financial sync contract, ledger payloads, and manual-review conflict strategy before remote push.

### Receipts/print jobs — deferred

Reason: printer/Bluetooth behavior is explicitly out of scope. Print runtime state must not become business truth.

Missing requirement: separate durable receipt metadata model before any receipt/print-job sync.

## Supabase readiness gaps

Live Supabase sync is deferred.

Gaps:

- BuildConfig may still use placeholder Supabase values.
- DTOs have not been proven to match local models.
- No production conflict strategy for critical financial entities.
- Customer model lacks real organization id and entity version.
- No WorkManager dependency is present, so no concrete Android worker was added.

## Tests added

`SyncEngineTest` covers:

- Sync mutation creation via `RoomSyncRepository`
- Idempotency key generation
- Duplicate idempotency prevention
- Pending mutation ordering by priority and creation time
- Retry backoff
- Max attempt permanent failure
- Retryable failure
- Permanent failure
- Conflict result
- Successful push marks synced
- Failed push does not delete mutation
- Empty payload rejection
- Dependency ordering behavior
- Cursor update behavior

Customer repository behavior is integrated in production code. A full Room-backed repository test still needs Android/in-memory Room test setup; this is technical debt before Phase 15 hardening.

## Commands executed

Baseline:

```bash
git switch -c phase-14-offline-sync-engine
git status --short
git rev-parse --short HEAD
```

Verification attempted:

```bash
./gradlew --stop
./gradlew testDebugUnitTest
./gradlew :app:kspDebugKotlin --stacktrace
./gradlew :app:compileDebugKotlin --console=plain --no-daemon
./gradlew testDebugUnitTest --no-daemon -Dkotlin.compiler.execution.strategy=in-process --console=plain
rg -n "payloadJson = \"\\{\\}\"|payloadJson.*emptyMap|empty payload" app/src/main/java/com/habiba/salonos
rg -n "SyncMutation|SyncDao|SyncProcessor|SyncRemoteGateway|idempotency" app/src/main/java/com/habiba/salonos
git status --short
```

Required but not completed due compile hang:

```bash
./gradlew clean assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug
```

## Build/test results

- Initial `./gradlew testDebugUnitTest` failed in KSP with `unexpected jvm signature V`.
- Cause was the new Room `@Insert` DAO method style. It was changed to match existing non-suspending project DAO inserts.
- KSP then progressed and generated Room schema v4.
- Subsequent Gradle runs reached `compileDebugKotlin` and hung silently for several minutes. Both daemon and in-process Kotlin compilation attempts were manually interrupted.
- `./gradlew --stop` completed afterward with `No Gradle daemons are running.`
- Therefore app build is **not confirmed**.
- Unit tests are **not confirmed passing**.
- Lint is **not confirmed passing**.

## Remaining technical debt

1. Resolve the `compileDebugKotlin` hang and run the full required verification sequence.
2. Add Room-backed instrumentation or JVM-compatible repository tests for customer create/update/delete transactions.
3. Replace development sync placeholders with real `organizationId`, `deviceId`, and entity version metadata.
4. Add production Supabase DTO parity checks before mapping remote writes.
5. Add conflict persistence and review workflow.
6. Add WorkManager only after dependency approval.
7. Refactor appointments, invoices, payments, refunds, and customer credit into atomic outbox transactions.

## Recommendation before Phase 15

**CONDITIONAL GO**

Proceed to Phase 15 only if Phase 15 is scoped to hardening this foundation and resolving verification. Do not proceed to live Supabase sync until:

- `assembleDebug`, `testDebugUnitTest`, and `lintDebug` complete successfully.
- customer repository transaction tests are added and passing.
- real organization/entity version metadata is available.
- critical financial sync rules are specified.
