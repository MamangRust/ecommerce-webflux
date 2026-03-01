package com.sanedge.ecommerce.service.impl.product;

import java.io.File;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.product.CreateProductRequest;
import com.sanedge.ecommerce.domain.requests.product.UpdateProductRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.product.ProductResponse;
import com.sanedge.ecommerce.domain.responses.product.ProductResponseDeleteAt;
import com.sanedge.ecommerce.exception.ResourceNotFoundException;
import com.sanedge.ecommerce.models.Product;
import com.sanedge.ecommerce.repository.merchant.MerchantQueryRepository;
import com.sanedge.ecommerce.repository.product.ProductCommandRepository;
import com.sanedge.ecommerce.repository.product.ProductQueryRepository;
import com.sanedge.ecommerce.service.FileService;
import com.sanedge.ecommerce.service.FolderService;
import com.sanedge.ecommerce.service.product.ProductCommandService;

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
public class ProductCommandImplService implements ProductCommandService {
    private final ProductCommandRepository productCommandRepository;
    private final ProductQueryRepository productQueryRepository;
    private final MerchantQueryRepository merchantQueryRepository;
    private final Validator validator;
    private final FileService fileService;
    private final FolderService folderService;

    private static final String PRODUCT_BASE_PATH = "static/product";

    @Override
    public Mono<ApiResponse<ProductResponse>> createProduct(CreateProductRequest req) {
        try {
            validateRequest(req);
        } catch (ConstraintViolationException e) {
            log.error("❌ Validation failed for create product: {}", req.getName(), e);
            return Mono.just(ApiResponse.<ProductResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        log.info("🆕 Creating product: {}", req.getName());

        return Mono.fromCallable(() -> {
                    String folderPath = folderService.createFolder(PRODUCT_BASE_PATH, req.getSlugProduct());
                    if (folderPath == null) {
                        throw new RuntimeException("Failed to create folder for product");
                    }

                    String filePath = folderPath + File.separator + req.getImageProduct().getOriginalFilename();
                    String savedPath = fileService.createFileImage(req.getImageProduct(), filePath);
                    if (savedPath == null) {
                        throw new RuntimeException("Failed to save product image");
                    }
                    return savedPath;
                })
                .subscribeOn(Schedulers.boundedElastic()) 
                .flatMap(savedPath -> {
                    Product product = new Product();
                    product.setMerchantId(req.getMerchantId());
                    product.setCategoryId(req.getCategoryId());
                    product.setName(req.getName());
                    product.setDescription(req.getDescription());
                    product.setPrice(req.getPrice());
                    product.setCountInStock(req.getCountInStock());
                    product.setBrand(req.getBrand());
                    product.setWeight(req.getWeight());
                    product.setRating(req.getRating().floatValue());
                    product.setSlugProduct(req.getSlugProduct());
                    product.setImageProduct(savedPath);

                    return productCommandRepository.save(product);
                })
                .map(saved -> ApiResponse.<ProductResponse>builder()
                        .status("success")
                        .message("Product created successfully")
                        .data(ProductResponse.from(saved))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to create product: {}", req.getName(), e);
                    return Mono.just(ApiResponse.<ProductResponse>builder()
                            .status("error")
                            .message("Failed to create product: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<ProductResponse>> updateProduct(UpdateProductRequest req) {
        try {
            validateRequest(req);
        } catch (ConstraintViolationException e) {
            log.error("❌ Validation failed for update product: {}", req.getProductId(), e);
            return Mono.just(ApiResponse.<ProductResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        log.info("✏️ Updating product ID: {}", req.getProductId());

        return productQueryRepository.findProductById(req.getProductId().longValue())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product not found")))
                .flatMap(product -> {
                    return merchantQueryRepository.findMerchantById(req.getMerchantId().longValue())
                            .switchIfEmpty(Mono.error(new ResourceNotFoundException("Merchant not found")))
                            .flatMap(merchant -> {
                                Mono<String> imageMono;
                                if (req.getImageProduct() != null) {
                                    imageMono = Mono.fromCallable(() -> {
                                        if (product.getImageProduct() != null) {
                                            fileService.deleteFileImage(product.getImageProduct());
                                        }
                                        String folderPath = folderService.createFolder(PRODUCT_BASE_PATH, req.getSlugProduct());
                                        String filePath = folderPath + File.separator + req.getImageProduct().getOriginalFilename();
                                        return fileService.createFileImage(req.getImageProduct(), filePath);
                                    }).subscribeOn(Schedulers.boundedElastic()); 
                                } else {
                                    imageMono = Mono.justOrEmpty(product.getImageProduct());
                                }

                                return imageMono.flatMap(savedPath -> {
                                    product.setMerchantId(req.getMerchantId());
                                    product.setCategoryId(req.getCategoryId());
                                    product.setName(req.getName());
                                    product.setDescription(req.getDescription());
                                    product.setPrice(req.getPrice());
                                    product.setCountInStock(req.getCountInStock());
                                    product.setBrand(req.getBrand());
                                    product.setWeight(req.getWeight());
                                    product.setRating(req.getRating().floatValue());
                                    product.setSlugProduct(req.getSlugProduct());
                                    product.setImageProduct(savedPath);

                                    return productCommandRepository.save(product);
                                });
                            });
                })
                .map(updated -> ApiResponse.<ProductResponse>builder()
                        .status("success")
                        .message("Product updated successfully")
                        .data(ProductResponse.from(updated))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to update product ID: {}", req.getProductId(), e);
                    return Mono.just(ApiResponse.<ProductResponse>builder()
                            .status("error")
                            .message("Failed to update product")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<ProductResponseDeleteAt>> trashedProduct(Integer productId) {
        log.info("🗑️ Trashing product ID: {}", productId);

        return productCommandRepository.trashed(productId.longValue())
                .map(product -> ApiResponse.<ProductResponseDeleteAt>builder()
                        .status("success")
                        .message("Product trashed successfully")
                        .data(ProductResponseDeleteAt.from(product))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to trash product ID: {}", productId, e);
                    return Mono.just(ApiResponse.<ProductResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to trash product")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<ProductResponseDeleteAt>> restoreProduct(Integer productId) {
        log.info("♻️ Restoring product ID: {}", productId);

        return productCommandRepository.restore(productId.longValue())
                .map(product -> ApiResponse.<ProductResponseDeleteAt>builder()
                        .status("success")
                        .message("Product restored successfully")
                        .data(ProductResponseDeleteAt.from(product))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore product ID: {}", productId, e);
                    return Mono.just(ApiResponse.<ProductResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to restore product")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteProductPermanent(Integer productId) {
        log.info("🧨 Permanently deleting product ID: {}", productId);

        return productCommandRepository.deletePermanent(productId.longValue())
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("Product permanently deleted")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to permanently delete product ID: {}", productId, e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete product")
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAllProducts() {
        log.info("🔄 Restoring ALL trashed products");

        return productCommandRepository.restoreAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("All products restored successfully")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore all products", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to restore all products")
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAllProductsPermanent() {
        log.info("💣 Permanently deleting ALL trashed products");

        return productCommandRepository.deleteAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("All products permanently deleted")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to delete all products", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to delete all products")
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