package com.habiba.salonos.appointments.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habiba.salonos.appointments.domain.*
import com.habiba.salonos.appointments.domain.repository.AppointmentRepository
import com.habiba.salonos.appointments.domain.validation.AppointmentValidationEngine
import com.habiba.salonos.appointments.domain.validation.DoubleBookingRule
import com.habiba.salonos.appointments.domain.validation.ValidationResult
import com.habiba.salonos.catalog.domain.model.CatalogItem
import com.habiba.salonos.catalog.domain.repository.CatalogRepository
import com.habiba.salonos.customers.domain.Customer
import com.habiba.salonos.customers.domain.repository.CustomerRepository
import com.habiba.salonos.shared.di.LocalAppIdentity
import com.habiba.salonos.staff.domain.model.Permission
import com.habiba.salonos.staff.domain.permission.requireOrAllowDevelopment
import com.habiba.salonos.staff.domain.repository.StaffRepository
import com.habiba.salonos.settings.domain.repository.SettingsRepository
import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.sync.repository.SyncContextProvider
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.UUID

data class AppointmentMvpUiState(
    val appointments: List<Appointment> = emptyList(), val customers: List<Customer> = emptyList(),
    val services: List<CatalogItem> = emptyList(), val customerId: UUID? = null, val serviceId: UUID? = null,
    val date: String = LocalDate.now().toString(), val time: String = "10:00", val isLoading: Boolean = true,
    val isSaving: Boolean = false, val saved: Boolean = false, val error: String? = null,
)

class AppointmentMvpViewModel(private val appointments: AppointmentRepository, customers: CustomerRepository,
    catalog: CatalogRepository, private val staffRepository: StaffRepository? = null, private val settingsRepository: SettingsRepository? = null,
    private val syncContextProvider: SyncContextProvider? = null) : ViewModel() {
    private val form = MutableStateFlow(AppointmentMvpUiState())
    private val validator = AppointmentValidationEngine(listOf(DoubleBookingRule(appointments)))
    val uiState = combine(appointments.observeToday(), customers.observeAll(), catalog.observeServices(), form) { today, customerRows, services, current ->
        current.copy(appointments = today, customers = customerRows, services = services, isLoading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppointmentMvpUiState())

    fun selectCustomer(id: UUID) = form.update { it.copy(customerId = id, error = null) }
    fun selectService(id: UUID) = form.update { it.copy(serviceId = id, error = null) }
    fun updateDate(value: String) = form.update { it.copy(date = value, error = null) }
    fun updateTime(value: String) = form.update { it.copy(time = value, error = null) }
    fun consumeSaved() = form.update { it.copy(saved = false) }

    fun save() {
        val current = form.value
        val customer = current.customerId
        val service = uiState.value.services.firstOrNull { it.id == current.serviceId }
        val date = runCatching { LocalDate.parse(current.date) }.getOrNull()
        val start = runCatching { LocalTime.parse(current.time, DateTimeFormatter.ofPattern("H:mm")) }.getOrNull()
        val error = when { customer == null -> "Select a customer"; service == null -> "Select a service"; date == null -> "Use date format YYYY-MM-DD"; start == null -> "Use time format HH:MM"; else -> null }
        if (error != null) { form.update { it.copy(error = error) }; return }
        form.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            val context = syncContextProvider?.currentContextOrNull()
            if (context == null) {
                form.update { it.copy(isSaving = false, error = "TENANT_SELECTION_REQUIRED") }
                return@launch
            }
            val branchId = UUID.fromString(context.branchId)
            val branchSettings = settingsRepository?.currentBranchSettings(branchId)
            if (date!!.isBefore(LocalDate.now()) && branchSettings?.appointmentSettings?.allowPastAppointments == false) {
                form.update { it.copy(isSaving = false, error = "Past appointments are disabled") }
                return@launch
            }
            val id = UUID.randomUUID(); val now = LocalDateTime.now()
            val duration = service!!.durationMinutes ?: branchSettings?.appointmentSettings?.defaultAppointmentDurationMinutes ?: 60
            val appointment = Appointment(
                id = id, appointmentNumber = "APT-${System.currentTimeMillis()}", customerId = customer!!,
                branchId = branchId, resourceId = null, employeeId = LocalAppIdentity.employeeId,
                date = date, startTime = start!!, endTime = start.plusMinutes(duration.toLong()), durationMinutes = duration,
                status = AppointmentStatus.SCHEDULED, source = BookingSource.WalkIn, colorLabel = AppointmentColor.Default,
                isWalkIn = false, parentAppointmentId = null, recurrenceRule = null, checkedInAt = null, startedAt = null,
                completedAt = null, customerNotes = null, internalNotes = null, invoiceId = null,
                createdBy = LocalAppIdentity.employeeId, updatedBy = LocalAppIdentity.employeeId, createdAt = now, updatedAt = now,
                deletedAt = null, syncState = SyncStatus.PENDING, syncPriority = SyncPriority.NORMAL,
                services = listOf(AppointmentService(id, service.id, service.basePrice.amount, duration)),
                staff = listOf(AppointmentStaff(id, LocalAppIdentity.employeeId, "Primary")), timeline = emptyList(), reminders = emptyList(),
            )
            val validationResult = if (branchSettings?.appointmentSettings?.preventDoubleBooking == false) ValidationResult.Valid else validator.validate(appointment)
            when (val result = validationResult) {
                is ValidationResult.Invalid -> form.update { it.copy(isSaving = false, error = result.reason) }
                ValidationResult.Valid -> try { staffRepository.requireOrAllowDevelopment(Permission.MANAGE_APPOINTMENTS); appointments.insert(appointment); form.update { it.copy(isSaving = false, saved = true) } }
                catch (e: Exception) { form.update { it.copy(isSaving = false, error = e.message ?: "Unable to create appointment") } }
            }
        }
    }
}
