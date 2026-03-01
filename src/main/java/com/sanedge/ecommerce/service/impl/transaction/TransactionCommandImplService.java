package com.sanedge.ecommerce.service.impl.transaction;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.transactions.CreateTransactionRequest;
import com.sanedge.ecommerce.domain.requests.transactions.UpdateTransactionRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionResponse;
import com.sanedge.ecommerce.domain.responses.transaction.TransactionResponseDeleteAt;
import com.sanedge.ecommerce.enums.PaymentStatus;
import com.sanedge.ecommerce.exception.ResourceNotFoundException;
import com.sanedge.ecommerce.models.OrderItem;
import com.sanedge.ecommerce.models.ShippingAddress;
import com.sanedge.ecommerce.models.merchant.Merchant;
import com.sanedge.ecommerce.models.order.Order;
import com.sanedge.ecommerce.models.transaction.Transaction;
import com.sanedge.ecommerce.repository.merchant.MerchantQueryRepository;
import com.sanedge.ecommerce.repository.order.OrderQueryRepository;
import com.sanedge.ecommerce.repository.orderitem.OrderItemRepository;
import com.sanedge.ecommerce.repository.shippingaddress.ShippingAddressQueryRepository;
import com.sanedge.ecommerce.repository.transaction.TransactionCommandRepository;
import com.sanedge.ecommerce.repository.transaction.TransactionQueryRepository;
import com.sanedge.ecommerce.service.transaction.TransactionCommandService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class TransactionCommandImplService implements TransactionCommandService {
    private final MerchantQueryRepository merchantQueryRepository;
    private final TransactionQueryRepository transactionQueryRepository;
    private final OrderQueryRepository orderQueryRepository;
    private final OrderItemRepository orderItemRepository;
    private final ShippingAddressQueryRepository shippingAddressQueryRepository;
    private final TransactionCommandRepository transactionCommandRepository;

    @Override
    public Mono<ApiResponse<TransactionResponse>> create(CreateTransactionRequest req) {
        log.info("💳 Creating new transaction | orderId={}, merchantId={}", req.getOrderID(), req.getMerchantID());

        Mono<Merchant> merchantMono = merchantQueryRepository.findById(req.getMerchantID().longValue())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Merchant not found")));

        Mono<Order> orderMono = orderQueryRepository.findById(req.getOrderID().longValue())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Order not found")));

        return Mono.zip(merchantMono, orderMono)
                .flatMap(tuple -> {
                    Order order = tuple.getT2();

                    Mono<List<OrderItem>> itemsMono = orderItemRepository.findOrderItemByOrder(order.getOrderId())
                            .collectList()
                            .filter(list -> !list.isEmpty())
                            .switchIfEmpty(Mono.error(new ResourceNotFoundException("No order items found")));

                    Mono<ShippingAddress> shippingMono = shippingAddressQueryRepository
                            .findByOrderId(order.getOrderId().intValue())
                            .switchIfEmpty(Mono.error(new ResourceNotFoundException("Shipping address not found")));

                    return Mono.zip(itemsMono, shippingMono);
                })
                .flatMap(tuple -> {
                    List<OrderItem> orderItems = tuple.getT1();
                    ShippingAddress shipping = tuple.getT2();

                    // 3. Calculation Logic
                    int totalAmount = 0;
                    for (OrderItem item : orderItems) {
                        if (item.getQuantity() <= 0) {
                            return Mono.error(new RuntimeException("Invalid order item quantity"));
                        }
                        totalAmount += item.getPrice() * item.getQuantity();
                    }
                    totalAmount += shipping.getShippingCost();
                    int ppn = totalAmount * 11 / 100;
                    int totalAmountWithTax = totalAmount + ppn;

                    if (req.getAmount() < totalAmountWithTax) {
                        log.error("❌ Insufficient payment amount | amount={}, required={}", req.getAmount(),
                                totalAmountWithTax);
                        return Mono.error(new RuntimeException("Insufficient payment amount"));
                    }

                    Transaction transaction = new Transaction();
                    transaction.setOrderId(req.getOrderID());
                    transaction.setMerchantId(req.getMerchantID());
                    transaction.setPaymentMethod(req.getPaymentMethod());
                    transaction.setAmount(totalAmountWithTax);
                    transaction.setStatus(PaymentStatus.SUCCESS); // Jika lolos pengecekan di atas

                    // 4. Save Transaction
                    return transactionCommandRepository.save(transaction);
                })
                .map(saved -> {
                    log.info("✅ Transaction created successfully | transactionId={}", saved.getTransactionId());
                    return ApiResponse.<TransactionResponse>builder()
                            .status("success")
                            .message("Transaction created successfully")
                            .data(TransactionResponse.from(saved))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to create transaction", e);
                    return Mono.just(ApiResponse.<TransactionResponse>builder()
                            .status("error")
                            .message(e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<TransactionResponse>> update(UpdateTransactionRequest req) {
        log.info("✏️ Updating transaction | transactionId={}", req.getTransactionID());

        return transactionQueryRepository.findById(req.getTransactionID().longValue())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Transaction not found")))
                .flatMap(existingTx -> {
                    if (PaymentStatus.SUCCESS.equals(existingTx.getStatus()) ||
                            PaymentStatus.REFUNDED.equals(existingTx.getStatus())) {
                        return Mono.error(new RuntimeException("Transaction cannot be modified"));
                    }

                    Mono<Merchant> merchantMono = merchantQueryRepository.findById(req.getMerchantID().longValue())
                            .switchIfEmpty(Mono.error(new ResourceNotFoundException("Merchant not found")));

                    Mono<Order> orderMono = orderQueryRepository.findById(req.getOrderID().longValue())
                            .switchIfEmpty(Mono.error(new ResourceNotFoundException("Order not found")));

                    return Mono.zip(merchantMono, orderMono)
                            .flatMap(tuple -> {
                                Order order = tuple.getT2();

                                Mono<List<OrderItem>> itemsMono = orderItemRepository
                                        .findOrderItemByOrder(order.getOrderId())
                                        .collectList()
                                        .filter(list -> !list.isEmpty())
                                        .switchIfEmpty(
                                                Mono.error(new ResourceNotFoundException("No order items found")));

                                Mono<ShippingAddress> shippingMono = shippingAddressQueryRepository
                                        .findByOrderId(order.getOrderId().intValue())
                                        .switchIfEmpty(
                                                Mono.error(new ResourceNotFoundException("Shipping address not found")));

                                return Mono.zip(itemsMono, shippingMono);
                            })
                            .flatMap(tuple -> {
                                List<OrderItem> orderItems = tuple.getT1();
                                ShippingAddress shipping = tuple.getT2();

                                int totalAmount = 0;
                                for (OrderItem item : orderItems) {
                                    if (item.getQuantity() <= 0) {
                                        return Mono.error(new RuntimeException("Invalid order item quantity"));
                                    }
                                    totalAmount += item.getPrice() * item.getQuantity();
                                }
                                totalAmount += shipping.getShippingCost();
                                int ppn = totalAmount * 11 / 100;
                                int totalAmountWithTax = totalAmount + ppn;

                                if (req.getAmount() < totalAmountWithTax) {
                                    return Mono.error(new RuntimeException("Insufficient payment amount"));
                                }

                                existingTx.setOrderId(req.getOrderID());
                                existingTx.setMerchantId(req.getMerchantID());
                                existingTx.setPaymentMethod(req.getPaymentMethod());
                                existingTx.setAmount(totalAmountWithTax);
                                existingTx.setStatus(PaymentStatus.SUCCESS);

                                return transactionCommandRepository.save(existingTx);
                            });
                })
                .map(updated -> {
                    log.info("✅ Transaction updated successfully | transactionId={}", updated.getTransactionId());
                    return ApiResponse.<TransactionResponse>builder()
                            .status("success")
                            .message("Transaction updated successfully")
                            .data(TransactionResponse.from(updated))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to update transaction", e);
                    return Mono.just(ApiResponse.<TransactionResponse>builder()
                            .status("error")
                            .message(e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<TransactionResponseDeleteAt>> trash(Integer id) {
        log.info("🗑️ Trashing transaction id={}", id);

        return transactionCommandRepository.trashed(id.longValue())
                .map(transaction -> ApiResponse.<TransactionResponseDeleteAt>builder()
                        .status("success")
                        .message("🗑️ Transaction trashed successfully!")
                        .data(TransactionResponseDeleteAt.from(transaction))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to trash transaction id={}", id, e);
                    return Mono.just(ApiResponse.<TransactionResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to trash transaction: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<TransactionResponseDeleteAt>> restore(Integer id) {
        log.info("♻️ Restoring transaction id={}", id);

        return transactionCommandRepository.restore(id.longValue())
                .map(transaction -> ApiResponse.<TransactionResponseDeleteAt>builder()
                        .status("success")
                        .message("♻️ Transaction restored successfully!")
                        .data(TransactionResponseDeleteAt.from(transaction))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore transaction id={}", id, e);
                    return Mono.just(ApiResponse.<TransactionResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to restore transaction: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> delete(Integer id) {
        log.info("🧨 Permanently deleting transaction id={}", id);

        return transactionCommandRepository.deletePermanent(id.longValue())
                .map(deleted -> ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🧨 Transaction permanently deleted!")
                        .data(deleted)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to permanently delete transaction id={}", id, e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete transaction: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAll() {
        log.info("🔄 Restoring ALL trashed transactions");

        return transactionCommandRepository.restoreAllDeleted()
                .map(restored -> ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🔄 All transactions restored successfully!")
                        .data(restored)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore all transactions", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to restore all transactions: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAll() {
        log.info("💣 Permanently deleting ALL trashed transactions");

        return transactionCommandRepository.deleteAllDeleted()
                .map(deleted -> ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("💣 All transactions permanently deleted!")
                        .data(deleted)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to delete all transactions", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to delete all transactions: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }
}