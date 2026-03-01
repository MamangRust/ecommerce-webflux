package com.sanedge.ecommerce.service.impl.transaction.stats;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.transactions.MonthAmountTransactionRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionMonthlyAmountFailedResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionMonthlyAmountSuccessResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionYearlyAmountFailedResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionYearlyAmountSuccessResponse;
import com.sanedge.ecommerce.repository.transaction.stats.TransactionAmountStatusRepository;
import com.sanedge.ecommerce.service.transaction.stats.TransactionAmountService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class TransactionAmountImplService implements TransactionAmountService {

    private final TransactionAmountStatusRepository transactionAmountStatusRepository;

    @Override
    public Mono<ApiResponse<List<TransactionMonthlyAmountSuccessResponse>>> findMonthlyAmountSuccess(
            MonthAmountTransactionRequest req) {
        log.info("📊 Fetching monthly SUCCESS transaction amount | year={}, month={}", req.getYear(), req.getMonth());

        if (req.getYear() == null || req.getMonth() == null) {
            log.error("❌ Year or Month is null | req: {}", req);
            return Mono.just(ApiResponse.<List<TransactionMonthlyAmountSuccessResponse>>builder()
                    .status("error")
                    .message("Year and Month must not be null")
                    .data(List.of())
                    .build());
        }

        if (req.getMonth() < 1 || req.getMonth() > 12) {
            return Mono.just(ApiResponse.<List<TransactionMonthlyAmountSuccessResponse>>builder()
                    .status("error")
                    .message("Month must be between 1 and 12")
                    .data(List.of())
                    .build());
        }

        LocalDate current = LocalDate.of(req.getYear(), req.getMonth(), 1);
        LocalDate prev = current.minusMonths(1);

        return transactionAmountStatusRepository
                .findMonthlyTransactionSuccess(req.getYear(), req.getMonth(), prev.getYear(), prev.getMonthValue())
                .collectList()
                .map(rawData -> rawData.stream()
                        .map(TransactionMonthlyAmountSuccessResponse::from)
                        .collect(Collectors.toList()))
                .map(response -> {
                    log.info("✅ Found {} monthly SUCCESS transaction records", response.size());
                    return ApiResponse.<List<TransactionMonthlyAmountSuccessResponse>>builder()
                            .status("success")
                            .message("Monthly success transaction amount retrieved successfully")
                            .data(response)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to fetch monthly SUCCESS transaction amount | year={}, month={}",
                            req.getYear(), req.getMonth(), e);
                    return Mono.just(ApiResponse.<List<TransactionMonthlyAmountSuccessResponse>>builder()
                            .status("error")
                            .message("Failed to retrieve monthly success transaction data")
                            .data(List.of())
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<List<TransactionYearlyAmountSuccessResponse>>> findYearlyAmountSuccess(Integer year) {
        log.info("📈 Fetching yearly SUCCESS transaction amount | year={}", year);

        if (year == null) {
            log.error("❌ Year is null");
            return Mono.just(ApiResponse.<List<TransactionYearlyAmountSuccessResponse>>builder()
                    .status("error")
                    .message("Year must not be null")
                    .data(List.of())
                    .build());
        }

        return transactionAmountStatusRepository.findYearlyTransactionSuccess(year)
                .collectList()
                .map(rawData -> rawData.stream()
                        .map(TransactionYearlyAmountSuccessResponse::from)
                        .collect(Collectors.toList()))
                .map(response -> {
                    log.info("✅ Found {} yearly SUCCESS transaction records", response.size());
                    return ApiResponse.<List<TransactionYearlyAmountSuccessResponse>>builder()
                            .status("success")
                            .message("Yearly success transaction amount retrieved successfully")
                            .data(response)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to fetch yearly SUCCESS transaction amount | year={}", year, e);
                    return Mono.just(ApiResponse.<List<TransactionYearlyAmountSuccessResponse>>builder()
                            .status("error")
                            .message("Failed to retrieve yearly success transaction data")
                            .data(List.of())
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<List<TransactionMonthlyAmountFailedResponse>>> findMonthlyAmountFailed(
            MonthAmountTransactionRequest req) {
        log.info("📊 Fetching monthly FAILED transaction amount | year={}, month={}", req.getYear(), req.getMonth());

        if (req.getYear() == null || req.getMonth() == null) {
            log.error("❌ Year or Month is null | req: {}", req);
            return Mono.just(ApiResponse.<List<TransactionMonthlyAmountFailedResponse>>builder()
                    .status("error")
                    .message("Year and Month must not be null")
                    .data(List.of())
                    .build());
        }

        if (req.getMonth() < 1 || req.getMonth() > 12) {
            return Mono.just(ApiResponse.<List<TransactionMonthlyAmountFailedResponse>>builder()
                    .status("error")
                    .message("Month must be between 1 and 12")
                    .data(List.of())
                    .build());
        }

        LocalDate current = LocalDate.of(req.getYear(), req.getMonth(), 1);
        LocalDate prev = current.minusMonths(1);

        return transactionAmountStatusRepository
                .findMonthlyTransactionFailed(req.getYear(), req.getMonth(), prev.getYear(), prev.getMonthValue())
                .collectList()
                .map(rawData -> rawData.stream()
                        .map(TransactionMonthlyAmountFailedResponse::from)
                        .collect(Collectors.toList()))
                .map(response -> {
                    log.info("✅ Found {} monthly FAILED transaction records", response.size());
                    return ApiResponse.<List<TransactionMonthlyAmountFailedResponse>>builder()
                            .status("success")
                            .message("Monthly failed transaction amount retrieved successfully")
                            .data(response)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to fetch monthly FAILED transaction amount | year={}, month={}",
                            req.getYear(), req.getMonth(), e);
                    return Mono.just(ApiResponse.<List<TransactionMonthlyAmountFailedResponse>>builder()
                            .status("error")
                            .message("Failed to retrieve monthly failed transaction data")
                            .data(List.of())
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<List<TransactionYearlyAmountFailedResponse>>> findYearlyAmountFailed(Integer year) {
        log.info("📈 Fetching yearly FAILED transaction amount | year={}", year);

        if (year == null) {
            log.error("❌ Year is null");
            return Mono.just(ApiResponse.<List<TransactionYearlyAmountFailedResponse>>builder()
                    .status("error")
                    .message("Year must not be null")
                    .data(List.of())
                    .build());
        }

        return transactionAmountStatusRepository.findYearlyTransactionFailed(year)
                .collectList()
                .map(rawData -> rawData.stream()
                        .map(TransactionYearlyAmountFailedResponse::from)
                        .collect(Collectors.toList()))
                .map(response -> {
                    log.info("✅ Found {} yearly FAILED transaction records", response.size());
                    return ApiResponse.<List<TransactionYearlyAmountFailedResponse>>builder()
                            .status("success")
                            .message("Yearly failed transaction amount retrieved successfully")
                            .data(response)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to fetch yearly FAILED transaction amount | year={}", year, e);
                    return Mono.just(ApiResponse.<List<TransactionYearlyAmountFailedResponse>>builder()
                            .status("error")
                            .message("Failed to retrieve yearly failed transaction data")
                            .data(List.of())
                            .build());
                });
    }
}