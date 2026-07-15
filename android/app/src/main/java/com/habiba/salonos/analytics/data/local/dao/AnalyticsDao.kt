package com.habiba.salonos.analytics.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.habiba.salonos.analytics.domain.model.AppointmentAnalyticsRow
import com.habiba.salonos.analytics.domain.model.CashDrawerAnalyticsRow
import com.habiba.salonos.analytics.domain.model.CustomerAnalyticsRow
import com.habiba.salonos.analytics.domain.model.InvoiceAnalyticsRow
import com.habiba.salonos.analytics.domain.model.InvoiceItemAnalyticsRow
import com.habiba.salonos.analytics.domain.model.LowStockAnalyticsRow
import com.habiba.salonos.analytics.domain.model.PaymentAnalyticsRow
import com.habiba.salonos.analytics.domain.model.PaymentMethodAnalyticsRow
import com.habiba.salonos.analytics.domain.model.RefundAnalyticsRow
import com.habiba.salonos.analytics.domain.model.StockMovementAnalyticsRow

@Dao
@JvmSuppressWildcards
interface AnalyticsDao {
    @Query(
        """
        SELECT
            id AS id,
            status AS status,
            customerId AS customerId,
            employeeId AS employeeId,
            subtotalAmount AS subtotalAmount,
            discountTotalAmount AS discountTotalAmount,
            taxTotalAmount AS taxTotalAmount,
            grandTotalAmount AS grandTotalAmount,
            paidAmountAmount AS paidAmountAmount,
            remainingAmountAmount AS remainingAmountAmount,
            grandTotalCurrency AS currency,
            createdAt AS createdAt
        FROM invoices
        WHERE createdAt >= :startIso
        AND createdAt < :endIso
        AND "DeletedAt" IS NULL
        """
    )
    suspend fun invoicesInRange(startIso: String, endIso: String): List<InvoiceAnalyticsRow>

    @Query(
        """
        SELECT
            id AS id,
            totalAmountMinor AS totalAmountMinor,
            currency AS currency,
            receivedAt AS receivedAt,
            status AS status
        FROM payments
        WHERE receivedAt >= :startMillis
        AND receivedAt < :endMillis
        AND "DeletedAt" IS NULL
        """
    )
    suspend fun paymentsInRange(startMillis: Long, endMillis: Long): List<PaymentAnalyticsRow>

    @Query(
        """
        SELECT
            s.paymentId AS paymentId,
            s.method AS method,
            s.amountMinor AS amountMinor,
            s.currency AS currency
        FROM payment_splits s
        INNER JOIN payments p ON p.id = s.paymentId
        WHERE p.receivedAt >= :startMillis
        AND p.receivedAt < :endMillis
        AND p.status = 'CAPTURED'
        AND p."DeletedAt" IS NULL
        """
    )
    suspend fun paymentMethodsInRange(startMillis: Long, endMillis: Long): List<PaymentMethodAnalyticsRow>

    @Query(
        """
        SELECT
            id AS id,
            totalAmountMinor AS totalAmountMinor,
            currency AS currency,
            status AS status,
            createdAt AS createdAt
        FROM refunds
        WHERE createdAt >= :startMillis
        AND createdAt < :endMillis
        """
    )
    suspend fun refundsInRange(startMillis: Long, endMillis: Long): List<RefundAnalyticsRow>

    @Query(
        """
        SELECT
            id AS id,
            status AS status,
            source AS source,
            employeeId AS employeeId,
            customerId AS customerId,
            date AS date,
            startTime AS startTime,
            durationMinutes AS durationMinutes,
            isWalkIn AS isWalkIn
        FROM appointments
        WHERE date >= :startDate
        AND date < :endDate
        AND "DeletedAt" IS NULL
        """
    )
    suspend fun appointmentsInRange(startDate: String, endDate: String): List<AppointmentAnalyticsRow>

    @Query(
        """
        SELECT
            id AS id,
            TRIM(firstName || ' ' || lastName) AS name,
            createdAt AS createdAt,
            birthday AS birthday,
            totalVisits AS totalVisits,
            totalSpentMinor AS totalSpentMinor,
            totalSpentCurrency AS totalSpentCurrency
        FROM customers
        WHERE "DeletedAt" IS NULL
        """
    )
    suspend fun activeCustomers(): List<CustomerAnalyticsRow>

    @Query(
        """
        SELECT
            id AS id,
            TRIM(firstName || ' ' || lastName) AS name,
            createdAt AS createdAt,
            birthday AS birthday,
            totalVisits AS totalVisits,
            totalSpentMinor AS totalSpentMinor,
            totalSpentCurrency AS totalSpentCurrency
        FROM customers
        WHERE createdAt >= :startIso
        AND createdAt < :endIso
        AND "DeletedAt" IS NULL
        """
    )
    suspend fun customersCreatedInRange(startIso: String, endIso: String): List<CustomerAnalyticsRow>

    @Query(
        """
        SELECT
            ii.referenceId AS referenceId,
            ii.name AS name,
            ii.type AS type,
            ii.employeeId AS employeeId,
            ii.quantity AS quantity,
            ii.lineTotalAmount AS lineTotalAmount,
            ii.lineTotalCurrency AS currency
        FROM invoice_items ii
        INNER JOIN invoices i ON i.id = ii.invoiceId
        WHERE i.createdAt >= :startIso
        AND i.createdAt < :endIso
        AND i.status NOT IN ('VOID', 'CANCELLED')
        AND i."DeletedAt" IS NULL
        """
    )
    suspend fun invoiceItemsInRange(startIso: String, endIso: String): List<InvoiceItemAnalyticsRow>

    @Query(
        """
        SELECT
            id AS itemId,
            name AS itemName,
            stockQuantity AS stockQuantity,
            lowStockThreshold AS lowStockThreshold
        FROM catalog_items
        WHERE type = 'PRODUCT'
        AND trackInventory = 1
        AND lowStockThreshold IS NOT NULL
        AND stockQuantity <= lowStockThreshold
        AND status = 'ACTIVE'
        AND "DeletedAt" IS NULL
        ORDER BY stockQuantity ASC, name ASC
        """
    )
    suspend fun lowStockItems(): List<LowStockAnalyticsRow>

    @Query(
        """
        SELECT
            id AS itemId,
            name AS itemName,
            stockQuantity AS stockQuantity,
            lowStockThreshold AS lowStockThreshold
        FROM catalog_items
        WHERE type = 'PRODUCT'
        AND trackInventory = 1
        AND stockQuantity <= 0
        AND status = 'ACTIVE'
        AND "DeletedAt" IS NULL
        ORDER BY name ASC
        """
    )
    suspend fun outOfStockItems(): List<LowStockAnalyticsRow>

    @Query("SELECT COUNT(*) FROM catalog_items WHERE type = 'PRODUCT' AND status = 'ACTIVE' AND \"DeletedAt\" IS NULL")
    suspend fun activeProductCount(): Int

    @Query(
        """
        SELECT
            movementType AS movementType,
            quantity AS quantity,
            unitCostMinor AS unitCostMinor,
            unitCostCurrency AS unitCostCurrency,
            createdAt AS createdAt
        FROM stock_movements
        WHERE createdAt >= :startIso
        AND createdAt < :endIso
        """
    )
    suspend fun stockMovementsInRange(startIso: String, endIso: String): List<StockMovementAnalyticsRow>

    @Query(
        """
        SELECT
            id AS sessionId,
            branchId AS branchId,
            openedAt AS openedAt,
            closedAt AS closedAt,
            openingBalanceMinor AS openingBalanceMinor,
            currency AS currency
        FROM cash_drawer_sessions
        WHERE id = :sessionId
        LIMIT 1
        """
    )
    suspend fun cashDrawerSession(sessionId: String): CashDrawerAnalyticsRow?

    @Query(
        """
        SELECT
            s.paymentId AS paymentId,
            s.method AS method,
            s.amountMinor AS amountMinor,
            s.currency AS currency
        FROM payment_splits s
        INNER JOIN payments p ON p.id = s.paymentId
        WHERE p.branchId = :branchId
        AND p.receivedAt >= :startMillis
        AND p.receivedAt < :endMillis
        AND p.status = 'CAPTURED'
        AND p."DeletedAt" IS NULL
        """
    )
    suspend fun paymentMethodsForDrawer(branchId: String, startMillis: Long, endMillis: Long): List<PaymentMethodAnalyticsRow>

    @Query(
        """
        SELECT
            id AS id,
            totalAmountMinor AS totalAmountMinor,
            currency AS currency,
            status AS status,
            createdAt AS createdAt
        FROM refunds
        WHERE branchId = :branchId
        AND createdAt >= :startMillis
        AND createdAt < :endMillis
        """
    )
    suspend fun refundsForDrawer(branchId: String, startMillis: Long, endMillis: Long): List<RefundAnalyticsRow>
}
