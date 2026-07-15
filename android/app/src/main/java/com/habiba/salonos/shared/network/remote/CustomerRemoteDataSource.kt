package com.habiba.salonos.shared.network.remote

import com.habiba.salonos.shared.network.Result
import com.habiba.salonos.shared.network.models.CustomerDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CustomerRemoteDataSource(
    private val client: SupabaseClient
) {
    private val table = client.postgrest["customers"]

    suspend fun getCustomers(organizationId: String): Result<List<CustomerDto>> = withContext(Dispatchers.IO) {
        try {
            val response = table.select {
                filter {
                    eq("organization_id", organizationId)
                }
            }.decodeList<CustomerDto>()
            Result.Success(response)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun createCustomer(customer: CustomerDto): Result<CustomerDto> = withContext(Dispatchers.IO) {
        try {
            val response = table.insert(customer) {
                select()
            }.decodeSingle<CustomerDto>()
            Result.Success(response)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun updateCustomer(id: String, customer: CustomerDto): Result<CustomerDto> = withContext(Dispatchers.IO) {
        try {
            val response = table.update(customer) {
                filter { eq("id", id) }
                select()
            }.decodeSingle<CustomerDto>()
            Result.Success(response)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun deleteCustomer(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            table.delete {
                filter { eq("id", id) }
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
