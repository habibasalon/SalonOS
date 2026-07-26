package com.habiba.salonos.invoices.sync

import com.habiba.salonos.invoices.domain.model.InvoiceAggregate
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.serializer.CanonicalSyncPayload
import com.habiba.salonos.sync.serializer.putNullable
import com.habiba.salonos.sync.serializer.putNullableInt
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object InvoiceSyncPayloads {
    fun aggregatePayload(
        aggregate: InvoiceAggregate,
        operation: SyncOperation,
        organizationId: String,
        entityVersion: Long
    ): String {
        val invoice = aggregate.invoice
        return CanonicalSyncPayload.encode(
            entityType = SyncEntityType.INVOICE,
            entityId = invoice.id.toString(),
            operation = operation,
            entityVersion = entityVersion,
            organizationId = organizationId,
            branchId = invoice.branchId.toString(),
            updatedAt = invoice.updatedAt.toString(),
            deletedAt = invoice.deletedAt?.toString(),
            data = buildJsonObject {
                put("invoiceNumber", invoice.invoiceNumber)
                putNullable("customerId", invoice.customerId?.toString())
                putNullable("appointmentId", invoice.appointmentId?.toString())
                put("employeeId", invoice.employeeId.toString())
                put("status", invoice.status.name)
                put("subtotalMinor", invoice.subtotal.amountMinor)
                put("discountTotalMinor", invoice.discountTotal.amountMinor)
                put("taxTotalMinor", invoice.taxTotal.amountMinor)
                put("grandTotalMinor", invoice.grandTotal.amountMinor)
                put("paidAmountMinor", invoice.paidAmount.amountMinor)
                put("remainingAmountMinor", invoice.remainingAmount.amountMinor)
                put("currency", invoice.grandTotal.currency.code)
                putNullable("notes", invoice.notes)
                putNullable("packageId", invoice.packageId?.toString())
                putNullable("giftCardId", invoice.giftCardId?.toString())
                putNullable("couponId", invoice.couponId?.toString())
                putNullable("membershipId", invoice.membershipId?.toString())
                putNullableInt("loyaltyPointsUsed", invoice.loyaltyPointsUsed)
                putNullableInt("loyaltyPointsEarned", invoice.loyaltyPointsEarned)
                putNullable("salesChannel", invoice.salesChannel)
                putNullable("deviceId", invoice.deviceId)
                putNullable("cashierId", invoice.cashierId?.toString())
                put("createdBy", invoice.createdBy.toString())
                put("updatedBy", invoice.updatedBy.toString())
                put("createdAt", invoice.createdAt.toString())
                put("items", buildJsonArray {
                    aggregate.items.forEach { item ->
                        add(buildJsonObject {
                            put("id", item.id.toString())
                            put("type", item.type.name)
                            put("referenceId", item.referenceId.toString())
                            put("name", item.name)
                            put("quantity", item.quantity)
                            put("unitPriceMinor", item.unitPrice.amountMinor)
                            put("discountMinor", item.discount.amountMinor)
                            put("taxMinor", item.tax.amountMinor)
                            put("lineTotalMinor", item.lineTotal.amountMinor)
                            put("currency", item.lineTotal.currency.code)
                            putNullable("employeeId", item.employeeId?.toString())
                            putNullableInt("durationMinutes", item.duration)
                            putNullable("notes", item.notes)
                        })
                    }
                })
                put("history", buildJsonArray {
                    aggregate.history.forEach { event ->
                        add(buildJsonObject {
                            put("id", event.id.toString())
                            put("fieldChanged", event.fieldChanged)
                            putNullable("oldValue", event.oldValue)
                            putNullable("newValue", event.newValue)
                            put("changedBy", event.changedBy.toString())
                            put("timestamp", event.timestamp.toString())
                        })
                    }
                })
            }
        )
    }
}
