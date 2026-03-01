package com.sanedge.ecommerce.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sanedge.ecommerce.domain.requests.user.CreateUserRequest;
import com.sanedge.ecommerce.domain.requests.user.FindAllUserRequest;
import com.sanedge.ecommerce.domain.requests.user.UpdateUserRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.user.UserResponse;
import com.sanedge.ecommerce.domain.responses.user.UserResponseDeleteAt;
import com.sanedge.ecommerce.service.user.UserCommandService;
import com.sanedge.ecommerce.service.user.UserQueryService;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserQueryService userQueryService;
    private final UserCommandService userCommandService;

    @GetMapping
    public Mono<ResponseEntity<ApiResponsePagination<List<UserResponse>>>> findAll(
            @ModelAttribute FindAllUserRequest req) {
        return userQueryService.findAll(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<UserResponse>>> findById(@PathVariable Integer id) {
        return userQueryService.findById(id)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/active")
    public Mono<ResponseEntity<ApiResponsePagination<List<UserResponseDeleteAt>>>> findActive(
            @ModelAttribute FindAllUserRequest req) {
        return userQueryService.findByActive(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/trashed")
    public Mono<ResponseEntity<ApiResponsePagination<List<UserResponseDeleteAt>>>> findTrashed(
            @ModelAttribute FindAllUserRequest req) {
        return userQueryService.findByTrashed(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse<UserResponse>>> create(@RequestBody CreateUserRequest req) {
        return userCommandService.create(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/update")
    public Mono<ResponseEntity<ApiResponse<UserResponse>>> update(@RequestBody UpdateUserRequest req) {
        return userCommandService.update(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trash/{id}")
    public Mono<ResponseEntity<ApiResponse<UserResponseDeleteAt>>> trash(@PathVariable Integer id) {
        return userCommandService.trashed(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/{id}")
    public Mono<ResponseEntity<ApiResponse<UserResponseDeleteAt>>> restore(@PathVariable Integer id) {
        return userCommandService.restore(id)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deletePermanent(@PathVariable Integer id) {
        return userCommandService.deletePermanent(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore-all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAll() {
        return userCommandService.restoreAll()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/delete-all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAll() {
        return userCommandService.deleteAll()
                .map(ResponseEntity::ok);
    }
}