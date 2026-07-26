-- Phase 21.3 RPC hardening proof.
-- Safe for the linked non-production project. Uses fake records only and does not print secrets.

create temp table phase21_3_rpc_results (
  check_name text primary key,
  passed boolean not null,
  detail text not null
);

create temp table phase21_3_test_auth_users (
  owner_label text primary key,
  auth_user_id text not null
);

insert into phase21_3_test_auth_users (owner_label, auth_user_id)
select 'owner_a', id::text
from auth.users
where lower(email) = 'ahad1@gmail.com'
order by created_at desc
limit 1;

insert into phase21_3_test_auth_users (owner_label, auth_user_id)
select 'owner_b', id::text
from auth.users
where lower(email) = 'ahad2@gmail.com'
order by created_at desc
limit 1;

grant select, insert, update on phase21_3_rpc_results to authenticated;
grant select, insert, update on phase21_3_rpc_results to anon;
grant select on phase21_3_test_auth_users to authenticated;

delete from public.sync_mutation_receipts where idempotency_key like 'phase21-3-rpc-%';
delete from public.transaction_ledger where device_id = 'phase21-3-rpc' or entity_id in (
  '30000000-0000-0000-0000-000000000501',
  '30000000-0000-0000-0000-0000000005f1'
);
delete from public.payment_history where device_id = 'phase21-3-rpc';
delete from public.payment_splits where payment_id in (
  '30000000-0000-0000-0000-000000000501',
  '30000000-0000-0000-0000-0000000005f1'
);
delete from public.payments where payment_number like 'P213-%';
delete from public.invoice_items where invoice_id in (
  '30000000-0000-0000-0000-000000000401',
  '30000000-0000-0000-0000-0000000004f1'
);
delete from public.invoices where invoice_number like 'I213-%';
delete from public.appointment_timeline where appointment_id in (
  '30000000-0000-0000-0000-000000000301',
  '30000000-0000-0000-0000-000000000601',
  '30000000-0000-0000-0000-000000000701'
);
delete from public.appointment_services where appointment_id in (
  '30000000-0000-0000-0000-000000000301',
  '30000000-0000-0000-0000-000000000601',
  '30000000-0000-0000-0000-000000000701'
);
delete from public.appointments where appointment_number like 'A213-%';

set role authenticated;
select set_config(
  'request.jwt.claim.sub',
  (
    select auth_user_id
    from phase21_3_test_auth_users
    where owner_label = 'owner_a'
  ),
  false
);

do $$
<<rpc>>
declare
  org_id uuid := '10000000-0000-0000-0000-0000000000a1';
  branch_id uuid := '11000000-0000-0000-0000-0000000000a1';
  appointment_id uuid := '30000000-0000-0000-0000-000000000301';
  invoice_id uuid := '30000000-0000-0000-0000-000000000401';
  failed_invoice_id uuid := '30000000-0000-0000-0000-0000000004f1';
  payment_id uuid := '30000000-0000-0000-0000-000000000501';
  overpay_id uuid := '30000000-0000-0000-0000-0000000005f1';
  now_iso text := to_char(now() at time zone 'utc', 'YYYY-MM-DD"T"HH24:MI:SS.MS');
  now_ms bigint := (extract(epoch from now()) * 1000)::bigint;
  appointment_payload jsonb;
  invoice_payload jsonb;
  failed_invoice_payload jsonb;
  payment_payload jsonb;
  overpay_payload jsonb;
begin
  appointment_payload := jsonb_build_object(
    'entityId', appointment_id::text,
    'entityType', 'APPOINTMENT',
    'operation', 'UPSERT',
    'schemaVersion', 1,
    'updatedAt', now_iso,
    'branchId', branch_id::text,
    'organizationId', org_id::text,
    'entityVersion', 1,
    'data', jsonb_build_object(
      'appointmentNumber', 'A213-RPC-001',
      'customerId', '',
      'resourceId', '',
      'employeeId', '',
      'date', current_date + 1,
      'startTime', '10:00:00',
      'endTime', '10:30:00',
      'durationMinutes', 30,
      'status', 'SCHEDULED',
      'source', 'WalkIn',
      'colorLabel', 'Default',
      'isWalkIn', true,
      'createdAt', now_iso,
      'services', jsonb_build_array(
        jsonb_build_object(
          'id', '30000000-0000-0000-0000-000000000302',
          'serviceId', '',
          'serviceName', 'Phase 21.3 Fake Service',
          'priceMinor', 1000,
          'priceCurrency', 'PKR',
          'durationMinutes', 30
        )
      ),
      'timeline', jsonb_build_array(
        jsonb_build_object(
          'id', '30000000-0000-0000-0000-000000000303',
          'eventType', 'CREATED',
          'note', 'Phase 21.3 RPC proof',
          'occurredAt', now_iso,
          'createdAt', now_iso
        )
      )
    )
  );

  perform * from public.upsert_appointment_aggregate(appointment_payload, 'phase21-3-rpc-appointment');
  insert into phase21_3_rpc_results
  select
    'appointment_atomicity',
    (select count(*) from public.appointments where id = rpc.appointment_id) = 1
      and (select count(*) from public.appointment_services where public.appointment_services.appointment_id = rpc.appointment_id) = 1
      and (select count(*) from public.appointment_timeline where public.appointment_timeline.appointment_id = rpc.appointment_id) = 1
      and (select count(*) from public.sync_mutation_receipts where idempotency_key = 'phase21-3-rpc-appointment') = 1,
    'Appointment header, child rows, timeline, and receipt committed together';

  perform * from public.upsert_appointment_aggregate(appointment_payload, 'phase21-3-rpc-appointment');
  insert into phase21_3_rpc_results
  select
    'appointment_retry_deduplicates',
    (select count(*) from public.appointments where id = rpc.appointment_id) = 1
      and (select count(*) from public.appointment_services where public.appointment_services.appointment_id = rpc.appointment_id) = 1
      and (select count(*) from public.appointment_timeline where public.appointment_timeline.appointment_id = rpc.appointment_id) = 1
      and (select count(*) from public.sync_mutation_receipts where idempotency_key = 'phase21-3-rpc-appointment') = 1,
    'Identical appointment replay did not duplicate rows';

  invoice_payload := jsonb_build_object(
    'entityId', invoice_id::text,
    'entityType', 'INVOICE',
    'operation', 'UPSERT',
    'schemaVersion', 1,
    'updatedAt', now_iso,
    'branchId', branch_id::text,
    'organizationId', org_id::text,
    'entityVersion', 1,
    'data', jsonb_build_object(
      'invoiceNumber', 'I213-RPC-001',
      'customerId', '',
      'appointmentId', '',
      'employeeId', '',
      'status', 'DRAFT',
      'subtotalMinor', 10000,
      'discountTotalMinor', 0,
      'taxTotalMinor', 0,
      'grandTotalMinor', 10000,
      'paidAmountMinor', 0,
      'remainingAmountMinor', 10000,
      'currency', 'PKR',
      'notes', 'Phase 21.3 fake invoice',
      'salesChannel', 'TEST',
      'deviceId', 'phase21-3-rpc',
      'createdAt', now_iso,
      'items', jsonb_build_array(
        jsonb_build_object(
          'id', '30000000-0000-0000-0000-000000000402',
          'type', 'SERVICE',
          'referenceId', '',
          'name', 'Historical Fake Service Snapshot',
          'quantity', 1,
          'unitPriceMinor', 10000,
          'discountMinor', 0,
          'taxMinor', 0,
          'lineTotalMinor', 10000,
          'currency', 'PKR',
          'durationMinutes', 30,
          'notes', 'snapshot'
        )
      )
    )
  );

  perform * from public.upsert_invoice_aggregate(invoice_payload, 'phase21-3-rpc-invoice');
  insert into phase21_3_rpc_results
  select
    'invoice_atomicity',
    (select count(*) from public.invoices where id = rpc.invoice_id) = 1
      and (select count(*) from public.invoice_items where public.invoice_items.invoice_id = rpc.invoice_id) = 1
      and (select count(*) from public.sync_mutation_receipts where idempotency_key = 'phase21-3-rpc-invoice') = 1,
    'Invoice header, item snapshot, and receipt committed together';

  perform * from public.upsert_invoice_aggregate(invoice_payload, 'phase21-3-rpc-invoice');
  insert into phase21_3_rpc_results
  select
    'invoice_retry_deduplicates',
    (select count(*) from public.invoices where id = rpc.invoice_id) = 1
      and (select count(*) from public.invoice_items where public.invoice_items.invoice_id = rpc.invoice_id) = 1
      and (select count(*) from public.sync_mutation_receipts where idempotency_key = 'phase21-3-rpc-invoice') = 1,
    'Identical invoice replay did not duplicate header, items, or receipt';

  failed_invoice_payload := jsonb_set(
    jsonb_set(invoice_payload, '{entityId}', to_jsonb(failed_invoice_id::text)),
    '{data,invoiceNumber}',
    to_jsonb('I213-RPC-FAIL'::text)
  );
  failed_invoice_payload := jsonb_set(failed_invoice_payload, '{data,items,0,id}', '""'::jsonb);
  begin
    perform * from public.upsert_invoice_aggregate(failed_invoice_payload, 'phase21-3-rpc-invoice-forced-failure');
    insert into phase21_3_rpc_results values ('invoice_forced_failure_rollback', false, 'Malformed invoice item unexpectedly succeeded');
  exception when others then
    insert into phase21_3_rpc_results
    select
      'invoice_forced_failure_rollback',
      (select count(*) from public.invoices where id = rpc.failed_invoice_id) = 0
        and (select count(*) from public.sync_mutation_receipts where idempotency_key = 'phase21-3-rpc-invoice-forced-failure') = 0,
      'Malformed invoice item rolled back header and receipt';
  end;

  update public.invoices
  set status = 'FINALIZED', updated_at = now(), version = 2
  where id = rpc.invoice_id;
  begin
    perform * from public.upsert_invoice_aggregate(jsonb_set(invoice_payload, '{entityVersion}', '3'::jsonb), 'phase21-3-rpc-invoice-finalized-conflict');
    insert into phase21_3_rpc_results values ('finalized_invoice_conflict', false, 'Finalized invoice overwrite unexpectedly succeeded');
  exception when others then
    insert into phase21_3_rpc_results values ('finalized_invoice_conflict', sqlerrm like '%FINALIZED_INVOICE_CONFLICT%', 'Finalized invoice overwrite rejected');
  end;

  payment_payload := jsonb_build_object(
    'entityId', payment_id::text,
    'entityType', 'PAYMENT',
    'operation', 'UPSERT',
    'schemaVersion', 1,
    'updatedAt', now_iso,
    'branchId', branch_id::text,
    'organizationId', org_id::text,
    'entityVersion', 1,
    'data', jsonb_build_object(
      'invoiceId', invoice_id::text,
      'paymentId', payment_id::text,
      'paymentNumber', 'P213-RPC-001',
      'customerId', '',
      'totalAmountMinor', 4000,
      'currency', 'PKR',
      'exchangeRateBasisPoints', 10000,
      'receivedAt', now_ms,
      'notes', 'Phase 21.3 fake partial payment',
      'status', 'COMPLETED',
      'offlineTransactionId', 'phase21-3-rpc-payment-001',
      'createdAt', now_ms,
      'updatedAt', now_ms,
      'deviceId', 'phase21-3-rpc',
      'splits', jsonb_build_array(
        jsonb_build_object(
          'id', '30000000-0000-0000-0000-000000000502',
          'paymentId', payment_id::text,
          'method', 'CASH',
          'amountMinor', 4000,
          'currency', 'PKR'
        )
      ),
      'history', jsonb_build_array(
        jsonb_build_object(
          'id', '30000000-0000-0000-0000-000000000503',
          'paymentId', payment_id::text,
          'fieldName', 'status',
          'oldValue', '',
          'newValue', 'COMPLETED',
          'timestamp', now_ms,
          'deviceId', 'phase21-3-rpc'
        )
      ),
      'transactionLedger', jsonb_build_array(
        jsonb_build_object(
          'id', '30000000-0000-0000-0000-000000000504',
          'entityType', 'PAYMENT',
          'entityId', payment_id::text,
          'type', 'CREDIT',
          'amountMinor', 4000,
          'currency', 'PKR',
          'deviceId', 'phase21-3-rpc',
          'createdAt', now_ms
        )
      )
    )
  );

  update public.invoices
  set status = 'DRAFT', paid_amount_minor = 0, remaining_amount_minor = 10000, updated_at = now(), version = 3
  where id = rpc.invoice_id;

  perform * from public.post_payment_aggregate(payment_payload, 'phase21-3-rpc-payment');
  insert into phase21_3_rpc_results
  select
    'payment_atomicity',
    (select count(*) from public.payments where id = rpc.payment_id) = 1
      and (select count(*) from public.payment_splits where public.payment_splits.payment_id = rpc.payment_id) = 1
      and (select count(*) from public.payment_history where public.payment_history.payment_id = rpc.payment_id) = 1
      and (select count(*) from public.transaction_ledger where public.transaction_ledger.entity_id = rpc.payment_id::text) = 1
      and (select remaining_amount_minor from public.invoices where id = rpc.invoice_id) = 6000
      and (select count(*) from public.sync_mutation_receipts where idempotency_key = 'phase21-3-rpc-payment') = 1,
    'Payment, split, history, ledger, invoice balance, and receipt committed together';

  perform * from public.post_payment_aggregate(payment_payload, 'phase21-3-rpc-payment');
  insert into phase21_3_rpc_results
  select
    'payment_identical_replay',
    (select count(*) from public.payments where id = rpc.payment_id) = 1
      and (select count(*) from public.payment_splits where public.payment_splits.payment_id = rpc.payment_id) = 1
      and (select count(*) from public.payment_history where public.payment_history.payment_id = rpc.payment_id) = 1
      and (select count(*) from public.transaction_ledger where public.transaction_ledger.entity_id = rpc.payment_id::text) = 1
      and (select remaining_amount_minor from public.invoices where id = rpc.invoice_id) = 6000
      and (select count(*) from public.sync_mutation_receipts where idempotency_key = 'phase21-3-rpc-payment') = 1,
    'Identical payment replay did not duplicate rows or balance effects';

  begin
    perform * from public.post_payment_aggregate(jsonb_set(payment_payload, '{data,totalAmountMinor}', '5000'::jsonb), 'phase21-3-rpc-payment');
    insert into phase21_3_rpc_results values ('payment_idempotency_mismatch', false, 'Mismatched replay unexpectedly succeeded');
  exception when others then
    insert into phase21_3_rpc_results
    select
      'payment_idempotency_mismatch',
      sqlerrm like '%PAYMENT_IDEMPOTENCY_MISMATCH%'
        and (select count(*) from public.payments where id = rpc.payment_id) = 1
        and (select remaining_amount_minor from public.invoices where id = rpc.invoice_id) = 6000,
      'Mismatched payment replay rejected without extra balance effect';
  end;

  overpay_payload := jsonb_set(
    jsonb_set(
      jsonb_set(payment_payload, '{entityId}', to_jsonb(overpay_id::text)),
      '{data,paymentId}',
      to_jsonb(overpay_id::text)
    ),
    '{data,paymentNumber}',
    to_jsonb('P213-RPC-OVERPAY'::text)
  );
  overpay_payload := jsonb_set(overpay_payload, '{data,totalAmountMinor}', '7000'::jsonb);
  overpay_payload := jsonb_set(overpay_payload, '{data,offlineTransactionId}', to_jsonb('phase21-3-rpc-payment-overpay'::text));
  overpay_payload := jsonb_set(overpay_payload, '{data,splits,0,id}', to_jsonb('30000000-0000-0000-0000-0000000005f2'::text));
  overpay_payload := jsonb_set(overpay_payload, '{data,splits,0,paymentId}', to_jsonb(overpay_id::text));
  overpay_payload := jsonb_set(overpay_payload, '{data,splits,0,amountMinor}', '7000'::jsonb);
  overpay_payload := jsonb_set(overpay_payload, '{data,history,0,id}', to_jsonb('30000000-0000-0000-0000-0000000005f3'::text));
  overpay_payload := jsonb_set(overpay_payload, '{data,history,0,paymentId}', to_jsonb(overpay_id::text));
  overpay_payload := jsonb_set(overpay_payload, '{data,transactionLedger,0,id}', to_jsonb('30000000-0000-0000-0000-0000000005f4'::text));
  overpay_payload := jsonb_set(overpay_payload, '{data,transactionLedger,0,entityId}', to_jsonb(overpay_id::text));
  overpay_payload := jsonb_set(overpay_payload, '{data,transactionLedger,0,amountMinor}', '7000'::jsonb);

  begin
    perform * from public.post_payment_aggregate(overpay_payload, 'phase21-3-rpc-payment-overpay');
    insert into phase21_3_rpc_results values ('payment_overpayment_rejected', false, 'Overpayment unexpectedly succeeded');
  exception when others then
    insert into phase21_3_rpc_results
    select
      'payment_overpayment_rejected',
      sqlerrm like '%PAYMENT_EXCEEDS_OUTSTANDING%'
        and (select count(*) from public.payments where id = rpc.overpay_id) = 0
        and (select remaining_amount_minor from public.invoices where id = rpc.invoice_id) = 6000,
      'Overpayment rejected without inserting payment or changing balance';
  end;
end rpc $$;

reset role;

set role authenticated;
select set_config(
  'request.jwt.claim.sub',
  (
    select auth_user_id
    from phase21_3_test_auth_users
    where owner_label = 'owner_b'
  ),
  false
);

do $$
declare
  payload jsonb := jsonb_build_object(
    'entityId', '30000000-0000-0000-0000-000000000601',
    'entityType', 'APPOINTMENT',
    'operation', 'UPSERT',
    'schemaVersion', 1,
    'updatedAt', to_char(now() at time zone 'utc', 'YYYY-MM-DD"T"HH24:MI:SS.MS'),
    'branchId', '11000000-0000-0000-0000-0000000000a1',
    'organizationId', '10000000-0000-0000-0000-0000000000a1',
    'entityVersion', 1,
    'data', jsonb_build_object(
      'appointmentNumber', 'A213-RPC-XTENANT',
      'date', current_date + 1,
      'startTime', '11:00:00',
      'endTime', '11:30:00',
      'durationMinutes', 30,
      'status', 'SCHEDULED',
      'source', 'WalkIn',
      'colorLabel', 'Default',
      'isWalkIn', true,
      'createdAt', to_char(now() at time zone 'utc', 'YYYY-MM-DD"T"HH24:MI:SS.MS')
    )
  );
begin
  begin
    perform * from public.upsert_appointment_aggregate(payload, 'phase21-3-rpc-cross-tenant');
    insert into phase21_3_rpc_results values ('owner_b_cross_tenant_rpc_denied', false, 'Owner B wrote Owner A appointment');
  exception when others then
    insert into phase21_3_rpc_results values ('owner_b_cross_tenant_rpc_denied', sqlerrm like '%RLS_DENIED%' or sqlstate = '42501', 'Owner B cross-tenant RPC denied');
  end;
end $$;

reset role;

set role anon;

do $$
declare
  payload jsonb := jsonb_build_object(
    'entityId', '30000000-0000-0000-0000-000000000701',
    'entityType', 'APPOINTMENT',
    'operation', 'UPSERT',
    'schemaVersion', 1,
    'updatedAt', to_char(now() at time zone 'utc', 'YYYY-MM-DD"T"HH24:MI:SS.MS'),
    'branchId', '11000000-0000-0000-0000-0000000000a1',
    'organizationId', '10000000-0000-0000-0000-0000000000a1',
    'entityVersion', 1,
    'data', jsonb_build_object(
      'appointmentNumber', 'A213-RPC-ANON',
      'date', current_date + 1,
      'startTime', '12:00:00',
      'endTime', '12:30:00',
      'durationMinutes', 30,
      'status', 'SCHEDULED',
      'source', 'WalkIn',
      'colorLabel', 'Default',
      'isWalkIn', true,
      'createdAt', to_char(now() at time zone 'utc', 'YYYY-MM-DD"T"HH24:MI:SS.MS')
    )
  );
begin
  begin
    perform * from public.upsert_appointment_aggregate(payload, 'phase21-3-rpc-anon');
    insert into phase21_3_rpc_results values ('anonymous_rpc_denied', false, 'Anonymous RPC write unexpectedly succeeded');
  exception when others then
    insert into phase21_3_rpc_results values ('anonymous_rpc_denied', true, 'Anonymous RPC write denied');
  end;
end $$;

reset role;

select check_name, passed, detail
from phase21_3_rpc_results
order by check_name;
