package com.habiba.salonos.invoices.data.local.repository

import androidx.room.withTransaction
import com.habiba.salonos.invoices.data.local.dao.InvoiceDao
import com.habiba.salonos.invoices.data.local.mapper.toDomainModel
import com.habiba.salonos.invoices.data.local.mapper.toEntity
import com.habiba.salonos.invoices.domain.model.InvoiceAggregate
import com.habiba.salonos.invoices.domain.repository.InvoiceRepository
import com.habiba.salonos.invoices.sync.InvoiceSyncPayloads
import com.habiba.salonos.shared.database.SalonDatabase
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.domain.SyncPriority
import com.habiba.salonos.sync.repository.SyncContextProvider
import com.habiba.salonos.sync.repository.SyncRepository
import com.habiba.salonos.sync.serializer.SyncPayloadSerializer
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
    private val database: SalonDatabase,
    private val invoiceDao: InvoiceDao,
    private val syncRepository: SyncRepository,
    private val syncContextProvider: SyncContextProvider,
    private val payloadSerializer: SyncPayloadSerializer = SyncPayloadSerializer()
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
            database.withTransaction {
                invoiceDao.insertAggregate(invoiceEntity, itemEntities, discountEntities, taxEntities, historyEntities)
                enqueueInvoice(aggregate, SyncOperation.CREATE)
            }
        }
    }

    override suspend fun softDeleteInvoice(id: UUID) {
        val deletedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        withContext(Dispatchers.IO) {
            database.withTransaction {
                val existing = invoiceDao.getInvoice(id)
                invoiceDao.softDeleteInvoice(id, deletedAt)
                if (existing != null) {
                    val deletedAtTime = LocalDateTime.parse(deletedAt, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    val entityVersion = deletedAtTime.toVersion()
                    val context = syncContextProvider.selectedContextOrNull(existing.branchId.toString()) ?: return@withTransaction
                    syncRepository.enqueueMutation(
                        entityType = SyncEntityType.INVOICE,
                        entityId = id.toString(),
                        operation = SyncOperation.DELETE,
                        priority = SyncPriority.HIGH,
                        payloadJson = payloadSerializer.tombstonePayload(
                            entityId = id.toString(),
                            entityType = SyncEntityType.INVOICE,
                            branchId = existing.branchId.toString(),
                            organizationId = context.organizationId,
                            deletedAt = deletedAtTime,
                            entityVersion = entityVersion
                        ),
                        context = context,
                        entityVersion = entityVersion
                    )
                }
            }
        }
    }

    override suspend fun getPendingInvoicesCountForCustomer(customerId: UUID): Int {
        return withContext(Dispatchers.IO) {
            invoiceDao.getPendingInvoicesCountForCustomer(customerId)
        }
    }

    private suspend fun enqueueInvoice(aggregate: InvoiceAggregate, operation: SyncOperation) {
        val invoice = aggregate.invoice
        val entityVersion = invoice.updatedAt.toVersion()
        val context = syncContextProvider.selectedContextOrNull(invoice.branchId.toString()) ?: return
        syncRepository.enqueueMutation(
            entityType = SyncEntityType.INVOICE,
            entityId = invoice.id.toString(),
            operation = operation,
            priority = SyncPriority.HIGH,
            payloadJson = InvoiceSyncPayloads.aggregatePayload(
                aggregate = aggregate,
                operation = operation,
                organizationId = context.organizationId,
                entityVersion = entityVersion
            ),
            context = context,
            dependencyKey = "invoice:${invoice.id}",
            entityVersion = entityVersion
        )
    }

    private fun LocalDateTime.toVersion(): Long = toInstant(ZoneOffset.UTC).toEpochMilli().coerceAtLeast(1L)
}
