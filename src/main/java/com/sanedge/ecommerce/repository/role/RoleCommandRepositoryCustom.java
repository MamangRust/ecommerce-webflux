package com.sanedge.ecommerce.repository.role;

import com.sanedge.ecommerce.models.Role;

import reactor.core.publisher.Mono;

public interface RoleCommandRepositoryCustom {
    Mono<Role> trashed(Long roleId);

    Mono<Role> restore(Long roleId);

    Mono<Boolean> deletePermanent(Long roleId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();
}