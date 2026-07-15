# Phase 18 - Staff, Roles, and Permissions

## 1. Executive summary

Phase 18 adds a local-only staff, role, permission, PIN login, active session, and audit-event foundation for the native Android app. It does not add Supabase Auth, RLS, biometric login, live staff cloud auth, printer changes, product checkout atomicity, payment gateways, release assembly, or signing changes.

The implementation keeps the boundary as: staff session -> permission check -> ViewModel action -> repository -> Room transaction.

## 2. Files created

- `android/app/src/main/java/com/habiba/salonos/staff/domain/model/StaffModels.kt`
- `android/app/src/main/java/com/habiba/salonos/staff/domain/permission/PermissionEngine.kt`
- `android/app/src/main/java/com/habiba/salonos/staff/domain/permission/PermissionGuards.kt`
- `android/app/src/main/java/com/habiba/salonos/staff/domain/repository/StaffRepository.kt`
- `android/app/src/main/java/com/habiba/salonos/staff/domain/session/StaffPinHasher.kt`
- `android/app/src/main/java/com/habiba/salonos/staff/domain/validation/StaffValidator.kt`
- `android/app/src/main/java/com/habiba/salonos/staff/data/local/entity/StaffEntities.kt`
- `android/app/src/main/java/com/habiba/salonos/staff/data/local/dao/StaffDao.kt`
- `android/app/src/main/java/com/habiba/salonos/staff/data/mapper/StaffMapper.kt`
- `android/app/src/main/java/com/habiba/salonos/staff/data/repository/OfflineFirstStaffRepository.kt`
- `android/app/src/main/java/com/habiba/salonos/staff/sync/StaffSyncPayloads.kt`
- `android/app/src/main/java/com/habiba/salonos/staff/presentation/StaffViewModels.kt`
- `android/app/src/main/java/com/habiba/salonos/staff/presentation/StaffScreens.kt`
- `android/app/src/test/java/com/habiba/salonos/staff/domain/StaffFoundationTest.kt`
- `android/app/schemas/com.habiba.salonos.shared.database.SalonDatabase/7.json`

## 3. Files modified

- `android/app/src/main/java/com/habiba/salonos/shared/database/SalonDatabase.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/database/Converters.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/di/AppContainer.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/navigation/AppNavGraph.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/navigation/Screen.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/navigation/HomeScreen.kt`
- `android/app/src/main/java/com/habiba/salonos/customers/presentation/add/AddCustomerViewModel.kt`
- `android/app/src/main/java/com/habiba/salonos/appointments/presentation/AppointmentMvpViewModel.kt`
- `android/app/src/main/java/com/habiba/salonos/catalog/presentation/CatalogViewModel.kt`
- `android/app/src/main/java/com/habiba/salonos/invoices/presentation/create/CreateInvoiceViewModel.kt`
- `android/app/src/main/java/com/habiba/salonos/payments/presentation/create/CreatePaymentViewModel.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/domain/SyncModels.kt`
- `android/app/src/test/java/com/habiba/salonos/navigation/NavigationRoutesTest.kt`
- `web/lib/types/staff.ts`

## 4. Staff model

`StaffMember` includes local organization, branch, employee number, name fields, contact fields, role, status, job flags, commission basis points, hire/termination dates, login timestamps, audit metadata, sync state, and version. Status values are `ACTIVE`, `INACTIVE`, `SUSPENDED`, and `ARCHIVED`.

## 5. Role model

`Role` includes organization, branch, name, description, `RoleType`, system-role flag, explicit permissions, status, timestamps, sync state, and version. Default role templates exist for Owner, Admin, Manager, Cashier, Staff, Receptionist, Beautician, and Accountant.

## 6. Permission model

`PermissionEngine` implements `hasPermission`, `hasAnyPermission`, `hasAllPermissions`, and `requirePermission`. Owner has all permissions. Inactive, suspended, archived, or deleted staff have no permissions.

## 7. PIN login strategy

PIN login is local-only. PINs are never stored as plaintext. `StaffPinHasher` uses `PBKDF2WithHmacSHA256`, random salt, 120,000 iterations in production construction, and constant-time `MessageDigest.isEqual` comparison. UI state does not expose PINs through ViewModel state; Compose-local PIN strings are converted to `CharArray`, cleared from the UI field, and zeroed in ViewModel finally blocks.

## 8. Audit event strategy

`StaffAuditEventEntity` is append-only and inserted with `OnConflictStrategy.ABORT`. It records local staff/session events such as login, logout, staff/role management, and protected business actions. This is a local trail, not full enterprise audit.

## 9. Database schema

Room database version is now 7. Added tables:

- `staff_roles`
- `staff_members`
- `staff_pin_credentials`
- `staff_sessions`
- `staff_audit_events`

Staff, roles, sessions, credentials, and audit events have branch/organization/status/sync indexes as applicable. Staff has branch-scoped unique constraints for employee number, phone, and email. Credentials, sessions, and audit events reference staff; staff references role.

## 10. Permission checkpoints added

Permission checks now run at ViewModel action boundaries for:

- Customer create: `MANAGE_CUSTOMERS`
- Appointment create: `MANAGE_APPOINTMENTS`
- Catalog item create: `MANAGE_CATALOG`
- Invoice create: `CREATE_INVOICE`
- Payment receive/post: `RECEIVE_PAYMENT`

## 11. UI routes/screens added

Routes and simple Material 3 screens were added for:

- Staff Login
- Staff Setup
- Staff List
- Staff Detail
- Edit Staff
- Roles
- Role Detail
- Permission Matrix
- Active Session

The screens include loading/empty/error handling, validation messaging, disabled save states, and back navigation.

## 12. Sync boundary

Added sync entity types:

- `STAFF_MEMBER`
- `ROLE`
- `STAFF_SESSION`
- `STAFF_AUDIT_EVENT`

Repository outbox enqueueing is implemented for staff members and roles only. Payloads exclude PIN, PIN hash, and salt. Staff PIN credentials and active sessions remain device-local. Audit event sync is deferred because payload volume and privacy policy need a later product decision.

## 13. Web compatibility

`web/lib/types/staff.ts` now includes `StaffMember`, `Role`, `Permission`, `StaffStatus`, and `RoleType` types matching the Android foundation. No web CRUD or live Supabase connection was added.

## 14. Tests added

Added `StaffFoundationTest` with coverage for:

- PIN hashing does not store plaintext
- Correct PIN verification succeeds
- Wrong PIN verification fails
- OWNER has all permissions
- CASHIER cannot manage roles
- BEAUTICIAN cannot refund payments
- MANAGER can manage appointments and catalog
- Suspended/inactive staff has no permissions
- Permission check blocks protected action
- Staff validation
- Role validation
- Cannot archive only active owner
- Audit event model creation
- Staff sync payload excludes PIN fields

Updated `NavigationRoutesTest` to include the new staff routes.

## 15. Commands executed

- `./gradlew assembleDebug` initially hit a sandbox/cache permission issue, then a KSP DAO default-argument issue, then passed via no-daemon compile.
- `./gradlew --stop`
- `./gradlew --no-daemon clean assembleDebug`
- `./gradlew --no-daemon testDebugUnitTest`
- `./gradlew --no-daemon lintDebug`
- `rg -n "pin|password|credential" app/src/main/java/com/habiba/salonos/staff`
- `rg -n "\b(Double|Float)\b" app/src/main/java/com/habiba/salonos/staff`
- `rg -n "OnConflictStrategy\.REPLACE" app/src/main/java/com/habiba/salonos/staff`
- `npm run build`
- `npm run lint`
- `git status --short`

## 16. Build/test/lint results

- Android `clean assembleDebug`: PASS
- Android `testDebugUnitTest`: PASS, 82 tests
- Android `lintDebug`: PASS
- Web `npm run build`: PASS
- Web `npm run lint`: PASS
- Staff `Double`/`Float` scan: PASS, no matches
- Staff `OnConflictStrategy.REPLACE` scan: PASS, no matches
- Staff PIN scan: expected local PIN UI/credential/hasher/repository references only

Notes:

- Regular Gradle daemon runs twice stalled during `compileDebugKotlin` or `compileDebugUnitTestKotlin`; no-daemon reruns completed successfully.
- Android SDK XML warning appeared during Gradle runs and appears environment/toolchain-related.

## 17. Remaining blockers

Pre-existing blockers remain:

- Real-device happy-path smoke test not done
- Bluetooth hardware print not verified
- Product stock checkout is not atomic
- Appointment/invoice/payment outbox sync remains deferred

Phase 18-specific deferred work:

- Full app login gate is not forced yet, to avoid breaking the MVP flow.
- Permission checks for edit/delete/archive flows, refunds, receipt printing, reports, settings, staff management, role management, and cash drawer actions are partial or deferred where screens/actions are placeholders or not safely wired in this phase.
- Staff audit event sync is deferred.
- Supabase Auth/RLS and cloud staff identity remain future work.

## 18. Recommendation before Phase 19

Recommendation: CONDITIONAL GO.

The local staff, role, permission, PIN, session, database, UI route, and test foundation is in place and verified. Move to Phase 19 only if the next phase explicitly accounts for the deferred permission checkpoints and does not treat the existing real-device, Bluetooth, stock checkout, or deferred sync blockers as resolved.
