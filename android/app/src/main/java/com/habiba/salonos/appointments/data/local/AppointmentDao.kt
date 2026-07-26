package com.habiba.salonos.appointments.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Dao
interface AppointmentDao {
    @Transaction
    @Query("SELECT * FROM appointments WHERE status != 'Deleted' ORDER BY date ASC, startTime ASC")
    fun observeAll(): Flow<List<AppointmentWithDetails>>

    @Transaction
    @Query("SELECT * FROM appointments WHERE id = :id AND status != 'Deleted'")
    fun observeById(id: UUID): Flow<AppointmentWithDetails?>

    @Transaction
    @Query("SELECT * FROM appointments WHERE id = :id")
    fun getById(id: UUID): AppointmentWithDetails?

    @Transaction
    @Query("SELECT * FROM appointments WHERE date = :date AND status != 'Deleted' ORDER BY startTime ASC")
    fun observeByDate(date: LocalDate): Flow<List<AppointmentWithDetails>>
    
    @Transaction
    @Query("SELECT * FROM appointments WHERE date >= :today AND status != 'Deleted' ORDER BY date ASC, startTime ASC")
    fun observeUpcoming(today: LocalDate): Flow<List<AppointmentWithDetails>>

    @Transaction
    @Query("SELECT * FROM appointments WHERE customerId = :customerId AND status != 'Deleted' ORDER BY date DESC, startTime DESC")
    fun observeByCustomer(customerId: UUID): Flow<List<AppointmentWithDetails>>

    @Transaction
    @Query("SELECT * FROM appointments WHERE employeeId = :employeeId AND status != 'Deleted' ORDER BY date DESC, startTime DESC")
    fun observeByEmployee(employeeId: UUID): Flow<List<AppointmentWithDetails>>

    @Transaction
    @Query("""
        SELECT * FROM appointments 
        WHERE status != 'Deleted' 
        AND (
            appointmentNumber LIKE '%' || :query || '%' 
            OR customerNotes LIKE '%' || :query || '%'
            OR internalNotes LIKE '%' || :query || '%'
        )
        ORDER BY date DESC, startTime DESC
    """)
    fun search(query: String): Flow<List<AppointmentWithDetails>>

    @Transaction
    @Query("SELECT * FROM appointments WHERE syncState = 'PENDING'")
    fun pendingSync(): Flow<List<AppointmentWithDetails>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertAppointment(appointment: AppointmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertAppointmentFromRemote(appointment: AppointmentEntity)
    
    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertServices(services: List<AppointmentServiceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertTimelineFromRemote(timeline: List<AppointmentTimelineEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertStaff(staff: List<AppointmentStaffEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertTimeline(timeline: List<AppointmentTimelineEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertReminders(reminders: List<AppointmentReminderEntity>)

    @Transaction
    fun insertWithDetails(
        appointment: AppointmentEntity, 
        services: List<AppointmentServiceEntity>, 
        staff: List<AppointmentStaffEntity>,
        timeline: List<AppointmentTimelineEntity>,
        reminders: List<AppointmentReminderEntity>
    ) {
        insertAppointment(appointment)
        insertServices(services)
        insertStaff(staff)
        insertTimeline(timeline)
        insertReminders(reminders)
    }

    @Update
    fun updateAppointment(appointment: AppointmentEntity)
    
    @Query("DELETE FROM appointment_services WHERE appointmentId = :appointmentId")
    fun deleteServicesByAppointment(appointmentId: UUID)
    
    @Query("DELETE FROM appointment_staff WHERE appointmentId = :appointmentId")
    fun deleteStaffByAppointment(appointmentId: UUID)
    
    @Query("DELETE FROM appointment_timeline WHERE appointmentId = :appointmentId")
    fun deleteTimelineByAppointment(appointmentId: UUID)

    @Transaction
    fun upsertRemoteAggregate(
        appointment: AppointmentEntity,
        services: List<AppointmentServiceEntity>,
        timeline: List<AppointmentTimelineEntity>
    ) {
        upsertAppointmentFromRemote(appointment)
        deleteServicesByAppointment(appointment.id)
        insertServices(services)
        deleteTimelineByAppointment(appointment.id)
        upsertTimelineFromRemote(timeline)
    }
    
    @Query("DELETE FROM appointment_reminders WHERE appointmentId = :appointmentId")
    fun deleteRemindersByAppointment(appointmentId: UUID)

    @Transaction
    fun updateWithDetails(
        appointment: AppointmentEntity, 
        services: List<AppointmentServiceEntity>, 
        staff: List<AppointmentStaffEntity>,
        timeline: List<AppointmentTimelineEntity>,
        reminders: List<AppointmentReminderEntity>
    ) {
        updateAppointment(appointment)
        deleteServicesByAppointment(appointment.id)
        insertServices(services)
        deleteStaffByAppointment(appointment.id)
        insertStaff(staff)
        deleteTimelineByAppointment(appointment.id)
        insertTimeline(timeline)
        deleteRemindersByAppointment(appointment.id)
        insertReminders(reminders)
    }

    @Query("UPDATE appointments SET status = 'Deleted', deletedAt = :deletedAt, syncState = 'PENDING' WHERE id = :id")
    fun softDelete(id: UUID, deletedAt: LocalDateTime)

    @Query("SELECT COUNT(*) FROM appointments WHERE status != 'Deleted'")
    fun count(): Int
}
