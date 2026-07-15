package com.habiba.salonos.payments.domain.usecase

interface PaymentNumberGenerator {
    fun generatePaymentNumber(branchId: String): String
    fun generateRefundNumber(branchId: String): String
}
