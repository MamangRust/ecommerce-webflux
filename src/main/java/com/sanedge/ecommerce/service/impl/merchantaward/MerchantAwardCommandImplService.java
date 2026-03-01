package com.sanedge.ecommerce.service.impl.merchantaward;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.merchantawrd.CreateMerchantAwardRequest;
import com.sanedge.ecommerce.domain.requests.merchantawrd.UpdateMerchantAwardRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.merchantaward.MerchantAwardResponse;
import com.sanedge.ecommerce.domain.responses.merchantaward.MerchantAwardResponseDeleteAt;
import com.sanedge.ecommerce.models.merchant.MerchantCertificationAndAward;
import com.sanedge.ecommerce.repository.merchant.MerchantQueryRepository;
import com.sanedge.ecommerce.repository.merchantaward.MerchantAwardCommandRepository;
import com.sanedge.ecommerce.service.merchantaward.MerchantAwardCommandService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class MerchantAwardCommandImplService implements MerchantAwardCommandService {

    private final MerchantQueryRepository merchantQueryRepository;
    private final MerchantAwardCommandRepository merchantAwardCommandRepository;

    @Override
    public Mono<ApiResponse<MerchantAwardResponse>> createMerchantAward(CreateMerchantAwardRequest req) {
        log.info("🆕 Creating merchant award: {}", req.getTitle());

        return merchantQueryRepository.findMerchantById(req.getMerchantId().longValue())
                .flatMap(merchant -> {
                    MerchantCertificationAndAward award = MerchantCertificationAndAward.fromCreateRequest(req);
                    return merchantAwardCommandRepository.save(award)
                            .map(saved -> ApiResponse.<MerchantAwardResponse>builder()
                                    .status("success")
                                    .message("Merchant award created successfully")
                                    .data(MerchantAwardResponse.from(saved))
                                    .build());
                })
                .switchIfEmpty(Mono.defer(() -> Mono.just(ApiResponse.<MerchantAwardResponse>builder()
                        .status("error")
                        .message("Merchant not found with id " + req.getMerchantId())
                        .data(null)
                        .build())))
                .onErrorResume(e -> {
                    log.error("❌ Failed to create merchant award", e);
                    return Mono.just(ApiResponse.<MerchantAwardResponse>builder()
                            .status("error")
                            .message("Failed to create merchant award")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantAwardResponse>> updateMerchantAward(UpdateMerchantAwardRequest req) {
        log.info("✏️ Updating merchant award ID: {}", req.getMerchantCertificationId());

        return merchantAwardCommandRepository.findById(req.getMerchantCertificationId().longValue())
                .flatMap(award -> {
                    award.updateFromRequest(req);
                    return merchantAwardCommandRepository.save(award)
                            .map(updated -> ApiResponse.<MerchantAwardResponse>builder()
                                    .status("success")
                                    .message("Merchant award updated successfully")
                                    .data(MerchantAwardResponse.from(updated))
                                    .build());
                })
                .switchIfEmpty(Mono.just(ApiResponse.<MerchantAwardResponse>builder()
                        .status("error")
                        .message("Merchant award not found with id " + req.getMerchantCertificationId())
                        .data(null)
                        .build()))
                .onErrorResume(e -> {
                    log.error("❌ Failed to update merchant award", e);
                    return Mono.just(ApiResponse.<MerchantAwardResponse>builder()
                            .status("error")
                            .message("Failed to update merchant award")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantAwardResponseDeleteAt>> trashedMerchantAward(Integer merchantAwardId) {
        log.info("🗑️ Soft deleting merchant award ID: {}", merchantAwardId);

        return merchantAwardCommandRepository.trashed(merchantAwardId.longValue())
                .map(award -> ApiResponse.<MerchantAwardResponseDeleteAt>builder()
                        .status("success")
                        .message("Merchant award trashed successfully")
                        .data(MerchantAwardResponseDeleteAt.from(award))
                        .build())
                .switchIfEmpty(Mono.just(ApiResponse.<MerchantAwardResponseDeleteAt>builder()
                        .status("error")
                        .message("Merchant award not found with id " + merchantAwardId)
                        .data(null)
                        .build()))
                .onErrorResume(e -> {
                    log.error("❌ Failed to soft delete merchant award", e);
                    return Mono.just(ApiResponse.<MerchantAwardResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to soft delete merchant award")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantAwardResponseDeleteAt>> restoreMerchantAward(Integer merchantAwardId) {
        log.info("♻️ Restoring merchant award ID: {}", merchantAwardId);

        return merchantAwardCommandRepository.restore(merchantAwardId.longValue())
                .map(award -> ApiResponse.<MerchantAwardResponseDeleteAt>builder()
                        .status("success")
                        .message("Merchant award restored successfully")
                        .data(MerchantAwardResponseDeleteAt.from(award))
                        .build())
                .switchIfEmpty(Mono.just(ApiResponse.<MerchantAwardResponseDeleteAt>builder()
                        .status("error")
                        .message("Merchant award not found with id " + merchantAwardId)
                        .data(null)
                        .build()))
                .onErrorResume(e -> {
                    log.error("❌ Failed to restore merchant award", e);
                    return Mono.just(ApiResponse.<MerchantAwardResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to restore merchant award")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteMerchantAwardPermanent(Integer merchantAwardId) {
        log.warn("❌ Permanently deleting merchant award ID: {}", merchantAwardId);

        return merchantAwardCommandRepository.deletePermanent(merchantAwardId.longValue())
                .flatMap(deleted -> {
                    if (deleted) {
                        return Mono.just(ApiResponse.<Boolean>builder()
                                .status("success")
                                .message("Merchant award permanently deleted")
                                .data(true)
                                .build());
                    } else {
                        return Mono.just(ApiResponse.<Boolean>builder()
                                .status("error")
                                .message("Merchant award not found with id " + merchantAwardId)
                                .data(false)
                                .build());
                    }
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to permanently delete merchant award", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete merchant award")
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAllMerchantAward() {
        log.info("♻️ Restoring all trashed merchant awards");

        return merchantAwardCommandRepository.restoreAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("All trashed merchant awards restored")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("❌ Failed to restore all merchant awards", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to restore all merchant awards")
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAllMerchantAwardPermanent() {
        log.warn("❌ Permanently deleting all trashed merchant awards");

        return merchantAwardCommandRepository.deleteAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("All trashed merchant awards permanently deleted")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("❌ Failed to delete all merchant awards permanently", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete all merchant awards")
                            .data(false)
                            .build());
                });
    }
}