package com.habiba.salonos.payments.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.habiba.salonos.payments.data.local.entity.CashDrawerSessionEntity
import com.habiba.salonos.payments.data.local.entity.CustomerBalanceLedgerEntity
import com.habiba.salonos.payments.data.local.entity.PaymentEntity
import com.habiba.salonos.payments.data.local.entity.PaymentHistoryEntity
import com.habiba.salonos.payments.data.local.entity.PaymentSplitEntity
import com.habiba.salonos.payments.data.local.entity.RefundEntity
import com.habiba.salonos.payments.data.local.entity.RefundItemEntity
import com.habiba.salonos.payments.data.local.entity.TransactionLedgerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertPayment(payment: PaymentEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertPaymentFromRemote(payment: PaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertPaymentSplits(splits: List<PaymentSplitEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertPaymentSplitsFromRemote(splits: List<PaymentSplitEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertPaymentHistory(history: PaymentHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertPaymentHistoryFromRemote(history: List<PaymentHistoryEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertCustomerBalanceLedger(ledger: CustomerBalanceLedgerEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertRefund(refund: RefundEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertRefundItems(items: List<RefundItemEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertCashDrawerSession(session: CashDrawerSessionEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertTransactionLedger(ledger: TransactionLedgerEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertTransactionLedgerFromRemote(ledger: List<TransactionLedgerEntity>)

    @Query("SELECT * FROM payments WHERE id = :paymentId")
    fun observePayment(paymentId: String): Flow<PaymentEntity?>

    @Query("SELECT * FROM payment_splits WHERE paymentId = :paymentId")
    fun observePaymentSplits(paymentId: String): Flow<List<PaymentSplitEntity>>

    @Query("SELECT * FROM refunds WHERE paymentId = :paymentId")
    fun observeRefundsForPayment(paymentId: String): Flow<List<RefundEntity>>

    @Query("SELECT * FROM refund_items WHERE refundId = :refundId")
    fun observeRefundItems(refundId: String): Flow<List<RefundItemEntity>>

    @Query("SELECT * FROM payment_history WHERE paymentId = :paymentId ORDER BY timestamp DESC")
    fun observePaymentHistory(paymentId: String): Flow<List<PaymentHistoryEntity>>

    @Transaction
    fun processPaymentWithSplitsAndHistory(
        payment: PaymentEntity,
        splits: List<PaymentSplitEntity>,
        history: PaymentHistoryEntity,
        transactionLedger: TransactionLedgerEntity
    ) {
        insertPayment(payment)
        insertPaymentSplits(splits)
        insertPaymentHistory(history)
        insertTransactionLedger(transactionLedger)
    }

    @Transaction
    fun postPayment(
        payment: PaymentEntity,
        splits: List<PaymentSplitEntity>,
        history: PaymentHistoryEntity,
        transactionLedger: TransactionLedgerEntity
    ) {
        processPaymentWithSplitsAndHistory(payment, splits, history, transactionLedger)
    }

    @Transaction
    fun appendRemoteAggregate(
        payment: PaymentEntity,
        splits: List<PaymentSplitEntity>,
        history: List<PaymentHistoryEntity>,
        transactionLedger: List<TransactionLedgerEntity>
    ) {
        insertPaymentFromRemote(payment)
        insertPaymentSplitsFromRemote(splits)
        insertPaymentHistoryFromRemote(history)
        insertTransactionLedgerFromRemote(transactionLedger)
    }

    @Transaction
    fun postRefund(
        refund: RefundEntity,
        items: List<RefundItemEntity>,
        transactionLedger: TransactionLedgerEntity
    ) {
        insertRefund(refund)
        insertRefundItems(items)
        insertTransactionLedger(transactionLedger)
    }

    @Transaction
    fun recordAdvance(
        ledger: CustomerBalanceLedgerEntity,
        transactionLedger: TransactionLedgerEntity
    ) {
        insertCustomerBalanceLedger(ledger)
        insertTransactionLedger(transactionLedger)
    }

    @Transaction
    fun applyAdvanceToInvoice(
        ledger: CustomerBalanceLedgerEntity,
        transactionLedger: TransactionLedgerEntity
    ) {
        insertCustomerBalanceLedger(ledger)
        insertTransactionLedger(transactionLedger)
    }
}
