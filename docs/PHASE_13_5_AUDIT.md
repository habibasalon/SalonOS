# Phase 13.5 — SalonOS Full Architecture, Build, and Regression Audit

Audit date: 2026-07-12  
Repository: `/Users/ahadqazi/Desktop/Habiba Salon/SalonOS`  
Android project: `/Users/ahadqazi/Desktop/Habiba Salon/SalonOS/android`  
Scope rule observed: no production source, dependency version, signing configuration, or migration was changed. This report is the only authored file.

## 1. Executive summary

SalonOS has a compilable debug application and recognizable feature-first package structure, but the repository is not a stable financial/offline-first foundation for Phase 14. The only wired runtime flow is Bluetooth discovery, connection, and test printing. Customer code is substantially implemented but is not reachable from navigation. Appointment, invoice, payment, Supabase, and sync code range from partially implemented to scaffold-only.

The most serious findings are:

1. **CRITICAL — financial values use `Double` throughout payments, refunds, splits, ledgers, cash drawer, customer balance, tax rate, and remote DTOs.** Exact floating-point equality is also used in payment validation.
2. **CRITICAL — payment correctness is not tied to invoice correctness.** `PaymentEngine` validates the split total against the same computed split total; it never receives or checks an invoice balance. Saving a payment does not atomically update an invoice, customer credit, refund capacity, or cash drawer.
3. **CRITICAL — Room schema evolution is unsafe.** Database version is 2, no migrations/database builder/schema exports were found, `exportSchema=false`, and there are no migration tests. Existing installations cannot be shown to upgrade safely.
4. **CRITICAL — core relational integrity is absent.** Entities define no foreign keys or indexes; business identifiers have no unique constraints; financial child/event rows can be orphaned or replaced.
5. **HIGH — unit tests do not compile.** `:app:compileDebugUnitTestKotlin` fails on stale enum names, so zero unit tests execute.
6. **HIGH — the sync queue is only an interface/data class.** It has no Room entity/DAO/implementation, persistence, WorkManager worker, real payloads, idempotency key, dependency order, priority, watermark, or organization ownership.
7. **HIGH — Receipt Engine v2 is not a distinct domain engine.** `ReceiptBuilder` directly consumes `InvoiceAggregate` and emits ESC/POS bytes. There is no immutable receipt model, receipt/copy type, print-job persistence, refund/advance receipt, duplicate marking, or retry state machine.
8. **HIGH — repository hygiene is poor.** Numerous exact source duplicates suffixed `''`, duplicate customer entity/DAO packages, an in-source `androidx.room` annotation shim, stale printer-SDK names, refactor scripts, and a dirty worktree make provenance and future refactors risky.

Hardware behavior was **not** verified in this audit. Code structure supports Bluetooth Classic SPP test printing, but no device test or recorded regression evidence was present for RPP02N/MP210.

## 2. Repository inventory and architecture

### Root and modules

| Area | Observed |
|---|---|
| Root | `.git`, `.idea`, `.vscode`, `android`, `docs`, `screens`, three refactor scripts |
| Android modules | One module only: `:app` |
| Build files | `android/settings.gradle.kts`, root/app `build.gradle.kts`, `gradle.properties`, version catalog, wrapper |
| Source packages | `appointments`, `bluetooth`, `customers`, `invoices`, `payments`, `printer`, `shared`, `sync` |
| Documentation | Architecture, API, canonical model, DB schema, design, navigation, roadmap, product vision, consolidated Markdown/PDF |
| Tests | Two JVM customer tests; one Android UI test in legacy `com.example.habibaprintersdk` package |
| Design artifacts | HTML/PNG printer-flow mockups under `screens/` |

### Generated, obsolete, inconsistent, or suspicious files

- Dozens of Kotlin files have exact-looking sibling names ending in `''`; these are not normal generated outputs and create misleading duplicate source inventory.
- `MainActivity.kt''` and duplicated Bluetooth/printer/shared files are remnants of a refactor or copy operation.
- Customer has two DAO/entity families: `customers.data.local.*` and `customers.data.local.dao/entity.*`; the database registers the former.
- `app/src/main/java/androidx/room/RoomAnnotations.kt` shadows the AndroidX namespace with incomplete annotation declarations. It is currently excluded from the successful compiled path by resolution behavior but is dangerous and obsolete.
- Legacy naming remains in `Theme.HabibaPrinterSDK`, `HabibaPrinterSDKTheme`, the Android UI test package, and comments.
- `salonos-release.jks` is committed inside the app module. Passwords are placeholders, but committing a private signing key is a release-security risk and its provenance must be checked.
- `setup_domain.sh`, `refactor.sh`, `refactor_core.sh`, and `refactor_packages.sh` appear to be one-off migration tooling.
- Existing worktree changes were present before the audit (modified, deleted, and many untracked production files). They were preserved.

### Architecture characterization

| Pattern | Assessment |
|---|---|
| Feature-first | **Partially implemented.** Packages are feature-first, but everything resides in one Gradle module and shared/printer boundaries are porous. |
| Clean Architecture | **Partial/scaffold.** Domain/repository/data/presentation layers exist, but many use cases/ViewModels are empty, data details leak, and receipt formatting consumes invoice domain directly. |
| MVVM/UDF | **Verified only for printer flow and customer scaffolding.** Bluetooth uses ViewModel/StateFlow/lifecycle collection; most invoice/payment ViewModels are empty. |
| Repository pattern | **Implemented but incomplete.** Customer/appointment/invoice/payment interfaces and local implementations exist; invoice aggregates are deliberately returned incomplete in list flows. |
| Offline-first | **Claimed, not complete.** Local entities and sync fields exist, but sync queue persistence/remote orchestration are missing and payment repository does not enqueue mutations. |

## 3. Current build status

| Command | Result | Evidence summary |
|---|---|---|
| `./gradlew clean assembleDebug` | **PASS** | `BUILD SUCCESSFUL in 13s`; 40 actionable tasks (16 executed, 24 cached). No Kotlin, KSP, Room, Supabase/Ktor, or serialization errors. |
| `./gradlew testDebugUnitTest` | **FAIL** | Initial run wedged during `compileDebugUnitTestKotlin` and was interrupted. Clean retry with `--no-daemon` failed at `:app:compileDebugUnitTestKotlin`: unresolved `CustomerStatus.ACTIVE` (line 41) and `SyncStatus.SYNCED` (lines 42, 57) in `CustomerMapperTest.kt`. No tests ran. |
| `./gradlew lintDebug` | **PASS** | Clean `--no-daemon` retry: `BUILD SUCCESSFUL in 52s`; 0 errors, 28 warnings. |

The first build attempt failed before Gradle started because sandboxing denied the wrapper lock under `~/.gradle`; rerunning with approved cache access succeeded. One lint attempt also failed to connect to a daemon after the interrupted test run; stopping/retrying without a persistent daemon succeeded. These were environmental/daemon failures, separate from source results.

Important warnings: Java native-access deprecation; SDK XML version 4 read by tools supporting up to version 3; `libandroidx.graphics.path.so` could not be stripped in debug; lint reports dependency-update availability (versions intentionally unchanged), obsolete v26 resource qualifiers, three unused resources, and two SharedPreferences KTX suggestions.

## 4. Module completion matrix

| Module/area | Status | Evidence |
|---|---|---|
| App shell/navigation | **Implemented but narrow** | Navigation contains only Bluetooth and connected-printer destinations. |
| Bluetooth discovery | **Implemented, untested on hardware** | `callbackFlow`, receiver registration, `awaitClose`, permission checks, deduplication in repository. |
| Bluetooth connection | **Implemented, untested on hardware** | SPP socket on IO dispatcher with nominal timeout and cleanup. Blocking `connect()` cancellation is not guaranteed to close the local socket. |
| ESC/POS/test print | **Implemented, untested in this audit** | Isolated connection interface and service; success means bytes written/flushed, not paper output. |
| Customer | **Implemented but not integrated** | Entity/DAO/repository/validation/screens/ViewModels exist; not in navigation; tests fail to compile. |
| Appointment | **Partial** | Domain, Room aggregate, validation, repository, and screens exist; presentation screens are not wired and have no ViewModels. |
| Invoice | **Partial/scaffold** | Models, Room, calculation engine, repository exist; ViewModels are comment-only and screens are not wired. |
| Payment | **Placeholder/risky** | Models/entities/basic engine/repository exist, but unsafe money types, empty UI ViewModels, incomplete refunds/advances/drawer, no invoice transaction. |
| Receipt v2 | **Partial, not production-ready** | Formatter and ESC/POS builder exist; no receipt domain model/state/types/jobs. |
| Supabase | **Foundation only** | Dependencies/client/session manager/DTO data sources compile; no runtime initialization or end-to-end repository integration found. |
| Sync | **Scaffold only** | Interfaces and `SyncJob` data class only; no persisted queue or worker. |

## 5. Critical blockers and high-priority issues

### Critical blockers

1. Replace every financial `Double` with a canonical fixed-scale money representation across domain, Room, serialization, and remote schema.
2. Design and enforce atomic payment posting: validate against authoritative invoice balance, insert immutable payment/splits/ledger/history, update invoice derived state, and create credit/change entries inside one transaction.
3. Add explicit Room migrations from every shipped version, enable schema export, and add migration tests before changing schema for sync.
4. Add foreign keys, indexes, and unique constraints for invoice/payment numbers, child relationships, tenant ownership, and idempotency identifiers.

### High-priority issues

- Repair the test source so the test task compiles; then establish meaningful financial, database, and receipt coverage.
- Define refund rules and append-only posting. There is no check that refunds reference a captured payment or do not exceed captured-minus-refunded value.
- Persist a real sync mutation queue and payload. Invoice enqueues `{}`; customer/appointment behavior is inconsistent; payment enqueues nothing.
- Normalize IDs/timestamps/tenant fields. The code mixes `UUID` and `String`, `LocalDateTime` and epoch `Long`, `branchId` and `organization_id`, and lacks a universal organization owner/version contract.
- Separate receipt domain generation, ESC/POS rendering, print transport, and persisted print-job state.
- Remove repository duplication/namespace shim only in a dedicated cleanup after confirming which dirty-worktree files are canonical.

## 6. Financial integrity findings

| Severity | Finding |
|---|---|
| **CRITICAL** | Payment, split, refund, refund item, customer-balance ledger, transaction ledger, cash drawer, customer spend/balance, and remote payment/invoice totals use `Double`. |
| **CRITICAL** | `PaymentValidator.validatePaymentSplits(splits, expectedTotal)` is called with `expectedTotal = splits.sumOf`, making the equality check tautological; it does not validate invoice balance. |
| **CRITICAL** | Payment persistence is not atomic with invoice paid/remaining/status updates, customer credit, or cash drawer movement. Remaining balance can diverge from captured payments. |
| **CRITICAL** | Refund ceiling, captured-state requirement, cumulative-refund check, and invoice/customer-ledger reconciliation are missing. |
| **HIGH** | `Money` calls `amount.setScale(...)` in `init` but discards the returned immutable `BigDecimal`; the stored amount is therefore not normalized to currency scale. |
| **HIGH** | Default `Money` currency is USD while `PaymentEngine` hardcodes PKR, creating cross-module currency mismatch risk. |
| **HIGH** | Invoice tax rate uses `Double`; discount type is stored but calculation treats every invoice discount as an absolute amount and trusts precomputed tax amounts. |
| **HIGH** | Invoice `paidAmount` is mutable stored state rather than derived/transactionally reconciled from successful append-only payment/refund events. |
| **HIGH** | `OnConflictStrategy.REPLACE` is used for payments, histories, ledgers, refunds, and invoice children, allowing purportedly immutable financial/audit rows to be overwritten. |
| **HIGH** | Repository invents a “dummy” ledger entry and default history at save time, rather than persisting an engine-authorized posting bundle. Re-saving can create duplicate ledger events. |
| **HIGH** | No unique offline/idempotency/gateway-transaction constraints prevent duplicate processing. |
| **MEDIUM** | `CAPTURED` is assumed immediately for any offline payment method; card reference requirement is an empty branch. |
| **MEDIUM** | Payment states include domain enums, but no verified transition engine distinguishes cancel/void/refund semantics or prohibits invalid mutation. |
| **MEDIUM** | Cash drawer stores opening balance but has no session uniqueness/open-session rule or derived closing expected value from ledger events. |
| **MEDIUM** | Actor/device/branch/version fields are inconsistent across invoice, payment, splits, histories, refund items, and sync records. |
| **LOW** | Many future payment fields have no owning workflow and increase persistence/sync ambiguity. |

Partial and split payments are represented structurally, but are not correct end-to-end. Advances have a generic ledger type but no posting/application engine. Refunds are rows, not a verified immutable business process. Idempotency could be added, but current models lack a durable key and unique constraint.

## 7. Database findings

- `SalonDatabase` version is 2 with 20 registered entities and four DAOs; `exportSchema=false`.
- No migration objects, `addMigrations`, database builder, destructive-fallback declaration, schema JSON directory, or migration test was found. Absence of a builder means runtime database construction is itself not wired in the inspected app.
- No entity declares `foreignKeys` or `indices`. Relations use convention only, so orphaned appointment detail, invoice child, payment split/history, refund item, and ledger rows are possible.
- No unique constraints protect invoice number, payment number, refund number, gateway transaction, or tenant-scoped business identity.
- UUID persistence is available through converters for older feature entities; payment uses raw `String`, causing schema inconsistency.
- Money is stored as decimal strings in invoice entities, `String` price in appointment services, and `Double` in customers/payments. This is schema drift, not a canonical strategy.
- Soft delete exists for customer/appointment/invoice/payment records but not consistently for child/event rows. Appointment soft delete writes status literal `'Deleted'`, while other DAO queries compare that literal against enum persistence; this is brittle and must be verified against the actual enum name.
- Invoice aggregate save performs multiple DAO calls without `@Transaction`, so partial aggregates can be committed. Customer local write plus sync enqueue and invoice write plus sync enqueue are not atomic with queue insertion.
- `PaymentDao.processPaymentWithSplitsAndHistory` is transactional, but accepts only one history row and a repository-invented ledger row; refunds, credits, drawer movement, and invoice update are outside it.
- `REPLACE` can delete/reinsert parent rows under SQLite semantics and is unsuitable for immutable financial/audit events.
- The canonical docs describe broader organization/branch/sync concepts than Room implements; remote DTOs are much smaller than Room/domain entities, so lossless sync is not possible.
- No receipt/print-job or sync-queue table is registered.

Operations requiring Room transactions include: invoice aggregate create/update/delete plus history and sync mutation; appointment aggregate plus mutation; customer write plus mutation; payment posting plus splits/history/ledger/invoice/credit/drawer/mutation; refund plus items/ledger/invoice-credit/mutation; advance deposit/application; and print-job attempt state transitions.

## 8. Receipt Engine v2 and printer regression findings

### Receipt

- UI independence: **yes**; receipt code does not import Compose.
- Calculation independence: **partial**; it does not recalculate totals, but directly consumes mutable `InvoiceAggregate` totals.
- Immutable receipt domain input: **no**; no receipt model exists.
- Bluetooth isolation: **yes** in `ReceiptBuilder`; ESC/POS dependency remains direct.
- Renderer/domain isolation: **no**; builder simultaneously maps invoice data and renders ESC/POS bytes.
- Width: fixed global 32 characters. It approximates 58 mm but is not configurable per printer/profile.
- Wrapping: long text is truncated, not wrapped. `twoColumn` can compute a negative `take()` count if the right column alone is too long. Multi-byte/code-page display width is not handled.
- Alignment: deterministic only for ASCII/Kotlin character counts; not for printer glyph widths or non-ASCII encodings.
- Receipt types/copies/partial/advance/refund/reprint: **missing**. Invoice receipt shows Total/Paid/Remaining but not “payment received” separately from total paid to date.
- Print jobs: **missing**. UI has a transient `IDLE/PRINTING/SUCCESS` state and a two-second success timer; no durable attempts, retry, error history, or duplicate-copy marker exists.
- Financial/print separation: service returns success after socket write/flush. No payment flow currently depends on it, which is good, but there is no explicit persisted boundary.

Conclusion: formatter and test-print path are useful foundations; Receipt Engine v2 is **not production-ready**.

### Printer

- `PrinterConnection` hides the output stream; no stream is exposed publicly.
- `PrinterService` performs writes on `Dispatchers.IO` and maps no-connection, timeout, IO, and generic exceptions.
- Connection manager cancels discovery, closes the current socket on disconnect, and writes/flushes on IO.
- Risk: a newly created local socket is not assigned to `currentSocket` until after `connect()` returns. `withTimeout` cannot reliably interrupt a blocking `BluetoothSocket.connect`; timeout cleanup calls `disconnect()` but may not close that local socket, creating a leak/hang risk.
- Receiver lifecycle is generally correct through `awaitClose`; `unregisterReceiver` is not guarded against an externally unregistered receiver/context teardown edge case.
- No unbounded retry loop or duplicate write was found.
- Socket `isConnected` can be stale; write failure is the effective disconnect signal.
- ESC/POS text uses default UTF-8 encoding, while many thermal printers expect configured code pages. Non-ASCII Urdu/salon/customer text is not safe.
- Builder emits a cut command; capability negotiation/profile control was not found, so cutterless RPP02N/MP210-class devices may receive unsupported bytes.
- A successful write is not confirmed physical print success.
- Existing Android UI test targets legacy package names and does not verify printer transport.

No claim can be made that the prior RPP02N/MP210 behavior is regression-free without a hardware test record.

## 9. Module boundaries, coroutines, and lifecycle

- Intended dependency layers are visible but not consistently complete.
- Bluetooth ViewModel manually constructs manager/repositories/connection/service/logger in a factory, creating an Activity-context-driven dependency graph. Printer flow is tightly assembled in presentation code.
- Receipt depends on invoice domain and ESC/POS simultaneously; there is no `Invoice/Payment -> ReceiptGenerator -> ReceiptModel -> Renderer` chain.
- Payment does not depend on printer, and appointment does not depend on printer: **verified positive boundary**.
- No UI-to-DAO or UI-to-Supabase direct access was found.
- Domain money models do not import Android; Bluetooth domain is also platform-neutral.
- Bluetooth discovery uses `callbackFlow`/`awaitClose`; screens use `collectAsStateWithLifecycle`; ViewModel operations use `viewModelScope`.
- Repositories use `withContext(IO)` rather than owning long-lived scopes, which is appropriate, but many DAO methods are blocking rather than `suspend`.
- Invoice/payment race prevention is absent; there are no compare-and-set/version checks or authoritative transaction around balance changes.
- WorkManager is not a dependency and `SyncWorker` is only an interface.

## 10. Supabase readiness and security

### Supabase readiness

- Supabase 3.1.2 BOM/Auth/PostgREST, Ktor 3.1.1 CIO, and serialization dependencies resolve and compile.
- Client initialization syntax matches the installed API sufficiently to compile; initialization is not called from `MainActivity` or an application class.
- BuildConfig reads `local.properties`, falling back to `PLACEHOLDER_URL`/`PLACEHOLDER_KEY`; runtime validation is absent.
- No live connection was attempted. No real credential was found in inspected source/build files.
- Session persistence uses plaintext private SharedPreferences, not encrypted storage. Auto-refresh/load are enabled if the client is initialized.
- Remote data sources compile but are not integrated into feature repositories; customer deletes are hard deletes remotely while local architecture expects tombstones.
- DTOs omit most local fields, audit metadata, versions, deletion timestamps, and idempotency data. Customer filters by organization; invoice/appointment filter by branch; payment insert has neither explicit tenant field in its minimal DTO nor demonstrated RLS guard.
- RLS, organization/branch authorization, Realtime subscriptions, pull watermark, and conflict/version semantics are unimplemented assumptions.

### Security/data protection

| Severity | Finding |
|---|---|
| **HIGH** | Release keystore is committed; determine whether it is real, rotate if exposed, and move signing material out of version control. |
| **HIGH** | Supabase access/refresh session is stored unencrypted in SharedPreferences. |
| **HIGH** | `allowBackup=true`; backup/data-extraction rule files are not referenced and contain no exclusions, so database, customer PII, and session preferences may be backed up. |
| **HIGH** | No demonstrated RLS or employee permission/role enforcement for financial/customer operations. |
| **MEDIUM** | Payment split persists `gatewayResponse`, reference, approval code, terminal, and transaction identifiers without an allowlist/redaction/encryption policy. |
| **MEDIUM** | Debug logger can include exception details; no structured sensitive-data redaction policy was found. |
| **MEDIUM** | MainActivity is exported as required for launcher; no other exported components exist. |
| **MEDIUM** | No screenshot/privacy controls exist for customer/payment screens. |
| **LOW** | Release minification is disabled; release signing placeholders make release readiness poor, but release was not built as instructed. |

## 11. Sync readiness findings

| Requirement | Status |
|---|---|
| Client UUIDs | Partial: UUIDs/strings generated locally |
| created/updated/deleted | Inconsistent across entities |
| Entity version/sync state | Partial; missing on several children and invoice version |
| Device/branch/organization | Inconsistent; organization largely absent locally |
| Pending mutation queue | Interface/data class only; no persistence |
| Operation/priority/retry/error | Operation/retry/error fields scaffolded; no priority implementation |
| Idempotency key/dependency ordering | Missing |
| Tombstones | Partial local soft deletes; remote customer hard delete |
| Append-only financial events | Not enforced; `REPLACE` permits mutation |
| Serializable payload | Missing; invoice enqueues literal `{}` |
| Pull cursor/watermark | Missing |
| Conflict/version policy | Placeholder interface only |

**Phase 14 blockers:** canonical tenant identity; canonical IDs/timestamps/money; safe Room migrations; persistent mutation/outbox table; transactionally coupled local write plus outbox insert; complete serialization schema; idempotency/uniqueness; dependency order; tombstones; append-only finance rules; RLS contract; pull watermark and conflict policy; and passing tests.

## 12. UI and navigation audit

| Screen family | Assessment |
|---|---|
| Printer/Bluetooth | Wired and functionally implemented in code; physical behavior unverified. Has loading/error-ish states and lifecycle collection. Connected screen is 605 lines and uses hardcoded UI strings. |
| Customer | Add/list/detail/edit screens and ViewModels exist, but none are navigation destinations. Repository injection/bootstrap was not found. |
| Appointment | Calendar/today/create/detail/edit files exist but are not navigation destinations and lack presentation ViewModels/state wiring. |
| Invoice | Create/detail/edit/list screens are tiny scaffolds; ViewModels contain comments only; not navigable. |
| Payment | Receive/list/detail/refund/advance/cash-drawer screens and empty placeholder ViewModels; not navigable. |
| Receipt preview | Design artifact exists under `screens`, but no app destination/production Compose receipt preview was found. |

Most strings are hardcoded in Compose rather than resources. Accessibility descriptions exist for primary navigation actions but many decorative/status elements rely on color/text without a verified semantics/test strategy. Customer screens contain some empty/error handling, but feature-wide loading/error/empty coverage is not demonstrated. The duplicate `''` Bluetooth/printer files double apparent oversized-file debt; canonical `ConnectedPrinterScreen.kt` exceeds 300 lines.

## 13. Test coverage matrix

Because test compilation fails, no test is “present and passing” in the mandated run.

| Expected test | Status |
|---|---|
| Customer validation | **Present but not executed**; task compilation is blocked by another test |
| Customer DAO/repository | **Missing** |
| Customer mapper | **Present but failing to compile** (stale enums) |
| Appointment overlap detection | **Missing** |
| Appointment validation | **Missing** |
| Invoice calculation engine | **Missing** |
| Invoice status transitions | **Missing** |
| Payment split validation | **Missing** |
| Partial-payment calculations | **Missing / not correct enough to test end-to-end** |
| Advance application | **Missing / not testable yet** |
| Refund limits | **Missing / not testable yet** |
| Money rounding | **Missing** |
| Receipt formatter | **Missing** |
| Receipt generator mapping | **Missing / generator model absent** |
| 58 mm line wrapping | **Missing; wrapping implementation absent** |
| Print result/error handling | **Missing** |
| Database migrations | **Missing / migrations absent** |

The sole Android test uses legacy package `com.example.habibaprintersdk` and was not run by `testDebugUnitTest`; no mandated connected-device test was requested or executed.

## 14. Technical debt register

| Severity | Debt |
|---|---|
| **CRITICAL** | Unsafe financial numeric types and non-atomic accounting model |
| **CRITICAL** | No migration history/schema exports for database v2 |
| **HIGH** | Duplicate `''` source tree and duplicate customer model/DAO families |
| **HIGH** | In-source `androidx.room` annotation shim |
| **HIGH** | Empty invoice/payment ViewModels and scaffold screens presented as completed modules |
| **HIGH** | Manual Activity-based dependency graph; no application-scoped composition/DI for database, repositories, Supabase, sync |
| **HIGH** | Sync and receipt/print-job abstractions are placeholders without storage/state |
| **HIGH** | Tests do not compile |
| **MEDIUM** | `ConnectedPrinterScreen.kt` >300 lines; duplicated version compounds maintenance risk |
| **MEDIUM** | Duplicate/inconsistent enums, IDs, timestamps, sync status representations, and result wrappers (`kotlin.Result` vs shared `Result`) |
| **MEDIUM** | Legacy printer-SDK package/theme naming and obsolete refactor scripts |
| **MEDIUM** | Hardcoded strings and assumptions (PKR/USD, 32 columns, printer capabilities) |
| **MEDIUM** | Many unowned “future-proof” payment fields |
| **LOW** | Unused resource warnings and stale comments |

No production file above 300 lines was found outside the canonical and duplicated printer/Bluetooth UI files. `SALON_OS_DOCS.md` and design documentation are large but are not god classes.

## 15. Recommended fixes in exact priority order

1. Freeze feature expansion and define one canonical `Money` representation (prefer integer minor units or normalized decimal string) with explicit PKR scale/rounding; migrate all financial domain/entity/DTO fields and test boundaries.
2. Specify the accounting invariants and implement one atomic payment/refund/advance posting contract tied to authoritative invoice/customer/drawer/ledger state; prohibit replacement of immutable events.
3. Establish a canonical Room schema: foreign keys, indexes, unique constraints, tenant fields, versions, timestamps, tombstones, and append-only event tables.
4. Recover and document database version history; enable schema export; implement and test explicit migrations from every shipped version. Do not use destructive fallback.
5. Repair test compilation and add high-value invariant tests for money, invoice totals/status, split/partial payment, advances, refunds, transaction rollback, and duplicate/idempotent posting.
6. Resolve the dirty refactor safely: identify canonical sources, remove `''` duplicates and the AndroidX shim, consolidate customer DAO/entity packages, and remove legacy printer-SDK naming in a reviewed cleanup change.
7. Implement a transactional Room outbox/sync queue with real serialized payloads, idempotency keys, dependencies, priority, bounded retry/backoff, errors, and mutation uniqueness.
8. Define Supabase schema/RLS for organization and branch isolation; align DTOs losslessly with local records and implement soft-delete/version/conflict contracts. Validate configuration before client creation and secure session storage.
9. Split Receipt V2 into immutable receipt model, pure generator, width/code-page-aware ESC/POS renderer, transport service, and durable print-job attempts. Add invoice-payment, advance, refund, customer/merchant, reprint/duplicate cases.
10. Harden Bluetooth connection cancellation/socket ownership and printer profiles (characters per line, code page, cutter capability), then execute and record RPP02N/MP210 regression tests.
11. Add application-scoped dependency composition/DI and wire database/repositories/Supabase safely; avoid Activity force-casts and factory construction inside Compose.
12. Wire customer, appointment, invoice, payment, and receipt screens only after their workflows expose real state/actions; add loading/error/empty/accessibility/string-resource coverage.
13. Configure backup exclusions, signing-key management, sensitive logging/redaction, gateway-field handling, and release hardening.
14. Re-run `clean assembleDebug`, `testDebugUnitTest`, `lintDebug`, database migration tests, and targeted device tests as release gates.

## 16. Go/No-Go recommendation

The debug APK compiling is useful but insufficient. Financial correctness, schema evolution, relational integrity, test execution, persisted outbox semantics, and tenant/RLS contracts are prerequisites for a safe sync engine. Building Phase 14 on the present models would synchronize ambiguous and potentially inconsistent financial data and make later migrations more dangerous.

**NO-GO — Foundation is not stable enough**

## 17. Exact commands executed and summarized outputs

Executed from the repository root unless a directory is stated:

```text
sed -n '1,240p' <attached pasted-text.txt>
sed -n '241,520p' <attached pasted-text.txt>
  Read the complete audit brief.

pwd; rg --files ...; find ...; git status --short; wc -l ...
  Inventoried repository, dirty worktree, duplicates, packages, tests, and large files.

cd android && ./gradlew clean assembleDebug
  First attempt: sandbox denied ~/.gradle wrapper lock (environmental).
  Approved retry: BUILD SUCCESSFUL in 13s; 40 tasks; debug APK assembled.

cd android && ./gradlew testDebugUnitTest
  Initial daemon run stalled at compileDebugUnitTestKotlin and was interrupted.

cd android && ./gradlew --stop
  Reported no Gradle daemons running after the wedged client was interrupted.

cd android && ./gradlew --no-daemon testDebugUnitTest
  BUILD FAILED in 7s at :app:compileDebugUnitTestKotlin.
  Unresolved CustomerStatus.ACTIVE and SyncStatus.SYNCED in CustomerMapperTest.kt.

cd android && ./gradlew lintDebug
  First attempt could not connect to a daemon following the interrupted test (environmental).

cd android && ./gradlew --no-daemon lintDebug
  BUILD SUCCESSFUL in 52s; 0 errors, 28 warnings; HTML/XML/text reports generated.

rg/sed loops over Gradle, manifest, database, converters, money, entities, DAOs,
repositories, engines, receipt/printer/Bluetooth, navigation, ViewModels, Supabase,
remote DTO/data sources, sync scaffolds, tests, backup rules, and documentation.
  Read-only implementation audit; findings summarized in this document.
```
