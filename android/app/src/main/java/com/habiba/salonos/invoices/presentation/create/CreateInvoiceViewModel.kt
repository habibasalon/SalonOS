package com.habiba.salonos.invoices.presentation.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habiba.salonos.appointments.domain.Appointment
import com.habiba.salonos.appointments.domain.repository.AppointmentRepository
import com.habiba.salonos.catalog.domain.model.CatalogItem
import com.habiba.salonos.catalog.domain.model.toInvoiceItemTypeOrNull
import com.habiba.salonos.catalog.domain.pricing.CatalogPricingEngine
import com.habiba.salonos.catalog.domain.repository.CatalogRepository
import com.habiba.salonos.customers.domain.Customer
import com.habiba.salonos.customers.domain.repository.CustomerRepository
import com.habiba.salonos.invoices.domain.generator.InvoiceNumberGenerator
import com.habiba.salonos.invoices.domain.generator.LocalInvoiceNumberGenerator
import com.habiba.salonos.invoices.domain.model.*
import com.habiba.salonos.invoices.domain.repository.InvoiceRepository
import com.habiba.salonos.invoices.domain.usecase.InvoiceCalculationEngine
import com.habiba.salonos.shared.di.LocalAppIdentity
import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.shared.presentation.UserFacingErrors
import com.habiba.salonos.staff.domain.model.Permission
import com.habiba.salonos.staff.domain.permission.requireOrAllowDevelopment
import com.habiba.salonos.staff.domain.repository.StaffRepository
import com.habiba.salonos.settings.domain.repository.SettingsRepository
import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.sync.repository.SyncContextProvider
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.UUID

data class CreateInvoiceUiState(
    val customers: List<Customer> = emptyList(), val appointments: List<Appointment> = emptyList(),
    val catalog: List<CatalogItem> = emptyList(), val customerId: UUID? = null, val appointmentId: UUID? = null,
    val catalogItemId: UUID? = null, val quantity: String = "1", val isLoading: Boolean = true,
    val isSaving: Boolean = false, val createdInvoiceId: UUID? = null, val error: String? = null,
)

class CreateInvoiceViewModel(private val invoices: InvoiceRepository, customers: CustomerRepository,
    catalogRepository: CatalogRepository, appointments: AppointmentRepository,
    private val numberGenerator: InvoiceNumberGenerator = LocalInvoiceNumberGenerator(),
    private val staffRepository: StaffRepository? = null,
    private val settingsRepository: SettingsRepository? = null,
    private val syncContextProvider: SyncContextProvider? = null,
) : ViewModel() {
    private val form = MutableStateFlow(CreateInvoiceUiState())
    val uiState = combine(customers.observeAll(), catalogRepository.observeServices(), catalogRepository.observeProducts(), appointments.observeUpcoming(), form) { customerRows, services, products, appointmentRows, current ->
        current.copy(customers = customerRows, catalog = services + products, appointments = appointmentRows, isLoading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CreateInvoiceUiState())

    fun selectCustomer(id: UUID) = form.update { it.copy(customerId = id, appointmentId = null, error = null) }
    fun selectAppointment(id: UUID?) = form.update { it.copy(appointmentId = id, error = null) }
    fun selectCatalogItem(id: UUID) = form.update { it.copy(catalogItemId = id, error = null) }
    fun updateQuantity(value: String) = form.update { it.copy(quantity = value, error = null) }
    fun consumeCreatedInvoice() = form.update { it.copy(createdInvoiceId = null) }

    fun create() {
        val current = uiState.value
        val customer = current.customerId
        val item = current.catalog.firstOrNull { it.id == current.catalogItemId }
        val quantity = current.quantity.toIntOrNull()
        val itemType = item?.type?.toInvoiceItemTypeOrNull()
        val error = when { customer == null -> "Select a customer"; item == null || itemType == null -> "Select a service or product"; quantity == null || quantity <= 0 -> "Quantity must be greater than zero"; else -> null }
        if (error != null) { form.update { it.copy(error = error) }; return }
        form.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            try {
                staffRepository.requireOrAllowDevelopment(Permission.CREATE_INVOICE)
                settingsRepository?.ensureDefaultSettings()
                val currentStaff = staffRepository?.getCurrentStaff()
                val context = syncContextProvider?.currentContextOrNull()
                    ?: throw IllegalStateException("TENANT_SELECTION_REQUIRED")
                val branchId = UUID.fromString(context.branchId)
                val employeeId = currentStaff?.id ?: LocalAppIdentity.employeeId
                val now = LocalDateTime.now(); val invoiceId = UUID.randomUUID(); val zero = Money.zero(Money.BUSINESS_CURRENCY)
                val pricing = CatalogPricingEngine(); val unitTax = pricing.taxAmount(item!!); val lineTotal = (item.basePrice + unitTax) * quantity!!
                val invoiceItem = InvoiceItem(UUID.randomUUID(), invoiceId, itemType!!, item.id, item.name, quantity,
                    item.basePrice, zero, unitTax * quantity, lineTotal, employeeId, item.durationMinutes, null)
                val invoiceNumber = settingsRepository?.nextInvoiceNumber(branchId) ?: numberGenerator.generateNextNumber()
                val invoice = Invoice(invoiceId, invoiceNumber, branchId, customer,
                    current.appointmentId, employeeId, InvoiceStatus.PENDING_PAYMENT, zero, zero, zero, zero,
                    zero, zero, now, now, null, employeeId, employeeId, SyncStatus.PENDING, null,
                    deviceId = LocalAppIdentity.deviceId, cashierId = employeeId)
                val aggregate = InvoiceCalculationEngine().calculateTotals(InvoiceAggregate(invoice, listOf(invoiceItem), emptyList(), emptyList(),
                    listOf(InvoiceHistory(UUID.randomUUID(), invoiceId, "status", null, InvoiceStatus.PENDING_PAYMENT.name, employeeId, now))), Money.BUSINESS_CURRENCY)
                invoices.saveInvoice(aggregate)
                form.update { it.copy(isSaving = false, createdInvoiceId = invoiceId) }
            } catch (e: Exception) { form.update { it.copy(isSaving = false, error = UserFacingErrors.saveFailure(e, "Unable to create invoice")) } }
        }
    }
}
