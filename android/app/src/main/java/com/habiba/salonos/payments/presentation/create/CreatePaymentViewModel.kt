package com.habiba.salonos.payments.presentation.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habiba.salonos.invoices.domain.model.InvoiceAggregate
import com.habiba.salonos.invoices.domain.repository.InvoiceRepository
import com.habiba.salonos.payments.domain.model.*
import com.habiba.salonos.payments.domain.posting.*
import com.habiba.salonos.payments.domain.repository.InvoicePaymentUpdate
import com.habiba.salonos.payments.domain.repository.PaymentRepository
import com.habiba.salonos.shared.di.LocalAppIdentity
import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.staff.domain.model.Permission
import com.habiba.salonos.staff.domain.permission.requireOrAllowDevelopment
import com.habiba.salonos.staff.domain.repository.StaffRepository
import com.habiba.salonos.sync.SyncStatus
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class CreatePaymentUiState(val invoice: InvoiceAggregate? = null, val amount: String = "", val method: PaymentMethod = PaymentMethod.CASH,
    val isLoading: Boolean = true, val isSaving: Boolean = false, val paymentId: String? = null, val error: String? = null)

class CreatePaymentViewModel(private val invoiceId: UUID, invoices: InvoiceRepository, private val payments: PaymentRepository,
    private val engine: PaymentPostingEngine = PaymentPostingEngine(), private val staffRepository: StaffRepository? = null) : ViewModel() {
    private val form = MutableStateFlow(CreatePaymentUiState())
    val uiState = combine(invoices.observeInvoice(invoiceId), form) { invoice, current ->
        current.copy(invoice = invoice, isLoading = false, amount = if (current.amount.isBlank()) invoice?.invoice?.remainingAmount?.amount?.toPlainString().orEmpty() else current.amount,
            error = if (invoice == null) "Invoice not found" else current.error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CreatePaymentUiState())
    fun updateAmount(value: String) = form.update { it.copy(amount = value, error = null) }
    fun selectMethod(value: PaymentMethod) = form.update { it.copy(method = value, error = null) }
    fun consumePostedPayment() = form.update { it.copy(paymentId = null) }

    fun post() {
        val state = uiState.value; val invoice = state.invoice?.invoice ?: return
        val amount = runCatching { Money.fromDecimalString(state.amount, invoice.remainingAmount.currency) }.getOrNull()
        if (amount == null) { form.update { it.copy(error = "Enter a valid amount") }; return }
        val paymentId = UUID.randomUUID().toString(); val split = PaymentSplit(UUID.randomUUID().toString(), paymentId, state.method, amount, null, null, null, null, null, null)
        val result = engine.validatePayment(PaymentPostingRequest(invoiceId.toString(), invoice.status, invoice.remainingAmount, amount, listOf(split), paymentId))
        if (result is PaymentPostingResult.Rejected) { form.update { it.copy(error = result.reason) }; return }
        val now = System.currentTimeMillis(); val paidToDate = invoice.paidAmount + amount; val remaining = invoice.remainingAmount - amount
        val nextStatus = if (remaining.isZero()) com.habiba.salonos.invoices.domain.model.InvoiceStatus.PAID else com.habiba.salonos.invoices.domain.model.InvoiceStatus.PARTIALLY_PAID
        val aggregate = PaymentAggregate(
            payment = Payment(paymentId, "PAY-$now", invoiceId.toString(), invoice.customerId?.toString(), LocalAppIdentity.branchId.toString(), amount,
                amount.currency, 10_000, now, null, PaymentStatus.CAPTURED, paymentId, createdAt = now, updatedAt = now,
                syncState = SyncStatus.PENDING, version = 1, createdBy = LocalAppIdentity.employeeId.toString(), updatedBy = LocalAppIdentity.employeeId.toString(), deviceId = LocalAppIdentity.deviceId),
            splits = listOf(split),
            history = listOf(PaymentHistory(UUID.randomUUID().toString(), paymentId, "status", null, PaymentStatus.CAPTURED.name, now,
                LocalAppIdentity.employeeId.toString(), LocalAppIdentity.deviceId, LocalAppIdentity.branchId.toString(), SyncStatus.PENDING, 1)),
            transactionLedger = listOf(TransactionLedger(UUID.randomUUID().toString(), LocalAppIdentity.branchId.toString(), EntityType.PAYMENT,
                paymentId, TransactionType.CREDIT, amount, now, LocalAppIdentity.employeeId.toString(), LocalAppIdentity.deviceId, SyncStatus.PENDING, 1)),
        )
        form.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            try { staffRepository.requireOrAllowDevelopment(Permission.RECEIVE_PAYMENT); payments.postPayment(aggregate, InvoicePaymentUpdate(invoiceId, paidToDate, remaining, nextStatus)); form.update { it.copy(isSaving = false, paymentId = paymentId) } }
            catch (e: Exception) { form.update { it.copy(isSaving = false, error = e.message ?: "Unable to post payment") } }
        }
    }
}
