package com.habiba.salonos.customers.presentation

import com.habiba.salonos.customers.domain.Customer
import com.habiba.salonos.customers.domain.repository.CustomerRepository
import com.habiba.salonos.customers.presentation.add.AddCustomerViewModel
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

    @Test fun `customer create flow saves through repository`() = runTest(dispatcher) {
        val repository = FakeCustomerRepository(); val viewModel = AddCustomerViewModel(repository)
        viewModel.updateFirstName("Habiba"); viewModel.updatePhone("0300 1234567"); viewModel.saveCustomer()
        assertEquals(1, repository.saved.size)
        assertEquals("Habiba", repository.saved.single().firstName)
        assertTrue(viewModel.uiState.value.saveSuccess)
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
