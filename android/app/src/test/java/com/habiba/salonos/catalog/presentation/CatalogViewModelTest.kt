package com.habiba.salonos.catalog.presentation

import com.habiba.salonos.catalog.domain.model.*
import com.habiba.salonos.catalog.domain.repository.CatalogRepository
import com.habiba.salonos.sync.domain.SyncContext
import com.habiba.salonos.sync.repository.SyncContextProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import org.junit.*
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    @Before fun setup() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()
    @Test fun `catalog service create flow saves canonical money`() = runTest(dispatcher) {
        val repository = FakeCatalogRepository()
        val branchId = UUID.fromString("22000000-0000-0000-0000-000000000002")
        val organizationId = "10000000-0000-0000-0000-000000000002"
        val viewModel = CatalogViewModel(
            repository,
            syncContextProvider = FakeSyncContextProvider(SyncContext(organizationId, branchId.toString(), "device-2"))
        )
        viewModel.updateName("Haircut"); viewModel.updatePrice("2500"); viewModel.updateDuration("45"); viewModel.create(CatalogItemType.SERVICE)
        Assert.assertEquals(1, repository.saved.size); Assert.assertEquals(2500L, repository.saved.single().basePrice.amountMinor)
        Assert.assertEquals(CatalogItemType.SERVICE, repository.saved.single().type)
        Assert.assertEquals(organizationId, repository.saved.single().organizationId)
        Assert.assertEquals(branchId, repository.saved.single().branchId)
    }
}

private class FakeCatalogRepository : CatalogRepository {
    val saved = mutableListOf<CatalogItem>(); private val services = MutableStateFlow<List<CatalogItem>>(emptyList()); private val products = MutableStateFlow<List<CatalogItem>>(emptyList())
    override fun observeServices(): Flow<List<CatalogItem>> = services
    override fun observeProducts(): Flow<List<CatalogItem>> = products
    override fun observeItem(id: UUID): Flow<CatalogItem?> = MutableStateFlow(saved.firstOrNull { it.id == id })
    override fun search(query: String): Flow<List<CatalogItem>> = MutableStateFlow(saved)
    override suspend fun createItem(item: CatalogItem) { saved += item; if (item.type == CatalogItemType.SERVICE) services.value = saved.filter { it.type == CatalogItemType.SERVICE } else products.value = saved.filter { it.type == CatalogItemType.PRODUCT } }
    override suspend fun updateItem(item: CatalogItem) = Unit
    override suspend fun archiveItem(id: UUID) = Unit
    override suspend fun createCategory(category: CatalogCategory) = Unit
    override suspend fun updateCategory(category: CatalogCategory) = Unit
    override suspend fun archiveCategory(id: UUID) = Unit
    override suspend fun recordStockMovement(movement: StockMovement, allowNegativeStock: Boolean) = Unit
    override fun observeLowStock(): Flow<List<CatalogItem>> = MutableStateFlow(emptyList())
    override fun observeStockMovements(itemId: UUID): Flow<List<StockMovement>> = MutableStateFlow(emptyList())
}

private class FakeSyncContextProvider(private val context: SyncContext?) : SyncContextProvider {
    override fun forBranch(branchId: String): SyncContext = context ?: error("TENANT_SELECTION_REQUIRED")
    override fun selectedContextOrNull(branchId: String): SyncContext? = context
    override fun currentContextOrNull(): SyncContext? = context
}
