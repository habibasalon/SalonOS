# Phase 21 - Production Supabase Sync Integration

## 1. Executive summary

Phase 21 is a conditional foundation, not a production-complete cutover. Phase 21.1 is not recorded as complete, but the Redmi 13C has now device-proven Owner A Cloud Account sign-in, cloud tenant auto-selection, session restoration after force-stop/relaunch, offline customer creation, one pending customer mutation, exactly-one customer upload, exactly-one mutation receipt, idempotent retry without duplicates, remote customer edit pull, customer concurrent edit conflict detection, Keep Local replacement upload, hard-coded tenant-default cleanup, and the pull-cursor correction. Phase 21.1 still needs catalog service upload/download, sign-out AUTH_REQUIRED/resume, Owner B/web visibility proof, and a fresh one-tap Keep Local cleanup re-test on the APK installed after the repeat-conflict fix. Phase 21.2 has added the transactional financial sync foundation for appointments, invoice aggregates, and payment posting against the linked non-production Supabase project, but it is not device-proven.

The Phase 21.2 additive migrations through `202607160006_phase21_3_payment_idempotency_mismatch_error.sql` are applied remotely. Remote verification observed 12 Phase 21.2 tables, 12 RLS-enabled tables, 3 aggregate RPCs, 0 unsafe numeric/float financial columns, and anonymous financial-table reads denied. Phase 21.3 RPC hardening proof passed 12/12 checks for appointment atomicity/retry, invoice atomicity/retry/rollback/finalized conflict, payment atomicity/replay/mismatch/overpayment, Owner B denial, and anonymous denial.

The Android app still keeps Room as the source of truth. Local customer, catalog, staff, and settings writes continue to enqueue outbox mutations where those repositories were already transactionally wired. Cloud sync is an enhancement path through the outbox and does not replace local Room reads or make invoice/payment creation depend on internet access.

Implemented in this phase:

- Supabase first-wave tenancy/schema migration.
- RLS helper functions and tenant policies.
- RLS verification query file.
- Android local Supabase placeholder config.
- Android outbox status metadata for safe retry/error/conflict tracking.
- Supabase remote gateway contract and HTTP implementation using anon credentials plus user access tokens.
- Unique WorkManager sync worker shell.
- Cloud Account sign-in/sign-out controls backed by the existing auth repository.
- Phase 21.1 local test identity aligned to fake Owner A organization/branch for the device proof attempt.
- Web server-side protected-data helper for membership-checked, RLS-filtered reads.
- Live protected rows for web customers and device/sync status pages.
- PIN credential payload rejection test.
- Phase 21.2 appointment, invoice, and payment remote tables plus aggregate RPCs.
- Transactional appointment, invoice, and payment outbox wiring in the Android repositories.
- Canonical appointment, invoice, and payment aggregate sync payload builders.
- Aggregate RPC routing for appointment, invoice, and payment pushes.
- Persisted cloud tenant context loading after Cloud Account sign-in/session restore.
- Sync context provider uses selected cloud organization/branch instead of the Phase 21.1 static test organization.
- Sync Status reports `TENANT_SELECTION_REQUIRED` when no exactly-one organization/branch selection exists.
- Phase 21.1 Keep Local replacement mutations for customer and catalog conflicts.
- Phase 21.2 bounded aggregate pull for appointment, invoice, and payment headers plus child/history rows.
- Phase 21.2 financial idempotency payload guard, finalized invoice overwrite rejection, payment manual-review error mapping, and appointment timeline RPC support.
- Phase 21.3 additive RPC repairs for ambiguous SQL references and distinct payment idempotency mismatch errors.
- Phase 21.3 remote RPC hardening proof for appointment, invoice, payment, cross-tenant, and anonymous behavior.
- Read-only protected web pages for appointments, invoices, and payments.

Not complete yet:

- Phase 21.1 catalog service acceptance proof.
- Redmi 13C sign-out AUTH_REQUIRED and sign-in resume proof.
- Phase 21.1 Owner B/web visibility proof.
- Fresh one-tap Keep Local cleanup re-test after the repeat-conflict fix.
- Phase 21.2 bounded aggregate pull device acceptance proof.
- Phase 21.2 financial manual-review and appointment/invoice/payment device proof.
- Redmi 13C Phase 21.2 appointment/invoice/payment acceptance proof.
- Web appointment/invoice/payment display proof for Phase 21.2 uploaded records.

## 2. Supabase architecture

Android and web clients use the Supabase anonymous key only. Tenant data is protected by Supabase Auth and RLS policies, not by client-side filters alone.

The intended flow remains:

1. Android writes Room inside repository transactions.
2. Repository enqueues a validated outbox mutation.
3. Compose observes Room immediately.
4. WorkManager sends due mutations to Supabase.
5. Supabase acknowledges through idempotent receipt rows.
6. Android marks the local outbox row succeeded, retryable, permanent, or conflict.

## 3. Authentication model

The local staff PIN stays a device/POS login credential. It is not uploaded.

Supabase Auth represents the cloud owner/admin identity. Organization membership rows connect authenticated users to tenant data. The Android worker now restores the persisted Supabase Auth session for local implementation.

Device-backed sign-in proof previously failed against malformed fake Auth users with HTTP 500 before a session was issued; that is historical only. After dashboard recreation, memberships and RLS were repaired for the current dashboard-created test users. Owner A sign-in, tenant auto-selection, and session restoration after force-stop/relaunch are now device-proven on the Redmi 13C. Sign-out AUTH_REQUIRED and sign-in resume behavior remain unproven.

## 4. Organization/branch tenancy

The migration creates:

- `organizations`
- `organization_memberships`
- `branches`
- `device_registrations`

Every first-wave business table includes `organization_id`, branch ownership where applicable, `version`, timestamps, and `deleted_at` where applicable.

## 5. Database tables

First-wave tables exist in `supabase/migrations/202607150001_phase21_production_sync.sql`:

- organizations
- organization_memberships
- branches
- device_registrations
- business_profiles
- business_hours
- receipt_settings
- invoice_settings
- appointment_settings
- tax_settings
- device_settings
- staff_roles
- staff_members
- customers
- catalog_categories
- catalog_items
- stock_movements
- sync_mutation_receipts
- sync_conflicts

Money uses integer minor-unit columns such as `base_price_minor` and `total_spent_minor`. Rates use integer basis points.

## 6. RLS policies

RLS is enabled on every tenant table in the migration. Policies use:

- `current_user_organization_ids()`
- `user_is_org_member(uuid)`
- `branch_belongs_to_current_user_org(uuid, uuid)`

Anonymous users do not receive salon business policies.

## 7. Sync envelope

Android payload validation now requires:

- `entityId`
- `entityType`
- `operation`
- `schemaVersion`
- `updatedAt`
- `branchId`
- `organizationId`
- `entityVersion`

It also rejects forbidden PIN credential fields.

Phase 21.1 normalized first-wave producers to the nested canonical `data` envelope. Phase 21.2 adds canonical appointment, invoice, and payment aggregate envelopes.

## 8. Outbox processing

`SyncProcessor` now records:

- pending/processing/succeeded states
- retryable failures
- permanent failures
- conflicts
- safe error codes/messages
- remote version on acknowledgement/conflict

Older enum aliases remain for migration compatibility.

## 9. Idempotency strategy

The idempotency key remains stable across retries and is based on:

- organization
- branch
- device
- entity type
- entity ID
- operation
- entity version

The Supabase mutation receipt table has a unique `(organization_id, idempotency_key)` constraint.

## 10. Retry strategy

Retry is exponential, bounded, and stored in Room as `nextAttemptAt`. Network failures remain retryable. Authentication failures pause sync through a retryable `AUTH_REQUIRED` classification. RLS and validation failures become permanent.

## 11. Pull-sync strategy

The remote gateway can fetch RLS-protected table rows with `organization_id`, optional `branch_id`, `updated_at`, and limit filters.

Phase 21.1 added first-wave remote-to-local Room apply for customers and catalog rows with tenant validation, pending-local-edit conflict detection, and cursor updates. Customer remote edit pull is now device-proven after correcting cursor advancement to use the max applied remote `updated_at` rather than the device clock. Customer conflict/Keep Local and catalog service pull proof remain incomplete.

Phase 21.2 now fetches appointment, invoice, and payment child/history rows before Room apply, tenant-validates each child row, applies each aggregate inside one Room transaction, uses duplicate-ignore semantics for append-only payment children/history/ledger rows, and advances pull cursors only to successfully applied remote header `updated_at`.

Phase 21.3 hardens pull pagination by storing an opaque `(updated_at, id, version)` token in `sync_cursors.remoteCursor`, requesting Supabase pages with an `updated_at` plus `id` tie-breaker, and holding the cursor when a page has a rejected row. Dedicated identical-timestamp, tombstone, restart, and device-scale proofs are still pending.

## 12. Conflict strategy

The database includes `sync_conflicts`, and the Android processor can mark outbox rows as `CONFLICT`.

Phase 21.1 added minimum local conflict storage and a simple conflict list UI. Keep Local now cancels older unfinished customer/catalog mutations, creates a replacement update mutation with a fresh entity version, then resolves the conflict. This still requires Redmi proof. Phase 21.2 still needs explicit financial conflict categories and manual-review behavior for finalized invoices and posted payments.

## 13. Appointment sync

Implemented but not device proven. `OfflineFirstAppointmentRepository` now writes appointment rows/details and enqueues the appointment aggregate outbox mutation inside the same Room transaction. Appointment aggregate pushes route through the Phase 21.2 Supabase RPC. Bounded pull, appointment conflict UX, and Redmi 13C appointment acceptance proof remain incomplete.

## 14. Invoice sync

Implemented but not device proven. `OfflineFirstInvoiceRepository` now writes invoice header/items/discounts/taxes/history and enqueues the invoice aggregate outbox mutation inside the same Room transaction. Invoice aggregate pushes route through the Phase 21.2 Supabase RPC. Bounded pull, finalized-invoice conflict behavior, and Redmi 13C invoice acceptance proof remain incomplete.

## 15. Payment sync

Implemented but not device proven. `OfflineFirstPaymentRepository` now enqueues the payment aggregate outbox mutation inside the same Room transaction as payment, splits, ledger/history, and invoice balance update. Payment aggregate pushes route through the Phase 21.2 Supabase RPC. Remote RPC proof now verifies payment atomicity, identical replay without duplicate rows or balance effects, distinct idempotency mismatch rejection, and overpayment rejection. Redmi payment acceptance and manual-review UX proof remain pending.

## 16. Android sync status UI

Phase 21.1 added simple Sync Status, Cloud Account, and Conflict List screens with a Sync Now action. Cloud Account now has sign-in/sign-out controls and a debug-only connection diagnostic. The Redmi 13C proof reached the Cloud Account form, proved public Auth endpoint connectivity with HTTP 200, signed in as Owner A, selected the cloud tenant, restored the session after force-stop/relaunch, uploaded a fake offline customer exactly once, retried idempotently, and pulled a remote customer edit into Room/UI.

## 17. Web integration

The web dashboard now has server-side protected data access through `web/lib/supabase/protected-data.ts`. Customers and sync/device status read live RLS-protected rows when Supabase config and owner login are present.

Phase 21.1 added protected live first-wave reads for customers, catalog, branches, and sync/device status. Financial mutation UI remains intentionally absent.

## 18. Environment configuration

Android:

```properties
SUPABASE_URL=
SUPABASE_ANON_KEY=
```

Web:

```env
NEXT_PUBLIC_SUPABASE_URL=
NEXT_PUBLIC_SUPABASE_ANON_KEY=
```

No privileged server key, database login password, or private signing secret is required in Android or browser code.

The ignored Android URL value was corrected during the device run to the linked non-production project URL shape without printing the value. `web/.env.local` was not present at the expected path during this run.

## 19. Tests added

Added/extended Android sync unit coverage for rejecting PIN credential fields in sync payloads.

RLS verification queries live in `supabase/tests/phase21_rls_verification.sql`.

## 20. Commands executed

- `cd android && ./gradlew --stop`
- `cd android && ./gradlew --no-daemon testDebugUnitTest`
- `cd android && ./gradlew --no-daemon clean assembleDebug`
- `cd android && ./gradlew --no-daemon assembleDebug`
- `cd android && ./gradlew --no-daemon lintDebug`
- `cd web && npm run build`
- `cd web && npm run lint`
- `supabase migration list`
- remote schema/RLS metadata query
- remote Owner A/Owner B/anonymous RLS proof
- `adb devices`
- `adb install -r android/app/build/outputs/apk/debug/app-debug.apk`
- Android Cloud Account UI launch/sign-in attempt on Redmi 13C
- Supabase Auth password-grant status-only check for fake Owner A
- fake Owner A/B auth identity repair attempt in the non-production project
- dashboard-created fake Owner A/B membership repair by email
- file-based membership verification
- email-derived Owner A/Owner B/anonymous RLS proof
- `git status --short`
- Secret-pattern scan from the Phase 21 request.
- `rg -n "pinHash|pinSalt|StaffPinCredential" android/app/src/main/java/com/habiba/salonos/sync`
- `rg -n "\b(Double|Float)\b" android/app/src/main/java/com/habiba/salonos`
- `rg -n "fallbackToDestructiveMigration" android/app/src/main/java/com/habiba/salonos`

Build/test/lint results are recorded below.

## 21. Build/test/lint results

- Android `testDebugUnitTest`: passed.
- Android `clean assembleDebug`: passed.
- Android final `assembleDebug`: passed.
- Android `lintDebug`: passed.
- Web `npm run build`: passed.
- Web `npm run lint`: passed with no warnings or errors.
- Secret scan: no application privileged-key or database-login-secret matches.
- Sync PIN scan: no matches under `android/app/src/main/java/com/habiba/salonos/sync`.
- Android floating type scan: no `Double` or `Float` matches under main Android source.
- Destructive migration scan: no `fallbackToDestructiveMigration` matches.
- Supabase migration list: passed; migrations `202607150001`, `202607160001`, `202607160002`, `202607160003`, `202607160004`, `202607160005`, and `202607160006` are present remotely.
- Remote schema/RLS metadata: passed; 19 expected tables present, 19 RLS-enabled, 3 helper functions, 21 policies, 18 triggers, 19 primary keys, 37 foreign keys, 12 unique constraints, 0 unsafe floating-point money/rate columns.
- Remote Owner A/Owner B/anonymous RLS proof: passed; cross-tenant reads/writes denied and anonymous customer/catalog reads denied.
- Dashboard-created Owner A/Owner B membership repair: passed; each owner has exactly one active membership in the correct organization.
- Email-derived Owner A/Owner B/anonymous RLS proof: passed.
- ADB device check: passed; Redmi 13C visible.
- Android current debug APK install: passed.
- Android Cloud Account launch: passed.
- Android debug Cloud Connection test: passed with HTTP 200 and no auth error code.
- Android Owner A sign-in and tenant auto-selection: passed; device reported `Cloud tenant selected`.
- Android session restoration after force-stop/relaunch: passed.
- Phase 21.1 offline customer creation: passed; fake customer saved to Room.
- Phase 21.1 pending outbox: passed; exactly one pending customer mutation while offline.
- Phase 21.1 customer upload: passed; exactly one remote customer and one mutation receipt.
- Phase 21.1 idempotent retry: passed; no duplicate customer or receipt.
- Phase 21.1 remote edit pull: passed after cursor fix; Room/UI showed `phase21 RemoteEdit`.
- Phase 21.1 concurrent customer conflict: passed; local and trusted remote edits produced one unresolved conflict and held the pending local update.
- Phase 21.1 Keep Local replacement upload: passed after cleanup; the final replacement mutation succeeded, remote customer count remained `1`, remote last name matched the local value, and the replacement mutation receipt count was `1`.
- Phase 21.1 Keep Local repeat-conflict cleanup: implemented and unit-tested; the follow-up APK is installed on Redmi 13C. A pre-fix run required three Keep Local attempts, so the one-tap cleanup path still needs a fresh device re-test.
- Phase 21.1 hard-coded tenant-default cleanup: passed compile validation; production object creation paths now use selected cloud tenant context instead of Phase 21.1 static organization/branch IDs.
- Pull cursor bug fix: passed; cursor now advances to applied remote `updated_at`.
- Phase 21.2 remote schema/RLS verification: passed; 12 expected tables, 12 RLS-enabled tables, 3 aggregate RPCs, 0 unsafe numeric/float financial columns.
- Phase 21.2 anonymous financial read denial: passed.
- Phase 21.2 tenant context compile/build validation: passed.
- Phase 21.2 Android unit tests: passed.
- Phase 21.2 Android clean debug build: passed.
- Phase 21.2 Android lint: passed.
- Phase 21.2 web build and lint: passed.
- Phase 21.2 read-only financial web pages: implemented for appointments, invoices, and payment summaries; live browser proof is blocked because `web/.env.local` is missing locally.
- Phase 21.2/21.3 RPC hardening migrations: `202607160002`, `202607160003`, `202607160004`, `202607160005`, and `202607160006` applied remotely.
- Phase 21.3 RPC hardening proof: 12/12 checks passed for appointment atomicity/retry, invoice atomicity/retry/rollback/finalized conflict, payment atomicity/replay/mismatch/overpayment, Owner B denial, and anonymous denial.
- Post-cleanup Android `compileDebugKotlin`: passed.
- Post-cleanup Android `testDebugUnitTest`: passed.
- Post-cleanup Android `assembleDebug`: passed.
- Post-cleanup Android `lintDebug`: passed.
- Post-cleanup web `npm run lint`: passed.
- Post-cleanup web `npm run build`: passed.
- Post-cleanup debug APK install and launch on Redmi 13C: passed.
- Phase 21.3 Android `testDebugUnitTest assembleDebug lintDebug`: passed.
- Phase 21.3 web `npm run lint` and `npm run build`: passed.
- Phase 21.3 targeted security scans: no PIN fields in sync/payload builders, no `Double`/`Float` in financial/sync/customer/catalog source paths, no service-role/database-token matches in Android/web/new migration paths, and no destructive Room/Supabase migration matches.

## 22. Security review

- No privileged server key was added.
- No database login password was added.
- Android `local.properties` remains ignored.
- `android/local.properties.example` contains placeholders only.
- Web env example contains public anon placeholders only.
- PIN credential payload fields are rejected before enqueue.
- RLS is the final tenant boundary in the Supabase migration.
- Broad credential scan matched only placeholder documentation examples/config variable names, not committed credential values.
- Money/rate scan found no Android floating money/rate fields and no Phase 21.2 floating money/rate columns; SQL `double precision` is used only for epoch-millisecond timestamp conversion in the payment RPC.

## 23. Remaining blockers

- Phase 21.3 blocker matrix is now tracked in `docs/PHASE_21_3_SYNC_STABILIZATION.md`.
- Prove Phase 21.2 bounded pull application for appointment, invoice, payment, and child/history rows with remote/device data.
- Complete Phase 21.2 conflict behavior for appointment concurrent edits, finalized invoice conflicts, payment idempotency mismatches, overpayment rejection, and financial manual review.
- Complete Phase 21.1 catalog service upload/download proof.
- Complete Phase 21.1 sign-out AUTH_REQUIRED and sign-in resume proof.
- Complete Phase 21.1 Owner B non-visibility and web Owner A display proof.
- Freshly re-test one-tap Keep Local resolution on the APK installed after the repeat-conflict fix.
- Run Redmi 13C Phase 21.2 appointment, invoice, and payment acceptance proof with fake data.
- Verify web appointment/invoice/payment display for Owner A and non-visibility for Owner B.
- Restore local `web/.env.local` without exposing values before web live visibility proof.
- Complete Phase 21.3 process-death, multi-device, network failure, backup/restore, migration rehearsal, scale, release-build, and incident-readiness matrices.

## 24. Recommendation before Phase 21.3

Recommendation: **NO-GO** until Phase 21.1/21.2 blockers and the Phase 21.3 production-hardening blocker matrix are completed against fake data in the linked non-production project.
