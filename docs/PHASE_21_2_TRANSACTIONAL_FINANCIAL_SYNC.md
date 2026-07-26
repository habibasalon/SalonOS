# Phase 21.2 - Transactional Financial Sync

## 1. Executive summary

Phase 21.2 extends the existing offline-first sync foundation to appointments, invoice aggregates, and payment posting. Room remains the Android source of truth. Cloud sync must be a transactional outbox side effect of existing local business operations, never a prerequisite for creating appointments, invoices, or payments.

This phase is high risk because invoice and payment data represent financial truth. Appointment aggregates can be safely upserted with status/history preservation, but finalized invoices and posted payments need stricter rules: immutable snapshots, atomic remote writes, stable idempotency keys, and manual-review conflict behavior instead of last-write-wins.

Current implementation status:

- Added additive remote migration `202607160001_phase21_2_transactional_financial_sync.sql`.
- Applied migration `202607160001` to the linked non-production Supabase project.
- Added financial schema/RLS verification SQL.
- Added canonical appointment, invoice, and payment aggregate payload builders.
- Wired appointment, invoice, and payment repositories so local aggregate writes and outbox mutations commit in the same Room transaction.
- Routed appointment, invoice, and payment pushes to aggregate RPCs instead of generic table upserts.
- Added bounded aggregate pull for appointment, invoice, and payment headers plus child/history rows. Child rows are fetched before Room apply, tenant-validated, and applied with the parent inside one Room transaction.
- Financial pull cursors advance only to the maximum successfully applied remote `updated_at`; failed aggregate application does not advance the cursor.
- Payment pull uses append-only/ignore-duplicate inserts for payment, split, history, and ledger rows.
- Added follow-up remote migrations `202607160002_phase21_2_financial_idempotency_guards.sql` and `202607160003_phase21_2_appointment_timeline_rpc.sql`.
- RPC idempotency now rejects reused idempotency keys when the payload differs, finalized invoice overwrites are rejected before child rows are touched, payment unique-violation ambiguity is surfaced as financial manual review, and appointment aggregate RPC writes timeline rows.
- Added Phase 21.3 additive RPC repair migrations `202607160004`, `202607160005`, and `202607160006` to qualify ambiguous RPC column references and preserve `PAYMENT_IDEMPOTENCY_MISMATCH` as a distinct payment replay error.
- Remote RPC hardening proof passed for appointment atomicity/retry deduplication, invoice atomicity/retry/forced rollback/finalized conflict, payment atomicity/identical replay/mismatch/overpayment, Owner B denial, and anonymous denial.
- Sync Status now prioritizes `FINANCIAL_MANUAL_REVIEW` warnings above generic pending/conflict states.
- Web appointments, invoices, and payments pages now use read-only protected Supabase reads; no financial write controls were added.
- Phase 21.1 Keep Local now creates a replacement outbox mutation for customer and catalog conflicts using a fresh entity version before resolving the conflict.
- Added unit coverage for payment aggregate payload shape, child rows, and integer minor-unit encoding.
- Added persisted cloud tenant context loading after Cloud Account sign-in/session restore.
- Sync context now comes from the selected cloud organization/branch rather than the Phase 21.1 static test organization.
- Sync Status reports `TENANT_SELECTION_REQUIRED` when no single valid cloud organization/branch selection exists.
- Pull cursor advancement now uses the max applied remote `updated_at` rather than the Android device clock; this fixed the observed remote customer edit pull miss.
- Financial pull sync is implemented locally but still requires remote/device acceptance proof. Financial conflict behavior and appointment/invoice/payment device-backed acceptance proof are not complete yet. Phase 21.1 Owner A sign-in, tenant selection, session restoration, customer upload/idempotent retry, remote edit pull, and the pull-cursor correction are device-proven prerequisites.

## 2. Local transaction boundaries

Discovery findings:

- Appointments use `AppointmentDao.insertWithDetails()` and `AppointmentDao.updateWithDetails()` as Room `@Transaction` aggregate writes for the appointment header plus services, staff, timeline, and reminders.
- `OfflineFirstAppointmentRepository` calls those DAO aggregate methods and enqueues sync mutations in the same Room transaction.
- Invoices use `InvoiceDao.insertAggregate()` as a Room `@Transaction` write for invoice header, items, discounts, taxes, and history.
- `OfflineFirstInvoiceRepository` saves that aggregate and enqueues sync mutations in the same Room transaction.
- Payments use `OfflineFirstPaymentRepository.postPayment()` with `database.withTransaction { paymentDao.postPayment(...); invoiceDao.updateFinancialState(...) }`, preserving the key local invariant that payment posting and invoice balance updates commit together.
- `OfflineFirstPaymentRepository.savePayment()` records payment, splits, history, and transaction ledger through a DAO transaction but does not update invoice balance.
- The existing outbox API is `SyncRepository.enqueueMutation(...)`, implemented by `RoomSyncRepository`, with payload validation and stable idempotency keys derived from organization, branch, device, entity type, entity id, operation, and entity version.

Phase 21.2 invariant:

Either the local business aggregate and its outbox mutation commit together, or neither commits.

## 3. Supabase tables and RPCs

The Phase 21.2 migration must be additive and must not edit `202607150001_phase21_production_sync.sql`.

Required remote tables:

- `appointments`
- `appointment_services`
- `appointment_timeline`
- `invoices`
- `invoice_items`
- `invoice_discounts`
- `invoice_taxes`
- `invoice_status_history`
- `payments`
- `payment_splits`
- `payment_history`
- `transaction_ledger`

Financial tables must store money as integer minor units and rates as integer basis points. Local invoice decimal strings are converted only at the sync boundary. Historical invoice item values must come from local invoice snapshots, not current catalog rows.

Required RPCs:

- `upsert_appointment_aggregate(payload jsonb, idempotency_key text)` for appointment header plus lines/history.
- `upsert_invoice_aggregate(payload jsonb, idempotency_key text)` for invoice header plus immutable line snapshots.
- `post_payment_aggregate(payload jsonb, idempotency_key text)` for payment, splits, history/ledger, and server-validated invoice balance effects in one database transaction.

Remote verification observed:

- Phase 21.2 tables: 12.
- RLS-enabled Phase 21.2 tables: 12.
- Phase 21.2 RPC functions: 3.
- Unsafe numeric/float money columns: 0.
- Anonymous financial table read check: passed.
- Phase 21.3 RPC hardening proof: 12/12 checks passed in `supabase/tests/phase21_3_rpc_hardening_proof.sql`.

## 4. Appointment sync

Appointments are mutable operational records. Phase 21.2 sync should upload appointment header, services, staff/timeline where supported by the migration, and status/cancellation metadata as one aggregate mutation.

Concurrent schedule or status edits should produce `APPOINTMENT_CONCURRENT_EDIT` conflicts when local pending work exists or remote versions diverge.

## 5. Invoice aggregate sync

Invoice sync must upload the invoice header and required item snapshots as one aggregate. Draft invoices may permit user-resolvable conflicts. Finalized invoices must not be overwritten by generic last-write-wins behavior; corrections require an explicit domain flow such as void, credit, adjustment, or manual review.

Invoice items already carry snapshots for name, unit price, quantity, discount, tax, and line total. These snapshots are the financial source for remote writes.

## 6. Payment atomic posting

Payments are append-only after successful posting except through explicit void/refund/reversal flows already supported locally. A retry of the same payment mutation must be an idempotent replay, not a second payment.

The remote payment RPC must:

- verify organization and branch ownership under RLS;
- verify invoice/payment organization consistency;
- reject overpayment unless the local domain explicitly supports it;
- insert payment, splits, history, ledger, and receipt/mutation acknowledgement atomically;
- return an idempotent replay result when the same idempotency key has already succeeded.

## 7. Idempotency design

The existing `IdempotencyKeyFactory` is suitable for outbox rows when entity version remains stable for a logical retry. For payments, the payment id plus operation plus version must remain stable across retries. Remote tables and RPCs must also enforce uniqueness on payment id, payment number per branch, split ids, and mutation receipt idempotency keys.

## 8. Retry behavior

Network, TLS, and HTTP 5xx failures remain retryable. Validation failures, RLS denials, finalized-invoice unsafe overwrites, overpayments, and financial manual-review cases become permanent/manual-review states. Duplicate idempotency keys with matching payloads are successful replays.

## 9. Pull-sync design

Pull sync must remain bounded and cursor based. Remote appointment/invoice/payment pages are applied inside Room transactions, and cursors advance only after successful local application. Pull must not silently replace pending local financial edits and must treat payment rows as append-only.

Current implementation:

- Appointment pull fetches `appointment_services` and `appointment_timeline` before applying the appointment aggregate.
- Invoice pull fetches `invoice_items`, `invoice_discounts`, `invoice_taxes`, and `invoice_status_history` before applying the invoice aggregate.
- Payment pull fetches `payment_splits`, `payment_history`, and `transaction_ledger` before applying the payment aggregate.
- Each child row is tenant-validated against organization and branch before local mapping.
- Aggregate headers and children are applied inside one Room transaction.
- Payment child/history/ledger rows are inserted with duplicate-ignore semantics.
- Cursor advancement now stores an opaque `(updated_at, id, version)` token and uses `updated_at` plus `id` as a pull tie-breaker. A rejected page does not advance the cursor. Dedicated identical-timestamp/tombstone/restart tests are still pending.

## 10. Conflict rules

Conflict categories:

- `APPOINTMENT_CONCURRENT_EDIT`
- `FINALIZED_INVOICE_CONFLICT`
- `PAYMENT_IDEMPOTENCY_MISMATCH`
- `PAYMENT_EXCEEDS_OUTSTANDING`
- `FINANCIAL_MANUAL_REVIEW`

Payments never use last-write-wins. Finalized invoice conflicts require manual review unless a supported correction flow exists.

## 11. Tenant selection

Production sync paths now use `CloudTenantContextStore` instead of `StaticSyncContextProvider`. Cloud Account sign-in/session restore attempts to load active memberships and branches from Supabase and auto-selects only when exactly one active organization and one valid branch are available.

Implemented:

- Loads active organization memberships after cloud authentication.
- Loads branches for the single active organization.
- Auto-selects only the exactly-one-organization and exactly-one-branch case.
- Persists only safe organization id, branch id, and generated device id.
- Clears tenant context on cloud sign-out.
- Sync Status shows `TENANT_SELECTION_REQUIRED` when selection is absent.

Device-proven prerequisites:

- Owner A Cloud Account sign-in on Redmi 13C.
- Cloud tenant auto-selection.
- Session restoration after force-stop/relaunch.

Still not device proven:

- Sign-out producing AUTH_REQUIRED without deleting local data or pending mutations.
- Sign-in resume after AUTH_REQUIRED.

## 12. Android UI/status changes

Sync Status should add safe counts for pending appointments, invoices, payments, retryable failures, permanent failures, and financial manual-review conflicts. It should warn that payments awaiting sync remain recorded locally and must not be re-entered on another device.

## 13. RLS verification

Every new tenant table must enable RLS using the existing helper functions:

- `current_user_organization_ids()`
- `user_is_org_member(uuid)`
- `branch_belongs_to_current_user_org(uuid, uuid)`

Owner A/Owner B/anonymous SQL verification must cover every new table and the financial RPCs.

## 14. Tests added

Planned coverage:

- appointment aggregate plus outbox atomic commit/rollback;
- invoice aggregate plus outbox atomic commit/rollback;
- payment/splits/history/ledger/invoice balance plus outbox atomic commit/rollback;
- stable idempotency key across retries;
- duplicate payment retry creates one remote payment;
- finalized invoice is not overwritten through generic upsert;
- pull does not duplicate payment rows;
- PIN credential fields remain rejected recursively;
- no `Double`/`Float` money or rate use.

## 15. Commands executed

Initial discovery commands:

- `rg --files android/app/src/main/java`
- `rg -n "@Transaction|withTransaction|enqueue|Outbox|SyncEntityType|Mutation|invoice|payment|appointment|balance|ledger|history|split" android/app/src/main/java`
- focused reads of appointment, invoice, payment, sync repository, serializer, and remote gateway sources.

Validation commands:

- `./gradlew --no-daemon compileDebugKotlin`
- `./gradlew --no-daemon testDebugUnitTest --tests com.habiba.salonos.sync.SyncEngineTest`
- `./gradlew --no-daemon testDebugUnitTest`
- `./gradlew --no-daemon clean assembleDebug`
- `./gradlew --no-daemon lintDebug`
- `npm run lint`
- `npm run build`
- `supabase migration list`
- `supabase db push`
- `supabase db query --linked --file supabase/tests/phase21_2_financial_sync_verification.sql`
- `supabase db push` for `202607160002_phase21_2_financial_idempotency_guards.sql`
- `supabase db push` for `202607160003_phase21_2_appointment_timeline_rpc.sql`
- compact Phase 21.2 schema/RLS/RPC verification after file-based Supabase CLI queries hung.
- compact anonymous read-denial query for appointments, invoices, and payments.
- secret-pattern, PIN field, `Double`/`Float`, and destructive migration scans.

## 16. Build/test/lint results

- Android `compileDebugKotlin`: passed.
- Android `testDebugUnitTest --tests com.habiba.salonos.sync.SyncEngineTest`: passed.
- Android `testDebugUnitTest`: passed.
- Android `testDebugUnitTest assembleDebug` after pull-cursor fix: passed.
- Android `compileDebugKotlin`: passed after Keep Local replacement and bounded aggregate pull changes.
- Android `testDebugUnitTest`: passed after Keep Local replacement and bounded aggregate pull changes.
- Android `assembleDebug`: passed after Keep Local replacement and bounded aggregate pull changes.
- Android `lintDebug`: passed after Keep Local replacement and bounded aggregate pull changes.
- Web `npm run lint`: passed.
- Web `npm run build`: passed.
- Updated debug APK install on Redmi 13C: passed.
- Updated app launch on Redmi 13C: passed.
- `supabase migration list`: passed; remote includes `202607150001` and `202607160001`.
- Android `clean assembleDebug`: passed.
- Android `lintDebug`: passed.
- Web `npm run lint`: passed.
- Web `npm run build`: passed.
- Supabase migration list: `202607160001` present locally and remotely.
- Supabase migration list after hardening: `202607150001`, `202607160001`, `202607160002`, and `202607160003` are present locally and remotely.
- Supabase migration list after Phase 21.3 RPC repairs: `202607150001`, `202607160001`, `202607160002`, `202607160003`, `202607160004`, `202607160005`, and `202607160006` are present locally and remotely.
- Supabase Phase 21.2 verification SQL: passed expected counts.
- Compact remote Phase 21.2 verification: 12 tables, 12 RLS-enabled tables, 3 RPCs, 0 unsafe numeric/float financial columns.
- Anonymous financial read denial: passed.
- Phase 21.3 RPC hardening proof: passed all 12 checks for appointment, invoice, payment, cross-tenant, and anonymous RPC behavior.
- Post-hardening Android `compileDebugKotlin`, `testDebugUnitTest`, `assembleDebug`, and `lintDebug`: passed.
- Post-hardening web `npm run lint` and `npm run build`: passed.
- Post-hardening debug APK install on Redmi 13C: passed.

## 17. Device-backed proof

Pending implementation for Phase 21.2 appointment, invoice, and payment flows. Use fake non-production data only.

Already device-proven Phase 21.1 prerequisites:

- Owner A Cloud Account sign-in and cloud tenant auto-selection.
- Session restoration after force-stop/relaunch.
- Offline fake customer creation with exactly one pending customer mutation.
- Exactly one remote customer and exactly one mutation receipt after Sync Now.
- Idempotent retry without duplicate customer or receipt.
- Remote customer edit pull into Room/UI after the pull-cursor correction.

Not yet proven on Redmi 13C:

- Phase 21.1 fresh one-tap Keep Local cleanup re-test and catalog service proof;
- appointment offline create/upload/retry/reschedule/conflict;
- invoice offline create/upload/retry/historical price preservation;
- payment offline partial/full posting, restart safety, idempotent replay, and Owner B denial;
- web display for uploaded appointment/invoice/payment summary.
- web `.env.local` was missing during this pass, so live browser visibility proof is blocked until local web Supabase env is restored without exposing values.

## 18. Security review

Constraints for implementation:

- no service-role credential in Android or browser code;
- no staff PIN, PIN hash, PIN salt, access token, refresh token, private key, or raw credential in sync payloads;
- no floating-point money/rate types;
- no destructive Room migration.

Scan results:

- Broad secret scan matched only placeholder documentation examples/config variable names, not secret values.
- PIN credential field scan found no sync payload model fields.
- Money/rate type scan found no Android main-source floating money/rate fields and no Phase 21.2 floating money/rate columns. The migration still contains `double precision` casts only for epoch-millisecond timestamp conversion inside the payment RPC.
- `fallbackToDestructiveMigration` scan found no matches.

## 19. Remaining blockers

- Phase 21.3 carries these blockers forward in `docs/PHASE_21_3_SYNC_STABILIZATION.md`.
- Prove bounded pull application for appointment, invoice, payment, and child/history tables on device data.
- Complete device-backed conflict/manual-review proof for appointment, finalized invoice, payment idempotency mismatch, and overpayment.
- Complete Phase 21.1 sign-out AUTH_REQUIRED and sign-in resume proof.
- Complete Phase 21.1 fresh one-tap Keep Local cleanup re-test and catalog service proof before financial device acceptance.
- Run device-backed acceptance tests after pull/conflict behavior is complete.

## 20. Final recommendation

NO-GO
