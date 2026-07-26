-- Phase 21.2 verification: financial sync schema, RLS, RPCs, and money column types.
-- Safe to run against the linked non-production project. Does not print secrets.

with expected(table_name) as (
  values
    ('appointments'),
    ('appointment_services'),
    ('appointment_timeline'),
    ('invoices'),
    ('invoice_items'),
    ('invoice_discounts'),
    ('invoice_taxes'),
    ('invoice_status_history'),
    ('payments'),
    ('payment_splits'),
    ('payment_history'),
    ('transaction_ledger')
)
select 'tables' as check_name, count(*) as observed_count
from expected e
join information_schema.tables t
  on t.table_schema = 'public'
 and t.table_name = e.table_name
union all
select 'rls', count(*)
from expected e
join pg_class c on c.relname = e.table_name
join pg_namespace n on n.oid = c.relnamespace and n.nspname = 'public'
where c.relrowsecurity
union all
select 'rpcs', count(*)
from pg_proc p
join pg_namespace n on n.oid = p.pronamespace and n.nspname = 'public'
where p.proname in ('upsert_appointment_aggregate', 'upsert_invoice_aggregate', 'post_payment_aggregate')
union all
select 'unsafe_numeric_money', count(*)
from information_schema.columns
where table_schema = 'public'
  and table_name in ('invoices', 'invoice_items', 'invoice_discounts', 'invoice_taxes', 'payments', 'payment_splits', 'transaction_ledger')
  and (
    column_name like '%amount%'
    or column_name like '%total%'
    or column_name like '%price%'
    or column_name like '%rate%'
  )
  and data_type in ('numeric', 'real', 'double precision')
order by check_name;
