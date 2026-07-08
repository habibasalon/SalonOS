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
