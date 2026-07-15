package com.habiba.salonos.shared.network.models

import kotlinx.serialization.Serializable

@Serializable
data class CustomerDto(
    val id: String,
    val organization_id: String,
    val name: String,
    val phone: String? = null
)

@Serializable
data class InvoiceDto(
    val id: String,
    val branch_id: String,
    val invoice_number: String,
    val status: String,
    val grand_total_minor: Long,
    val currency: String
)

@Serializable
data class PaymentDto(
    val id: String,
    val invoice_id: String,
    val amount_minor: Long,
    val currency: String,
    val method: String
)

@Serializable
data class AppointmentDto(
    val id: String,
    val branch_id: String,
    val customer_id: String,
    val start_time: String,
    val status: String
)

@Serializable
data class InventoryMovementDto(
    val id: String,
    val branch_id: String,
    val product_id: String,
    val quantity: Int,
    val type: String
)

@Serializable
data class AnalyticsDashboardDto(
    val total_revenue_minor: Long,
    val currency: String,
    val total_appointments: Int
)
