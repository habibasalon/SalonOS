package com.habiba.salonos.payments.domain.repository

import java.util.UUID

interface ReceiptRepository {
    // Placeholder for future receipt integration
    suspend fun getRecentReceiptIdsForCustomer(customerId: UUID, limit: Int): List<String>
}
