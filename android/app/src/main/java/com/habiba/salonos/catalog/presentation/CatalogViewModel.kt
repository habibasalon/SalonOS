package com.habiba.salonos.catalog.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habiba.salonos.catalog.domain.model.*
import com.habiba.salonos.catalog.domain.repository.CatalogRepository
import com.habiba.salonos.shared.di.LocalAppIdentity
import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.shared.presentation.UserFacingErrors
import com.habiba.salonos.staff.domain.model.Permission
import com.habiba.salonos.staff.domain.permission.requireOrAllowDevelopment
import com.habiba.salonos.staff.domain.repository.StaffRepository
import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.sync.repository.SyncContextProvider
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.UUID

data class CatalogFormState(
    val name: String = "", val price: String = "", val durationMinutes: String = "60",
    val initialStock: String = "0", val isSaving: Boolean = false, val error: String? = null,
)

data class CatalogUiState(
    val services: List<CatalogItem> = emptyList(), val products: List<CatalogItem> = emptyList(),
    val form: CatalogFormState = CatalogFormState(), val isLoading: Boolean = true,
)

class CatalogViewModel(
    private val repository: CatalogRepository,
    private val staffRepository: StaffRepository? = null,
    private val syncContextProvider: SyncContextProvider? = null
) : ViewModel() {
    private val form = MutableStateFlow(CatalogFormState())
    val uiState: StateFlow<CatalogUiState> = combine(repository.observeServices(), repository.observeProducts(), form) { services, products, currentForm ->
        CatalogUiState(services, products, currentForm, isLoading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CatalogUiState())

    fun updateName(value: String) = form.update { it.copy(name = value, error = null) }
    fun updatePrice(value: String) = form.update { it.copy(price = value, error = null) }
    fun updateDuration(value: String) = form.update { it.copy(durationMinutes = value, error = null) }
    fun updateInitialStock(value: String) = form.update { it.copy(initialStock = value, error = null) }

    fun create(type: CatalogItemType) {
        val current = form.value
        val price = runCatching { Money.fromDecimalString(current.price, Money.BUSINESS_CURRENCY) }.getOrNull()
        val duration = current.durationMinutes.toIntOrNull()
        val initialStock = current.initialStock.toIntOrNull()
        val validationError = when {
            current.name.isBlank() -> "Name is required"
            price == null || price.isNegative() -> "Enter a valid non-negative price"
            type == CatalogItemType.SERVICE && (duration == null || duration <= 0) -> "Duration must be greater than zero"
            type == CatalogItemType.PRODUCT && (initialStock == null || initialStock < 0) -> "Initial stock cannot be negative"
            else -> null
        }
        if (validationError != null) { form.update { it.copy(error = validationError) }; return }
        form.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            try {
                staffRepository.requireOrAllowDevelopment(Permission.MANAGE_CATALOG)
                val context = syncContextProvider?.currentContextOrNull()
                    ?: throw IllegalStateException("TENANT_SELECTION_REQUIRED")
                val branchId = UUID.fromString(context.branchId)
                val now = LocalDateTime.now()
                val id = UUID.randomUUID()
                repository.createItem(CatalogItem(
                    id, context.organizationId, branchId, type, null, null, null,
                    current.name.trim(), null, CatalogItemStatus.ACTIVE, requireNotNull(price), null, false, 0,
                    if (type == CatalogItemType.SERVICE) duration else null,
                    type == CatalogItemType.SERVICE, type == CatalogItemType.SERVICE,
                    type == CatalogItemType.PRODUCT, 0, if (type == CatalogItemType.PRODUCT) 0 else null,
                    if (type == CatalogItemType.PRODUCT) "unit" else null, null, null, false, null,
                    now, now, null, LocalAppIdentity.employeeId.toString(), LocalAppIdentity.employeeId.toString(),
                    SyncStatus.PENDING, 1,
                ))
                if (type == CatalogItemType.PRODUCT && requireNotNull(initialStock) > 0) {
                    repository.recordStockMovement(StockMovement(
                        UUID.randomUUID(), context.organizationId, branchId, id,
                        StockMovementType.INITIAL_STOCK, initialStock, null, "Initial local stock", "CATALOG_CREATE",
                        id.toString(), now, LocalAppIdentity.employeeId.toString(), SyncStatus.PENDING, 1,
                    ))
                }
                form.value = CatalogFormState()
            } catch (e: Exception) {
                form.update { it.copy(isSaving = false, error = UserFacingErrors.saveFailure(e)) }
            }
        }
    }
}
