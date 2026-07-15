# Phase 21 - Production Supabase Sync Integration

## 1. Executive summary

Phase 21 is a conditional foundation, not a production-complete cutover.

The Android app still keeps Room as the source of truth. Local customer, catalog, staff, and settings writes continue to enqueue outbox mutations where those repositories were already transactionally wired. Cloud sync is an enhancement path through the outbox and does not replace local Room reads or make invoice/payment creation depend on internet access.

Implemented in this phase:

- Supabase first-wave tenancy/schema migration.
- RLS helper functions and tenant policies.
- RLS verification query file.
- Android local Supabase placeholder config.
- Android outbox status metadata for safe retry/error/conflict tracking.
- Supabase remote gateway contract and HTTP implementation using anon credentials plus user access tokens.
- Unique WorkManager sync worker shell.
- Web server-side protected-data helper for membership-checked, RLS-filtered reads.
- Live protected rows for web customers and device/sync status pages.
- PIN credential payload rejection test.

Not complete yet:

- Applying and proving the migration against a dedicated Supabase test project.
- Real Android cloud owner auth token restoration into `SalonSyncWorker`.
- Canonical nested `data` envelope across every payload producer.
- Appointment, invoice, and payment repository outbox wiring.
- Remote-to-local merge application into Room.
- Conflict review UI.
- Live web pages for every requested entity.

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

Supabase Auth represents the cloud owner/admin identity. Organization membership rows connect authenticated users to tenant data. The Android worker currently has a placeholder auth provider and therefore pauses/retries as `AUTH_REQUIRED` until cloud session restoration is wired.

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

Remaining gap: existing payload producers still use flat entity fields instead of the requested nested canonical `"data": {}` object everywhere. This must be normalized before Phase 21 can be considered complete.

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

Remaining gap: fetched remote rows are not yet applied into Room with version/conflict evaluation.

## 12. Conflict strategy

The database includes `sync_conflicts`, and the Android processor can mark outbox rows as `CONFLICT`.

Remaining gap: `SyncConflict`, `ConflictResolution`, and review UI are not production-complete.

## 13. Appointment sync

Not complete. `OfflineFirstAppointmentRepository` currently writes appointment rows and details but does not enqueue outbox mutations in the same Room transaction.

## 14. Invoice sync

Not complete. Invoice repository transaction boundaries need a dedicated pass before invoice, items, history, and mutation rows can be safely committed together.

## 15. Payment sync

Not complete. Payment repository transaction boundaries need a dedicated pass before payment, splits, ledger/history, invoice balance update, and mutation rows can be safely committed together. Payment retry idempotency is designed but not proven against Supabase.

## 16. Android sync status UI

Not complete. WorkManager and DAO status metrics are available, but a Home/Settings Compose card with Sync Now is not yet wired.

## 17. Web integration

The web dashboard now has server-side protected data access through `web/lib/supabase/protected-data.ts`. Customers and sync/device status read live RLS-protected rows when Supabase config and owner login are present.

Remaining gap: overview, catalog, appointments, invoices, payments, staff, and branches/settings still need full live table views.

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

No service-role key, database password, or private signing secret is required in Android or browser code.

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
- Secret scan: no application secret-key or database-password matches.
- Sync PIN scan: no matches under `android/app/src/main/java/com/habiba/salonos/sync`.
- Android floating type scan: no `Double` or `Float` matches under main Android source.
- Destructive migration scan: no `fallbackToDestructiveMigration` matches.
- Supabase migration application/RLS tests: not run because no dedicated test Supabase project credentials were provided.

## 22. Security review

- No service-role key was added.
- No database password was added.
- Android `local.properties` remains ignored.
- `android/local.properties.example` contains placeholders only.
- Web env example contains public anon placeholders only.
- PIN credential payload fields are rejected before enqueue.
- RLS is the final tenant boundary in the Supabase migration.

## 23. Remaining blockers

- Real Supabase test project migration application and RLS proof.
- Android cloud auth session source for WorkManager.
- Canonical nested sync envelope across all serializers.
- Remote-to-local Room application.
- Appointment/invoice/payment transactional outbox integration.
- Conflict repository and UI.
- Full live web dashboard pages.

## 24. Recommendation before Phase 22

Recommendation: **NO-GO** until the blockers above are resolved and verified against a dedicated Supabase test project.
