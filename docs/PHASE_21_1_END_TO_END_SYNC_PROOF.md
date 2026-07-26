# Phase 21.1 - End-to-End Sync Proof

## 1. Executive summary

Truth correction: Phase 21.1 is not recorded as complete, but the Redmi 13C has now device-proven Owner A Cloud Account sign-in, cloud tenant auto-selection, session restoration after force-stop/relaunch, offline customer creation, one pending customer outbox mutation, exactly-one remote customer upload, exactly-one mutation receipt, idempotent retry without duplicates, remote customer edit pull into Room/UI, customer concurrent edit conflict detection, Keep Local replacement upload, and the pull-cursor correction. The remaining Phase 21.1 blockers are catalog service upload/download, sign-out AUTH_REQUIRED/resume, Owner B/web visibility proof, and the fresh one-tap Keep Local cleanup re-test.

Phase 21.1 now has remote migration and RLS isolation proof against the linked non-production Supabase project. A Redmi 13C was connected and the current debug APK was built and installed. The malformed fake Auth users were deleted and recreated through the Supabase Dashboard with auto-confirm enabled; public memberships were repaired to point at the dashboard-created Owner A and Owner B users by email, and the email-derived Owner A/Owner B RLS proof passes. Owner A then signed in successfully on the Redmi 13C and the app selected the cloud tenant.

Implemented locally:

- Canonical nested sync payload envelope for currently sync-enabled producers.
- First-wave Supabase upload writes for customers, catalog categories, catalog items, and stock movements before mutation receipt acknowledgement.
- Android cloud auth token restoration from the persisted Supabase Auth session.
- WorkManager push plus bounded first-wave pull.
- Remote-to-local Room apply for customers, catalog categories, and catalog items.
- Local conflict table/repository/UI for unresolved customer/catalog conflicts.
- Keep Local conflict resolution now creates a replacement customer/catalog update mutation with a fresh entity version before marking the conflict resolved.
- Sync Status, Cloud Account, and Conflict List screens.
- Cloud Account sign-in/sign-out controls wired to the existing cloud auth repository.
- Debug-only Cloud Account connection diagnostic that reports configuration presence, URL host, DNS/connectivity state, HTTP status, exception class, and auth error code only.
- Local Phase 21.1 test identity aligned to the fake Owner A organization/branch.
- Web protected live reads for customers, catalog, branches, and device sync status.
- Additional RLS check script for the first-wave test plan.
- Production object creation paths now use the selected cloud tenant context instead of the Phase 21.1 hard-coded organization/branch defaults; the old values remain only as default-factory fallbacks for direct tests/fixtures.

Proven remotely:

- Migration `202607150001` is present locally and remotely.
- All 19 first-wave expected tables exist remotely.
- RLS is enabled on all expected tenant tables.
- Helper functions, policies, triggers, primary keys, foreign keys, and unique constraints exist.
- Owner A cannot read or write Organization B data.
- Owner B cannot read or write Organization A data.
- Anonymous access cannot read customer or catalog tenant data.
- Dashboard-created Owner A and Owner B each have exactly one active membership in the intended organization.
- Redmi 13C can reach the public Supabase Auth settings endpoint with HTTP 200.

Device-proven on Redmi 13C:

- Owner A Cloud Account sign-in and cloud tenant auto-selection.
- Cloud auth session restoration after force-stop/relaunch.
- Offline fake customer creation saved to Room.
- Exactly one pending customer outbox mutation while offline.
- Exactly one remote customer row and exactly one mutation receipt after Sync Now.
- Idempotent retry without duplicate customer or receipt.
- Remote customer edit pull into Room/UI after the cursor correction.
- Customer concurrent edit conflict detection.
- Keep Local replacement upload; the final replacement mutation succeeded and remote retained one customer row.

Still not proven:

- Catalog service upload/download.
- Android sign-out producing AUTH_REQUIRED and sign-in resume of pending sync.
- Web display of uploaded Owner A customer/service and Owner B non-visibility through the web dashboard.
- Fresh one-tap Keep Local cleanup re-test after the currently installed APK.

Recommendation: **NO-GO** for Phase 21.1 acceptance until the remaining device-backed catalog, auth-state, and web isolation scenarios are executed.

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

During the Android-backed proof attempt, the ignored Android URL value was corrected to the linked non-production project URL shape without printing the URL. The anon key was not printed or committed. Android sign-in/upload/pull proof is no longer blocked by configuration. Web browser display proof remains incomplete.

Configuration diagnosis on July 16, 2026:

- `android/local.properties` uses `SUPABASE_URL` and `SUPABASE_ANON_KEY`.
- `android/app/build.gradle.kts` now trims quoted values and accepts either `SUPABASE_ANON_KEY` or `SUPABASE_PUBLISHABLE_KEY` before writing `BuildConfig.SUPABASE_ANON_KEY`.
- `SupabaseConfig` now normalizes the project URL by trimming whitespace/quotes, removing trailing slash, and stripping accidental `/rest/v1` or `/auth/v1` suffixes.
- `SupabaseAuthDataSource` continues to use `SupabaseClientProvider.initialize(context)`, which reads normalized `SupabaseConfig.PROJECT_URL` and `SupabaseConfig.ANON_KEY`.
- `AndroidManifest.xml` was missing `android.permission.INTERNET`; it is now declared.
- The debug APK was rebuilt after the ignored local config changed and reinstalled on the Redmi 13C.
- The diagnostic endpoint uses `/auth/v1/settings` with an 8 second connect/read timeout and never displays the key, password, access token, refresh token, or full response body.

## 3. Migration application evidence

Applied and verified through `supabase migration list`.

Evidence:

- local migration: `202607150001`
- remote migration: `202607150001`
- project identifiers are intentionally omitted/redacted

## 4. RLS verification evidence

Executed against the linked non-production database.

Schema/RLS metadata result:

- expected tables present: 19
- expected tables with RLS enabled: 19
- helper functions: 3
- policies: 21
- triggers: 18
- primary keys: 19
- foreign keys: 37
- unique constraints: 12
- unsafe floating-point money/rate columns: 0
- missing expected tables: none

Owner/anonymous proof result:

- Owner A can read Organization A.
- Owner A cannot read Organization B.
- Owner A cannot write Organization B customer data.
- Owner B can read Organization B.
- Owner B cannot read Organization A.
- Owner B cannot write Organization A customer data.
- Anonymous access cannot read customers.
- Anonymous access cannot read catalog items.

Post-dashboard-recreation proof:

- Owner A and Owner B were found by test email without recording full Auth UUIDs.
- Organization A membership was repaired to the dashboard-created Owner A Auth user.
- Organization B membership was repaired to the dashboard-created Owner B Auth user.
- Stale membership cleanup found no orphaned rows to remove.
- Organization A active memberships: 1.
- Organization B active memberships: 1.
- Email-derived Owner A/Owner B/anonymous RLS proof passed.

Verification files:

- `supabase/tests/phase21_rls_verification.sql`
- `supabase/tests/phase21_1_first_wave_rls_checks.sql`
- `supabase/tests/phase21_1_execute_remote_rls_proof.sql`
- `supabase/tests/phase21_1_membership_repair_verification.sql`
- `supabase/tests/phase21_1_execute_remote_rls_proof_by_email.sql`

## 5. Test organizations/users

Created in the linked non-production project:

- Organization A, Owner A, Branch A.
- Organization B, Owner B, Branch B.

Only safe redacted identifiers are recorded:

- Owner A suffix: `...00a1`
- Owner B suffix: `...00b1`
- Organization A suffix: `...00a1`
- Organization B suffix: `...00b1`

## 6. Canonical envelope

Currently sync-enabled payload producers now emit:

- envelope fields: `entityType`, `entityId`, `operation`, `schemaVersion`, `entityVersion`, `organizationId`, `branchId`, `updatedAt`, `deletedAt`
- nested non-empty `data` for UPSERT
- tombstone data for DELETE

CREATE and UPDATE local mutations normalize to remote UPSERT. PIN credential field names are rejected recursively.

## 7. Android cloud auth

Added `CloudAuthRepository` and `SupabaseAuthDataSource`. The worker restores a Supabase Auth session from the existing Android session storage and uses the restored access token. Missing or invalid sessions return AUTH_REQUIRED behavior through the remote gateway.

The local staff PIN remains separate.

Cloud Account now exposes sign-in and sign-out controls backed by the existing `CloudAuthRepository`. The connected Redmi 13C reached the Cloud Account form. The old malformed fake Auth users produced HTTP 500 before issuing a session; that is historical only. After the dashboard-created users were replaced, memberships were repaired, RLS was re-proven, Owner A signed in successfully on Android, and cloud tenant auto-selection was reported on-device.

Cloud Account sign-in safe error mapping now distinguishes:

- network/DNS/TLS/connectivity failure: `Cannot reach cloud service`
- HTTP 400/401/403 during sign-in: `Cloud credentials rejected`
- HTTP 500+ during sign-in: `Cloud service returned HTTP <status>`
- unknown auth failure: `Cloud login failed.`

Cloud Account now also includes a debug-only `Test Cloud Connection` action. Expected safe mappings:

- Missing URL/key: `Cloud configuration missing`.
- DNS or connection failure: `Cannot reach cloud service`.
- Any HTTP response: proves device connectivity and displays the status only.
- HTTP 401/403: `Cloud credentials rejected`.
- HTTP 500+: `Cloud service returned HTTP <status>`.

Redmi 13C diagnostic result reported by tester:

- Configuration present: yes.
- URL host: linked Supabase project host, redacted as `tnomacfby...`.
- DNS/connectivity: connected.
- HTTP status: 200.
- Exception class: none.
- Auth error code: none.

Conclusion: Android device networking, URL normalization, public Auth endpoint reachability, anon/publishable key acceptance, Owner A sign-in, tenant selection, and session restoration are proven. Remaining auth-state proof is sign-out producing AUTH_REQUIRED and sign-in resuming pending sync safely.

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

Local idempotency tests pass. Remote duplicate receipt proof is device-proven for the uploaded fake customer: retry kept exactly one remote customer and exactly one mutation receipt.

## 12. Conflict proof

Local conflict storage exists. Pending local edits create unresolved conflict records during pull. Keep Local and Keep Remote actions are available in the simple conflict list UI.

Remote customer conflict proof is device-proven. A controlled local edit plus trusted remote edit produced one unresolved conflict, and Keep Local created a replacement mutation that uploaded exactly once. A fresh one-tap cleanup re-test remains pending on the currently installed APK because a pre-fix run required multiple Keep Local attempts before the final upload.

## 13. Android sync UI

Added:

- Sync Status screen
- Cloud Account screen
- Sync Conflict List screen
- Home navigation entry

The UI shows state, pending count, conflict count, last successful sync, safe messages, and Sync Now.

## 14. Web live-data proof

Customers, catalog, branches, and sync/device status pages use server-side protected reads with organization membership checks.

Remote Owner A/Owner B RLS proof passed. Web browser display of an uploaded Android customer/service remains incomplete; Android upload is no longer the blocker.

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
- Keep Local replacement superseding an older remote row without creating a repeat conflict loop
- Supabase URL normalization
- safe diagnostic display for missing configuration, DNS failure, and HTTP 500

## 16. Commands executed

- `cd android && ./gradlew --no-daemon testDebugUnitTest`
- `cd android && ./gradlew --no-daemon clean assembleDebug`
- `cd android && ./gradlew --no-daemon lintDebug`
- `cd web && npm run build`
- `cd web && npm run lint`
- requested security scans
- `supabase migration list`
- linked remote schema/RLS metadata query
- `supabase db query --linked --file supabase/tests/phase21_rls_verification.sql`
- `supabase db query --linked --file supabase/tests/phase21_1_first_wave_rls_checks.sql`
- `supabase db query --linked --file supabase/tests/phase21_1_execute_remote_rls_proof.sql`
- `adb devices`
- `adb install -r android/app/build/outputs/apk/debug/app-debug.apk`
- Android Cloud Account UI launch/sign-in attempt on Redmi 13C
- Supabase Auth password-grant status-only checks for fake Owner A
- fake Owner A/B auth identity repair attempt in the non-production project
- membership repair using dashboard-created fake Owner A/B users by email
- `supabase db query --linked --file supabase/tests/phase21_1_membership_repair_verification.sql`
- `supabase db query --linked --file supabase/tests/phase21_1_execute_remote_rls_proof_by_email.sql`
- status-only Owner A and Owner B password-grant checks using non-printed password files
- `cd android && ./gradlew --stop`
- sequential `cd android && ./gradlew --no-daemon clean assembleDebug`
- sequential `cd android && ./gradlew --no-daemon testDebugUnitTest`
- sequential `cd android && ./gradlew --no-daemon lintDebug`
- reinstall of the final updated diagnostic APK on Redmi 13C

## 17. Build/test/lint results

- Android unit tests: passed.
- Android clean debug build: passed.
- Android lint: passed.
- Updated diagnostic APK install: passed on Redmi 13C.
- Web production build: passed.
- Web lint: passed.
- Supabase migration list: passed, remote migration present.
- Remote schema/RLS metadata: passed.
- Remote Owner A/Owner B/anonymous RLS proof: passed.
- Dashboard-created Owner A/Owner B membership repair: passed; each owner has exactly one active membership in the correct organization.
- Email-derived Owner A/Owner B/anonymous RLS proof: passed.
- ADB device check: passed; Redmi 13C visible.
- Android debug APK install: passed.
- Android Cloud Account launch: passed.
- Android Cloud Account Owner A sign-in: passed; device reported `Cloud tenant selected`.
- Android session restoration after force-stop/relaunch: passed; device still reported restored cloud session/tenant selection.
- Offline fake customer creation: passed; customer `phase21 offline` was present in Room.
- Pending outbox confirmation: passed; exactly one `CUSTOMER` mutation was `PENDING` while offline.
- Sync Now upload: passed; local customer mutation became `SUCCEEDED`.
- Remote exactly-one customer proof: passed; count remained `1`.
- Remote exactly-one mutation receipt proof: passed; count remained `1`.
- Idempotent retry proof: passed; repeated Sync Now left customer count `1` and receipt count `1`.
- Remote edit pull: passed after cursor fix; Room/UI showed `phase21 RemoteEdit`.
- Pull cursor fix: applied; cursor now advances to max applied remote `updated_at`, not device local clock.
- Customer concurrent edit conflict detection: passed; a local edit and trusted remote edit produced one unresolved customer conflict and held the pending local update.
- Keep Local replacement upload: passed after cleanup; final replacement update became `SUCCEEDED`, remote customer count remained `1`, remote last name was the local value, and the replacement mutation receipt count was `1`.
- Keep Local loop cleanup: a pre-fix Redmi run required three Keep Local attempts before upload because each replacement could be re-conflicted by pull-before-push. The installed follow-up APK includes a regression fix so pending replacement versions newer than the remote row supersede that older remote row instead of creating another conflict. This specific one-tap retry cleanup still needs a fresh Redmi re-test.
- Hard-coded tenant default cleanup: passed compile validation; production object creation paths no longer reference `LocalAppIdentity.organizationId` or `LocalAppIdentity.branchId`.
- Android debug `Test Cloud Connection`: passed on Redmi 13C with HTTP 200 and no auth error code.
- Keep Local replacement mutation implementation: compiled, unit-tested locally, and device-proven for eventual upload.
- Post-cleanup Android `compileDebugKotlin`, `testDebugUnitTest`, `assembleDebug`, and `lintDebug`: passed.
- Post-cleanup web `npm run lint` and `npm run build`: passed.
- Post-cleanup debug APK install and launch on Redmi 13C: passed.

## 18. Security scan

- No sync package matches for PIN credential classes/fields.
- No Android main source matches for floating money/rate primitive names.
- Phase 21.2 SQL uses `double precision` only for epoch-millisecond timestamp conversion, not money/rate storage.
- No destructive Room migration call found.
- Secret-pattern scan initially matched documentation text only; docs were adjusted so app code does not contain those secret markers.

## 19. Remaining blockers

- Phase 21.3 carries these blockers forward in `docs/PHASE_21_3_SYNC_STABILIZATION.md`.
- Complete catalog service upload/download proof.
- Complete sign-out AUTH_REQUIRED and sign-in resume proof.
- Verify web Customers display for Owner A and non-visibility for Owner B after Android upload.
- Freshly re-test the one-tap Keep Local path on the APK installed after the repeat-conflict fix.

## 20. Recommendation

**NO-GO**.

Phase 21.2 implementation work has begun, and the Phase 21.1 customer upload/idempotency/remote-edit-pull/conflict/Keep Local path is now device-proven, with a follow-up APK installed for the repeat-conflict cleanup. Phase 21.1 remains incomplete until catalog service upload/download, sign-out AUTH_REQUIRED/resume, Owner B non-visibility, web display proof, and the fresh one-tap Keep Local cleanup re-test are executed and recorded.
