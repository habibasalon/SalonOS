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
