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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sanedge.ecommerce.domain.requests.role.CreateRoleRequest;
import com.sanedge.ecommerce.domain.requests.role.FindAllRoles;
import com.sanedge.ecommerce.domain.requests.role.UpdateRoleRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.role.RoleResponse;
import com.sanedge.ecommerce.domain.responses.role.RoleResponseDeleteAt;
import com.sanedge.ecommerce.service.role.RoleCommandService;
import com.sanedge.ecommerce.service.role.RoleQueryService;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleQueryService roleQueryService;
    private final RoleCommandService roleCommandService;

    @GetMapping
    public Mono<ResponseEntity<ApiResponsePagination<List<RoleResponse>>>> findAllRoles(
            @ModelAttribute FindAllRoles req) {
        return roleQueryService.findAll(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/active")
    public Mono<ResponseEntity<ApiResponsePagination<List<RoleResponseDeleteAt>>>> findActiveRoles(
            @ModelAttribute FindAllRoles req) {
        return roleQueryService.findByActive(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/trashed")
    public Mono<ResponseEntity<ApiResponsePagination<List<RoleResponseDeleteAt>>>> findTrashedRoles(
            @ModelAttribute FindAllRoles req) {
        return roleQueryService.findByTrashed(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<RoleResponse>>> findRoleById(@PathVariable Integer id) {
        return roleQueryService.findById(id)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/by-user/{userId}")
    public Mono<ResponseEntity<ApiResponse<List<RoleResponse>>>> findRolesByUserId(@PathVariable Integer userId) {
        return roleQueryService.findByUserId(userId)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/by-name")
    public Mono<ResponseEntity<ApiResponse<RoleResponse>>> findRoleByName(@RequestParam String name) {
        return roleQueryService.findByName(name)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse<RoleResponse>>> createRole(@RequestBody CreateRoleRequest request) {
        return roleCommandService.create(request)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/update")
    public Mono<ResponseEntity<ApiResponse<RoleResponse>>> updateRole(@RequestBody UpdateRoleRequest request) {
        return roleCommandService.update(request)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trash/{id}")
    public Mono<ResponseEntity<ApiResponse<RoleResponseDeleteAt>>> trashRole(@PathVariable Integer id) {
        return roleCommandService.trash(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/{id}")
    public Mono<ResponseEntity<ApiResponse<RoleResponseDeleteAt>>> restoreRole(@PathVariable Integer id) {
        return roleCommandService.restore(id)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteRole(@PathVariable Integer id) {
        return roleCommandService.delete(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore-all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAllRoles() {
        return roleCommandService.restoreAll()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/delete-all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAllRoles() {
        return roleCommandService.deleteAll()
                .map(ResponseEntity::ok);
    }
}