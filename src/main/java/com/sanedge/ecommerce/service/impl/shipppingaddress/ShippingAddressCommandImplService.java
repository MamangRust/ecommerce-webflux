package com.sanedge.ecommerce.service.impl.shipppingaddress;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.shipping.ShippingAddressResponseDeleteAt;
import com.sanedge.ecommerce.repository.shippingaddress.ShippingAddressCommandRepository;
import com.sanedge.ecommerce.service.shippingaddres.ShippingAddressCommand;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class ShippingAddressCommandImplService implements ShippingAddressCommand {

    private final ShippingAddressCommandRepository shippingAddressCommandRepository;

    @Override
    public Mono<ApiResponse<ShippingAddressResponseDeleteAt>> trash(Integer shippingId) {
        log.info("🗑️ Trashing shipping address id={}", shippingId);

        return shippingAddressCommandRepository.trashed(shippingId.longValue())
                .map(shippingAddress -> ApiResponse.<ShippingAddressResponseDeleteAt>builder()
                        .status("success")
                        .message("🗑️ Shipping address trashed successfully!")
                        .data(ShippingAddressResponseDeleteAt.from(shippingAddress))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to trash shipping address id={}", shippingId, e);
                    return Mono.just(ApiResponse.<ShippingAddressResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to trash shipping address: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<ShippingAddressResponseDeleteAt>> restore(Integer shippingId) {
        log.info("♻️ Restoring shipping address id={}", shippingId);

        return shippingAddressCommandRepository.restore(shippingId.longValue())
                .map(shippingAddress -> ApiResponse.<ShippingAddressResponseDeleteAt>builder()
                        .status("success")
                        .message("♻️ Shipping address restored successfully!")
                        .data(ShippingAddressResponseDeleteAt.from(shippingAddress))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore shipping address id={}", shippingId, e);
                    return Mono.just(ApiResponse.<ShippingAddressResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to restore shipping address: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deletePermanently(Integer shippingId) {
        log.info("🧨 Permanently deleting shipping address id={}", shippingId);
        return shippingAddressCommandRepository.deletePermanent(shippingId.longValue())
                .map(deleted -> ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🧨 Shipping address permanently deleted!")
                        .data(deleted)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to permanently delete shipping address id={}", shippingId, e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete shipping address: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAll() {
        log.info("🔄 Restoring ALL trashed shipping addresses");

        return shippingAddressCommandRepository.restoreAllDeleted()
                .map(restored -> ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🔄 All shipping addresses restored successfully!")
                        .data(restored)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore all shipping addresses", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to restore all shipping addresses: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAllPermanent() {
        log.info("💣 Permanently deleting ALL trashed shipping addresses");

        return shippingAddressCommandRepository.deleteAllDeleted()
                .map(deleted -> ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("💣 All shipping addresses permanently deleted!")
                        .data(deleted)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to delete all shipping addresses", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to delete all shipping addresses: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }
}