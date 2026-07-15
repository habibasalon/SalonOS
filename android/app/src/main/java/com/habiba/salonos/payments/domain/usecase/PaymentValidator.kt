package com.habiba.salonos.payments.domain.usecase

import com.habiba.salonos.payments.domain.model.PaymentMethod
import com.habiba.salonos.payments.domain.model.PaymentSplit
import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.shared.domain.money.MoneyMath

class PaymentValidator {

    fun validatePaymentSplits(splits: List<PaymentSplit>, expectedTotal: Money): ValidationResult {
        if (splits.isEmpty()) {
            return ValidationResult.Error("Payment must have at least one split")
        }

        val currency = expectedTotal.currency
        val totalAmount = try {
            MoneyMath.sum(splits.map { it.amount }, currency)
        } catch (e: IllegalArgumentException) {
            return ValidationResult.Error(e.message ?: "Currency mismatch in payment splits")
        }
        
        if (!totalAmount.isPositive()) {
            return ValidationResult.Error("Total payment amount must be greater than zero")
        }

        if (totalAmount != expectedTotal) {
            return ValidationResult.Error("Sum of payment splits ($totalAmount) does not match expected total ($expectedTotal)")
        }

        splits.forEach { split ->
            if (!split.amount.isPositive()) {
                return ValidationResult.Error("Split amount for method ${split.method} must be greater than zero")
            }
            if (split.method == PaymentMethod.CARD && split.referenceNumber.isNullOrBlank()) {
                // Warning or strict error depending on business rules, usually reference is needed for card
            }
        }

        return ValidationResult.Success
    }

    sealed class ValidationResult {
        object Success : ValidationResult()
        data class Error(val message: String) : ValidationResult()
    }
}
