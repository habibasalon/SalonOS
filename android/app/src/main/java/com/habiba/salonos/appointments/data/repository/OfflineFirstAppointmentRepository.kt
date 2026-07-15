package com.habiba.salonos.appointments.data.repository

import com.habiba.salonos.appointments.data.local.AppointmentDao
import com.habiba.salonos.appointments.domain.Appointment
import com.habiba.salonos.appointments.domain.repository.AppointmentRepository
import com.habiba.salonos.appointments.mapper.toDomainModel
import com.habiba.salonos.appointments.mapper.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

class OfflineFirstAppointmentRepository(
    private val appointmentDao: AppointmentDao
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
        appointmentDao.insertWithDetails(
            appointment = appointment.toEntity(),
            services = appointment.services.map { it.toEntity() },
            staff = appointment.staff.map { it.toEntity() },
            timeline = appointment.timeline.map { it.toEntity() },
            reminders = appointment.reminders.map { it.toEntity() }
        )
    }

    override suspend fun update(appointment: Appointment) {
        appointmentDao.updateWithDetails(
            appointment = appointment.toEntity(),
            services = appointment.services.map { it.toEntity() },
            staff = appointment.staff.map { it.toEntity() },
            timeline = appointment.timeline.map { it.toEntity() },
            reminders = appointment.reminders.map { it.toEntity() }
        )
    }

    override suspend fun softDelete(id: UUID) {
        appointmentDao.softDelete(id, LocalDateTime.now())
    }

    override suspend fun count(): Int {
        return appointmentDao.count()
    }
}
