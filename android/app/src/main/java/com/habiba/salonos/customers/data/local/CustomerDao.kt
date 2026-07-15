package com.habiba.salonos.customers.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime
import java.util.UUID

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers WHERE status != 'Deleted' ORDER BY firstName ASC, lastName ASC")
    fun observeAll(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE id = :id AND status != 'Deleted'")
    fun observeById(id: UUID): Flow<CustomerEntity?>

    @Query("""
        SELECT * FROM customers 
        WHERE status != 'Deleted' 
        AND (
            firstName LIKE '%' || :query || '%' 
            OR lastName LIKE '%' || :query || '%'
            OR phone LIKE '%' || :query || '%'
            OR email LIKE '%' || :query || '%'
            OR notes LIKE '%' || :query || '%'
            OR referralSource LIKE '%' || :query || '%'
        )
        ORDER BY firstName ASC, lastName ASC
    """)
    fun search(query: String): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE syncState = 'PENDING'")
    fun pendingSync(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE id = :id")
    fun getById(id: UUID): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insert(customer: CustomerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertFromRemote(customer: CustomerEntity)

    @Update
    fun update(customer: CustomerEntity)

    @Query("UPDATE customers SET status = 'Deleted', deletedAt = :deletedAt, syncState = 'PENDING' WHERE id = :id")
    fun softDelete(id: UUID, deletedAt: LocalDateTime)

    @Query("SELECT COUNT(*) FROM customers WHERE status != 'Deleted'")
    fun count(): Int
}
