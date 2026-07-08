# PHASE 0B — Canonical Database Design

This document details the canonical database design for SalonOS. It targets a highly scalable, multi-tenant, offline-first system capable of granular auditing.

> [!IMPORTANT]
> This is a design document only. No Room entities or Supabase migrations have been generated. Please review the schema below and provide approval.

## Standard Requirements

To ensure complete auditability, conflict resolution in offline sync, and strict accountability, **every table** strictly implements the following base columns:

- `id` (UUID): Primary Key, client-side generated (v4).
- `created_at` (TimestampTZ): When the record was created.
- `updated_at` (TimestampTZ): When the record was last modified.
- `deleted_at` (TimestampTZ): Nullable. Used as a tombstone for soft deletes.
- `created_by` (UUID): Nullable (for system actions). Foreign key to `users(id)`.
- `updated_by` (UUID): Nullable (for system actions). Foreign key to `users(id)`.

---

## Tables

### 1. branches
- **Purpose**: Defines physical salon locations. Essential for multi-tenancy.
- **Columns**: `id`, `name`, `address`, `phone`, `email`, `status`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Parent of almost all domain entities (employees, customers, invoices, etc.).
- **Indexes**: `idx_branches_status`
- **Future scalability**: Can support thousands of branches using Row Level Security (RLS) partitioned by `branch_id`.
- **Soft delete strategy**: If a branch is closed, `deleted_at` is set. Data is retained for historical reporting.
- **Audit strategy**: Tracked via `updated_by` when branch details are modified.

### 2. users
- **Purpose**: Authentication identities (linked to Supabase Auth). Decoupled from employees to allow a single user to manage multiple branches.
- **Columns**: `id` (matches Supabase auth UUID), `email`, `phone`, `status`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Associated with `employees` (a user acts as an employee at a branch) and `roles`.
- **Indexes**: `idx_users_email` (Unique)
- **Future scalability**: Standardized with OAuth providers.
- **Soft delete strategy**: Suspension is handled by setting `deleted_at`.
- **Audit strategy**: `updated_by` can track admin overrides.

### 3. roles
- **Purpose**: Defines RBAC (Role-Based Access Control) levels (e.g., Owner, Manager, Stylist).
- **Columns**: `id`, `name`, `description`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Maps to `permissions` via a junction table, assigned to `users` or `employees`.
- **Indexes**: `idx_roles_name` (Unique)
- **Future scalability**: Can support custom roles created by owners for specific branches.
- **Soft delete strategy**: `deleted_at` used to deprecate roles without breaking historical assignments.
- **Audit strategy**: Track changes to role definitions via `updated_by`.

### 4. permissions
- **Purpose**: Granular system actions (e.g., `invoice:create`, `inventory:adjust`).
- **Columns**: `id`, `action`, `description`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Mapped to `roles`.
- **Indexes**: `idx_permissions_action` (Unique)
- **Future scalability**: Hardcoded at the system level but flexible enough for feature-flagging.
- **Soft delete strategy**: System permissions are rarely deleted, but `deleted_at` acts as deprecation.
- **Audit strategy**: Protected system-level audit via `updated_by`.

### 5. employees
- **Purpose**: Staff members at a branch. An employee performs services and earns commission, independent of login access.
- **Columns**: `id`, `branch_id`, `user_id` (nullable), `role_id`, `first_name`, `last_name`, `status`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Belongs to `branches`. May link to `users`. Has a `roles`. Performs `appointments`.
- **Indexes**: `idx_employees_branch`, `idx_employees_user`
- **Future scalability**: Can represent contractors with different commission tiers.
- **Soft delete strategy**: Termination sets `deleted_at`. Historical invoices/appointments remain intact.
- **Audit strategy**: Creation and termination tracked strictly via `created_by` / `updated_by`.

### 6. customers
- **Purpose**: CRM profile for tracking clients, histories, and loyalty.
- **Columns**: `id`, `branch_id`, `first_name`, `last_name`, `phone`, `email`, `notes`, `status`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Belongs to `branches`. Books `appointments`. Billed on `invoice`.
- **Indexes**: `idx_customers_branch`, `idx_customers_phone`
- **Future scalability**: Can be elevated to cross-branch global customers if franchise architecture is enabled.
- **Soft delete strategy**: Privacy compliance (GDPR) via `deleted_at`, though hard anonymization may be needed later.
- **Audit strategy**: Tracked via `updated_by` to see which receptionist updated the profile.

### 7. service_categories
- **Purpose**: Organizes services for navigation and reporting.
- **Columns**: `id`, `branch_id`, `name`, `status`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Groups `services`. Belongs to `branches`.
- **Indexes**: `idx_service_categories_branch`
- **Future scalability**: Supports hierarchical categories (adding a `parent_id` later).
- **Soft delete strategy**: Archiving category sets `deleted_at`. Linked services remain but hide from POS.
- **Audit strategy**: Tracked via `updated_by`.

### 8. product_categories
- **Purpose**: Organizes retail and professional products.
- **Columns**: `id`, `branch_id`, `name`, `status`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Groups `products`. Belongs to `branches`.
- **Indexes**: `idx_product_categories_branch`
- **Future scalability**: Distinct from service categories to allow separate tax and commission routing.
- **Soft delete strategy**: Archiving category sets `deleted_at`.
- **Audit strategy**: Tracked via `updated_by`.

### 9. services
- **Purpose**: Billable actions performed by staff.
- **Columns**: `id`, `branch_id`, `service_category_id`, `name`, `description`, `price`, `duration_minutes`, `status`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Belongs to `branches` and `service_categories`. Detailed in `invoice_items`.
- **Indexes**: `idx_services_branch_category`
- **Future scalability**: Can support variant pricing (e.g., Senior Stylist vs Junior Stylist).
- **Soft delete strategy**: `deleted_at` ensures past invoices don't break when a service is discontinued.
- **Audit strategy**: Price changes heavily audited via `updated_by`.

### 10. products
- **Purpose**: Retail items sold or professional supplies used.
- **Columns**: `id`, `branch_id`, `product_category_id`, `name`, `sku`, `barcode`, `retail_price`, `status`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Belongs to `branches` and `product_categories`. Tracked in `inventory_movements`.
- **Indexes**: `idx_products_branch_sku`, `idx_products_barcode`
- **Future scalability**: Multi-variant products (size, color) supported by expanding schema.
- **Soft delete strategy**: `deleted_at` ensures past sales retain reference to the product name.
- **Audit strategy**: Price/SKU modifications tracked via `updated_by`.

### 11. appointments
- **Purpose**: Calendar bookings preventing double booking and driving workflow.
- **Columns**: `id`, `branch_id`, `customer_id`, `employee_id`, `service_id`, `start_time`, `end_time`, `status`, `notes`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Links `branches`, `customers`, `employees`, and `services`.
- **Indexes**: `idx_appointments_branch_time`, `idx_appointments_employee_time`
- **Future scalability**: Can expand to multi-service or group bookings.
- **Soft delete strategy**: Cancellations/reschedules can use status updates; true errors use `deleted_at`.
- **Audit strategy**: Highly critical. `updated_by` tracks who moved/cancelled a booking.

### 12. invoice
- **Purpose**: The financial record of a transaction.
- **Columns**: `id`, `branch_id`, `customer_id`, `employee_id` (cashier), `subtotal`, `tax_total`, `discount_total`, `total_amount`, `status`, `issued_at`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Contains `invoice_items`. Paid via `payments`. Links `branches`, `customers`, `employees`.
- **Indexes**: `idx_invoice_branch_issued`
- **Future scalability**: Core object for accounting integrations (QuickBooks/Xero).
- **Soft delete strategy**: Voiding an invoice relies on `status = voided` rather than `deleted_at` for strict financial compliance, though `deleted_at` is present for structural consistency.
- **Audit strategy**: Any modification to a finalized invoice tracked via `updated_by` (highly restricted).

### 13. invoice_items
- **Purpose**: Line items detailing services or products sold on an invoice.
- **Columns**: `id`, `invoice_id`, `item_type` (service/product), `service_id` (nullable), `product_id` (nullable), `employee_id` (provider), `quantity`, `unit_price`, `discount`, `line_total`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Belongs to `invoice`. References `services`, `products`, `employees`.
- **Indexes**: `idx_invoice_items_invoice`
- **Future scalability**: Crucial for employee commission calculations based on line-item provider.
- **Soft delete strategy**: `deleted_at` used if an item is removed from a draft invoice.
- **Audit strategy**: Changes in unit price or discount tracked via `updated_by`.

### 14. payments
- **Purpose**: Records funds received against an invoice.
- **Columns**: `id`, `invoice_id`, `branch_id`, `payment_method` (cash/card), `amount`, `reference_number`, `status`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Belongs to `invoice` and `branches`.
- **Indexes**: `idx_payments_invoice`
- **Future scalability**: Can support split payments and external payment gateway IDs.
- **Soft delete strategy**: Financial record; `status = refunded` is preferred over `deleted_at`.
- **Audit strategy**: `created_by` tracks which cashier processed the payment.

### 15. expenses
- **Purpose**: Logs operational costs (e.g., supplies, utilities) for the register.
- **Columns**: `id`, `branch_id`, `employee_id`, `amount`, `category`, `description`, `receipt_image_url`, `status`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Belongs to `branches` and `employees`.
- **Indexes**: `idx_expenses_branch_date`
- **Future scalability**: Integration with receipt OCR scanning.
- **Soft delete strategy**: Rejected expenses marked via status; duplicates marked via `deleted_at`.
- **Audit strategy**: `updated_by` tracks who approved/rejected the expense.

### 16. settings
- **Purpose**: Key-value store for global or branch-level configuration (e.g., tax rates).
- **Columns**: `id`, `branch_id` (nullable), `setting_key`, `setting_value`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Belongs to `branches` (if null, applies globally).
- **Indexes**: `idx_settings_branch_key` (Unique)
- **Future scalability**: Can store complex JSON payloads for UI configurations.
- **Soft delete strategy**: `deleted_at` removes a configuration override.
- **Audit strategy**: Crucial. `updated_by` tracks who changed the tax rate.

### 17. inventory_movements
- **Purpose**: Ledger of stock changes (restock, deduction, manual adjustment). Replaces a static "inventory" table to provide a full event-sourced history.
- **Columns**: `id`, `branch_id`, `product_id`, `movement_type` (in/out/adjust), `quantity`, `reason`, `reference_id` (e.g., invoice_id), `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Belongs to `branches` and `products`.
- **Indexes**: `idx_inventory_movements_product`
- **Future scalability**: Current stock is a SUM() of movements. Highly scalable and prevents race conditions.
- **Soft delete strategy**: Movements are immutable. `deleted_at` is only for extreme error corrections.
- **Audit strategy**: `created_by` tracks who performed a manual count.

### 18. loyalty_transactions
- **Purpose**: Audit log of points earned or spent.
- **Columns**: `id`, `customer_id`, `invoice_id` (nullable), `points_change`, `reason`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Belongs to `customers` and `invoice`.
- **Indexes**: `idx_loyalty_transactions_customer`
- **Future scalability**: Current points balance is a SUM() of this ledger.
- **Soft delete strategy**: Ledger entries are immutable. Reversals use a new negative transaction.
- **Audit strategy**: `created_by` tracks who awarded manual points.

### 19. notifications
- **Purpose**: Queue and history for SMS, Email, or Push notifications sent to customers/staff.
- **Columns**: `id`, `branch_id`, `user_id` (nullable), `customer_id` (nullable), `type`, `payload`, `scheduled_for`, `sent_at`, `status`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Links to `branches`, `users`, `customers`.
- **Indexes**: `idx_notifications_status`
- **Future scalability**: Can be processed by edge functions via cron triggers.
- **Soft delete strategy**: `deleted_at` cancels a pending notification.
- **Audit strategy**: `created_by` tracks who triggered a manual blast.

### 20. receipts
- **Purpose**: Stores configurations and templates for ESC/POS printing layouts.
- **Columns**: `id`, `branch_id`, `name`, `header_text`, `footer_text`, `logo_url`, `is_default`, `status`, `created_at`, `updated_at`, `deleted_at`, `created_by`, `updated_by`
- **Relationships**: Belongs to `branches`.
- **Indexes**: `idx_receipts_branch`
- **Future scalability**: Can store raw JSON templates for dynamic receipt formatting engines.
- **Soft delete strategy**: `deleted_at` archives an old template.
- **Audit strategy**: `updated_by` tracks who modified the legal footer text.

---

## Entity Relationship Diagram

```mermaid
erDiagram
    BRANCHES ||--o{ EMPLOYEES : employs
    BRANCHES ||--o{ CUSTOMERS : registers
    BRANCHES ||--o{ SERVICE_CATEGORIES : has
    BRANCHES ||--o{ PRODUCT_CATEGORIES : has
    BRANCHES ||--o{ SERVICES : offers
    BRANCHES ||--o{ PRODUCTS : sells
    BRANCHES ||--o{ APPOINTMENTS : hosts
    BRANCHES ||--o{ INVOICE : issues
    BRANCHES ||--o{ PAYMENTS : processes
    BRANCHES ||--o{ EXPENSES : incurs
    BRANCHES ||--o{ SETTINGS : configures
    BRANCHES ||--o{ RECEIPTS : configures
    BRANCHES ||--o{ INVENTORY_MOVEMENTS : tracks

    USERS ||--o{ EMPLOYEES : "logs in as"
    USERS }o--o{ ROLES : assigned
    ROLES }o--o{ PERMISSIONS : grants

    CUSTOMERS ||--o{ APPOINTMENTS : books
    CUSTOMERS ||--o{ INVOICE : "billed to"
    CUSTOMERS ||--o{ LOYALTY_TRANSACTIONS : owns
    CUSTOMERS ||--o{ NOTIFICATIONS : receives

    EMPLOYEES ||--o{ APPOINTMENTS : performs
    EMPLOYEES ||--o{ INVOICE_ITEMS : "credited for"
    EMPLOYEES ||--o{ EXPENSES : logs
    
    SERVICE_CATEGORIES ||--o{ SERVICES : groups
    PRODUCT_CATEGORIES ||--o{ PRODUCTS : groups

    SERVICES ||--o{ INVOICE_ITEMS : "detailed in"
    PRODUCTS ||--o{ INVOICE_ITEMS : "detailed in"
    PRODUCTS ||--o{ INVENTORY_MOVEMENTS : "tracked in"

    INVOICE ||--|{ INVOICE_ITEMS : contains
    INVOICE ||--o{ PAYMENTS : "paid by"
    INVOICE ||--o| LOYALTY_TRANSACTIONS : generates
```
