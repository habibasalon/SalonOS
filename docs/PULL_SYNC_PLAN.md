# Pull Sync Plan

Phase 14 does not implement live remote pull sync. It adds the cursor table and documents the future flow.

## Future flow

1. Push local outbox mutations first.
2. For each stable entity type, read `sync_cursors` by `entityType + branchId + organizationId`.
3. Pull remote changes since `remoteCursor` or `lastPulledAt`.
4. Apply remote changes in one Room transaction per bounded batch.
5. Detect local pending mutations for the same `entityType + entityId`.
6. If no local pending mutation exists, apply the remote update.
7. If local pending mutation exists, create a conflict record/foundation item and do not overwrite critical local business state.
8. Update `sync_cursors` only after the local transaction commits.
9. Repeat per entity type and branch.

## Entity guidance

- Customers may support merge conflict handling.
- Appointments may require manual review when staff/time/resource fields collide.
- Invoices should generally be append-only after issuance; remote overwrite should be restricted.
- Payments/refunds/customer-credit are critical financial records and should require manual review or append-only correction, not last-write-wins overwrite.

## Current gaps before live pull

- No production Supabase DTO parity audit for all local entities.
- No conflict persistence table beyond the Phase 14 domain model.
- Customer models still lack production `organizationId` and explicit entity version.
- Appointments, invoices, and payments need module-specific outbox refactors before pull should mutate them.
