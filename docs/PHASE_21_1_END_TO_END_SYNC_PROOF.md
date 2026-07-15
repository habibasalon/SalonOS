# Phase 21.1 - End-to-End Sync Proof

## 1. Executive summary

Phase 21.1 converted the local sync foundation closer to a first-wave end-to-end implementation, but it did not complete remote proof because no dedicated non-production Supabase project credentials were available and the Supabase CLI is not installed on this machine.

Implemented locally:

- Canonical nested sync payload envelope for currently sync-enabled producers.
- First-wave Supabase upload writes for customers, catalog categories, catalog items, and stock movements before mutation receipt acknowledgement.
- Android cloud auth token restoration from the persisted Supabase Auth session.
- WorkManager push plus bounded first-wave pull.
- Remote-to-local Room apply for customers, catalog categories, and catalog items.
- Local conflict table/repository/UI for unresolved customer/catalog conflicts.
- Sync Status, Cloud Account, and Conflict List screens.
- Web protected live reads for customers, catalog, branches, and device sync status.
- Additional RLS check script for the first-wave test plan.

Not proven:

- Remote migration application.
- Two-owner RLS isolation.
- Android upload/download against a real test Supabase project.
- Web display of an uploaded test customer.
- Idempotent retry against remote mutation receipt rows.

Recommendation: **NO-GO** for Phase 21.2 until a dedicated test Supabase project is available and the remote scenarios are executed.

## 2. Test project setup

Expected local-only configuration remains:

Android `local.properties`:

```properties
SUPABASE_URL=<test project URL>
SUPABASE_ANON_KEY=<test anon key>
```

Web `.env.local`:

```env
NEXT_PUBLIC_SUPABASE_URL=<test project URL>
NEXT_PUBLIC_SUPABASE_ANON_KEY=<test anon key>
```

No real credentials were added or committed.

## 3. Migration application evidence

Not applied. `supabase --version` returned command not found, and no test project URL/key was available.

Migration file prepared:

- `supabase/migrations/202607150001_phase21_production_sync.sql`

## 4. RLS verification evidence

Not executed against a remote database.

Prepared verification files:

- `supabase/tests/phase21_rls_verification.sql`
- `supabase/tests/phase21_1_first_wave_rls_checks.sql`

## 5. Test organizations/users

Not created. Required remote setup remains:

- Organization A, Owner A, Branch A.
- Organization B, Owner B, Branch B.

## 6. Canonical envelope

Currently sync-enabled payload producers now emit:

- envelope fields: `entityType`, `entityId`, `operation`, `schemaVersion`, `entityVersion`, `organizationId`, `branchId`, `updatedAt`, `deletedAt`
- nested non-empty `data` for UPSERT
- tombstone data for DELETE

CREATE and UPDATE local mutations normalize to remote UPSERT. PIN credential field names are rejected recursively.

## 7. Android cloud auth

Added `CloudAuthRepository` and `SupabaseAuthDataSource`. The worker restores a Supabase Auth session from the existing Android session storage and uses the restored access token. Missing or invalid sessions return AUTH_REQUIRED behavior through the remote gateway.

The local staff PIN remains separate.

## 8. Worker implementation

`SalonSyncWorker` now:

1. restores cloud auth,
2. processes due outbox mutations,
3. uploads first-wave rows before writing mutation receipts,
4. marks success/retry/permanent/conflict,
5. performs bounded first-wave pull into Room,
6. uses unique WorkManager names for one-time and periodic sync.

## 9. Upload flow

The Supabase HTTP gateway maps canonical payloads to first-wave remote rows:

- customers
- catalog categories
- catalog items
- stock movements

It then inserts a mutation receipt using the stable idempotency key.

## 10. Download flow

`RemoteToLocalSyncRepository` fetches remote rows for:

- customers
- catalog categories
- catalog items

It rejects cross-tenant rows, checks pending local mutations, applies safe rows inside Room transactions, preserves soft-delete timestamps, and advances cursors after successful page handling.

## 11. Idempotency proof

Local idempotency tests pass. Remote duplicate receipt proof was not executed because the test Supabase project is unavailable.

## 12. Conflict proof

Local conflict storage exists. Pending local edits create unresolved conflict records during pull. Keep Local and Keep Remote actions are available in the simple conflict list UI.

Remote conflict scenario was not executed.

## 13. Android sync UI

Added:

- Sync Status screen
- Cloud Account screen
- Sync Conflict List screen
- Home navigation entry

The UI shows state, pending count, conflict count, last successful sync, safe messages, and Sync Now.

## 14. Web live-data proof

Customers, catalog, branches, and sync/device status pages use server-side protected reads with organization membership checks.

Remote Owner A/Owner B proof was not executed.

## 15. Tests

Updated local tests for:

- canonical nested data envelope
- missing data rejection
- DELETE tombstone acceptance
- recursive PIN field rejection
- stable idempotency key
- retry state handling
- conflict state handling
- cursor replacement

## 16. Commands executed

- `cd android && ./gradlew --no-daemon testDebugUnitTest`
- `cd android && ./gradlew --no-daemon clean assembleDebug`
- `cd android && ./gradlew --no-daemon lintDebug`
- `cd web && npm run build`
- `cd web && npm run lint`
- requested security scans
- `supabase --version`

## 17. Build/test/lint results

- Android unit tests: passed.
- Android clean debug build: passed.
- Android lint: passed.
- Web production build: passed.
- Web lint: passed.
- Supabase CLI: not installed.

## 18. Security scan

- No sync package matches for PIN credential classes/fields.
- No Android main source matches for floating money/rate primitive names.
- No destructive Room migration call found.
- Secret-pattern scan initially matched documentation text only; docs were adjusted so app code does not contain those secret markers.

## 19. Remaining blockers

- Install/use Supabase CLI or another trusted migration path.
- Apply migration to a dedicated test project.
- Create two test organizations/users/branches.
- Execute RLS checks.
- Run Android upload/download/idempotency/conflict scenarios.
- Verify web tenant isolation with Owner A and Owner B.
- Replace local development organization/branch context with cloud-selected tenant context.

## 20. Recommendation

**NO-GO**.

Do not proceed to Phase 21.2 until the remote Supabase proof is executed and recorded.
