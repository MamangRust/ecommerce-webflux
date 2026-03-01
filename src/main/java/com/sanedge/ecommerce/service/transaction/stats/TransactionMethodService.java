package com.sanedge.ecommerce.service.transaction.stats;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.transactions.MonthMethodTransactionRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionMonthlyMethodResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionYearlyMethodResponse;
import reactor.core.publisher.Mono;

public interface TransactionMethodService {
    Mono<ApiResponse<List<TransactionMonthlyMethodResponse>>> findMonthlyMethodSuccess(
            MonthMethodTransactionRequest req);

    Mono<ApiResponse<List<TransactionYearlyMethodResponse>>> findYearlyMethodSuccess(Integer year);

    Mono<ApiResponse<List<TransactionMonthlyMethodResponse>>> findMonthlyMethodFailed(
            MonthMethodTransactionRequest req);

    Mono<ApiResponse<List<TransactionYearlyMethodResponse>>> findYearlyMethodFailed(Integer year);
}   