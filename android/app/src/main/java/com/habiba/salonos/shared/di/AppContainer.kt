package com.habiba.salonos.shared.di

import android.content.Context
import androidx.room.Room
import com.habiba.salonos.analytics.data.repository.RoomAnalyticsRepository
import com.habiba.salonos.appointments.data.repository.OfflineFirstAppointmentRepository
import com.habiba.salonos.catalog.data.repository.OfflineFirstCatalogRepository
import com.habiba.salonos.bluetooth.data.BluetoothRepository
import com.habiba.salonos.bluetooth.data.ClassicBluetoothManager
import com.habiba.salonos.bluetooth.data.ClassicConnectionManager
import com.habiba.salonos.bluetooth.data.ConnectionRepository
import com.habiba.salonos.printer.DefaultPrinterLogger
import com.habiba.salonos.printer.PrinterService
import com.habiba.salonos.customers.data.repository.CustomerRepositoryImpl
import com.habiba.salonos.invoices.data.local.repository.OfflineFirstInvoiceRepository
import com.habiba.salonos.payments.data.repository.OfflineFirstPaymentRepository
import com.habiba.salonos.printer.receipt.EscPosReceiptRenderer
import com.habiba.salonos.printer.receipt.ReceiptGenerator
import com.habiba.salonos.printer.receipt.ReceiptRenderer
import com.habiba.salonos.shared.database.SalonDatabase
import com.habiba.salonos.shared.supabase.SupabaseClientProvider
import com.habiba.salonos.settings.data.repository.OfflineFirstSettingsRepository
import com.habiba.salonos.staff.data.repository.OfflineFirstStaffRepository
import com.habiba.salonos.staff.domain.permission.PermissionEngine
import com.habiba.salonos.sync.InMemorySyncQueue
import com.habiba.salonos.sync.repository.RoomSyncRepository
import com.habiba.salonos.sync.remote.SupabaseAuthDataSource
import com.habiba.salonos.sync.status.SyncStatusRepository
import com.habiba.salonos.sync.tenant.CloudTenantContextRepository
import com.habiba.salonos.sync.tenant.CloudTenantContextStore

class AppContainer(private val context: Context) {
    private val bluetoothManager by lazy { ClassicBluetoothManager(context.applicationContext) }
    val connectionManager by lazy { ClassicConnectionManager(context.applicationContext) }
    val bluetoothRepository by lazy { BluetoothRepository(bluetoothManager) }
    val connectionRepository by lazy { ConnectionRepository(connectionManager) }
    val printerService by lazy { PrinterService(connectionManager, DefaultPrinterLogger()) }
    val database: SalonDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            SalonDatabase::class.java,
            "salonos.db"
        )
            .addMigrations(*SalonDatabase.ALL_MIGRATIONS)
            .build()
    }

    val customerDao by lazy { database.customerDao() }
    val appointmentDao by lazy { database.appointmentDao() }
    val invoiceDao by lazy { database.invoiceDao() }
    val paymentDao by lazy { database.paymentDao() }
    val syncDao by lazy { database.syncDao() }
    val catalogDao by lazy { database.catalogDao() }
    val analyticsDao by lazy { database.analyticsDao() }
    val staffDao by lazy { database.staffDao() }
    val settingsDao by lazy { database.settingsDao() }
    val syncQueue by lazy { InMemorySyncQueue() }
    val syncRepository by lazy { RoomSyncRepository(syncDao) }
    val cloudTenantContextStore by lazy { CloudTenantContextStore(context.applicationContext) }
    val cloudTenantContextRepository by lazy { CloudTenantContextRepository(cloudTenantContextStore) }
    val syncContextProvider by lazy { cloudTenantContextStore }
    val permissionEngine by lazy { PermissionEngine() }
    val cloudAuthRepository by lazy { SupabaseAuthDataSource(context.applicationContext) }
    val syncStatusRepository by lazy {
        SyncStatusRepository(
            appContext = context.applicationContext,
            database = database,
            syncDao = syncDao,
            tenantContextStore = cloudTenantContextStore,
            syncRepository = syncRepository,
            customerDao = customerDao,
            catalogDao = catalogDao
        )
    }

    val customerRepository by lazy {
        CustomerRepositoryImpl(
            database = database,
            customerDao = customerDao,
            syncRepository = syncRepository,
            syncContextProvider = syncContextProvider
        )
    }
    val appointmentRepository by lazy {
        OfflineFirstAppointmentRepository(database, appointmentDao, syncRepository, syncContextProvider)
    }
    val invoiceRepository by lazy {
        OfflineFirstInvoiceRepository(database, invoiceDao, syncRepository, syncContextProvider)
    }
    val paymentRepository by lazy {
        OfflineFirstPaymentRepository(database, paymentDao, invoiceDao, syncRepository, syncContextProvider)
    }
    val catalogRepository by lazy {
        OfflineFirstCatalogRepository(
            database = database,
            catalogDao = catalogDao,
            syncRepository = syncRepository,
            syncContextProvider = syncContextProvider
        )
    }
    val analyticsRepository by lazy { RoomAnalyticsRepository(analyticsDao) }
    val staffRepository by lazy {
        OfflineFirstStaffRepository(
            database = database,
            staffDao = staffDao,
            syncRepository = syncRepository,
            syncContextProvider = syncContextProvider,
            permissionEngine = permissionEngine
        )
    }
    val settingsRepository by lazy {
        OfflineFirstSettingsRepository(
            database = database,
            dao = settingsDao,
            syncRepository = syncRepository,
            syncContextProvider = syncContextProvider
        )
    }

    val receiptGenerator: ReceiptGenerator by lazy { ReceiptGenerator() }
    val receiptRenderer: ReceiptRenderer by lazy { EscPosReceiptRenderer() }

    val supabaseClientProvider: SupabaseClientProvider = SupabaseClientProvider
}
