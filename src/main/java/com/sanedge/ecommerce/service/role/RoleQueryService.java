
package com.sanedge.ecommerce.service.role;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.role.FindAllRoles;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.role.RoleResponse;
import com.sanedge.ecommerce.domain.responses.role.RoleResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface RoleQueryService {
    Mono<ApiResponsePagination<List<RoleResponse>>> findAll(FindAllRoles req);

    Mono<ApiResponsePagination<List<RoleResponseDeleteAt>>> findByActive(FindAllRoles req);

    Mono<ApiResponsePagination<List<RoleResponseDeleteAt>>> findByTrashed(FindAllRoles req);

    Mono<ApiResponse<RoleResponse>> findById(Integer id);

    Mono<ApiResponse<List<RoleResponse>>> findByUserId(Integer user_id);

    Mono<ApiResponse<RoleResponse>> findByName(String name);
}