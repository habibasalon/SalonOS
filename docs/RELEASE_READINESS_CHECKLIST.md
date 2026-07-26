# Release Readiness Checklist

## Required before Phase 22

- [ ] Phase 21.1 one-tap Keep Local cleanup device-proven.
- [ ] Phase 21.1 catalog service upload/download device-proven.
- [ ] Sign-out AUTH_REQUIRED and sign-in resume device-proven.
- [ ] Owner A/Owner B web visibility and denial proven.
- [ ] Appointment push/pull/retry/conflict device-proven.
- [ ] Invoice push/pull/retry/finalized conflict device-proven.
- [ ] Payment partial/full/idempotent replay/overpayment device-proven.
- [x] RPC atomicity tests pass. Evidence: `supabase/tests/phase21_3_rpc_hardening_proof.sql`, 12/12 checks passed against the linked non-production project.
- [x] RPC idempotency mismatch tests pass. Evidence: same proof passed distinct `PAYMENT_IDEMPOTENCY_MISMATCH` rejection without duplicate payment or balance effect.
- [x] Cross-tenant and anonymous denial tests pass. Evidence: same proof passed Owner B cross-tenant RPC denial and anonymous RPC denial.
- [ ] Multi-device concurrency matrix complete.
- [ ] Network failure matrix complete.
- [ ] Crash/process-death recovery matrix complete.
- [ ] Backup/restore rehearsal complete.
- [ ] Room migration tests complete.
- [ ] Supabase clean-database migration rehearsal complete.
- [ ] Scale/performance tests complete.
- [ ] Release build installed and proven on Redmi 13C.
- [ ] Debug-only tools absent from release UI.
- [x] Secret/PIN/token/floating-money/destructive-migration scans pass. Evidence: targeted Phase 21.3 scans found no matches in sync payload builders, financial/sync source paths, Android/web/new migration secret-sensitive paths, or destructive migration paths.

## Current recommendation

NO-GO
