# Phase 13.6 Source Cleanup Manifest

Starting branch: `phase-13-6-foundation-stabilization`
Starting commit: `cf2c3b4`

## Summary

The source tree contained generated duplicate Kotlin files ending in `''`, a local source file shadowing AndroidX Room annotations, and two competing customer DAO/entity package families.

Canonical package direction is `com.habiba.salonos.*` with shared infrastructure under `com.habiba.salonos.shared.*`.

## Duplicate Kotlin Files Ending In `''`

All files below were compared against their normal-named counterpart before deletion.

| Duplicate path | Canonical path | Comparison result | Action taken | Reason |
|---|---|---|---|---|
| `android/app/src/main/java/com/habiba/salonos/MainActivity.kt''` | `android/app/src/main/java/com/habiba/salonos/MainActivity.kt` | Stale duplicate | Removed | Duplicate referenced old `core.*` packages; canonical file references existing `shared.*` packages. |
| `android/app/src/main/java/com/habiba/salonos/bluetooth/data/BluetoothRepository.kt''` | `android/app/src/main/java/com/habiba/salonos/bluetooth/data/BluetoothRepository.kt` | Exact duplicate | Removed | Normal-named file is canonical. |
| `android/app/src/main/java/com/habiba/salonos/bluetooth/data/ClassicBluetoothManager.kt''` | `android/app/src/main/java/com/habiba/salonos/bluetooth/data/ClassicBluetoothManager.kt` | Exact duplicate | Removed | Normal-named file is canonical. |
| `android/app/src/main/java/com/habiba/salonos/bluetooth/data/ClassicConnectionManager.kt''` | `android/app/src/main/java/com/habiba/salonos/bluetooth/data/ClassicConnectionManager.kt` | Exact duplicate | Removed | Normal-named file is canonical. |
| `android/app/src/main/java/com/habiba/salonos/bluetooth/data/ConnectionRepository.kt''` | `android/app/src/main/java/com/habiba/salonos/bluetooth/data/ConnectionRepository.kt` | Exact duplicate | Removed | Normal-named file is canonical. |
| `android/app/src/main/java/com/habiba/salonos/bluetooth/domain/BluetoothPrinter.kt''` | `android/app/src/main/java/com/habiba/salonos/bluetooth/domain/BluetoothPrinter.kt` | Exact duplicate | Removed | Normal-named file is canonical. |
| `android/app/src/main/java/com/habiba/salonos/bluetooth/domain/ConnectionStatus.kt''` | `android/app/src/main/java/com/habiba/salonos/bluetooth/domain/ConnectionStatus.kt` | Exact duplicate | Removed | Normal-named file is canonical. |
| `android/app/src/main/java/com/habiba/salonos/bluetooth/ui/BluetoothScreen.kt''` | `android/app/src/main/java/com/habiba/salonos/bluetooth/ui/BluetoothScreen.kt` | Stale duplicate | Removed | Duplicate referenced old `core.permissions`; canonical file references existing `shared.permissions`. |
| `android/app/src/main/java/com/habiba/salonos/bluetooth/ui/BluetoothUiState.kt''` | `android/app/src/main/java/com/habiba/salonos/bluetooth/ui/BluetoothUiState.kt` | Stale duplicate | Removed | Duplicate referenced old `core.permissions`; canonical file references existing `shared.permissions`. |
| `android/app/src/main/java/com/habiba/salonos/bluetooth/ui/BluetoothViewModel.kt''` | `android/app/src/main/java/com/habiba/salonos/bluetooth/ui/BluetoothViewModel.kt` | Stale duplicate | Removed | Duplicate referenced old `core.permissions`; canonical file references existing `shared.permissions`. |
| `android/app/src/main/java/com/habiba/salonos/printer/**/*.kt''` | matching normal-named `android/app/src/main/java/com/habiba/salonos/printer/**/*.kt` | Exact duplicate except `ReceiptBuilder.kt''` | Removed | Normal-named files are canonical; `ReceiptBuilder.kt` has newer invoice receipt mapping. |
| `android/app/src/main/java/com/habiba/salonos/shared/**/*.kt''` | matching normal-named `android/app/src/main/java/com/habiba/salonos/shared/**/*.kt` | Exact duplicate or stale old package duplicate | Removed | Normal-named `shared.*` files match current package topology and compile target. |
| `android/app/src/main/java/com/habiba/salonos/sync/*.kt''` | matching normal-named `android/app/src/main/java/com/habiba/salonos/sync/*.kt` | Exact duplicate | Removed | Normal-named files are canonical. |

## AndroidX Room Shadow File

| Path | Classification | Action taken | Reason |
|---|---|---|---|
| `android/app/src/main/java/androidx/room/RoomAnnotations.kt` | Dangerous local mock/shadow of AndroidX Room | Removed | The project already depends on real Room. Local annotation shims hide compiler and schema problems. |

## Customer DAO/Entity Families

| Duplicate path | Canonical path | Comparison result | Action taken | Reason |
|---|---|---|---|---|
| `android/app/src/main/java/com/habiba/salonos/customers/data/local/entity/CustomerEntity.kt` | `android/app/src/main/java/com/habiba/salonos/customers/data/local/CustomerEntity.kt` | Stale duplicate family | Removed | The database, mapper, repository, and tests reference `customers.data.local.CustomerEntity`. |
| `android/app/src/main/java/com/habiba/salonos/customers/data/local/dao/CustomerDao.kt` | `android/app/src/main/java/com/habiba/salonos/customers/data/local/CustomerDao.kt` | Stale duplicate family | Removed | The database and repository reference `customers.data.local.CustomerDao`. |

## Legacy References

Renamed safe in-source theme identifiers:

- `HabibaPrinterSDKTheme` -> `SalonOSTheme`
- `Theme.HabibaPrinterSDK` -> `Theme.SalonOS`

The Android application ID was not changed.

## Deferred Technical Debt

The shell scripts `setup_domain.sh`, `refactor.sh`, and `refactor_core.sh` were not removed. They should be reviewed after stabilization because they appear related to the duplicate/refactor state, but Phase 13.6 did not have enough evidence to delete them safely.
