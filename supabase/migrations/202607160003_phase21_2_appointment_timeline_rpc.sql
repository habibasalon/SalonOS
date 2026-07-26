-- Phase 21.2 hardening: appointment aggregate RPC includes timeline rows.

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
      and idempotency_key = upsert_appointment_aggregate.idempotency_key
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
