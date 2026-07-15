# Sync Worker Contract

WorkManager is not currently declared in the SalonOS Android dependencies, so Phase 14 does not add a concrete Android worker.

The future worker must:

1. Require network connectivity.
2. Run one bounded `SyncProcessor.processDueMutations()` batch at a time.
3. Avoid parallel duplicate processors with a unique work name such as `salonos-sync-outbox`.
4. Be manually triggerable after important local writes.
5. Expose pending, retrying, failed, conflict, and last-success state for UI/status surfaces.
6. Never delete outbox rows immediately after a successful push.
7. Push local outbox mutations before pull sync starts.

Current callable foundation:

```kotlin
SyncProcessor(syncDao, syncRemoteGateway).processDueMutations(batchSize = 25)
```

`SyncRemoteGateway` is intentionally an interface until Supabase DTOs and credentials are production-safe.
