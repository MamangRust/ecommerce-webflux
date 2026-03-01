package com.sanedge.ecommerce.service.impl.transaction;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.transactions.FindAllTransactionByMerchantRequest;
import com.sanedge.ecommerce.domain.requests.transactions.FindAllTransactionRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.api.PaginationMeta;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionResponseDeleteAt;
import com.sanedge.ecommerce.repository.transaction.TransactionQueryRepository;
import com.sanedge.ecommerce.service.transaction.TransactionQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class TransactionQueryImplService implements TransactionQueryService {

        private final TransactionQueryRepository transactionQueryRepository;

        @Override
        public Mono<ApiResponsePagination<List<TransactionResponse>>> findAllTransactions(FindAllTransactionRequest req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🔍 Searching all transactions | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                keyword == null ? "None" : keyword);

                Mono<List<TransactionResponse>> transactionsMono = transactionQueryRepository
                                .findTransactions(keyword, pageSize, offset)
                                .map(TransactionResponse::from)
                                .collectList();

                Mono<Long> countMono = transactionQueryRepository.countAllTransactions(keyword);

                return Mono.zip(transactionsMono, countMono)
                                .map(tuple -> {
                                        List<TransactionResponse> transactions = tuple.getT1();
                                        long total = tuple.getT2();

                                        log.info("✅ Found {} transactions", transactions.size());

                                        return ApiResponsePagination.<List<TransactionResponse>>builder()
                                                        .status("success")
                                                        .message("Transactions retrieved successfully")
                                                        .data(transactions)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to retrieve all transactions", e);
                                        return Mono.just(ApiResponsePagination.<List<TransactionResponse>>builder()
                                                        .status("error")
                                                        .message("Failed to retrieve transactions")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponsePagination<List<TransactionResponseDeleteAt>>> findByActive(FindAllTransactionRequest req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🔍 Searching active transactions | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                keyword == null ? "None" : keyword);

                Mono<List<TransactionResponseDeleteAt>> transactionsMono = transactionQueryRepository
                                .findActiveTransactions(keyword, pageSize, offset)
                                .map(TransactionResponseDeleteAt::from)
                                .collectList();

                Mono<Long> countMono = transactionQueryRepository.countActiveTransactions(keyword);

                return Mono.zip(transactionsMono, countMono)
                                .map(tuple -> {
                                        List<TransactionResponseDeleteAt> transactions = tuple.getT1();
                                        long total = tuple.getT2();

                                        log.info("✅ Found {} active transactions", transactions.size());

                                        return ApiResponsePagination.<List<TransactionResponseDeleteAt>>builder()
                                                        .status("success")
                                                        .message("Active transactions retrieved successfully")
                                                        .data(transactions)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to retrieve active transactions", e);
                                        return Mono.just(ApiResponsePagination.<List<TransactionResponseDeleteAt>>builder()
                                                        .status("error")
                                                        .message("Failed to retrieve active transactions")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponsePagination<List<TransactionResponseDeleteAt>>> findByTrashed(FindAllTransactionRequest req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🗑️ Searching trashed transactions | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                keyword == null ? "None" : keyword);

                Mono<List<TransactionResponseDeleteAt>> transactionsMono = transactionQueryRepository
                                .findTrashedTransactions(keyword, pageSize, offset)
                                .map(TransactionResponseDeleteAt::from)
                                .collectList();

                Mono<Long> countMono = transactionQueryRepository.countTrashedTransactions(keyword);

                return Mono.zip(transactionsMono, countMono)
                                .map(tuple -> {
                                        List<TransactionResponseDeleteAt> transactions = tuple.getT1();
                                        long total = tuple.getT2();

                                        log.info("🗑️ Found {} trashed transactions", transactions.size());

                                        return ApiResponsePagination.<List<TransactionResponseDeleteAt>>builder()
                                                        .status("success")
                                                        .message("Trashed transactions retrieved successfully")
                                                        .data(transactions)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to retrieve trashed transactions", e);
                                        return Mono.just(ApiResponsePagination.<List<TransactionResponseDeleteAt>>builder()
                                                        .status("error")
                                                        .message("Failed to retrieve trashed transactions")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponsePagination<List<TransactionResponse>>> findByMerchant(
                        FindAllTransactionByMerchantRequest req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🔍 Searching transactions by merchant_id={} | Page: {}, Size: {}, Search: {}",
                                req.getMerchantId(), page + 1, pageSize, keyword == null ? "None" : keyword);

                Mono<List<TransactionResponse>> transactionsMono = transactionQueryRepository
                                .findByMerchant(keyword, req.getMerchantId(), pageSize, offset)
                                .map(TransactionResponse::from)
                                .collectList();

                Mono<Long> countMono = transactionQueryRepository.countByMerchant(keyword,
                                req.getMerchantId());

                return Mono.zip(transactionsMono, countMono)
                                .map(tuple -> {
                                        List<TransactionResponse> transactions = tuple.getT1();
                                        long total = tuple.getT2();

                                        log.info("✅ Found {} transactions for merchant_id={}", transactions.size(),
                                                        req.getMerchantId());

                                        return ApiResponsePagination.<List<TransactionResponse>>builder()
                                                        .status("success")
                                                        .message("Transactions by merchant retrieved successfully")
                                                        .data(transactions)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to retrieve transactions by merchant_id={}",
                                                        req.getMerchantId(), e);
                                        return Mono.just(ApiResponsePagination.<List<TransactionResponse>>builder()
                                                        .status("error")
                                                        .message("Failed to retrieve transactions by merchant")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponse<TransactionResponse>> findById(Integer id) {
                log.info("🔍 Finding transaction by id={}", id);

                // Asumsi repository mengembalikan Mono<Transaction>
                return transactionQueryRepository.findById(id.longValue())
                                .map(tx -> ApiResponse.<TransactionResponse>builder()
                                                .status("success")
                                                .message("Transaction retrieved successfully")
                                                .data(TransactionResponse.from(tx))
                                                .build())
                                .switchIfEmpty(Mono.defer(() -> {
                                        log.warn("⚠️ Transaction not found with id={}", id);
                                        return Mono.just(ApiResponse.<TransactionResponse>builder()
                                                        .status("error")
                                                        .message("Transaction not found")
                                                        .data(null)
                                                        .build());
                                }))
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to fetch transaction by id={}", id, e);
                                        return Mono.just(ApiResponse.<TransactionResponse>builder()
                                                        .status("error")
                                                        .message("Failed to fetch transaction")
                                                        .data(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponse<TransactionResponse>> findByOrderId(Integer id) {
                log.info("🔍 Finding transaction by order_id={}", id);

                return transactionQueryRepository.findByOrderId(id)
                                .map(tx -> ApiResponse.<TransactionResponse>builder()
                                                .status("success")
                                                .message("Transaction retrieved successfully")
                                                .data(TransactionResponse.from(tx))
                                                .build())
                                .switchIfEmpty(Mono.defer(() -> {
                                        log.warn("⚠️ Transaction not found with order_id={}", id);
                                        return Mono.just(ApiResponse.<TransactionResponse>builder()
                                                        .status("error")
                                                        .message("Transaction not found for order")
                                                        .data(null)
                                                        .build());
                                }))
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to fetch transaction by order_id={}", id, e);
                                        return Mono.just(ApiResponse.<TransactionResponse>builder()
                                                        .status("error")
                                                        .message("Failed to fetch transaction by order")
                                                        .data(null)
                                                        .build());
                                });
        }
}