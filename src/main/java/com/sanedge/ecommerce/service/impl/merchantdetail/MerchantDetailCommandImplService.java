package com.sanedge.ecommerce.service.impl.merchantdetail;

import java.io.File;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.merchantdetail.CreateMerchantDetailRequest;
import com.sanedge.ecommerce.domain.requests.merchantdetail.UpdateMerchantDetailRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.merchantdetail.MerchantDetailResponse;
import com.sanedge.ecommerce.domain.responses.merchantdetail.MerchantDetailResponseDeleteAt;
import com.sanedge.ecommerce.models.merchant.MerchantDetail;
import com.sanedge.ecommerce.repository.merchantdetail.MerchantDetailCommandRepository;
import com.sanedge.ecommerce.repository.merchantdetail.MerchantDetailQueryRepository;
import com.sanedge.ecommerce.service.FileService;
import com.sanedge.ecommerce.service.FolderService;
import com.sanedge.ecommerce.service.merchantdetail.MerchantDetailCommandService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantDetailCommandImplService implements MerchantDetailCommandService {

    private final MerchantDetailQueryRepository merchantDetailQueryRepository;
    private final FolderService folderService;
    private final FileService fileService;
    private final MerchantDetailCommandRepository merchantDetailCommandRepository;

    private static final String MERCHANT_BASE_PATH = "static/merchant-detail";

    @Override
    public Mono<ApiResponse<MerchantDetailResponse>> createMerchant(CreateMerchantDetailRequest req) {
        log.info("🆕 Creating merchant detail: {}", req);

        return Mono.fromCallable(() -> {
            String folderPath = folderService.createFolder(MERCHANT_BASE_PATH, "merchant_" + req.getMerchantId());
            if (folderPath == null) {
                throw new RuntimeException("Failed to create folder for merchant");
            }

            String coverPath = folderPath + File.separator + req.getCoverImageUrl().getOriginalFilename();
            String savedCover = fileService.createFileImage(req.getCoverImageUrl(), coverPath);
            if (savedCover == null) {
                throw new RuntimeException("Failed to save cover image");
            }

            String logoPath = folderPath + File.separator + req.getLogoUrl().getOriginalFilename();
            String savedLogo = fileService.createFileImage(req.getLogoUrl(), logoPath);
            if (savedLogo == null) {
                throw new RuntimeException("Failed to save logo image");
            }
            
            return new PathResult(savedCover, savedLogo);
        })
        .subscribeOn(Schedulers.boundedElastic())
        .flatMap(paths -> {
            MerchantDetail entity = new MerchantDetail();
            entity.setMerchantId(req.getMerchantId());
            entity.setDisplayName(req.getDisplayName());
            entity.setShortDescription(req.getShortDescription());
            entity.setWebsiteUrl(req.getWebsiteUrl());
            entity.setCoverImageUrl(paths.cover);
            entity.setLogoUrl(paths.logo);

            return merchantDetailCommandRepository.save(entity);
        })
        .map(saved -> ApiResponse.<MerchantDetailResponse>builder()
                .status("success")
                .message("✅ Merchant detail created successfully!")
                .data(MerchantDetailResponse.from(saved))
                .build())
        .onErrorResume(e -> {
            log.error("💥 Failed to create merchant detail: {}", req, e);
            return Mono.just(ApiResponse.<MerchantDetailResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        });
    }

        @Override
    public Mono<ApiResponse<MerchantDetailResponse>> updateMerchant(UpdateMerchantDetailRequest req) {
        log.info("✏️ Updating merchant detail id={}", req.getMerchantDetailId());

        return merchantDetailQueryRepository.findById(req.getMerchantDetailId().longValue())
                .switchIfEmpty(Mono.error(new RuntimeException("Merchant detail not found"))) 
                .flatMap(existing -> {
                    return Mono.fromCallable(() -> {
                        if (existing.getCoverImageUrl() != null) {
                            fileService.deleteFileImage(existing.getCoverImageUrl());
                        }
                        if (existing.getLogoUrl() != null) {
                            fileService.deleteFileImage(existing.getLogoUrl());
                        }

                        String folderPath = folderService.createFolder(MERCHANT_BASE_PATH, "merchant_" + existing.getMerchantId());
                        
                        String coverPath = folderPath + File.separator + req.getCoverImageUrl().getOriginalFilename();
                        String savedCover = fileService.createFileImage(req.getCoverImageUrl(), coverPath);

                        String logoPath = folderPath + File.separator + req.getLogoUrl().getOriginalFilename();
                        String savedLogo = fileService.createFileImage(req.getLogoUrl(), logoPath);

                        return new PathResult(savedCover, savedLogo);
                    })
                    .subscribeOn(Schedulers.boundedElastic())
                    .flatMap(paths -> {
                        existing.setDisplayName(req.getDisplayName());
                        existing.setShortDescription(req.getShortDescription());
                        existing.setWebsiteUrl(req.getWebsiteUrl());
                        existing.setCoverImageUrl(paths.cover);
                        existing.setLogoUrl(paths.logo);

                        return merchantDetailCommandRepository.save(existing);
                    });
                })
                .map(updated -> ApiResponse.<MerchantDetailResponse>builder()
                        .status("success")
                        .message("✅ Merchant detail updated successfully!")
                        .data(MerchantDetailResponse.from(updated))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to update merchant detail id={}", req.getMerchantDetailId(), e);
                    return Mono.just(ApiResponse.<MerchantDetailResponse>builder()
                            .status("error")
                            .message(e.getMessage())
                            .build());
                });
    }
    
    private record PathResult(String cover, String logo) {}

    @Override
    public Mono<ApiResponse<MerchantDetailResponseDeleteAt>> trashedMerchant(Integer merchantID) {
        log.info("🗑️ Trashing merchant detail id={}", merchantID);

        return merchantDetailCommandRepository.trashed(merchantID.longValue())
                .map(updated -> ApiResponse.<MerchantDetailResponseDeleteAt>builder()
                        .status("success")
                        .message("🗑️ Merchant detail trashed successfully!")
                        .data(MerchantDetailResponseDeleteAt.from(updated))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to trash merchant detail id={}", merchantID, e);
                    return Mono.just(ApiResponse.<MerchantDetailResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to trash merchant detail: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantDetailResponseDeleteAt>> restoreMerchant(Integer merchantID) {
        log.info("♻️ Restoring merchant detail id={}", merchantID);

        return merchantDetailCommandRepository.restore(merchantID.longValue())
                .map(updated -> ApiResponse.<MerchantDetailResponseDeleteAt>builder()
                        .status("success")
                        .message("♻️ Merchant detail restored successfully!")
                        .data(MerchantDetailResponseDeleteAt.from(updated))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore merchant detail id={}", merchantID, e);
                    return Mono.just(ApiResponse.<MerchantDetailResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to restore merchant detail: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteMerchantPermanent(Integer merchantID) {
        log.info("🗑️ Permanently deleting merchant detail id={}", merchantID);

        return merchantDetailQueryRepository.deleteById(merchantID.longValue())
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("✅ Merchant detail permanently deleted")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to permanently delete merchant detail id={}", merchantID, e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete merchant detail: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAllMerchant() {
        log.info("♻️ Restoring all trashed merchant details");

        return merchantDetailCommandRepository.restoreAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("✅ All trashed merchant details restored")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore all merchants", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to restore all merchants: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAllMerchantPermanent() {
        log.info("🗑️ Permanently deleting all trashed merchant details");

        return merchantDetailCommandRepository.deleteAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("✅ All trashed merchant details permanently deleted")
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