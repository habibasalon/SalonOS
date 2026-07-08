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
