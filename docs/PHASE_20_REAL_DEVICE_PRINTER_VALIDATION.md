# Phase 20 - Real Device and Printer Validation

## 1. Executive summary

Phase 20 validates the SalonOS local MVP on a real **Redmi 13C** and a real
58 mm Bluetooth thermal printer. The Redmi 13C is the target Android hardware
for this phase.

The operator reports that the Redmi 13C is connected and recognized by ADB.
That connection statement does not by itself establish that the application,
offline workflow, payment workflow, or physical printing tests passed. Results
remain `NOT RUN` until they are executed and evidence is recorded below.

Phase 20 execution started on 2026-07-14. Initial ADB device enumeration was
blocked: `adb devices -l` hung twice with no output after the local ADB daemon
was reset. ADB tool availability was confirmed separately. The operator later
reported the Redmi 13C appears with state `device`, but ADB commands from this
Codex session still hung during retry on 2026-07-14 at approximately 23:01
Asia/Karachi.

Current phase status: **IN PROGRESS**

## 2. Device model and Android version

| Field | Recorded value |
|---|---|
| Marketing model | Redmi 13C |
| ADB state | PASS - `adb devices -l` returned Redmi 13C with state `device` during Phase 20.3 |
| Manufacturer from `ro.product.manufacturer` | NOT CAPTURED - blocked by ADB enumeration hang |
| Model from `ro.product.model` | `23106RN0DA` from `adb devices -l` model field; direct getprop still not rerun in Phase 20.3 |
| Device serial | Record only a redacted value if needed |
| Android version | NOT CAPTURED - blocked by ADB enumeration hang |
| API level | NOT CAPTURED - blocked by ADB enumeration hang |
| Screen resolution | NOT CAPTURED - blocked by ADB enumeration hang |
| Available `/data` storage | NOT CAPTURED - blocked by ADB enumeration hang |
| Battery level | NOT CAPTURED - blocked by ADB enumeration hang |
| ADB binary | `/opt/homebrew/bin/adb`, Android Debug Bridge 1.0.41, version 37.0.0-14910828 |

Device evidence commands:

```bash
adb devices -l
adb shell getprop ro.product.manufacturer
adb shell getprop ro.product.model
adb shell getprop ro.build.version.release
adb shell getprop ro.build.version.sdk
adb shell wm size
adb shell df /data
adb shell dumpsys battery
```

Acceptance requirement: the Redmi 13C must appear in `adb devices -l` with
state `device`, not `unauthorized` or `offline`.

## 3. Printer model

| Field | Recorded value |
|---|---|
| Target profile | RPP02N / MP210-style 58 mm Bluetooth thermal printer |
| Exact connected printer model | PENDING |
| Bluetooth display name | PENDING |
| MAC address | PENDING - redact at least the first three octets in documentation |
| Paper width | 58 mm expected; physical confirmation pending |
| Cutter | Disabled expected; physical confirmation pending |

## 4. APK installed

| Field | Recorded value |
|---|---|
| APK path | `android/app/build/outputs/apk/debug/app-debug.apk` |
| Package/application ID | `com.habiba.salonos.debug` from `app/build/outputs/apk/debug/output-metadata.json` |
| APK size | 24,343,037 bytes |
| Build timestamp | Jul 15 16:07:23 2026 |
| Install timestamp | Jul 15 2026, after Phase 20.4 build |
| Installed on | Redmi 13C |

## 5. Fresh and upgrade install results

| Test | Expected | Actual | Result | Notes |
|---|---|---|---|---|
| Redmi 13C ADB connection | Device listed with state `device` | ADB later recovered enough to install and launch the Phase 20.2 APK from this Codex session | PASS WITH PRIOR ISSUE | Earlier ADB evidence commands hung; install/launch succeeded on Jul 15 |
| Existing installation check | Package state recorded before changes | PENDING | NOT RUN | Preserve existing app data status |
| Upgrade install with `adb install -r` | APK installs and existing data remains | `adb install -r app/build/outputs/apk/debug/app-debug.apk` returned `Success` | PASS | Phase 20.2 and Phase 20.3 fixed APKs installed without clearing data |
| Fresh install, if safe | App installs and launches without startup crash | PENDING | NOT RUN | Uninstall only when test data is not needed |
| First launch | Defaults initialize once | `adb shell monkey -p com.habiba.salonos.debug 1` injected launch event successfully after Phase 20.3 install | PASS | Manual screen confirmation still required |

## 6. Room migration result

| Test | Expected | Actual | Result | Notes |
|---|---|---|---|---|
| Database open | Room database opens successfully | PENDING | NOT RUN | Expected schema version 8 |
| Upgrade migration | Existing data migrates without exception | PENDING | NOT RUN | No destructive migration allowed |
| Defaults after migration | Existing settings are not overwritten | PENDING | NOT RUN | Restart and recheck |

## 7. Settings test results

| Test | Expected | Actual | Result | Notes |
|---|---|---|---|---|
| Business defaults | Habiba Salon/current business, Pakistan, PKR, Asia/Karachi | PENDING | NOT RUN | |
| Receipt defaults | 58 mm, 32 columns, cutter disabled | PENDING | NOT RUN | |
| Tax default | Disabled | PENDING | NOT RUN | |
| Appointment defaults | 30-minute slot, 60-minute duration, walk-ins enabled, double booking prevented | PENDING | NOT RUN | |
| Invoice prefix | `INV` | PENDING | NOT RUN | |
| Safe setting edit and restart | Edited value persists and defaults do not overwrite it | PENDING | NOT RUN | Record which non-sensitive setting changed |

## 8. Staff login and permission results

| Test | Expected | Actual | Result | Notes |
|---|---|---|---|---|
| First owner setup | Owner can be created without exposing PIN | PENDING | NOT RUN | Never record plaintext PIN |
| Correct and incorrect PIN | Correct PIN accepted; incorrect PIN rejected | PENDING | NOT RUN | |
| Session restart | Behavior matches current session design | PENDING | NOT RUN | Full app login gate remains deferred |
| Cashier/staff permissions | Settings and role management denied | PENDING | NOT RUN | Record placeholder checkpoints |
| Owner/admin permissions | Settings editing allowed | PENDING | NOT RUN | |
| Inactive/suspended staff | Login rejected | PENDING | NOT RUN | |

## 9. Customer flow results

| Test | Expected | Actual | Result | Notes |
|---|---|---|---|---|
| Create and list test customer | Non-sensitive test customer appears | PENDING | NOT RUN | Use `Test Customer`, not client data |
| Edit and restart | Changes persist after app restart | PENDING | NOT RUN | |
| Archive/soft delete | Record is not hard deleted incorrectly | PENDING | NOT RUN | Test only if UI supports it |

## 10. Catalog flow results

| Test | Expected | Actual | Result | Notes |
|---|---|---|---|---|
| Create `Test Haircut` service | SERVICE, PKR 1,500, 60 minutes | PENDING | NOT RUN | |
| Restart persistence | Price and duration remain correct | PENDING | NOT RUN | No floating-point display error |
| Service selection | Item can be selected for appointment/invoice | PENDING | NOT RUN | Tracked product checkout is not the primary path |

## 11. Appointment flow results

| Test | Expected | Actual | Result | Notes |
|---|---|---|---|---|
| Create appointment | Test customer/service appointment saves and lists | PENDING | NOT RUN | |
| Restart persistence | Appointment survives restart | PENDING | NOT RUN | |
| Overlap prevention | Same staff/time overlap is rejected | PENDING | NOT RUN | |
| Past appointment setting | Behavior follows settings | PENDING | NOT RUN | |
| Walk-in setting | Behavior follows settings | PENDING | NOT RUN | |
| Business hours | Record current enforcement behavior | PENDING | NOT RUN | Known incomplete boundary unless fixed here |

## 12. Invoice flow results

| Test | Expected | Actual | Result | Notes |
|---|---|---|---|---|
| Service invoice | Customer/service links and values are correct | PENDING | NOT RUN | |
| Invoice number | Configured prefix is used | PENDING | NOT RUN | |
| Totals | Subtotal PKR 1,500; tax zero; grand total PKR 1,500 | PENDING | NOT RUN | Tax disabled for this scenario |
| Restart persistence | Invoice remains unchanged | PENDING | NOT RUN | |
| Prefix change, optional | New invoice uses new prefix; old number is unchanged | PENDING | NOT RUN | |

## 13. Payment flow results

| Test | Expected | Actual | Result | Notes |
|---|---|---|---|---|
| Partial payment | PKR 500 paid; PKR 1,000 remaining | PENDING | NOT RUN | Cash |
| Final payment | PKR 1,500 paid to date; zero remaining | PENDING | NOT RUN | Cash |
| Zero/negative payment | Rejected | PENDING | NOT RUN | |
| Overpayment | Rejected unless explicit supported behavior exists | PENDING | NOT RUN | |
| Printer unavailable | Payment remains captured despite print failure | PENDING | NOT RUN | Printing is not proof of sale |
| Restart persistence | Payments and invoice state remain correct | PENDING | NOT RUN | No duplicate payment |

## 14. Receipt preview results

| Test | Expected | Actual | Result | Notes |
|---|---|---|---|---|
| Partial receipt preview | Correct business, invoice, customer, service, totals and balance | PENDING | NOT RUN | |
| Full receipt preview | Correct final paid and remaining values | PENDING | NOT RUN | |
| 58 mm formatting | Long names wrap; no negative-width crash | PENDING | NOT RUN | 32-column profile expected |
| Cutter profile | No cutter command when disabled | PENDING | NOT RUN | |
| Footer change | New previews use new footer; old records remain unchanged | PENDING | NOT RUN | |

## 15. Bluetooth connection results

| Test | Expected | Actual | Result | Notes |
|---|---|---|---|---|
| Redmi 13C Bluetooth permission | Required permission prompts are clear and grantable | PENDING | NOT RUN | Record Android-version-specific behavior |
| Discover/select printer | Paired target appears and can be selected | PENDING | NOT RUN | |
| Connect/disconnect/reconnect | UI state follows real connection state | PENDING | NOT RUN | Record connection time |
| App restart reconnect | Reconnection is safe and understandable | PENDING | NOT RUN | Do not treat runtime state as synced truth |
| Printer powered off | Print fails safely with accurate message | PENDING | NOT RUN | Payment must remain captured |
| Printer powered on again | Reconnect succeeds | PENDING | NOT RUN | |

## 16. Physical print results

Physical printing is not considered passed until paper is printed and inspected.

| Test | Expected | Actual | Result | Notes |
|---|---|---|---|---|
| Test receipt | Legible 58 mm output with correct alignment, wrapping, feed and no cutter issue | PENDING | NOT RUN | Evidence reference: PENDING |
| Partial-payment receipt | Correct received-now, paid-to-date and remaining values | PENDING | NOT RUN | Evidence reference: PENDING |
| Full-payment receipt | Correct final totals and zero remaining balance | PENDING | NOT RUN | Evidence reference: PENDING |

Allowed results for each physical print are `PASS`, `PASS WITH ISSUE`, or
`FAIL`. Record blank paper, corrupted text, truncation, duplicate output,
encoding problems, unexpected feed, or disconnect symptoms exactly.

## 17. Offline test results

| Test | Expected | Actual | Result | Notes |
|---|---|---|---|---|
| Local happy path with Wi-Fi/mobile data off | Customer through printed partial receipt works locally | PENDING | NOT RUN | Keep Bluetooth on |
| No cloud dependency | Supabase errors do not block local actions | PENDING | NOT RUN | Live sync is not required |
| Offline restart | Data persists and pending outbox entries remain safe | PENDING | NOT RUN | |

## 18. Process-death results

| Test | Expected | Actual | Result | Notes |
|---|---|---|---|---|
| Force-stop after committed saves | Customer, appointment, invoice and payment persist | PENDING | NOT RUN | Use actual application ID |
| Force-stop during form entry | Unfinished form behavior is documented | PENDING | NOT RUN | |
| Force-stop after printer connection | Reconnect requirement is handled safely | PENDING | NOT RUN | |
| Duplicate protection | No duplicate invoice or payment is created | PENDING | NOT RUN | |

## 19. Rotation and background results

| Test | Expected | Actual | Result | Notes |
|---|---|---|---|---|
| Rotation across forms/previews | No crash or duplicate submission | PENDING | NOT RUN | Record unfinished form-state behavior |
| Background and return | App resumes safely | PENDING | NOT RUN | |

## 20. Performance observations

| Test | Expected | Actual | Result | Notes |
|---|---|---|---|---|
| Reasonable local data set | Lists and navigation remain responsive | PENDING | NOT RUN | Suggested: 25 customers, 20 appointments, 20 invoices, 25 payments, 20 catalog items |
| Startup | No obvious delay or ANR on Redmi 13C | PENDING | NOT RUN | Measure only if an issue appears |
| Scrolling and queries | No obvious UI-thread blocking | PENDING | NOT RUN | |

## 21. Defects found

Phase 20.1 and Phase 20.2 recorded blocking runtime defects from Redmi 13C use.

| ID | Severity | Scenario | Symptom | Evidence | Status |
|---|---|---|---|---|---|
| P20.1-SYNC-ENTITY-ID | BLOCKER | Create customer, create appointment, create invoice, first owner/staff setup, manage staff | App surfaced `sync payload missing entityId` during core local writes | Code inspection found staff and settings sync payload builders emitted `id`/`version` while shared outbox validation required top-level `entityId`/`entityVersion`; affected writes failed before transaction commit | FIXED IN CODE; REDMI RETEST PENDING |
| P20-002 | BLOCKER | Paid receipt printing | Printer setup test print succeeds physically, but receipt preview/payment receipt print fails with `Print failed; payment remains saved` | Code inspection found the active Bluetooth connection was owned by app-scoped `ConnectionRepository`/`ClassicConnectionManager`, but `BluetoothViewModel.onCleared()` disconnected the shared connection when printer screens left composition; receipt preview then used the same app-scoped `PrinterService` against a closed connection | FIXED IN CODE; REDMI RECEIPT RETEST PENDING |
| P20-003 | MAJOR | Connected Printer navigation | User could not navigate back after connecting | Connected Printer route used the normal pop-only back action with no root fallback; if opened as root or stack state was unexpected, back could no-op | FIXED IN CODE; REDMI NAVIGATION RETEST PENDING |
| P20-004 | BLOCKER | Fresh reinstall, owner setup/login, then create invoice | App surfaced `foreign key constraint failed (code 787 SQLITE_CONSTRAINT_FOREIGNKEY)` while creating an invoice | Code inspection found invoice creation stamped hardcoded `LocalAppIdentity.employeeId` instead of the active logged-in owner/staff member created during first-owner setup; invoice creation also did not explicitly ensure default branch/settings before invoice numbering | FIXED APK INSTALLED; REDMI INVOICE RETEST PENDING |
| P20-005 | MAJOR | Press Back after automatic navigation from create/payment/printer screens | App returned to the prior form/setup page, then immediately navigated forward to the page the user was trying to leave | One-time navigation state was kept in ViewModels or connection state: `createdInvoiceId`, `paymentId`, appointment `saved`, and Bluetooth connected status could re-fire when the previous screen re-entered composition | FIXED APK INSTALLED; REDMI BACK RETEST PENDING |

## 22. Defects fixed

Only targeted defects reproduced on the Redmi 13C or connected printer belong
in this section.

| Defect ID | Files changed | Fix summary | Automated verification | Redmi 13C retest |
|---|---|---|---|---|
| P20.1-SYNC-ENTITY-ID | `SyncPayloadSerializer.kt`, `RoomSyncRepository.kt`, `SettingsSyncPayloads.kt`, `StaffSyncPayloads.kt`, affected write ViewModels, focused unit tests | Standardized integrated outbox payloads on top-level `entityId`, `entityType`, `operation`, `updatedAt`, `branchId`, `organizationId`, and `entityVersion`; added mutation-to-payload envelope matching; mapped internal sync payload errors to safe user-facing save/setup messages | PASS: `:app:compileDebugKotlin`; PASS: `:app:compileDebugUnitTestKotlin`; PASS: `./gradlew --no-daemon testDebugUnitTest`; PASS: `./gradlew --no-daemon clean assembleDebug`; PASS: `./gradlew --no-daemon lintDebug` | PENDING - user must install fixed debug APK and confirm the reported flows no longer show `sync payload missing entityId` |
| P20-002 | `BluetoothViewModel.kt`, `PrinterService.kt`, `PrintResult.kt`, `ReceiptPreviewViewModel.kt`, receipt/financial tests | Kept the shared printer connection alive when printer ViewModels are cleared; explicit Disconnect still closes the socket. Receipt preview continues to use the app-scoped `PrinterService`. Added structured print failure diagnostics for rendering, connection check, and socket write stages without logging customer data, PINs, MAC address, or receipt contents | PASS: `:app:compileDebugKotlin`; PASS: `:app:compileDebugUnitTestKotlin`; PASS: `./gradlew --no-daemon clean assembleDebug`; PASS: `./gradlew --no-daemon testDebugUnitTest`; PASS: `./gradlew --no-daemon lintDebug`; source scan confirms only one `PrinterService(` construction in `AppContainer` | PENDING - user must verify paid receipt physically prints and payment remains saved |
| P20-003 | `AppNavGraph.kt`, `Screen.kt`, `NavigationRoutesTest.kt` | Added Connected Printer root fallback to Printer setup while preserving normal back-stack pop behavior; top back arrow and system back both use the safer policy | PASS: navigation route/unit test coverage; PASS: `./gradlew --no-daemon testDebugUnitTest` | PENDING - user must verify top back arrow and Android system back on Redmi 13C |
| P20-004 | `CreateInvoiceViewModel.kt`, `UserFacingErrors.kt`, `CreateInvoiceViewModelTest.kt` | Create invoice now ensures default settings before invoice numbering and uses the active logged-in staff member's branch/id for invoice staff, created/updated by, cashier, line staff, and history. Raw SQLite foreign-key messages are mapped to a safe invoice save failure. | PASS: `./gradlew --no-daemon testDebugUnitTest --tests com.habiba.salonos.invoices.presentation.create.CreateInvoiceViewModelTest --stacktrace`; PASS: `./gradlew --no-daemon testDebugUnitTest`; PASS: `./gradlew --no-daemon lintDebug`; PASS: `./gradlew --no-daemon assembleDebug`; PASS: `adb install -r app/build/outputs/apk/debug/app-debug.apk`; PASS: `adb shell monkey -p com.habiba.salonos.debug 1` | PENDING - retry invoice creation on Redmi 13C |
| P20-005 | `AppNavGraph.kt`, `BluetoothScreen.kt`, `BluetoothViewModel.kt`, `CreateInvoiceViewModel.kt`, `CreatePaymentViewModel.kt`, `AppointmentMvpViewModel.kt`, `CreateInvoiceViewModelTest.kt` | Consumed one-time navigation events before pushing detail/list screens. Bluetooth connected navigation is now armed only by a printer click and consumed once; returning from Connected Printer no longer auto-opens it again just because the socket remains connected. | PASS: focused invoice event regression; PASS: `./gradlew --no-daemon testDebugUnitTest`; PASS: `./gradlew --no-daemon lintDebug`; PASS: `./gradlew --no-daemon assembleDebug`; PASS: `adb install -r app/build/outputs/apk/debug/app-debug.apk`; PASS: `adb shell monkey -p com.habiba.salonos.debug 1` | PENDING - user must verify Back from Invoice Detail, Payment Detail, Appointments, and Connected Printer |

## 23. Automated build, test, and lint results

| Check | Result | Evidence/notes |
|---|---|---|
| `adb devices -l` | PASS WITH PRIOR ISSUE | Phase 20.3 elevated ADB returned `DMCMSKGIKBDA5P8T device usb:2-1 product:gale_global model:23106RN0DA device:gale transport_id:1`; earlier sandboxed ADB attempts hung or failed to start the smartsocket listener |
| `adb shell getprop ro.product.manufacturer` | NOT RUN | Blocked because device enumeration did not return |
| `adb shell getprop ro.product.model` | NOT RUN | Blocked because device enumeration did not return |
| `adb shell getprop ro.build.version.release` | NOT RUN | Blocked because device enumeration did not return |
| `adb shell getprop ro.build.version.sdk` | NOT RUN | Blocked because device enumeration did not return |
| `adb shell wm size` | NOT RUN | Blocked because device enumeration did not return |
| `adb shell df /data` | NOT RUN | Blocked because device enumeration did not return |
| `adb shell dumpsys battery` | NOT RUN | Blocked because device enumeration did not return |
| `./gradlew --stop` | PASS | Completed; no Gradle daemons were running |
| `./gradlew --no-daemon clean assembleDebug` | PASS | Phase 20 preflight: BUILD SUCCESSFUL in 8s. Phase 20.1 fixed build: BUILD SUCCESSFUL in 11s. Phase 20.2 fixed build: BUILD SUCCESSFUL in 9s. Warnings only: SDK XML version mismatch and unstripped `libandroidx.graphics.path.so` packaged as-is |
| Debug APK exists | PASS | Current fixed APK: `app/build/outputs/apk/debug/app-debug.apk`, 24,343,037 bytes, Jul 15 16:07:23 2026 |
| Debug application ID | PASS | `com.habiba.salonos.debug` from `output-metadata.json`; base `applicationId` is `com.habiba.salonos` with `.debug` suffix |
| `./gradlew --no-daemon testDebugUnitTest` | PASS | Phase 20 preflight: BUILD SUCCESSFUL in 4s. Phase 20.1 after sync payload fix: BUILD SUCCESSFUL in 5s. Phase 20.2 after printer/navigation fix: BUILD SUCCESSFUL in 4s |
| `./gradlew --no-daemon lintDebug` | PASS | Phase 20 preflight: BUILD SUCCESSFUL in 6s. Phase 20.1 after sync payload fix: BUILD SUCCESSFUL in 1m 16s. Phase 20.2 after printer/navigation fix: BUILD SUCCESSFUL in 53s; HTML report written to `android/app/build/reports/lint-results-debug.html` |
| Phase 20.3 focused invoice identity regression | PASS | `./gradlew --no-daemon testDebugUnitTest --tests com.habiba.salonos.invoices.presentation.create.CreateInvoiceViewModelTest --stacktrace` BUILD SUCCESSFUL in 12s |
| Phase 20.3 full unit test regression | PASS | `./gradlew --no-daemon testDebugUnitTest` BUILD SUCCESSFUL in 7s |
| Phase 20.3 lint regression | PASS | `./gradlew --no-daemon lintDebug` BUILD SUCCESSFUL in 30s |
| Phase 20.3 debug APK build | PASS | `./gradlew --no-daemon assembleDebug` BUILD SUCCESSFUL in 5s |
| Phase 20.3 Redmi install | PASS | `adb install -r app/build/outputs/apk/debug/app-debug.apk` returned `Success` |
| Phase 20.3 Redmi launch | PASS | `adb shell monkey -p com.habiba.salonos.debug 1` injected one launch event |
| Phase 20.4 back-navigation regression | PASS | `./gradlew --no-daemon testDebugUnitTest --tests com.habiba.salonos.invoices.presentation.create.CreateInvoiceViewModelTest --stacktrace` BUILD SUCCESSFUL in 12s |
| Phase 20.4 full unit test regression | PASS | `./gradlew --no-daemon testDebugUnitTest` BUILD SUCCESSFUL in 8s |
| Phase 20.4 lint regression | PASS | `./gradlew --no-daemon lintDebug` BUILD SUCCESSFUL in 31s |
| Phase 20.4 debug APK build | PASS | `./gradlew --no-daemon assembleDebug` BUILD SUCCESSFUL in 8s |
| Phase 20.4 Redmi install | PASS | `adb install -r app/build/outputs/apk/debug/app-debug.apk` returned `Success` |
| Phase 20.4 Redmi launch | PASS | `adb shell monkey -p com.habiba.salonos.debug 1` injected one launch event |
| Phase 20.2 `PrinterService(` scan | PASS | Only class declaration and app-scoped `AppContainer` construction found; no duplicate receipt-path `PrinterService` instance |
| Phase 20.2 navigation scan | PASS | Connected Printer uses `connectedPrinterBack`; root fallback policy routes root Connected Printer to Printer setup |
| Phase 20.2 safe print message scan | PASS | Safe user-facing message remains only in `ReceiptPreviewViewModel`: `Print failed; payment remains saved` |
| Phase 20.2 cutter scan | PASS | Cutter command is only emitted when `profile.cutterSupported`; default RPP02N/MP210 profile has cutter disabled |
| Money `Double`/`Float` scan | PASS | `rg -n "\b(Double|Float)\b" app/src/main/java/com/habiba/salonos` returned no matches |
| Destructive migration scan | PASS | `rg -n "fallbackToDestructiveMigration" app/src/main/java/com/habiba/salonos` returned no matches |

Do not run `assembleRelease` and do not change signing configuration for this
phase.

## 24. Remaining blockers

- ADB commands from this Codex session are currently blocked: `adb devices -l`,
  `adb get-state`, direct `adb shell getprop`, `adb start-server`, and an
  alternate-port `adb -P 5038 devices -l` attempt hung with no output. A
  foreground `adb nodaemon server` attempt reported `could not install
  *smartsocket* listener: Address already in use`; `lsof` and process checks did
  not show a persistent ADB listener.
- Real Redmi 13C application workflow validation is pending.
- Phase 20.1 fixed debug APK must be installed on the Redmi 13C and manually
  retested for customer, service, appointment, invoice, first owner setup,
  staff PIN login, and manage-staff flows.
- Phase 20.2 fixed debug APK must be installed on the Redmi 13C and manually
  retested for Connected Printer back navigation, system back navigation,
  paid receipt printing, paper output, totals, duplicate output, and payment
  persistence.
- Phase 20.3 fixed debug APK is installed on the Redmi 13C and must be manually
  retested for fresh-reinstall invoice creation after owner setup/login.
- Phase 20.4 fixed debug APK is installed on the Redmi 13C and must be manually
  retested for back navigation loops after automatic screen transitions.
- Physical Bluetooth test, partial-payment, and full-payment receipts are pending.
- Product checkout stock deduction remains non-atomic and is outside the primary service-based happy path.
- Appointment/invoice/payment live outbox sync remains deferred.
- The full app login gate and some permission checkpoints remain deferred.
- Tax application and complete business-hours enforcement remain deferred unless a targeted Phase 20 defect requires a fix.

## 25. Photos, screenshots, and manual evidence

Store only non-sensitive evidence. Do not capture customer PINs, personal data,
full device serials, full printer MAC addresses, or real financial records.

| Evidence ID | Type | Scenario | Local path/reference | Notes |
|---|---|---|---|---|
| PENDING | PENDING | PENDING | PENDING | PENDING |

## 26. Recommendation before Phase 21

Recommendation: **NO-GO**

Reason: the Redmi 13C target has been selected and is reported as connected by
ADB, but the real-device service happy path, offline/restart scenarios, and all
three physical printer tests have not yet been recorded as passed. Change this
recommendation to `GO FOR PHASE 21` only after the required real-device and
physical-printer core tests pass. Use `CONDITIONAL GO` when results are usable
but clearly documented non-core defects remain.

## Final gate summary

| Gate | Current result |
|---|---|
| Phase 20 complete | NO |
| Real Android device testing passed | NOT RUN on Redmi 13C |
| Complete service-based happy path passed | NOT RUN |
| Partial and full payment passed | NOT RUN |
| Offline operation passed | NOT RUN |
| Physical test receipt printed and inspected | NOT RUN |
| Physical partial-payment receipt printed and inspected | NOT RUN |
| Physical full-payment receipt printed and inspected | NOT RUN |
| Process restart persistence passed | NOT RUN |
| Safe to move to Phase 21 | NO-GO pending evidence |
