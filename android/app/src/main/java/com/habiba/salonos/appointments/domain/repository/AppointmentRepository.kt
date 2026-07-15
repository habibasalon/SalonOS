package com.habiba.salonos.appointments.domain.repository

import com.habiba.salonos.appointments.domain.Appointment
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface AppointmentRepository {
    fun observeToday(): Flow<List<Appointment>>
    fun observeUpcoming(): Flow<List<Appointment>>
    fun observeByCustomer(customerId: UUID): Flow<List<Appointment>>
    fun observeByEmployee(employeeId: UUID): Flow<List<Appointment>>
    fun observeByDate(date: java.time.LocalDate): Flow<List<Appointment>>
    fun search(query: String): Flow<List<Appointment>>
    fun pendingSync(): Flow<List<Appointment>>

    suspend fun insert(appointment: Appointment)
    suspend fun update(appointment: Appointment)
    suspend fun softDelete(id: UUID)
    suspend fun count(): Int
}
