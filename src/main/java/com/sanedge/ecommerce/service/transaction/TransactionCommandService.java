package com.sanedge.ecommerce.service.transaction;

import com.sanedge.ecommerce.domain.requests.transactions.CreateTransactionRequest;
import com.sanedge.ecommerce.domain.requests.transactions.UpdateTransactionRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface TransactionCommandService {
    Mono<ApiResponse<TransactionResponse>> create(CreateTransactionRequest request);

    Mono<ApiResponse<TransactionResponse>> update(UpdateTransactionRequest request);

    Mono<ApiResponse<TransactionResponseDeleteAt>> trash(Integer id);

    Mono<ApiResponse<TransactionResponseDeleteAt>> restore(Integer id);

    Mono<ApiResponse<Boolean>> delete(Integer id);

    Mono<ApiResponse<Boolean>> restoreAll();

    Mono<ApiResponse<Boolean>> deleteAll();
}