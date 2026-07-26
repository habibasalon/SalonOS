-- Phase 21.2: transactional appointment, invoice, and payment sync.
-- Additive only; do not edit the applied Phase 21 foundation migration.

create table if not exists public.appointments (
  id uuid primary key,
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  appointment_number text not null,
  customer_id uuid references public.customers(id) on delete restrict,
  resource_id uuid,
  employee_id uuid,
  appointment_date date not null,
  start_time time not null,
  end_time time not null,
  duration_minutes integer not null check (duration_minutes > 0),
  status text not null,
  source text,
  color_label text,
  is_walk_in boolean not null default false,
  parent_appointment_id uuid references public.appointments(id) on delete set null,
  recurrence_rule text,
  checked_in_at timestamptz,
  started_at timestamptz,
  completed_at timestamptz,
  customer_notes text,
  internal_notes text,
  invoice_id uuid,
  created_by uuid,
  updated_by uuid,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0),
  unique (branch_id, appointment_number)
);

create table if not exists public.appointment_services (
  id uuid primary key,
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  appointment_id uuid not null references public.appointments(id) on delete cascade,
  service_id uuid,
  service_name text,
  price_minor bigint not null check (price_minor >= 0),
  price_currency char(3) not null default 'PKR',
  duration_minutes integer not null check (duration_minutes > 0),
  sort_order integer not null default 0,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0),
  unique (appointment_id, service_id, sort_order)
);

create table if not exists public.appointment_timeline (
  id uuid primary key,
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  appointment_id uuid not null references public.appointments(id) on delete cascade,
  event_type text not null,
  note text,
  occurred_at timestamptz not null default now(),
  created_by uuid,
  created_at timestamptz not null default now(),
  version bigint not null default 1 check (version > 0)
);

create table if not exists public.invoices (
  id uuid primary key,
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  invoice_number text not null,
  customer_id uuid references public.customers(id) on delete restrict,
  appointment_id uuid references public.appointments(id) on delete set null,
  employee_id uuid,
  status text not null,
  subtotal_minor bigint not null check (subtotal_minor >= 0),
  discount_total_minor bigint not null default 0 check (discount_total_minor >= 0),
  tax_total_minor bigint not null default 0 check (tax_total_minor >= 0),
  grand_total_minor bigint not null check (grand_total_minor >= 0),
  paid_amount_minor bigint not null default 0 check (paid_amount_minor >= 0),
  remaining_amount_minor bigint not null default 0 check (remaining_amount_minor >= 0),
  currency char(3) not null default 'PKR',
  notes text,
  package_id uuid,
  gift_card_id uuid,
  coupon_id uuid,
  membership_id uuid,
  loyalty_points_used integer,
  loyalty_points_earned integer,
  sales_channel text,
  device_id text,
  cashier_id uuid,
  created_by uuid,
  updated_by uuid,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0),
  unique (branch_id, invoice_number),
  check (paid_amount_minor + remaining_amount_minor = grand_total_minor)
);

create table if not exists public.invoice_items (
  id uuid primary key,
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  invoice_id uuid not null references public.invoices(id) on delete cascade,
  item_type text not null,
  reference_id uuid,
  name text not null,
  quantity integer not null check (quantity > 0),
  unit_price_minor bigint not null check (unit_price_minor >= 0),
  discount_minor bigint not null default 0 check (discount_minor >= 0),
  tax_minor bigint not null default 0 check (tax_minor >= 0),
  line_total_minor bigint not null check (line_total_minor >= 0),
  currency char(3) not null default 'PKR',
  employee_id uuid,
  duration_minutes integer,
  notes text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0),
  unique (invoice_id, id)
);

create table if not exists public.invoice_discounts (
  id uuid primary key,
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  invoice_id uuid not null references public.invoices(id) on delete cascade,
  discount_type text not null,
  amount_minor bigint not null check (amount_minor >= 0),
  currency char(3) not null default 'PKR',
  reason text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0)
);

create table if not exists public.invoice_taxes (
  id uuid primary key,
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  invoice_id uuid not null references public.invoices(id) on delete cascade,
  tax_name text not null,
  rate_basis_points integer not null check (rate_basis_points between 0 and 10000),
  amount_minor bigint not null check (amount_minor >= 0),
  currency char(3) not null default 'PKR',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0)
);

create table if not exists public.invoice_status_history (
  id uuid primary key,
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  invoice_id uuid not null references public.invoices(id) on delete cascade,
  old_status text,
  new_status text not null,
  note text,
  changed_by uuid,
  changed_at timestamptz not null default now(),
  created_at timestamptz not null default now(),
  version bigint not null default 1 check (version > 0)
);

create table if not exists public.payments (
  id uuid primary key,
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  payment_number text not null,
  invoice_id uuid references public.invoices(id) on delete restrict,
  customer_id uuid references public.customers(id) on delete restrict,
  total_amount_minor bigint not null check (total_amount_minor > 0),
  currency char(3) not null default 'PKR',
  exchange_rate_basis_points integer not null default 10000 check (exchange_rate_basis_points > 0),
  received_at timestamptz not null,
  notes text,
  status text not null,
  receipt_id uuid,
  tip_amount_minor bigint check (tip_amount_minor is null or tip_amount_minor >= 0),
  service_charge_minor bigint check (service_charge_minor is null or service_charge_minor >= 0),
  cashback_minor bigint check (cashback_minor is null or cashback_minor >= 0),
  exchange_fee_minor bigint check (exchange_fee_minor is null or exchange_fee_minor >= 0),
  promotion_id uuid,
  coupon_id uuid,
  membership_id uuid,
  loyalty_transaction_id uuid,
  offline_transaction_id text,
  reconciliation_batch_id text,
  bank_settlement_date date,
  created_by uuid,
  updated_by uuid,
  approved_by uuid,
  device_id text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0),
  unique (branch_id, payment_number),
  unique (organization_id, offline_transaction_id)
);

create table if not exists public.payment_splits (
  id uuid primary key,
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  payment_id uuid not null references public.payments(id) on delete cascade,
  method text not null,
  amount_minor bigint not null check (amount_minor > 0),
  currency char(3) not null default 'PKR',
  reference_number text,
  approval_code text,
  gateway_response text,
  terminal_id text,
  payment_gateway text,
  gateway_transaction_id text,
  created_at timestamptz not null default now(),
  version bigint not null default 1 check (version > 0),
  unique (organization_id, gateway_transaction_id)
);

create table if not exists public.payment_history (
  id uuid primary key,
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  payment_id uuid not null references public.payments(id) on delete cascade,
  field_name text not null,
  old_value text,
  new_value text,
  changed_at timestamptz not null default now(),
  changed_by uuid,
  device_id text,
  created_at timestamptz not null default now(),
  version bigint not null default 1 check (version > 0)
);

create table if not exists public.transaction_ledger (
  id uuid primary key,
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  entity_type text not null,
  entity_id text not null,
  ledger_type text not null,
  amount_minor bigint not null,
  currency char(3) not null default 'PKR',
  created_by uuid,
  device_id text,
  created_at timestamptz not null default now(),
  version bigint not null default 1 check (version > 0)
);

create index if not exists idx_appointments_org_branch_updated on public.appointments(organization_id, branch_id, updated_at);
create index if not exists idx_appointment_services_appointment on public.appointment_services(appointment_id);
create index if not exists idx_invoices_org_branch_updated on public.invoices(organization_id, branch_id, updated_at);
create index if not exists idx_invoices_customer_status on public.invoices(customer_id, status);
create index if not exists idx_invoice_items_invoice on public.invoice_items(invoice_id);
create index if not exists idx_payments_org_branch_updated on public.payments(organization_id, branch_id, updated_at);
create index if not exists idx_payments_invoice on public.payments(invoice_id);
create index if not exists idx_payment_splits_payment on public.payment_splits(payment_id);
create index if not exists idx_transaction_ledger_entity on public.transaction_ledger(entity_type, entity_id);

do $$
declare
  table_name text;
begin
  foreach table_name in array array[
    'appointments',
    'appointment_services',
    'appointment_timeline',
    'invoices',
    'invoice_items',
    'invoice_discounts',
    'invoice_taxes',
    'invoice_status_history',
    'payments',
    'payment_splits',
    'payment_history',
    'transaction_ledger'
  ] loop
    execute format('alter table public.%I enable row level security', table_name);
    execute format('drop trigger if exists set_%I_updated_at on public.%I', table_name, table_name);
    if table_name not in ('appointment_timeline', 'invoice_status_history', 'payment_history', 'transaction_ledger') then
      execute format('create trigger set_%I_updated_at before update on public.%I for each row execute function public.set_updated_at()', table_name, table_name);
    end if;
    execute format('drop policy if exists %I_member_all on public.%I', table_name, table_name);
    execute format(
      'create policy %I_member_all on public.%I for all to authenticated using (public.user_is_org_member(organization_id)) with check (public.user_is_org_member(organization_id))',
      table_name,
      table_name
    );
  end loop;
end;
$$;

create or replace function public.require_jsonb_uuid(value jsonb, field_name text)
returns uuid
language plpgsql
stable
as $$
begin
  if value is null or value #>> '{}' is null or btrim(value #>> '{}') = '' then
    raise exception 'Missing required uuid field: %', field_name using errcode = '22023';
  end if;
  return (value #>> '{}')::uuid;
end;
$$;

create or replace function public.require_jsonb_bigint(value jsonb, field_name text)
returns bigint
language plpgsql
stable
as $$
begin
  if value is null or value #>> '{}' is null or btrim(value #>> '{}') = '' then
    raise exception 'Missing required bigint field: %', field_name using errcode = '22023';
  end if;
  return (value #>> '{}')::bigint;
end;
$$;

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
      or existing.operation <> target_operation then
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
  sort_idx integer := 0;
begin
  if not public.branch_belongs_to_current_user_org(branch, org_id) then
    raise exception 'RLS_DENIED' using errcode = '42501';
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

  if exists (select 1 from public.invoices where id = invoice and status in ('FINALIZED', 'PAID', 'VOIDED') and version > entity_version) then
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

  delete from public.invoice_items where invoice_id = invoice and not exists (
    select 1 from public.invoices locked where locked.id = invoice and locked.status in ('FINALIZED', 'PAID', 'VOIDED')
  );

  if not exists (select 1 from public.invoices locked where locked.id = invoice and locked.status in ('FINALIZED', 'PAID', 'VOIDED') and locked.version > entity_version) then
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
      )
      on conflict (id) do nothing;
    end loop;
  end if;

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
    where organization_id = org_id and idempotency_key = post_payment_aggregate.idempotency_key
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
        version = greatest(version, entity_version)
    where id = target_invoice
      and organization_id = org_id
      and branch_id = branch;
  end if;

  return query select * from public.record_sync_receipt(org_id, 'PAYMENT', payment::text, entity_version, 'UPSERT', idempotency_key, payload);
exception
  when unique_violation then
    return query select * from public.record_sync_receipt(org_id, 'PAYMENT', payment::text, entity_version, 'UPSERT', idempotency_key, payload);
end;
$$;
