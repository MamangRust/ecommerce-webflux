package com.sanedge.ecommerce.service.impl.order;

import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.order.CreateOrderRequest;
import com.sanedge.ecommerce.domain.requests.order.UpdateOrderRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderResponseDeleteAt;
import com.sanedge.ecommerce.exception.ResourceNotFoundException;
import com.sanedge.ecommerce.models.OrderItem;
import com.sanedge.ecommerce.models.ShippingAddress;
import com.sanedge.ecommerce.models.order.Order;
import com.sanedge.ecommerce.repository.merchant.MerchantQueryRepository;
import com.sanedge.ecommerce.repository.order.OrderCommandRepository;
import com.sanedge.ecommerce.repository.order.OrderQueryRepository;
import com.sanedge.ecommerce.repository.orderitem.OrderItemRepository;
import com.sanedge.ecommerce.repository.product.ProductCommandRepository;
import com.sanedge.ecommerce.repository.product.ProductQueryRepository;
import com.sanedge.ecommerce.repository.shippingaddress.ShippingAddressCommandRepository;
import com.sanedge.ecommerce.repository.shippingaddress.ShippingAddressQueryRepository;
import com.sanedge.ecommerce.repository.user.UserQueryRepository;
import com.sanedge.ecommerce.service.order.OrderCommandService;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderCommandImplService implements OrderCommandService {

    private final MerchantQueryRepository merchantQueryRepository;
    private final UserQueryRepository userQueryRepository;
    private final OrderQueryRepository orderQueryRepository;
    private final OrderCommandRepository orderCommandRepository;
    private final OrderItemRepository orderItemRepository;
    private final ShippingAddressQueryRepository shippingAddressQueryRepository;
    private final ShippingAddressCommandRepository shippingAddressCommandRepository;
    private final Validator validator;
    private final ProductQueryRepository productQueryRepository;
    private final ProductCommandRepository productCommandRepository;

    @Override
    public Mono<ApiResponse<OrderResponse>> create(CreateOrderRequest request) {
        log.info("🆕 Creating new order for merchantId={} and userId={}", request.getMerchantId(), request.getUserId());

        return Mono.fromRunnable(() -> validateRequest(request))
                .then(merchantQueryRepository.findById(request.getMerchantId().longValue())
                        .switchIfEmpty(Mono.error(new ResourceNotFoundException("Merchant not found"))))
                .flatMap(merchant -> userQueryRepository.findByUserId(request.getUserId())
                        .switchIfEmpty(Mono.error(new ResourceNotFoundException("User not found"))))
                .flatMap(user -> {
                    Order order = new Order();
                    order.setMerchantId(request.getMerchantId());
                    order.setUserId(request.getUserId());
                    order.setCreatedAt(LocalDateTime.now());
                    order.setUpdatedAt(LocalDateTime.now());
                    return orderCommandRepository.save(order);
                })
                .flatMap(savedOrder -> {
                    return Flux.fromIterable(request.getItems())
                            .flatMap(itemReq -> {
                                return productQueryRepository.findProductById(itemReq.getProductId().longValue())
                                        .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                                                "Product not found with id=" + itemReq.getProductId())))
                                        .flatMap(product -> {
                                            if (product.getCountInStock() < itemReq.getQuantity()) {
                                                return Mono.error(new IllegalArgumentException(
                                                        "Insufficient stock for product id=" + itemReq.getProductId()));
                                            }

                                            OrderItem orderItem = new OrderItem();
                                            orderItem.setOrderId(savedOrder.getOrderId().intValue());
                                            orderItem.setProductId(itemReq.getProductId());
                                            orderItem.setQuantity(itemReq.getQuantity());
                                            orderItem.setPrice(itemReq.getPrice());

                                            // Save item and update stock
                                            return orderItemRepository.save(orderItem)
                                                    .flatMap(savedItem -> {
                                                        product.setCountInStock(
                                                                product.getCountInStock() - itemReq.getQuantity());
                                                        return productCommandRepository.save(product)
                                                                .thenReturn(savedItem);
                                                    });
                                        });
                            })
                            .collectList()
                            .flatMap(items -> {
                                int totalPrice = items.stream()
                                        .mapToInt(item -> item.getQuantity() * item.getPrice())
                                        .sum();

                                // Save Shipping Address
                                ShippingAddress address = new ShippingAddress();
                                address.setOrderId(savedOrder.getOrderId().intValue());
                                address.setAlamat(request.getShippingAddress().getAlamat());
                                address.setProvinsi(request.getShippingAddress().getProvinsi());
                                address.setKota(request.getShippingAddress().getKota());
                                address.setCourier(request.getShippingAddress().getCourier());
                                address.setShippingMethod(request.getShippingAddress().getShippingMethod());
                                address.setShippingCost(request.getShippingAddress().getShippingCost());
                                address.setNegara(request.getShippingAddress().getNegara());

                                return shippingAddressCommandRepository.save(address)
                                        .flatMap(savedAddress -> {
                                            savedOrder.setTotalPrice(totalPrice);
                                            return orderCommandRepository.save(savedOrder);
                                        });
                            });
                })
                .map(finalOrder -> {
                    log.info("✅ Order created successfully with id={}", finalOrder.getOrderId());
                    return ApiResponse.<OrderResponse>builder()
                            .status("success")
                            .message("Order created successfully")
                            .data(OrderResponse.from(finalOrder))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to create order", e);
                    return Mono.just(ApiResponse.<OrderResponse>builder()
                            .status("error")
                            .message("Failed to create your order: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<OrderResponse>> update(UpdateOrderRequest request) {
        log.info("🔄 Updating order id={}", request.getOrderId());

        return Mono.fromRunnable(() -> validateRequest(request))
                .then(orderQueryRepository.findOrderById(request.getOrderId().longValue())
                        .switchIfEmpty(Mono.error(new ResourceNotFoundException("Order not found"))))
                .flatMap(order -> userQueryRepository.findById(request.getUserId().longValue())
                        .switchIfEmpty(Mono.error(new ResourceNotFoundException("User not found")))
                        .thenReturn(order))
                .flatMap(order -> {
                    return Flux.fromIterable(request.getItems())
                            .flatMap(itemReq -> {
                                return productQueryRepository.findProductById(itemReq.getProductId().longValue())
                                        .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                                                "Product not found with id=" + itemReq.getProductId())))
                                        .flatMap(product -> {
                                            if (itemReq.getOrderItemId() != null && itemReq.getOrderItemId() > 0) {
                                                // Update existing item
                                                return orderItemRepository.findById(itemReq.getOrderItemId().longValue())
                                                        .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                                                                "Order item not found")))
                                                        .flatMap(existingItem -> {
                                                            existingItem.setQuantity(itemReq.getQuantity());
                                                            existingItem.setPrice(itemReq.getPrice());
                                                            return orderItemRepository.save(existingItem);
                                                        });
                                            } else {
                                                // Add new item
                                                if (product.getCountInStock() < itemReq.getQuantity()) {
                                                    return Mono.error(new IllegalArgumentException(
                                                            "Insufficient stock for product id=" + itemReq.getProductId()));
                                                }
                                                OrderItem newItem = new OrderItem();
                                                newItem.setOrderId(order.getOrderId().intValue());
                                                newItem.setProductId(itemReq.getProductId());
                                                newItem.setQuantity(itemReq.getQuantity());
                                                newItem.setPrice(itemReq.getPrice());

                                                return orderItemRepository.save(newItem)
                                                        .flatMap(savedItem -> {
                                                            product.setCountInStock(
                                                                    product.getCountInStock() - itemReq.getQuantity());
                                                            return productCommandRepository.save(product)
                                                                    .thenReturn(savedItem);
                                                        });
                                            }
                                        });
                            })
                            .collectList()
                            .flatMap(items -> {
                                int totalPrice = items.stream()
                                        .mapToInt(item -> item.getQuantity() * item.getPrice())
                                        .sum();

                                return shippingAddressQueryRepository
                                        .findById(request.getShippingAddress().getShippingId().longValue())
                                        .switchIfEmpty(Mono.error(new ResourceNotFoundException("Shipping address not found")))
                                        .flatMap(address -> {
                                            address.setAlamat(request.getShippingAddress().getAlamat());
                                            address.setProvinsi(request.getShippingAddress().getProvinsi());
                                            address.setKota(request.getShippingAddress().getKota());
                                            address.setCourier(request.getShippingAddress().getCourier());
                                            address.setShippingMethod(request.getShippingAddress().getShippingMethod());
                                            address.setShippingCost(request.getShippingAddress().getShippingCost());
                                            address.setNegara(request.getShippingAddress().getNegara());
                                            return shippingAddressCommandRepository.save(address);
                                        })
                                        .flatMap(savedAddress -> {
                                            order.setTotalPrice(totalPrice);
                                            return orderCommandRepository.save(order);
                                        });
                            });
                })
                .map(updatedOrder -> {
                    log.info("✅ Order updated successfully id={}", updatedOrder.getOrderId());
                    return ApiResponse.<OrderResponse>builder()
                            .status("success")
                            .message("Order updated successfully")
                            .data(OrderResponse.from(updatedOrder))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to update order id={}", request.getOrderId(), e);
                    return Mono.just(ApiResponse.<OrderResponse>builder()
                            .status("error")
                            .message("Failed to update your order: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<OrderResponseDeleteAt>> trash(Integer id) {
        log.info("🗑️ Trashing order id={}", id);
        return orderCommandRepository.trashed(id.longValue())
                .map(order -> ApiResponse.<OrderResponseDeleteAt>builder()
                        .status("success")
                        .message("🗑️ Order trashed successfully!")
                        .data(OrderResponseDeleteAt.from(order))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to trash order id={}", id, e);
                    return Mono.just(ApiResponse.<OrderResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to trash order: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<OrderResponseDeleteAt>> restore(Integer id) {
        log.info("♻️ Restoring order id={}", id);
        return orderCommandRepository.restore(id.longValue())
                .map(order -> ApiResponse.<OrderResponseDeleteAt>builder()
                        .status("success")
                        .message("♻️ Order restored successfully!")
                        .data(OrderResponseDeleteAt.from(order))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore order id={}", id, e);
                    return Mono.just(ApiResponse.<OrderResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to restore order: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> delete(Integer id) {
        log.info("🧨 Permanently deleting order id={}", id);
        return orderCommandRepository.deletePermanent(id.longValue())
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🧨 Order permanently deleted!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to permanently delete order id={}", id, e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete order: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAll() {
        log.info("🔄 Restoring ALL trashed orders");
        return orderCommandRepository.restoreAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🔄 All orders restored successfully!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore all orders", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to restore all orders: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAll() {
        log.info("💣 Permanently deleting ALL trashed orders");
        return orderCommandRepository.deleteAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("💣 All orders permanently deleted!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to delete all orders", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to delete all orders: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    private <T> void validateRequest(T req) {
        Set<ConstraintViolation<T>> violations = validator.validate(req);
        if (!violations.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (ConstraintViolation<T> violation : violations) {
                sb.append(violation.getPropertyPath()).append(": ").append(violation.getMessage()).append("; ");
            }
            log.error("Validation failed: {}", sb);
            throw new ConstraintViolationException("Validation failed: " + sb, violations);
        }
    }
}