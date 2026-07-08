# SalonOS Product Vision

## Vision
To become the definitive, all-in-one operating system for salons and beauty parlors, empowering owners to manage their entire business seamlessly, from initial client booking to final payment and beyond, regardless of internet connectivity.

## Mission
Our mission is to simplify salon management through intuitive, reliable, and offline-first software. We provide the essential tools that salon owners and staff need to focus on delivering exceptional customer experiences rather than wrestling with complex administrative tasks.

## Product Goals
1. **Streamlined Operations:** Reduce administrative overhead by automating appointments, invoicing, and inventory management.
2. **Reliability Above All:** Ensure the core business can function 100% offline, syncing with the cloud only when connectivity is available.
3. **Scalability:** Build a foundation that supports single-location boutique salons and seamlessly scales to multi-branch enterprises.
4. **Hardware Agnostic (where it matters):** Provide robust support for essential hardware like Bluetooth thermal printers while minimizing dependencies on expensive, proprietary point-of-sale systems.
5. **Data-Driven Insights:** Equip owners with actionable analytics to understand their business performance and make informed decisions.

## Target Audience
- **Primary:** Owners and managers of small to medium-sized beauty salons, spas, and barbershops.
- **Secondary:** Receptionists, stylists, and service providers who interact with the system daily.

## User Personas
### 1. Habiba, The Salon Owner
- **Goals:** Maximize profit, ensure high customer retention, track staff performance, and manage inventory efficiently. She wants a bird's-eye view of her business.
- **Pain Points:** Unreliable internet disrupting operations, complicated software that takes too long to learn, losing track of physical receipts and paper-based appointment books.

### 2. Aisha, The Front Desk Receptionist
- **Goals:** Quickly book appointments, check clients in/out, process payments swiftly, and issue professional receipts.
- **Pain Points:** System freezing during busy hours, printer connectivity issues while customers are waiting to leave, difficulty finding client histories.

### 3. Zara, The Senior Stylist
- **Goals:** View her daily schedule, check client preferences from past visits, and see her performance/commission tracking.
- **Pain Points:** Double bookings, miscommunication with the front desk regarding services performed.

## Core Features
- **Point of Sale (POS) & Invoicing:** Fast checkout, customizable invoices, and reliable Bluetooth thermal printing.
- **Appointment Management:** Calendar view, staff scheduling, and conflict prevention.
- **Customer Relationship Management (CRM):** Client profiles, service history, and loyalty tracking.
- **Inventory Management:** Stock tracking, low-stock alerts, and product usage tracking per service.
- **Staff Management:** Roles, permissions, and performance tracking.
- **Offline-First Architecture:** Full operational capability without an internet connection.
- **Analytics & Reporting:** Sales reports, service popularity, and revenue forecasting.

## Offline-first Philosophy
Salons operate in fast-paced environments where internet connectivity can be intermittent or unreliable. A dropped connection should never prevent a salon from serving a customer or completing a sale. SalonOS is architected from the ground up to be offline-first. The local database is the single source of truth for the application, ensuring that core workflows—creating invoices, booking appointments, and printing receipts—function instantly and flawlessly without a network request. Background synchronization handles data backup and multi-device coordination seamlessly when a connection is restored.

## Why Bluetooth Printing Exists
The Bluetooth Printer SDK is the bedrock of the SalonOS physical transaction flow. Many salons rely on physical receipts for their customers and internal record-keeping. By building a robust, native Android Bluetooth printing engine first, we solved the most common hardware friction point in mobile POS systems. It ensures that regardless of the cloud infrastructure state, the salon can always hand a professional, branded receipt to the customer, reinforcing trust and finalizing the service loop efficiently.

## Future Vision
While starting as a robust management tool for a single location, SalonOS will evolve into an ecosystem. Future iterations will introduce AI-driven insights for inventory forecasting, integrated marketing tools to re-engage dormant clients, an online booking portal for customers, and a comprehensive multi-tenant architecture to support franchise operations across different geographical regions seamlessly.

## Success Metrics
- **Daily Active Usage (DAU):** Consistent usage by staff throughout the business day.
- **System Uptime & Reliability:** Zero downtime for offline core features during business hours.
- **Time to Checkout:** Reduction in the average time it takes to process a client from service completion to receipt printing.
- **Customer Retention:** High renewal rates for the SalonOS platform.
- **Print Success Rate:** Maintaining a 99.9% success rate for Bluetooth print jobs without manual intervention.


---

# SalonOS Product Roadmap

## Current Progress
We have successfully established the foundational hardware integration. The Android Bluetooth Printer SDK is operational, capable of discovering devices, managing reliable connections, and formatting complex ESC/POS receipt layouts using a robust `ReceiptEngine`.

---

## Milestone 1: Printer Foundation
**Objectives**
Establish a reliable, reusable, and robust Bluetooth printing architecture that serves as the hardware bedrock for the POS system.

**Deliverables**
- Bluetooth Device Discovery & Pairing UI.
- Background Service for persistent printer connections.
- Fluent `ReceiptBuilder` API and layout engine.
- ESC/POS protocol implementation.

**Dependencies**
- None (Foundation).

**Definition of Done**
- SDK can reliably connect to supported thermal printers.
- App can print complex, formatted receipts (text, alignments, dividers) without UI blocking.
- Connection state is accurately reflected in the UI.

---

## Milestone 2: Business Domain
**Objectives**
Define the core data models and business logic that represent the salon's operations.

**Deliverables**
- Domain models for `Service`, `Product`, `Staff`, `Customer`, and `Invoice`.
- Use cases mapping to core business actions (e.g., `CreateInvoiceUseCase`).
- Repository interfaces.

**Dependencies**
- Milestone 1 (Printer Foundation).

**Definition of Done**
- Comprehensive suite of domain models implemented.
- Unit tests validating core business logic and state transitions.

---

## Milestone 3: Offline Database
**Objectives**
Implement the local persistence layer to support the offline-first philosophy.

**Deliverables**
- Room Database setup.
- DAOs (Data Access Objects) for all domain entities.
- Data migrations strategy.
- Local repository implementations.

**Dependencies**
- Milestone 2 (Business Domain).

**Definition of Done**
- App can perform CRUD operations locally.
- Data persists across application restarts.
- Database schema supports the defined domain models.

---

## Milestone 4: Cloud Backend
**Objectives**
Establish the cloud infrastructure for data backup, synchronization, and future multi-device support.

**Deliverables**
- Backend service setup (e.g., Firebase or custom REST API).
- Authentication and authorization mechanisms.
- Synchronization engine to handle local-to-remote and remote-to-local data syncing.
- Conflict resolution strategy.

**Dependencies**
- Milestone 3 (Offline Database).

**Definition of Done**
- Local data automatically syncs to the cloud when connected.
- User accounts are secure and authenticated.
- Offline changes are eventually consistent with the cloud backend.

---

## Milestone 5: Customers
**Objectives**
Provide a comprehensive system for managing client relationships, history, and loyalty programs.

**Deliverables**
- Customer profiles UI (contact info, preferences).
- Service history tracking per customer.
- Customer search and filtering.
- Loyalty accounts and reward points tracking.

**Dependencies**
- Milestone 3 (Offline Database).
- Milestone 4 (Cloud Backend).

**Definition of Done**
- Users can create, read, update, and delete customer records.
- Past invoices and services are linked to the customer profile.

---

## Milestone 6: Appointments
**Objectives**
Implement a visual scheduling system for booking and managing salon services.

**Deliverables**
- Calendar UI (Daily/Weekly views).
- Appointment creation flow (selecting customer, service, staff, time).
- Status management (Booked, Confirmed, Completed, No-Show).
- Conflict detection.

**Dependencies**
- Milestone 5 (Customers).
- Milestone 2 (Business Domain - Services/Staff).

**Definition of Done**
- Receptionist can successfully book and modify appointments without overlaps for a single staff member.
- Visual calendar accurately reflects the day's schedule.

---

## Milestone 7: Invoice Engine
**Objectives**
Tie services, products, and customers together into a final billable entity.

**Deliverables**
- Cart/Checkout UI.
- Tax and discount calculation engine.
- Invoice generation logic.
- Integration with the Printer SDK (Milestone 1) to print the generated invoice.

**Dependencies**
- Milestone 1 (Printer Foundation).
- Milestone 6 (Appointments) - converting an appointment to an invoice.

**Definition of Done**
- Users can generate an accurate invoice including services, retail products, and applicable taxes.
- A physical receipt can be printed directly from the invoice screen.

---

## Milestone 8: Payments
**Objectives**
Record and track various payment methods against generated invoices.

**Deliverables**
- Payment entry UI (Cash, Card, Transfer).
- Split payment handling.
- Daily register/drawer balancing tools.

**Dependencies**
- Milestone 7 (Invoice Engine).

**Definition of Done**
- Invoices can be marked as fully or partially paid.
- The system accurately tracks the total cash expected in the drawer.

---

## Milestone 9: Inventory
**Objectives**
Manage retail products and internal salon supplies.

**Deliverables**
- Product catalog UI.
- Stock level tracking and adjustments.
- Low-stock alerts.
- Deduction of stock upon invoice completion.

**Dependencies**
- Milestone 7 (Invoice Engine).

**Definition of Done**
- Retail product sales automatically reduce available stock.
- Owners can view current stock levels and perform manual inventory counts.

---

## Milestone 10: Analytics
**Objectives**
Provide actionable insights into the salon's performance.

**Deliverables**
- Sales reports (daily, weekly, monthly).
- Top-performing staff and services reports.
- Customer retention metrics.
- Export capabilities (CSV/PDF).

**Dependencies**
- Milestone 8 (Payments).

**Definition of Done**
- Dashboard displays accurate, aggregated data based on historical invoices and appointments.

---

## Milestone 11: Owner Dashboard
**Objectives**
Create a dedicated, high-level view for salon owners to monitor their business at a glance.

**Deliverables**
- Real-time today's summary (revenue, upcoming appointments).
- Quick actions (e.g., approve staff leave, adjust inventory).
- Mobile-optimized view for owners on-the-go.

**Dependencies**
- Milestone 10 (Analytics).

**Definition of Done**
- The owner has a customized homepage highlighting critical business metrics and pending actions.

---

## Milestone 12: Multi-branch
**Objectives**
Scale the architecture to support salon chains and franchises.

**Deliverables**
- Branch selection and context switching.
- Centralized reporting across all locations.
- Staff allocation across multiple branches.
- Inter-branch inventory transfers.

**Dependencies**
- Milestone 4 (Cloud Backend).
- Milestone 10 (Analytics).

**Definition of Done**
- An owner can view aggregated data for the entire franchise or drill down into specific branches seamlessly.
- Data is strictly segregated to prevent branch A from seeing branch B's sensitive client data unless authorized.


---

# SalonOS Architecture Blueprint

This document outlines the architectural blueprint for SalonOS, detailing the system design, modular structure, and core technical strategies. It serves as a guide for understanding how the offline-first mobile application integrates with future cloud and hardware components.

## Overall System Architecture

The SalonOS ecosystem is designed around a mobile-first, offline-capable Android application serving as the primary Point of Sale (POS) and management tool, backed by a cloud infrastructure (Supabase) for synchronization, and communicating directly with local hardware (Bluetooth thermal printers).

```mermaid
graph TD
    subgraph "Local Environment"
        A[Android App / POS]
        B[(Room Local DB)]
        C[Bluetooth Printer]
        
        A <-->|Read/Write| B
        A -->|ESC/POS over BT| C
    end
    
    subgraph "Cloud Infrastructure (Future)"
        D[Supabase Backend]
        E[(PostgreSQL)]
        F[Future Web Dashboard]
        
        D <-->|Sync API| A
        D <--> E
        F <-->|REST/GraphQL| D
    end
```

## Android Architecture

The Android application follows the principles of Clean Architecture and Unidirectional Data Flow (UDF), structured around the Model-View-ViewModel (MVVM) pattern. 

```mermaid
graph TD
    UI[UI Layer: Jetpack Compose] -->|Events| VM[ViewModel]
    VM -->|State| UI
    VM -->|Use Cases| Domain[Domain Layer]
    Domain -->|Models| VM
    Domain -->|Interface Calls| Repo[Repository Layer]
    Repo -->|Data| Domain
    Repo --> Local[(Local Data Source: Room)]
    Repo --> Remote[(Remote Data Source: Supabase Sync)]
```

## Future Web Dashboard

To support multi-branch operations and high-level owner analytics, a web-based dashboard will be introduced later in the roadmap (Milestone 11/12). It will connect directly to the Supabase backend to read aggregated data and perform administrative actions, bypassing the offline-first constraints of the mobile POS.

## Supabase

Supabase serves as the Backend-as-a-Service (BaaS), providing:
- **PostgreSQL Database:** Reliable, scalable remote storage.
- **Authentication:** Managing owner, manager, and staff access.
- **Edge Functions:** For complex cloud-side logic (e.g., aggregate reporting).
- **Realtime / Sync:** Serving as the central hub to synchronize data across multiple Android devices within a salon branch.

## Room

Room is the primary data source for the Android application. It provides:
- A local SQLite database abstraction.
- Type-safe queries via DAOs.
- Kotlin Coroutines/Flow support for reactive UI updates.
All domain entities (Customers, Invoices, Appointments) are mapped to Room entities.

## Sync Engine

The Sync Engine is a critical component that bridges Room and Supabase.
- **Strategy:** Local changes are recorded with timestamps/versions. A background worker (WorkManager) periodically attempts to push changes to Supabase and pull remote updates.
- **Conflict Resolution:** Last-Write-Wins (LWW) is used for simple fields, while specific operational transforms or server-authoritative logic will be applied to critical paths like inventory counts.

## Bluetooth Module

The `bluetooth` module handles device discovery, pairing, and raw byte stream management using Android's Bluetooth Classic API.
- Abstracted behind a `ConnectionRepository` to ensure the rest of the app doesn't deal with `BluetoothSocket` specifics.
- Maintains a persistent background connection during business hours.

## Printer Module

The `printer` module sits above the Bluetooth module. It is responsible for:
- Managing the lifecycle of print jobs.
- Providing high-level interfaces to send commands (e.g., `printReceipt()`).
- Returning success/failure states (`PrintResult`) back to the calling features.

## Receipt Engine

The Receipt Engine translates business domain objects (like an `Invoice`) into byte arrays understood by thermal printers.
- **ReceiptBuilder:** A fluent API to construct the layout logically (text, alignments, dividers).
- **ESC/POS Formatting:** The engine converts the logical layout into raw ESC/POS byte commands, handling character encoding and spacing constraints.

## Feature Modules

The application is broken down into feature modules to encourage encapsulation, parallel development, and fast build times.

```mermaid
graph TD
    App[app module] --> F_POS[feature:pos]
    App --> F_Appt[feature:appointments]
    App --> F_Cust[feature:customers]
    
    F_POS --> Core_Domain[core:domain]
    F_Appt --> Core_Domain
    F_Cust --> Core_Domain
    
    F_POS --> Core_Printer[core:printer]
    Core_Printer --> Core_Bluetooth[core:bluetooth]
    
    Core_Domain --> Core_Database[core:database]
    Core_Domain --> Core_Network[core:network]
```

## Dependency Flow

Dependencies strictly flow inwards towards the core domain.
- **UI Layer** depends on the **Domain Layer**.
- **Data Layer** depends on the **Domain Layer** (by implementing its repository interfaces).
- **Feature modules** depend on **Core modules**. Core modules do not depend on Feature modules.

## Offline-first Architecture

The app is fully functional without an internet connection. 
1. UI actions write directly to the local Room database.
2. The Room database emits a new state via Flow.
3. The UI updates instantly.
4. The Sync Engine detects the local change and queues a background synchronization job to Supabase.
This guarantees zero latency for the end-user and immune operation during network outages.

**Crucial Strategy:** All database primary keys must be generated client-side as UUIDs (v4). This guarantees no ID collisions when multiple offline devices eventually sync their locally created records (like Invoices or Customers) to the central Supabase cloud.

## Error Handling

- **UI Errors:** Displayed via transient Snackbars (e.g., "Invalid input") or persistent error states (e.g., "Printer offline").
- **Domain Errors:** Modeled using sealed classes (e.g., `Result.Success`, `Result.Error`) to ensure exhaustive handling in ViewModels.
- **Hardware Errors:** The Printer Module wraps raw Bluetooth exceptions into domain-specific errors (`DeviceNotFound`, `ConnectionLost`) for graceful degradation and user prompting.

## Security

- **Local:** Android's EncryptedSharedPreferences for sensitive keys. 
- **Network:** All traffic to Supabase is encrypted over HTTPS/WSS.
- **Authentication & Authorization:** Role-Based Access Control (RBAC) enforced both in the app UI and strictly in Supabase Row Level Security (RLS) policies. Custom JWT claims will be injected during authentication so Supabase RLS can evaluate an employee's assigned role securely and efficiently without complex table joins.

## Scalability

- **App Architecture:** Modularization allows adding new features (Inventory, Analytics) without bloating the monolithic app module.
- **Cloud Database:** Supabase (PostgreSQL) can scale vertically to handle thousands of concurrent salon branches.
- **Multi-tenant Data Isolation:** Data is strictly partitioned by `tenant_id` (Salon Branch ID) ensuring horizontal scalability and security.

## Testing Strategy

- **Unit Testing:** Focus on ViewModels, Domain Use Cases, and the Receipt Engine formatting logic using JUnit and MockK.
- **Integration Testing:** Room DAOs and database migrations using AndroidX Test.
- **UI Testing:** Jetpack Compose testing framework for critical user flows (e.g., completing a checkout).
- **Hardware Mocking:** The Bluetooth module provides a `MockConnectionManager` to simulate printing success/failure during automated UI tests without physical hardware.


---

# Architecture Decision Records (ADRs)

This document tracks all major engineering and architectural decisions made for the SalonOS platform.

---

## ADR-001: Offline-first Architecture

**Status:** Accepted  
**Context:** Salons operate in environments where internet connectivity can be spotty. Losing connection should not prevent a salon from checking out a customer or printing a receipt.  
**Decision:** The application will be architected as offline-first. The local database will be the single source of truth for all reads and writes.  
**Consequences:** 
- The app remains 100% operational during internet outages.
- Immediate UI responsiveness since operations don't wait for network calls.
**Tradeoffs:** 
- Significantly increases the complexity of the data layer.
- Requires building a robust background synchronization engine and handling data conflicts.  
**Future Considerations:** Implementing granular conflict resolution strategies when moving to multi-device sync within the same branch.

---

## ADR-002: Room as Primary Local Database

**Status:** Accepted  
**Context:** For an offline-first app, a robust, fast, and type-safe local storage mechanism is required.  
**Decision:** Use AndroidX Room as the local SQLite abstraction.  
**Consequences:** 
- Compile-time verification of SQL queries.
- First-class support for Kotlin Coroutines and Flows, enabling reactive UI patterns.  
**Tradeoffs:** 
- Requires mapping between Network/Cloud models, Room Entities, and Domain Models.  
**Future Considerations:** Database migration strategies must be strictly managed as the domain evolves.

---

## ADR-003: Supabase as Cloud Backend

**Status:** Accepted  
**Context:** The app needs a cloud backend to sync data, manage users, and support future multi-branch operations, but building a custom backend from scratch is resource-intensive.  
**Decision:** Use Supabase as the Backend-as-a-Service (BaaS).  
**Consequences:** 
- Rapid deployment of a PostgreSQL database with built-in REST and real-time APIs.
- Out-of-the-box authentication and Row Level Security (RLS).  
**Tradeoffs:** 
- Vendor lock-in to the Supabase ecosystem (though built on open-source PostgreSQL).  
**Future Considerations:** Scaling database tiers as the user base grows and integrating Supabase Edge Functions for complex analytical queries.

---

## ADR-004: Jetpack Compose for UI

**Status:** Accepted  
**Context:** The Android UI toolkit is transitioning. XML layouts are becoming legacy, and declarative UI is the modern standard.  
**Decision:** Build the entire user interface using Jetpack Compose.  
**Consequences:** 
- Faster UI development with a declarative paradigm.
- Easier state management and animation implementation.  
**Tradeoffs:** 
- Steeper learning curve for developers used to the traditional View system.
- Occasional performance profiling required for complex lists.  
**Future Considerations:** Exploring Compose Multiplatform if a desktop POS version is ever required.

---

## ADR-005: Bluetooth Classic for Printers

**Status:** Accepted  
**Context:** Thermal receipt printers typically communicate over Bluetooth Classic (SPP) or Bluetooth Low Energy (BLE). Most affordable, durable POS printers use Bluetooth Classic.  
**Decision:** Implement hardware communication using Android's Bluetooth Classic API (RFCOMM).  
**Consequences:** 
- Broadest compatibility with standard thermal printers on the market.
- High bandwidth sufficient for raw ESC/POS byte streams.  
**Tradeoffs:** 
- Slower connection times and higher power consumption compared to BLE.
- Requires specific pairing processes via the Android OS before the app can connect.  
**Future Considerations:** Abstracting the connection interface to support USB OTG or Network (Wi-Fi) printers in the future without changing the core printing logic.

---

## ADR-006: ESC/POS Protocol

**Status:** Accepted  
**Context:** Thermal printers require specific byte commands to format text, align content, and trigger hardware actions like cutting paper or opening a cash drawer.  
**Decision:** Use the Epson ESC/POS command set as the standard communication protocol.  
**Consequences:** 
- It is the industry standard; practically all thermal receipt printers support it or emulate it.
- Allows fine-grained control over typography, alignment, and hardware features.  
**Tradeoffs:** 
- Working with raw byte arrays can be error-prone.
- Testing requires either physical hardware or a byte-level emulator.  
**Future Considerations:** Supporting older or proprietary printers that might require alternative command sets.

---

## ADR-007: Reusable Receipt Builder API

**Status:** Accepted  
**Context:** Hardcoding ESC/POS bytes throughout the app makes changing receipt layouts incredibly difficult and error-prone.  
**Decision:** Implement a fluent `ReceiptBuilder` API to construct receipt layouts logically before translating them to ESC/POS.  
**Consequences:** 
- High-level, readable code for defining receipts (e.g., `builder.addHeader("SalonOS").addDivider()`).
- Easy to unit test formatting logic without Bluetooth dependencies.  
**Tradeoffs:** 
- Initial upfront cost to build and maintain the translation engine.  
**Future Considerations:** Creating an interactive UI tool for owners to customize their receipt layouts, generating the builder commands dynamically.

---

## ADR-008: Single Activity Architecture & Navigation

**Status:** Accepted  
**Context:** The app needs to manage various screens (POS, Appointments, Settings) seamlessly.  
**Decision:** Use a Single Activity architecture with Jetpack Navigation Compose.  
**Consequences:** 
- Simplified lifecycle management (only one Activity lifecycle to worry about).
- Smooth transitions and shared elements between screens.  
**Tradeoffs:** 
- Passing complex data arguments between navigation routes can be cumbersome and requires careful state management.  
**Future Considerations:** Integrating deep links for notifications (e.g., navigating directly to an upcoming appointment from a system notification).

---

## ADR-009: MVVM & Unidirectional Data Flow

**Status:** Accepted  
**Context:** We need a consistent pattern to manage UI state, business logic, and background operations.  
**Decision:** Adopt the Model-View-ViewModel (MVVM) architecture with Unidirectional Data Flow (UDF).  
**Consequences:** 
- Clear separation of concerns.
- State is hoisted to the ViewModel, preventing UI inconsistencies.
- Easy to mock dependencies and unit test business logic in the ViewModel.  
**Tradeoffs:** 
- Boilerplate code required for state wrappers and intent/event classes.  
**Future Considerations:** Standardizing the state management using a lightweight Redux-like MVI library if the ViewModel logic becomes too complex.

---

## ADR-010: Feature-First Modularization

**Status:** Accepted  
**Context:** As SalonOS grows, a monolithic `app` module will lead to slow build times, merge conflicts, and tangled dependencies.  
**Decision:** Organize the codebase by feature (`feature:pos`, `feature:customers`) supported by core modules (`core:domain`, `core:database`).  
**Consequences:** 
- Encapsulated features with clear public APIs.
- Improved build speeds via parallel compilation.
- Easier for multiple developers to work on different areas simultaneously.  
**Tradeoffs:** 
- Initial setup overhead for Gradle configuration.
- Requires strict discipline to prevent circular dependencies between modules.  
**Future Considerations:** Utilizing dependency injection (e.g., Hilt/Dagger) carefully to wire up cross-module dependencies at the application level.


---

# SalonOS Database Design

This document defines the production database schema for SalonOS, targeting **Supabase PostgreSQL**. The schema is designed to support the offline-first architecture, multi-tenant (branch) operations, role-based access control, and complete data auditability.

## Standard Fields
Unless otherwise specified, all entities include the following standard fields to support tracking and synchronization:
- `id` (UUID): Primary Key
- `created_at` (TimestampTZ): Audit field, defaults to `NOW()`
- `updated_at` (TimestampTZ): Audit field, updated via trigger on modification
- `deleted_at` (TimestampTZ): Nullable, used for Soft Deletes. **Critical for offline sync:** Hard deletes cannot be synced reliably to offline clients; soft deletes act as "tombstones" to ensure deletion propagates to all devices.

---

## Entity Relationship Diagram

```mermaid
erDiagram
    BRANCHES ||--o{ EMPLOYEES : employs
    BRANCHES ||--o{ INVENTORY : stocks
    BRANCHES ||--o{ APPOINTMENTS : hosts
    BRANCHES ||--o{ INVOICES : issues
    BRANCHES ||--o{ EXPENSES : incurs

    USERS ||--o{ EMPLOYEES : "logs in as"
    USERS }o--o{ ROLES : assigned

    CUSTOMERS ||--o{ APPOINTMENTS : books
    CUSTOMERS ||--o{ INVOICES : "billed to"
    CUSTOMERS ||--o| LOYALTY_ACCOUNTS : owns

    EMPLOYEES ||--o{ APPOINTMENTS : performs
    EMPLOYEES ||--o{ INVOICE_ITEMS : "credited for"
    
    CATEGORIES ||--o{ SERVICES : groups
    CATEGORIES ||--o{ PRODUCTS : groups

    SERVICES ||--o{ INVOICE_ITEMS : "detailed in"
    PRODUCTS ||--o{ INVOICE_ITEMS : "detailed in"
    PRODUCTS ||--o{ INVENTORY : "tracked in"

    INVOICES ||--|{ INVOICE_ITEMS : contains
    INVOICES ||--o{ PAYMENTS : "paid by"

    PAYMENTS ||--o{ TRANSACTIONS : "recorded as"
    EXPENSES ||--o{ TRANSACTIONS : "recorded as"
    
    LOYALTY_ACCOUNTS ||--o{ LOYALTY_TRANSACTIONS : logs
```

---

## Table Definitions

### 1. Branches
**Purpose:** Represents physical salon locations. This is the cornerstone of multi-tenancy, ensuring data isolation across different physical shops owned by the same business.
- **Columns:** `id`, `name`, `address`, `phone`, `email`, `status`, `created_at`, `updated_at`, `deleted_at`
- **Primary Keys:** `id`
- **Foreign Keys:** None
- **Indexes:** `idx_branches_status`
- **Constraints:** `name` cannot be null
- **Status fields:** `status` (active, inactive, closed)
- **Soft Deletes:** Yes (`deleted_at`)

### 2. Users
**Purpose:** Represents authentication records linked to Supabase Auth. It separates the login credentials from the employee profile.
- **Columns:** `id`, `email`, `phone`, `status`, `created_at`, `updated_at`, `deleted_at`
- **Primary Keys:** `id` (Matches Supabase `auth.users.id`)
- **Foreign Keys:** None
- **Indexes:** `idx_users_email` (Unique)
- **Constraints:** `email` cannot be null
- **Status fields:** `status` (active, suspended)
- **Soft Deletes:** Yes (`deleted_at`)

### 3. Roles
**Purpose:** Defines Role-Based Access Control (RBAC) levels (e.g., Owner, Manager, Stylist, Receptionist).
- **Columns:** `id`, `name`, `description`, `created_at`, `updated_at`, `deleted_at`
- **Primary Keys:** `id`
- **Foreign Keys:** None
- **Indexes:** `idx_roles_name` (Unique)
- **Constraints:** `name` cannot be null
- **Status fields:** None
- **Soft Deletes:** Yes (`deleted_at`)

### 4. Permissions
**Purpose:** Granular access rights (e.g., `invoice:create`, `inventory:adjust`) that can be mapped to roles.
- **Columns:** `id`, `action`, `description`, `created_at`, `updated_at`
- **Primary Keys:** `id`
- **Foreign Keys:** None
- **Indexes:** `idx_permissions_action` (Unique)
- **Constraints:** `action` cannot be null
- **Status fields:** None
- **Soft Deletes:** No

*(Note: A junction table `Role_Permissions` exists to map Roles to Permissions).*

### 5. Employees
**Purpose:** Represents staff members working at a branch. An employee performs services and earns commission, regardless of whether they have a system login.
- **Columns:** `id`, `branch_id`, `user_id`, `role_id`, `first_name`, `last_name`, `status`, `created_at`, `updated_at`, `deleted_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `branch_id` -> Branches(`id`), `user_id` -> Users(`id`), `role_id` -> Roles(`id`)
- **Indexes:** `idx_employees_branch_id`, `idx_employees_user_id`
- **Constraints:** `first_name` cannot be null
- **Status fields:** `status` (active, on_leave, terminated)
- **Soft Deletes:** Yes (`deleted_at`)

### 6. Customers
**Purpose:** CRM profiles for clients, used to track history, preferences, and loyalty.
- **Columns:** `id`, `branch_id`, `first_name`, `last_name`, `phone`, `email`, `notes`, `status`, `created_at`, `updated_at`, `deleted_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `branch_id` -> Branches(`id`)
- **Indexes:** `idx_customers_branch_id`, `idx_customers_phone`
- **Constraints:** At least `first_name` and `phone` are required.
- **Status fields:** `status` (active, blocked)
- **Soft Deletes:** Yes (`deleted_at`)

### 7. Categories
**Purpose:** Organizes services and products for POS navigation and reporting.
- **Columns:** `id`, `branch_id`, `type`, `name`, `status`, `created_at`, `updated_at`, `deleted_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `branch_id` -> Branches(`id`)
- **Indexes:** `idx_categories_branch_id`
- **Constraints:** `name` cannot be null
- **Status fields:** `status` (active, inactive)
- **Soft Deletes:** Yes (`deleted_at`)

### 8. Services
**Purpose:** Catalog of billable actions performed by staff (e.g., Haircut, Coloring).
- **Columns:** `id`, `branch_id`, `category_id`, `name`, `description`, `price`, `duration_minutes`, `status`, `created_at`, `updated_at`, `deleted_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `branch_id` -> Branches(`id`), `category_id` -> Categories(`id`)
- **Indexes:** `idx_services_branch_id`
- **Constraints:** `price` >= 0, `duration_minutes` > 0
- **Status fields:** `status` (active, inactive)
- **Soft Deletes:** Yes (`deleted_at`)

### 9. Products
**Purpose:** Retail items sold to customers or professional supplies used by staff.
- **Columns:** `id`, `branch_id`, `category_id`, `name`, `sku`, `barcode`, `retail_price`, `status`, `created_at`, `updated_at`, `deleted_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `branch_id` -> Branches(`id`), `category_id` -> Categories(`id`)
- **Indexes:** `idx_products_branch_id`, `idx_products_sku`
- **Constraints:** `retail_price` >= 0
- **Status fields:** `status` (active, inactive)
- **Soft Deletes:** Yes (`deleted_at`)

### 10. Inventory
**Purpose:** Tracks exact physical stock counts per branch for products.
- **Columns:** `id`, `branch_id`, `product_id`, `quantity_on_hand`, `reorder_level`, `last_restocked_at`, `created_at`, `updated_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `branch_id` -> Branches(`id`), `product_id` -> Products(`id`)
- **Indexes:** `idx_inventory_branch_product` (Unique constraint on branch_id + product_id)
- **Constraints:** `quantity_on_hand` cannot be null
- **Status fields:** None
- **Soft Deletes:** No

### 11. Appointments
**Purpose:** Bookings made by customers. Drives the calendar view and prevents double booking.
- **Columns:** `id`, `branch_id`, `customer_id`, `employee_id`, `service_id`, `start_time`, `end_time`, `status`, `notes`, `created_at`, `updated_at`, `deleted_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `branch_id` -> Branches, `customer_id` -> Customers, `employee_id` -> Employees, `service_id` -> Services
- **Indexes:** `idx_appointments_time_range`, `idx_appointments_employee`
- **Constraints:** `end_time` > `start_time`
- **Status fields:** `status` (booked, confirmed, in_progress, completed, cancelled, no_show)
- **Soft Deletes:** Yes (`deleted_at`)

### 12. Invoices
**Purpose:** The final billing document recording the financial obligation of a customer.
- **Columns:** `id`, `branch_id`, `customer_id`, `employee_id`, `subtotal`, `tax_total`, `discount_total`, `total_amount`, `status`, `issued_at`, `created_at`, `updated_at`, `deleted_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `branch_id` -> Branches, `customer_id` -> Customers, `employee_id` -> Employees (Cashier)
- **Indexes:** `idx_invoices_branch_date`
- **Constraints:** `total_amount` >= 0
- **Status fields:** `status` (draft, unpaid, paid, partially_paid, voided)
- **Soft Deletes:** Yes (`deleted_at`)

### 13. Invoice Items
**Purpose:** The line-item details of an invoice, critical for commission tracking and inventory deduction.
- **Columns:** `id`, `invoice_id`, `item_type`, `service_id`, `product_id`, `employee_id`, `quantity`, `unit_price`, `discount`, `line_total`, `created_at`, `updated_at`, `deleted_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `invoice_id` -> Invoices, `service_id` -> Services, `product_id` -> Products, `employee_id` -> Employees (Provider)
- **Indexes:** `idx_invoice_items_invoice_id`
- **Constraints:** Must have either `service_id` or `product_id`.
- **Status fields:** None
- **Soft Deletes:** Yes (`deleted_at`)

### 14. Payments
**Purpose:** Records actual funds received against a specific invoice.
- **Columns:** `id`, `invoice_id`, `branch_id`, `payment_method`, `amount`, `reference_number`, `status`, `created_at`, `updated_at`, `deleted_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `invoice_id` -> Invoices, `branch_id` -> Branches
- **Indexes:** `idx_payments_invoice_id`
- **Constraints:** `amount` > 0
- **Status fields:** `status` (completed, refunded, failed)
- **Soft Deletes:** Yes (`deleted_at`)

### 15. Transactions
**Purpose:** A unified ledger recording all cash flow in (payments) and out (expenses) for register balancing.
- **Columns:** `id`, `branch_id`, `type`, `amount`, `payment_id`, `expense_id`, `description`, `created_at`, `updated_at`, `deleted_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `branch_id` -> Branches, `payment_id` -> Payments, `expense_id` -> Expenses
- **Indexes:** `idx_transactions_branch_date`
- **Constraints:** Cannot link to both payment and expense simultaneously.
- **Status fields:** `type` (income, expense)
- **Soft Deletes:** Yes (`deleted_at`)

### 16. Expenses
**Purpose:** Logs operational costs (e.g., buying supplies, utility bills) at the branch level.
- **Columns:** `id`, `branch_id`, `employee_id`, `amount`, `category`, `description`, `receipt_image_url`, `status`, `created_at`, `updated_at`, `deleted_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `branch_id` -> Branches, `employee_id` -> Employees
- **Indexes:** `idx_expenses_branch_date`
- **Constraints:** `amount` > 0
- **Status fields:** `status` (pending, approved, rejected)
- **Soft Deletes:** Yes (`deleted_at`)

### 17. Receipt Templates
**Purpose:** Stores branch-specific configurations for Bluetooth ESC/POS printing (logos, headers, footers).
- **Columns:** `id`, `branch_id`, `name`, `header_text`, `footer_text`, `logo_url`, `is_default`, `status`, `created_at`, `updated_at`, `deleted_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `branch_id` -> Branches
- **Indexes:** `idx_receipt_templates_branch`
- **Constraints:** `name` cannot be null
- **Status fields:** `status` (active, inactive)
- **Soft Deletes:** Yes (`deleted_at`)

### 18. Loyalty Accounts
**Purpose:** Tracks aggregate reward points for a customer.
- **Columns:** `id`, `customer_id`, `points_balance`, `tier_level`, `status`, `created_at`, `updated_at`, `deleted_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `customer_id` -> Customers
- **Indexes:** `idx_loyalty_customer_id` (Unique)
- **Constraints:** `points_balance` >= 0
- **Status fields:** `status` (active, frozen)
- **Soft Deletes:** Yes (`deleted_at`)

### 19. Loyalty Transactions
**Purpose:** Audit log showing exactly how loyalty points were earned or spent.
- **Columns:** `id`, `loyalty_account_id`, `invoice_id`, `points_change`, `reason`, `created_at`, `updated_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `loyalty_account_id` -> Loyalty Accounts, `invoice_id` -> Invoices
- **Indexes:** `idx_loyalty_transactions_account`
- **Constraints:** `points_change` != 0
- **Status fields:** None
- **Soft Deletes:** No

### 20. Settings
**Purpose:** Flexible key-value store for global or branch-level configuration (e.g., tax rates, timezone, currency).
- **Columns:** `id`, `branch_id`, `setting_key`, `setting_value`, `created_at`, `updated_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `branch_id` -> Branches (nullable for global settings)
- **Indexes:** `idx_settings_key_branch` (Unique constraint on key + branch_id)
- **Constraints:** `setting_key` cannot be null
- **Status fields:** None
- **Soft Deletes:** No

### 21. Activity Logs
**Purpose:** Immutable audit trail for security and compliance (e.g., tracking who voided an invoice).
- **Columns:** `id`, `branch_id`, `user_id`, `action`, `entity_type`, `entity_id`, `old_data`, `new_data`, `ip_address`, `created_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `branch_id` -> Branches, `user_id` -> Users
- **Indexes:** `idx_activity_logs_entity`
- **Constraints:** `action`, `entity_type` cannot be null
- **Status fields:** None
- **Audit fields:** Only `created_at` (Immutable records)
- **Soft Deletes:** No

### 22. Notification Queue
**Purpose:** Asynchronous queue for sending external comms (SMS, Email) to avoid blocking main application flows.
- **Columns:** `id`, `branch_id`, `user_id`, `customer_id`, `type`, `payload`, `scheduled_for`, `sent_at`, `status`, `created_at`, `updated_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `branch_id` -> Branches, `user_id` -> Users, `customer_id` -> Customers
- **Indexes:** `idx_notification_queue_status`
- **Constraints:** `type` must be valid (sms, email, push)
- **Status fields:** `status` (pending, sent, failed)
- **Soft Deletes:** No

### 23. Sync Queue
**Purpose:** The backbone of the offline-first architecture. Records offline mutations made in Room to be eventually pushed to Supabase.
- **Columns:** `id`, `branch_id`, `entity_type`, `entity_id`, `operation`, `payload`, `error_message`, `status`, `created_at`, `updated_at`
- **Primary Keys:** `id`
- **Foreign Keys:** `branch_id` -> Branches
- **Indexes:** `idx_sync_queue_status`
- **Constraints:** `operation` must be valid (INSERT, UPDATE, DELETE)
- **Status fields:** `status` (pending, syncing, synced, conflict, error)
- **Soft Deletes:** No


---

# SalonOS API Contracts

This document defines the logical API for SalonOS. Since the app is offline-first, many of these "endpoints" are handled locally via Room and background-synced to Supabase, but this contract defines the data shapes expected by the cloud and Edge Functions.

## General Conventions
- **Authentication:** All protected routes require a Bearer token (Supabase Auth JWT).
- **Tenant Isolation:** All requests implicitly or explicitly require a `branch_id` validated via Row Level Security (RLS).
- **Pagination:** Uses standard `limit` and `offset` (or keyset pagination).

---

## 1. Authentication
**Purpose:** Authenticate users via Supabase Auth (Email/Password or Magic Link).
**Edge Function/Endpoint:** `POST /auth/v1/token`
**Request:**
```json
{
  "email": "owner@salon.com",
  "password": "securepassword123"
}
```
**Response:**
```json
{
  "access_token": "eyJ...",
  "refresh_token": "...",
  "user": { "id": "uuid", "email": "owner@salon.com" }
}
```
**Validation:** Valid email format, password complexity.
**Errors:** 400 Bad Request, 401 Unauthorized.

---

## 2. Customers
**Purpose:** Manage client CRM data.
**Edge Function/Endpoint:** `REST /rest/v1/customers`
**Authentication:** Required (Staff/Manager/Owner).
**Request (Create):**
```json
{
  "branch_id": "uuid",
  "first_name": "Jane",
  "last_name": "Doe",
  "phone": "+1234567890"
}
```
**Response (201 Created):** Customer Object.
**Validation:** Phone must be unique within branch. `first_name` required.
**Supabase Realtime:** Enabled for `INSERT`, `UPDATE` to sync across branch devices.

---

## 3. Appointments
**Purpose:** Scheduling and calendar management.
**Endpoint:** `REST /rest/v1/appointments`
**Authentication:** Required.
**Request (Create):**
```json
{
  "branch_id": "uuid",
  "customer_id": "uuid",
  "employee_id": "uuid",
  "service_id": "uuid",
  "start_time": "2023-10-25T10:00:00Z",
  "end_time": "2023-10-25T11:00:00Z",
  "status": "booked"
}
```
**Validation:** `start_time` < `end_time`. Employee must not have overlapping confirmed appointments.
**Supabase Realtime:** Enabled to immediately show new bookings on reception tablets.

---

## 4. Invoices
**Purpose:** Billing generation.
**Endpoint:** `REST /rest/v1/invoices`
**Authentication:** Required.
**Request (Create):**
```json
{
  "branch_id": "uuid",
  "customer_id": "uuid",
  "employee_id": "uuid",
  "subtotal": 100.00,
  "tax_total": 5.00,
  "total_amount": 105.00,
  "status": "draft"
}
```
**Validation:** `total_amount` must equal subtotal + tax - discount.
**Webhook Events:** `invoice.created`, `invoice.paid`.

---

## 5. Payments
**Purpose:** Record funds against invoices.
**Endpoint:** `REST /rest/v1/payments`
**Authentication:** Required.
**Request:**
```json
{
  "invoice_id": "uuid",
  "branch_id": "uuid",
  "payment_method": "card",
  "amount": 105.00
}
```
**Validation:** `amount` > 0.
**Edge Functions:** Trigger an Edge Function to automatically update Invoice status to `paid` if payment covers the total.

---

## 6. Printer
**Purpose:** Note: Printers operate locally via Bluetooth. There is no cloud endpoint. However, *receipt templates* are managed via API.
**Endpoint:** `REST /rest/v1/receipt_templates`
**Supabase Realtime:** Enabled to sync template changes to the POS app immediately.

---

## 7. Inventory
**Purpose:** Manage stock counts.
**Edge Function:** `POST /functions/v1/inventory-deduct` (Called when an invoice containing products is paid).
**Authentication:** Required.
**Request:**
```json
{
  "branch_id": "uuid",
  "invoice_id": "uuid",
  "items": [{ "product_id": "uuid", "quantity": 1 }]
}
```
**Validation:** Stock must be >= quantity.
**Errors:** 409 Conflict (Out of stock).

---

## 8. Employees
**Purpose:** Staff management.
**Endpoint:** `REST /rest/v1/employees`
**Authentication:** Manager/Owner.

---

## 9. Analytics
**Purpose:** Generate aggregated reports.
**Edge Function:** `POST /functions/v1/analytics-report`
**Authentication:** Owner only.
**Request:**
```json
{ "branch_id": "uuid", "start_date": "2023-10-01", "end_date": "2023-10-31" }
```
**Response:** Aggregated revenue, top services.

---

## 10. Sync
**Purpose:** Push offline queue changes to cloud.
**Endpoint:** `REST /rest/v1/sync_queue` or direct table upserts via standard REST APIs.
**Mechanism:** Mobile app sends batch upserts. RLS ensures a branch can only sync its own data.

---

## 11. Realtime
**Purpose:** Multi-device state synchronization.
**Channels:** `room:branch_{branch_id}`
**Events:** Broadcasts changes to Appointments, Inventory, and Invoices.

---

## 12. Notifications
**Purpose:** Send SMS/Email to customers.
**Edge Function:** `POST /functions/v1/send-notification`
**Authentication:** Internal (triggered by database webhooks on Appointment/Invoice creation).


---



# SalonOS Design System v2.0

## Philosophy

SalonOS is built on **Material Design 3 (M3)** using **Jetpack Compose**, with a premium salon aesthetic that prioritizes elegance, warmth, clarity, and usability.

The design should feel:

* Premium
* Minimal
* Modern
* Warm
* Professional
* Timeless

Avoid decorative UI that distracts from workflow. Every element should improve usability.

---

# Typography

## Primary Typeface

**Inter**

Inter is used throughout the entire application.

Reasons:

* Excellent readability
* Native feel on Android
* Perfect for dashboards
* Great numeric alignment
* Excellent multilingual support
* Modern without being trendy

---

## Font Weights

| Weight | Usage             |
| ------ | ----------------- |
| 400    | Body              |
| 500    | Labels            |
| 600    | Section Titles    |
| 700    | Important Numbers |

---

## Type Scale (Material 3)

| Role            | Size |
| --------------- | ---- |
| Display Large   | 57sp |
| Display Medium  | 45sp |
| Display Small   | 36sp |
| Headline Large  | 32sp |
| Headline Medium | 28sp |
| Headline Small  | 24sp |
| Title Large     | 22sp |
| Title Medium    | 16sp |
| Title Small     | 14sp |
| Body Large      | 16sp |
| Body Medium     | 14sp |
| Body Small      | 12sp |
| Label Large     | 14sp |
| Label Medium    | 12sp |
| Label Small     | 11sp |

---

# Color System

## Primary

```
#351E1D
```

Used for:

* Primary Buttons
* Active Navigation
* FAB
* Primary Actions

---

## On Primary

```
#FDF6F0
```

---

## Secondary

```
#AD635A
```

Used for:

* Secondary Buttons
* Links
* Selected Chips
* Badges

---

## Tertiary

```
#D7BAB4
```

Used **ONLY** as:

* Soft backgrounds
* Selected filters
* Info containers

Never use as body text.

---

## Surface

```
#FDF6F0
```

Main application background.

---

## Surface Variant

```
#ECE6DF
```

Cards

Forms

Sections

---

## Surface Dim

```
#F7F7F5
```

Hover

Pressed

Disabled backgrounds

---

## On Surface

```
#351E1D
```

Primary Text

---

## On Surface Variant

```
#3E3E3E
```

Secondary Text

---

## Success

```
#2E7D32
```

---

## Warning

```
#ED6C02
```

---

## Error

Material 3 Default Error

---

## Info

```
#0288D1
```

---

# Dark Theme

Background

```
#1E1210
```

Surface

```
#2A1B18
```

Card

```
#342321
```

Primary

```
#D7BAB4
```

Text

```
#F7F7F5
```

Secondary Text

```
#D7CFCB
```

---

# Spacing System

Base unit

```
4dp
```

Available spacing

```
4
8
12
16
20
24
32
40
48
64
80
96
```

Default screen padding

```
16dp
```

Large tablet padding

```
24dp
```

---

# Corner Radius

| Component     | Radius   |
| ------------- | -------- |
| Hero Cards    | 24dp     |
| Bottom Sheets | 24dp     |
| Cards         | 20dp     |
| Dialogs       | 20dp     |
| Text Fields   | 16dp     |
| Buttons       | 12dp     |
| Chips         | 12dp     |
| Badges        | 8dp      |
| Avatars       | Circular |

---

# Elevation

Use Material 3 Tonal Elevation only.

Avoid heavy shadows.

| Level | Usage        |
| ----- | ------------ |
| 0     | Background   |
| 1     | Cards        |
| 2     | Dialogs      |
| 3     | FAB          |
| 4     | Bottom Sheet |

---

# Iconography

Material Symbols Rounded

Sizes

```
16
20
24
32
40
```

Stroke

Default Material weight.

---

# Buttons

## Filled

Primary CTA

Height

```
48dp
```

Radius

```
12dp
```

---

## Tonal

Secondary actions

---

## Outlined

Low emphasis

---

## Text

Navigation

Inline actions

---

# Text Fields

Height

```
56dp
```

Radius

```
16dp
```

Filled style

Supporting text below field

Leading icons preferred over trailing icons.

---

# Cards

Four standard card types.

## Analytics Card

Revenue

Sales

Appointments

---

## Customer Card

Profile

History

Balance

---

## Appointment Card

Time

Service

Stylist

Status

---

## Product Card

Inventory

Stock

Pricing

---

# Navigation

## Mobile

Bottom Navigation

```
Dashboard
Calendar
POS
Customers
Settings
```

---

## Tablet

Navigation Rail

---

## Desktop

Permanent Navigation Drawer

---

# Dashboard

Large KPI cards

Quick Actions

Today's Appointments

Revenue Chart

Recent Activity

The most important metric should be emphasized using **size and weight**, not decorative highlight effects.

---

# Forms

Use one-column layouts on phones.

Two-column layouts on tablets.

Validate fields in real time where appropriate.

Show errors below the relevant field.

---

# Tables

Desktop only.

Compact rows.

Sticky headers.

Sorting.

Filtering.

Pagination.

---

# Dialogs

Maximum width

```
560dp
```

Primary action on the right.

Destructive actions colored using Error.

---

# Bottom Sheets

Use for

* Service selection
* Payment methods
* Customer selection
* Filters

Use full-height sheets only when necessary.

---

# Motion

Animation duration

| Action       | Duration |
| ------------ | -------- |
| Button       | 120ms    |
| Card         | 180ms    |
| Navigation   | 300ms    |
| Dialog       | 220ms    |
| Bottom Sheet | 300ms    |
| FAB          | 200ms    |

Use easing from Material Motion.

Avoid unnecessary animations.

---

# Accessibility

* Minimum touch target: **48×48dp**
* WCAG AA minimum; aim for AAA where practical
* Dynamic font scaling
* Screen reader support
* High contrast mode compatibility
* Visible focus indicators
* Avoid conveying information by color alone

---

# Responsive Design

### Phone

Single-column layouts.

### Foldables

Adaptive panes.

### Tablet

Master-detail layouts.

### Desktop

Multi-pane workspace.

Resizable windows.

---

# Component Principles

Every component should be:

* Consistent
* Predictable
* Touch-friendly
* Keyboard accessible
* Responsive
* Theme aware
* Reusable

---

# Design Principles

1. Simplicity over decoration.
2. Consistency over creativity.
3. Content over chrome.
4. Warmth through color, not ornament.
5. Motion should communicate state, not entertain.
6. Use whitespace generously to improve focus.
7. Maintain a premium salon identity while staying unmistakably Material 3.

---



---

