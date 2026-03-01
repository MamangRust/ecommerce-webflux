package com.sanedge.ecommerce.repository.transaction;

import com.sanedge.ecommerce.models.transaction.Transaction;
import reactor.core.publisher.Mono;

public interface TransactionCommandRepositoryCustom {
    Mono<Transaction> trashed(Long transactionId);

    Mono<Transaction> restore(Long transactionId);

    Mono<Boolean> deletePermanent(Long transactionId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();
}