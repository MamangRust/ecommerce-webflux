package com.sanedge.ecommerce.service.impl.user;

import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.user.CreateUserRequest;
import com.sanedge.ecommerce.domain.requests.user.UpdateUserRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.user.UserResponse;
import com.sanedge.ecommerce.domain.responses.user.UserResponseDeleteAt;
import com.sanedge.ecommerce.exception.ResourceNotFoundException;
import com.sanedge.ecommerce.models.User;
import com.sanedge.ecommerce.models.UserRole;
import com.sanedge.ecommerce.repository.role.RoleQueryRepository;
import com.sanedge.ecommerce.repository.user.UserCommandRepository;
import com.sanedge.ecommerce.repository.user.UserQueryRepository;
import com.sanedge.ecommerce.repository.user_role.UserRoleRepository;
import com.sanedge.ecommerce.service.user.UserCommandService;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class UserCommandImplService implements UserCommandService {
    private final UserQueryRepository userQueryRepository;
    private final RoleQueryRepository roleQueryRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserCommandRepository userCommandRepository;
    private final PasswordEncoder passwordEncoder;
    private final Validator validator;

    @Override
    public Mono<ApiResponse<UserResponse>> create(CreateUserRequest req) {
        log.info("🆕 Attempting to create user with email={}", req.getEmail());

        try {
            validateRequest(req);
        } catch (ConstraintViolationException e) {
            log.error("❌ Validation failed: {}", e.getMessage());
            return Mono.just(ApiResponse.<UserResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        return userQueryRepository.findByEmail(req.getEmail())
                .flatMap(existingUser -> {
                    log.error("❌ [REGISTER] Email already taken | Email: {}", req.getEmail());
                    return Mono.<User>error(new IllegalArgumentException("Email already registered"));
                })
                .switchIfEmpty(Mono.defer(() -> roleQueryRepository.findByRoleName("ROLE_ADMIN")
                        .switchIfEmpty(Mono.error(new ResourceNotFoundException("Default role not found")))
                        .flatMap(role -> {
                            User newUser = new User();
                            newUser.setUsername(req.getUsername());
                            newUser.setFirstname(req.getFirstname());
                            newUser.setLastname(req.getLastname());
                            newUser.setEmail(req.getEmail());
                            newUser.setPassword(passwordEncoder.encode(req.getPassword()));
                            newUser.setRoles(Set.of(role));

                            return userCommandRepository.save(newUser)
                                    .flatMap(savedUser -> {
                                        UserRole userRole = new UserRole();
                                        userRole.setUserId(savedUser.getUserId());
                                        userRole.setRoleId(role.getRoleId());

                                        return userRoleRepository.save(userRole)
                                                .thenReturn(savedUser);
                                    });
                        })))
                // 6. Map ke Response
                .map(savedUser -> {
                    UserResponse userResponse = UserResponse.from(savedUser);
                    log.info("✅ User created successfully | User ID: {}", savedUser.getUserId());
                    return ApiResponse.<UserResponse>builder()
                            .status("success")
                            .message("User registered successfully")
                            .data(userResponse)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to create user", e);
                    return Mono.just(ApiResponse.<UserResponse>builder()
                            .status("error")
                            .message(e.getMessage() != null ? e.getMessage() : "Failed to create user")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<UserResponse>> update(UpdateUserRequest req) {
        log.info("🔄 Updating user id={}", req.getId());

        try {
            validateRequest(req);
        } catch (ConstraintViolationException e) {
            return Mono.just(ApiResponse.<UserResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        return userQueryRepository.findById(req.getId().longValue())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("User not found with ID " + req.getId())))
                .flatMap(user -> {
                    if (req.getEmail() != null && !req.getEmail().equals(user.getEmail())) {
                        return userQueryRepository.findByEmail(req.getEmail())
                                .flatMap(existing -> {
                                    log.error("❌ [UPDATE] Email already taken | Email: {}", req.getEmail());
                                    return Mono.<User>error(new IllegalArgumentException("Email already registered"));
                                })
                                .switchIfEmpty(Mono.defer(() -> {
                                    if (req.getUsername() != null)
                                        user.setUsername(req.getUsername());
                                    if (req.getFirstname() != null)
                                        user.setFirstname(req.getFirstname());
                                    if (req.getLastname() != null)
                                        user.setLastname(req.getLastname());
                                    if (req.getEmail() != null)
                                        user.setEmail(req.getEmail());

                                    if (req.getPassword() != null) {
                                        if (!req.getPassword().equals(req.getConfirmPassword())) {
                                            log.error(
                                                    "❌ [UPDATE] Password and confirm password do not match for user ID {}",
                                                    req.getId());
                                            return Mono.<User>error(new IllegalArgumentException(
                                                    "Password and confirm password do not match"));
                                        }
                                        user.setPassword(passwordEncoder.encode(req.getPassword()));
                                    }

                                    return roleQueryRepository.findByRoleName("ROLE_ADMIN")
                                            .switchIfEmpty(
                                                    Mono.error(new ResourceNotFoundException("Default role not found")))
                                            .flatMap(role -> {
                                                user.setRoles(Set.of(role));
                                                user.setUpdatedAt(LocalDateTime.now());
                                                return userCommandRepository.save(user);
                                            });
                                }));
                    } else {
                        return Mono.defer(() -> {
                            if (req.getUsername() != null)
                                user.setUsername(req.getUsername());
                            if (req.getFirstname() != null)
                                user.setFirstname(req.getFirstname());
                            if (req.getLastname() != null)
                                user.setLastname(req.getLastname());

                            if (req.getPassword() != null) {
                                if (!req.getPassword().equals(req.getConfirmPassword())) {
                                    return Mono.<User>error(
                                            new IllegalArgumentException("Password and confirm password do not match"));
                                }
                                user.setPassword(passwordEncoder.encode(req.getPassword()));
                            }
                            return roleQueryRepository.findByRoleName("ROLE_ADMIN")
                                    .switchIfEmpty(Mono.error(new ResourceNotFoundException("Default role not found")))
                                    .flatMap(role -> {
                                        user.setRoles(Set.of(role));
                                        user.setUpdatedAt(LocalDateTime.now());
                                        return userCommandRepository.save(user);
                                    });
                        });
                    }
                })
                .map(updatedUser -> {
                    log.info("✅ User updated successfully | User ID: {}", updatedUser.getUserId());
                    return ApiResponse.<UserResponse>builder()
                            .status("success")
                            .message("✅ User updated successfully!")
                            .data(UserResponse.from(updatedUser))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to update user id={}", req.getId(), e);
                    return Mono.just(ApiResponse.<UserResponse>builder()
                            .status("error")
                            .message("Failed to update user")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<UserResponseDeleteAt>> trashed(Integer userId) {
        log.info("🗑️ Trashing user id={}", userId);

        return userCommandRepository.trashed(userId.longValue())
                .map(user -> ApiResponse.<UserResponseDeleteAt>builder()
                        .status("success")
                        .message("🗑️ User trashed successfully!")
                        .data(UserResponseDeleteAt.from(user))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to trash user id={}", userId, e);
                    return Mono.just(ApiResponse.<UserResponseDeleteAt>builder()
                            .status("error")
                            .message("💥 Failed to trash user")
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<UserResponseDeleteAt>> restore(Integer userId) {
        log.info("♻️ Restoring user id={}", userId);

        return userCommandRepository.restore(userId.longValue())
                .map(user -> ApiResponse.<UserResponseDeleteAt>builder()
                        .status("success")
                        .message("♻️ User restored successfully!")
                        .data(UserResponseDeleteAt.from(user))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore user id={}", userId, e);
                    return Mono.just(ApiResponse.<UserResponseDeleteAt>builder()
                            .status("error")
                            .message("💥 Failed to restore user")
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deletePermanent(Integer userId) {
        log.info("🧨 Permanently deleting user id={}", userId);

        return userCommandRepository.deletePermanent(userId.longValue())
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🧨 User permanently deleted!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to permanently delete user id={}", userId, e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("💥 Failed to permanently delete user")
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAll() {
        log.info("🔄 Restoring ALL trashed users");

        return userCommandRepository.restoreAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🔄 All users restored successfully!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore all users", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("💥 Failed to restore all users")
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAll() {
        log.info("💣 Permanently deleting ALL trashed users");

        return userCommandRepository.deleteAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("💣 All users permanently deleted!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to delete all users", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("💥 Failed to delete all users")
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
            log.error("Validation failed: {}", sb.toString());
            throw new ConstraintViolationException("Validation failed: " + sb, violations);
        }
    }
}