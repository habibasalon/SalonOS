# Backup and Restore

## Android local backup

Required production approach:

- Export Room database only through an explicit backup flow.
- Encrypt backup files at rest.
- Include schema version and app build metadata.
- Validate tenant context before restore.
- Do not export Supabase access tokens, refresh tokens, passwords, PINs, PIN hashes, or PIN salts.
- Restore into a transaction and run integrity checks before enabling sync.

Restore must preserve:

- customers
- catalog
- appointments
- invoices
- payments
- outbox mutations
- conflicts
- cursors
- safe tenant context

## Supabase backup

Production requirements to document before Phase 22:

- Point-in-time recovery availability.
- Scheduled logical backups.
- Restore order for tenant, branch, customer/catalog, appointment, invoice, payment, child/history, ledger, and receipt tables.
- RLS/policy/function recreation validation.
- Separate non-production restore rehearsal.

## Required rehearsals

- Fresh app install restoring from cloud.
- Device loss with cloud data intact.
- Simulated local database corruption.
- Cloud restore into separate non-production environment.
- Backup while a local mutation is pending.
- Restore followed by idempotent sync.

Current status: documented, not rehearsed.
