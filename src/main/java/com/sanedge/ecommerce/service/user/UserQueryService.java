package com.sanedge.ecommerce.service.user;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.user.FindAllUserRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.user.UserResponse;
import com.sanedge.ecommerce.domain.responses.user.UserResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface UserQueryService {
    Mono<ApiResponsePagination<List<UserResponse>>> findAll(FindAllUserRequest req);

    Mono<ApiResponse<UserResponse>> findById(Integer userId);

    Mono<ApiResponsePagination<List<UserResponseDeleteAt>>> findByActive(FindAllUserRequest req);

    Mono<ApiResponsePagination<List<UserResponseDeleteAt>>> findByTrashed(FindAllUserRequest req);
}