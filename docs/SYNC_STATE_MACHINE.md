# Sync State Machine

## Stored statuses

The Room outbox stores these persisted statuses:

- `PENDING`
- `PROCESSING`
- `IN_PROGRESS`
- `FAILED_RETRYABLE`
- `SUCCEEDED`
- `SYNCED`
- `CONFLICT`
- `FAILED_PERMANENT`
- `CANCELLED`

Operational states shown in UI may be derived from status plus safe error code:

- `AUTH_REQUIRED`: `FAILED_RETRYABLE` with `lastErrorCode = AUTH_REQUIRED`
- `TENANT_SELECTION_REQUIRED`: missing cloud tenant selection
- `FINANCIAL_MANUAL_REVIEW`: invoice/payment mutation in `FAILED_PERMANENT` or `CONFLICT`
- `SUPERSEDED`: stored as `CANCELLED` with a superseded safe reason

## Legal transitions

| From | To | Condition |
| --- | --- | --- |
| `PENDING` | `PROCESSING` | Worker claims due mutation. |
| `FAILED_RETRYABLE` | `PROCESSING` | Retry time reached or manual eligible retry. |
| `PROCESSING` | `SUCCEEDED` | Remote success or idempotent replay acknowledged. |
| `PROCESSING` | `FAILED_RETRYABLE` | Retryable network/server/auth failure. |
| `PROCESSING` | `FAILED_PERMANENT` | Validation, overpayment, idempotency mismatch, or manual-review failure. |
| `PROCESSING` | `CONFLICT` | Remote version/conflict result. |
| `PROCESSING` | `CANCELLED` | Explicit conflict resolution supersedes the mutation. |
| `PENDING` / `FAILED_RETRYABLE` / `CONFLICT` | `CANCELLED` | Explicit supersede/cancel action. |
| `PROCESSING` / `IN_PROGRESS` | `FAILED_RETRYABLE` | Stale processing recovery after process death. |

Disallowed transitions:

- `SUCCEEDED` or `SYNCED` back to `PENDING`.
- `FAILED_PERMANENT` automatic retry.
- `CONFLICT` upload without explicit resolution.
- `CANCELLED` processing.
- Financial manual-review mutation automatic retry.

## Recovery rule

Before loading due mutations, the worker recovers abandoned `PROCESSING`/`IN_PROGRESS` rows whose `lastAttemptAt` is older than 15 minutes. They become `FAILED_RETRYABLE`, keep the original idempotency key and payload, and receive safe code `STALE_PROCESSING_RECOVERED`.

This covers app crash, OS kill, or device shutdown while a mutation was marked processing. If the remote operation had already committed, retry uses the same idempotency key and must reconcile through the remote mutation receipt.
