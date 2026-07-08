# PHASE 0C — API Contract

This document defines the canonical REST API endpoints required by SalonOS. Given the offline-first nature of the mobile app, these endpoints represent the interface expected by the cloud backend (Supabase) for synchronization, edge functions, and the future Web Dashboard.

## 1. Authentication

### `POST /auth/v1/login`
- **Purpose**: Authenticates a user and provides JWT tokens for session management.
- **HTTP Method**: POST
- **URL**: `/auth/v1/login`
- **Authentication requirement**: None
- **Request**:
  ```json
  { "email": "user@salon.com", "password": "securepassword123" }
  ```
- **Response**:
  ```json
  { "access_token": "eyJ...", "refresh_token": "...", "user_id": "uuid" }
  ```
- **Errors**: `400 Bad Request`, `401 Unauthorized`

### `POST /auth/v1/refresh`
- **Purpose**: Refreshes an expired access token using a valid refresh token.
- **HTTP Method**: POST
- **URL**: `/auth/v1/refresh`
- **Authentication requirement**: None
- **Request**:
  ```json
  { "refresh_token": "..." }
  ```
- **Response**:
  ```json
  { "access_token": "eyJ...", "refresh_token": "..." }
  ```
- **Errors**: `401 Unauthorized`

---

## 2. Customers

### `GET /api/v1/customers`
- **Purpose**: Retrieves a paginated list of customers for a specific branch.
- **HTTP Method**: GET
- **URL**: `/api/v1/customers?branch_id=uuid&limit=50&offset=0`
- **Authentication requirement**: Required (Staff/Manager/Owner)
- **Request**: None (Query params only)
- **Response**:
  ```json
  {
    "data": [
      { "id": "uuid", "first_name": "Jane", "last_name": "Doe", "phone": "1234567890" }
    ],
    "total": 150
  }
  ```
- **Errors**: `401 Unauthorized`, `403 Forbidden`

### `POST /api/v1/customers`
- **Purpose**: Creates a new CRM profile for a customer.
- **HTTP Method**: POST
- **URL**: `/api/v1/customers`
- **Authentication requirement**: Required
- **Request**:
  ```json
  { "branch_id": "uuid", "first_name": "Jane", "last_name": "Doe", "phone": "1234567890" }
  ```
- **Response**:
  ```json
  { "id": "uuid", "first_name": "Jane", "last_name": "Doe", "phone": "1234567890" }
  ```
- **Errors**: `400 Bad Request` (Missing fields), `409 Conflict` (Phone already exists)

---

## 3. Employees

### `GET /api/v1/employees`
- **Purpose**: Retrieves staff lists for scheduling and payroll.
- **HTTP Method**: GET
- **URL**: `/api/v1/employees?branch_id=uuid`
- **Authentication requirement**: Required
- **Request**: None
- **Response**:
  ```json
  { "data": [{ "id": "uuid", "first_name": "John", "role": "Stylist" }] }
  ```
- **Errors**: `401 Unauthorized`

### `POST /api/v1/employees`
- **Purpose**: Onboards a new staff member to a branch.
- **HTTP Method**: POST
- **URL**: `/api/v1/employees`
- **Authentication requirement**: Required (Manager/Owner)
- **Request**:
  ```json
  { "branch_id": "uuid", "role_id": "uuid", "first_name": "John", "last_name": "Smith" }
  ```
- **Response**:
  ```json
  { "id": "uuid", "status": "active" }
  ```
- **Errors**: `400 Bad Request`, `403 Forbidden`

---

## 4. Services

### `GET /api/v1/services`
- **Purpose**: Fetches the catalog of billable actions for the POS menu.
- **HTTP Method**: GET
- **URL**: `/api/v1/services?branch_id=uuid`
- **Authentication requirement**: Required
- **Request**: None
- **Response**:
  ```json
  { "data": [{ "id": "uuid", "name": "Haircut", "price": 50.00 }] }
  ```
- **Errors**: `401 Unauthorized`

### `PUT /api/v1/services/{id}`
- **Purpose**: Updates pricing, duration, or details of an existing service.
- **HTTP Method**: PUT
- **URL**: `/api/v1/services/{id}`
- **Authentication requirement**: Required (Manager/Owner)
- **Request**:
  ```json
  { "price": 55.00, "duration_minutes": 45 }
  ```
- **Response**:
  ```json
  { "id": "uuid", "price": 55.00 }
  ```
- **Errors**: `400 Bad Request`, `404 Not Found`

---

## 5. Products

### `GET /api/v1/products`
- **Purpose**: Fetches the retail and professional product catalog.
- **HTTP Method**: GET
- **URL**: `/api/v1/products?branch_id=uuid`
- **Authentication requirement**: Required
- **Request**: None
- **Response**:
  ```json
  { "data": [{ "id": "uuid", "name": "Shampoo", "sku": "SHM-01", "retail_price": 20.00 }] }
  ```
- **Errors**: `401 Unauthorized`

### `POST /api/v1/products`
- **Purpose**: Adds a new product to the branch's catalog.
- **HTTP Method**: POST
- **URL**: `/api/v1/products`
- **Authentication requirement**: Required (Manager/Owner)
- **Request**:
  ```json
  { "branch_id": "uuid", "name": "Shampoo", "sku": "SHM-01", "retail_price": 20.00 }
  ```
- **Response**:
  ```json
  { "id": "uuid", "status": "active" }
  ```
- **Errors**: `400 Bad Request`, `409 Conflict` (SKU exists)

---

## 6. Appointments

### `POST /api/v1/appointments`
- **Purpose**: Creates a new booking on the calendar.
- **HTTP Method**: POST
- **URL**: `/api/v1/appointments`
- **Authentication requirement**: Required
- **Request**:
  ```json
  {
    "branch_id": "uuid",
    "customer_id": "uuid",
    "employee_id": "uuid",
    "service_id": "uuid",
    "start_time": "2023-10-25T10:00:00Z",
    "end_time": "2023-10-25T11:00:00Z"
  }
  ```
- **Response**:
  ```json
  { "id": "uuid", "status": "booked" }
  ```
- **Errors**: `400 Bad Request` (Invalid time range), `409 Conflict` (Double booking)

### `PUT /api/v1/appointments/{id}/status`
- **Purpose**: Updates the lifecycle state of a booking (e.g., booked -> confirmed -> completed).
- **HTTP Method**: PUT
- **URL**: `/api/v1/appointments/{id}/status`
- **Authentication requirement**: Required
- **Request**:
  ```json
  { "status": "completed" }
  ```
- **Response**:
  ```json
  { "id": "uuid", "status": "completed" }
  ```
- **Errors**: `400 Bad Request`, `404 Not Found`

---

## 7. Invoices

### `POST /api/v1/invoices`
- **Purpose**: Generates a financial bill for a customer.
- **HTTP Method**: POST
- **URL**: `/api/v1/invoices`
- **Authentication requirement**: Required
- **Request**:
  ```json
  {
    "branch_id": "uuid",
    "customer_id": "uuid",
    "employee_id": "uuid",
    "subtotal": 100.00,
    "tax_total": 5.00,
    "total_amount": 105.00,
    "items": [
      { "item_type": "service", "service_id": "uuid", "quantity": 1, "unit_price": 100.00 }
    ]
  }
  ```
- **Response**:
  ```json
  { "id": "uuid", "status": "unpaid" }
  ```
- **Errors**: `400 Bad Request` (Math mismatch)

### `GET /api/v1/invoices/{id}`
- **Purpose**: Retrieves a specific invoice for re-printing or auditing.
- **HTTP Method**: GET
- **URL**: `/api/v1/invoices/{id}`
- **Authentication requirement**: Required
- **Request**: None
- **Response**:
  ```json
  { "id": "uuid", "total_amount": 105.00, "status": "paid", "items": [...] }
  ```
- **Errors**: `404 Not Found`

---

## 8. Payments

### `POST /api/v1/payments`
- **Purpose**: Records funds received to mark an invoice as paid.
- **HTTP Method**: POST
- **URL**: `/api/v1/payments`
- **Authentication requirement**: Required
- **Request**:
  ```json
  { "invoice_id": "uuid", "branch_id": "uuid", "payment_method": "card", "amount": 105.00 }
  ```
- **Response**:
  ```json
  { "id": "uuid", "status": "completed" }
  ```
- **Errors**: `400 Bad Request` (Amount exceeds invoice total)

---

## 9. Receipts

### `GET /api/v1/receipts`
- **Purpose**: Fetches the branch's receipt templates (headers, footers, logos) for local ESC/POS printing.
- **HTTP Method**: GET
- **URL**: `/api/v1/receipts?branch_id=uuid`
- **Authentication requirement**: Required
- **Request**: None
- **Response**:
  ```json
  { "data": [{ "id": "uuid", "header_text": "Welcome to Habiba Salon", "footer_text": "Thank you!" }] }
  ```
- **Errors**: `401 Unauthorized`

### `PUT /api/v1/receipts/{id}`
- **Purpose**: Updates the legal text or logo on physical printouts.
- **HTTP Method**: PUT
- **URL**: `/api/v1/receipts/{id}`
- **Authentication requirement**: Required (Owner)
- **Request**:
  ```json
  { "footer_text": "Follow us on Instagram!" }
  ```
- **Response**:
  ```json
  { "id": "uuid", "footer_text": "Follow us on Instagram!" }
  ```
- **Errors**: `403 Forbidden`

---

## 10. Inventory

### `POST /api/v1/inventory/movements`
- **Purpose**: Records stock adjustments, incoming shipments, or deductions from sales.
- **HTTP Method**: POST
- **URL**: `/api/v1/inventory/movements`
- **Authentication requirement**: Required
- **Request**:
  ```json
  {
    "branch_id": "uuid",
    "product_id": "uuid",
    "movement_type": "adjust",
    "quantity": 5,
    "reason": "Manual restock"
  }
  ```
- **Response**:
  ```json
  { "id": "uuid", "movement_type": "adjust" }
  ```
- **Errors**: `400 Bad Request`

### `GET /api/v1/inventory/movements`
- **Purpose**: Retrieves the ledger of stock changes to calculate current quantity on hand.
- **HTTP Method**: GET
- **URL**: `/api/v1/inventory/movements?branch_id=uuid&product_id=uuid`
- **Authentication requirement**: Required
- **Request**: None
- **Response**:
  ```json
  { "data": [{ "id": "uuid", "quantity": 5, "movement_type": "adjust" }] }
  ```
- **Errors**: `401 Unauthorized`

---

## 11. Analytics

### `GET /api/v1/analytics/dashboard`
- **Purpose**: Fetches aggregated high-level metrics for the owner dashboard (Revenue, Appointments).
- **HTTP Method**: GET
- **URL**: `/api/v1/analytics/dashboard?branch_id=uuid&date=2023-10-25`
- **Authentication requirement**: Required (Owner)
- **Request**: None
- **Response**:
  ```json
  { "total_revenue": 1500.00, "total_appointments": 24, "new_customers": 3 }
  ```
- **Errors**: `403 Forbidden`

### `GET /api/v1/analytics/reports`
- **Purpose**: Generates detailed exports (e.g., CSV data for accounting).
- **HTTP Method**: GET
- **URL**: `/api/v1/analytics/reports?branch_id=uuid&type=sales&start_date=...`
- **Authentication requirement**: Required (Owner)
- **Request**: None
- **Response**:
  ```json
  { "download_url": "https://..." }
  ```
- **Errors**: `403 Forbidden`

---

## 12. Notifications

### `POST /api/v1/notifications/send`
- **Purpose**: Triggers an SMS or Email to a customer (e.g., appointment reminder).
- **HTTP Method**: POST
- **URL**: `/api/v1/notifications/send`
- **Authentication requirement**: Required (Internal/Edge Function triggered)
- **Request**:
  ```json
  { "branch_id": "uuid", "customer_id": "uuid", "type": "sms", "payload": "Your appointment is confirmed." }
  ```
- **Response**:
  ```json
  { "id": "uuid", "status": "pending" }
  ```
- **Errors**: `400 Bad Request`

---

## 13. Settings

### `GET /api/v1/settings`
- **Purpose**: Retrieves global or branch-specific configurations (e.g., local tax rate).
- **HTTP Method**: GET
- **URL**: `/api/v1/settings?branch_id=uuid`
- **Authentication requirement**: Required
- **Request**: None
- **Response**:
  ```json
  { "data": [{ "setting_key": "tax_rate", "setting_value": "0.05" }] }
  ```
- **Errors**: `401 Unauthorized`

### `PUT /api/v1/settings/{key}`
- **Purpose**: Updates a configuration value.
- **HTTP Method**: PUT
- **URL**: `/api/v1/settings/{key}`
- **Authentication requirement**: Required (Owner)
- **Request**:
  ```json
  { "setting_value": "0.08" }
  ```
- **Response**:
  ```json
  { "setting_key": "tax_rate", "setting_value": "0.08" }
  ```
- **Errors**: `403 Forbidden`
