# Incident Runbooks

## Supabase outage

- Symptoms: sync retry backlog, 5xx/timeout safe codes.
- Immediate action: keep operating locally; do not re-enter payments.
- Do not: delete outbox rows or retry with changed payloads.
- Checks: Sync Status counts, safe error codes, Supabase status.
- Recovery: wait for service, Sync Now, verify receipts and no duplicate financial effects.
- Escalate: payments remain pending after service recovery.

## Auth outage

- Symptoms: `AUTH_REQUIRED`, sign-in failures.
- Immediate action: keep local work; avoid duplicate payment entry.
- Do not: edit database tokens manually.
- Checks: Cloud Account status, safe auth error code.
- Recovery: sign in again when auth is available.

## Device lost

- Symptoms: owner reports missing POS device.
- Immediate action: revoke cloud session if available; continue from another device.
- Do not: delete tenant data.
- Recovery: install app, sign in, pull from cloud.

## Device database corrupted

- Symptoms: app cannot open Room database or integrity check fails.
- Immediate action: preserve corrupted database file for analysis.
- Do not: destructive migrate or delete financial data without backup.
- Recovery: restore from validated backup or fresh install and pull cloud data.

## Large retry backlog

- Symptoms: high pending/retryable counts.
- Immediate action: keep device online and charging.
- Do not: clear outbox.
- Checks: oldest mutation, dependency key, safe error code.
- Recovery: resolve auth/tenant/conflict blockers, then run Sync Now.

## Payment stuck pending

- Symptoms: payment visible locally, pending payment mutation.
- Immediate action: do not enter payment again on another device.
- Checks: idempotency key, receipt table, invoice balance.
- Recovery: retry with same mutation; if mismatch, manual review.

## Duplicate-payment suspicion

- Symptoms: invoice paid amount seems too high or duplicate payment rows suspected.
- Immediate action: stop new payment entry for affected invoice.
- Do not: delete payment/ledger rows.
- Checks: payments, splits, ledger, mutation receipts, invoice balance.
- Recovery: manual financial reconciliation with audit record.

## Tenant mismatch

- Symptoms: `TENANT_SELECTION_REQUIRED` or branch mismatch error.
- Immediate action: sign out/in with correct owner.
- Do not: force organization/branch IDs locally.
- Checks: membership rows, selected branch, RLS proof.

## RLS denial after deployment

- Symptoms: 403/RLS safe errors.
- Immediate action: keep local operations.
- Do not: add service-role keys to Android/web.
- Checks: membership, branch ownership, policies, auth uid.

## Broken migration

- Symptoms: Supabase migration failure or missing function/table.
- Immediate action: stop rollout.
- Do not: edit applied migration files.
- Recovery: additive follow-up migration in non-production, then rehearse.

## Web dashboard outage

- Symptoms: protected pages fail or need login.
- Immediate action: Android local operations continue.
- Checks: web env, auth session, RLS.

## Owner password reset

- Symptoms: owner cannot sign in.
- Immediate action: use Supabase Auth password reset/admin flow.
- Do not: create fake auth rows directly.

## Branch reassignment

- Symptoms: owner sees wrong or multiple branches.
- Immediate action: pause sync if tenant selection is ambiguous.
- Checks: memberships, branch organization IDs.

## Manual financial reconciliation

- Symptoms: financial manual-review count > 0.
- Immediate action: inspect affected invoice/payment safely.
- Do not: overwrite finalized invoices or posted payments in place.
- Recovery: domain correction flow, audit note, then verify balances.
