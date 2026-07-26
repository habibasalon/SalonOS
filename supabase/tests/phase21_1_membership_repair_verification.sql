select jsonb_build_object(
  'org_a_active',
  (
    select count(*)
    from public.organization_memberships
    where organization_id = '10000000-0000-0000-0000-0000000000a1'
      and status = 'active'
  ),
  'org_b_active',
  (
    select count(*)
    from public.organization_memberships
    where organization_id = '20000000-0000-0000-0000-0000000000b1'
      and status = 'active'
  ),
  'org_a_suffix',
  (
    select right(auth_user_id::text, 4)
    from public.organization_memberships
    where organization_id = '10000000-0000-0000-0000-0000000000a1'
      and status = 'active'
    limit 1
  ),
  'org_b_suffix',
  (
    select right(auth_user_id::text, 4)
    from public.organization_memberships
    where organization_id = '20000000-0000-0000-0000-0000000000b1'
      and status = 'active'
    limit 1
  )
) as membership_summary;
