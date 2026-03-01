package com.sanedge.ecommerce.service.impl.merchantbusiness;

import java.util.Set;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.merchantbusiness.CreateMerchantBusinessRequest;
import com.sanedge.ecommerce.domain.requests.merchantbusiness.UpdateMerchantBusinessRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.merchantbusiness.MerchantBusinessResponse;
import com.sanedge.ecommerce.domain.responses.merchantbusiness.MerchantBusinessResponseDeleteAt;
import com.sanedge.ecommerce.exception.ResourceNotFoundException;
import com.sanedge.ecommerce.models.merchant.MerchantBusinessInformation;
import com.sanedge.ecommerce.repository.merchant.MerchantQueryRepository;
import com.sanedge.ecommerce.repository.merchantbusiness.MerchantBusinessCommandRepository;
import com.sanedge.ecommerce.repository.merchantbusiness.MerchantBusinessQueryRepository;
import com.sanedge.ecommerce.service.merchantbusiness.MerchantBusinessCommandService;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class MerchantBusinessCommandImplService implements MerchantBusinessCommandService {

    private final MerchantBusinessCommandRepository merchantBusinessCommandRepository;
    private final MerchantBusinessQueryRepository merchantBusinessQueryRepository;
    private final MerchantQueryRepository merchantQueryRepository;
    private final Validator validator;

    @Override
    public Mono<ApiResponse<MerchantBusinessResponse>> createMerchantBusiness(CreateMerchantBusinessRequest req) {
        log.info("🆕 Creating merchant business info for merchant ID: {}", req.getMerchantId());

        try {
            validateRequest(req);
        } catch (ConstraintViolationException e) {
            return Mono.just(ApiResponse.<MerchantBusinessResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        return merchantQueryRepository.findById(req.getMerchantId().longValue())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Merchant not found with id " + req.getMerchantId())))
                .flatMap(merchant -> {
                    MerchantBusinessInformation business = MerchantBusinessInformation.fromCreateRequest(req);
                    return merchantBusinessCommandRepository.save(business);
                })
                .map(saved -> ApiResponse.<MerchantBusinessResponse>builder()
                        .status("success")
                        .message("Merchant business info created successfully")
                        .data(MerchantBusinessResponse.from(saved))
                        .build())
                .onErrorResume(e -> {
                    log.error("❌ Failed to create merchant business info: {}", e.getMessage(), e);
                    String message = e instanceof ResourceNotFoundException ? e.getMessage()
                            : "Failed to create merchant business info: " + e.getMessage();
                    return Mono.just(ApiResponse.<MerchantBusinessResponse>builder()
                            .status("error")
                            .message(message)
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantBusinessResponse>> updateMerchantBusiness(UpdateMerchantBusinessRequest req) {
        log.info("✏️ Updating merchant business info ID: {}", req.getMerchantBusinessInfoId());

        try {
            validateRequest(req);
        } catch (ConstraintViolationException e) {
            return Mono.just(ApiResponse.<MerchantBusinessResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        return merchantBusinessQueryRepository.findMerchantBusinessInformationById(req.getMerchantBusinessInfoId())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Merchant business info not found with id " + req.getMerchantBusinessInfoId())))
                .flatMap(business -> {
                    business.fromUpdateRequest(req); 
                    return merchantBusinessCommandRepository.save(business);
                })
                .map(updated -> ApiResponse.<MerchantBusinessResponse>builder()
                        .status("success")
                        .message("Merchant business info updated successfully")
                        .data(MerchantBusinessResponse.from(updated))
                        .build())
                .onErrorResume(e -> {
                    log.error("❌ Failed to update merchant business info: {}", e.getMessage(), e);
                    String message = e instanceof ResourceNotFoundException ? e.getMessage()
                            : "Failed to update merchant business info: " + e.getMessage();
                    return Mono.just(ApiResponse.<MerchantBusinessResponse>builder()
                            .status("error")
                            .message(message)
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantBusinessResponseDeleteAt>> trashedMerchantBusiness(Integer merchantBusinessInfoId) {
        log.info("🗑️ Soft deleting merchant business info ID: {}", merchantBusinessInfoId);

        return merchantBusinessCommandRepository.trashed(merchantBusinessInfoId.intValue())
                .map(business -> ApiResponse.<MerchantBusinessResponseDeleteAt>builder()
                        .status("success")
                        .message("Merchant business info trashed successfully")
                        .data(MerchantBusinessResponseDeleteAt.from(business))
                        .build())
                .onErrorResume(e -> {
                    log.error("❌ Failed to trash merchant business info: {}", e.getMessage(), e);
                    return Mono.just(ApiResponse.<MerchantBusinessResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to trash merchant business info: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantBusinessResponseDeleteAt>> restoreMerchantBusiness(Integer merchantBusinessInfoId) {
        log.info("♻️ Restoring merchant business info ID: {}", merchantBusinessInfoId);

        return merchantBusinessCommandRepository.restore(merchantBusinessInfoId.intValue())
                .map(business -> ApiResponse.<MerchantBusinessResponseDeleteAt>builder()
                        .status("success")
                        .message("Merchant business info restored successfully")
                        .data(MerchantBusinessResponseDeleteAt.from(business))
                        .build())
                .onErrorResume(e -> {
                    log.error("❌ Failed to restore merchant business info: {}", e.getMessage(), e);
                    return Mono.just(ApiResponse.<MerchantBusinessResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to restore merchant business info: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteMerchantBusinessPermanent(Integer merchantBusinessInfoId) {
        log.warn("❌ Permanently deleting merchant business info ID: {}", merchantBusinessInfoId);

        return merchantBusinessCommandRepository.deletePermanent(merchantBusinessInfoId.intValue())
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("Merchant business info permanently deleted")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("❌ Failed to permanently delete merchant business info: {}", e.getMessage(), e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete merchant business info: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAllMerchantBusiness() {
        log.info("♻️ Restoring all trashed merchant business info");

        return merchantBusinessCommandRepository.restoreAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("All trashed merchant business info restored")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("❌ Failed to restore all merchant business info: {}", e.getMessage(), e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to restore all merchant business info: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAllMerchantBusinessPermanent() {
        log.warn("❌ Permanently deleting all trashed merchant business info");

        return merchantBusinessCommandRepository.deleteAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("All trashed merchant business info permanently deleted")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("❌ Failed to permanently delete all merchant business info: {}", e.getMessage(), e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete all merchant business info: " + e.getMessage())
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