# Sync Failure Recovery

## Principles

- Room is the local source of truth.
- Remote retries must preserve idempotency keys, entity version, and payload.
- Financial evidence is never deleted automatically.
- Pull cursors advance only after local aggregate apply succeeds. Phase 21.3 cursor tokens include `updated_at` plus `id` to avoid skipping same-timestamp rows.
- UI shows safe messages, never raw server responses or secrets.

## Crash/process-death cases

| Scenario | Expected recovery |
| --- | --- |
| App killed before Room commit | No local record or outbox mutation should exist. |
| App killed after Room commit before worker | Pending mutation remains and worker resumes later. |
| App killed while mutation is `PROCESSING` | Stale processing recovery returns it to retryable after 15 minutes. |
| Remote success before local acknowledgement | Retry with same idempotency key; remote receipt resolves ambiguity. |
| App killed during pull before cursor update | Cursor remains unchanged; row may be re-read and applied idempotently. |
| App killed during aggregate apply | Room transaction rolls back; cursor must not advance. |
| Auth expires during push/pull | Mutation/pull pauses with safe auth-required state. |

## Failure classification

| Failure | Classification |
| --- | --- |
| No internet, DNS, timeout, TLS, 5xx, 429 | Retryable |
| 401/403 auth failure | Auth required |
| Missing tenant context | Tenant selection required |
| 400/422 validation failure | Permanent failure |
| 409/remote version conflict | Conflict |
| Finalized invoice conflict | Financial manual review |
| Payment idempotency mismatch | Financial manual review |
| Payment exceeds outstanding balance | Financial manual review |

## Recovery checks still required

- Device reboot with pending mutations.
- WorkManager rescheduling after reboot.
- Remote success followed by local crash for each entity family.
- Auth expiration during pull and push.
- Identical-timestamp pagination and tombstone cursor tests.
- Large backlog recovery.
- Multi-device conflict recovery.
