# Phase 16 Analytics and Reports

## 1. Executive summary

Phase 16 adds a read-only analytics foundation for SalonOS. The implementation reads local Room business data through `AnalyticsDao`, exposes report flows through `AnalyticsRepository`, provides focused use cases, adds pure Money-based aggregation logic, creates Material 3 placeholder report screens, and adds export interfaces.

No analytics code writes to invoices, payments, refunds, stock movements, ledgers, cash drawer sessions, receipts, or sync mutations.

## 2. Files created

- `android/app/src/main/java/com/habiba/salonos/analytics/domain/filter/ReportDateRange.kt`
- `android/app/src/main/java/com/habiba/salonos/analytics/domain/model/AnalyticsModels.kt`
- `android/app/src/main/java/com/habiba/salonos/analytics/domain/model/AnalyticsRows.kt`
- `android/app/src/main/java/com/habiba/salonos/analytics/domain/model/AnalyticsCalculator.kt`
- `android/app/src/main/java/com/habiba/salonos/analytics/domain/repository/AnalyticsRepository.kt`
- `android/app/src/main/java/com/habiba/salonos/analytics/domain/usecase/AnalyticsUseCases.kt`
- `android/app/src/main/java/com/habiba/salonos/analytics/data/local/dao/AnalyticsDao.kt`
- `android/app/src/main/java/com/habiba/salonos/analytics/data/repository/RoomAnalyticsRepository.kt`
- `android/app/src/main/java/com/habiba/salonos/analytics/presentation/**`
- `android/app/src/main/java/com/habiba/salonos/analytics/export/ReportExporter.kt`
- `android/app/src/test/java/com/habiba/salonos/analytics/domain/ReportDateRangeTest.kt`
- `android/app/src/test/java/com/habiba/salonos/analytics/domain/AnalyticsCalculatorTest.kt`
- `docs/PHASE_16_ANALYTICS_AND_REPORTS.md`

## 3. Files modified

- `android/app/src/main/java/com/habiba/salonos/shared/database/SalonDatabase.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/di/AppContainer.kt`
- `android/app/src/main/java/com/habiba/salonos/invoices/data/local/entity/InvoiceEntity.kt`
- `android/app/src/main/java/com/habiba/salonos/payments/data/local/entity/PaymentEntity.kt`
- `android/app/src/main/java/com/habiba/salonos/payments/data/local/entity/PaymentSplitEntity.kt`
- `android/app/src/main/java/com/habiba/salonos/payments/data/local/entity/RefundEntity.kt`
- `android/app/src/main/java/com/habiba/salonos/appointments/data/local/AppointmentEntity.kt`
- `android/app/src/main/java/com/habiba/salonos/customers/data/local/CustomerEntity.kt`
- `android/app/src/main/java/com/habiba/salonos/catalog/data/local/entity/StockMovementEntity.kt`

## 4. Architecture explanation

Analytics follows the requested read-only path:

Room business tables -> `AnalyticsDao` -> `RoomAnalyticsRepository` -> use cases -> Compose screens.

The UI does not query Room directly. Aggregation lives in `AnalyticsCalculator`, which keeps report rules testable without needing database fixtures.

## 5. Report models

Implemented domain models for:

- `DashboardSummary`
- `SalesReport`
- `PaymentReport`
- `AppointmentReport`
- `CustomerReport`
- `InventoryReport`
- `StaffReport`
- `CashDrawerReport`

Supporting models include top customers, top items, low stock rows, stock movement summaries, and blocked metrics.

## 6. Query strategy

`AnalyticsDao` uses read-only `SELECT` queries over existing tables. It fetches range-bounded rows for invoices, payments, refunds, appointments, invoice items, stock movements, catalog stock, customers, and cash drawer sessions.

Aggregation is done in Kotlin to keep partial and blocked metrics explicit.

## 7. Date range strategy

`ReportDateRange` supports:

- `TODAY`
- `YESTERDAY`
- `THIS_WEEK`
- `LAST_WEEK`
- `THIS_MONTH`
- `LAST_MONTH`
- `CUSTOM`

It exposes ISO date/time strings for Room text columns and epoch millis for payment/refund/cash drawer tables. Local device timezone is centralized and can later be replaced with branch timezone handling.

## 8. Financial reporting rules

- Paid sales use captured payments.
- Refunds reduce net sales.
- Void and cancelled invoices are excluded from sales totals.
- Outstanding balance uses pending and partially paid invoice remaining amounts.
- Receipt print success and Bluetooth state are not used as business activity.
- All money math uses canonical `Money`; no `Double` or `Float`.

## 9. Inventory reporting rules

Low stock and out-of-stock reports read catalog product rows. Stock movement reporting reads append-only stock movements. Wastage uses available movement unit cost. Stock value is marked partially blocked because a final valuation policy is not defined yet.

## 10. Staff reporting rules

Staff reporting groups appointment and invoice item rows by staff ID. Staff names and commission estimates are blocked because staff profile and full commission policy joins are not present yet.

## 11. Metrics implemented

Implemented:

- Dashboard sales, refunds, payments, invoice counts, customer counts, appointment counts, average ticket, top service/product names, low stock count
- Sales totals, payment method totals, sales by day, sales by item type, sales by staff ID
- Payment totals by method, refunds, split payment count, failed payment count
- Appointment counts by status, source, staff ID, hour, walk-ins, average completed duration
- Customer totals, new customers, returning customers, inactive customers, birthday customers, top customers
- Inventory product count, low stock, out of stock, movement summary, wastage, top selling products
- Cash drawer expected balance from opening balance, cash payments, and refunds

## 12. Metrics blocked and why

- Customer retention estimate: needs agreed cohort and repeat-visit definitions.
- Staff names: no staff profile table is present.
- Staff commission estimate: needs staff/catalog commission policy joins.
- Actual cash drawer closing balance and difference: cash drawer entity does not store counted closing balance yet.
- Catalog category sales: invoice items do not consistently reference catalog categories yet.
- Stock value estimate: currently uses available movement unit costs only; valuation policy is not final.

## 13. UI placeholders

Added simple Material 3 placeholder screens:

- `AnalyticsDashboardScreen`
- `SalesReportScreen`
- `PaymentReportScreen`
- `AppointmentReportScreen`
- `CustomerReportScreen`
- `InventoryReportScreen`
- `StaffReportScreen`
- `CashDrawerReportScreen`
- `ReportFilterBar`

Each screen uses loading, empty, and error-capable scaffolding with summary cards and rows. No charting dependency was added.

## 14. Export foundation

Added `ReportExporter<Report>` with:

- `exportToCsv(report)`
- `exportToPdf(report)`

No storage permissions, sharing intents, or full PDF implementation were added.

## 15. Tests added

Added tests for:

- Date range calculation
- Money aggregation
- Refund reducing net sales
- Void invoices excluded from sales
- Payment method totals
- Split payment count
- Appointment status counts
- No-show/cancelled not counted as completed
- Low-stock and wastage reporting
- Cash drawer expected balance
- Empty inputs returning zero summaries
- Blocked metric surfacing

## 16. Commands executed

- `./gradlew --stop`
- `./gradlew clean assembleDebug`
- `./gradlew testDebugUnitTest`
- `./gradlew lintDebug`
- `rg -n "\b(Double|Float)\b" app/src/main/java/com/habiba/salonos/analytics`
- `rg -n "insert|update|delete|upsert|SyncMutation" app/src/main/java/com/habiba/salonos/analytics`
- `git status --short`

## 17. Build/test/lint results

`./gradlew --stop` succeeded after sandbox escalation.

`./gradlew clean assembleDebug` succeeded in 35 seconds.

`./gradlew testDebugUnitTest` progressed through app compilation and KSP, then remained quiet at `:app:compileDebugUnitTestKotlin` for several minutes. It was interrupted with exit code 130, so unit tests are not marked passing.

`./gradlew lintDebug` succeeded in 47 seconds and wrote the HTML report to `android/app/build/reports/lint-results-debug.html`.

The `Double|Float` analytics scan returned no matches.

The analytics write/sync scan returned no matches.

`git status --short` shows a dirty worktree with many pre-existing changes plus the new analytics work.

Room schema `6.json` was generated.

## 18. Remaining technical debt

- Diagnose why debug unit test Kotlin compilation hangs while the app build and lint succeed.
- Add Room-backed analytics DAO tests once the test compile blocker is resolved.
- Add real ViewModels that collect use cases when navigation is ready for analytics screens.
- Add branch timezone support.
- Add staff profile and commission policy joins when staff management is available.
- Add final inventory valuation policy before treating stock value as accounting-grade.

## 19. Recommendation before Phase 17

CONDITIONAL GO.

The app builds, lint passes, analytics is read-only, static analytics scans are clean, and the foundation is implemented. Unit tests were added but could not be executed to completion because `:app:compileDebugUnitTestKotlin` hung. Proceed to Phase 17 only if that test-compile blocker is accepted as a known infrastructure issue or is resolved first.
