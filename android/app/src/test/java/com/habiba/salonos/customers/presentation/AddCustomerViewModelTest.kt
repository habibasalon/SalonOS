package com.habiba.salonos.customers.presentation

import com.habiba.salonos.customers.domain.Customer
import com.habiba.salonos.customers.domain.repository.CustomerRepository
import com.habiba.salonos.customers.presentation.add.AddCustomerViewModel
import com.habiba.salonos.sync.domain.SyncContext
import com.habiba.salonos.sync.repository.SyncContextProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class AddCustomerViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    @Before fun setup() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun `customer create flow saves with selected cloud branch`() = runTest(dispatcher) {
        val repository = FakeCustomerRepository()
        val branchId = UUID.fromString("22000000-0000-0000-0000-000000000001")
        val viewModel = AddCustomerViewModel(
            repository = repository,
            syncContextProvider = FakeSyncContextProvider(SyncContext("10000000-0000-0000-0000-000000000001", branchId.toString(), "device-1"))
        )
        viewModel.updateFirstName("Habiba"); viewModel.updatePhone("0300 1234567"); viewModel.saveCustomer()
        assertEquals(1, repository.saved.size)
        assertEquals("Habiba", repository.saved.single().firstName)
        assertEquals(branchId, repository.saved.single().branchId)
        assertTrue(viewModel.uiState.value.saveSuccess)
    }

    @Test fun `customer create without selected tenant reports tenant required`() = runTest(dispatcher) {
        val repository = FakeCustomerRepository()
        val viewModel = AddCustomerViewModel(repository = repository, syncContextProvider = FakeSyncContextProvider(null))
        viewModel.updateFirstName("Habiba"); viewModel.updatePhone("0300 1234567"); viewModel.saveCustomer()
        assertEquals(0, repository.saved.size)
        assertEquals("TENANT_SELECTION_REQUIRED", viewModel.uiState.value.saveError)
    }
}

private class FakeCustomerRepository : CustomerRepository {
    val saved = mutableListOf<Customer>(); private val rows = MutableStateFlow<List<Customer>>(emptyList())
    override fun observeAll(): Flow<List<Customer>> = rows
    override fun observeById(id: UUID): Flow<Customer?> = MutableStateFlow(rows.value.firstOrNull { it.id == id })
    override fun search(query: String): Flow<List<Customer>> = rows
    override fun pendingSync(): Flow<List<Customer>> = rows
    override suspend fun insert(customer: Customer) { saved += customer; rows.value = saved.toList() }
    override suspend fun update(customer: Customer) = Unit
    override suspend fun softDelete(id: UUID) = Unit
    override suspend fun count(): Int = saved.size
}

private class FakeSyncContextProvider(private val context: SyncContext?) : SyncContextProvider {
    override fun forBranch(branchId: String): SyncContext = context ?: error("TENANT_SELECTION_REQUIRED")
    override fun selectedContextOrNull(branchId: String): SyncContext? = context
    override fun currentContextOrNull(): SyncContext? = context
}
