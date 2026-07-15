package com.habiba.salonos.payments.domain.repository

import com.habiba.salonos.payments.domain.model.PaymentAggregate
import com.habiba.salonos.invoices.domain.model.InvoiceStatus
import com.habiba.salonos.shared.domain.money.Money
import kotlinx.coroutines.flow.Flow

interface PaymentRepository {
    suspend fun savePayment(aggregate: PaymentAggregate)
    suspend fun postPayment(aggregate: PaymentAggregate, invoiceUpdate: InvoicePaymentUpdate)
    fun observePayment(paymentId: String): Flow<PaymentAggregate?>
}

data class InvoicePaymentUpdate(
    val invoiceId: java.util.UUID,
    val paidAmount: Money,
    val remainingAmount: Money,
    val status: InvoiceStatus,
)
