package com.sanedge.ecommerce.service.impl.role;

import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.role.CreateRoleRequest;
import com.sanedge.ecommerce.domain.requests.role.UpdateRoleRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.role.RoleResponse;
import com.sanedge.ecommerce.domain.responses.role.RoleResponseDeleteAt;
import com.sanedge.ecommerce.exception.ResourceNotFoundException;
import com.sanedge.ecommerce.models.Role;
import com.sanedge.ecommerce.repository.role.RoleCommandRepository;
import com.sanedge.ecommerce.repository.role.RoleQueryRepository;
import com.sanedge.ecommerce.service.role.RoleCommandService;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class RoleCommandImplService implements RoleCommandService {

    private final RoleQueryRepository roleQueryRepository;
    private final RoleCommandRepository roleCommandRepository;
    private final Validator validator;

        @Override
    public Mono<ApiResponse<RoleResponse>> create(CreateRoleRequest request) {
        try {
            validateRequest(request);
        } catch (ConstraintViolationException e) {
            log.error("❌ Validation failed for create role: {}", request.getName(), e);
            return Mono.just(ApiResponse.<RoleResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        log.info("🆕 Creating role name={}", request.getName());

        return roleQueryRepository.findByRoleName(request.getName())
                .flatMap(existing -> {
                    log.warn("❌ Role creation failed. Role name '{}' already exists", request.getName());
                    return Mono.<Role>error(new IllegalArgumentException("Role already exists"));
                })
               
                .switchIfEmpty(Mono.defer(() -> {
                    Role role = new Role();
                    role.setRoleName(request.getName());
                    role.setCreatedAt(LocalDateTime.now());
                    role.setUpdatedAt(LocalDateTime.now());

                    return roleCommandRepository.save(role);
                }))
                .map(savedRole -> { 
                    log.info("✅ Role created successfully with id={}", savedRole.getRoleId());
                    return ApiResponse.<RoleResponse>builder()
                            .status("success")
                            .message("Role created successfully")
                            .data(RoleResponse.from(savedRole))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to create role name={}", request.getName(), e);
                    return Mono.just(ApiResponse.<RoleResponse>builder()
                            .status("error")
                            .message("Role creation failed")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<RoleResponse>> update(UpdateRoleRequest request) {
        try {
            validateRequest(request);
        } catch (ConstraintViolationException e) {
            log.error("❌ Validation failed for update role: {}", request.getName(), e);
            return Mono.just(ApiResponse.<RoleResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        if (request.getId() == null) {
            log.error("❌ Role update failed. role_id is null");
            return Mono.just(ApiResponse.<RoleResponse>builder()
                    .status("error")
                    .message("role_id is required")
                    .data(null)
                    .build());
        }

        log.info("🔄 Updating role id={}", request.getId());

        return roleCommandRepository.findById(request.getId().longValue())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Role not found")))
                .flatMap(role -> {
                    role.setRoleName(request.getName());
                    role.setUpdatedAt(LocalDateTime.now());

                    return roleCommandRepository.save(role);
                })
                .map(updatedRole -> {
                    log.info("✅ Role updated successfully with id={}", updatedRole.getRoleId());
                    return ApiResponse.<RoleResponse>builder()
                            .status("success")
                            .data(RoleResponse.from(updatedRole))
                            .message("Role updated successfully")
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to update role id={}", request.getId(), e);
                    return Mono.just(ApiResponse.<RoleResponse>builder()
                            .status("error")
                            .data(null)
                            .message("Role update failed")
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<RoleResponseDeleteAt>> trash(Integer id) {
        log.info("🗑️ Trashing role id={}", id);
        
        return roleCommandRepository.trashed(id.longValue())
                .map(role -> ApiResponse.<RoleResponseDeleteAt>builder()
                        .status("success")
                        .data(RoleResponseDeleteAt.from(role))
                        .message("Role trashed successfully")
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to trash role id={}", id, e);
                    return Mono.just(ApiResponse.<RoleResponseDeleteAt>builder()
                            .status("error")
                            .data(null)
                            .message("Role trashing failed")
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<RoleResponseDeleteAt>> restore(Integer id) {
        log.info("♻️ Restoring role id={}", id);

        return roleCommandRepository.restore(id.longValue())
                .map(role -> ApiResponse.<RoleResponseDeleteAt>builder()
                        .status("success")
                        .data(RoleResponseDeleteAt.from(role))
                        .message("Role restored successfully")
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore role id={}", id, e);
                    return Mono.just(ApiResponse.<RoleResponseDeleteAt>builder()
                            .status("error")
                            .data(null)
                            .message("Role restoring failed")
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> delete(Integer id) {
        log.info("🧨 Permanently deleting role id={}", id);

        return roleCommandRepository.deletePermanent(id.longValue())
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .data(true)
                        .message("Role permanently deleted")
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to permanently delete role id={}", id, e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .data(false)
                            .message("Role deletion failed")
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAll() {
        log.info("🔄 Restoring ALL trashed roles");

        return roleCommandRepository.restoreAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .data(true)
                        .message("Restored all trashed roles")
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore all roles", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .data(false)
                            .message("Failed to restore all roles")
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAll() {
        log.info("💣 Permanently deleting ALL trashed roles");

        return roleCommandRepository.deleteAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .data(true)
                        .message("Deleted all trashed roles")
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to delete all roles", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .data(false)
                            .message("Failed to delete all roles")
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
            throw new ConstraintViolationException("Validation failed", violations);
        }
    }
}