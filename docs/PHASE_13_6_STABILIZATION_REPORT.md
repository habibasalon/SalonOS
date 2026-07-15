# Phase 13.6 Stabilization Report

## 1. Executive Summary

Phase 13.6 created a dedicated branch, consolidated the canonical source tree, removed dangerous Room/mock duplicate files, introduced fixed-precision money, enabled Room schema export, added relational constraints/indexes, added domain-level financial posting contracts, separated receipt generation/rendering from printer transport, and added an application-scoped composition root.

`assembleDebug` and `lintDebug` pass. `testDebugUnitTest` does not complete in this environment; it repeatedly hangs at `:app:compileDebugUnitTestKotlin` and was interrupted. `connectedDebugAndroidTest` also did not complete and was interrupted after remaining silent. Because unit and instrumented tests did not pass, this is not a full GO.

Recommendation: **CONDITIONAL GO** only after unit-test compilation/execution and instrumented migration tests complete successfully on a stable Gradle/device setup.

## 2. Git Branch And Starting Commit

- Branch: `phase-13-6-foundation-stabilization`
- Starting commit: `cf2c3b4`
- Initial branch before switch: `main`
- Initial state: dirty worktree with pre-existing refactor files, old `core/feature` deletions, new canonical `com.habiba.salonos.*` packages, setup/refactor scripts, and `docs/PHASE_13_5_AUDIT.md`.

## 3. Source Cleanup Manifest Reference

See `docs/PHASE_13_6_SOURCE_CLEANUP.md`.

## 4. Files Created

- `docs/PHASE_13_6_SOURCE_CLEANUP.md`
- `docs/DATABASE_VERSION_RECOVERY.md`
- `docs/PHASE_13_6_STABILIZATION_REPORT.md`
- `android/app/schemas/com.habiba.salonos.shared.database.SalonDatabase/3.json`
- `android/app/src/main/java/com/habiba/salonos/SalonOSApplication.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/di/AppContainer.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/domain/money/CurrencyCode.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/domain/money/MoneyMath.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/InMemorySyncQueue.kt`
- `android/app/src/main/java/com/habiba/salonos/payments/domain/posting/PaymentPostingModels.kt`
- `android/app/src/main/java/com/habiba/salonos/payments/domain/posting/PaymentPostingEngine.kt`
- `android/app/src/main/java/com/habiba/salonos/printer/receipt/ReceiptModels.kt`
- `android/app/src/main/java/com/habiba/salonos/printer/receipt/ReceiptGenerator.kt`
- `android/app/src/main/java/com/habiba/salonos/printer/receipt/ReceiptRenderer.kt`
- `android/app/src/main/java/com/habiba/salonos/printer/receipt/EscPosReceiptRenderer.kt`
- `android/app/src/test/java/com/habiba/salonos/shared/domain/money/MoneyTest.kt`
- `android/app/src/test/java/com/habiba/salonos/payments/domain/posting/PaymentPostingEngineTest.kt`
- `android/app/src/test/java/com/habiba/salonos/printer/receipt/EscPosReceiptRendererTest.kt`

## 5. Files Modified

Major modified areas:

- Android config: `android/app/build.gradle.kts`, `android/app/src/main/AndroidManifest.xml`
- Theme naming: `MainActivity.kt`, `shared/ui/theme/Theme.kt`, `values/themes.xml`
- Money, customer, invoice, payment, refund, ledger, cash drawer models/entities/mappers
- Room database, DAOs, indexes, foreign keys, migrations, schema export
- Printer ESC/POS builder/commands
- Customer mapper test enum references

## 6. Files Removed

- All Kotlin files ending in `''`
- `android/app/src/main/java/androidx/room/RoomAnnotations.kt`
- Stale customer family:
  - `customers/data/local/entity/CustomerEntity.kt`
  - `customers/data/local/dao/CustomerDao.kt`
- Stale legacy androidTest:
  - `android/app/src/androidTest/java/com/example/habibaprintersdk/ui/main/MainScreenTest.kt`

Pre-existing deleted old `core/` and `feature/pos/` files remain deleted in the working tree and were not restored.

## 7. Canonical Money Design

- Canonical model: `Money(amountMinor: Long, currency: CurrencyCode)`
- Business currency: `CurrencyCode.PKR`
- PKR scale: `0` decimal places, stored in integer minor units.
- Arithmetic rejects currency mismatch.
- Supported operations: plus, minus, multiply by quantity, compare, zero, negative/zero checks, percentage by basis points.
- Percentage rounding: `HALF_UP` to the nearest minor unit.
- Remaining `rg -n "\b(Double|Float)\b" app/src/main/java/com/habiba/salonos`: no matches.

## 8. Financial Posting Invariants

Added domain contracts:

- `PaymentPostingRequest`
- `PaymentPostingResult`
- `PaymentPostingBundle`
- `RefundPostingRequest`
- `AdvancePostingRequest`

Implemented validation for positive amounts, positive splits, split sum vs requested total, invoice balance overpayment rejection, currency mismatch, duplicate idempotency keys, valid invoice payment status, captured-payment refund requirement, cumulative refund limit, and positive advance deposits.

The payment repository no longer creates dummy ledger/history rows. It now requires a validated aggregate to contain those records.

## 9. Room Schema Version And Migration Path

- Room version: `3`
- Schema export: enabled
- Schema path: `android/app/schemas`
- Exported schema: `android/app/schemas/com.habiba.salonos.shared.database.SalonDatabase/3.json`
- Migration implemented: `MIGRATION_2_3`
- Recovery note: see `docs/DATABASE_VERSION_RECOVERY.md`

Historical version reconstruction is incomplete because prior schema JSON files were not exported.

## 10. Foreign Keys, Indexes, And Unique Constraints Added

Added indexes for branch/customer/date/status/sync/deleted/business-number lookup patterns across customers, appointments, invoices, payments, refunds, ledgers, and cash drawer sessions.

Added tenant-scoped unique constraints for:

- `branchId + invoiceNumber`
- `branchId + paymentNumber`
- `branchId + appointmentNumber`
- `branchId + refundNumber`
- `gatewayTransactionId`

Added `NO_ACTION` foreign keys for stable parent relationships:

- Invoice item/discount/tax/history to invoice
- Payment split/history to payment
- Refund to payment
- Refund item to refund
- Appointment service/staff/timeline/reminder to appointment

No `ServiceEntity` was added.

## 11. Receipt Boundary Changes

Added the minimum Receipt Engine v2 boundary:

`ReceiptSnapshot -> ReceiptGenerator -> immutable Receipt -> ReceiptRenderer/EscPosReceiptRenderer -> PrinterService/PrinterConnection`

The existing Bluetooth test-print path remains unchanged and still uses `PrinterService.printTestReceipt()`.

Default RPP02N/MP210 profile has cutter disabled.

## 12. Tests Added

Added JVM tests for:

- Money arithmetic, mismatch rejection, zero/negative checks, multiplication, percentage rounding, large values, decimal conversion
- Payment posting full/partial payment, split mismatch, overpayment, currency mismatch, duplicate key, refund within/exceeding limit, advance deposit
- Receipt renderer width, wrapping, partial-payment labels, duplicate marker, cutter-disabled profile

These tests were added but not confirmed passing because `testDebugUnitTest` hangs at unit-test Kotlin compilation.

## 13. Exact Commands Executed

- `git status --short`
- `git rev-parse --short HEAD`
- `git branch --show-current`
- `git switch -c phase-13-6-foundation-stabilization`
- `find android/app/src -type f -name "*''*" -print`
- duplicate comparison loop using `cmp` and `diff -u`
- `find android/app/src -type f -name "*''*" -delete`
- `./gradlew clean assembleDebug` (sandbox failed on `~/.gradle` lock)
- `./gradlew clean assembleDebug` (rerun with permission; interrupted after Kotlin compile hang)
- `./gradlew --stop`
- `./gradlew --no-daemon clean assembleDebug` (interrupted after Kotlin compile hang)
- `./gradlew --no-daemon testDebugUnitTest` (initial stale enum fixed later; subsequent runs hung at `compileDebugUnitTestKotlin`)
- `./gradlew --no-daemon assembleDebug`
- `./gradlew --no-daemon lintDebug`
- `./gradlew --no-daemon connectedDebugAndroidTest` (interrupted after silence/no completion)
- `rg -n "\b(Double|Float)\b" android/app/src/main/java/com/habiba/salonos`
- `rg -n "OnConflictStrategy\.REPLACE" android/app/src/main/java/com/habiba/salonos`
- `find android/app/src -type f -name "*''*" -print`
- `find android/app/src/main/java -path "*/androidx/room/*" -print`
- legacy-reference search for old package/theme names
- `git status --short`

## 14. Build/Test/Lint Results

- `./gradlew --no-daemon assembleDebug`: **PASS** (`BUILD SUCCESSFUL in 8s`)
- `./gradlew --no-daemon lintDebug`: **PASS** (`BUILD SUCCESSFUL in 1m 9s`)
- `./gradlew --no-daemon testDebugUnitTest`: **NOT PASSED**; repeatedly hangs at `:app:compileDebugUnitTestKotlin`, interrupted with exit code 130
- `./gradlew --no-daemon connectedDebugAndroidTest`: **NOT PASSED**; did not complete, interrupted with exit code 130

## 15. Remaining Blockers

- Unit tests do not complete in this environment.
- Instrumented tests and migration tests were not completed.
- `MIGRATION_2_3` is a defensive development migration from source-known version 2, but old non-exported schemas cannot be fully verified.
- No physical printer receipt was printed.
- No per-wave git commits were created because the starting worktree already contained broad uncommitted refactor state; committing wave-by-wave would have mixed pre-existing changes with Phase 13.6 edits.

## 16. Deferred Technical Debt

- Review and remove or archive `setup_domain.sh`, `refactor.sh`, and `refactor_core.sh` after confirming they are no longer needed.
- Replace in-memory sync queue with the Phase 14 persisted outbox/sync engine.
- Add persisted print job records in a later receipt/printing phase.
- Build full migration tests using Room testing utilities once the test compiler hang is resolved.
- Consider rebuilding `MIGRATION_2_3` as table-copy migrations if any development devices must preserve old version-2 data exactly.

## 17. Hardware Verification Status

- Vivo/device install was not run.
- Physical printer verification was not run.
- Bluetooth test-print code path was preserved in source, but no real receipt was printed.

## 18. Recommendation

**CONDITIONAL GO**

The local foundation now compiles and lint passes, and the most dangerous source-tree, money, Room, posting, receipt-boundary, and composition issues are materially improved. However, Phase 14 should not begin until `testDebugUnitTest` completes successfully and Room migration tests pass on an emulator/device.
