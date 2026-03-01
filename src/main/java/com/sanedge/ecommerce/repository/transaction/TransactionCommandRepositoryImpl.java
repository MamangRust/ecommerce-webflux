package com.sanedge.ecommerce.repository.transaction;

import java.time.LocalDateTime;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sanedge.ecommerce.enums.PaymentStatus;
import com.sanedge.ecommerce.models.transaction.Transaction;

import io.r2dbc.spi.Readable;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class TransactionCommandRepositoryImpl implements TransactionCommandRepositoryCustom {

        private final DatabaseClient databaseClient;
        
        private Transaction mapRowToTransaction(Readable row) {
                Transaction transaction = new Transaction();

                transaction.setTransactionId(row.get("transaction_id", Long.class));
                transaction.setOrderId(row.get("order_id", Integer.class));
                transaction.setMerchantId(row.get("merchant_id", Integer.class));
                transaction.setPaymentMethod(row.get("payment_method", String.class));
                transaction.setAmount(row.get("amount", Integer.class));

                String statusStr = row.get("status", String.class);
                if (statusStr != null) {
                        transaction.setStatus(PaymentStatus.fromValue(statusStr));
                }

                transaction.setCreatedAt(row.get("created_at", LocalDateTime.class));
                transaction.setUpdatedAt(row.get("updated_at", LocalDateTime.class));
                transaction.setDeletedAt(row.get("deleted_at", LocalDateTime.class));

                return transaction;
        }

        @Override
        @Transactional
        public Mono<Transaction> trashed(Long transactionId) {
                String sql = "UPDATE transactions SET deleted_at = CURRENT_TIMESTAMP " +
                                "WHERE transaction_id = :transactionId AND deleted_at IS NULL " +
                                "RETURNING *";

                return databaseClient.sql(sql)
                                .bind("transactionId", transactionId)
                                .map(this::mapRowToTransaction)
                                .one();
        }

        @Override
        @Transactional
        public Mono<Transaction> restore(Long transactionId) {
                String sql = "UPDATE transactions SET deleted_at = NULL " +
                                "WHERE transaction_id = :transactionId AND deleted_at IS NOT NULL " +
                                "RETURNING *";

                return databaseClient.sql(sql)
                                .bind("transactionId", transactionId)
                                .map(this::mapRowToTransaction)
                                .one();
        }

        @Override
        @Transactional
        public Mono<Boolean> deletePermanent(Long transactionId) {
                String sql = "DELETE FROM transactions " +
                                "WHERE transaction_id = :transactionId AND deleted_at IS NOT NULL";

                return databaseClient.sql(sql)
                                .bind("transactionId", transactionId)
                                .fetch()
                                .rowsUpdated()
                                .map(count -> count > 0);
        }

        @Override
        @Transactional
        public Mono<Boolean> restoreAllDeleted() {
                String sql = "UPDATE transactions SET deleted_at = NULL WHERE deleted_at IS NOT NULL";

                return databaseClient.sql(sql)
                                .fetch()
                                .rowsUpdated()
                                .map(count -> count > 0);
        }

        @Override
        @Transactional
        public Mono<Boolean> deleteAllDeleted() {
                String sql = "DELETE FROM transactions WHERE deleted_at IS NOT NULL";

                return databaseClient.sql(sql)
                                .fetch()
                                .rowsUpdated()
                                .map(count -> count > 0);
        }
}