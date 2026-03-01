package com.sanedge.ecommerce.service.impl;

import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.merchantsociallink.CreateMerchantSocialRequest;
import com.sanedge.ecommerce.domain.requests.merchantsociallink.UpdateMerchantSocialRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.merchantsociallink.MerchantSocialMediaLinkResponse;
import com.sanedge.ecommerce.domain.responses.merchantsociallink.MerchantSocialMediaLinkResponseDeleteAt;
import com.sanedge.ecommerce.exception.ResourceNotFoundException;
import com.sanedge.ecommerce.models.merchant.MerchantSocialMediaLink;
import com.sanedge.ecommerce.repository.merchantsociallink.MerchantSocialMediaLinkRepository;
import com.sanedge.ecommerce.service.MerchantSocialLinkService;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class MerchantSocialLinkImplService implements MerchantSocialLinkService {

    private final MerchantSocialMediaLinkRepository merchantSocialMediaLinkRepository;
    private final Validator validator;

    @Override
    public Mono<ApiResponse<MerchantSocialMediaLinkResponse>> create(CreateMerchantSocialRequest request) {
        try {
            validateRequest(request);
        } catch (ConstraintViolationException e) {
            log.error("❌ Validation failed for create merchant social link", e);
            return Mono.just(ApiResponse.<MerchantSocialMediaLinkResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        log.info("🆕 Creating merchant social link platform={} for merchantDetailId={}",
                request.getPlatform(), request.getMerchantDetailId());

        return merchantSocialMediaLinkRepository
                .findByMerchantDetailIdAndPlatform(request.getMerchantDetailId(), request.getPlatform())
                .flatMap(existing -> {
                    log.warn("❌ Merchant social creation failed. Platform '{}' already exists for merchantDetailId={}",
                            request.getPlatform(), request.getMerchantDetailId());
                    return Mono.<MerchantSocialMediaLink>error(
                            new IllegalArgumentException("Platform '" + request.getPlatform() + "' already exists"));
                })
                .switchIfEmpty(Mono.defer(() -> {
                    MerchantSocialMediaLink link = new MerchantSocialMediaLink();
                    link.setMerchantDetailId(request.getMerchantDetailId());
                    link.setPlatform(request.getPlatform());
                    link.setUrl(request.getUrl());
                    link.setCreatedAt(LocalDateTime.now());
                    link.setUpdatedAt(LocalDateTime.now());

                    return merchantSocialMediaLinkRepository.save(link);
                }))
                .map(saved -> {
                    log.info("✅ Merchant social link created successfully with id={}", saved.getMerchantSocialId());
                    return ApiResponse.<MerchantSocialMediaLinkResponse>builder()
                            .status("success")
                            .message("✅ Merchant social link created successfully!")
                            .data(MerchantSocialMediaLinkResponse.from(saved))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to create merchant social link", e);
                    return Mono.just(ApiResponse.<MerchantSocialMediaLinkResponse>builder()
                            .status("error")
                            .message(e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantSocialMediaLinkResponse>> update(UpdateMerchantSocialRequest request) {
        try {
            validateRequest(request);
        } catch (ConstraintViolationException e) {
            log.error("❌ Validation failed for update merchant social link", e);
            return Mono.just(ApiResponse.<MerchantSocialMediaLinkResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        if (request.getId() == null) {
            return Mono.just(ApiResponse.<MerchantSocialMediaLinkResponse>builder()
                    .status("error")
                    .message("id is required")
                    .data(null)
                    .build());
        }

        log.info("🔄 Updating merchant social link id={}", request.getId());

        return merchantSocialMediaLinkRepository.findById(request.getId().longValue())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Merchant social link not found")))
                .flatMap(link -> {
                    link.setMerchantDetailId(request.getMerchantDetailId());
                    link.setPlatform(request.getPlatform());
                    link.setUrl(request.getUrl());
                    link.setUpdatedAt(LocalDateTime.now());

                    return merchantSocialMediaLinkRepository.save(link);
                })
                .map(updated -> {
                    log.info("✅ Merchant social link updated successfully with id={}", updated.getMerchantSocialId());
                    return ApiResponse.<MerchantSocialMediaLinkResponse>builder()
                            .status("success")
                            .message("✅ Merchant social link updated successfully!")
                            .data(MerchantSocialMediaLinkResponse.from(updated))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to update merchant social link id={}", request.getId(), e);
                    return Mono.just(ApiResponse.<MerchantSocialMediaLinkResponse>builder()
                            .status("error")
                            .message(e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantSocialMediaLinkResponseDeleteAt>> trash(Integer id) {
        log.info("🗑️ Trashing merchant social link id={}", id);

        return merchantSocialMediaLinkRepository.trashed(id.longValue())
                .map(link -> ApiResponse.<MerchantSocialMediaLinkResponseDeleteAt>builder()
                        .status("success")
                        .message("🗑️ Merchant social link trashed successfully!")
                        .data(MerchantSocialMediaLinkResponseDeleteAt.from(link))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to trash merchant social link id={}", id, e);
                    return Mono.just(ApiResponse.<MerchantSocialMediaLinkResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to trash merchant social link: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantSocialMediaLinkResponseDeleteAt>> restore(Integer id) {
        log.info("♻️ Restoring merchant social link id={}", id);

        return merchantSocialMediaLinkRepository.restore(id.longValue())
                .map(link -> ApiResponse.<MerchantSocialMediaLinkResponseDeleteAt>builder()
                        .status("success")
                        .message("♻️ Merchant social link restored successfully!")
                        .data(MerchantSocialMediaLinkResponseDeleteAt.from(link))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore merchant social link id={}", id, e);
                    return Mono.just(ApiResponse.<MerchantSocialMediaLinkResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to restore merchant social link: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> delete(Integer id) {
        log.info("🧨 Permanently deleting merchant social link id={}", id);

        return merchantSocialMediaLinkRepository.deletePermanent(id.longValue())
                .map(deleted -> ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🧨 Merchant social link permanently deleted!")
                        .data(deleted)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to permanently delete merchant social link id={}", id, e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete merchant social link: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAll() {
        log.info("🔄 Restoring ALL trashed merchant social links");

        return merchantSocialMediaLinkRepository.restoreAllDeleted()
                .map(restored -> ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🔄 All merchant social links restored successfully!")
                        .data(restored)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore all merchant social links", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to restore all merchant social links: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAll() {
        log.info("💣 Permanently deleting ALL trashed merchant social links");

        return merchantSocialMediaLinkRepository.deleteAllDeleted()
                .map(deleted -> ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("💣 All merchant social links permanently deleted!")
                        .data(deleted)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to delete all merchant social links", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to delete all merchant social links: " + e.getMessage())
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