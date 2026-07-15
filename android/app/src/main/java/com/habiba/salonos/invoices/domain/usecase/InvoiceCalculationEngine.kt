package com.habiba.salonos.invoices.domain.usecase

import com.habiba.salonos.invoices.domain.model.InvoiceAggregate
import com.habiba.salonos.invoices.domain.model.InvoiceDiscount
import com.habiba.salonos.invoices.domain.model.InvoiceTax
import com.habiba.salonos.invoices.domain.model.DiscountTarget
import com.habiba.salonos.invoices.domain.model.TaxTarget
import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.shared.domain.money.Currency

class InvoiceCalculationEngine {

    fun calculateTotals(aggregate: InvoiceAggregate, currency: Currency = Currency.USD): InvoiceAggregate {
        val invoice = aggregate.invoice
        val items = aggregate.items
        
        // 1. Subtotal (Sum of item line totals before invoice discounts/taxes)
        var subtotal = Money.zero(currency)
        for (item in items) {
            subtotal += item.lineTotal
        }

        // 2. Invoice Discounts
        var invoiceDiscountTotal = Money.zero(currency)
        for (discount in aggregate.discounts.filter { it.target == DiscountTarget.INVOICE }) {
            // For this simple engine, assuming value is an absolute money amount. 
            // In the future, this can handle "PERCENTAGE" by checking discount.type
            invoiceDiscountTotal += discount.value
        }

        // 3. Invoice Taxes
        var invoiceTaxTotal = Money.zero(currency)
        for (tax in aggregate.taxes.filter { it.target == TaxTarget.INVOICE }) {
            invoiceTaxTotal += tax.amount
        }

        // 4. Grand Total
        var grandTotal = subtotal - invoiceDiscountTotal + invoiceTaxTotal
        if (grandTotal.isNegative()) {
            grandTotal = Money.zero(currency) // Ensure grand total doesn't go below 0
        }

        // 5. Remaining Amount
        var remainingAmount = grandTotal - invoice.paidAmount
        if (remainingAmount.isNegative()) {
            remainingAmount = Money.zero(currency) // Overpayment handling, could also map to changeAmount
        }

        // Update Invoice with new totals
        val updatedInvoice = invoice.copy(
            subtotal = subtotal,
            discountTotal = invoiceDiscountTotal, // Only invoice-level here, item discounts are in item.lineTotal
            taxTotal = invoiceTaxTotal,           // Only invoice-level here, item taxes are in item.lineTotal
            grandTotal = grandTotal,
            remainingAmount = remainingAmount
        )

        return aggregate.copy(invoice = updatedInvoice)
    }
}
