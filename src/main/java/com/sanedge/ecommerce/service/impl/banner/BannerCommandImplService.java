package com.sanedge.ecommerce.service.impl.banner;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.banner.CreateBannerRequest;
import com.sanedge.ecommerce.domain.requests.banner.UpdateBannerRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.banner.BannerResponse;
import com.sanedge.ecommerce.domain.responses.banner.BannerResponseDeleteAt;
import com.sanedge.ecommerce.exception.ResourceNotFoundException;
import com.sanedge.ecommerce.models.Banner;
import com.sanedge.ecommerce.repository.banner.BannerCommandRepository;
import com.sanedge.ecommerce.repository.banner.BannerQueryRepository;
import com.sanedge.ecommerce.service.banner.BannerCommandService;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class BannerCommandImplService implements BannerCommandService {

    private final BannerQueryRepository bannerQueryRepository;
    private final BannerCommandRepository bannerCommandRepository;
    private final Validator validator;

    @Override
    public Mono<ApiResponse<BannerResponse>> createBanner(CreateBannerRequest req) {
        // Validate synchronously first
        try {
            validateRequest(req);
        } catch (ConstraintViolationException e) {
            return Mono.just(ApiResponse.<BannerResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        log.info("🆕 Creating banner name={}", req.getName());

        return bannerQueryRepository.findByName(req.getName())
                .flatMap(b -> {
                    log.warn("❌ Banner creation failed. Banner name '{}' already exists", req.getName());
                    return Mono.error(new IllegalArgumentException(
                            "Banner with name '" + req.getName() + "' already exists"));
                })
                .switchIfEmpty(Mono.defer(() -> {
                    Banner banner = new Banner();
                    banner.setName(req.getName());
                    banner.setStartDate(LocalDate.parse(req.getStartDate()));
                    banner.setEndDate(LocalDate.parse(req.getEndDate()));
                    banner.setStartTime(LocalTime.parse(req.getStartTime()));
                    banner.setEndTime(LocalTime.parse(req.getEndTime()));
                    banner.setIsActive(req.getIsActive());
                    banner.setCreatedAt(LocalDateTime.now());
                    banner.setUpdatedAt(LocalDateTime.now());

                    return bannerCommandRepository.save(banner);
                }))
                .map((savedBanner) -> {
                    Banner banner = (Banner) savedBanner;

                    BannerResponse response = BannerResponse.from(banner);
                    log.info("✅ Banner created successfully with id={}", response.getId());
                    return ApiResponse.<BannerResponse>builder()
                            .status("success")
                            .message("✅ Banner created successfully!")
                            .data(response)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to create banner", e);
                    return Mono.just(ApiResponse.<BannerResponse>builder()
                            .status("error")
                            .message(e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<BannerResponse>> updateBanner(UpdateBannerRequest req) {
        try {
            validateRequest(req);
        } catch (ConstraintViolationException e) {
            return Mono.just(ApiResponse.<BannerResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        if (req.getBannerID() == null) {
            return Mono.just(ApiResponse.<BannerResponse>builder()
                    .status("error")
                    .message("banner_id is required")
                    .data(null)
                    .build());
        }

        log.info("🔄 Updating banner id={}", req.getBannerID());

        return bannerCommandRepository.findById(req.getBannerID().longValue())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Banner not found")))
                .flatMap(banner -> {
                    banner.setName(req.getName());
                    banner.setStartDate(LocalDate.parse(req.getStartDate()));
                    banner.setEndDate(LocalDate.parse(req.getEndDate()));
                    banner.setStartTime(LocalTime.parse(req.getStartTime()));
                    banner.setEndTime(LocalTime.parse(req.getEndTime()));
                    banner.setIsActive(req.getIsActive());
                    banner.setUpdatedAt(LocalDateTime.now());

                    return bannerCommandRepository.save(banner);
                })
                .map(updatedBanner -> {
                    BannerResponse response = BannerResponse.from(updatedBanner);
                    log.info("✅ Banner updated successfully with id={}", response.getId());
                    return ApiResponse.<BannerResponse>builder()
                            .status("success")
                            .message("✅ Banner updated successfully!")
                            .data(response)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to update banner id={}", req.getBannerID(), e);
                    return Mono.just(ApiResponse.<BannerResponse>builder()
                            .status("error")
                            .message(e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<BannerResponseDeleteAt>> trashedBanner(Integer bannerId) {
        log.info("🗑️ Trashing banner id={}", bannerId);

        return bannerCommandRepository.trashed(bannerId.longValue())
                .map(banner -> ApiResponse.<BannerResponseDeleteAt>builder()
                        .status("success")
                        .message("🗑️ Banner trashed successfully!")
                        .data(BannerResponseDeleteAt.from(banner))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to trash banner id={}", bannerId, e);
                    return Mono.just(ApiResponse.<BannerResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to trash banner: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<BannerResponseDeleteAt>> restoreBanner(Integer bannerId) {
        log.info("♻️ Restoring banner id={}", bannerId);

        return bannerCommandRepository.restore(bannerId.longValue())
                .map(banner -> ApiResponse.<BannerResponseDeleteAt>builder()
                        .status("success")
                        .message("♻️ Banner restored successfully!")
                        .data(BannerResponseDeleteAt.from(banner))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore banner id={}", bannerId, e);
                    return Mono.just(ApiResponse.<BannerResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to restore banner: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteBannerPermanent(Integer bannerId) {
        log.info("🧨 Permanently deleting banner id={}", bannerId);

        return bannerCommandRepository.deletePermanent(bannerId.longValue())
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🧨 Banner permanently deleted!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to permanently delete banner id={}", bannerId, e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete banner: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAllBanner() {
        log.info("🔄 Restoring ALL trashed banners");

        return bannerCommandRepository.restoreAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🔄 All banners restored successfully!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore all banners", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to restore all banners: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAllBannerPermanent() {
        log.info("💣 Permanently deleting ALL trashed banners");

        return bannerCommandRepository.deleteAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("💣 All banners permanently deleted!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to delete all banners", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to delete all banners: " + e.getMessage())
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