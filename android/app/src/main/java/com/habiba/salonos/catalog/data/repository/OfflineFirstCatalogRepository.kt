package com.habiba.salonos.catalog.data.repository

import androidx.room.withTransaction
import com.habiba.salonos.catalog.data.local.dao.CatalogDao
import com.habiba.salonos.catalog.data.mapper.toDomain
import com.habiba.salonos.catalog.data.mapper.toEntity
import com.habiba.salonos.catalog.domain.model.CatalogCategory
import com.habiba.salonos.catalog.domain.model.CatalogItem
import com.habiba.salonos.catalog.domain.model.StockMovement
import com.habiba.salonos.catalog.domain.repository.CatalogRepository
import com.habiba.salonos.catalog.domain.validation.CatalogValidator
import com.habiba.salonos.catalog.sync.CatalogSyncPayloads
import com.habiba.salonos.shared.database.SalonDatabase
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.domain.SyncPriority
import com.habiba.salonos.sync.repository.SyncContextProvider
import com.habiba.salonos.sync.repository.SyncRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.util.UUID

class OfflineFirstCatalogRepository(
    private val database: SalonDatabase,
    private val catalogDao: CatalogDao,
    private val syncRepository: SyncRepository,
    private val syncContextProvider: SyncContextProvider,
    private val validator: CatalogValidator = CatalogValidator()
) : CatalogRepository {
    override fun observeServices(): Flow<List<CatalogItem>> = catalogDao.observeActiveServices().map { rows -> rows.map { it.toDomain() } }

    override fun observeProducts(): Flow<List<CatalogItem>> = catalogDao.observeActiveProducts().map { rows -> rows.map { it.toDomain() } }

    override fun observeItem(id: UUID): Flow<CatalogItem?> = catalogDao.observeById(id).map { it?.toDomain() }

    override fun search(query: String): Flow<List<CatalogItem>> = catalogDao.searchCatalog(query).map { rows -> rows.map { it.toDomain() } }

    override suspend fun createItem(item: CatalogItem) = withContext(Dispatchers.IO) {
        database.withTransaction {
            validateItemUniqueness(item)
            val entity = item.toEntity()
            catalogDao.insertItem(entity)
            enqueue(
                entityType = SyncEntityType.CATALOG_ITEM,
                entityId = entity.id.toString(),
                operation = SyncOperation.CREATE,
                branchId = entity.branchId.toString(),
                organizationId = entity.organizationId,
                version = entity.version,
                payload = CatalogSyncPayloads.item(entity, SyncOperation.CREATE)
            )
        }
        Unit
    }

    override suspend fun updateItem(item: CatalogItem) = withContext(Dispatchers.IO) {
        database.withTransaction {
            validateItemUniqueness(item)
            val entity = item.toEntity()
            catalogDao.updateItem(entity)
            enqueue(
                entityType = SyncEntityType.CATALOG_ITEM,
                entityId = entity.id.toString(),
                operation = SyncOperation.UPDATE,
                branchId = entity.branchId.toString(),
                organizationId = entity.organizationId,
                version = entity.version,
                payload = CatalogSyncPayloads.item(entity, SyncOperation.UPDATE)
            )
        }
        Unit
    }

    override suspend fun archiveItem(id: UUID) = withContext(Dispatchers.IO) {
        val now = LocalDateTime.now()
        database.withTransaction {
            val existing = requireNotNull(catalogDao.getItemById(id)) { "Catalog item $id does not exist" }
            catalogDao.softDeleteItem(id, now)
            val archived = requireNotNull(catalogDao.getItemById(id))
            enqueue(
                entityType = SyncEntityType.CATALOG_ITEM,
                entityId = id.toString(),
                operation = SyncOperation.UPDATE,
                branchId = existing.branchId.toString(),
                organizationId = existing.organizationId,
                version = archived.version,
                payload = CatalogSyncPayloads.item(archived, SyncOperation.UPDATE)
            )
        }
        Unit
    }

    override suspend fun createCategory(category: CatalogCategory) = withContext(Dispatchers.IO) {
        database.withTransaction {
            val entity = category.toEntity()
            catalogDao.insertCategory(entity)
            enqueue(
                entityType = SyncEntityType.CATALOG_CATEGORY,
                entityId = entity.id.toString(),
                operation = SyncOperation.CREATE,
                branchId = entity.branchId.toString(),
                organizationId = entity.organizationId,
                version = entity.version,
                payload = CatalogSyncPayloads.category(entity, SyncOperation.CREATE)
            )
        }
        Unit
    }

    override suspend fun updateCategory(category: CatalogCategory) = withContext(Dispatchers.IO) {
        database.withTransaction {
            val entity = category.toEntity()
            catalogDao.updateCategory(entity)
            enqueue(
                entityType = SyncEntityType.CATALOG_CATEGORY,
                entityId = entity.id.toString(),
                operation = SyncOperation.UPDATE,
                branchId = entity.branchId.toString(),
                organizationId = entity.organizationId,
                version = entity.version,
                payload = CatalogSyncPayloads.category(entity, SyncOperation.UPDATE)
            )
        }
        Unit
    }

    override suspend fun archiveCategory(id: UUID) = withContext(Dispatchers.IO) {
        val now = LocalDateTime.now()
        database.withTransaction {
            val existing = requireNotNull(catalogDao.getCategoryById(id)) { "Catalog category $id does not exist" }
            catalogDao.softDeleteCategory(id, now)
            val archived = requireNotNull(catalogDao.getCategoryById(id))
            enqueue(
                entityType = SyncEntityType.CATALOG_CATEGORY,
                entityId = id.toString(),
                operation = SyncOperation.UPDATE,
                branchId = existing.branchId.toString(),
                organizationId = existing.organizationId,
                version = archived.version,
                payload = CatalogSyncPayloads.category(archived, SyncOperation.UPDATE)
            )
        }
        Unit
    }

    override suspend fun recordStockMovement(movement: StockMovement, allowNegativeStock: Boolean) = withContext(Dispatchers.IO) {
        database.withTransaction {
            val item = requireNotNull(catalogDao.getItemById(movement.catalogItemId)) {
                "Catalog item ${movement.catalogItemId} does not exist"
            }
            val signedQuantity = validator.signedQuantity(movement)
            validator.validateStockMovement(movement, item.stockQuantity, allowNegativeStock).throwIfInvalid()
            val entity = movement.toEntity()
            catalogDao.insertStockMovement(entity)
            catalogDao.adjustCachedStock(item.id, signedQuantity, movement.createdAt)
            enqueue(
                entityType = SyncEntityType.STOCK_MOVEMENT,
                entityId = entity.id.toString(),
                operation = SyncOperation.CREATE,
                branchId = entity.branchId.toString(),
                organizationId = entity.organizationId,
                version = entity.version,
                payload = CatalogSyncPayloads.stockMovement(entity)
            )
        }
        Unit
    }

    override fun observeLowStock(): Flow<List<CatalogItem>> = catalogDao.observeLowStock().map { rows -> rows.map { it.toDomain() } }

    override fun observeStockMovements(itemId: UUID): Flow<List<StockMovement>> {
        return catalogDao.observeStockMovements(itemId).map { rows -> rows.map { it.toDomain() } }
    }

    private fun validateItemUniqueness(item: CatalogItem) {
        validator.validateItem(
            item = item,
            skuExists = item.sku?.let { catalogDao.countSku(item.branchId, it, item.id) > 0 } ?: false,
            barcodeExists = item.barcode?.let { catalogDao.countBarcode(item.branchId, it, item.id) > 0 } ?: false
        ).throwIfInvalid()
    }

    private suspend fun enqueue(
        entityType: SyncEntityType,
        entityId: String,
        operation: SyncOperation,
        branchId: String,
        organizationId: String,
        version: Long,
        payload: String
    ) {
        val context = syncContextProvider.forBranch(branchId).copy(organizationId = organizationId)
        syncRepository.enqueueMutation(
            entityType = entityType,
            entityId = entityId,
            operation = operation,
            priority = SyncPriority.NORMAL,
            payloadJson = payload,
            context = context,
            entityVersion = version
        )
    }
}
