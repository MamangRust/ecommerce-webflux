package com.sanedge.ecommerce.service.impl.merchantpolicy;

import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.merchantpolicy.CreateMerchantPolicyRequest;
import com.sanedge.ecommerce.domain.requests.merchantpolicy.UpdateMerchantPolicyRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.merchantpolicy.MerchantPoliciesResponse;
import com.sanedge.ecommerce.domain.responses.merchantpolicy.MerchantPoliciesResponseDeleteAt;
import com.sanedge.ecommerce.models.merchant.MerchantPolicy;
import com.sanedge.ecommerce.repository.merchant.MerchantQueryRepository;
import com.sanedge.ecommerce.repository.merchantpolicy.MerchantPolicyCommandRepository;
import com.sanedge.ecommerce.service.merchantpolicy.MerchantPolicyCommandService;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class MerchantPolicyCommandImplService implements MerchantPolicyCommandService {

    private final MerchantQueryRepository merchantQueryRepository;
    private final MerchantPolicyCommandRepository merchantPolicyCommandRepository;
    private final Validator validator;

    @Override
    public Mono<ApiResponse<MerchantPoliciesResponse>> create(CreateMerchantPolicyRequest request) {
        try {
            validateRequest(request);
        } catch (ConstraintViolationException e) {
            return Mono.just(ApiResponse.<MerchantPoliciesResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        log.info("🆕 Creating merchant policy for merchantId={} title={}", request.getMerchantId(), request.getTitle());

        return merchantQueryRepository.findById(request.getMerchantId().longValue())
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("⚠️ Merchant not found with id={}", request.getMerchantId());
                    return Mono.error(new RuntimeException("Merchant not found with id " + request.getMerchantId()));
                }))
                .flatMap(merchant -> {
                    MerchantPolicy policy = new MerchantPolicy();
                    policy.setMerchantId(request.getMerchantId());
                    policy.setPolicyType(request.getPolicyType());
                    policy.setTitle(request.getTitle());
                    policy.setDescription(request.getDescription());
                    policy.setCreatedAt(LocalDateTime.now());
                    policy.setUpdatedAt(LocalDateTime.now());

                    return merchantPolicyCommandRepository.save(policy);
                })
                .map(saved -> ApiResponse.<MerchantPoliciesResponse>builder()
                        .status("success")
                        .message("✅ Merchant policy created successfully!")
                        .data(MerchantPoliciesResponse.from(saved))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to create merchant policy for merchantId={}", request.getMerchantId(), e);
                    return Mono.just(ApiResponse.<MerchantPoliciesResponse>builder()
                            .status("error")
                            .message(e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantPoliciesResponse>> update(UpdateMerchantPolicyRequest request) {
        try {
            validateRequest(request);
        } catch (ConstraintViolationException e) {
            return Mono.just(ApiResponse.<MerchantPoliciesResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        log.info("✏️ Updating merchant policy id={}", request.getMerchantPolicyId());

        return merchantPolicyCommandRepository.findById(request.getMerchantPolicyId().longValue())
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("⚠️ Merchant policy not found id={}", request.getMerchantPolicyId());
                    return Mono.error(new RuntimeException("Merchant policy not found"));
                }))
                .flatMap(policy -> {
                    policy.setPolicyType(request.getPolicyType());
                    policy.setTitle(request.getTitle());
                    policy.setDescription(request.getDescription());
                    policy.setUpdatedAt(LocalDateTime.now());

                    return merchantPolicyCommandRepository.save(policy);
                })
                .map(updated -> ApiResponse.<MerchantPoliciesResponse>builder()
                        .status("success")
                        .message("✅ Merchant policy updated successfully!")
                        .data(MerchantPoliciesResponse.from(updated))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to update merchant policy id={}", request.getMerchantPolicyId(), e);
                    return Mono.just(ApiResponse.<MerchantPoliciesResponse>builder()
                            .status("error")
                            .message(e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantPoliciesResponseDeleteAt>> trash(Integer id) {
        log.info("🗑️ Trashing merchant policy id={}", id);

        return merchantPolicyCommandRepository.trashed(id.longValue())
                .map(policy -> ApiResponse.<MerchantPoliciesResponseDeleteAt>builder()
                        .status("success")
                        .message("🗑️ Merchant policy trashed successfully!")
                        .data(MerchantPoliciesResponseDeleteAt.from(policy))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to trash merchant policy id={}", id, e);
                    return Mono.just(ApiResponse.<MerchantPoliciesResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to trash merchant policy: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantPoliciesResponseDeleteAt>> restore(Integer id) {
        log.info("♻️ Restoring merchant policy id={}", id);

        return merchantPolicyCommandRepository.restore(id.longValue())
                .map(policy -> ApiResponse.<MerchantPoliciesResponseDeleteAt>builder()
                        .status("success")
                        .message("♻️ Merchant policy restored successfully!")
                        .data(MerchantPoliciesResponseDeleteAt.from(policy))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore merchant policy id={}", id, e);
                    return Mono.just(ApiResponse.<MerchantPoliciesResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to restore merchant policy: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> delete(Integer id) {
        log.info("🧨 Permanently deleting merchant policy id={}", id);

        return merchantPolicyCommandRepository.deletePermanent(id.longValue())
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🧨 Merchant policy permanently deleted!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to permanently delete merchant policy id={}", id, e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete merchant policy: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAll() {
        log.info("🔄 Restoring ALL trashed merchant policies");

        return merchantPolicyCommandRepository.restoreAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🔄 All merchant policies restored successfully!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore all merchant policies", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to restore all merchant policies: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAll() {
        log.info("💣 Permanently deleting ALL trashed merchant policies");

        return merchantPolicyCommandRepository.deleteAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("💣 All merchant policies permanently deleted!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to delete all merchant policies", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to delete all merchant policies: " + e.getMessage())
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