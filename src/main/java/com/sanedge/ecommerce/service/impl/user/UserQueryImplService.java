package com.sanedge.ecommerce.service.impl.user;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.user.FindAllUserRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.api.PaginationMeta;
import com.sanedge.ecommerce.domain.responses.user.UserResponse;
import com.sanedge.ecommerce.domain.responses.user.UserResponseDeleteAt;
import com.sanedge.ecommerce.repository.user.UserQueryRepository;
import com.sanedge.ecommerce.service.user.UserQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class UserQueryImplService implements UserQueryService {

    private final UserQueryRepository userQueryRepository;

    @Override
    public Mono<ApiResponsePagination<List<UserResponse>>> findAll(FindAllUserRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching all users | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<UserResponse>> usersMono = userQueryRepository
                .findActiveUsers(keyword, pageSize, offset)
                .map(UserResponse::from)
                .collectList();

        Mono<Long> countMono = userQueryRepository.countAllUsers(keyword);

        return Mono.zip(usersMono, countMono)
                .map(tuple -> {
                    List<UserResponse> users = tuple.getT1();
                    long total = tuple.getT2();

                    log.info("✅ Found {} users", users.size());

                    return ApiResponsePagination.<List<UserResponse>>builder()
                            .status("success")
                            .message("Users retrieved successfully")
                            .data(users)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve all users", e);
                    return Mono.just(ApiResponsePagination.<List<UserResponse>>builder()
                            .status("error")
                            .message("Failed to retrieve users")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<UserResponse>> findById(Integer userId) {
        log.info("🔍 Fetching user by id={}", userId);

        return userQueryRepository.findByUserId(userId)
                .map(user -> ApiResponse.<UserResponse>builder()
                        .status("success")
                        .message("User retrieved successfully")
                        .data(UserResponse.from(user))
                        .build())
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("⚠️ User not found | id={}", userId);
                    return Mono.just(ApiResponse.<UserResponse>builder()
                            .status("error")
                            .message("User not found")
                            .data(null)
                            .build());
                }))
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch user id={}", userId, e);
                    return Mono.just(ApiResponse.<UserResponse>builder()
                            .status("error")
                            .message("Failed to retrieve user")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<UserResponseDeleteAt>>> findByActive(FindAllUserRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Fetching active users | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<UserResponseDeleteAt>> usersMono = userQueryRepository
                .findActiveUsers(keyword, pageSize, offset)
                .map(UserResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = userQueryRepository.countActiveUsers(keyword);

        return Mono.zip(usersMono, countMono)
                .map(tuple -> {
                    List<UserResponseDeleteAt> users = tuple.getT1();
                    long total = tuple.getT2();

                    log.info("✅ Found {} active users", users.size());

                    return ApiResponsePagination.<List<UserResponseDeleteAt>>builder()
                            .status("success")
                            .message("Active users retrieved successfully")
                            .data(users)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve active users", e);
                    return Mono.just(ApiResponsePagination.<List<UserResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to retrieve active users")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<UserResponseDeleteAt>>> findByTrashed(FindAllUserRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🗑️ Fetching trashed users | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<UserResponseDeleteAt>> usersMono = userQueryRepository
                .findTrashedUsers(keyword, pageSize, offset)
                .map(UserResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = userQueryRepository.countTrashedUsers(keyword);

        return Mono.zip(usersMono, countMono)
                .map(tuple -> {
                    List<UserResponseDeleteAt> users = tuple.getT1();
                    long total = tuple.getT2();

                    log.info("🗑️ Found {} trashed users", users.size());

                    return ApiResponsePagination.<List<UserResponseDeleteAt>>builder()
                            .status("success")
                            .message("Trashed users retrieved successfully")
                            .data(users)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve trashed users", e);
                    return Mono.just(ApiResponsePagination.<List<UserResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to retrieve trashed users")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }
}