package com.habiba.salonos.appointments.data.repository

import androidx.room.withTransaction
import com.habiba.salonos.appointments.data.local.AppointmentDao
import com.habiba.salonos.appointments.domain.Appointment
import com.habiba.salonos.appointments.domain.repository.AppointmentRepository
import com.habiba.salonos.appointments.mapper.toDomainModel
import com.habiba.salonos.appointments.mapper.toEntity
import com.habiba.salonos.appointments.sync.AppointmentSyncPayloads
import com.habiba.salonos.shared.database.SalonDatabase
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.domain.SyncPriority
import com.habiba.salonos.sync.repository.SyncContextProvider
import com.habiba.salonos.sync.repository.SyncRepository
import com.habiba.salonos.sync.serializer.SyncPayloadSerializer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.UUID

class OfflineFirstAppointmentRepository(
    private val database: SalonDatabase,
    private val appointmentDao: AppointmentDao,
    private val syncRepository: SyncRepository,
    private val syncContextProvider: SyncContextProvider,
    private val payloadSerializer: SyncPayloadSerializer = SyncPayloadSerializer()
) : AppointmentRepository {

    override fun observeToday(): Flow<List<Appointment>> {
        return appointmentDao.observeByDate(LocalDate.now()).map { list ->
            list.map { it.toDomainModel() }
        }
    }

    override fun observeUpcoming(): Flow<List<Appointment>> {
        return appointmentDao.observeUpcoming(LocalDate.now()).map { list ->
            list.map { it.toDomainModel() }
        }
    }

    override fun observeByCustomer(customerId: UUID): Flow<List<Appointment>> {
        return appointmentDao.observeByCustomer(customerId).map { list ->
            list.map { it.toDomainModel() }
        }
    }

    override fun observeByEmployee(employeeId: UUID): Flow<List<Appointment>> {
        return appointmentDao.observeByEmployee(employeeId).map { list ->
            list.map { it.toDomainModel() }
        }
    }

    override fun observeByDate(date: LocalDate): Flow<List<Appointment>> {
        return appointmentDao.observeByDate(date).map { list ->
            list.map { it.toDomainModel() }
        }
    }

    override fun search(query: String): Flow<List<Appointment>> {
        return appointmentDao.search(query).map { list ->
            list.map { it.toDomainModel() }
        }
    }

    override fun pendingSync(): Flow<List<Appointment>> {
        return appointmentDao.pendingSync().map { list ->
            list.map { it.toDomainModel() }
        }
    }

    override suspend fun insert(appointment: Appointment) {
        database.withTransaction {
            appointmentDao.insertWithDetails(
                appointment = appointment.toEntity(),
                services = appointment.services.map { it.toEntity() },
                staff = appointment.staff.map { it.toEntity() },
                timeline = appointment.timeline.map { it.toEntity() },
                reminders = appointment.reminders.map { it.toEntity() }
            )
            enqueueAppointment(appointment, SyncOperation.CREATE)
        }
    }

    override suspend fun update(appointment: Appointment) {
        database.withTransaction {
            appointmentDao.updateWithDetails(
                appointment = appointment.toEntity(),
                services = appointment.services.map { it.toEntity() },
                staff = appointment.staff.map { it.toEntity() },
                timeline = appointment.timeline.map { it.toEntity() },
                reminders = appointment.reminders.map { it.toEntity() }
            )
            enqueueAppointment(appointment, SyncOperation.UPDATE)
        }
    }

    override suspend fun softDelete(id: UUID) {
        database.withTransaction {
            val existing = appointmentDao.getById(id)?.toDomainModel()
            val deletedAt = LocalDateTime.now()
            appointmentDao.softDelete(id, deletedAt)
            if (existing != null) {
                val entityVersion = deletedAt.toVersion()
                val context = syncContextProvider.selectedContextOrNull(existing.branchId.toString()) ?: return@withTransaction
                syncRepository.enqueueMutation(
                    entityType = SyncEntityType.APPOINTMENT,
                    entityId = id.toString(),
                    operation = SyncOperation.DELETE,
                    priority = SyncPriority.HIGH,
                    payloadJson = payloadSerializer.tombstonePayload(
                        entityId = id.toString(),
                        entityType = SyncEntityType.APPOINTMENT,
                        branchId = existing.branchId.toString(),
                        organizationId = context.organizationId,
                        deletedAt = deletedAt,
                        entityVersion = entityVersion
                    ),
                    context = context,
                    entityVersion = entityVersion
                )
            }
        }
    }

    override suspend fun count(): Int {
        return appointmentDao.count()
    }

    private suspend fun enqueueAppointment(appointment: Appointment, operation: SyncOperation) {
        val entityVersion = appointment.updatedAt.toVersion()
        val context = syncContextProvider.selectedContextOrNull(appointment.branchId.toString()) ?: return
        syncRepository.enqueueMutation(
            entityType = SyncEntityType.APPOINTMENT,
            entityId = appointment.id.toString(),
            operation = operation,
            priority = SyncPriority.NORMAL,
            payloadJson = AppointmentSyncPayloads.aggregatePayload(
                appointment = appointment,
                operation = operation,
                organizationId = context.organizationId,
                entityVersion = entityVersion
            ),
            context = context,
            entityVersion = entityVersion
        )
    }

    private fun LocalDateTime.toVersion(): Long = toInstant(ZoneOffset.UTC).toEpochMilli().coerceAtLeast(1L)
}
