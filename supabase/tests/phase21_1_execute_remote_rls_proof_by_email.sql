create temp table phase21_rls_results (
  check_name text primary key,
  passed boolean not null,
  detail text not null
);

create temp table phase21_test_auth_users (
  owner_label text primary key,
  auth_user_id text not null
);

insert into phase21_test_auth_users (owner_label, auth_user_id)
select 'owner_a', id::text
from auth.users
where lower(email) = 'ahad1@gmail.com'
order by created_at desc
limit 1;

insert into phase21_test_auth_users (owner_label, auth_user_id)
select 'owner_b', id::text
from auth.users
where lower(email) = 'ahad2@gmail.com'
order by created_at desc
limit 1;

grant select, insert, update on phase21_rls_results to authenticated;
grant select, insert, update on phase21_rls_results to anon;
grant select on phase21_test_auth_users to authenticated;

set role authenticated;
select set_config(
  'request.jwt.claim.sub',
  (
    select auth_user_id
    from phase21_test_auth_users
    where owner_label = 'owner_a'
  ),
  false
);

insert into phase21_rls_results
select
  'owner_a_reads_org_a',
  (select count(*) from public.organizations where id = '10000000-0000-0000-0000-0000000000a1') = 1,
  'Owner A can read Organization A';

insert into phase21_rls_results
select
  'owner_a_cannot_read_org_b',
  (select count(*) from public.organizations where id = '20000000-0000-0000-0000-0000000000b1') = 0,
  'Owner A cross-org read count must be zero';

do $$
begin
  begin
    insert into public.customers (
      id,
      organization_id,
      branch_id,
      first_name,
      last_name,
      version
    ) values (
      gen_random_uuid(),
      '20000000-0000-0000-0000-0000000000b1',
      '21000000-0000-0000-0000-0000000000b1',
      'Forged',
      'A',
      1
    );
    insert into phase21_rls_results values (
      'owner_a_cannot_write_org_b',
      false,
      'Owner A forged write unexpectedly succeeded'
    );
  exception when others then
    insert into phase21_rls_results values (
      'owner_a_cannot_write_org_b',
      true,
      'Owner A forged write denied'
    );
  end;
end $$;

reset role;

set role authenticated;
select set_config(
  'request.jwt.claim.sub',
  (
    select auth_user_id
    from phase21_test_auth_users
    where owner_label = 'owner_b'
  ),
  false
);

insert into phase21_rls_results
select
  'owner_b_reads_org_b',
  (select count(*) from public.organizations where id = '20000000-0000-0000-0000-0000000000b1') = 1,
  'Owner B can read Organization B';

insert into phase21_rls_results
select
  'owner_b_cannot_read_org_a',
  (select count(*) from public.organizations where id = '10000000-0000-0000-0000-0000000000a1') = 0,
  'Owner B cross-org read count must be zero';

do $$
begin
  begin
    insert into public.customers (
      id,
      organization_id,
      branch_id,
      first_name,
      last_name,
      version
    ) values (
      gen_random_uuid(),
      '10000000-0000-0000-0000-0000000000a1',
      '11000000-0000-0000-0000-0000000000a1',
      'Forged',
      'B',
      1
    );
    insert into phase21_rls_results values (
      'owner_b_cannot_write_org_a',
      false,
      'Owner B forged write unexpectedly succeeded'
    );
  exception when others then
    insert into phase21_rls_results values (
      'owner_b_cannot_write_org_a',
      true,
      'Owner B forged write denied'
    );
  end;
end $$;

reset role;

set role anon;

insert into phase21_rls_results
select
  'anonymous_cannot_read_customers',
  (select count(*) from public.customers) = 0,
  'Anonymous customer count must be zero';

insert into phase21_rls_results
select
  'anonymous_cannot_read_catalog',
  (select count(*) from public.catalog_items) = 0,
  'Anonymous catalog count must be zero';

reset role;

select check_name, passed, detail
from phase21_rls_results
order by check_name;
