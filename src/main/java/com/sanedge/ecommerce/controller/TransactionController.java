package com.sanedge.ecommerce.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sanedge.ecommerce.domain.requests.transactions.CreateTransactionRequest;
import com.sanedge.ecommerce.domain.requests.transactions.FindAllTransactionByMerchantRequest;
import com.sanedge.ecommerce.domain.requests.transactions.FindAllTransactionRequest;
import com.sanedge.ecommerce.domain.requests.transactions.MonthAmountTransactionMerchant;
import com.sanedge.ecommerce.domain.requests.transactions.MonthAmountTransactionRequest;
import com.sanedge.ecommerce.domain.requests.transactions.MonthMethodTransactionMerchantRequest;
import com.sanedge.ecommerce.domain.requests.transactions.MonthMethodTransactionRequest;
import com.sanedge.ecommerce.domain.requests.transactions.UpdateTransactionRequest;
import com.sanedge.ecommerce.domain.requests.transactions.YearAmountTransactionMerchant;
import com.sanedge.ecommerce.domain.requests.transactions.YearMethodTransactionMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionMonthlyAmountFailedResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionMonthlyAmountSuccessResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionMonthlyMethodResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionResponseDeleteAt;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionYearlyAmountFailedResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionYearlyAmountSuccessResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionYearlyMethodResponse;
import com.sanedge.ecommerce.service.transaction.TransactionCommandService;
import com.sanedge.ecommerce.service.transaction.TransactionQueryService;
import com.sanedge.ecommerce.service.transaction.stats.TransactionAmountService;
import com.sanedge.ecommerce.service.transaction.stats.TransactionMethodService;
import com.sanedge.ecommerce.service.transaction.statsbymerchant.TransactionAmountByMerchantService;
import com.sanedge.ecommerce.service.transaction.statsbymerchant.TransactionMethodByMerchantService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/transaction")
public class TransactionController {
    private final TransactionQueryService transactionQueryService;
    private final TransactionCommandService transactionCommandService;
    private final TransactionAmountService transactionAmountService;
    private final TransactionMethodService transactionMethodService;
    private final TransactionAmountByMerchantService transactionAmountByMerchantService;
    private final TransactionMethodByMerchantService transactionMethodByMerchantService;

    @GetMapping
    public Mono<ResponseEntity<ApiResponsePagination<List<TransactionResponse>>>> findAllTransactions(
            @ModelAttribute FindAllTransactionRequest req) {
        return transactionQueryService.findAllTransactions(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/active")
    public Mono<ResponseEntity<ApiResponsePagination<List<TransactionResponseDeleteAt>>>> findActiveTransactions(
            @ModelAttribute FindAllTransactionRequest req) {
        return transactionQueryService.findByActive(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/trashed")
    public Mono<ResponseEntity<ApiResponsePagination<List<TransactionResponseDeleteAt>>>> findTrashedTransactions(
            @ModelAttribute FindAllTransactionRequest req) {
        return transactionQueryService.findByTrashed(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<TransactionResponse>>> findTransactionById(@PathVariable Integer id) {
        return transactionQueryService.findById(id)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/{merchantId}")
    public Mono<ResponseEntity<ApiResponsePagination<List<TransactionResponse>>>> findByMerchant(
            @PathVariable Integer merchantId,
            @ModelAttribute FindAllTransactionByMerchantRequest req) {
        req.setMerchantId(merchantId);
        return transactionQueryService.findByMerchant(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/monthly-success")
    public Mono<ResponseEntity<ApiResponse<List<TransactionMonthlyAmountSuccessResponse>>>> getMonthlyAmountSuccess(
            @ModelAttribute MonthAmountTransactionRequest req) {
        return transactionAmountService.findMonthlyAmountSuccess(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/yearly-success")
    public Mono<ResponseEntity<ApiResponse<List<TransactionYearlyAmountSuccessResponse>>>> getYearlyAmountSuccess(
            @RequestParam Integer year) {
        return transactionAmountService.findYearlyAmountSuccess(year)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/monthly-failed")
    public Mono<ResponseEntity<ApiResponse<List<TransactionMonthlyAmountFailedResponse>>>> getMonthlyAmountFailed(
            @ModelAttribute MonthAmountTransactionRequest req) {
        return transactionAmountService.findMonthlyAmountFailed(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/yearly-failed")
    public Mono<ResponseEntity<ApiResponse<List<TransactionYearlyAmountFailedResponse>>>> getYearlyAmountFailed(
            @RequestParam Integer year) {
        return transactionAmountService.findYearlyAmountFailed(year)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/monthly-success")
    public Mono<ResponseEntity<ApiResponse<List<TransactionMonthlyAmountSuccessResponse>>>> getMonthlyAmountSuccessByMerchant(
            @ModelAttribute MonthAmountTransactionMerchant req) {
        return transactionAmountByMerchantService.findMonthlyAmountSuccessByMerchant(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/yearly-success")
    public Mono<ResponseEntity<ApiResponse<List<TransactionYearlyAmountSuccessResponse>>>> getYearlyAmountSuccessByMerchant(
            @ModelAttribute YearAmountTransactionMerchant req) {
        return transactionAmountByMerchantService.findYearlyAmountSuccessByMerchant(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/monthly-failed")
    public Mono<ResponseEntity<ApiResponse<List<TransactionMonthlyAmountFailedResponse>>>> getMonthlyAmountFailedByMerchant(
            @ModelAttribute MonthAmountTransactionMerchant req) {
        return transactionAmountByMerchantService.findMonthlyAmountFailedByMerchant(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/yearly-failed")
    public Mono<ResponseEntity<ApiResponse<List<TransactionYearlyAmountFailedResponse>>>> getYearlyAmountFailedByMerchant(
            @ModelAttribute YearAmountTransactionMerchant req) {
        return transactionAmountByMerchantService.findYearlyAmountFailedByMerchant(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/monthly-method-success")
    public Mono<ResponseEntity<ApiResponse<List<TransactionMonthlyMethodResponse>>>> getMonthlyMethodSuccess(
            @ModelAttribute MonthMethodTransactionRequest req) {
        return transactionMethodService.findMonthlyMethodSuccess(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/yearly-method-success")
    public Mono<ResponseEntity<ApiResponse<List<TransactionYearlyMethodResponse>>>> getYearlyMethodSuccess(
            @RequestParam Integer year) {
        return transactionMethodService.findYearlyMethodSuccess(year)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/monthly-method-failed")
    public Mono<ResponseEntity<ApiResponse<List<TransactionMonthlyMethodResponse>>>> getMonthlyMethodFailed(
            @ModelAttribute MonthMethodTransactionRequest req) {
        return transactionMethodService.findMonthlyMethodFailed(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/yearly-method-failed")
    public Mono<ResponseEntity<ApiResponse<List<TransactionYearlyMethodResponse>>>> getYearlyMethodFailed(
            @RequestParam Integer year) {
        return transactionMethodService.findYearlyMethodFailed(year)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/monthly-method-success")
    public Mono<ResponseEntity<ApiResponse<List<TransactionMonthlyMethodResponse>>>> getMonthlyMethodByMerchantSuccess(
            @ModelAttribute MonthMethodTransactionMerchantRequest req) {
        return transactionMethodByMerchantService.findMonthlyMethodByMerchantSuccess(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/yearly-method-success")
    public Mono<ResponseEntity<ApiResponse<List<TransactionYearlyMethodResponse>>>> getYearlyMethodByMerchantSuccess(
            @ModelAttribute YearMethodTransactionMerchantRequest req) {
        return transactionMethodByMerchantService.findYearlyMethodByMerchantSuccess(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/monthly-method-failed")
    public Mono<ResponseEntity<ApiResponse<List<TransactionMonthlyMethodResponse>>>> getMonthlyMethodByMerchantFailed(
            @ModelAttribute MonthMethodTransactionMerchantRequest req) {
        return transactionMethodByMerchantService.findMonthlyMethodByMerchantFailed(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/yearly-method-failed")
    public Mono<ResponseEntity<ApiResponse<List<TransactionYearlyMethodResponse>>>> getYearlyMethodByMerchantFailed(
            @ModelAttribute YearMethodTransactionMerchantRequest req) {
        return transactionMethodByMerchantService.findYearlyMethodByMerchantFailed(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse<TransactionResponse>>> createTransaction(
            @Valid @RequestBody CreateTransactionRequest request) {
        return transactionCommandService.create(request)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @PostMapping("/update/{id}")
    public Mono<ResponseEntity<ApiResponse<TransactionResponse>>> updateTransaction(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateTransactionRequest request) {
        request.setTransactionID(id);
        return transactionCommandService.update(request)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trashed/{id}")
    public Mono<ResponseEntity<ApiResponse<TransactionResponseDeleteAt>>> trashTransaction(@PathVariable Integer id) {
        return transactionCommandService.trash(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/{id}")
    public Mono<ResponseEntity<ApiResponse<TransactionResponseDeleteAt>>> restoreTransaction(@PathVariable Integer id) {
        return transactionCommandService.restore(id)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/permanent/{id}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteTransaction(@PathVariable Integer id) {
        return transactionCommandService.delete(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAllTrashedTransactions() {
        return transactionCommandService.restoreAll()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/permanent/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAllTrashedTransactions() {
        return transactionCommandService.deleteAll()
                .map(ResponseEntity::ok);
    }
}