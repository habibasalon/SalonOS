# Phase 17.5 — Local MVP Wiring and Stability Gate

## 1. Executive summary

The Android app now starts on a local SalonOS dashboard and exposes a repository-backed offline workflow for customers, appointments, catalog services/products, invoices, payments, receipt preview, and Bluetooth printing. Payment plus invoice-balance mutation is atomic in Room. Receipt generation maps persisted invoice/payment values without recalculating them, and printing is a separate post-payment action.

The clean debug build, 67 JVM unit tests, and Android lint all pass. This gate was not manually exercised on an Android device because `adb devices -l` returned no connected devices. No Bluetooth hardware receipt was printed.

Phase 17.5 is functionally wired but is a **conditional gate**, not an unconditional production-completeness claim. A real-device happy-path smoke test remains required. Product inventory deduction across invoice/payment finalization is not yet an atomic checkout operation, so the verified recommended happy path uses a service catalog item. Appointment/invoice/payment live sync remains deferred.

## 2. Files created

- `shared/di/LocalAppIdentity.kt`
- `shared/navigation/HomeScreen.kt`
- `catalog/presentation/CatalogViewModel.kt`
- `catalog/presentation/CatalogMvpScreen.kt`
- `appointments/presentation/AppointmentMvpViewModel.kt`
- `printer/receipt/ReceiptSnapshotMapper.kt`
- `printer/receipt/ReceiptPreviewViewModel.kt`
- `printer/receipt/ReceiptPreviewScreen.kt`
- `customers/presentation/AddCustomerViewModelTest.kt`
- `catalog/presentation/CatalogViewModelTest.kt`
- `invoices/domain/MvpFinancialFlowTest.kt`
- `navigation/NavigationRoutesTest.kt`
- This report.

## 3. Files modified

- Navigation: `Screen.kt`, `AppNavGraph.kt`
- Dependency wiring: `AppContainer.kt`
- Customer UI: add identity wiring, list back navigation, detail/edit navigation
- Appointment UI: today list and create screen
- Invoice UI: create, list/select, and detail screens plus ViewModels
- Payment UI: receive and detail screens plus ViewModels
- Room financial posting: `InvoiceDao.kt`, `OfflineFirstInvoiceRepository.kt`, `PaymentRepository.kt`, `OfflineFirstPaymentRepository.kt`
- Bluetooth/printing: `BluetoothScreen.kt`, `BluetoothViewModel.kt`, `ConnectedPrinterScreen.kt`, `PrinterService.kt`
- Sync ordering: `SyncDao.kt`, `SyncProcessor.kt`, and `SyncEngineTest.kt`
- Receipt renderer regression test: `EscPosReceiptRendererTest.kt`

The worktree already contained extensive uncommitted Phase 13–17 changes before this phase. No unrelated changes were reverted or committed.

## 4. Navigation routes added

- Home
- Customers
- Add Customer
- Customer Detail
- Edit Customer
- Appointments
- Create Appointment
- Catalog Services
- Catalog Products
- Create Invoice
- Invoice Detail
- Receive Payment / unpaid invoice selector
- Payment Detail
- Receipt Preview
- Printer
- Connected Printer

## 5. Working local flows

- Customer list observes Room through `CustomerListViewModel` and `CustomerRepository`.
- Customer create/edit writes through `CustomerRepositoryImpl`; soft-delete remains repository-backed.
- Service and product lists observe Room through `CatalogViewModel` and `CatalogRepository`.
- Service/product creation uses canonical `Money`; initial product stock uses a validated stock movement rather than directly setting cached stock.
- Appointment creation selects a Room customer and service, then runs the existing double-booking validation before repository insert.
- Invoice creation selects a customer, optional appointment, and catalog item; the `InvoiceCalculationEngine` supplies persisted totals.
- Invoice detail displays stored subtotal/payment state.
- Full and partial payment posting validates splits and overpayment, inserts payment/split/history/ledger, and updates invoice paid/remaining/status in one Room transaction.
- Receipt preview maps existing invoice/payment records and clearly displays invoice total, received now, paid to date, and remaining balance.
- Receipt printing and the existing test print use the shared Bluetooth connection/printer service.

## 6. Still-placeholder or deferred screens

- Appointment calendar, appointment detail, and appointment edit remain foundation placeholders.
- Catalog categories, catalog item detail/edit, low-stock, and stock-movement management screens remain foundation placeholders.
- Invoice edit remains a placeholder; void/cancel is represented in the domain but has no MVP UI action.
- Payment list, refund, advance, and cash-drawer screens remain foundation placeholders and are not represented as complete.
- Analytics report screens remain outside this local MVP gate.
- The customer detail “recent invoices” and “upcoming appointments” cards remain informational placeholders.

## 7. Financial behavior verified

- Money remains integer-minor-unit `Money`; the required source audit found no `Double` or `Float` use under the app package.
- Catalog-to-invoice item mapping and invoice totals are unit tested.
- Full payment produces paid state; partial payment produces remaining balance; overpayment is rejected.
- Payment persistence and invoice balance/status update are atomic.
- Printer outcome is not an input to payment posting.
- Refund and advance screens are explicitly not claimed as working.

Known boundary: tracked product stock deduction is not currently part of the atomic payment transaction. Product creation and initial stock movement are safe, but a product checkout should not be considered inventory-complete until the checkout/stock transaction boundary is designed.

## 8. Receipt and print behavior verified

- `ReceiptSnapshotMapper` copies stored invoice/payment totals without financial arithmetic.
- Partial-payment labels and values are unit tested.
- Printer failure leaves an already captured payment unchanged in the unit test.
- `PrinterService.printTestReceipt()` is preserved.
- Shared Bluetooth connection objects now survive navigation between printer-related destinations.
- No hardware print was performed; hardware reliability is unverified.

## 9. Sync boundary status

- No live Supabase sync was added.
- Customer create/update/delete continues to enqueue non-empty, versioned outbox payloads inside the Room transaction.
- Catalog create/update/archive/stock movement continues to enqueue catalog outbox payloads inside the Room transaction.
- Idempotent dependency ordering in `SyncProcessor` was repaired and tested.
- Appointment, invoice, and payment repositories do not yet enqueue the Room outbox and remain explicitly deferred for sync readiness.

## 10. Tests added or repaired

- Customer create through ViewModel → repository
- Catalog service create with canonical money
- Catalog service → invoice item compatibility
- Invoice total calculation
- Receipt snapshot mapping
- Printer failure independent from captured payment
- Navigation route construction
- Existing full-payment, partial-payment, split mismatch, currency mismatch, duplicate-key, and overpayment tests retained
- Receipt cut-command assertion repaired
- Sync dependency-group ordering repaired

Final JVM result: **67 tests, 0 failures**.

## 11. Commands executed

```text
cd android
./gradlew --stop
./gradlew --no-daemon --no-configuration-cache -Pkotlin.compiler.execution.strategy=in-process clean assembleDebug testDebugUnitTest lintDebug
rg -n "\b(Double|Float)\b" app/src/main/java/com/habiba/salonos
rg -n "TODO|placeholder|fake|sample" app/src/main/java/com/habiba/salonos
adb devices
adb devices -l
git status --short
```

Separate compile, test, clean assemble, and lint iterations were also run while repairing failures. Some default daemon runs stalled or could not reconnect under JDK 25; the final isolated no-configuration-cache/in-process invocation completed successfully.

## 12. Build, test, and lint results

- `clean assembleDebug`: PASS
- Debug APK: `android/app/build/outputs/apk/debug/app-debug.apk` (approximately 23 MB)
- `testDebugUnitTest`: PASS — 67 tests, 0 failures
- `lintDebug`: PASS — 0 errors; warnings remain for dependency updates, three modifier-order suggestions, redundant v26 resource configuration, unused legacy resources, and two KTX suggestions
- Money audit: no `Double` or `Float` matches
- Placeholder audit: four matches, all documented above or UI hint/comment uses
- Release assembly/signing: not run or modified

## 13. Remaining blockers

1. Run the complete service happy path on a real Android device and confirm Room data survives process restart.
2. Connect the target Bluetooth printer and physically print both a test receipt and a partial/full payment receipt.
3. Define and implement an atomic tracked-product checkout/stock movement boundary before calling product sales inventory-safe.
4. Add outbox enqueue behavior for appointment, invoice, and payment aggregates before enabling sync for those modules.
5. Decide whether appointment status actions and invoice void/cancel actions belong in Phase 18; domain enums exist but the MVP UI does not expose those transitions.

## 14. Recommendation before Phase 18

**CONDITIONAL GO**

Phase 18 may start for work that does not assume verified hardware printing, product inventory checkout, or live sync. Before treating the local MVP as field-ready, complete the real-device service-flow and Bluetooth print smoke test. Do not begin production product checkout or sync rollout until the two transaction/outbox boundaries above are resolved.
