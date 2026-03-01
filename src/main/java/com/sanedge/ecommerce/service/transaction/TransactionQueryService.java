package com.sanedge.ecommerce.service.transaction;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.transactions.FindAllTransactionByMerchantRequest;
import com.sanedge.ecommerce.domain.requests.transactions.FindAllTransactionRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface TransactionQueryService {
    Mono<ApiResponsePagination<List<TransactionResponse>>> findAllTransactions(FindAllTransactionRequest req);

    Mono<ApiResponsePagination<List<TransactionResponseDeleteAt>>> findByActive(FindAllTransactionRequest req);

    Mono<ApiResponsePagination<List<TransactionResponseDeleteAt>>> findByTrashed(FindAllTransactionRequest req);

    Mono<ApiResponsePagination<List<TransactionResponse>>> findByMerchant(FindAllTransactionByMerchantRequest req);

    Mono<ApiResponse<TransactionResponse>> findById(Integer id);

    Mono<ApiResponse<TransactionResponse>> findByOrderId(Integer id);
}