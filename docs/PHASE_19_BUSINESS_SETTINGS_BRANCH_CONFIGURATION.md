# Phase 19 - Business Settings and Branch Configuration

## 1. Executive summary

Phase 19 adds the local Business Settings and Branch Configuration foundation for SalonOS. It introduces local business identity, branch configuration, business hours, receipt, invoice, appointment, tax, and device settings. The implementation is local-first and does not add live Supabase organization management, full cloud sync, product stock checkout, Bluetooth transport changes, release assembly, or signing changes.

Settings configure future behavior only. Existing invoices, payments, and receipts are not recalculated or rewritten when settings change.

## 2. Files created

- `android/app/src/main/java/com/habiba/salonos/settings/domain/model/SettingsModels.kt`
- `android/app/src/main/java/com/habiba/salonos/settings/domain/model/SettingsIntegrations.kt`
- `android/app/src/main/java/com/habiba/salonos/settings/domain/defaults/DefaultSettingsFactory.kt`
- `android/app/src/main/java/com/habiba/salonos/settings/domain/validation/SettingsValidator.kt`
- `android/app/src/main/java/com/habiba/salonos/settings/domain/repository/SettingsRepository.kt`
- `android/app/src/main/java/com/habiba/salonos/settings/data/local/entity/SettingsEntities.kt`
- `android/app/src/main/java/com/habiba/salonos/settings/data/local/dao/SettingsDao.kt`
- `android/app/src/main/java/com/habiba/salonos/settings/data/mapper/SettingsMapper.kt`
- `android/app/src/main/java/com/habiba/salonos/settings/data/repository/OfflineFirstSettingsRepository.kt`
- `android/app/src/main/java/com/habiba/salonos/settings/sync/SettingsSyncPayloads.kt`
- `android/app/src/main/java/com/habiba/salonos/settings/presentation/SettingsViewModels.kt`
- `android/app/src/main/java/com/habiba/salonos/settings/presentation/SettingsScreens.kt`
- `android/app/src/test/java/com/habiba/salonos/settings/domain/SettingsFoundationTest.kt`
- `android/app/schemas/com.habiba.salonos.shared.database.SalonDatabase/8.json`
- `web/lib/types/settings.ts`

## 3. Files modified

- `android/app/src/main/java/com/habiba/salonos/shared/database/SalonDatabase.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/database/Converters.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/di/AppContainer.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/navigation/AppNavGraph.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/navigation/HomeScreen.kt`
- `android/app/src/main/java/com/habiba/salonos/shared/navigation/Screen.kt`
- `android/app/src/main/java/com/habiba/salonos/sync/domain/SyncModels.kt`
- `android/app/src/main/java/com/habiba/salonos/printer/receipt/ReceiptSnapshotMapper.kt`
- `android/app/src/main/java/com/habiba/salonos/printer/receipt/ReceiptPreviewViewModel.kt`
- `android/app/src/main/java/com/habiba/salonos/invoices/presentation/create/CreateInvoiceViewModel.kt`
- `android/app/src/main/java/com/habiba/salonos/appointments/presentation/AppointmentMvpViewModel.kt`
- `android/app/src/test/java/com/habiba/salonos/navigation/NavigationRoutesTest.kt`

## 4. Business profile model

`BusinessProfile` stores local organization identity: business/legal/owner names, contact channels, address, tax registration number, logo URI, brand color, status, timestamps, sync state, and version.

## 5. Branch model

`Branch` stores branch code/name, contact, address, timezone, currency, primary-branch flag, status, timestamps, sync state, and version. The default branch uses Pakistan, PKR, and `Asia/Karachi`.

## 6. Settings models

Added models for:

- `BusinessHours`
- `ReceiptSettings`
- `InvoiceSettings`
- `AppointmentSettings`
- `TaxSettings`
- `DeviceSettings`
- `BranchSettingsSnapshot`

No settings model uses `Double` or `Float`; rates use integer basis points.

## 7. Default settings strategy

`DefaultSettingsFactory` creates safe first-run defaults:

- Business name: Habiba Salon
- Country: Pakistan
- Currency: PKR
- Timezone: Asia/Karachi
- Receipt: 58mm, 32 characters per line, cutter disabled
- Appointment: 30-minute slot, 60-minute default duration, walk-ins allowed, double booking prevented
- Tax: disabled by default
- Invoice prefix: `INV`
- Device: local POS with RPP02N/MP210-style profile

`ensureDefaultSettings()` only creates missing rows. It does not overwrite existing user settings.

## 8. Validation strategy

`SettingsValidator` validates business profile, branch, business hours, receipt, invoice, appointment, tax, and device settings. It checks required names/codes, email/phone/url formats, primary branch safety, open/close ordering, break placement, receipt width/character/copy rules, invoice prefix/sequence, appointment durations, tax basis points, and device identity.

## 9. Database schema

Room database version is now 8. Added tables:

- `business_profiles`
- `branches`
- `business_hours`
- `receipt_settings`
- `invoice_settings`
- `appointment_settings`
- `tax_settings`
- `device_settings`

Indexes and unique constraints cover organization, branch, device, status, sync state, deleted timestamp, branch code, branch/day business hours, one settings row per branch, and one settings row per device.

## 10. Permission checks

Settings write ViewModels call Phase 18 permission checks with `MANAGE_SETTINGS`. Cashier/staff cannot edit settings through the permission engine; owner/admin can.

View-only settings screens load locally. A full app login gate remains deferred, consistent with Phase 18.

## 11. Receipt integration

New receipt previews read a `BranchSettingsSnapshot` where available. Receipt settings influence new receipt snapshot/profile generation:

- business name
- footer/thank-you text
- paper width
- characters per line
- cutter enabled

Existing receipt/payment/invoice records are not mutated.

## 12. Invoice integration

New invoice creation uses `SettingsRepository.nextInvoiceNumber()` when available, which reads `InvoiceSettings.invoicePrefix` and `nextInvoiceSequence`, then increments the local sequence in a Room transaction. Existing invoice numbers are not overwritten.

## 13. Appointment integration

New appointment creation reads `AppointmentSettings` for:

- default appointment duration when service duration is missing
- whether past appointments are allowed
- whether double-booking validation should be enforced

Existing appointment validation remains in place by default.

## 14. Device/printer integration

Receipt settings map to a `PrinterProfile` for new receipt previews. Device settings store local POS/device identity and printer profile ID. Bluetooth connection/transport behavior is unchanged.

## 15. Sync boundary

Added outbox entity types:

- `BUSINESS_PROFILE`
- `BRANCH`
- `BUSINESS_HOURS`
- `RECEIPT_SETTINGS`
- `INVOICE_SETTINGS`
- `APPOINTMENT_SETTINGS`
- `TAX_SETTINGS`
- `DEVICE_SETTINGS`

Repository writes enqueue non-empty UPSERT payloads for settings rows. This is still local outbox foundation, not full cloud org sync or Supabase management.

## 16. Web compatibility

Added `web/lib/types/settings.ts` with TypeScript models for business profile, branch, business hours, receipt settings, invoice settings, appointment settings, tax settings, device settings, and branch settings snapshots. No live web CRUD or Supabase connection was added.

## 17. Tests added

Added `SettingsFoundationTest` covering:

- Default settings creation
- Default settings do not overwrite existing values conceptually
- Business name validation
- Branch code and primary branch validation
- Business hours open/close validation
- Break inside working hours
- Receipt characters/cutter validation
- Invoice prefix validation and prefix formatting
- Appointment slot duration validation
- Tax basis points validation
- Device settings validation
- Permission deny/allow expectations for settings edit
- Receipt settings to printer profile mapping
- Non-empty sync payloads

Updated navigation route test to include Phase 19 settings routes.

## 18. Commands executed

- `./gradlew --no-daemon :app:compileDebugKotlin`
- `./gradlew --no-daemon testDebugUnitTest`
- `./gradlew --stop`
- `./gradlew --no-daemon clean assembleDebug`
- `./gradlew --no-daemon testDebugUnitTest`
- `./gradlew --no-daemon lintDebug`
- `rg -n "\b(Double|Float)\b" app/src/main/java/com/habiba/salonos/settings`
- `rg -n "OnConflictStrategy\.REPLACE" app/src/main/java/com/habiba/salonos/settings`
- `rg -n "fallbackToDestructiveMigration" app/src/main/java/com/habiba/salonos`
- `npm run build`
- `npm run lint`
- `git status --short`

## 19. Build/test/lint results

- Android `clean assembleDebug`: PASS
- Android `testDebugUnitTest`: PASS, 95 tests
- Android `lintDebug`: PASS
- Web `npm run build`: PASS
- Web `npm run lint`: PASS
- Settings `Double`/`Float` scan: PASS, no matches
- Settings `OnConflictStrategy.REPLACE` scan: PASS, no matches
- `fallbackToDestructiveMigration` scan: PASS, no matches

Notes:

- Gradle emitted the existing SDK XML warning about command-line tool XML version support.
- A couple of exploratory compile runs were interrupted when Kotlin compilation went silent; subsequent no-daemon compile/build/test/lint runs completed successfully.

## 20. Remaining blockers

Pre-existing blockers remain:

- Real-device happy-path smoke test not done
- Bluetooth hardware print not verified
- Product stock checkout is not atomic
- Appointment/invoice/payment outbox sync remains deferred
- Full app login gate not forced yet
- Several Phase 18 permission checkpoints still deferred

Phase 19-specific deferred work:

- Full cloud organization/branch management is not implemented.
- Full cloud settings sync is not implemented beyond local outbox enqueueing.
- Tax settings are not applied to invoice calculation yet; default tax remains disabled and no old invoice is recalculated.
- Business hours are displayed/configured as foundation data, but appointment working-hours enforcement is not fully implemented.
- Settings UI is intentionally simple and not a full admin UX.

## 21. Recommendation before Phase 20

Recommendation: CONDITIONAL GO.

The local settings/branch foundation is complete and verified. It is safe to move to Phase 20 only if the next phase treats cloud org management, full settings sync, real device testing, Bluetooth hardware verification, stock checkout atomicity, and the deferred permission checkpoints as still open.
