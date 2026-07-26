package com.habiba.salonos.settings.data.repository

import androidx.room.withTransaction
import com.habiba.salonos.settings.data.local.dao.SettingsDao
import com.habiba.salonos.settings.data.mapper.*
import com.habiba.salonos.settings.domain.defaults.DefaultSettingsFactory
import com.habiba.salonos.settings.domain.model.*
import com.habiba.salonos.settings.domain.repository.SettingsRepository
import com.habiba.salonos.settings.domain.validation.SettingsValidator
import com.habiba.salonos.settings.sync.SettingsSyncPayloads
import com.habiba.salonos.shared.database.SalonDatabase
import com.habiba.salonos.shared.di.LocalAppIdentity
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.domain.SyncPriority
import com.habiba.salonos.sync.repository.SyncContextProvider
import com.habiba.salonos.sync.repository.SyncRepository
import com.habiba.salonos.sync.tenant.TenantSelectionRequiredException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.util.UUID

class OfflineFirstSettingsRepository(
    private val database: SalonDatabase,
    private val dao: SettingsDao,
    private val syncRepository: SyncRepository,
    private val syncContextProvider: SyncContextProvider,
    private val validator: SettingsValidator = SettingsValidator(),
    private val defaults: DefaultSettingsFactory = DefaultSettingsFactory()
) : SettingsRepository {
    override fun observeBusinessProfile(): Flow<BusinessProfile?> = dao.observeBusinessProfile().map { it?.toDomain() }
    override fun observeBranches(): Flow<List<Branch>> = dao.observeBranches().map { rows -> rows.map { it.toDomain() } }
    override fun observePrimaryBranch(): Flow<Branch?> = dao.observePrimaryBranch().map { it?.toDomain() }

    override fun observeBranchSettings(branchId: UUID): Flow<BranchSettingsSnapshot> = flow { emit(currentBranchSettings(branchId)) }

    override suspend fun saveBusinessProfile(profile: BusinessProfile) = withContext(Dispatchers.IO) {
        database.withTransaction {
            validator.validateBusinessProfile(profile).throwIfInvalid()
            val entity = profile.copy(updatedAt = LocalDateTime.now(), version = profile.version + 1).toEntity()
            if (dao.getBusinessProfile() == null) dao.insertBusinessProfile(entity) else dao.updateBusinessProfile(entity)
            val branchId = syncContextProvider.currentContextOrNull()?.branchId ?: throw TenantSelectionRequiredException()
            enqueue(SyncEntityType.BUSINESS_PROFILE, entity.id.toString(), branchId, entity.version, SettingsSyncPayloads.payload("BUSINESS_PROFILE", entity.id.toString(), entity.version, branchId, entity.organizationId, mapOf("businessName" to entity.businessName)))
        }
        Unit
    }

    override suspend fun saveBranch(branch: Branch) = withContext(Dispatchers.IO) {
        database.withTransaction {
            validator.validateBranch(branch, hasOtherPrimaryBranch = dao.countOtherPrimaryBranches(branch.id) > 0).throwIfInvalid()
            val entity = branch.copy(updatedAt = LocalDateTime.now(), version = branch.version + 1).toEntity()
            if (entity.isPrimary) dao.clearOtherPrimaryBranches(entity.organizationId, entity.id, entity.updatedAt)
            if (dao.getBranchById(entity.id) == null) dao.insertBranch(entity) else dao.updateBranch(entity)
            enqueue(SyncEntityType.BRANCH, entity.id.toString(), entity.id.toString(), entity.version, SettingsSyncPayloads.payload("BRANCH", entity.id.toString(), entity.version, entity.id.toString(), entity.organizationId, mapOf("branchCode" to entity.branchCode, "branchName" to entity.branchName)))
        }
        Unit
    }

    override suspend fun archiveBranch(id: UUID) = withContext(Dispatchers.IO) {
        database.withTransaction {
            val branch = requireNotNull(dao.getBranchById(id)) { "Branch $id does not exist" }
            validator.validateBranch(branch.copy(status = BranchStatus.ARCHIVED).toDomain(), hasOtherPrimaryBranch = dao.countOtherPrimaryBranches(id) > 0).throwIfInvalid()
            dao.softDeleteBranch(id, LocalDateTime.now())
            enqueue(SyncEntityType.BRANCH, id.toString(), id.toString(), branch.version + 1, SettingsSyncPayloads.payload("BRANCH", id.toString(), branch.version + 1, id.toString(), branch.organizationId, mapOf("status" to "ARCHIVED")))
        }
        Unit
    }

    override suspend fun saveBusinessHours(hours: BusinessHours) = withContext(Dispatchers.IO) {
        database.withTransaction {
            val existing = dao.getBusinessHoursByDay(hours.branchId, hours.dayOfWeek)
            validator.validateBusinessHours(hours, duplicateDay = existing != null && existing.id != hours.id).throwIfInvalid()
            val entity = hours.copy(updatedAt = LocalDateTime.now(), version = hours.version + 1).toEntity()
            if (existing == null) dao.insertBusinessHours(entity) else dao.updateBusinessHours(entity)
            enqueue(SyncEntityType.BUSINESS_HOURS, entity.id.toString(), entity.branchId.toString(), entity.version, SettingsSyncPayloads.payload("BUSINESS_HOURS", entity.id.toString(), entity.version, entity.branchId.toString(), entity.organizationId, mapOf("dayOfWeek" to entity.dayOfWeek.name)))
        }
        Unit
    }

    override suspend fun saveReceiptSettings(settings: ReceiptSettings) = withContext(Dispatchers.IO) {
        database.withTransaction {
            validator.validateReceiptSettings(settings).throwIfInvalid()
            val entity = settings.copy(updatedAt = LocalDateTime.now(), version = settings.version + 1).toEntity()
            if (dao.getReceiptSettings(entity.branchId) == null) dao.insertReceiptSettings(entity) else dao.updateReceiptSettings(entity)
            enqueue(SyncEntityType.RECEIPT_SETTINGS, entity.id.toString(), entity.branchId.toString(), entity.version, SettingsSyncPayloads.payload("RECEIPT_SETTINGS", entity.id.toString(), entity.version, entity.branchId.toString(), entity.organizationId, mapOf("settingsBranchId" to entity.branchId.toString())))
        }
        Unit
    }

    override suspend fun saveInvoiceSettings(settings: InvoiceSettings) = withContext(Dispatchers.IO) {
        database.withTransaction {
            validator.validateInvoiceSettings(settings).throwIfInvalid()
            val entity = settings.copy(updatedAt = LocalDateTime.now(), version = settings.version + 1).toEntity()
            if (dao.getInvoiceSettings(entity.branchId) == null) dao.insertInvoiceSettings(entity) else dao.updateInvoiceSettings(entity)
            enqueue(SyncEntityType.INVOICE_SETTINGS, entity.id.toString(), entity.branchId.toString(), entity.version, SettingsSyncPayloads.payload("INVOICE_SETTINGS", entity.id.toString(), entity.version, entity.branchId.toString(), entity.organizationId, mapOf("prefix" to entity.invoicePrefix)))
        }
        Unit
    }

    override suspend fun saveAppointmentSettings(settings: AppointmentSettings) = withContext(Dispatchers.IO) {
        database.withTransaction {
            validator.validateAppointmentSettings(settings).throwIfInvalid()
            val entity = settings.copy(updatedAt = LocalDateTime.now(), version = settings.version + 1).toEntity()
            if (dao.getAppointmentSettings(entity.branchId) == null) dao.insertAppointmentSettings(entity) else dao.updateAppointmentSettings(entity)
            enqueue(SyncEntityType.APPOINTMENT_SETTINGS, entity.id.toString(), entity.branchId.toString(), entity.version, SettingsSyncPayloads.payload("APPOINTMENT_SETTINGS", entity.id.toString(), entity.version, entity.branchId.toString(), entity.organizationId, mapOf("settingsBranchId" to entity.branchId.toString())))
        }
        Unit
    }

    override suspend fun saveTaxSettings(settings: TaxSettings) = withContext(Dispatchers.IO) {
        database.withTransaction {
            validator.validateTaxSettings(settings).throwIfInvalid()
            val entity = settings.copy(updatedAt = LocalDateTime.now(), version = settings.version + 1).toEntity()
            if (dao.getTaxSettings(entity.branchId) == null) dao.insertTaxSettings(entity) else dao.updateTaxSettings(entity)
            enqueue(SyncEntityType.TAX_SETTINGS, entity.id.toString(), entity.branchId.toString(), entity.version, SettingsSyncPayloads.payload("TAX_SETTINGS", entity.id.toString(), entity.version, entity.branchId.toString(), entity.organizationId, mapOf("taxName" to entity.taxName)))
        }
        Unit
    }

    override suspend fun saveDeviceSettings(settings: DeviceSettings) = withContext(Dispatchers.IO) {
        database.withTransaction {
            validator.validateDeviceSettings(settings).throwIfInvalid()
            val entity = settings.copy(updatedAt = LocalDateTime.now(), version = settings.version + 1).toEntity()
            if (dao.getDeviceSettings(entity.deviceId) == null) dao.insertDeviceSettings(entity) else dao.updateDeviceSettings(entity)
            enqueue(SyncEntityType.DEVICE_SETTINGS, entity.id.toString(), entity.branchId.toString(), entity.version, SettingsSyncPayloads.payload("DEVICE_SETTINGS", entity.id.toString(), entity.version, entity.branchId.toString(), entity.organizationId, mapOf("deviceId" to entity.deviceId, "deviceName" to entity.deviceName)))
        }
        Unit
    }

    override suspend fun ensureDefaultSettings() = withContext(Dispatchers.IO) {
        database.withTransaction {
            val now = LocalDateTime.now()
            val context = syncContextProvider.currentContextOrNull() ?: throw TenantSelectionRequiredException()
            val organizationId = context.organizationId
            val selectedBranchId = UUID.fromString(context.branchId)
            val deviceId = context.deviceId
            if (dao.getBusinessProfile() == null) dao.insertBusinessProfile(defaults.businessProfile(now, organizationId).toEntity())
            val branch = dao.getPrimaryBranch() ?: defaults.primaryBranch(now, organizationId, selectedBranchId).also { dao.insertBranch(it.toEntity()) }.toEntity()
            val branchId = branch.id
            if (dao.getBusinessHours(branchId).isEmpty()) defaults.businessHours(branchId, now, organizationId).forEach { dao.insertBusinessHours(it.toEntity()) }
            if (dao.getReceiptSettings(branchId) == null) dao.insertReceiptSettings(defaults.receiptSettings(branchId, now, organizationId).toEntity())
            if (dao.getInvoiceSettings(branchId) == null) dao.insertInvoiceSettings(defaults.invoiceSettings(branchId, now, organizationId).toEntity())
            if (dao.getAppointmentSettings(branchId) == null) dao.insertAppointmentSettings(defaults.appointmentSettings(branchId, now, organizationId).toEntity())
            if (dao.getTaxSettings(branchId) == null) dao.insertTaxSettings(defaults.taxSettings(branchId, now, organizationId).toEntity())
            if (dao.getDeviceSettings(deviceId) == null) dao.insertDeviceSettings(defaults.deviceSettings(branchId, now, organizationId, deviceId).toEntity())
        }
        Unit
    }

    override suspend fun currentBranchSettings(branchId: UUID): BranchSettingsSnapshot = withContext(Dispatchers.IO) {
        BranchSettingsSnapshot(
            businessProfile = dao.getBusinessProfile()?.toDomain(),
            branch = dao.getBranchById(branchId)?.toDomain(),
            businessHours = dao.getBusinessHours(branchId).map { it.toDomain() },
            receiptSettings = dao.getReceiptSettings(branchId)?.toDomain(),
            invoiceSettings = dao.getInvoiceSettings(branchId)?.toDomain(),
            appointmentSettings = dao.getAppointmentSettings(branchId)?.toDomain(),
            taxSettings = dao.getTaxSettings(branchId)?.toDomain(),
            deviceSettings = dao.getDeviceSettings(LocalAppIdentity.deviceId)?.toDomain()
        )
    }

    override suspend fun nextInvoiceNumber(branchId: UUID): String = withContext(Dispatchers.IO) {
        database.withTransaction {
            val organizationId = syncContextProvider.selectedContextOrNull(branchId.toString())?.organizationId ?: throw TenantSelectionRequiredException()
            val settings = dao.getInvoiceSettings(branchId) ?: defaults.invoiceSettings(branchId, organizationId = organizationId).toEntity().also { dao.insertInvoiceSettings(it) }
            val number = "${settings.invoicePrefix}-${settings.nextInvoiceSequence.toString().padStart(4, '0')}"
            dao.incrementInvoiceSequence(settings.id, LocalDateTime.now())
            number
        }
    }

    private suspend fun enqueue(type: SyncEntityType, id: String, branchId: String, version: Long, payload: String) {
        val context = syncContextProvider.selectedContextOrNull(branchId) ?: return
        syncRepository.enqueueMutation(type, id, SyncOperation.UPSERT, SyncPriority.NORMAL, payload, context, entityVersion = version)
    }
}
