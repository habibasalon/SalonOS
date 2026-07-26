package com.habiba.salonos.invoices.presentation.create

import com.habiba.salonos.appointments.domain.Appointment
import com.habiba.salonos.appointments.domain.repository.AppointmentRepository
import com.habiba.salonos.catalog.domain.model.CatalogCategory
import com.habiba.salonos.catalog.domain.model.CatalogItem
import com.habiba.salonos.catalog.domain.model.CatalogItemStatus
import com.habiba.salonos.catalog.domain.model.CatalogItemType
import com.habiba.salonos.catalog.domain.model.StockMovement
import com.habiba.salonos.catalog.domain.repository.CatalogRepository
import com.habiba.salonos.customers.domain.Customer
import com.habiba.salonos.customers.domain.CustomerStatus
import com.habiba.salonos.customers.domain.repository.CustomerRepository
import com.habiba.salonos.invoices.domain.model.InvoiceAggregate
import com.habiba.salonos.invoices.domain.repository.InvoiceRepository
import com.habiba.salonos.settings.domain.model.AppointmentSettings
import com.habiba.salonos.settings.domain.model.Branch
import com.habiba.salonos.settings.domain.model.BranchSettingsSnapshot
import com.habiba.salonos.settings.domain.model.BusinessHours
import com.habiba.salonos.settings.domain.model.BusinessProfile
import com.habiba.salonos.settings.domain.model.DeviceSettings
import com.habiba.salonos.settings.domain.model.InvoiceSettings
import com.habiba.salonos.settings.domain.model.ReceiptSettings
import com.habiba.salonos.settings.domain.model.TaxSettings
import com.habiba.salonos.settings.domain.repository.SettingsRepository
import com.habiba.salonos.shared.di.LocalAppIdentity
import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.staff.domain.model.Permission
import com.habiba.salonos.staff.domain.model.Role
import com.habiba.salonos.staff.domain.model.StaffAuditEvent
import com.habiba.salonos.staff.domain.model.StaffMember
import com.habiba.salonos.staff.domain.model.StaffSession
import com.habiba.salonos.staff.domain.model.StaffStatus
import com.habiba.salonos.staff.domain.repository.StaffRepository
import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.sync.domain.SyncContext
import com.habiba.salonos.sync.repository.SyncContextProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class CreateInvoiceViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @Before fun setup() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun `invoice create uses active staff identity after fresh owner setup`() = runTest(dispatcher) {
        val branchId = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val staffId = UUID.fromString("22222222-2222-2222-2222-222222222222")
        val customerId = UUID.fromString("33333333-3333-3333-3333-333333333333")
        val itemId = UUID.fromString("44444444-4444-4444-4444-444444444444")
        val invoiceRepository = FakeInvoiceRepository()
        val settingsRepository = FakeSettingsRepository()
        val viewModel = CreateInvoiceViewModel(
            invoices = invoiceRepository,
            customers = FakeCustomerRepository(listOf(customer(customerId, branchId))),
            catalogRepository = FakeCatalogRepository(listOf(service(itemId, branchId))),
            appointments = FakeAppointmentRepository(),
            staffRepository = FakeStaffRepository(staff(staffId, branchId)),
            settingsRepository = settingsRepository,
            syncContextProvider = FakeSyncContextProvider(branchId)
        )
        val collection = launch { viewModel.uiState.collect {} }

        viewModel.selectCustomer(customerId)
        viewModel.selectCatalogItem(itemId)
        viewModel.create()
        advanceUntilIdle()

        val saved = invoiceRepository.saved.single()
        assertTrue(settingsRepository.ensureDefaultSettingsCalled)
        assertEquals(branchId, settingsRepository.nextInvoiceBranchId)
        assertEquals(branchId, saved.invoice.branchId)
        assertEquals(staffId, saved.invoice.employeeId)
        assertEquals(staffId, saved.invoice.createdBy)
        assertEquals(staffId, saved.invoice.cashierId)
        assertEquals(staffId, saved.items.single().employeeId)
        assertNotEquals(LocalAppIdentity.employeeId, saved.invoice.employeeId)
        collection.cancel()
    }

    @Test fun `created invoice navigation event can be consumed before returning to form`() = runTest(dispatcher) {
        val branchId = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val staffId = UUID.fromString("22222222-2222-2222-2222-222222222222")
        val customerId = UUID.fromString("33333333-3333-3333-3333-333333333333")
        val itemId = UUID.fromString("44444444-4444-4444-4444-444444444444")
        val viewModel = CreateInvoiceViewModel(
            invoices = FakeInvoiceRepository(),
            customers = FakeCustomerRepository(listOf(customer(customerId, branchId))),
            catalogRepository = FakeCatalogRepository(listOf(service(itemId, branchId))),
            appointments = FakeAppointmentRepository(),
            staffRepository = FakeStaffRepository(staff(staffId, branchId)),
            settingsRepository = FakeSettingsRepository(),
            syncContextProvider = FakeSyncContextProvider(branchId)
        )
        val collection = launch { viewModel.uiState.collect {} }

        viewModel.selectCustomer(customerId)
        viewModel.selectCatalogItem(itemId)
        viewModel.create()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.createdInvoiceId != null)

        viewModel.consumeCreatedInvoice()

        assertEquals(null, viewModel.uiState.value.createdInvoiceId)
        collection.cancel()
    }
}

private class FakeInvoiceRepository : InvoiceRepository {
    val saved = mutableListOf<InvoiceAggregate>()
    override fun observeInvoice(id: UUID): Flow<InvoiceAggregate?> = flowOf(saved.firstOrNull { it.invoice.id == id })
    override fun observeInvoicesForCustomer(customerId: UUID): Flow<List<InvoiceAggregate>> = flowOf(saved.filter { it.invoice.customerId == customerId })
    override fun observeInvoicesForToday(): Flow<List<InvoiceAggregate>> = flowOf(saved)
    override suspend fun getInvoice(id: UUID): InvoiceAggregate? = saved.firstOrNull { it.invoice.id == id }
    override suspend fun saveInvoice(aggregate: InvoiceAggregate) { saved += aggregate }
    override suspend fun softDeleteInvoice(id: UUID) = Unit
    override suspend fun getPendingInvoicesCountForCustomer(customerId: UUID): Int = saved.count { it.invoice.customerId == customerId }
}

private class FakeCustomerRepository(customers: List<Customer>) : CustomerRepository {
    private val rows = MutableStateFlow(customers)
    override fun observeAll(): Flow<List<Customer>> = rows
    override fun observeById(id: UUID): Flow<Customer?> = flowOf(rows.value.firstOrNull { it.id == id })
    override fun search(query: String): Flow<List<Customer>> = rows
    override fun pendingSync(): Flow<List<Customer>> = flowOf(emptyList())
    override suspend fun insert(customer: Customer) = Unit
    override suspend fun update(customer: Customer) = Unit
    override suspend fun softDelete(id: UUID) = Unit
    override suspend fun count(): Int = rows.value.size
}

private class FakeCatalogRepository(services: List<CatalogItem>) : CatalogRepository {
    private val serviceRows = MutableStateFlow(services)
    override fun observeServices(): Flow<List<CatalogItem>> = serviceRows
    override fun observeProducts(): Flow<List<CatalogItem>> = flowOf(emptyList())
    override fun observeItem(id: UUID): Flow<CatalogItem?> = flowOf(serviceRows.value.firstOrNull { it.id == id })
    override fun search(query: String): Flow<List<CatalogItem>> = serviceRows
    override suspend fun createItem(item: CatalogItem) = Unit
    override suspend fun updateItem(item: CatalogItem) = Unit
    override suspend fun archiveItem(id: UUID) = Unit
    override suspend fun createCategory(category: CatalogCategory) = Unit
    override suspend fun updateCategory(category: CatalogCategory) = Unit
    override suspend fun archiveCategory(id: UUID) = Unit
    override suspend fun recordStockMovement(movement: StockMovement, allowNegativeStock: Boolean) = Unit
    override fun observeLowStock(): Flow<List<CatalogItem>> = flowOf(emptyList())
    override fun observeStockMovements(itemId: UUID): Flow<List<StockMovement>> = flowOf(emptyList())
}

private class FakeAppointmentRepository : AppointmentRepository {
    override fun observeToday(): Flow<List<Appointment>> = flowOf(emptyList())
    override fun observeUpcoming(): Flow<List<Appointment>> = flowOf(emptyList())
    override fun observeByCustomer(customerId: UUID): Flow<List<Appointment>> = flowOf(emptyList())
    override fun observeByEmployee(employeeId: UUID): Flow<List<Appointment>> = flowOf(emptyList())
    override fun observeByDate(date: LocalDate): Flow<List<Appointment>> = flowOf(emptyList())
    override fun search(query: String): Flow<List<Appointment>> = flowOf(emptyList())
    override fun pendingSync(): Flow<List<Appointment>> = flowOf(emptyList())
    override suspend fun insert(appointment: Appointment) = Unit
    override suspend fun update(appointment: Appointment) = Unit
    override suspend fun softDelete(id: UUID) = Unit
    override suspend fun count(): Int = 0
}

private class FakeStaffRepository(private val currentStaff: StaffMember) : StaffRepository {
    override fun observeStaff(): Flow<List<StaffMember>> = flowOf(listOf(currentStaff))
    override fun observeActiveStaff(): Flow<List<StaffMember>> = flowOf(listOf(currentStaff))
    override fun observeStaffById(id: UUID): Flow<StaffMember?> = flowOf(currentStaff.takeIf { it.id == id })
    override fun searchStaff(query: String): Flow<List<StaffMember>> = flowOf(listOf(currentStaff))
    override suspend fun createStaff(staff: StaffMember) = Unit
    override suspend fun updateStaff(staff: StaffMember) = Unit
    override suspend fun archiveStaff(id: UUID) = Unit
    override fun observeRoles(): Flow<List<Role>> = flowOf(emptyList())
    override suspend fun createRole(role: Role) = Unit
    override suspend fun updateRole(role: Role) = Unit
    override suspend fun archiveRole(id: UUID) = Unit
    override suspend fun setupFirstOwner(firstName: String, lastName: String, pin: CharArray): StaffMember = currentStaff
    override suspend fun setStaffPin(staffId: UUID, pin: CharArray) = Unit
    override suspend fun loginWithPin(employeeNumber: String, pin: CharArray): StaffMember = currentStaff
    override suspend fun logout() = Unit
    override fun observeActiveSession(): Flow<StaffSession?> = flowOf(null)
    override suspend fun getCurrentStaff(): StaffMember? = currentStaff
    override suspend fun hasPermission(permission: Permission): Boolean = true
    override suspend fun requirePermission(permission: Permission) = Unit
    override suspend fun recordAuditEvent(event: StaffAuditEvent) = Unit
}

private class FakeSettingsRepository : SettingsRepository {
    var ensureDefaultSettingsCalled = false
    var nextInvoiceBranchId: UUID? = null
    override fun observeBusinessProfile(): Flow<BusinessProfile?> = flowOf(null)
    override fun observeBranches(): Flow<List<Branch>> = flowOf(emptyList())
    override fun observePrimaryBranch(): Flow<Branch?> = flowOf(null)
    override fun observeBranchSettings(branchId: UUID): Flow<BranchSettingsSnapshot> = flowOf(emptySnapshot())
    override suspend fun saveBusinessProfile(profile: BusinessProfile) = Unit
    override suspend fun saveBranch(branch: Branch) = Unit
    override suspend fun archiveBranch(id: UUID) = Unit
    override suspend fun saveBusinessHours(hours: BusinessHours) = Unit
    override suspend fun saveReceiptSettings(settings: ReceiptSettings) = Unit
    override suspend fun saveInvoiceSettings(settings: InvoiceSettings) = Unit
    override suspend fun saveAppointmentSettings(settings: AppointmentSettings) = Unit
    override suspend fun saveTaxSettings(settings: TaxSettings) = Unit
    override suspend fun saveDeviceSettings(settings: DeviceSettings) = Unit
    override suspend fun ensureDefaultSettings() { ensureDefaultSettingsCalled = true }
    override suspend fun currentBranchSettings(branchId: UUID): BranchSettingsSnapshot = emptySnapshot()
    override suspend fun nextInvoiceNumber(branchId: UUID): String {
        nextInvoiceBranchId = branchId
        return "INV-0001"
    }
}

private class FakeSyncContextProvider(private val branchId: UUID) : SyncContextProvider {
    private val context = SyncContext(LocalAppIdentity.organizationId, branchId.toString(), LocalAppIdentity.deviceId)
    override fun forBranch(branchId: String): SyncContext = context
    override fun selectedContextOrNull(branchId: String): SyncContext? = context
    override fun currentContextOrNull(): SyncContext? = context
}

private fun emptySnapshot() = BranchSettingsSnapshot(null, null, emptyList(), null, null, null, null, null)

private fun customer(id: UUID, branchId: UUID): Customer {
    val now = LocalDateTime.now()
    return Customer(id, branchId, "Walk-in", "Customer", "0300", null, null, null, null, null, null, null, null, null, null, null,
        0, 0, Money.local(0), null, CustomerStatus.Active, SyncStatus.PENDING, now, now, null)
}

private fun service(id: UUID, branchId: UUID): CatalogItem {
    val now = LocalDateTime.now()
    return CatalogItem(id, LocalAppIdentity.organizationId, branchId, CatalogItemType.SERVICE, null, null, null, "Haircut", null,
        CatalogItemStatus.ACTIVE, Money.local(2500), null, false, 0, 45, false, true, false, 0, null, null, null, null,
        false, null, now, now, null, null, null, SyncStatus.PENDING, 1)
}

private fun staff(id: UUID, branchId: UUID): StaffMember {
    val now = LocalDateTime.now()
    return StaffMember(id, LocalAppIdentity.organizationId, branchId, "OWNER-001", "Habiba", "Owner", "Habiba Owner", null, null,
        UUID.randomUUID(), StaffStatus.ACTIVE, "Owner", emptyList(), true, true, false, null, now.toLocalDate(), null, null,
        now, now, null, null, null, SyncStatus.PENDING, 1)
}
