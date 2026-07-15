package com.habiba.salonos.payments.domain.model

enum class PaymentStatus {
    PENDING,
    AUTHORIZED,
    CAPTURED,
    FAILED,
    REFUNDED,
    VOIDED
}

enum class PaymentMethod {
    CASH,
    CARD,
    BANK_TRANSFER,
    JAZZCASH,
    EASYPAISA,
    GIFT_CARD,
    STORE_CREDIT,
    ADVANCE_BALANCE
}

enum class TransactionType {
    CREDIT,
    DEBIT
}

enum class EntityType {
    PAYMENT,
    REFUND,
    ADJUSTMENT
}

enum class CustomerBalanceType {
    ADVANCE_DEPOSIT,
    LOYALTY_ADJUSTMENT,
    MANUAL_CREDIT,
    STORE_CREDIT,
    PROMOTIONAL_CREDIT,
    REFUND_CREDIT
}

enum class CashDrawerStatus {
    OPEN,
    CLOSED
}
