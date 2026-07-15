-- Phase 21: production Supabase sync foundation.
-- This migration intentionally stores only business/sync data. Staff PIN
-- credential rows and live printer/Bluetooth state do not belong here.

create extension if not exists "pgcrypto";

create or replace function public.set_updated_at()
returns trigger
language plpgsql
as $$
begin
  new.updated_at = now();
  return new;
end;
$$;

create table if not exists public.organizations (
  id uuid primary key default gen_random_uuid(),
  name text not null,
  status text not null default 'active' check (status in ('active', 'suspended', 'archived')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.organization_memberships (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  auth_user_id uuid not null references auth.users(id) on delete cascade,
  role text not null check (role in ('owner', 'admin', 'manager', 'viewer')),
  status text not null default 'active' check (status in ('active', 'invited', 'suspended', 'revoked')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (organization_id, auth_user_id)
);

create table if not exists public.branches (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  name text not null,
  branch_code text not null,
  status text not null default 'active' check (status in ('active', 'inactive', 'archived')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0),
  unique (organization_id, branch_code)
);

create table if not exists public.device_registrations (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid references public.branches(id) on delete set null,
  device_id text not null,
  device_name text not null,
  platform text not null check (platform in ('android', 'web', 'ios', 'unknown')),
  last_seen_at timestamptz,
  status text not null default 'active' check (status in ('active', 'revoked', 'pending')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (organization_id, device_id)
);

create table if not exists public.business_profiles (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid references public.branches(id) on delete cascade,
  business_name text not null,
  phone text,
  email text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0)
);

create table if not exists public.business_hours (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  day_of_week text not null,
  is_open boolean not null default true,
  open_time time,
  close_time time,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0),
  unique (branch_id, day_of_week)
);

create table if not exists public.receipt_settings (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  characters_per_line integer not null check (characters_per_line between 24 and 64),
  default_copies integer not null default 1 check (default_copies between 1 and 5),
  cutter_enabled boolean not null default false,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0),
  unique (branch_id)
);

create table if not exists public.invoice_settings (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  invoice_prefix text not null,
  next_invoice_sequence bigint not null default 1 check (next_invoice_sequence > 0),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0),
  unique (branch_id)
);

create table if not exists public.appointment_settings (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  slot_duration_minutes integer not null check (slot_duration_minutes > 0),
  default_appointment_duration_minutes integer not null check (default_appointment_duration_minutes > 0),
  prevent_double_booking boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0),
  unique (branch_id)
);

create table if not exists public.tax_settings (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  tax_name text not null,
  tax_enabled boolean not null default false,
  tax_rate_basis_points integer not null default 0 check (tax_rate_basis_points between 0 and 10000),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0),
  unique (branch_id)
);

create table if not exists public.device_settings (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  device_id text not null,
  device_name text not null,
  device_role text not null default 'pos',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0),
  unique (organization_id, device_id)
);

create table if not exists public.staff_roles (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid references public.branches(id) on delete cascade,
  name text not null,
  role_type text not null,
  permissions jsonb not null default '[]'::jsonb,
  status text not null default 'active',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0)
);

create table if not exists public.staff_members (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid references public.branches(id) on delete set null,
  role_id uuid references public.staff_roles(id) on delete set null,
  display_name text not null,
  phone text,
  email text,
  status text not null default 'active',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0)
);

create table if not exists public.customers (
  id uuid primary key,
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  first_name text not null,
  last_name text not null default '',
  phone text,
  email text,
  notes text,
  loyalty_points integer not null default 0,
  total_visits integer not null default 0,
  total_spent_minor bigint not null default 0,
  total_spent_currency char(3) not null default 'PKR',
  status text not null default 'active',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0)
);

create table if not exists public.catalog_categories (
  id uuid primary key,
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  name text not null,
  description text,
  type text,
  sort_order integer not null default 0,
  status text not null default 'active',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0)
);

create table if not exists public.catalog_items (
  id uuid primary key,
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  category_id uuid references public.catalog_categories(id) on delete set null,
  item_type text not null check (item_type in ('service', 'product')),
  sku text,
  barcode text,
  name text not null,
  description text,
  status text not null default 'active',
  base_price_minor bigint not null check (base_price_minor >= 0),
  base_price_currency char(3) not null default 'PKR',
  cost_price_minor bigint check (cost_price_minor is null or cost_price_minor >= 0),
  cost_price_currency char(3),
  tax_rate_basis_points integer not null default 0 check (tax_rate_basis_points between 0 and 10000),
  track_inventory boolean not null default false,
  stock_quantity integer not null default 0,
  low_stock_threshold integer,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0),
  unique (organization_id, sku),
  unique (organization_id, barcode)
);

create table if not exists public.stock_movements (
  id uuid primary key,
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid not null references public.branches(id) on delete cascade,
  catalog_item_id uuid not null references public.catalog_items(id) on delete restrict,
  movement_type text not null,
  quantity_delta integer not null,
  reason text,
  reference_type text,
  reference_id uuid,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  deleted_at timestamptz,
  version bigint not null default 1 check (version > 0)
);

create table if not exists public.sync_mutation_receipts (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  entity_type text not null,
  entity_id text not null,
  entity_version bigint not null,
  operation text not null check (operation in ('UPSERT', 'DELETE')),
  idempotency_key text not null,
  applied_at timestamptz not null default now(),
  payload jsonb not null,
  unique (organization_id, idempotency_key)
);

create table if not exists public.sync_conflicts (
  id uuid primary key default gen_random_uuid(),
  organization_id uuid not null references public.organizations(id) on delete cascade,
  branch_id uuid references public.branches(id) on delete cascade,
  entity_type text not null,
  entity_id text not null,
  local_version bigint,
  remote_version bigint,
  state text not null default 'unresolved' check (state in ('unresolved', 'keep_local', 'keep_remote', 'manual_merge', 'resolved')),
  safe_message text not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  resolved_at timestamptz
);

create or replace function public.current_user_organization_ids()
returns setof uuid
language sql
security definer
set search_path = public
as $$
  select organization_id
  from public.organization_memberships
  where auth_user_id = auth.uid()
    and status = 'active';
$$;

create or replace function public.user_is_org_member(target_organization_id uuid)
returns boolean
language sql
stable
security definer
set search_path = public
as $$
  select exists (
    select 1
    from public.organization_memberships
    where organization_id = target_organization_id
      and auth_user_id = auth.uid()
      and status = 'active'
  );
$$;

create or replace function public.branch_belongs_to_current_user_org(target_branch_id uuid, target_organization_id uuid)
returns boolean
language sql
stable
security definer
set search_path = public
as $$
  select exists (
    select 1
    from public.branches b
    where b.id = target_branch_id
      and b.organization_id = target_organization_id
      and public.user_is_org_member(target_organization_id)
  );
$$;

create index if not exists idx_org_memberships_auth_user on public.organization_memberships(auth_user_id);
create index if not exists idx_branches_org on public.branches(organization_id);
create index if not exists idx_customers_org_branch_updated on public.customers(organization_id, branch_id, updated_at);
create index if not exists idx_catalog_items_org_branch_updated on public.catalog_items(organization_id, branch_id, updated_at);
create index if not exists idx_stock_movements_org_branch_created on public.stock_movements(organization_id, branch_id, created_at);
create index if not exists idx_sync_conflicts_org_state on public.sync_conflicts(organization_id, state);

do $$
declare
  table_name text;
begin
  foreach table_name in array array[
    'organizations',
    'organization_memberships',
    'branches',
    'device_registrations',
    'business_profiles',
    'business_hours',
    'receipt_settings',
    'invoice_settings',
    'appointment_settings',
    'tax_settings',
    'device_settings',
    'staff_roles',
    'staff_members',
    'customers',
    'catalog_categories',
    'catalog_items',
    'stock_movements',
    'sync_mutation_receipts',
    'sync_conflicts'
  ] loop
    execute format('alter table public.%I enable row level security', table_name);
    execute format('drop trigger if exists set_%I_updated_at on public.%I', table_name, table_name);
    if table_name not in ('sync_mutation_receipts') then
      execute format('create trigger set_%I_updated_at before update on public.%I for each row execute function public.set_updated_at()', table_name, table_name);
    end if;
  end loop;
end;
$$;

drop policy if exists organizations_member_select on public.organizations;
create policy organizations_member_select on public.organizations
  for select to authenticated
  using (id in (select public.current_user_organization_ids()));

drop policy if exists organizations_member_update on public.organizations;
create policy organizations_member_update on public.organizations
  for update to authenticated
  using (public.user_is_org_member(id))
  with check (public.user_is_org_member(id));

drop policy if exists memberships_own_org_select on public.organization_memberships;
create policy memberships_own_org_select on public.organization_memberships
  for select to authenticated
  using (public.user_is_org_member(organization_id));

drop policy if exists memberships_own_org_insert on public.organization_memberships;
create policy memberships_own_org_insert on public.organization_memberships
  for insert to authenticated
  with check (public.user_is_org_member(organization_id));

drop policy if exists branches_member_all on public.branches;
create policy branches_member_all on public.branches
  for all to authenticated
  using (public.user_is_org_member(organization_id))
  with check (public.user_is_org_member(organization_id));

do $$
declare
  table_name text;
begin
  foreach table_name in array array[
    'device_registrations',
    'business_profiles',
    'business_hours',
    'receipt_settings',
    'invoice_settings',
    'appointment_settings',
    'tax_settings',
    'device_settings',
    'staff_roles',
    'staff_members',
    'customers',
    'catalog_categories',
    'catalog_items',
    'stock_movements',
    'sync_mutation_receipts',
    'sync_conflicts'
  ] loop
    execute format('drop policy if exists %I_member_all on public.%I', table_name, table_name);
    execute format(
      'create policy %I_member_all on public.%I for all to authenticated using (public.user_is_org_member(organization_id)) with check (public.user_is_org_member(organization_id))',
      table_name,
      table_name
    );
  end loop;
end;
$$;
