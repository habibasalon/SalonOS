package com.habiba.salonos.printer.receipt

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habiba.salonos.invoices.domain.repository.InvoiceRepository
import com.habiba.salonos.payments.domain.repository.PaymentRepository
import com.habiba.salonos.printer.PrinterService
import com.habiba.salonos.printer.domain.PrintResult
import com.habiba.salonos.settings.domain.model.toPrinterProfile
import com.habiba.salonos.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ReceiptPreviewUiState(val receipt: Receipt? = null, val isLoading: Boolean = true, val isPrinting: Boolean = false,
    val printMessage: String? = null, val error: String? = null, val printerProfile: PrinterProfile = PrinterProfile.RPP02N_MP210)

class ReceiptPreviewViewModel(paymentId: String, private val payments: PaymentRepository, private val invoices: InvoiceRepository,
    private val generator: ReceiptGenerator, private val printer: PrinterService, private val mapper: ReceiptSnapshotMapper = ReceiptSnapshotMapper(),
    private val settingsRepository: SettingsRepository? = null, private val renderer: ReceiptRenderer = EscPosReceiptRenderer()) : ViewModel() {
    private val _uiState = MutableStateFlow(ReceiptPreviewUiState()); val uiState: StateFlow<ReceiptPreviewUiState> = _uiState.asStateFlow()
    init { viewModelScope.launch { try {
        val payment = requireNotNull(payments.observePayment(paymentId).first { it != null })
        val invoiceId = UUID.fromString(requireNotNull(payment.payment.invoiceId))
        val invoice = requireNotNull(invoices.getInvoice(invoiceId))
        val settings = settingsRepository?.currentBranchSettings(invoice.invoice.branchId)
        val profile = settings?.receiptSettings?.toPrinterProfile() ?: PrinterProfile.RPP02N_MP210
        _uiState.value = ReceiptPreviewUiState(receipt = generator.generate(mapper.map(invoice, payment, settings)), isLoading = false, printerProfile = profile)
    } catch (e: Exception) { _uiState.value = ReceiptPreviewUiState(isLoading = false, error = e.message ?: "Unable to build receipt") } } }
    fun print() { val receipt = _uiState.value.receipt ?: return; _uiState.update { it.copy(isPrinting = true, printMessage = null) }
        viewModelScope.launch {
            val result = runCatching {
                printer.printReceipt(receipt, renderer, _uiState.value.printerProfile)
            }.getOrElse {
                PrintResult.Failure(com.habiba.salonos.printer.domain.PrinterError.IoError(it))
            }
            _uiState.update { it.copy(isPrinting = false, printMessage = if (result is PrintResult.Success) "Receipt sent to printer" else "Print failed; payment remains saved") }
        }
    }
}
