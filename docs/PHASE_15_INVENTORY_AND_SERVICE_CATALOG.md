# Phase 15 Inventory and Service Catalog

## 1. Executive summary

Phase 15 adds the foundation for SalonOS catalog services, product inventory, stock movements, catalog pricing, catalog validation, Room persistence, offline-first repository operations, sync outbox integration, and simple Material 3 placeholder screens.

Invoices and appointments remain compatible with existing behavior. Existing `InvoiceItem.referenceId` and `AppointmentService.serviceId` can point to `CatalogItem.id` without forcing all legacy/manual rows through the catalog yet.

## 2. Files created

- `android/app/src/main/java/com/habiba/salonos/catalog/domain/model/*`
- `android/app/src/main/java/com/habiba/salonos/catalog/domain/repository/CatalogRepository.kt`
- `android/app/src/main/java/com/habiba/salonos/catalog/domain/validation/CatalogValidator.kt`
- `android/app/src/main/java/com/habiba/salonos/catalog/domain/pricing/CatalogPricingEngine.kt`
- `android/app/src/main/java/com/habiba/salonos/catalog/data/local/entity/*`
- `android/app/src/main/java/com/habiba/salonos/catalog/data/local/dao/CatalogDao.kt`
- `android/app/src/main/java/com/habiba/salonos/catalog/data/mapper/CatalogMapper.kt`
- `android/app/src/main/java/com/habiba/salonos/catalog/data/repository/OfflineFirstCatalogRepository.kt`
- `android/app/src/main/java/com/habiba/salonos/catalog/sync/CatalogSyncPayloads.kt`
- `android/app/src/main/java/com/habiba/salonos/catalog/presentation/**`
- `android/app/src/test/java/com/habiba/salonos/catalog/domain/*`
- `docs/PHASE_15_INVENTORY_AND_SERVICE_CATALOG.md`

## 3. Files modified

- `android/app/src/main/java/com/habiba/salonos/shared/database/SalonDatabase.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/database/Converters.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/di/AppContainer.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/domain/SyncModels.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/data/SyncDao.kt`

## 4. Database schema

Added Room entities and migration `MIGRATION_4_5` for:

- `catalog_categories`
- `catalog_items`
- `stock_movements`

Indexes cover organization, branch, type, category, SKU, barcode, name, status, sync state, deleted timestamps, stock movement item IDs, and stock movement type. Partial unique SQLite indexes enforce `branchId + sku` and `branchId + barcode` only when those values are not null.

`CatalogItem.categoryId` references `CatalogCategory.id` with `ON DELETE SET NULL`. `StockMovement.catalogItemId` references `CatalogItem.id` with `NO ACTION`.

Catalog rows are archived via soft delete. Stock movements are append-only.

## 5. Service catalog rules

Service items use `CatalogItemType.SERVICE`. Validation requires positive service duration, prevents negative money values, supports appointment/staff flags, and supports commission eligibility through basis points.

## 6. Product inventory rules

Product items use `CatalogItemType.PRODUCT`. Inventory tracking requires a unit, uses integer quantities, supports low-stock thresholds, optional SKU/barcode, and optional cost price. Cached `stockQuantity` is updated only in the same Room transaction as stock movement insertion.

## 7. Stock movement rules

Stock movements are append-only through `insertStockMovement()` with `OnConflictStrategy.ABORT`. The DAO exposes no stock movement update or delete operation. Negative stock is rejected unless explicitly allowed by the repository call.

## 8. Pricing engine explanation

`CatalogPricingEngine` returns item base sell price and calculates item-level tax and commission estimates with basis points using the canonical `Money` type. It does not calculate invoice totals.

## 9. Invoice integration

No invoice engine rewrite was done. `CatalogItemType.SERVICE` and `CatalogItemType.PRODUCT` can be safely mapped to `InvoiceItemType`. Manual/custom invoice items remain supported.

## 10. Appointment integration

No appointment rewrite was done. Existing `AppointmentService.serviceId` can point to a service `CatalogItem.id`. No hard foreign key was added because appointment services are already intentionally local to appointment storage.

## 11. Sync integration status

Integrated. Added `CATALOG_ITEM`, `CATALOG_CATEGORY`, and `STOCK_MOVEMENT` to `SyncEntityType`. Catalog create/update/archive and stock movement writes enqueue non-empty sync payloads inside the Room transaction.

Archive currently uses `UPDATE`, matching the local tombstone/archive strategy.

## 12. Tests added

Added unit tests for:

- Catalog validation
- Service duration validation
- Product inventory unit validation
- Money price validation
- Tax basis point calculation
- Commission basis point calculation
- Stock movement zero quantity
- Negative stock prevention
- Explicit negative stock allowance
- Duplicate SKU/barcode validation

Room/search/sync repository integration tests were not added because this project does not currently include an in-memory Room test harness dependency.

## 13. Commands executed

- `./gradlew --stop`
- `./gradlew clean assembleDebug`
- `./gradlew assembleDebug`
- `./gradlew testDebugUnitTest --no-daemon`
- `./gradlew lintDebug --no-daemon`
- `rg -n "\b(Double|Float)\b" app/src/main/java/com/habiba/salonos/catalog app/src/main/java/com/habiba/salonos/shared/domain/money`
- `rg -n "OnConflictStrategy\.REPLACE" app/src/main/java/com/habiba/salonos/catalog`
- `git status --short`

## 14. Build/test/lint results

`./gradlew --stop` succeeded after sandbox approval.

Initial `./gradlew clean assembleDebug` failed at Java compilation because Room-generated `SyncDao_Impl` did not match Kotlin wildcard signatures on suspend DAO methods. `SyncDao` was updated with `@JvmSuppressWildcards`.

Follow-up `./gradlew assembleDebug` progressed past KSP and entered `:app:compileDebugKotlin`, then remained silent for several minutes and was interrupted with exit code 130.

`./gradlew testDebugUnitTest --no-daemon` reached the same `:app:compileDebugKotlin` hang and was interrupted with exit code 130.

`./gradlew lintDebug --no-daemon` reached the same `:app:compileDebugKotlin` hang and was interrupted with exit code 130.

The `Double|Float` scan returned no matches for catalog and canonical money paths.

The catalog `OnConflictStrategy.REPLACE` scan returned no matches.

`git status --short` shows a dirty worktree with many pre-existing deletions/untracked files plus the new catalog work.

## 15. Remaining technical debt

- Diagnose why Gradle/Kotlin compilation hangs at `:app:compileDebugKotlin` after KSP.
- Add in-memory Room DAO/repository tests for catalog search, append-only stock movement persistence, and sync mutation enqueue behavior.
- Add real navigation entries when the broader SalonOS navigation surface is ready for catalog screens.
- Consider moving appointment service pricing away from `BigDecimal` in a future phase so appointments also use canonical `Money`.

## 16. Recommendation before Phase 16

NO-GO.

The Phase 15 implementation is in place, sync is integrated, and static money/conflict scans are clean, but build/test/lint verification did not complete because Gradle hangs at `:app:compileDebugKotlin`. Phase 16 should wait until that compile blocker is diagnosed and the requested verification commands pass.
