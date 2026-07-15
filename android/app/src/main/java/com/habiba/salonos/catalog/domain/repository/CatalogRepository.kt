package com.habiba.salonos.catalog.domain.repository

import com.habiba.salonos.catalog.domain.model.CatalogCategory
import com.habiba.salonos.catalog.domain.model.CatalogItem
import com.habiba.salonos.catalog.domain.model.StockMovement
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface CatalogRepository {
    fun observeServices(): Flow<List<CatalogItem>>
    fun observeProducts(): Flow<List<CatalogItem>>
    fun observeItem(id: UUID): Flow<CatalogItem?>
    fun search(query: String): Flow<List<CatalogItem>>
    suspend fun createItem(item: CatalogItem)
    suspend fun updateItem(item: CatalogItem)
    suspend fun archiveItem(id: UUID)
    suspend fun createCategory(category: CatalogCategory)
    suspend fun updateCategory(category: CatalogCategory)
    suspend fun archiveCategory(id: UUID)
    suspend fun recordStockMovement(movement: StockMovement, allowNegativeStock: Boolean = false)
    fun observeLowStock(): Flow<List<CatalogItem>>
    fun observeStockMovements(itemId: UUID): Flow<List<StockMovement>>
}
