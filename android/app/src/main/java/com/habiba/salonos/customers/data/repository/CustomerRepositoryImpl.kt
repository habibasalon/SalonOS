package com.habiba.salonos.customers.data.repository

import com.habiba.salonos.customers.data.local.CustomerDao
import com.habiba.salonos.customers.domain.Customer
import com.habiba.salonos.customers.domain.repository.CustomerRepository
import com.habiba.salonos.customers.mapper.toDomain
import com.habiba.salonos.customers.mapper.toEntity
import com.habiba.salonos.shared.database.SalonDatabase
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.domain.SyncPriority
import com.habiba.salonos.sync.domain.SyncSchema
import com.habiba.salonos.sync.repository.SyncContextProvider
import com.habiba.salonos.sync.repository.SyncRepository
import com.habiba.salonos.sync.serializer.SyncPayloadSerializer
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.util.UUID

class CustomerRepositoryImpl(
    private val database: SalonDatabase,
    private val customerDao: CustomerDao,
    private val syncRepository: SyncRepository,
    private val syncContextProvider: SyncContextProvider,
    private val payloadSerializer: SyncPayloadSerializer = SyncPayloadSerializer()
) : CustomerRepository {

    override fun observeAll(): Flow<List<Customer>> {
        return customerDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeById(id: UUID): Flow<Customer?> {
        return customerDao.observeById(id).map { it?.toDomain() }
    }

    override fun search(query: String): Flow<List<Customer>> {
        return customerDao.search(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun pendingSync(): Flow<List<Customer>> {
        return customerDao.pendingSync().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insert(customer: Customer) = withContext(Dispatchers.IO) {
        database.withTransaction {
            val entity = customer.toEntity()
            customerDao.insert(entity)
            val context = syncContextProvider.selectedContextOrNull(entity.branchId.toString()) ?: return@withTransaction
            syncRepository.enqueueMutation(
                entityType = SyncEntityType.CUSTOMER,
                entityId = entity.id.toString(),
                operation = SyncOperation.CREATE,
                priority = SyncPriority.HIGH,
                payloadJson = payloadSerializer.serializeCustomer(
                    customer = entity,
                    operation = SyncOperation.CREATE,
                    organizationId = context.organizationId,
                    entityVersion = SyncSchema.DEFAULT_ENTITY_VERSION
                ),
                context = context,
                entityVersion = SyncSchema.DEFAULT_ENTITY_VERSION
            )
        }
        Unit
    }

    override suspend fun update(customer: Customer) = withContext(Dispatchers.IO) {
        database.withTransaction {
            val entity = customer.toEntity()
            customerDao.update(entity)
            val context = syncContextProvider.selectedContextOrNull(entity.branchId.toString()) ?: return@withTransaction
            syncRepository.enqueueMutation(
                entityType = SyncEntityType.CUSTOMER,
                entityId = entity.id.toString(),
                operation = SyncOperation.UPDATE,
                priority = SyncPriority.HIGH,
                payloadJson = payloadSerializer.serializeCustomer(
                    customer = entity,
                    operation = SyncOperation.UPDATE,
                    organizationId = context.organizationId,
                    entityVersion = SyncSchema.DEFAULT_ENTITY_VERSION
                ),
                context = context,
                entityVersion = SyncSchema.DEFAULT_ENTITY_VERSION
            )
        }
        Unit
    }

    override suspend fun softDelete(id: UUID) = withContext(Dispatchers.IO) {
        val deletedAtTime = LocalDateTime.now()
        database.withTransaction {
            val existing = requireNotNull(customerDao.getById(id)) {
                "Cannot soft-delete customer $id because it does not exist locally"
            }
            customerDao.softDelete(id, deletedAtTime)
            val context = syncContextProvider.selectedContextOrNull(existing.branchId.toString()) ?: return@withTransaction
            syncRepository.enqueueMutation(
                entityType = SyncEntityType.CUSTOMER,
                entityId = id.toString(),
                operation = SyncOperation.DELETE,
                priority = SyncPriority.HIGH,
                payloadJson = payloadSerializer.tombstonePayload(
                    entityId = id.toString(),
                    entityType = SyncEntityType.CUSTOMER,
                    branchId = existing.branchId.toString(),
                    organizationId = context.organizationId,
                    deletedAt = deletedAtTime,
                    entityVersion = SyncSchema.DEFAULT_ENTITY_VERSION
                ),
                context = context,
                entityVersion = SyncSchema.DEFAULT_ENTITY_VERSION
            )
        }
        Unit
    }

    override suspend fun count(): Int = withContext(Dispatchers.IO) {
        return@withContext customerDao.count()
    }
}
