package com.sanedge.ecommerce.service.impl.transaction.stats;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.transactions.MonthMethodTransactionRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionMonthlyMethodResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionYearlyMethodResponse;
import com.sanedge.ecommerce.repository.transaction.stats.TransactionMethodRepository;
import com.sanedge.ecommerce.service.transaction.stats.TransactionMethodService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class TransactionMethodImplService implements TransactionMethodService {
    private final TransactionMethodRepository transactionMethodRepository;

    @Override
    public Mono<ApiResponse<List<TransactionMonthlyMethodResponse>>> findMonthlyMethodSuccess(
            MonthMethodTransactionRequest req) {
        log.info("📊 Fetching monthly SUCCESS transaction by method | year={}, month={}", req.getYear(), req.getMonth());

        if (req.getYear() == null || req.getMonth() == null) {
            log.error("❌ Year or Month is null | req: {}", req);
            return Mono.just(ApiResponse.<List<TransactionMonthlyMethodResponse>>builder()
                    .status("error")
                    .message("Year and Month must not be null")
                    .data(List.of())
                    .build());
        }

        if (req.getMonth() < 1 || req.getMonth() > 12) {
            return Mono.just(ApiResponse.<List<TransactionMonthlyMethodResponse>>builder()
                    .status("error")
                    .message("Month must be between 1 and 12")
                    .data(List.of())
                    .build());
        }

        LocalDate current = LocalDate.of(req.getYear(), req.getMonth(), 1);
        LocalDate prev = current.minusMonths(1);

        return transactionMethodRepository
                .findMonthlyMethodsSuccess(req.getYear(), req.getMonth(), prev.getYear(), prev.getMonthValue())
                .collectList()
                .map(rawData -> rawData.stream()
                        .map(TransactionMonthlyMethodResponse::from)
                        .collect(Collectors.toList()))
                .map(response -> {
                    log.info("✅ Found {} monthly SUCCESS transaction records by method", response.size());
                    return ApiResponse.<List<TransactionMonthlyMethodResponse>>builder()
                            .status("success")
                            .message("Monthly success transaction by method retrieved successfully")
                            .data(response)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to fetch monthly SUCCESS transaction by method | year={}, month={}",
                            req.getYear(), req.getMonth(), e);
                    return Mono.just(ApiResponse.<List<TransactionMonthlyMethodResponse>>builder()
                            .status("error")
                            .message("Failed to retrieve monthly success transaction data by method")
                            .data(List.of())
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<List<TransactionYearlyMethodResponse>>> findYearlyMethodSuccess(Integer year) {
        log.info("📈 Fetching yearly SUCCESS transaction by method | year={}", year);

        if (year == null) {
            log.error("❌ Year is null");
            return Mono.just(ApiResponse.<List<TransactionYearlyMethodResponse>>builder()
                    .status("error")
                    .message("Year must not be null")
                    .data(List.of())
                    .build());
        }

        return transactionMethodRepository.findYearlyMethodsSuccess(year)
                .collectList()
                .map(rawData -> rawData.stream()
                        .map(TransactionYearlyMethodResponse::from)
                        .collect(Collectors.toList()))
                .map(response -> {
                    log.info("✅ Found {} yearly SUCCESS transaction records by method", response.size());
                    return ApiResponse.<List<TransactionYearlyMethodResponse>>builder()
                            .status("success")
                            .message("Yearly success transaction by method retrieved successfully")
                            .data(response)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to fetch yearly SUCCESS transaction by method | year={}", year, e);
                    return Mono.just(ApiResponse.<List<TransactionYearlyMethodResponse>>builder()
                            .status("error")
                            .message("Failed to retrieve yearly success transaction data by method")
                            .data(List.of())
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<List<TransactionMonthlyMethodResponse>>> findMonthlyMethodFailed(
            MonthMethodTransactionRequest req) {
        log.info("📊 Fetching monthly FAILED transaction by method | year={}, month={}", req.getYear(), req.getMonth());

        if (req.getYear() == null || req.getMonth() == null) {
            log.error("❌ Year or Month is null | req: {}", req);
            return Mono.just(ApiResponse.<List<TransactionMonthlyMethodResponse>>builder()
                    .status("error")
                    .message("Year and Month must not be null")
                    .data(List.of())
                    .build());
        }

        if (req.getMonth() < 1 || req.getMonth() > 12) {
            return Mono.just(ApiResponse.<List<TransactionMonthlyMethodResponse>>builder()
                    .status("error")
                    .message("Month must be between 1 and 12")
                    .data(List.of())
                    .build());
        }

        LocalDate current = LocalDate.of(req.getYear(), req.getMonth(), 1);
        LocalDate prev = current.minusMonths(1);

        return transactionMethodRepository
                .findMonthlyMethodsFailed(req.getYear(), req.getMonth(), prev.getYear(), prev.getMonthValue())
                .collectList()
                .map(rawData -> rawData.stream()
                        .map(TransactionMonthlyMethodResponse::from)
                        .collect(Collectors.toList()))
                .map(response -> {
                    log.info("✅ Found {} monthly FAILED transaction records by method", response.size());
                    return ApiResponse.<List<TransactionMonthlyMethodResponse>>builder()
                            .status("success")
                            .message("Monthly failed transaction by method retrieved successfully")
                            .data(response)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to fetch monthly FAILED transaction by method | year={}, month={}",
                            req.getYear(), req.getMonth(), e);
                    return Mono.just(ApiResponse.<List<TransactionMonthlyMethodResponse>>builder()
                            .status("error")
                            .message("Failed to retrieve monthly failed transaction data by method")
                            .data(List.of())
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<List<TransactionYearlyMethodResponse>>> findYearlyMethodFailed(Integer year) {
        log.info("📈 Fetching yearly FAILED transaction by method | year={}", year);

        if (year == null) {
            log.error("❌ Year is null");
            return Mono.just(ApiResponse.<List<TransactionYearlyMethodResponse>>builder()
                    .status("error")
                    .message("Year must not be null")
                    .data(List.of())
                    .build());
        }

        return transactionMethodRepository.findYearlyMethodsFailed(year)
                .collectList()
                .map(rawData -> rawData.stream()
                        .map(TransactionYearlyMethodResponse::from)
                        .collect(Collectors.toList()))
                .map(response -> {
                    log.info("✅ Found {} yearly FAILED transaction records by method", response.size());
                    return ApiResponse.<List<TransactionYearlyMethodResponse>>builder()
                            .status("success")
                            .message("Yearly failed transaction by method retrieved successfully")
                            .data(response)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to fetch yearly FAILED transaction by method | year={}", year, e);
                    return Mono.just(ApiResponse.<List<TransactionYearlyMethodResponse>>builder()
                            .status("error")
                            .message("Failed to retrieve yearly failed transaction data by method")
                            .data(List.of())
                            .build());
                });
    }
}