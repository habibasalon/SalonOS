# Phase 17 Web Dashboard Foundation

## 1. Executive summary

Phase 17 creates a new `web/` foundation for the future SalonOS owner/admin dashboard. The Android POS remains unchanged as the operational app. The web dashboard is prepared to read cloud-side data from Supabase later, after sync schema and auth policies are production-ready.

The implementation includes a Next.js App Router project, safe Supabase client boundary, auth and role scaffolding, shared TypeScript business types, placeholder admin routes, sync monitoring types, environment safety, and local build verification.

## 2. Stack chosen and why

No existing web app was present, so a new `web/` directory was created.

Chosen stack:

- Next.js 14 App Router
- TypeScript
- Tailwind CSS
- Supabase JS client
- pnpm

This matches the requested preferred stack, keeps the web dashboard separate from the Android POS, and avoids unnecessary UI or charting libraries.

## 3. Files created

- `web/package.json`
- `web/pnpm-lock.yaml`
- `web/next.config.mjs`
- `web/tsconfig.json`
- `web/tailwind.config.ts`
- `web/postcss.config.js`
- `web/.eslintrc.json`
- `web/.gitignore`
- `web/.env.example`
- `web/styles/globals.css`
- `web/app/**`
- `web/components/**`
- `web/lib/config/env.ts`
- `web/lib/supabase/client.ts`
- `web/lib/supabase/server.ts`
- `web/lib/auth/**`
- `web/lib/types/**`
- `docs/PHASE_17_WEB_DASHBOARD_FOUNDATION.md`

## 4. Files modified

No Android source files were modified for Phase 17. The new work is isolated under `web/` plus this report.

## 5. Routes created

- `/`
- `/login`
- `/dashboard`
- `/customers`
- `/appointments`
- `/invoices`
- `/payments`
- `/inventory`
- `/reports`
- `/staff`
- `/branches`
- `/sync`
- `/settings`

## 6. Auth foundation

Added:

- Login page scaffold
- Current user placeholder
- Role types: `OWNER`, `ADMIN`, `MANAGER`, `CASHIER`, `STAFF`
- Permission utility: `hasPermission(role, permission)`
- Sign-out placeholder in the dashboard top bar

Real Supabase auth is deferred until cloud schema and production auth policies are ready.

## 7. Supabase boundary

Added:

- `web/lib/supabase/client.ts`
- `web/lib/supabase/server.ts`
- `web/lib/config/env.ts`

The app reads only:

- `NEXT_PUBLIC_SUPABASE_URL`
- `NEXT_PUBLIC_SUPABASE_ANON_KEY`

No service role key is used or referenced in frontend code. Missing env vars return a safe configuration notice instead of crashing the dashboard.

## 8. Environment variables

Created `web/.env.example`:

```env
NEXT_PUBLIC_SUPABASE_URL=
NEXT_PUBLIC_SUPABASE_ANON_KEY=
```

No real credentials were added.

## 9. Shared type strategy

Created TypeScript types for:

- Customer
- Appointment
- Invoice
- Payment
- Catalog/inventory
- Reports
- Sync monitoring
- Branch
- Staff

Business records use UUID strings, organization/branch IDs, created/updated/deleted timestamps, versions, and sync state where relevant. Money is represented as integer minor units in string form through `MoneyMinor.amountMinor` to avoid JavaScript precision surprises.

## 10. Placeholder pages

Created placeholder admin pages for:

- Dashboard home: today sales, appointments, low stock, sync health
- Customers: search, table, empty state
- Appointments: calendar/list and date filter placeholders
- Invoices: invoice table and status filter placeholders
- Payments: payment table and method/status filters
- Inventory: products/services and low-stock placeholders
- Reports: sales, appointment, inventory report placeholders
- Staff: staff list and role/permission placeholders
- Branches: branch list and branch switcher placeholders
- Sync: outbox health, last sync, conflicts, failed mutations
- Settings: business profile, tax settings, receipt settings, user roles

All data shown is static placeholder UI, not fake live business data.

## 11. Sync monitoring foundation

Created sync monitoring types:

- `SyncMutationSummary`
- `SyncConflictSummary`
- `DeviceSyncStatus`
- `BranchSyncHealth`

Live sync monitoring is deferred until Supabase schema/types are ready.

## 12. Permission model

Created role permissions for:

- `view_dashboard`
- `view_reports`
- `manage_staff`
- `manage_inventory`
- `view_payments`
- `manage_settings`
- `resolve_sync_conflicts`

Deep enforcement is intentionally deferred.

## 13. Commands executed

Web:

- `pnpm install`
- `pnpm lint`
- `pnpm build`

Android regression:

- `./gradlew --stop`
- `./gradlew clean assembleDebug`
- `./gradlew testDebugUnitTest`
- `./gradlew lintDebug`

Repo:

- `git status --short`

## 14. Build/test/lint results

Web:

- `pnpm install` succeeded after slow registry retries.
- `pnpm lint` passed with no warnings or errors.
- Initial `pnpm build` failed on a TypeScript narrowing issue in `web/lib/config/env.ts`.
- After fixing env validation, `pnpm build` passed and generated 16 static pages.
- No web test script exists yet, so no web tests were run.

Android:

- `./gradlew --stop` passed.
- `./gradlew clean assembleDebug` passed.
- `./gradlew testDebugUnitTest` ran 61 tests with 2 failures:
  - `EscPosReceiptRendererTest > default profile does not cut paper`
  - `SyncEngineTest > dependency group processes first mutation before dependent sibling`
- `./gradlew lintDebug` passed.

The Android test failures are outside Phase 17 scope. Printer/Bluetooth behavior and sync behavior were not modified.

## 15. Remaining technical debt

- Add real Supabase database types after cloud schema is finalized.
- Add real Supabase auth flow and protected route enforcement.
- Add web tests for permissions, env handling, and route smoke checks.
- Add live dashboard queries only after sync tables and row-level security policies are ready.
- Resolve existing Android printer and sync unit test failures.
- Add charts only after choosing a charting dependency.
- Decide whether the web dashboard should be hosted through the project hosting flow in a future phase.

## 16. Recommendation before Phase 18

CONDITIONAL GO.

The web foundation is complete, web lint/build pass, Android still builds, and Android lint passes. Android unit tests are not green because of two existing non-web failures in printer and sync tests. It is safe to continue to Phase 18 only if those failures are accepted as known blockers outside the web dashboard foundation or are fixed first.
