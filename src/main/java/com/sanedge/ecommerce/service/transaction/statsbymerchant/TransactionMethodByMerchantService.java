package com.sanedge.ecommerce.service.transaction.statsbymerchant;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.transactions.MonthMethodTransactionMerchantRequest;
import com.sanedge.ecommerce.domain.requests.transactions.YearMethodTransactionMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionMonthlyMethodResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionYearlyMethodResponse;
import reactor.core.publisher.Mono;

public interface TransactionMethodByMerchantService {
        Mono<ApiResponse<List<TransactionMonthlyMethodResponse>>> findMonthlyMethodByMerchantSuccess(
                        MonthMethodTransactionMerchantRequest req);

        Mono<ApiResponse<List<TransactionMonthlyMethodResponse>>> findMonthlyMethodByMerchantFailed(
                        MonthMethodTransactionMerchantRequest req);

        Mono<ApiResponse<List<TransactionYearlyMethodResponse>>> findYearlyMethodByMerchantSuccess(
                        YearMethodTransactionMerchantRequest req);

        Mono<ApiResponse<List<TransactionYearlyMethodResponse>>> findYearlyMethodByMerchantFailed(
                        YearMethodTransactionMerchantRequest req);
}