# SalonOS Canonical Data Model

This document serves as the single source of truth for every entity in SalonOS. It outlines the schema, relationships, ownership scope, and sync strategies required to maintain the offline-first, multi-branch architecture.

## Global Conventions

- **Primary Keys**: Every entity uses `id` as a UUID (`uuid_generate_v4()`).
- **Audit Fields**: Unless specified otherwise, every mutable entity contains:
  - `created_at` (TIMESTAMPTZ)
  - `updated_at` (TIMESTAMPTZ)
  - `deleted_at` (TIMESTAMPTZ)
  - `created_by` (UUID, references `users.id`)
  - `updated_by` (UUID, references `users.id`)
- **Soft Deletes**: Deletions set `deleted_at` instead of removing the row physically.
- **Sync Strategy**:
  - **Offline-First**: Pushed from local `Room` database via `sync_queue`.
  - **Cloud-Only**: Managed purely server-side (e.g., initial tenant setup).
- **Ownership Scope**:
  - **Organization**: Data shared across all branches (e.g., Customers, Services).
  - **Branch**: Data localized to a physical location (e.g., Appointments, Inventory).
  - **Global**: System-wide data (e.g., Auth, global permissions).
- **Mutability**:
  - **Mutable**: Standard CRUD records.
  - **Append-Only**: Immutable ledgers (financial/inventory) to eliminate sync conflicts.

---

## 1. Core Hierarchy

### 1.1 `organizations`
- **Purpose**: Top-level tenant representing the entire business (e.g., Habiba Salon Pvt Ltd).
- **Ownership**: Global
- **Sync Strategy**: Cloud-Only
- **Mutability**: Mutable
- **Columns**:
  - `id` (UUID, PK)
  - `name` (TEXT)
  - *Audit Fields*

### 1.2 `branches`
- **Purpose**: Physical salon locations belonging to an organization.
- **Ownership**: Organization
- **Sync Strategy**: Cloud-Only
- **Mutability**: Mutable
- **Columns**:
  - `id` (UUID, PK)
  - `organization_id` (UUID, FK -> organizations.id)
  - `name` (TEXT)
  - `address` (TEXT)
  - `phone` (TEXT)
  - `email` (TEXT)
  - `status` (Enum: `ACTIVE`, `INACTIVE`)
  - *Audit Fields*

---

## 2. Access Control & Staff

### 2.1 `users`
- **Purpose**: Application login identities tied to Supabase Auth.
- **Ownership**: Global
- **Sync Strategy**: Cloud-Only
- **Mutability**: Mutable
- **Columns**:
  - `id` (UUID, PK, FK -> auth.users.id)
  - `email` (TEXT, Unique)
  - `phone` (TEXT)
  - `status` (Enum: `ACTIVE`, `SUSPENDED`)
  - *Audit Fields*

### 2.2 `roles` & `permissions` & `role_permissions`
- **Purpose**: Role-Based Access Control (RBAC).
- **Ownership**: Organization
- **Sync Strategy**: Cloud-Only
- **Mutability**: Mutable
- **Details**: Standard many-to-many relationship mapping roles (e.g., Manager) to specific capabilities (e.g., `invoice.delete`).

### 2.3 `employees`
- **Purpose**: Staff members working at a specific branch.
- **Ownership**: Branch
- **Sync Strategy**: Cloud-Only (Read-Only Offline)
- **Mutability**: Mutable
- **Columns**:
  - `id` (UUID, PK)
  - `branch_id` (UUID, FK -> branches.id)
  - `user_id` (UUID, FK -> users.id, Nullable)
  - `role_id` (UUID, FK -> roles.id)
  - `first_name` (TEXT)
  - `last_name` (TEXT)
  - `status` (Enum: `ACTIVE`, `ON_LEAVE`, `TERMINATED`)
  - *Audit Fields*

---

## 3. Customer Relationship Management (CRM)

### 3.1 `customers`
- **Purpose**: Client profiles, shared across all branches of the salon.
- **Ownership**: Organization
- **Sync Strategy**: Offline-First
- **Mutability**: Mutable
- **Columns**:
  - `id` (UUID, PK)
  - `organization_id` (UUID, FK -> organizations.id)
  - `name` (TEXT)
  - `phone` (TEXT, Unique per organization)
  - `lifetime_spend` (NUMERIC, Cache)
  - `current_balance` (NUMERIC, Cache)
  - `loyalty_points` (INTEGER, Cache)
  - `visit_count` (INTEGER, Cache)
  - `last_visit` (TIMESTAMPTZ, Cache)
  - `preferred_employee` (UUID, FK -> employees.id)
  - `preferred_service` (UUID, FK -> services.id)
  - *Audit Fields*

---

## 4. Catalog

### 4.1 `categories`
- **Purpose**: Dynamic groupings for services and products.
- **Ownership**: Organization
- **Sync Strategy**: Cloud-Only (Read-Only Offline)
- **Mutability**: Mutable
- **Columns**:
  - `id` (UUID, PK)
  - `organization_id` (UUID, FK -> organizations.id)
  - `name` (TEXT) (e.g., Hair, Face, Wax, Products)
  - `type` (Enum: `SERVICE`, `PRODUCT`)
  - *Audit Fields*

### 4.2 `services`
- **Purpose**: Billable salon actions.
- **Ownership**: Organization
- **Sync Strategy**: Cloud-Only (Read-Only Offline)
- **Mutability**: Mutable
- **Columns**:
  - `id` (UUID, PK)
  - `organization_id` (UUID, FK -> organizations.id)
  - `category_id` (UUID, FK -> categories.id)
  - `name` (TEXT)
  - `duration` (INTEGER, Minutes)
  - `price` (NUMERIC)
  - `active` (BOOLEAN)
  - *Audit Fields*

### 4.3 `products`
- **Purpose**: Retail and professional inventory items.
- **Ownership**: Organization
- **Sync Strategy**: Cloud-Only (Read-Only Offline)
- **Mutability**: Mutable
- **Columns**:
  - `id` (UUID, PK)
  - `organization_id` (UUID, FK -> organizations.id)
  - `category_id` (UUID, FK -> categories.id)
  - `name` (TEXT)
  - `sku` (TEXT)
  - `barcode` (TEXT)
  - `retail_price` (NUMERIC)
  - `active` (BOOLEAN)
  - *Audit Fields*

---

## 5. Daily Operations

### 5.1 `appointments`
- **Purpose**: Calendar bookings.
- **Ownership**: Branch
- **Sync Strategy**: Offline-First
- **Mutability**: Mutable
- **Columns**:
  - `id` (UUID, PK)
  - `branch_id` (UUID, FK -> branches.id)
  - `customer_id` (UUID, FK -> customers.id)
  - `employee_id` (UUID, FK -> employees.id)
  - `service_id` (UUID, FK -> services.id)
  - `start_time` (TIMESTAMPTZ)
  - `end_time` (TIMESTAMPTZ)
  - `status` (Enum: `BOOKED`, `CONFIRMED`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`, `NO_SHOW`)
  - *Audit Fields*

---

## 6. Financial & Billing

### 6.1 `invoices`
- **Purpose**: Primary transaction record.
- **Ownership**: Branch
- **Sync Strategy**: Offline-First
- **Mutability**: Mutable
- **Columns**:
  - `id` (UUID, PK)
  - `branch_id` (UUID, FK -> branches.id)
  - `invoice_number` (TEXT, Unique per branch)
  - `customer_id` (UUID, FK -> customers.id)
  - `employee_id` (UUID, FK -> employees.id)
  - `status` (Enum: `DRAFT`, `PENDING`, `PARTIAL`, `PAID`, `CANCELLED`, `REFUNDED`)
  - `subtotal` (NUMERIC)
  - `discount` (NUMERIC)
  - `tax` (NUMERIC)
  - `grand_total` (NUMERIC)
  - `paid_amount` (NUMERIC)
  - `remaining_amount` (NUMERIC)
  - `notes` (TEXT)
  - *Audit Fields*

### 6.2 `invoice_items`
- **Purpose**: Line items mapped to a specific invoice.
- **Ownership**: Branch
- **Sync Strategy**: Offline-First
- **Mutability**: Mutable
- **Columns**:
  - `id` (UUID, PK)
  - `invoice_id` (UUID, FK -> invoices.id)
  - `item_type` (Enum: `SERVICE`, `PRODUCT`)
  - `item_id` (UUID, FK -> services.id OR products.id)
  - `quantity` (INTEGER)
  - `price` (NUMERIC)
  - `discount` (NUMERIC)
  - `employee_id` (UUID, FK -> employees.id) -- Credits specific staff for the sale
  - *Audit Fields*

### 6.3 `payments`
- **Purpose**: Multi-payment tracking against an invoice.
- **Ownership**: Branch
- **Sync Strategy**: Offline-First
- **Mutability**: Append-Only
- **Columns**:
  - `id` (UUID, PK)
  - `invoice_id` (UUID, FK -> invoices.id)
  - `branch_id` (UUID, FK -> branches.id)
  - `method` (Enum: `CASH`, `CARD`, `BANK`, `JAZZCASH`, `EASYPAISA`, `OTHER`)
  - `amount` (NUMERIC)
  - `reference` (TEXT)
  - `received_by` (UUID, FK -> employees.id)
  - `created_at` (TIMESTAMPTZ) -- Note: No updated/deleted_at for Append-Only

### 6.4 `expenses`
- **Purpose**: Operational cost tracking.
- **Ownership**: Branch
- **Sync Strategy**: Offline-First
- **Mutability**: Mutable
- **Columns**:
  - `id` (UUID, PK)
  - `branch_id` (UUID, FK -> branches.id)
  - `category` (Enum: `SALARY`, `RENT`, `TEA`, `ELECTRICITY`, `CLEANING`, `PRODUCTS`, `MAINTENANCE`, `OTHER`)
  - `amount` (NUMERIC)
  - `description` (TEXT)
  - `receipt_url` (TEXT)
  - `employee_id` (UUID, FK -> employees.id)
  - *Audit Fields*

---

## 7. Inventory

### 7.1 `inventory`
- **Purpose**: Live cache of current stock levels. Rebuilt iteratively from movements.
- **Ownership**: Branch
- **Sync Strategy**: Offline-First
- **Mutability**: Mutable (Calculated)
- **Columns**:
  - `id` (UUID, PK)
  - `branch_id` (UUID, FK -> branches.id)
  - `product_id` (UUID, FK -> products.id)
  - `quantity_on_hand` (INTEGER)
  - `reorder_level` (INTEGER)
  - *Audit Fields*

### 7.2 `inventory_movements`
- **Purpose**: Event-sourced ledger for all stock adjustments.
- **Ownership**: Branch
- **Sync Strategy**: Offline-First
- **Mutability**: Append-Only
- **Columns**:
  - `id` (UUID, PK)
  - `branch_id` (UUID, FK -> branches.id)
  - `product_id` (UUID, FK -> products.id)
  - `type` (Enum: `RESTOCK`, `SALE`, `SHRINKAGE`, `INTERNAL_USE`)
  - `quantity` (INTEGER, positive or negative)
  - `reason` (TEXT)
  - `employee_id` (UUID, FK -> employees.id)
  - `created_at` (TIMESTAMPTZ)

---

## 8. Hardware & Printing

### 8.1 `printers`
- **Purpose**: Stores known/paired Bluetooth ESC/POS hardware.
- **Ownership**: Branch
- **Sync Strategy**: Offline-First
- **Mutability**: Mutable
- **Columns**:
  - `id` (UUID, PK)
  - `branch_id` (UUID, FK -> branches.id)
  - `name` (TEXT)
  - `mac` (TEXT)
  - `paper_size` (Enum: `58mm`, `80mm`)
  - `density` (INTEGER)
  - `connected` (BOOLEAN)
  - *Audit Fields*

### 8.2 `receipts`
- **Purpose**: Audit log of printed receipts for an invoice.
- **Ownership**: Branch
- **Sync Strategy**: Offline-First
- **Mutability**: Append-Only
- **Columns**:
  - `id` (UUID, PK)
  - `invoice_id` (UUID, FK -> invoices.id)
  - `printed_at` (TIMESTAMPTZ)
  - `printed_by` (UUID, FK -> employees.id)
  - `printer_name` (TEXT)
  - `printer_mac` (TEXT)
  - `copy_number` (INTEGER)

---

## 9. Global Configurations

### 9.1 `settings`
- **Purpose**: Global and branch-level configuration overrides.
- **Ownership**: Organization / Branch
- **Sync Strategy**: Cloud-Only
- **Mutability**: Mutable
- **Columns**:
  - `id` (UUID, PK)
  - `organization_id` (UUID, FK -> organizations.id)
  - `branch_id` (UUID, Nullable. If null, applies to entire Org)
  - `receipt_footer` (TEXT)
  - `tax_rate` (NUMERIC)
  - `currency` (TEXT)
  - `business_name` (TEXT)
  - `logo` (TEXT)
  - `phone` (TEXT)
  - `address` (TEXT)
  - *Audit Fields*

---

## 10. Local System Architecture

### 10.1 `sync_queue`
- **Purpose**: The core engine of the Offline-First capability. Tracks local Room mutations awaiting push to Supabase.
- **Location**: SQLite/Room **only** (Never synced to Supabase).
- **Columns**:
  - `id` (UUID, PK)
  - `entity` (TEXT, e.g., 'customers')
  - `entity_id` (UUID, the ID of the mutated record)
  - `operation` (Enum: `INSERT`, `UPDATE`, `DELETE`)
  - `payload` (JSONB / TEXT)
  - `retry_count` (INTEGER)
  - `created_at` (TIMESTAMPTZ)
  - `synced_at` (TIMESTAMPTZ, Nullable)
