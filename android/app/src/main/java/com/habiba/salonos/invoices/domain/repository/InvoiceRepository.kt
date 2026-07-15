package com.habiba.salonos.invoices.domain.repository

import com.habiba.salonos.invoices.domain.model.Invoice
import com.habiba.salonos.invoices.domain.model.InvoiceAggregate
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface InvoiceRepository {
    fun observeInvoice(id: UUID): Flow<InvoiceAggregate?>
    fun observeInvoicesForCustomer(customerId: UUID): Flow<List<InvoiceAggregate>>
    fun observeInvoicesForToday(): Flow<List<InvoiceAggregate>>
    
    suspend fun getInvoice(id: UUID): InvoiceAggregate?
    suspend fun saveInvoice(aggregate: InvoiceAggregate)
    suspend fun softDeleteInvoice(id: UUID)
    
    // Existing method
    suspend fun getPendingInvoicesCountForCustomer(customerId: UUID): Int
}
