package com.habiba.salonos.invoices.data.local.repository

import com.habiba.salonos.invoices.data.local.dao.InvoiceDao
import com.habiba.salonos.invoices.data.local.mapper.toDomainModel
import com.habiba.salonos.invoices.data.local.mapper.toEntity
import com.habiba.salonos.invoices.domain.model.InvoiceAggregate
import com.habiba.salonos.invoices.domain.repository.InvoiceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.UUID

class OfflineFirstInvoiceRepository(
    private val invoiceDao: InvoiceDao
) : InvoiceRepository {

    override fun observeInvoice(id: UUID): Flow<InvoiceAggregate?> {
        return combine(
            invoiceDao.observeInvoice(id),
            invoiceDao.observeInvoiceItems(id),
            invoiceDao.observeInvoiceDiscounts(id),
            invoiceDao.observeInvoiceTaxes(id),
            invoiceDao.observeInvoiceHistory(id)
        ) { invoiceEntity, items, discounts, taxes, history ->
            if (invoiceEntity == null) return@combine null

            InvoiceAggregate(
                invoice = invoiceEntity.toDomainModel(),
                items = items.map { it.toDomainModel() },
                discounts = discounts.map { it.toDomainModel() },
                taxes = taxes.map { it.toDomainModel() },
                history = history.map { it.toDomainModel() }
            )
        }
    }

    override fun observeInvoicesForCustomer(customerId: UUID): Flow<List<InvoiceAggregate>> {
        // Simple implementation that just observes invoices. 
        // A complete aggregate list might require a more complex Room query with relations.
        return invoiceDao.observeInvoicesForCustomer(customerId).map { entities ->
            entities.map { entity ->
                // To keep it reactive but avoid n+1, Room @Relation is better, 
                // but we fetch individually here for simplicity of the placeholder.
                InvoiceAggregate(
                    invoice = entity.toDomainModel(),
                    items = emptyList(), // Ideally fetched together
                    discounts = emptyList(),
                    taxes = emptyList(),
                    history = emptyList()
                )
            }
        }
    }

    override fun observeInvoicesForToday(): Flow<List<InvoiceAggregate>> {
        val today = LocalDateTime.now()
        val startOfDay = today.withHour(0).withMinute(0).withSecond(0).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        val endOfDay = today.withHour(23).withMinute(59).withSecond(59).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        
        return invoiceDao.observeInvoicesBetweenDates(startOfDay, endOfDay).map { entities ->
            entities.map { entity ->
                InvoiceAggregate(
                    invoice = entity.toDomainModel(),
                    items = emptyList(),
                    discounts = emptyList(),
                    taxes = emptyList(),
                    history = emptyList()
                )
            }
        }
    }

    override suspend fun getInvoice(id: UUID): InvoiceAggregate? {
        return withContext(Dispatchers.IO) {
            val entity = invoiceDao.getInvoice(id) ?: return@withContext null
            val items = invoiceDao.getInvoiceItems(id)
            val discounts = invoiceDao.getInvoiceDiscounts(id)
            val taxes = invoiceDao.getInvoiceTaxes(id)
            val history = invoiceDao.getInvoiceHistory(id)

            InvoiceAggregate(
                invoice = entity.toDomainModel(),
                items = items.map { it.toDomainModel() },
                discounts = discounts.map { it.toDomainModel() },
                taxes = taxes.map { it.toDomainModel() },
                history = history.map { it.toDomainModel() }
            )
        }
    }

    override suspend fun saveInvoice(aggregate: InvoiceAggregate) {
        val invoiceEntity = aggregate.invoice.toEntity()
        val itemEntities = aggregate.items.map { it.toEntity() }
        val discountEntities = aggregate.discounts.map { it.toEntity() }
        val taxEntities = aggregate.taxes.map { it.toEntity() }
        val historyEntities = aggregate.history.map { it.toEntity() }

        withContext(Dispatchers.IO) {
            invoiceDao.insertAggregate(invoiceEntity, itemEntities, discountEntities, taxEntities, historyEntities)
        }
    }

    override suspend fun softDeleteInvoice(id: UUID) {
        val deletedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        withContext(Dispatchers.IO) {
            invoiceDao.softDeleteInvoice(id, deletedAt)
        }
    }

    override suspend fun getPendingInvoicesCountForCustomer(customerId: UUID): Int {
        return withContext(Dispatchers.IO) {
            invoiceDao.getPendingInvoicesCountForCustomer(customerId)
        }
    }
}
