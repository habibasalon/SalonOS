package com.habiba.salonos.shared.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.habiba.salonos.analytics.data.local.dao.AnalyticsDao
import com.habiba.salonos.customers.data.local.CustomerDao
import com.habiba.salonos.customers.data.local.CustomerEntity
import com.habiba.salonos.appointments.data.local.AppointmentDao
import com.habiba.salonos.appointments.data.local.AppointmentEntity
import com.habiba.salonos.appointments.data.local.AppointmentServiceEntity
import com.habiba.salonos.appointments.data.local.AppointmentStaffEntity
import com.habiba.salonos.appointments.data.local.AppointmentTimelineEntity
import com.habiba.salonos.appointments.data.local.AppointmentReminderEntity
import com.habiba.salonos.catalog.data.local.dao.CatalogDao
import com.habiba.salonos.catalog.data.local.entity.CatalogCategoryEntity
import com.habiba.salonos.catalog.data.local.entity.CatalogItemEntity
import com.habiba.salonos.catalog.data.local.entity.StockMovementEntity
import com.habiba.salonos.invoices.data.local.dao.InvoiceDao
import com.habiba.salonos.invoices.data.local.entity.InvoiceEntity
import com.habiba.salonos.invoices.data.local.entity.InvoiceItemEntity
import com.habiba.salonos.invoices.data.local.entity.InvoiceDiscountEntity
import com.habiba.salonos.invoices.data.local.entity.InvoiceTaxEntity
import com.habiba.salonos.invoices.data.local.entity.InvoiceHistoryEntity
import com.habiba.salonos.payments.data.local.dao.PaymentDao
import com.habiba.salonos.payments.data.local.entity.CashDrawerSessionEntity
import com.habiba.salonos.payments.data.local.entity.CustomerBalanceLedgerEntity
import com.habiba.salonos.payments.data.local.entity.PaymentEntity
import com.habiba.salonos.payments.data.local.entity.PaymentHistoryEntity
import com.habiba.salonos.payments.data.local.entity.PaymentSplitEntity
import com.habiba.salonos.payments.data.local.entity.RefundEntity
import com.habiba.salonos.payments.data.local.entity.RefundItemEntity
import com.habiba.salonos.payments.data.local.entity.TransactionLedgerEntity
import com.habiba.salonos.sync.data.SyncCursorEntity
import com.habiba.salonos.sync.data.SyncConflictEntity
import com.habiba.salonos.sync.data.SyncDao
import com.habiba.salonos.sync.data.SyncMutationEntity
import com.habiba.salonos.staff.data.local.dao.StaffDao
import com.habiba.salonos.staff.data.local.entity.RoleEntity
import com.habiba.salonos.staff.data.local.entity.StaffAuditEventEntity
import com.habiba.salonos.staff.data.local.entity.StaffMemberEntity
import com.habiba.salonos.staff.data.local.entity.StaffPinCredentialEntity
import com.habiba.salonos.staff.data.local.entity.StaffSessionEntity
import com.habiba.salonos.settings.data.local.dao.SettingsDao
import com.habiba.salonos.settings.data.local.entity.AppointmentSettingsEntity
import com.habiba.salonos.settings.data.local.entity.BranchEntity
import com.habiba.salonos.settings.data.local.entity.BusinessHoursEntity
import com.habiba.salonos.settings.data.local.entity.BusinessProfileEntity
import com.habiba.salonos.settings.data.local.entity.DeviceSettingsEntity
import com.habiba.salonos.settings.data.local.entity.InvoiceSettingsEntity
import com.habiba.salonos.settings.data.local.entity.ReceiptSettingsEntity
import com.habiba.salonos.settings.data.local.entity.TaxSettingsEntity

@Database(
    entities = [
        CustomerEntity::class,
        AppointmentEntity::class,
        AppointmentServiceEntity::class,
        AppointmentStaffEntity::class,
        AppointmentTimelineEntity::class,
        AppointmentReminderEntity::class,
        InvoiceEntity::class,
        InvoiceItemEntity::class,
        InvoiceDiscountEntity::class,
        InvoiceTaxEntity::class,
        InvoiceHistoryEntity::class,
        PaymentEntity::class,
        PaymentSplitEntity::class,
        PaymentHistoryEntity::class,
        CustomerBalanceLedgerEntity::class,
        RefundEntity::class,
        RefundItemEntity::class,
        CashDrawerSessionEntity::class,
        TransactionLedgerEntity::class,
        SyncMutationEntity::class,
        SyncCursorEntity::class,
        SyncConflictEntity::class,
        CatalogCategoryEntity::class,
        CatalogItemEntity::class,
        StockMovementEntity::class,
        RoleEntity::class,
        StaffMemberEntity::class,
        StaffPinCredentialEntity::class,
        StaffSessionEntity::class,
        StaffAuditEventEntity::class,
        BusinessProfileEntity::class,
        BranchEntity::class,
        BusinessHoursEntity::class,
        ReceiptSettingsEntity::class,
        InvoiceSettingsEntity::class,
        AppointmentSettingsEntity::class,
        TaxSettingsEntity::class,
        DeviceSettingsEntity::class
    ],
    version = 10,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class SalonDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun paymentDao(): PaymentDao
    abstract fun syncDao(): SyncDao
    abstract fun catalogDao(): CatalogDao
    abstract fun analyticsDao(): AnalyticsDao
    abstract fun staffDao(): StaffDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE customers ADD COLUMN totalSpentMinor INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE customers ADD COLUMN totalSpentCurrency TEXT NOT NULL DEFAULT 'PKR'")
                db.execSQL("ALTER TABLE payments ADD COLUMN totalAmountMinor INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE payments ADD COLUMN exchangeRateBasisPoints INTEGER NOT NULL DEFAULT 10000")
                db.execSQL("ALTER TABLE payments ADD COLUMN tipAmountMinor INTEGER")
                db.execSQL("ALTER TABLE payments ADD COLUMN serviceChargeMinor INTEGER")
                db.execSQL("ALTER TABLE payments ADD COLUMN cashbackMinor INTEGER")
                db.execSQL("ALTER TABLE payments ADD COLUMN exchangeFeeMinor INTEGER")
                db.execSQL("ALTER TABLE payment_splits ADD COLUMN amountMinor INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE payment_splits ADD COLUMN currency TEXT NOT NULL DEFAULT 'PKR'")
                db.execSQL("ALTER TABLE refunds ADD COLUMN totalAmountMinor INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE refunds ADD COLUMN currency TEXT NOT NULL DEFAULT 'PKR'")
                db.execSQL("ALTER TABLE refund_items ADD COLUMN amountMinor INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE refund_items ADD COLUMN currency TEXT NOT NULL DEFAULT 'PKR'")
                db.execSQL("ALTER TABLE transaction_ledger ADD COLUMN amountMinor INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE transaction_ledger ADD COLUMN currency TEXT NOT NULL DEFAULT 'PKR'")
                db.execSQL("ALTER TABLE customer_balance_ledger ADD COLUMN amountMinor INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE customer_balance_ledger ADD COLUMN currency TEXT NOT NULL DEFAULT 'PKR'")
                db.execSQL("ALTER TABLE cash_drawer_sessions ADD COLUMN openingBalanceMinor INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cash_drawer_sessions ADD COLUMN currency TEXT NOT NULL DEFAULT 'PKR'")
                db.execSQL("ALTER TABLE invoice_taxes ADD COLUMN rateBasisPoints INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS sync_mutations (
                        id TEXT NOT NULL PRIMARY KEY,
                        entityType TEXT NOT NULL,
                        entityId TEXT NOT NULL,
                        operation TEXT NOT NULL,
                        priority TEXT NOT NULL,
                        priorityRank INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        payloadJson TEXT NOT NULL,
                        idempotencyKey TEXT NOT NULL,
                        dependencyKey TEXT,
                        attemptCount INTEGER NOT NULL,
                        maxAttempts INTEGER NOT NULL,
                        lastAttemptAt TEXT,
                        nextAttemptAt TEXT,
                        lastError TEXT,
                        createdAt TEXT NOT NULL,
                        updatedAt TEXT NOT NULL,
                        processedAt TEXT,
                        branchId TEXT NOT NULL,
                        organizationId TEXT NOT NULL,
                        deviceId TEXT NOT NULL,
                        schemaVersion INTEGER NOT NULL,
                        entityVersion INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sync_mutations_status ON sync_mutations(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sync_mutations_priorityRank_createdAt ON sync_mutations(priorityRank, createdAt)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sync_mutations_entityType_entityId ON sync_mutations(entityType, entityId)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_sync_mutations_idempotencyKey ON sync_mutations(idempotencyKey)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sync_mutations_dependencyKey ON sync_mutations(dependencyKey)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sync_mutations_nextAttemptAt ON sync_mutations(nextAttemptAt)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sync_mutations_branchId ON sync_mutations(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sync_mutations_organizationId ON sync_mutations(organizationId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sync_mutations_createdAt ON sync_mutations(createdAt)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS sync_cursors (
                        id TEXT NOT NULL PRIMARY KEY,
                        entityType TEXT NOT NULL,
                        branchId TEXT NOT NULL,
                        organizationId TEXT NOT NULL,
                        lastPulledAt TEXT,
                        remoteCursor TEXT,
                        updatedAt TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_sync_cursors_entityType_branchId_organizationId ON sync_cursors(entityType, branchId, organizationId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sync_cursors_branchId ON sync_cursors(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sync_cursors_organizationId ON sync_cursors(organizationId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sync_cursors_lastPulledAt ON sync_cursors(lastPulledAt)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS catalog_categories (
                        id TEXT NOT NULL PRIMARY KEY,
                        organizationId TEXT NOT NULL,
                        branchId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        description TEXT,
                        type TEXT,
                        sortOrder INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        createdAt TEXT NOT NULL,
                        updatedAt TEXT NOT NULL,
                        deletedAt TEXT,
                        syncState TEXT NOT NULL,
                        version INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS catalog_items (
                        id TEXT NOT NULL PRIMARY KEY,
                        organizationId TEXT NOT NULL,
                        branchId TEXT NOT NULL,
                        type TEXT NOT NULL,
                        categoryId TEXT,
                        sku TEXT,
                        barcode TEXT,
                        name TEXT NOT NULL,
                        description TEXT,
                        status TEXT NOT NULL,
                        basePriceMinor INTEGER NOT NULL,
                        basePriceCurrency TEXT NOT NULL,
                        costPriceMinor INTEGER,
                        costPriceCurrency TEXT,
                        taxable INTEGER NOT NULL,
                        taxRateBasisPoints INTEGER NOT NULL,
                        durationMinutes INTEGER,
                        requiresAppointment INTEGER NOT NULL,
                        requiresStaff INTEGER NOT NULL,
                        trackInventory INTEGER NOT NULL,
                        stockQuantity INTEGER NOT NULL,
                        lowStockThreshold INTEGER,
                        unit TEXT,
                        brand TEXT,
                        supplierName TEXT,
                        commissionEligible INTEGER NOT NULL,
                        commissionRateBasisPoints INTEGER,
                        createdAt TEXT NOT NULL,
                        updatedAt TEXT NOT NULL,
                        deletedAt TEXT,
                        createdBy TEXT,
                        updatedBy TEXT,
                        syncState TEXT NOT NULL,
                        version INTEGER NOT NULL,
                        FOREIGN KEY(categoryId) REFERENCES catalog_categories(id) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS stock_movements (
                        id TEXT NOT NULL PRIMARY KEY,
                        organizationId TEXT NOT NULL,
                        branchId TEXT NOT NULL,
                        catalogItemId TEXT NOT NULL,
                        movementType TEXT NOT NULL,
                        quantity INTEGER NOT NULL,
                        unitCostMinor INTEGER,
                        unitCostCurrency TEXT,
                        reason TEXT,
                        referenceType TEXT,
                        referenceId TEXT,
                        createdAt TEXT NOT NULL,
                        createdBy TEXT,
                        syncState TEXT NOT NULL,
                        version INTEGER NOT NULL,
                        FOREIGN KEY(catalogItemId) REFERENCES catalog_items(id) ON UPDATE NO ACTION ON DELETE NO ACTION
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_categories_organizationId ON catalog_categories(organizationId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_categories_branchId ON catalog_categories(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_categories_type ON catalog_categories(type)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_categories_name ON catalog_categories(name)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_categories_status ON catalog_categories(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_categories_syncState ON catalog_categories(syncState)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_categories_deletedAt ON catalog_categories(deletedAt)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_items_organizationId ON catalog_items(organizationId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_items_branchId ON catalog_items(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_items_type ON catalog_items(type)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_items_categoryId ON catalog_items(categoryId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_items_sku ON catalog_items(sku)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_items_barcode ON catalog_items(barcode)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_items_name ON catalog_items(name)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_items_status ON catalog_items(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_items_syncState ON catalog_items(syncState)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_items_deletedAt ON catalog_items(deletedAt)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_catalog_items_branchId_sku_not_null ON catalog_items(branchId, sku) WHERE sku IS NOT NULL")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_catalog_items_branchId_barcode_not_null ON catalog_items(branchId, barcode) WHERE barcode IS NOT NULL")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_stock_movements_organizationId ON stock_movements(organizationId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_stock_movements_branchId ON stock_movements(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_stock_movements_catalogItemId ON stock_movements(catalogItemId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_stock_movements_movementType ON stock_movements(movementType)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_stock_movements_syncState ON stock_movements(syncState)")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS index_invoices_createdAt ON invoices(createdAt)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_invoices_status ON invoices(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_invoices_branchId ON invoices(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_payments_receivedAt ON payments(receivedAt)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_payments_status ON payments(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_payments_branchId ON payments(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_payment_splits_method ON payment_splits(method)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_refunds_createdAt ON refunds(createdAt)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_refunds_status ON refunds(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_refunds_branchId ON refunds(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_appointments_date ON appointments(date)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_appointments_status ON appointments(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_appointments_source ON appointments(source)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_appointments_employeeId ON appointments(employeeId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_appointments_branchId ON appointments(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_customers_createdAt ON customers(createdAt)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_customers_status ON customers(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_stock_movements_createdAt ON stock_movements(createdAt)")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS staff_roles (
                        id TEXT NOT NULL PRIMARY KEY,
                        organizationId TEXT NOT NULL,
                        branchId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        description TEXT,
                        type TEXT NOT NULL,
                        isSystemRole INTEGER NOT NULL,
                        permissionsCsv TEXT NOT NULL,
                        status TEXT NOT NULL,
                        createdAt TEXT NOT NULL,
                        updatedAt TEXT NOT NULL,
                        deletedAt TEXT,
                        syncState TEXT NOT NULL,
                        version INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS staff_members (
                        id TEXT NOT NULL PRIMARY KEY,
                        organizationId TEXT NOT NULL,
                        branchId TEXT NOT NULL,
                        employeeNumber TEXT NOT NULL,
                        firstName TEXT NOT NULL,
                        lastName TEXT NOT NULL,
                        fullName TEXT NOT NULL,
                        phone TEXT,
                        email TEXT,
                        roleId TEXT NOT NULL,
                        status TEXT NOT NULL,
                        jobTitle TEXT,
                        specialtiesCsv TEXT NOT NULL,
                        canTakeAppointments INTEGER NOT NULL,
                        canReceivePayments INTEGER NOT NULL,
                        commissionEligible INTEGER NOT NULL,
                        commissionRateBasisPoints INTEGER,
                        hireDate TEXT,
                        terminationDate TEXT,
                        lastLoginAt TEXT,
                        createdAt TEXT NOT NULL,
                        updatedAt TEXT NOT NULL,
                        deletedAt TEXT,
                        createdBy TEXT,
                        updatedBy TEXT,
                        syncState TEXT NOT NULL,
                        version INTEGER NOT NULL,
                        FOREIGN KEY(roleId) REFERENCES staff_roles(id) ON UPDATE NO ACTION ON DELETE NO ACTION
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS staff_pin_credentials (
                        id TEXT NOT NULL PRIMARY KEY,
                        staffId TEXT NOT NULL,
                        pinHash TEXT NOT NULL,
                        salt TEXT NOT NULL,
                        algorithm TEXT NOT NULL,
                        createdAt TEXT NOT NULL,
                        updatedAt TEXT NOT NULL,
                        FOREIGN KEY(staffId) REFERENCES staff_members(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS staff_sessions (
                        id TEXT NOT NULL PRIMARY KEY,
                        staffId TEXT NOT NULL,
                        branchId TEXT NOT NULL,
                        organizationId TEXT NOT NULL,
                        startedAt TEXT NOT NULL,
                        endedAt TEXT,
                        deviceId TEXT NOT NULL,
                        status TEXT NOT NULL,
                        FOREIGN KEY(staffId) REFERENCES staff_members(id) ON UPDATE NO ACTION ON DELETE NO ACTION
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS staff_audit_events (
                        id TEXT NOT NULL PRIMARY KEY,
                        organizationId TEXT NOT NULL,
                        branchId TEXT NOT NULL,
                        staffId TEXT,
                        eventType TEXT NOT NULL,
                        entityType TEXT,
                        entityId TEXT,
                        description TEXT NOT NULL,
                        createdAt TEXT NOT NULL,
                        deviceId TEXT NOT NULL,
                        FOREIGN KEY(staffId) REFERENCES staff_members(id) ON UPDATE NO ACTION ON DELETE NO ACTION
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_roles_organizationId ON staff_roles(organizationId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_roles_branchId ON staff_roles(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_roles_status ON staff_roles(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_roles_syncState ON staff_roles(syncState)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_roles_deletedAt ON staff_roles(deletedAt)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_members_organizationId ON staff_members(organizationId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_members_branchId ON staff_members(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_members_roleId ON staff_members(roleId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_members_employeeNumber ON staff_members(employeeNumber)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_members_phone ON staff_members(phone)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_members_email ON staff_members(email)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_members_status ON staff_members(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_members_syncState ON staff_members(syncState)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_members_deletedAt ON staff_members(deletedAt)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_staff_members_branchId_employeeNumber ON staff_members(branchId, employeeNumber)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_staff_members_branchId_phone ON staff_members(branchId, phone)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_staff_members_branchId_email ON staff_members(branchId, email)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_staff_pin_credentials_staffId ON staff_pin_credentials(staffId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_sessions_organizationId ON staff_sessions(organizationId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_sessions_branchId ON staff_sessions(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_sessions_staffId ON staff_sessions(staffId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_sessions_status ON staff_sessions(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_audit_events_organizationId ON staff_audit_events(organizationId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_audit_events_branchId ON staff_audit_events(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_audit_events_staffId ON staff_audit_events(staffId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_audit_events_eventType ON staff_audit_events(eventType)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_staff_audit_events_createdAt ON staff_audit_events(createdAt)")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS business_profiles (
                        id TEXT NOT NULL PRIMARY KEY, organizationId TEXT NOT NULL, businessName TEXT NOT NULL,
                        legalName TEXT, ownerName TEXT, phone TEXT, alternatePhone TEXT, email TEXT, website TEXT,
                        addressLine1 TEXT, addressLine2 TEXT, city TEXT, province TEXT, country TEXT NOT NULL,
                        postalCode TEXT, taxRegistrationNumber TEXT, logoUri TEXT, brandColor TEXT, status TEXT NOT NULL,
                        createdAt TEXT NOT NULL, updatedAt TEXT NOT NULL, deletedAt TEXT, syncState TEXT NOT NULL, version INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS branches (
                        id TEXT NOT NULL PRIMARY KEY, organizationId TEXT NOT NULL, branchCode TEXT NOT NULL, branchName TEXT NOT NULL,
                        phone TEXT, email TEXT, addressLine1 TEXT, addressLine2 TEXT, city TEXT, province TEXT, country TEXT NOT NULL,
                        postalCode TEXT, timezone TEXT NOT NULL, currencyCode TEXT NOT NULL, isPrimary INTEGER NOT NULL, status TEXT NOT NULL,
                        createdAt TEXT NOT NULL, updatedAt TEXT NOT NULL, deletedAt TEXT, syncState TEXT NOT NULL, version INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS business_hours (
                        id TEXT NOT NULL PRIMARY KEY, organizationId TEXT NOT NULL, branchId TEXT NOT NULL, dayOfWeek TEXT NOT NULL,
                        isOpen INTEGER NOT NULL, openTime TEXT, closeTime TEXT, breakStartTime TEXT, breakEndTime TEXT,
                        createdAt TEXT NOT NULL, updatedAt TEXT NOT NULL, syncState TEXT NOT NULL, version INTEGER NOT NULL,
                        FOREIGN KEY(branchId) REFERENCES branches(id) ON UPDATE NO ACTION ON DELETE NO ACTION
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS receipt_settings (
                        id TEXT NOT NULL PRIMARY KEY, organizationId TEXT NOT NULL, branchId TEXT NOT NULL,
                        showLogo INTEGER NOT NULL, showBusinessName INTEGER NOT NULL, showBranchAddress INTEGER NOT NULL,
                        showPhone INTEGER NOT NULL, showTaxNumber INTEGER NOT NULL, footerMessage TEXT, thankYouMessage TEXT NOT NULL,
                        showCustomerName INTEGER NOT NULL, showStaffName INTEGER NOT NULL, showAppointmentInfo INTEGER NOT NULL,
                        showPaymentBreakdown INTEGER NOT NULL, showQrCode INTEGER NOT NULL, googleReviewUrl TEXT, whatsappNumber TEXT,
                        paperWidth INTEGER NOT NULL, charactersPerLine INTEGER NOT NULL, cutterEnabled INTEGER NOT NULL,
                        defaultCopies INTEGER NOT NULL, templateName TEXT NOT NULL, createdAt TEXT NOT NULL, updatedAt TEXT NOT NULL,
                        syncState TEXT NOT NULL, version INTEGER NOT NULL,
                        FOREIGN KEY(branchId) REFERENCES branches(id) ON UPDATE NO ACTION ON DELETE NO ACTION
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS invoice_settings (
                        id TEXT NOT NULL PRIMARY KEY, organizationId TEXT NOT NULL, branchId TEXT NOT NULL,
                        invoicePrefix TEXT NOT NULL, nextInvoiceSequence INTEGER NOT NULL, showTaxBreakdown INTEGER NOT NULL,
                        allowDraftInvoices INTEGER NOT NULL, allowVoidInvoices INTEGER NOT NULL, requireCustomerForInvoice INTEGER NOT NULL,
                        defaultInvoiceNotes TEXT, createdAt TEXT NOT NULL, updatedAt TEXT NOT NULL, syncState TEXT NOT NULL, version INTEGER NOT NULL,
                        FOREIGN KEY(branchId) REFERENCES branches(id) ON UPDATE NO ACTION ON DELETE NO ACTION
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS appointment_settings (
                        id TEXT NOT NULL PRIMARY KEY, organizationId TEXT NOT NULL, branchId TEXT NOT NULL,
                        slotDurationMinutes INTEGER NOT NULL, defaultAppointmentDurationMinutes INTEGER NOT NULL,
                        allowWalkIns INTEGER NOT NULL, allowPastAppointments INTEGER NOT NULL, preventDoubleBooking INTEGER NOT NULL,
                        workingHoursEnforced INTEGER NOT NULL, defaultReminderMinutes INTEGER NOT NULL,
                        createdAt TEXT NOT NULL, updatedAt TEXT NOT NULL, syncState TEXT NOT NULL, version INTEGER NOT NULL,
                        FOREIGN KEY(branchId) REFERENCES branches(id) ON UPDATE NO ACTION ON DELETE NO ACTION
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS tax_settings (
                        id TEXT NOT NULL PRIMARY KEY, organizationId TEXT NOT NULL, branchId TEXT NOT NULL,
                        taxName TEXT NOT NULL, taxRateBasisPoints INTEGER NOT NULL, taxInclusivePricing INTEGER NOT NULL,
                        taxEnabled INTEGER NOT NULL, createdAt TEXT NOT NULL, updatedAt TEXT NOT NULL, syncState TEXT NOT NULL, version INTEGER NOT NULL,
                        FOREIGN KEY(branchId) REFERENCES branches(id) ON UPDATE NO ACTION ON DELETE NO ACTION
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS device_settings (
                        id TEXT NOT NULL PRIMARY KEY, organizationId TEXT NOT NULL, branchId TEXT NOT NULL, deviceId TEXT NOT NULL,
                        deviceName TEXT NOT NULL, deviceRole TEXT NOT NULL, printerProfileId TEXT, isPrimaryPos INTEGER NOT NULL,
                        createdAt TEXT NOT NULL, updatedAt TEXT NOT NULL, syncState TEXT NOT NULL, version INTEGER NOT NULL,
                        FOREIGN KEY(branchId) REFERENCES branches(id) ON UPDATE NO ACTION ON DELETE NO ACTION
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_business_profiles_organizationId ON business_profiles(organizationId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_business_profiles_businessName ON business_profiles(businessName)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_business_profiles_status ON business_profiles(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_business_profiles_syncState ON business_profiles(syncState)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_business_profiles_deletedAt ON business_profiles(deletedAt)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_business_profiles_organizationId_businessName ON business_profiles(organizationId, businessName)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_branches_organizationId ON branches(organizationId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_branches_branchCode ON branches(branchCode)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_branches_status ON branches(status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_branches_syncState ON branches(syncState)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_branches_deletedAt ON branches(deletedAt)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_branches_organizationId_branchCode ON branches(organizationId, branchCode)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_business_hours_organizationId ON business_hours(organizationId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_business_hours_branchId ON business_hours(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_business_hours_syncState ON business_hours(syncState)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_business_hours_branchId_dayOfWeek ON business_hours(branchId, dayOfWeek)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_receipt_settings_organizationId ON receipt_settings(organizationId)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_receipt_settings_branchId ON receipt_settings(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_receipt_settings_syncState ON receipt_settings(syncState)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_invoice_settings_organizationId ON invoice_settings(organizationId)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_invoice_settings_branchId ON invoice_settings(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_invoice_settings_syncState ON invoice_settings(syncState)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_appointment_settings_organizationId ON appointment_settings(organizationId)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_appointment_settings_branchId ON appointment_settings(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_appointment_settings_syncState ON appointment_settings(syncState)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_tax_settings_organizationId ON tax_settings(organizationId)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_tax_settings_branchId ON tax_settings(branchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_tax_settings_syncState ON tax_settings(syncState)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_device_settings_organizationId ON device_settings(organizationId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_device_settings_branchId ON device_settings(branchId)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_device_settings_deviceId ON device_settings(deviceId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_device_settings_syncState ON device_settings(syncState)")
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sync_mutations ADD COLUMN lastErrorCode TEXT")
                db.execSQL("ALTER TABLE sync_mutations ADD COLUMN remoteVersion INTEGER")
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS sync_conflicts (
                        id TEXT NOT NULL PRIMARY KEY,
                        organizationId TEXT NOT NULL,
                        branchId TEXT,
                        entityType TEXT NOT NULL,
                        entityId TEXT NOT NULL,
                        localVersion INTEGER,
                        remoteVersion INTEGER,
                        localSnapshot TEXT,
                        remoteSnapshot TEXT NOT NULL,
                        reason TEXT NOT NULL,
                        status TEXT NOT NULL,
                        createdAt TEXT NOT NULL,
                        resolvedAt TEXT,
                        resolution TEXT
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sync_conflicts_organizationId_status ON sync_conflicts(organizationId, status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sync_conflicts_entityType_entityId ON sync_conflicts(entityType, entityId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sync_conflicts_createdAt ON sync_conflicts(createdAt)")
            }
        }

        val ALL_MIGRATIONS = arrayOf(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10)
    }
}
