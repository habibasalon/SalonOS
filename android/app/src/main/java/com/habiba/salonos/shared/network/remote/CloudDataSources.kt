package com.habiba.salonos.shared.network.remote

import com.habiba.salonos.shared.network.Result
import com.habiba.salonos.shared.network.models.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class InvoiceRemoteDataSource(private val client: SupabaseClient) {
    private val table = client.postgrest["invoices"]

    suspend fun getInvoices(branchId: String): Result<List<InvoiceDto>> = withContext(Dispatchers.IO) {
        try {
            val response = table.select { filter { eq("branch_id", branchId) } }.decodeList<InvoiceDto>()
            Result.Success(response)
        } catch (e: Exception) { Result.Error(e) }
    }

    suspend fun upsertInvoice(invoice: InvoiceDto): Result<InvoiceDto> = withContext(Dispatchers.IO) {
        try {
            val response = table.upsert(invoice) { select() }.decodeSingle<InvoiceDto>()
            Result.Success(response)
        } catch (e: Exception) { Result.Error(e) }
    }
}

class PaymentRemoteDataSource(private val client: SupabaseClient) {
    private val table = client.postgrest["payments"]

    suspend fun recordPayment(payment: PaymentDto): Result<PaymentDto> = withContext(Dispatchers.IO) {
        try {
            // Append-only operations
            val response = table.insert(payment) { select() }.decodeSingle<PaymentDto>()
            Result.Success(response)
        } catch (e: Exception) { Result.Error(e) }
    }
}

class AppointmentRemoteDataSource(private val client: SupabaseClient) {
    private val table = client.postgrest["appointments"]

    suspend fun getAppointments(branchId: String): Result<List<AppointmentDto>> = withContext(Dispatchers.IO) {
        try {
            val response = table.select { filter { eq("branch_id", branchId) } }.decodeList<AppointmentDto>()
            Result.Success(response)
        } catch (e: Exception) { Result.Error(e) }
    }

    suspend fun upsertAppointment(appointment: AppointmentDto): Result<AppointmentDto> = withContext(Dispatchers.IO) {
        try {
            val response = table.upsert(appointment) { select() }.decodeSingle<AppointmentDto>()
            Result.Success(response)
        } catch (e: Exception) { Result.Error(e) }
    }
}

class InventoryRemoteDataSource(private val client: SupabaseClient) {
    private val table = client.postgrest["inventory_movements"]

    suspend fun pushMovement(movement: InventoryMovementDto): Result<InventoryMovementDto> = withContext(Dispatchers.IO) {
        try {
            // Append-only ledger
            val response = table.insert(movement) { select() }.decodeSingle<InventoryMovementDto>()
            Result.Success(response)
        } catch (e: Exception) { Result.Error(e) }
    }
}

class AnalyticsRemoteDataSource(private val client: SupabaseClient) {
    // Analytics might call an Edge Function or RPC rather than direct table access
    suspend fun getDashboardStats(branchId: String): Result<AnalyticsDashboardDto> = withContext(Dispatchers.IO) {
        try {
            val response = client.postgrest.rpc("get_dashboard_stats", buildJsonObject { put("branch_id", branchId) })
                .decodeSingle<AnalyticsDashboardDto>()
            Result.Success(response)
        } catch (e: Exception) { Result.Error(e) }
    }
}
