package com.sanedge.ecommerce.service.impl.slider;

import java.io.File;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.slider.CreateSliderRequest;
import com.sanedge.ecommerce.domain.requests.slider.UpdateSliderRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.slider.SliderResponse;
import com.sanedge.ecommerce.domain.responses.slider.SliderResponseDeleteAt;
import com.sanedge.ecommerce.exception.ResourceNotFoundException;
import com.sanedge.ecommerce.models.Slider;
import com.sanedge.ecommerce.repository.slider.SliderCommandRepository;
import com.sanedge.ecommerce.repository.slider.SliderQueryRepository;
import com.sanedge.ecommerce.service.FileService;
import com.sanedge.ecommerce.service.FolderService;
import com.sanedge.ecommerce.service.slider.SliderCommandService;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@RequiredArgsConstructor
@Service
public class SliderCommandImplService implements SliderCommandService {

    private final SliderCommandRepository sliderCommandRepository;
    private final SliderQueryRepository sliderQueryRepository;
    private final Validator validator;
    private final FileService fileService;
    private final FolderService folderService;

    private static final String SLIDER_BASE_PATH = "static/slider";

    @Override
    public Mono<ApiResponse<SliderResponse>> createSlider(CreateSliderRequest req) {
        try {
            validateRequest(req);
        } catch (ConstraintViolationException e) {
            log.error("❌ Validation failed for create slider: {}", req.getNama(), e);
            return Mono.just(ApiResponse.<SliderResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        log.info("🆕 Creating slider: {}", req.getNama());

        return Mono.fromCallable(() -> {
                    String folderPath = folderService.createFolder(SLIDER_BASE_PATH, req.getNama().replace(" ", "_"));
                    if (folderPath == null) {
                        throw new RuntimeException("Failed to create folder for slider");
                    }

                    String filePath = folderPath + File.separator + req.getFilePath().getOriginalFilename();
                    String savedPath = fileService.createFileImage(req.getFilePath(), filePath);
                    if (savedPath == null) {
                        throw new RuntimeException("Failed to save slider image");
                    }
                    return savedPath;
                })
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(savedPath -> {
                    Slider slider = new Slider();
                    slider.setName(req.getNama());
                    slider.setImage(savedPath);

                    return sliderCommandRepository.save(slider);
                })
                .map(saved -> ApiResponse.<SliderResponse>builder()
                        .status("success")
                        .message("Slider created successfully")
                        .data(SliderResponse.from(saved))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to create slider: {}", req.getNama(), e);
                    return Mono.just(ApiResponse.<SliderResponse>builder()
                            .status("error")
                            .message("Failed to create slider: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<SliderResponse>> updateSlider(UpdateSliderRequest req) {
        try {
            validateRequest(req);
        } catch (ConstraintViolationException e) {
            log.error("❌ Validation failed for update slider: {}", req.getId(), e);
            return Mono.just(ApiResponse.<SliderResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        log.info("✏️ Updating slider ID: {}", req.getId());

        return sliderQueryRepository.findById(req.getId().longValue())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Slider not found")))
                .flatMap(slider -> {
                    Mono<String> imageMono;

                    if (req.getFilePath() != null) {
                        imageMono = Mono.fromCallable(() -> {
                                    if (slider.getImage() != null) {
                                        fileService.deleteFileImage(slider.getImage());
                                    }
                                    String folderPath = folderService.createFolder(SLIDER_BASE_PATH,
                                            req.getNama().replace(" ", "_"));
                                    String filePath = folderPath + File.separator + req.getFilePath().getOriginalFilename();
                                    String savedPath = fileService.createFileImage(req.getFilePath(), filePath);
                                    if (savedPath == null) {
                                        throw new RuntimeException("Failed to update slider image");
                                    }
                                    return savedPath;
                                })
                                .subscribeOn(Schedulers.boundedElastic());
                    } else {
                        imageMono = Mono.justOrEmpty(slider.getImage());
                    }

                    return imageMono.flatMap(savedPath -> {
                        slider.setName(req.getNama());
                        slider.setImage(savedPath);
                        return sliderCommandRepository.save(slider);
                    });
                })
                .map(updated -> ApiResponse.<SliderResponse>builder()
                        .status("success")
                        .message("Slider updated successfully")
                        .data(SliderResponse.from(updated))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to update slider ID: {}", req.getId(), e);
                    return Mono.just(ApiResponse.<SliderResponse>builder()
                            .status("error")
                            .message("Failed to update slider: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<SliderResponseDeleteAt>> trashedSlider(Integer sliderId) {
        log.info("🗑️ Trashing slider id={}", sliderId);

        return sliderCommandRepository.trashed(sliderId.longValue())
                .map(slider -> ApiResponse.<SliderResponseDeleteAt>builder()
                        .status("success")
                        .message("🗑️ Slider trashed successfully!")
                        .data(SliderResponseDeleteAt.from(slider))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to trash slider id={}", sliderId, e);
                    return Mono.just(ApiResponse.<SliderResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to trash slider")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<SliderResponseDeleteAt>> restoreSlider(Integer sliderId) {
        log.info("♻️ Restoring slider id={}", sliderId);

        return sliderCommandRepository.restore(sliderId.longValue())
                .map(slider -> ApiResponse.<SliderResponseDeleteAt>builder()
                        .status("success")
                        .message("♻️ Slider restored successfully!")
                        .data(SliderResponseDeleteAt.from(slider))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore slider id={}", sliderId, e);
                    return Mono.just(ApiResponse.<SliderResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to restore slider")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteSliderPermanent(Integer sliderId) {
        log.info("🧨 Permanently deleting slider id={}", sliderId);

        return sliderCommandRepository.deletePermanent(sliderId.longValue())
                .map(deleted -> ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🧨 Slider permanently deleted!")
                        .data(deleted)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to permanently delete slider id={}", sliderId, e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete slider")
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAllSliders() {
        log.info("🔄 Restoring ALL trashed sliders");

        return sliderCommandRepository.restoreAllDeleted()
                .map(restored -> ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🔄 All sliders restored successfully!")
                        .data(restored)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore all sliders", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to restore all sliders")
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAllSlidersPermanent() {
        log.info("💣 Permanently deleting ALL trashed sliders");

        return sliderCommandRepository.deleteAllDeleted()
                .map(deleted -> ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("💣 All sliders permanently deleted!")
                        .data(deleted)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to delete all sliders", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to delete all sliders")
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
            log.warn("⚠️ Validation failed: {}", sb);
            throw new ConstraintViolationException("Validation failed: " + sb, violations);
        }
    }
}