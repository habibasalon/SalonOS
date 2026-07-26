-- Phase 21.3 hardening: preserve payment idempotency mismatch errors.
-- Additive follow-up; do not edit already-applied migrations and do not use production data.

create or replace function public.record_sync_receipt(
  target_organization_id uuid,
  target_entity_type text,
  target_entity_id text,
  target_entity_version bigint,
  target_operation text,
  target_idempotency_key text,
  target_payload jsonb
)
returns table(result text, version bigint)
language plpgsql
security definer
set search_path = public
as $$
declare
  existing public.sync_mutation_receipts%rowtype;
begin
  if not public.user_is_org_member(target_organization_id) then
    raise exception 'RLS_DENIED' using errcode = '42501';
  end if;

  select * into existing
  from public.sync_mutation_receipts
  where organization_id = target_organization_id
    and idempotency_key = target_idempotency_key;

  if found then
    if existing.entity_type <> target_entity_type
      or existing.entity_id <> target_entity_id
      or existing.entity_version <> target_entity_version
      or existing.operation <> target_operation
      or existing.payload <> target_payload then
      raise exception 'PAYMENT_IDEMPOTENCY_MISMATCH' using errcode = '23505';
    end if;
    return query select 'IDEMPOTENT_REPLAY'::text, existing.entity_version;
    return;
  end if;

  insert into public.sync_mutation_receipts(
    organization_id,
    entity_type,
    entity_id,
    entity_version,
    operation,
    idempotency_key,
    payload
  ) values (
    target_organization_id,
    target_entity_type,
    target_entity_id,
    target_entity_version,
    target_operation,
    target_idempotency_key,
    target_payload
  );

  return query select 'SUCCESS'::text, target_entity_version;
end;
$$;

create or replace function public.upsert_appointment_aggregate(payload jsonb, idempotency_key text)
returns table(result text, version bigint)
language plpgsql
security definer
set search_path = public
as $$
declare
  org_id uuid := public.require_jsonb_uuid(payload->'organizationId', 'organizationId');
  branch uuid := public.require_jsonb_uuid(payload->'branchId', 'branchId');
  appointment uuid := public.require_jsonb_uuid(payload->'entityId', 'entityId');
  entity_version bigint := public.require_jsonb_bigint(payload->'entityVersion', 'entityVersion');
  data jsonb := payload->'data';
  service jsonb;
  timeline_event jsonb;
  sort_idx integer := 0;
begin
  if not public.branch_belongs_to_current_user_org(branch, org_id) then
    raise exception 'RLS_DENIED' using errcode = '42501';
  end if;

  if exists (
    select 1 from public.sync_mutation_receipts
    where organization_id = org_id
      and public.sync_mutation_receipts.idempotency_key = upsert_appointment_aggregate.idempotency_key
  ) then
    return query select * from public.record_sync_receipt(org_id, 'APPOINTMENT', appointment::text, entity_version, 'UPSERT', idempotency_key, payload);
    return;
  end if;

  insert into public.appointments(
    id, organization_id, branch_id, appointment_number, customer_id, resource_id, employee_id,
    appointment_date, start_time, end_time, duration_minutes, status, source, color_label,
    is_walk_in, parent_appointment_id, recurrence_rule, checked_in_at, started_at, completed_at,
    customer_notes, internal_notes, invoice_id, created_by, updated_by, created_at, updated_at,
    deleted_at, version
  ) values (
    appointment, org_id, branch, data->>'appointmentNumber',
    nullif(data->>'customerId', '')::uuid, nullif(data->>'resourceId', '')::uuid, nullif(data->>'employeeId', '')::uuid,
    (data->>'date')::date, (data->>'startTime')::time, (data->>'endTime')::time,
    (data->>'durationMinutes')::integer, data->>'status', data->>'source', data->>'colorLabel',
    coalesce((data->>'isWalkIn')::boolean, false), nullif(data->>'parentAppointmentId', '')::uuid,
    data->>'recurrenceRule', nullif(data->>'checkedInAt', '')::timestamptz,
    nullif(data->>'startedAt', '')::timestamptz, nullif(data->>'completedAt', '')::timestamptz,
    data->>'customerNotes', data->>'internalNotes', nullif(data->>'invoiceId', '')::uuid,
    nullif(data->>'createdBy', '')::uuid, nullif(data->>'updatedBy', '')::uuid,
    coalesce(nullif(data->>'createdAt', '')::timestamptz, now()), (payload->>'updatedAt')::timestamptz,
    nullif(payload->>'deletedAt', '')::timestamptz, entity_version
  )
  on conflict (id) do update set
    appointment_number = excluded.appointment_number,
    customer_id = excluded.customer_id,
    resource_id = excluded.resource_id,
    employee_id = excluded.employee_id,
    appointment_date = excluded.appointment_date,
    start_time = excluded.start_time,
    end_time = excluded.end_time,
    duration_minutes = excluded.duration_minutes,
    status = excluded.status,
    source = excluded.source,
    color_label = excluded.color_label,
    is_walk_in = excluded.is_walk_in,
    parent_appointment_id = excluded.parent_appointment_id,
    recurrence_rule = excluded.recurrence_rule,
    checked_in_at = excluded.checked_in_at,
    started_at = excluded.started_at,
    completed_at = excluded.completed_at,
    customer_notes = excluded.customer_notes,
    internal_notes = excluded.internal_notes,
    invoice_id = excluded.invoice_id,
    updated_by = excluded.updated_by,
    updated_at = excluded.updated_at,
    deleted_at = excluded.deleted_at,
    version = excluded.version
  where public.appointments.organization_id = org_id;

  delete from public.appointment_services where appointment_id = appointment;
  for service in select * from jsonb_array_elements(coalesce(data->'services', '[]'::jsonb)) loop
    sort_idx := sort_idx + 1;
    insert into public.appointment_services(
      id, organization_id, branch_id, appointment_id, service_id, service_name,
      price_minor, price_currency, duration_minutes, sort_order, version
    ) values (
      coalesce(nullif(service->>'id', '')::uuid, gen_random_uuid()),
      org_id,
      branch,
      appointment,
      nullif(service->>'serviceId', '')::uuid,
      service->>'serviceName',
      (service->>'priceMinor')::bigint,
      coalesce(service->>'priceCurrency', 'PKR'),
      (service->>'durationMinutes')::integer,
      sort_idx,
      entity_version
    );
  end loop;

  delete from public.appointment_timeline where appointment_id = appointment;
  for timeline_event in select * from jsonb_array_elements(coalesce(data->'timeline', '[]'::jsonb)) loop
    insert into public.appointment_timeline(
      id, organization_id, branch_id, appointment_id, event_type, note, occurred_at, created_by, created_at, version
    ) values (
      public.require_jsonb_uuid(timeline_event->'id', 'timeline.id'),
      org_id,
      branch,
      appointment,
      timeline_event->>'eventType',
      timeline_event->>'note',
      coalesce(nullif(timeline_event->>'occurredAt', '')::timestamptz, now()),
      nullif(timeline_event->>'createdBy', '')::uuid,
      coalesce(nullif(timeline_event->>'createdAt', '')::timestamptz, now()),
      entity_version
    );
  end loop;

  return query select * from public.record_sync_receipt(org_id, 'APPOINTMENT', appointment::text, entity_version, 'UPSERT', idempotency_key, payload);
end;
$$;

create or replace function public.upsert_invoice_aggregate(payload jsonb, idempotency_key text)
returns table(result text, version bigint)
language plpgsql
security definer
set search_path = public
as $$
declare
  org_id uuid := public.require_jsonb_uuid(payload->'organizationId', 'organizationId');
  branch uuid := public.require_jsonb_uuid(payload->'branchId', 'branchId');
  invoice uuid := public.require_jsonb_uuid(payload->'entityId', 'entityId');
  entity_version bigint := public.require_jsonb_bigint(payload->'entityVersion', 'entityVersion');
  data jsonb := payload->'data';
  item jsonb;
begin
  if not public.branch_belongs_to_current_user_org(branch, org_id) then
    raise exception 'RLS_DENIED' using errcode = '42501';
  end if;

  if exists (
    select 1 from public.sync_mutation_receipts
    where organization_id = org_id
      and public.sync_mutation_receipts.idempotency_key = upsert_invoice_aggregate.idempotency_key
  ) then
    return query select * from public.record_sync_receipt(org_id, 'INVOICE', invoice::text, entity_version, 'UPSERT', idempotency_key, payload);
    return;
  end if;

  if exists (
    select 1 from public.invoices
    where id = invoice
      and organization_id = org_id
      and status in ('FINALIZED', 'PAID', 'VOIDED')
  ) then
    raise exception 'FINALIZED_INVOICE_CONFLICT' using errcode = '40001';
  end if;

  insert into public.invoices(
    id, organization_id, branch_id, invoice_number, customer_id, appointment_id, employee_id, status,
    subtotal_minor, discount_total_minor, tax_total_minor, grand_total_minor, paid_amount_minor,
    remaining_amount_minor, currency, notes, package_id, gift_card_id, coupon_id, membership_id,
    loyalty_points_used, loyalty_points_earned, sales_channel, device_id, cashier_id, created_by,
    updated_by, created_at, updated_at, deleted_at, version
  ) values (
    invoice, org_id, branch, data->>'invoiceNumber', nullif(data->>'customerId', '')::uuid,
    nullif(data->>'appointmentId', '')::uuid, nullif(data->>'employeeId', '')::uuid, data->>'status',
    (data->>'subtotalMinor')::bigint, coalesce((data->>'discountTotalMinor')::bigint, 0),
    coalesce((data->>'taxTotalMinor')::bigint, 0), (data->>'grandTotalMinor')::bigint,
    coalesce((data->>'paidAmountMinor')::bigint, 0), (data->>'remainingAmountMinor')::bigint,
    coalesce(data->>'currency', 'PKR'), data->>'notes', nullif(data->>'packageId', '')::uuid,
    nullif(data->>'giftCardId', '')::uuid, nullif(data->>'couponId', '')::uuid,
    nullif(data->>'membershipId', '')::uuid, nullif(data->>'loyaltyPointsUsed', '')::integer,
    nullif(data->>'loyaltyPointsEarned', '')::integer, data->>'salesChannel', data->>'deviceId',
    nullif(data->>'cashierId', '')::uuid, nullif(data->>'createdBy', '')::uuid,
    nullif(data->>'updatedBy', '')::uuid, coalesce(nullif(data->>'createdAt', '')::timestamptz, now()),
    (payload->>'updatedAt')::timestamptz, nullif(payload->>'deletedAt', '')::timestamptz, entity_version
  )
  on conflict (id) do update set
    status = excluded.status,
    paid_amount_minor = excluded.paid_amount_minor,
    remaining_amount_minor = excluded.remaining_amount_minor,
    notes = excluded.notes,
    updated_by = excluded.updated_by,
    updated_at = excluded.updated_at,
    deleted_at = excluded.deleted_at,
    version = excluded.version
  where public.invoices.organization_id = org_id
    and public.invoices.status not in ('FINALIZED', 'PAID', 'VOIDED');

  delete from public.invoice_items where invoice_id = invoice;

  for item in select * from jsonb_array_elements(coalesce(data->'items', '[]'::jsonb)) loop
    insert into public.invoice_items(
      id, organization_id, branch_id, invoice_id, item_type, reference_id, name, quantity,
      unit_price_minor, discount_minor, tax_minor, line_total_minor, currency, employee_id,
      duration_minutes, notes, version
    ) values (
      public.require_jsonb_uuid(item->'id', 'item.id'), org_id, branch, invoice, item->>'type',
      nullif(item->>'referenceId', '')::uuid, item->>'name', (item->>'quantity')::integer,
      (item->>'unitPriceMinor')::bigint, coalesce((item->>'discountMinor')::bigint, 0),
      coalesce((item->>'taxMinor')::bigint, 0), (item->>'lineTotalMinor')::bigint,
      coalesce(item->>'currency', data->>'currency', 'PKR'), nullif(item->>'employeeId', '')::uuid,
      nullif(item->>'durationMinutes', '')::integer, item->>'notes', entity_version
    );
  end loop;

  return query select * from public.record_sync_receipt(org_id, 'INVOICE', invoice::text, entity_version, 'UPSERT', idempotency_key, payload);
end;
$$;

create or replace function public.post_payment_aggregate(payload jsonb, idempotency_key text)
returns table(result text, version bigint)
language plpgsql
security definer
set search_path = public
as $$
declare
  org_id uuid := public.require_jsonb_uuid(payload->'organizationId', 'organizationId');
  branch uuid := public.require_jsonb_uuid(payload->'branchId', 'branchId');
  payment uuid := public.require_jsonb_uuid(payload->'entityId', 'entityId');
  entity_version bigint := public.require_jsonb_bigint(payload->'entityVersion', 'entityVersion');
  data jsonb := payload->'data';
  target_invoice uuid := nullif(data->>'invoiceId', '')::uuid;
  amount_minor bigint := (data->>'totalAmountMinor')::bigint;
  invoice_row public.invoices%rowtype;
  split jsonb;
  history jsonb;
  ledger jsonb;
begin
  if not public.branch_belongs_to_current_user_org(branch, org_id) then
    raise exception 'RLS_DENIED' using errcode = '42501';
  end if;

  if exists (
    select 1 from public.sync_mutation_receipts
    where organization_id = org_id
      and public.sync_mutation_receipts.idempotency_key = post_payment_aggregate.idempotency_key
  ) then
    return query select * from public.record_sync_receipt(org_id, 'PAYMENT', payment::text, entity_version, 'UPSERT', idempotency_key, payload);
    return;
  end if;

  if target_invoice is not null then
    select * into invoice_row
    from public.invoices
    where id = target_invoice
      and organization_id = org_id
      and branch_id = branch
    for update;

    if not found then
      raise exception 'Wrong organization or missing invoice' using errcode = '23503';
    end if;

    if invoice_row.remaining_amount_minor < amount_minor then
      raise exception 'PAYMENT_EXCEEDS_OUTSTANDING' using errcode = '22003';
    end if;
  end if;

  insert into public.payments(
    id, organization_id, branch_id, payment_number, invoice_id, customer_id, total_amount_minor,
    currency, exchange_rate_basis_points, received_at, notes, status, receipt_id, tip_amount_minor,
    service_charge_minor, cashback_minor, exchange_fee_minor, promotion_id, coupon_id, membership_id,
    loyalty_transaction_id, offline_transaction_id, reconciliation_batch_id, bank_settlement_date,
    created_by, updated_by, approved_by, device_id, created_at, updated_at, deleted_at, version
  ) values (
    payment, org_id, branch, data->>'paymentNumber', target_invoice, nullif(data->>'customerId', '')::uuid,
    amount_minor, coalesce(data->>'currency', 'PKR'), coalesce((data->>'exchangeRateBasisPoints')::integer, 10000),
    to_timestamp((data->>'receivedAt')::double precision / 1000.0), data->>'notes', data->>'status',
    nullif(data->>'receiptId', '')::uuid, nullif(data->>'tipAmountMinor', '')::bigint,
    nullif(data->>'serviceChargeMinor', '')::bigint, nullif(data->>'cashbackMinor', '')::bigint,
    nullif(data->>'exchangeFeeMinor', '')::bigint, nullif(data->>'promotionId', '')::uuid,
    nullif(data->>'couponId', '')::uuid, nullif(data->>'membershipId', '')::uuid,
    nullif(data->>'loyaltyTransactionId', '')::uuid, data->>'offlineTransactionId',
    data->>'reconciliationBatchId', nullif(data->>'bankSettlementDate', '')::date,
    nullif(data->>'createdBy', '')::uuid, nullif(data->>'updatedBy', '')::uuid,
    nullif(data->>'approvedBy', '')::uuid, data->>'deviceId',
    to_timestamp((data->>'createdAt')::double precision / 1000.0),
    to_timestamp((data->>'updatedAt')::double precision / 1000.0),
    nullif(data->>'deletedAt', '')::timestamptz, entity_version
  );

  for split in select * from jsonb_array_elements(coalesce(data->'splits', '[]'::jsonb)) loop
    insert into public.payment_splits(
      id, organization_id, branch_id, payment_id, method, amount_minor, currency, reference_number,
      approval_code, gateway_response, terminal_id, payment_gateway, gateway_transaction_id, version
    ) values (
      public.require_jsonb_uuid(split->'id', 'split.id'), org_id, branch, payment, split->>'method',
      (split->>'amountMinor')::bigint, coalesce(split->>'currency', data->>'currency', 'PKR'),
      split->>'referenceNumber', split->>'approvalCode', split->>'gatewayResponse',
      split->>'terminalId', split->>'paymentGateway', split->>'gatewayTransactionId', entity_version
    );
  end loop;

  for history in select * from jsonb_array_elements(coalesce(data->'history', '[]'::jsonb)) loop
    insert into public.payment_history(
      id, organization_id, branch_id, payment_id, field_name, old_value, new_value,
      changed_at, changed_by, device_id, version
    ) values (
      public.require_jsonb_uuid(history->'id', 'history.id'), org_id, branch, payment,
      history->>'fieldName', history->>'oldValue', history->>'newValue',
      to_timestamp((history->>'timestamp')::double precision / 1000.0),
      nullif(history->>'changedBy', '')::uuid, history->>'deviceId', entity_version
    );
  end loop;

  for ledger in select * from jsonb_array_elements(coalesce(data->'transactionLedger', '[]'::jsonb)) loop
    insert into public.transaction_ledger(
      id, organization_id, branch_id, entity_type, entity_id, ledger_type, amount_minor,
      currency, created_by, device_id, created_at, version
    ) values (
      public.require_jsonb_uuid(ledger->'id', 'ledger.id'), org_id, branch, ledger->>'entityType',
      ledger->>'entityId', ledger->>'type', (ledger->>'amountMinor')::bigint,
      coalesce(ledger->>'currency', data->>'currency', 'PKR'),
      nullif(ledger->>'createdBy', '')::uuid, ledger->>'deviceId',
      to_timestamp((ledger->>'createdAt')::double precision / 1000.0), entity_version
    );
  end loop;

  if target_invoice is not null then
    update public.invoices
    set paid_amount_minor = paid_amount_minor + amount_minor,
        remaining_amount_minor = remaining_amount_minor - amount_minor,
        status = case when remaining_amount_minor - amount_minor = 0 then 'PAID' else 'PARTIALLY_PAID' end,
        updated_at = now(),
        version = greatest(public.invoices.version, entity_version)
    where id = target_invoice
      and organization_id = org_id
      and branch_id = branch;
  end if;

  return query select * from public.record_sync_receipt(org_id, 'PAYMENT', payment::text, entity_version, 'UPSERT', idempotency_key, payload);
exception
  when unique_violation then
    if sqlerrm like '%PAYMENT_IDEMPOTENCY_MISMATCH%' then
      raise exception 'PAYMENT_IDEMPOTENCY_MISMATCH' using errcode = '23505';
    end if;
    raise exception 'FINANCIAL_MANUAL_REVIEW' using errcode = '23505';
end;
$$;
