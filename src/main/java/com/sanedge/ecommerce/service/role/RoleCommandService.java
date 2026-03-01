package com.sanedge.ecommerce.service.role;

import com.sanedge.ecommerce.domain.requests.role.CreateRoleRequest;
import com.sanedge.ecommerce.domain.requests.role.UpdateRoleRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.role.RoleResponse;
import com.sanedge.ecommerce.domain.responses.role.RoleResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface RoleCommandService {
    Mono<ApiResponse<RoleResponse>> create(CreateRoleRequest request);

    Mono<ApiResponse<RoleResponse>> update(UpdateRoleRequest request);

    Mono<ApiResponse<RoleResponseDeleteAt>> trash(Integer id);

    Mono<ApiResponse<RoleResponseDeleteAt>> restore(Integer id);

    Mono<ApiResponse<Boolean>> delete(Integer id);

    Mono<ApiResponse<Boolean>> restoreAll();

    Mono<ApiResponse<Boolean>> deleteAll();
}