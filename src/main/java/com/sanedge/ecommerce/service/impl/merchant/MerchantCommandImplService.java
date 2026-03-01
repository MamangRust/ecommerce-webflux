package com.sanedge.ecommerce.service.impl.merchant;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.merchant.CreateMerchantRequest;
import com.sanedge.ecommerce.domain.requests.merchant.UpdateMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.merchant.MerchantResponse;
import com.sanedge.ecommerce.domain.responses.merchant.MerchantResponseDeleteAt;
import com.sanedge.ecommerce.exception.ResourceNotFoundException;
import com.sanedge.ecommerce.models.merchant.Merchant;
import com.sanedge.ecommerce.repository.merchant.MerchantCommandRepository;
import com.sanedge.ecommerce.repository.merchant.MerchantQueryRepository;
import com.sanedge.ecommerce.repository.user.UserQueryRepository;
import com.sanedge.ecommerce.service.merchant.MerchantCommandService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class MerchantCommandImplService implements MerchantCommandService {

    private final MerchantCommandRepository merchantCommandRepository;
    private final MerchantQueryRepository merchantQueryRepository;
    private final UserQueryRepository userQueryRepository;

    @Override
    public Mono<ApiResponse<MerchantResponse>> createMerchant(CreateMerchantRequest req) {
        log.info("🆕 Creating merchant: {}", req.getName());

        Mono<Void> userCheckMono;
        if (req.getUserId() != null) {
            userCheckMono = userQueryRepository.findByUserId(req.getUserId())
                    .switchIfEmpty(Mono.error(new ResourceNotFoundException("User not found with id " + req.getUserId())))
                    .then();
        } else {
            userCheckMono = Mono.empty();
        }

        return userCheckMono
                .then(Mono.defer(() -> {
                    Merchant merchant = Merchant.fromCreateRequest(req);
                    return merchantCommandRepository.save(merchant);
                }))
                .map(saved -> ApiResponse.<MerchantResponse>builder()
                        .status("success")
                        .message("Merchant created successfully")
                        .data(MerchantResponse.from(saved))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to create merchant: {}", req.getName(), e);
                    String message = e instanceof ResourceNotFoundException ? e.getMessage() : "Failed to create merchant";
                    return Mono.just(ApiResponse.<MerchantResponse>builder()
                            .status("error")
                            .message(message)
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantResponse>> updateMerchant(UpdateMerchantRequest req) {
        log.info("✏️ Updating merchant ID: {}", req.getMerchantId());

        return merchantQueryRepository.findById(req.getMerchantId().longValue())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Merchant not found")))
                .flatMap(merchant -> {
                    merchant.updateFromRequest(req);
                    return merchantCommandRepository.save(merchant);
                })
                .map(updated -> ApiResponse.<MerchantResponse>builder()
                        .status("success")
                        .message("Merchant updated successfully")
                        .data(MerchantResponse.from(updated))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to update merchant ID: {}", req.getMerchantId(), e);
                    String message = e instanceof ResourceNotFoundException ? e.getMessage() : "Failed to update merchant";
                    return Mono.just(ApiResponse.<MerchantResponse>builder()
                            .status("error")
                            .message(message)
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantResponseDeleteAt>> trashedMerchant(Integer merchantId) {
        log.info("🗑️ Soft deleting merchant ID: {}", merchantId);

        return merchantCommandRepository.trashed(merchantId.longValue())
                .map(merchant -> ApiResponse.<MerchantResponseDeleteAt>builder()
                        .status("success")
                        .message("Merchant trashed successfully")
                        .data(MerchantResponseDeleteAt.from(merchant))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to trash merchant ID: {}", merchantId, e);
                    return Mono.just(ApiResponse.<MerchantResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to trash merchant: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantResponseDeleteAt>> restoreMerchant(Integer merchantId) {
        log.info("♻️ Restoring merchant ID: {}", merchantId);

        return merchantCommandRepository.restore(merchantId.longValue())
                .map(merchant -> ApiResponse.<MerchantResponseDeleteAt>builder()
                        .status("success")
                        .message("Merchant restored successfully")
                        .data(MerchantResponseDeleteAt.from(merchant))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore merchant ID: {}", merchantId, e);
                    return Mono.just(ApiResponse.<MerchantResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to restore merchant: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteMerchantPermanent(Integer merchantId) {
        log.warn("❌ Permanently deleting merchant ID: {}", merchantId);

        return merchantCommandRepository.deletePermanent(merchantId.longValue())
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("Merchant permanently deleted")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to permanently delete merchant ID: {}", merchantId, e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete merchant: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAllMerchant() {
        log.info("♻️ Restoring all trashed merchants");

        return merchantCommandRepository.restoreAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("All trashed merchants restored")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore all trashed merchants", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to restore all trashed merchants: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAllMerchantPermanent() {
        log.warn("❌ Permanently deleting all trashed merchants");

        return merchantCommandRepository.deleteAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("All trashed merchants permanently deleted")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to permanently delete all trashed merchants", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete all trashed merchants: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }
}