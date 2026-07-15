-- Run only against a dedicated development/test Supabase project.
-- Replace the UUID placeholders with test users and orgs created for the test.

-- 1. Allowed own-organization read.
-- set local request.jwt.claim.sub = '00000000-0000-0000-0000-000000000001';
-- select * from public.customers where organization_id = '10000000-0000-0000-0000-000000000001';

-- 2. Denied cross-organization read.
-- set local request.jwt.claim.sub = '00000000-0000-0000-0000-000000000001';
-- select * from public.customers where organization_id = '20000000-0000-0000-0000-000000000001';

-- 3. Allowed own-organization insert.
-- insert into public.customers (
--   id, organization_id, branch_id, first_name, last_name, version
-- ) values (
--   gen_random_uuid(),
--   '10000000-0000-0000-0000-000000000001',
--   '11000000-0000-0000-0000-000000000001',
--   'Test',
--   'Customer',
--   1
-- );

-- 4. Denied forged organization insert.
-- insert into public.customers (
--   id, organization_id, branch_id, first_name, last_name, version
-- ) values (
--   gen_random_uuid(),
--   '20000000-0000-0000-0000-000000000001',
--   '21000000-0000-0000-0000-000000000001',
--   'Forged',
--   'Customer',
--   1
-- );

-- 5. Denied anonymous access.
-- reset role;
-- select * from public.customers limit 1;
