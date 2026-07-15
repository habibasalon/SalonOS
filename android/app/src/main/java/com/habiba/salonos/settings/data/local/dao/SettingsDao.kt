package com.habiba.salonos.settings.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.habiba.salonos.settings.data.local.entity.*
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.util.UUID
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingsDao {
    @Query("SELECT * FROM business_profiles WHERE deletedAt IS NULL ORDER BY updatedAt DESC LIMIT 1")
    fun observeBusinessProfile(): Flow<BusinessProfileEntity?>

    @Query("SELECT * FROM business_profiles WHERE deletedAt IS NULL ORDER BY updatedAt DESC LIMIT 1")
    fun getBusinessProfile(): BusinessProfileEntity?

    @Query("SELECT * FROM branches WHERE deletedAt IS NULL ORDER BY isPrimary DESC, branchName")
    fun observeBranches(): Flow<List<BranchEntity>>

    @Query("SELECT * FROM branches WHERE status = 'ACTIVE' AND deletedAt IS NULL ORDER BY isPrimary DESC, branchName")
    fun observeActiveBranches(): Flow<List<BranchEntity>>

    @Query("SELECT * FROM branches WHERE id = :id")
    fun observeBranchById(id: UUID): Flow<BranchEntity?>

    @Query("SELECT * FROM branches WHERE id = :id")
    fun getBranchById(id: UUID): BranchEntity?

    @Query("SELECT * FROM branches WHERE isPrimary = 1 AND deletedAt IS NULL ORDER BY updatedAt DESC LIMIT 1")
    fun observePrimaryBranch(): Flow<BranchEntity?>

    @Query("SELECT * FROM branches WHERE isPrimary = 1 AND deletedAt IS NULL ORDER BY updatedAt DESC LIMIT 1")
    fun getPrimaryBranch(): BranchEntity?

    @Query("SELECT COUNT(*) FROM branches WHERE isPrimary = 1 AND id != :exceptId AND deletedAt IS NULL")
    fun countOtherPrimaryBranches(exceptId: UUID): Int

    @Query("UPDATE branches SET isPrimary = 0, updatedAt = :updatedAt, syncState = 'PENDING', version = version + 1 WHERE organizationId = :organizationId AND id != :branchId")
    fun clearOtherPrimaryBranches(organizationId: String, branchId: UUID, updatedAt: LocalDateTime)

    @Query("SELECT * FROM business_hours WHERE branchId = :branchId ORDER BY dayOfWeek")
    fun observeBusinessHours(branchId: UUID): Flow<List<BusinessHoursEntity>>

    @Query("SELECT * FROM business_hours WHERE branchId = :branchId ORDER BY dayOfWeek")
    fun getBusinessHours(branchId: UUID): List<BusinessHoursEntity>

    @Query("SELECT * FROM business_hours WHERE branchId = :branchId AND dayOfWeek = :dayOfWeek LIMIT 1")
    fun getBusinessHoursByDay(branchId: UUID, dayOfWeek: DayOfWeek): BusinessHoursEntity?

    @Query("SELECT * FROM receipt_settings WHERE branchId = :branchId LIMIT 1")
    fun observeReceiptSettings(branchId: UUID): Flow<ReceiptSettingsEntity?>

    @Query("SELECT * FROM receipt_settings WHERE branchId = :branchId LIMIT 1")
    fun getReceiptSettings(branchId: UUID): ReceiptSettingsEntity?

    @Query("SELECT * FROM invoice_settings WHERE branchId = :branchId LIMIT 1")
    fun observeInvoiceSettings(branchId: UUID): Flow<InvoiceSettingsEntity?>

    @Query("SELECT * FROM invoice_settings WHERE branchId = :branchId LIMIT 1")
    fun getInvoiceSettings(branchId: UUID): InvoiceSettingsEntity?

    @Query("UPDATE invoice_settings SET nextInvoiceSequence = nextInvoiceSequence + 1, updatedAt = :updatedAt, syncState = 'PENDING', version = version + 1 WHERE id = :id")
    fun incrementInvoiceSequence(id: UUID, updatedAt: LocalDateTime)

    @Query("SELECT * FROM appointment_settings WHERE branchId = :branchId LIMIT 1")
    fun observeAppointmentSettings(branchId: UUID): Flow<AppointmentSettingsEntity?>

    @Query("SELECT * FROM appointment_settings WHERE branchId = :branchId LIMIT 1")
    fun getAppointmentSettings(branchId: UUID): AppointmentSettingsEntity?

    @Query("SELECT * FROM tax_settings WHERE branchId = :branchId LIMIT 1")
    fun observeTaxSettings(branchId: UUID): Flow<TaxSettingsEntity?>

    @Query("SELECT * FROM tax_settings WHERE branchId = :branchId LIMIT 1")
    fun getTaxSettings(branchId: UUID): TaxSettingsEntity?

    @Query("SELECT * FROM device_settings WHERE deviceId = :deviceId LIMIT 1")
    fun observeDeviceSettings(deviceId: String): Flow<DeviceSettingsEntity?>

    @Query("SELECT * FROM device_settings WHERE deviceId = :deviceId LIMIT 1")
    fun getDeviceSettings(deviceId: String): DeviceSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT) fun insertBusinessProfile(entity: BusinessProfileEntity)
    @Update fun updateBusinessProfile(entity: BusinessProfileEntity)
    @Insert(onConflict = OnConflictStrategy.ABORT) fun insertBranch(entity: BranchEntity)
    @Update fun updateBranch(entity: BranchEntity)
    @Query("UPDATE branches SET status = 'ARCHIVED', deletedAt = :deletedAt, updatedAt = :deletedAt, syncState = 'PENDING', version = version + 1 WHERE id = :id")
    fun softDeleteBranch(id: UUID, deletedAt: LocalDateTime)
    @Insert(onConflict = OnConflictStrategy.ABORT) fun insertBusinessHours(entity: BusinessHoursEntity)
    @Update fun updateBusinessHours(entity: BusinessHoursEntity)
    @Insert(onConflict = OnConflictStrategy.ABORT) fun insertReceiptSettings(entity: ReceiptSettingsEntity)
    @Update fun updateReceiptSettings(entity: ReceiptSettingsEntity)
    @Insert(onConflict = OnConflictStrategy.ABORT) fun insertInvoiceSettings(entity: InvoiceSettingsEntity)
    @Update fun updateInvoiceSettings(entity: InvoiceSettingsEntity)
    @Insert(onConflict = OnConflictStrategy.ABORT) fun insertAppointmentSettings(entity: AppointmentSettingsEntity)
    @Update fun updateAppointmentSettings(entity: AppointmentSettingsEntity)
    @Insert(onConflict = OnConflictStrategy.ABORT) fun insertTaxSettings(entity: TaxSettingsEntity)
    @Update fun updateTaxSettings(entity: TaxSettingsEntity)
    @Insert(onConflict = OnConflictStrategy.ABORT) fun insertDeviceSettings(entity: DeviceSettingsEntity)
    @Update fun updateDeviceSettings(entity: DeviceSettingsEntity)
}
