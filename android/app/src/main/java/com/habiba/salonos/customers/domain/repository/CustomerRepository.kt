package com.habiba.salonos.customers.domain.repository

import com.habiba.salonos.customers.domain.Customer
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface CustomerRepository {
    fun observeAll(): Flow<List<Customer>>
    fun observeById(id: UUID): Flow<Customer?>
    fun search(query: String): Flow<List<Customer>>
    fun pendingSync(): Flow<List<Customer>>
    
    suspend fun insert(customer: Customer)
    suspend fun update(customer: Customer)
    suspend fun softDelete(id: UUID)
    suspend fun count(): Int
}
