package com.habiba.salonos.payments.sync

import com.habiba.salonos.payments.domain.model.PaymentAggregate
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.serializer.CanonicalSyncPayload
import com.habiba.salonos.sync.serializer.putNullable
import com.habiba.salonos.sync.serializer.putNullableLong
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object PaymentSyncPayloads {
    fun aggregatePayload(
        aggregate: PaymentAggregate,
        operation: SyncOperation,
        organizationId: String,
        entityVersion: Long
    ): String {
        val payment = aggregate.payment
        return CanonicalSyncPayload.encode(
            entityType = SyncEntityType.PAYMENT,
            entityId = payment.id,
            operation = operation,
            entityVersion = entityVersion,
            organizationId = organizationId,
            branchId = payment.branchId,
            updatedAt = payment.updatedAt.toString(),
            deletedAt = payment.deletedAt?.toString(),
            data = buildJsonObject {
                put("aggregateId", payment.id)
                putNullable("invoiceId", payment.invoiceId)
                put("paymentId", payment.id)
                put("paymentNumber", payment.paymentNumber)
                putNullable("customerId", payment.customerId)
                put("totalAmountMinor", payment.totalAmount.amountMinor)
                put("totalMinor", payment.totalAmount.amountMinor)
                put("currency", payment.currency.code)
                put("exchangeRateBasisPoints", payment.exchangeRateBasisPoints)
                put("receivedAt", payment.receivedAt)
                putNullable("notes", payment.notes)
                put("status", payment.status.name)
                putNullable("receiptId", payment.receiptId)
                putNullableLong("tipAmountMinor", payment.tipAmount?.amountMinor)
                putNullableLong("serviceChargeMinor", payment.serviceCharge?.amountMinor)
                putNullableLong("cashbackMinor", payment.cashback?.amountMinor)
                putNullableLong("exchangeFeeMinor", payment.exchangeFee?.amountMinor)
                putNullable("promotionId", payment.promotionId)
                putNullable("couponId", payment.couponId)
                putNullable("membershipId", payment.membershipId)
                putNullable("loyaltyTransactionId", payment.loyaltyTransactionId)
                putNullable("offlineTransactionId", payment.offlineTransactionId)
                putNullable("reconciliationBatchId", payment.reconciliationBatchId)
                putNullableLong("bankSettlementDate", payment.bankSettlementDate)
                put("createdAt", payment.createdAt)
                put("updatedAt", payment.updatedAt)
                putNullableLong("deletedAt", payment.deletedAt)
                put("createdBy", payment.createdBy)
                put("updatedBy", payment.updatedBy)
                putNullable("approvedBy", payment.approvedBy)
                put("deviceId", payment.deviceId)
                put("splits", buildJsonArray {
                    aggregate.splits.forEach { split ->
                        add(buildJsonObject {
                            put("id", split.id)
                            put("paymentId", split.paymentId)
                            put("method", split.method.name)
                            put("amountMinor", split.amount.amountMinor)
                            put("currency", split.amount.currency.code)
                            putNullable("referenceNumber", split.referenceNumber)
                            putNullable("approvalCode", split.approvalCode)
                            putNullable("gatewayResponse", split.gatewayResponse)
                            putNullable("terminalId", split.terminalId)
                            putNullable("paymentGateway", split.paymentGateway)
                            putNullable("gatewayTransactionId", split.gatewayTransactionId)
                        })
                    }
                })
                put("history", buildJsonArray {
                    aggregate.history.forEach { event ->
                        add(buildJsonObject {
                            put("id", event.id)
                            put("paymentId", event.paymentId)
                            put("fieldName", event.fieldName)
                            putNullable("oldValue", event.oldValue)
                            putNullable("newValue", event.newValue)
                            put("timestamp", event.timestamp)
                            put("changedBy", event.changedBy)
                            put("deviceId", event.deviceId)
                        })
                    }
                })
                put("transactionLedger", buildJsonArray {
                    aggregate.transactionLedger.forEach { row ->
                        add(buildJsonObject {
                            put("id", row.id)
                            put("branchId", row.branchId)
                            put("entityType", row.entityType.name)
                            put("entityId", row.entityId)
                            put("type", row.type.name)
                            put("amountMinor", row.amount.amountMinor)
                            put("currency", row.amount.currency.code)
                            put("createdAt", row.createdAt)
                            put("createdBy", row.createdBy)
                            put("deviceId", row.deviceId)
                        })
                    }
                })
            }
        )
    }
}
