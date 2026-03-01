package com.sanedge.ecommerce.service.impl.role;

import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.role.FindAllRoles;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.api.PaginationMeta;
import com.sanedge.ecommerce.domain.responses.role.RoleResponse;
import com.sanedge.ecommerce.domain.responses.role.RoleResponseDeleteAt;
import com.sanedge.ecommerce.repository.role.RoleQueryRepository;
import com.sanedge.ecommerce.service.role.RoleQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class RoleQueryImplService implements RoleQueryService {
    private final RoleQueryRepository roleQueryRepository;

    @Override
    public Mono<ApiResponsePagination<List<RoleResponse>>> findAll(FindAllRoles req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching all roles | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<RoleResponse>> rolesMono = roleQueryRepository
                .findRoles(keyword, pageSize, offset)
                .map(RoleResponse::from)
                .collectList();

        Mono<Long> countMono = roleQueryRepository.countRoles(keyword);

        return Mono.zip(rolesMono, countMono)
                .map(tuple -> {
                    List<RoleResponse> roles = tuple.getT1();
                    long total = tuple.getT2();

                    log.info("✅ Found {} roles", roles.size());

                    return ApiResponsePagination.<List<RoleResponse>>builder()
                            .status("success")
                            .data(roles)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve roles", e);
                    return Mono.just(ApiResponsePagination.<List<RoleResponse>>builder()
                            .status("error")
                            .data(Collections.emptyList())
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<RoleResponseDeleteAt>>> findByActive(FindAllRoles req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("📂 Fetching active roles | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<RoleResponseDeleteAt>> rolesMono = roleQueryRepository
                .findActiveRoles(keyword, pageSize, offset)
                .map(RoleResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = roleQueryRepository.countActiveRoles(keyword);

        return Mono.zip(rolesMono, countMono)
                .map(tuple -> {
                    List<RoleResponseDeleteAt> roles = tuple.getT1();
                    long total = tuple.getT2();

                    log.info("✅ Found {} active roles", roles.size());

                    return ApiResponsePagination.<List<RoleResponseDeleteAt>>builder()
                            .status("success")
                            .data(roles)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve active roles", e);
                    return Mono.just(ApiResponsePagination.<List<RoleResponseDeleteAt>>builder()
                            .status("error")
                            .data(Collections.emptyList())
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<RoleResponseDeleteAt>>> findByTrashed(FindAllRoles req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🗑️ Fetching trashed roles | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<RoleResponseDeleteAt>> rolesMono = roleQueryRepository
                .findTrashedRoles(keyword, pageSize, offset)
                .map(RoleResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = roleQueryRepository.countTrashedRoles(keyword);

        return Mono.zip(rolesMono, countMono)
                .map(tuple -> {
                    List<RoleResponseDeleteAt> roles = tuple.getT1();
                    long total = tuple.getT2();

                    log.info("🗑️ Found {} trashed roles", roles.size());

                    return ApiResponsePagination.<List<RoleResponseDeleteAt>>builder()
                            .status("success")
                            .data(roles)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve trashed roles", e);
                    return Mono.just(ApiResponsePagination.<List<RoleResponseDeleteAt>>builder()
                            .status("error")
                            .data(Collections.emptyList())
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<RoleResponse>> findById(Integer id) {
        log.info("🔍 Finding role by id={}", id);

        return roleQueryRepository.findById(id.longValue())
                .map(role -> {
                    log.info("✅ Role found id={}", id);
                    return ApiResponse.<RoleResponse>builder()
                            .status("success")
                            .data(RoleResponse.from(role))
                            .build();
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("⚠️ Role not found id={}", id);
                    return Mono.just(ApiResponse.<RoleResponse>builder()
                            .status("error")
                            .message("Role not found")
                            .data(null)
                            .build());
                }))
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve role id={}", id, e);
                    return Mono.just(ApiResponse.<RoleResponse>builder()
                            .status("error")
                            .message("Failed to retrieve role")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<List<RoleResponse>>> findByUserId(Integer userId) {
        log.info("🔍 Finding roles by user_id={}", userId);

        return roleQueryRepository.findUserRoles(userId.longValue())
                .map(RoleResponse::from)
                .collectList()
                .map(roles -> {
                    log.info("✅ Found {} roles for user_id={}", roles.size(), userId);
                    return ApiResponse.<List<RoleResponse>>builder()
                            .status("success")
                            .data(roles)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve roles by user_id={}", userId, e);
                    return Mono.just(ApiResponse.<List<RoleResponse>>builder()
                            .status("error")
                            .message("Failed to retrieve roles")
                            .data(Collections.emptyList())
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<RoleResponse>> findByName(String name) {
        log.info("🔍 Finding role by name={}", name);

        return roleQueryRepository.findByRoleName(name)
                .map(role -> {
                    log.info("✅ Role found name={}", name);
                    return ApiResponse.<RoleResponse>builder()
                            .status("success")
                            .data(RoleResponse.from(role))
                            .build();
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("⚠️ Role not found name={}", name);
                    return Mono.just(ApiResponse.<RoleResponse>builder()
                            .status("error")
                            .message("Role not found")
                            .data(null)
                            .build());
                }))
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve role name={}", name, e);
                    return Mono.just(ApiResponse.<RoleResponse>builder()
                            .status("error")
                            .message("Failed to retrieve role")
                            .data(null)
                            .build());
                });
    }
}