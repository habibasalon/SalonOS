package com.habiba.salonos.customers.mapper

import com.habiba.salonos.customers.data.local.CustomerEntity
import com.habiba.salonos.customers.domain.Customer
import com.habiba.salonos.customers.domain.CustomerStatus
import com.habiba.salonos.shared.domain.money.CurrencyCode
import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.serializer.SyncPayloadSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.util.UUID

class CustomerMapperTest {

    @Test
    fun `toDomain maps entity to domain correctly`() {
        val id = UUID.randomUUID()
        val branchId = UUID.randomUUID()
        val now = LocalDateTime.now()

        val entity = customerEntity(id, branchId, now)

        val domain = entity.toDomain()

        assertEquals(id, domain.id)
        assertEquals(branchId, domain.branchId)
        assertEquals("John", domain.firstName)
        assertEquals("Doe", domain.lastName)
        assertEquals("1234567890", domain.phone)
        assertEquals("john@example.com", domain.email)
        assertEquals(100, domain.loyaltyPoints)
        assertEquals(Money.local(250), domain.totalSpent)
        assertEquals(SyncStatus.SUCCESS, domain.syncState)
        assertEquals("John Doe", domain.fullName)
    }

    @Test
    fun `customer sync payload contains envelope entityId`() {
        val id = UUID.randomUUID()
        val payload = SyncPayloadSerializer().serializeCustomer(
            customer = customerEntity(id, UUID.randomUUID(), LocalDateTime.now()),
            operation = SyncOperation.CREATE,
            organizationId = "org",
            entityVersion = 1
        )
        val parsed = Json.parseToJsonElement(payload) as JsonObject

        assertEquals(id.toString(), parsed.stringValue("entityId"))
        assertEquals("CUSTOMER", parsed.stringValue("entityType"))
        assertEquals("UPSERT", parsed.stringValue("operation"))
        assertEquals("John", (parsed["data"] as JsonObject).stringValue("firstName"))
    }

    private fun customerEntity(id: UUID, branchId: UUID, now: LocalDateTime): CustomerEntity = CustomerEntity(
        id = id,
        branchId = branchId,
        firstName = "John",
        lastName = "Doe",
        phone = "1234567890",
        alternatePhone = null,
        email = "john@example.com",
        gender = "Male",
        birthday = null,
        anniversary = null,
        address = "123 Main St",
        city = "New York",
        notes = "Test notes",
        referralSource = "Google",
        preferredStaffId = null,
        preferredLanguage = "English",
        loyaltyPoints = 100,
        totalVisits = 5,
        totalSpentMinor = 250,
        totalSpentCurrency = CurrencyCode.PKR.name,
        lastVisit = now,
        status = CustomerStatus.Active,
        syncState = SyncStatus.SUCCESS,
        createdAt = now,
        updatedAt = now,
        deletedAt = null
    )
}

private fun JsonObject.stringValue(name: String): String? = (this[name] as? JsonPrimitive)?.contentOrNull
