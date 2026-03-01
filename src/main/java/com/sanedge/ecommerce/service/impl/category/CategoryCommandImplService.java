package com.sanedge.ecommerce.service.impl.category;

import java.io.File;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.category.CreateCategoryRequest;
import com.sanedge.ecommerce.domain.requests.category.UpdateCategoryRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoryResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoryResponseDeleteAt;
import com.sanedge.ecommerce.models.category.Category;
import com.sanedge.ecommerce.repository.category.CategoryCommandRepository;
import com.sanedge.ecommerce.repository.category.CategoryQueryRepository;
import com.sanedge.ecommerce.service.FileService;
import com.sanedge.ecommerce.service.FolderService;
import com.sanedge.ecommerce.service.category.CategoryCommandService;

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
public class CategoryCommandImplService implements CategoryCommandService {

    private final CategoryCommandRepository categoryCommandRepository;
    private final CategoryQueryRepository categoryQueryRepository;
    private final Validator validator;
    private final FileService fileService;
    private final FolderService folderService;

    private static final String CATEGORY_BASE_PATH = "static/category";

    @Override
    public Mono<ApiResponse<CategoryResponse>> createCategory(CreateCategoryRequest req) {
        log.info("🆕 Creating category: {}", req.getName());

        return Mono.fromCallable(() -> {
            String folderPath = folderService.createFolder(CATEGORY_BASE_PATH, req.getSlugCategory());
            if (folderPath == null) {
                throw new RuntimeException("Failed to create folder for category");
            }

            String filePath = folderPath + File.separator + req.getImageCategory().getOriginalFilename();
            String savedPath = fileService.createFileImage(req.getImageCategory(), filePath);
            if (savedPath == null) {
                throw new RuntimeException("Failed to save category image");
            }
            return savedPath;
        })
                .subscribeOn(Schedulers.boundedElastic()) 
                .flatMap(savedPath -> {
                    Category category = new Category();
                    category.setName(req.getName());
                    category.setDescription(req.getDescription());
                    category.setSlugCategory(req.getSlugCategory());
                    category.setImageCategory(savedPath);

                    return categoryCommandRepository.save(category);
                })
                .map(saved -> ApiResponse.<CategoryResponse>builder()
                        .status("success")
                        .message("Category created successfully")
                        .data(CategoryResponse.from(saved))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to create category: {}", e.getMessage(), e);
                    return Mono.just(ApiResponse.<CategoryResponse>builder()
                            .status("error")
                            .message(e.getMessage())
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<CategoryResponse>> updateCategory(UpdateCategoryRequest req) {
        log.info("✏️ Updating category ID: {}", req.getCategoryId());

        try {
            validateRequest(req);
        } catch (ConstraintViolationException e) {
            return Mono.just(ApiResponse.<CategoryResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .build());
        }

        return categoryQueryRepository.findCategoryById(req.getCategoryId().longValue())
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Category not found with ID: {}", req.getCategoryId());
                    return Mono.error(new RuntimeException("Category not found"));
                }))
                .flatMap(category -> {
                    return Mono.fromCallable(() -> {
                        if (category.getImageCategory() != null) {
                            fileService.deleteFileImage(category.getImageCategory());
                        }

                        String folderPath = folderService.createFolder(CATEGORY_BASE_PATH, req.getSlugCategory());
                        String filePath = folderPath + File.separator + req.getImageCategory().getOriginalFilename();
                        String savedPath = fileService.createFileImage(req.getImageCategory(), filePath);

                        if (savedPath == null) {
                            throw new RuntimeException("Failed to save new category image");
                        }
                        return savedPath;
                    })
                            .subscribeOn(Schedulers.boundedElastic())
                            .flatMap(savedPath -> {
                                category.setName(req.getName());
                                category.setDescription(req.getDescription());
                                category.setSlugCategory(req.getSlugCategory());
                                category.setImageCategory(savedPath);

                                return categoryCommandRepository.save(category);
                            });
                })
                .map(updated -> ApiResponse.<CategoryResponse>builder()
                        .status("success")
                        .message("Category updated successfully")
                        .data(CategoryResponse.from(updated))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to update category: {}", e.getMessage(), e);
                    return Mono.just(ApiResponse.<CategoryResponse>builder()
                            .status("error")
                            .message(e.getMessage())
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<CategoryResponseDeleteAt>> trashedCategory(Integer categoryId) {
        log.info("🗑️ Trashing category id={}", categoryId);

        return categoryCommandRepository.trashed(categoryId.longValue())
                .map(category -> ApiResponse.<CategoryResponseDeleteAt>builder()
                        .status("success")
                        .message("🗑️ Category trashed successfully!")
                        .data(CategoryResponseDeleteAt.from(category))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to trash category id={}: {}", categoryId, e.getMessage(), e);
                    return Mono.just(ApiResponse.<CategoryResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to trash category: " + e.getMessage())
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<CategoryResponseDeleteAt>> restoreCategory(Integer categoryId) {
        log.info("♻️ Restoring category id={}", categoryId);

        return categoryCommandRepository.restore(categoryId.longValue())
                .map(category -> ApiResponse.<CategoryResponseDeleteAt>builder()
                        .status("success")
                        .message("♻️ Category restored successfully!")
                        .data(CategoryResponseDeleteAt.from(category))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore category id={}: {}", categoryId, e.getMessage(), e);
                    return Mono.just(ApiResponse.<CategoryResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to restore category: " + e.getMessage())
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteCategoryPermanent(Integer categoryId) {
        log.info("🧨 Permanently deleting category id={}", categoryId);

        return categoryCommandRepository.deletePermanent(categoryId.longValue())
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🧨 Category permanently deleted!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to permanently delete category id={}: {}", categoryId, e.getMessage(), e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete category: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAllCategories() {
        log.info("🔄 Restoring ALL trashed categories");

        return categoryCommandRepository.restoreAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🔄 All categories restored successfully!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore all categories: {}", e.getMessage(), e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to restore all categories: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAllCategoriesPermanent() {
        log.info("💣 Permanently deleting ALL trashed categories");

        return categoryCommandRepository.deleteAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("💣 All categories permanently deleted!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to delete all categories: {}", e.getMessage(), e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to delete all categories: " + e.getMessage())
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