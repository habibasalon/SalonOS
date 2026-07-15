# Sync Conflict Strategy

Phase 14 creates conflict domain types and processor status handling. It does not build a conflict UI or production resolver.

## Conflict status

Outbox mutations can become `CONFLICT` when `SyncRemoteGateway.pushMutation()` returns a conflict result.

The conflict model captures:

- `id`
- `entityType`
- `entityId`
- `localPayloadJson`
- `remotePayloadJson`
- `strategy`
- `status`
- `createdAt`
- `resolvedAt`
- `resolvedBy`

## Strategy by module

### Customers

Customers are the safest merge candidate. A future resolver can merge non-overlapping fields, preserve local `deletedAt` tombstones, and require review when identity fields conflict.

### Appointments

Appointments should usually require manual review for date/time/staff/resource conflicts. Automatic remote overwrite can cause booking loss.

### Invoices

Invoices should be append-only once issued or paid. Voids/corrections should be represented as explicit operations, not destructive overwrite.

### Payments, refunds, and customer credit

These are business-critical financial records. Conflicts must be manual-review by default. Do not use last-write-wins for captured payments, refunds, ledger entries, or credit application.

### Receipts and print jobs

Printer state is not business truth. Receipt/print-job sync should only mirror durable receipt metadata, not Bluetooth/printer runtime state.
