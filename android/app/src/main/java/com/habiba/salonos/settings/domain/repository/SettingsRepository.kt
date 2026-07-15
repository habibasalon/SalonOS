package com.habiba.salonos.settings.domain.repository

import com.habiba.salonos.settings.domain.model.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface SettingsRepository {
    fun observeBusinessProfile(): Flow<BusinessProfile?>
    fun observeBranches(): Flow<List<Branch>>
    fun observePrimaryBranch(): Flow<Branch?>
    fun observeBranchSettings(branchId: UUID): Flow<BranchSettingsSnapshot>
    suspend fun saveBusinessProfile(profile: BusinessProfile)
    suspend fun saveBranch(branch: Branch)
    suspend fun archiveBranch(id: UUID)
    suspend fun saveBusinessHours(hours: BusinessHours)
    suspend fun saveReceiptSettings(settings: ReceiptSettings)
    suspend fun saveInvoiceSettings(settings: InvoiceSettings)
    suspend fun saveAppointmentSettings(settings: AppointmentSettings)
    suspend fun saveTaxSettings(settings: TaxSettings)
    suspend fun saveDeviceSettings(settings: DeviceSettings)
    suspend fun ensureDefaultSettings()
    suspend fun currentBranchSettings(branchId: UUID): BranchSettingsSnapshot
    suspend fun nextInvoiceNumber(branchId: UUID): String
}
