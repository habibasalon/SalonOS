package com.habiba.salonos.invoices.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.habiba.salonos.invoices.data.local.entity.InvoiceDiscountEntity
import com.habiba.salonos.invoices.data.local.entity.InvoiceEntity
import com.habiba.salonos.invoices.data.local.entity.InvoiceHistoryEntity
import com.habiba.salonos.invoices.data.local.entity.InvoiceItemEntity
import com.habiba.salonos.invoices.data.local.entity.InvoiceTaxEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface InvoiceDao {

    @Transaction
    fun insertAggregate(
        invoice: InvoiceEntity,
        items: List<InvoiceItemEntity>,
        discounts: List<InvoiceDiscountEntity>,
        taxes: List<InvoiceTaxEntity>,
        history: List<InvoiceHistoryEntity>,
    ) {
        insertInvoice(invoice)
        insertItems(items)
        insertDiscounts(discounts)
        insertTaxes(taxes)
        insertHistory(history)
    }

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertInvoice(invoice: InvoiceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertInvoiceFromRemote(invoice: InvoiceEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertItems(items: List<InvoiceItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertDiscountsFromRemote(discounts: List<InvoiceDiscountEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertTaxesFromRemote(taxes: List<InvoiceTaxEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertHistoryFromRemote(history: List<InvoiceHistoryEntity>)

    @Query("DELETE FROM invoice_items WHERE invoiceId = :invoiceId")
    fun deleteItemsByInvoice(invoiceId: UUID)

    @Query("DELETE FROM invoice_discounts WHERE invoiceId = :invoiceId")
    fun deleteDiscountsByInvoice(invoiceId: UUID)

    @Query("DELETE FROM invoice_taxes WHERE invoiceId = :invoiceId")
    fun deleteTaxesByInvoice(invoiceId: UUID)

    @Query("DELETE FROM invoice_history WHERE invoiceId = :invoiceId")
    fun deleteHistoryByInvoice(invoiceId: UUID)

    @Transaction
    fun upsertRemoteAggregate(
        invoice: InvoiceEntity,
        items: List<InvoiceItemEntity>,
        discounts: List<InvoiceDiscountEntity>,
        taxes: List<InvoiceTaxEntity>,
        history: List<InvoiceHistoryEntity>
    ) {
        upsertInvoiceFromRemote(invoice)
        deleteItemsByInvoice(invoice.id)
        insertItems(items)
        deleteDiscountsByInvoice(invoice.id)
        upsertDiscountsFromRemote(discounts)
        deleteTaxesByInvoice(invoice.id)
        upsertTaxesFromRemote(taxes)
        deleteHistoryByInvoice(invoice.id)
        upsertHistoryFromRemote(history)
    }

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertDiscounts(discounts: List<InvoiceDiscountEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertTaxes(taxes: List<InvoiceTaxEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertHistory(history: List<InvoiceHistoryEntity>)

    @Update
    fun updateInvoice(invoice: InvoiceEntity)

    @Query("UPDATE invoices SET paidAmountAmount = :paidAmount, remainingAmountAmount = :remainingAmount, status = :status, updatedAt = :updatedAt, syncState = 'PENDING' WHERE id = :id")
    fun updateFinancialState(id: UUID, paidAmount: String, remainingAmount: String, status: com.habiba.salonos.invoices.domain.model.InvoiceStatus, updatedAt: java.time.LocalDateTime): Int

    @Query("SELECT * FROM invoices WHERE id = :id")
    fun observeInvoice(id: UUID): Flow<InvoiceEntity?>

    @Query("SELECT * FROM invoice_items WHERE invoiceId = :invoiceId")
    fun observeInvoiceItems(invoiceId: UUID): Flow<List<InvoiceItemEntity>>

    @Query("SELECT * FROM invoice_discounts WHERE invoiceId = :invoiceId")
    fun observeInvoiceDiscounts(invoiceId: UUID): Flow<List<InvoiceDiscountEntity>>

    @Query("SELECT * FROM invoice_taxes WHERE invoiceId = :invoiceId")
    fun observeInvoiceTaxes(invoiceId: UUID): Flow<List<InvoiceTaxEntity>>

    @Query("SELECT * FROM invoice_history WHERE invoiceId = :invoiceId ORDER BY timestamp DESC")
    fun observeInvoiceHistory(invoiceId: UUID): Flow<List<InvoiceHistoryEntity>>

    @Query("SELECT * FROM invoices WHERE id = :id")
    fun getInvoice(id: UUID): InvoiceEntity?

    @Query("SELECT * FROM invoice_items WHERE invoiceId = :invoiceId")
    fun getInvoiceItems(invoiceId: UUID): List<InvoiceItemEntity>

    @Query("SELECT * FROM invoice_discounts WHERE invoiceId = :invoiceId")
    fun getInvoiceDiscounts(invoiceId: UUID): List<InvoiceDiscountEntity>

    @Query("SELECT * FROM invoice_taxes WHERE invoiceId = :invoiceId")
    fun getInvoiceTaxes(invoiceId: UUID): List<InvoiceTaxEntity>

    @Query("SELECT * FROM invoice_history WHERE invoiceId = :invoiceId ORDER BY timestamp DESC")
    fun getInvoiceHistory(invoiceId: UUID): List<InvoiceHistoryEntity>

    @Query("UPDATE invoices SET deletedAt = :deletedAt WHERE id = :id")
    fun softDeleteInvoice(id: UUID, deletedAt: String)

    @Query("SELECT * FROM invoices WHERE customerId = :customerId AND deletedAt IS NULL ORDER BY createdAt DESC")
    fun observeInvoicesForCustomer(customerId: UUID): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices WHERE createdAt >= :startOfDay AND createdAt < :endOfDay AND deletedAt IS NULL ORDER BY createdAt DESC")
    fun observeInvoicesBetweenDates(startOfDay: String, endOfDay: String): Flow<List<InvoiceEntity>>

    @Query("SELECT COUNT(*) FROM invoices WHERE customerId = :customerId AND status IN ('PENDING_PAYMENT', 'PARTIALLY_PAID') AND deletedAt IS NULL")
    fun getPendingInvoicesCountForCustomer(customerId: UUID): Int
}
