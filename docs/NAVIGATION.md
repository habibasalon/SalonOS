# SalonOS Navigation

This document defines the complete navigation structure for the SalonOS Android Application.

## Screen Specifications

### 1. Splash
- **Route**: `splash`
- **Arguments**: None
- **Back navigation**: Exits app
- **Bottom navigation visibility**: Hidden
- **Top app bar**: Hidden
- **FAB**: None
- **Expected ViewModel**: `SplashViewModel` (Checks auth state and routes to `login` or `home`)

### 2. Login
- **Route**: `login`
- **Arguments**: None
- **Back navigation**: Exits app
- **Bottom navigation visibility**: Hidden
- **Top app bar**: Hidden
- **FAB**: None
- **Expected ViewModel**: `AuthViewModel`

### 3. Home
- **Route**: `home`
- **Arguments**: None
- **Back navigation**: Exits app (or moves to background)
- **Bottom navigation visibility**: Visible
- **Top app bar**: Visible (Branch name, notifications)
- **FAB**: Primary Action (e.g., Quick Checkout)
- **Expected ViewModel**: `HomeViewModel`

### 4. Customers
- **Route**: `customers`
- **Arguments**: None
- **Back navigation**: `home`
- **Bottom navigation visibility**: Visible
- **Top app bar**: Visible (Search/Filter)
- **FAB**: Add Customer
- **Expected ViewModel**: `CustomersViewModel`

### 5. Customer Details
- **Route**: `customer_details/{id}`
- **Arguments**: `id` (String/UUID)
- **Back navigation**: `customers`
- **Bottom navigation visibility**: Hidden
- **Top app bar**: Visible (Customer Name, Edit action)
- **FAB**: Create Appointment
- **Expected ViewModel**: `CustomerDetailsViewModel`

### 6. New Customer
- **Route**: `customer_new`
- **Arguments**: None
- **Back navigation**: `customers` (Discard warning if unsaved)
- **Bottom navigation visibility**: Hidden
- **Top app bar**: Visible (Title "New Customer", Save action)
- **FAB**: None
- **Expected ViewModel**: `CustomerDetailsViewModel` (or dedicated `NewCustomerViewModel`)

### 7. Appointments
- **Route**: `appointments`
- **Arguments**: `date` (Optional String, default today)
- **Back navigation**: `home`
- **Bottom navigation visibility**: Visible
- **Top app bar**: Visible (Date Picker, View Mode)
- **FAB**: New Appointment
- **Expected ViewModel**: `AppointmentsViewModel`

### 8. Invoices
- **Route**: `invoices`
- **Arguments**: None
- **Back navigation**: `home`
- **Bottom navigation visibility**: Visible
- **Top app bar**: Visible (Filter by status/date)
- **FAB**: New Invoice
- **Expected ViewModel**: `InvoicesViewModel`

### 9. Invoice Details
- **Route**: `invoice_details/{id}`
- **Arguments**: `id` (String/UUID)
- **Back navigation**: `invoices`
- **Bottom navigation visibility**: Hidden
- **Top app bar**: Visible (Invoice ID)
- **FAB**: Pay / Print (Depending on status)
- **Expected ViewModel**: `InvoiceDetailsViewModel`

### 10. Payment
- **Route**: `payment/{invoice_id}`
- **Arguments**: `invoice_id` (String/UUID)
- **Back navigation**: `invoice_details`
- **Bottom navigation visibility**: Hidden
- **Top app bar**: Visible ("Collect Payment")
- **FAB**: None (Inline action buttons)
- **Expected ViewModel**: `PaymentViewModel`

### 11. Printer Discovery
- **Route**: `printer_discovery`
- **Arguments**: None
- **Back navigation**: `settings`
- **Bottom navigation visibility**: Hidden
- **Top app bar**: Visible ("Pair Printer")
- **FAB**: None
- **Expected ViewModel**: `BluetoothViewModel`

### 12. Connected Printer
- **Route**: `connected_printer`
- **Arguments**: None
- **Back navigation**: `settings`
- **Bottom navigation visibility**: Hidden
- **Top app bar**: Visible ("Printer Status")
- **FAB**: Print Test Page
- **Expected ViewModel**: `BluetoothViewModel`

### 13. Receipt Preview
- **Route**: `receipt_preview/{invoice_id}`
- **Arguments**: `invoice_id` (String/UUID)
- **Back navigation**: `invoice_details` or `payment`
- **Bottom navigation visibility**: Hidden
- **Top app bar**: Visible ("Preview Receipt")
- **FAB**: Print
- **Expected ViewModel**: `ReceiptPreviewViewModel`

### 14. Settings
- **Route**: `settings`
- **Arguments**: None
- **Back navigation**: `home`
- **Bottom navigation visibility**: Visible
- **Top app bar**: Visible ("Settings")
- **FAB**: None
- **Expected ViewModel**: `SettingsViewModel`

### 15. Reports
- **Route**: `reports`
- **Arguments**: None
- **Back navigation**: `home`
- **Bottom navigation visibility**: Visible
- **Top app bar**: Visible ("Analytics")
- **FAB**: None (Inline date filters)
- **Expected ViewModel**: `AnalyticsViewModel`

### 16. Profile
- **Route**: `profile`
- **Arguments**: None
- **Back navigation**: `home` or `settings`
- **Bottom navigation visibility**: Hidden
- **Top app bar**: Visible ("My Profile")
- **FAB**: None
- **Expected ViewModel**: `ProfileViewModel`

---

## Navigation Graph

```mermaid
graph TD
    %% Entry points
    Splash((Splash)) -->|Authenticated| Home
    Splash -->|Unauthenticated| Login
    Login -->|Success| Home

    %% Bottom Navigation Base
    subgraph Bottom Navigation Scope
        Home
        Appointments
        Invoices
        Customers
        Settings
        Reports
    end

    Home --> Appointments
    Home --> Invoices
    Home --> Customers
    Home --> Settings
    Home --> Reports

    %% Feature Scopes
    Customers --> Customer_New((New Customer))
    Customers --> Customer_Details((Customer Details))
    
    Appointments --> Customer_Details
    Appointments --> Invoice_Details

    Invoices --> Invoice_Details((Invoice Details))
    
    Invoice_Details --> Payment((Payment))
    Payment --> Receipt_Preview((Receipt Preview))
    Invoice_Details --> Receipt_Preview

    %% Settings Scope
    Settings --> Printer_Discovery((Printer Discovery))
    Settings --> Connected_Printer((Connected Printer))
    Settings --> Profile((Profile))
```
