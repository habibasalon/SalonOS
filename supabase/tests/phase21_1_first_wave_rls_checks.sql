-- Phase 21.1 first-wave RLS checks.
-- Run only against a dedicated non-production Supabase project.
-- Replace placeholder UUIDs with test users, organizations, and branches.

-- Owner A context:
-- set local request.jwt.claim.sub = '00000000-0000-0000-0000-0000000000a1';

-- Owner A can read Organization A rows.
-- select id, name from public.organizations where id = '10000000-0000-0000-0000-0000000000a1';
-- select id, first_name from public.customers where organization_id = '10000000-0000-0000-0000-0000000000a1';
-- select id, name from public.catalog_items where organization_id = '10000000-0000-0000-0000-0000000000a1';

-- Owner A cannot read Organization B rows.
-- select id, name from public.organizations where id = '20000000-0000-0000-0000-0000000000b1';
-- select id, first_name from public.customers where organization_id = '20000000-0000-0000-0000-0000000000b1';

-- Forged organization insert must be denied for Owner A.
-- insert into public.customers (id, organization_id, branch_id, first_name, last_name, version)
-- values (gen_random_uuid(), '20000000-0000-0000-0000-0000000000b1', '21000000-0000-0000-0000-0000000000b1', 'Forged', 'Customer', 1);

-- Owner B context:
-- set local request.jwt.claim.sub = '00000000-0000-0000-0000-0000000000b1';

-- Owner B cannot read Organization A rows.
-- select id, name from public.organizations where id = '10000000-0000-0000-0000-0000000000a1';
-- select id, first_name from public.customers where organization_id = '10000000-0000-0000-0000-0000000000a1';

-- Anonymous access should return no tenant business rows.
-- reset role;
-- select id from public.customers limit 1;
-- select id from public.catalog_items limit 1;
