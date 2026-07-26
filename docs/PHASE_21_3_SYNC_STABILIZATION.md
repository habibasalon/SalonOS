# Phase 21.3 - Sync Stabilization and Production Hardening

## 1. Scope

Phase 21.3 stabilizes the offline-first sync system before production rollout. It does not start Phase 22 production deployment.

Room remains the Android source of truth. Supabase remains the protected cloud sync layer. Only fake data in the linked non-production Supabase project may be used for proof.

## 2. Entry audit

Status legend:

- `IMPLEMENTED`: code or schema exists.
- `UNIT TESTED`: local automated coverage exists.
- `REMOTELY VERIFIED`: verified against the linked non-production Supabase project.
- `DEVICE PROVEN`: proven on Redmi 13C or another Android environment.
- `BLOCKED`: cannot be proven yet because a prerequisite is missing.
- `NOT IMPLEMENTED`: required capability is absent.

### Phase 21.1 matrix

| Area | Status | Evidence / blocker |
| --- | --- | --- |
| Customer upload | DEVICE PROVEN | Redmi proved offline customer save, pending mutation, exactly-one remote customer, and one receipt. |
| Customer idempotency | DEVICE PROVEN | Retry kept customer and receipt counts at one. |
| Customer pull | DEVICE PROVEN | Remote edit pulled into Room/UI after cursor fix. |
| Customer conflict detection | DEVICE PROVEN | Local and trusted remote edit produced one unresolved conflict. |
| Keep Local eventual upload | DEVICE PROVEN | Local value uploaded, one remote row, one replacement receipt. |
| Keep Local one-tap cleanup | BLOCKED | New APK installed, but fresh one-tap retest has not been executed. |
| Keep Remote | IMPLEMENTED | Conflict UI action exists; device proof not recorded. |
| Catalog upload/download | IMPLEMENTED | Code path exists; offline service upload/download proof is not recorded. |
| Sign-out AUTH_REQUIRED | IMPLEMENTED | Sign-out clears cloud tenant; pending-mutation proof not recorded. |
| Session restoration | DEVICE PROVEN | Owner A session restored after force-stop/relaunch. |
| Owner A/Owner B RLS isolation | REMOTELY VERIFIED | Email-derived RLS proof passed. |
| Web Owner A visibility | BLOCKED | `web/.env.local` missing locally during this pass. |
| Web Owner B non-visibility | BLOCKED | Requires web env restoration and browser proof. |
| Hard-coded tenant defaults | UNIT TESTED | Production object creation no longer references Phase 21.1 static org/branch IDs; compile passed. |

### Phase 21.2 matrix

| Area | Status | Evidence / blocker |
| --- | --- | --- |
| Appointment aggregate push | IMPLEMENTED | Local outbox and RPC route exist; remote/device proof pending. |
| Appointment aggregate pull | IMPLEMENTED | Header, services, and timeline pull/apply code exists; device proof pending. |
| Invoice aggregate push | IMPLEMENTED | Local outbox and RPC route exist; remote/device proof pending. |
| Invoice aggregate pull | IMPLEMENTED | Header and child/history pull/apply code exists; device proof pending. |
| Payment aggregate push | IMPLEMENTED | Local payment aggregate outbox and RPC route exist; remote/device proof pending. |
| Payment aggregate pull | IMPLEMENTED | Append-only pull/apply code exists; device proof pending. |
| RPC atomicity | REMOTELY VERIFIED | `supabase/tests/phase21_3_rpc_hardening_proof.sql` passed appointment atomicity/retry, invoice atomicity/retry/forced rollback, and payment atomicity. |
| Payment idempotency | REMOTELY VERIFIED | Same proof passed identical payment replay and distinct `PAYMENT_IDEMPOTENCY_MISMATCH` rejection without duplicate balance effects. |
| Overpayment rejection | REMOTELY VERIFIED | Same proof passed `PAYMENT_EXCEEDS_OUTSTANDING` rejection without inserting payment or changing balance. |
| Financial conflict/manual review | REMOTELY VERIFIED | Same proof passed finalized invoice conflict rejection; device manual-review UX proof pending. |
| Redmi appointment/invoice/payment proof | BLOCKED | Full Phase 21.2 device acceptance not executed. |
| Web financial visibility | IMPLEMENTED | Read-only protected pages exist; live proof blocked by missing `web/.env.local`. |

## 3. Phase 21.3 work completed in this pass

- Added stale `PROCESSING`/`IN_PROGRESS` recovery before outbox processing.
- Added unit coverage proving stale processing recovery retries with the same mutation row.
- Hardened pull pagination to store an opaque `(updated_at, id, version)` cursor token in `sync_cursors.remoteCursor`, request Supabase pages with an `updated_at` plus `id` tie-breaker, and avoid cursor advancement when a page has a rejected row.
- Added and remotely applied additive RPC repair migrations:
  - `202607160004_phase21_3_rpc_idempotency_column_qualification.sql`
  - `202607160005_phase21_3_payment_rpc_version_qualification.sql`
  - `202607160006_phase21_3_payment_idempotency_mismatch_error.sql`
- Added `supabase/tests/phase21_3_rpc_hardening_proof.sql` for remote RPC atomicity, retry, rollback, idempotency mismatch, overpayment, cross-tenant, and anonymous denial proof.
- Installed the updated debug APK on Redmi 13C.
- Created the stabilization documentation set:
  - `docs/SYNC_STATE_MACHINE.md`
  - `docs/SYNC_FAILURE_RECOVERY.md`
  - `docs/BACKUP_AND_RESTORE.md`
  - `docs/INCIDENT_RUNBOOKS.md`
  - `docs/RELEASE_READINESS_CHECKLIST.md`

## 4. Production-readiness blocker register

Critical blockers:

- Fresh one-tap Keep Local cleanup retest is not device-proven.
- Catalog service upload/download is not device-proven.
- Sign-out AUTH_REQUIRED and sign-in resume with pending work are not device-proven.
- Web Owner A/Owner B visibility is blocked by missing local web Supabase env.
- Phase 21.2 appointment/invoice/payment device proof is not complete.
- Multi-device concurrency is not complete.
- Pull pagination is implemented and compile/unit-test validated, but identical-timestamp pagination, tombstone handling, failed-apply cursor hold, and restart-safe persistence still need dedicated automated and device proof.
- Release build proof is not complete.
- Backup/restore and migration rehearsal are documented but not rehearsed.
- Scale/performance testing is not complete.

## 5. Validation results

Passed in this pass:

- Android focused sync unit test: `:app:testDebugUnitTest --tests com.habiba.salonos.sync.SyncEngineTest`.
- Android unit tests/debug build/debug lint: `testDebugUnitTest assembleDebug lintDebug`, passed after the cursor and RPC-proof updates.
- Web lint: `npm run lint`, passed.
- Web production build: `npm run build`, passed.
- Supabase migration list: remote contains `202607150001`, `202607160001`, `202607160002`, `202607160003`, `202607160004`, `202607160005`, and `202607160006`.
- Supabase Phase 21.2 financial metadata proof: 12 expected tables, 12 RLS-enabled tables, 3 RPCs, 0 unsafe numeric/float financial columns.
- Supabase Phase 21.3 RPC hardening proof: 12/12 checks passed:
  - anonymous RPC denied;
  - appointment atomicity;
  - appointment retry deduplication;
  - finalized invoice conflict rejection;
  - invoice atomicity;
  - invoice forced-failure rollback;
  - invoice retry deduplication;
  - Owner B cross-tenant RPC denial;
  - payment atomicity;
  - payment idempotency mismatch rejection;
  - payment identical replay;
  - payment overpayment rejection.
- Debug APK install on Redmi 13C.
- Secret scan: app code did not expose privileged keys or database secrets; matches were placeholder documentation examples.
- PIN-field scan: no sync package PIN credential fields.
- Floating money/rate scan: no Android floating money/rate fields; SQL `double precision` matches are timestamp conversions only.
- Destructive migration scan: no destructive Room migration or destructive Supabase table operation match.
- Targeted Phase 21.3 scans after the new migrations: no PIN fields in sync/payload builder paths, no `Double`/`Float` in sync/customer/catalog/appointment/invoice/payment source paths, no service-role/database-token matches in Android/web/new migration paths, and no destructive migration matches in Room or Phase 21 migrations.

Not run / still pending:

- Android release build and release install proof.
- Android integration and migration tests.
- Clean-database Supabase migration rehearsal.
- Device-backed appointment/invoice/payment RPC acceptance despite remote RPC proof passing.
- Pull pagination tests.
- Crash/process-death device tests beyond the stale-processing unit test.
- Scale/performance tests.
- Multi-device acceptance.
- Backup/restore rehearsal.

## 6. Recommendation

NO-GO
