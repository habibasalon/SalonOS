package com.habiba.salonos.invoices.presentation.edit

import androidx.lifecycle.ViewModel
import com.habiba.salonos.invoices.domain.repository.InvoiceRepository
import com.habiba.salonos.invoices.domain.usecase.InvoiceCalculationEngine

class EditInvoiceViewModel(
    private val invoiceRepository: InvoiceRepository,
    private val calculationEngine: InvoiceCalculationEngine
) : ViewModel() {
    // Logic for editing an invoice
}
