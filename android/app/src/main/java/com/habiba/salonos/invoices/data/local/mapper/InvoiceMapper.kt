package com.habiba.salonos.invoices.data.local.mapper

import com.habiba.salonos.invoices.data.local.entity.InvoiceDiscountEntity
import com.habiba.salonos.invoices.data.local.entity.InvoiceEntity
import com.habiba.salonos.invoices.data.local.entity.InvoiceHistoryEntity
import com.habiba.salonos.invoices.data.local.entity.InvoiceItemEntity
import com.habiba.salonos.invoices.data.local.entity.InvoiceTaxEntity
import com.habiba.salonos.invoices.domain.model.Invoice
import com.habiba.salonos.invoices.domain.model.InvoiceAggregate
import com.habiba.salonos.invoices.domain.model.InvoiceDiscount
import com.habiba.salonos.invoices.domain.model.InvoiceHistory
import com.habiba.salonos.invoices.domain.model.InvoiceItem
import com.habiba.salonos.invoices.domain.model.InvoiceTax
import com.habiba.salonos.shared.domain.money.Currency
import com.habiba.salonos.shared.domain.money.Money

fun InvoiceEntity.toDomainModel(): Invoice = Invoice(
    id = id,
    invoiceNumber = invoiceNumber,
    branchId = branchId,
    customerId = customerId,
    appointmentId = appointmentId,
    employeeId = employeeId,
    status = status,
    subtotal = Money.fromDecimalString(subtotalAmount, Currency.valueOf(subtotalCurrency)),
    discountTotal = Money.fromDecimalString(discountTotalAmount, Currency.valueOf(discountTotalCurrency)),
    taxTotal = Money.fromDecimalString(taxTotalAmount, Currency.valueOf(taxTotalCurrency)),
    grandTotal = Money.fromDecimalString(grandTotalAmount, Currency.valueOf(grandTotalCurrency)),
    paidAmount = Money.fromDecimalString(paidAmountAmount, Currency.valueOf(paidAmountCurrency)),
    remainingAmount = Money.fromDecimalString(remainingAmountAmount, Currency.valueOf(remainingAmountCurrency)),
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    createdBy = createdBy,
    updatedBy = updatedBy,
    syncState = syncState,
    notes = notes,
    packageId = packageId,
    giftCardId = giftCardId,
    couponId = couponId,
    membershipId = membershipId,
    loyaltyPointsUsed = loyaltyPointsUsed,
    loyaltyPointsEarned = loyaltyPointsEarned,
    salesChannel = salesChannel,
    deviceId = deviceId,
    cashierId = cashierId
)

fun Invoice.toEntity(): InvoiceEntity = InvoiceEntity(
    id = id,
    invoiceNumber = invoiceNumber,
    branchId = branchId,
    customerId = customerId,
    appointmentId = appointmentId,
    employeeId = employeeId,
    status = status,
    subtotalAmount = subtotal.amount.toPlainString(),
    subtotalCurrency = subtotal.currency.name,
    discountTotalAmount = discountTotal.amount.toPlainString(),
    discountTotalCurrency = discountTotal.currency.name,
    taxTotalAmount = taxTotal.amount.toPlainString(),
    taxTotalCurrency = taxTotal.currency.name,
    grandTotalAmount = grandTotal.amount.toPlainString(),
    grandTotalCurrency = grandTotal.currency.name,
    paidAmountAmount = paidAmount.amount.toPlainString(),
    paidAmountCurrency = paidAmount.currency.name,
    remainingAmountAmount = remainingAmount.amount.toPlainString(),
    remainingAmountCurrency = remainingAmount.currency.name,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    createdBy = createdBy,
    updatedBy = updatedBy,
    syncState = syncState,
    notes = notes,
    packageId = packageId,
    giftCardId = giftCardId,
    couponId = couponId,
    membershipId = membershipId,
    loyaltyPointsUsed = loyaltyPointsUsed,
    loyaltyPointsEarned = loyaltyPointsEarned,
    salesChannel = salesChannel,
    deviceId = deviceId,
    cashierId = cashierId
)

fun InvoiceItemEntity.toDomainModel(): InvoiceItem = InvoiceItem(
    id = id,
    invoiceId = invoiceId,
    type = type,
    referenceId = referenceId,
    name = name,
    quantity = quantity,
    unitPrice = Money.fromDecimalString(unitPriceAmount, Currency.valueOf(unitPriceCurrency)),
    discount = Money.fromDecimalString(discountAmount, Currency.valueOf(discountCurrency)),
    tax = Money.fromDecimalString(taxAmount, Currency.valueOf(taxCurrency)),
    lineTotal = Money.fromDecimalString(lineTotalAmount, Currency.valueOf(lineTotalCurrency)),
    employeeId = employeeId,
    duration = duration,
    notes = notes
)

fun InvoiceItem.toEntity(): InvoiceItemEntity = InvoiceItemEntity(
    id = id,
    invoiceId = invoiceId,
    type = type,
    referenceId = referenceId,
    name = name,
    quantity = quantity,
    unitPriceAmount = unitPrice.amount.toPlainString(),
    unitPriceCurrency = unitPrice.currency.name,
    discountAmount = discount.amount.toPlainString(),
    discountCurrency = discount.currency.name,
    taxAmount = tax.amount.toPlainString(),
    taxCurrency = tax.currency.name,
    lineTotalAmount = lineTotal.amount.toPlainString(),
    lineTotalCurrency = lineTotal.currency.name,
    employeeId = employeeId,
    duration = duration,
    notes = notes
)

fun InvoiceDiscountEntity.toDomainModel(): InvoiceDiscount = InvoiceDiscount(
    id = id,
    target = target,
    invoiceId = invoiceId,
    itemId = itemId,
    type = type,
    value = Money.fromDecimalString(valueAmount, Currency.valueOf(valueCurrency)),
    reason = reason,
    createdBy = createdBy
)

fun InvoiceDiscount.toEntity(): InvoiceDiscountEntity = InvoiceDiscountEntity(
    id = id,
    target = target,
    invoiceId = invoiceId,
    itemId = itemId,
    type = type,
    valueAmount = value.amount.toPlainString(),
    valueCurrency = value.currency.name,
    reason = reason,
    createdBy = createdBy
)

fun InvoiceTaxEntity.toDomainModel(): InvoiceTax = InvoiceTax(
    id = id,
    target = target,
    invoiceId = invoiceId,
    itemId = itemId,
    name = name,
    rateBasisPoints = rateBasisPoints,
    amount = Money.fromDecimalString(amountAmount, Currency.valueOf(amountCurrency))
)

fun InvoiceTax.toEntity(): InvoiceTaxEntity = InvoiceTaxEntity(
    id = id,
    target = target,
    invoiceId = invoiceId,
    itemId = itemId,
    name = name,
    rateBasisPoints = rateBasisPoints,
    amountAmount = amount.amount.toPlainString(),
    amountCurrency = amount.currency.name
)

fun InvoiceHistoryEntity.toDomainModel(): InvoiceHistory = InvoiceHistory(
    id = id,
    invoiceId = invoiceId,
    fieldChanged = fieldChanged,
    oldValue = oldValue,
    newValue = newValue,
    changedBy = changedBy,
    timestamp = timestamp
)

fun InvoiceHistory.toEntity(): InvoiceHistoryEntity = InvoiceHistoryEntity(
    id = id,
    invoiceId = invoiceId,
    fieldChanged = fieldChanged,
    oldValue = oldValue,
    newValue = newValue,
    changedBy = changedBy,
    timestamp = timestamp
)
