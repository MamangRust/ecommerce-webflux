package com.sanedge.ecommerce.repository.user;

import com.sanedge.ecommerce.models.User;

import reactor.core.publisher.Mono;

public interface UserCommandRepositoryCustom {
    Mono<User> trashed(Long userId);

    Mono<User> restore(Long userId);

    Mono<Boolean> deletePermanent(Long userId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();
}
