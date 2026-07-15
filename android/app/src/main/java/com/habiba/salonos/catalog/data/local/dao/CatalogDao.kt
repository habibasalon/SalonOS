package com.habiba.salonos.catalog.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.habiba.salonos.catalog.data.local.entity.CatalogCategoryEntity
import com.habiba.salonos.catalog.data.local.entity.CatalogItemEntity
import com.habiba.salonos.catalog.data.local.entity.StockMovementEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime
import java.util.UUID

@Dao
interface CatalogDao {
    @Query("SELECT * FROM catalog_items WHERE type = 'SERVICE' AND status = 'ACTIVE' AND deletedAt IS NULL ORDER BY name ASC")
    fun observeActiveServices(): Flow<List<CatalogItemEntity>>

    @Query("SELECT * FROM catalog_items WHERE type = 'PRODUCT' AND status = 'ACTIVE' AND deletedAt IS NULL ORDER BY name ASC")
    fun observeActiveProducts(): Flow<List<CatalogItemEntity>>

    @Query("SELECT * FROM catalog_items WHERE id = :id AND deletedAt IS NULL")
    fun observeById(id: UUID): Flow<CatalogItemEntity?>

    @Query("SELECT * FROM catalog_items WHERE categoryId = :categoryId AND deletedAt IS NULL ORDER BY name ASC")
    fun observeByCategory(categoryId: UUID): Flow<List<CatalogItemEntity>>

    @Query(
        """
        SELECT * FROM catalog_items
        WHERE deletedAt IS NULL
        AND (
            name LIKE '%' || :query || '%'
            OR sku LIKE '%' || :query || '%'
            OR barcode LIKE '%' || :query || '%'
            OR brand LIKE '%' || :query || '%'
            OR supplierName LIKE '%' || :query || '%'
        )
        ORDER BY name ASC
        """
    )
    fun searchCatalog(query: String): Flow<List<CatalogItemEntity>>

    @Query(
        """
        SELECT * FROM catalog_items
        WHERE type = 'PRODUCT'
        AND trackInventory = 1
        AND deletedAt IS NULL
        AND lowStockThreshold IS NOT NULL
        AND stockQuantity <= lowStockThreshold
        ORDER BY stockQuantity ASC, name ASC
        """
    )
    fun observeLowStock(): Flow<List<CatalogItemEntity>>

    @Query("SELECT * FROM stock_movements WHERE catalogItemId = :itemId ORDER BY createdAt DESC")
    fun observeStockMovements(itemId: UUID): Flow<List<StockMovementEntity>>

    @Query("SELECT * FROM catalog_items WHERE id = :id")
    fun getItemById(id: UUID): CatalogItemEntity?

    @Query("SELECT * FROM catalog_categories WHERE id = :id")
    fun getCategoryById(id: UUID): CatalogCategoryEntity?

    @Query("SELECT COUNT(*) FROM catalog_items WHERE branchId = :branchId AND sku = :sku AND id != :excludingId AND deletedAt IS NULL")
    fun countSku(branchId: UUID, sku: String, excludingId: UUID): Int

    @Query("SELECT COUNT(*) FROM catalog_items WHERE branchId = :branchId AND barcode = :barcode AND id != :excludingId AND deletedAt IS NULL")
    fun countBarcode(branchId: UUID, barcode: String, excludingId: UUID): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertItem(item: CatalogItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertItemFromRemote(item: CatalogItemEntity)

    @Update
    fun updateItem(item: CatalogItemEntity)

    @Query("UPDATE catalog_items SET status = 'ARCHIVED', deletedAt = :deletedAt, syncState = 'PENDING', updatedAt = :deletedAt, version = version + 1 WHERE id = :id")
    fun softDeleteItem(id: UUID, deletedAt: LocalDateTime)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertCategory(category: CatalogCategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertCategoryFromRemote(category: CatalogCategoryEntity)

    @Update
    fun updateCategory(category: CatalogCategoryEntity)

    @Query("UPDATE catalog_categories SET status = 'ARCHIVED', deletedAt = :deletedAt, syncState = 'PENDING', updatedAt = :deletedAt, version = version + 1 WHERE id = :id")
    fun softDeleteCategory(id: UUID, deletedAt: LocalDateTime)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertStockMovement(movement: StockMovementEntity)

    @Query("UPDATE catalog_items SET stockQuantity = stockQuantity + :delta, syncState = 'PENDING', updatedAt = :updatedAt, version = version + 1 WHERE id = :id")
    fun adjustCachedStock(id: UUID, delta: Int, updatedAt: LocalDateTime)

    @Query("SELECT COUNT(*) FROM catalog_items WHERE deletedAt IS NULL")
    fun countItems(): Int
}
