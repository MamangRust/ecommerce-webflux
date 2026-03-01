package com.sanedge.ecommerce.service.user;

import com.sanedge.ecommerce.domain.requests.user.CreateUserRequest;
import com.sanedge.ecommerce.domain.requests.user.UpdateUserRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.user.UserResponse;
import com.sanedge.ecommerce.domain.responses.user.UserResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface UserCommandService {
    Mono<ApiResponse<UserResponse>> create(CreateUserRequest req);

    Mono<ApiResponse<UserResponse>> update(UpdateUserRequest req);

    Mono<ApiResponse<UserResponseDeleteAt>> trashed(Integer userId);

    Mono<ApiResponse<UserResponseDeleteAt>> restore(Integer userId);

    Mono<ApiResponse<Boolean>> deletePermanent(Integer userId);

    Mono<ApiResponse<Boolean>> restoreAll();

    Mono<ApiResponse<Boolean>> deleteAll();
}