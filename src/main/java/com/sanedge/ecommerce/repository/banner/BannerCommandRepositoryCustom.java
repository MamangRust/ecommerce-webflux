package com.sanedge.ecommerce.repository.banner;

import com.sanedge.ecommerce.models.Banner;

import reactor.core.publisher.Mono;

public interface BannerCommandRepositoryCustom {

    Mono<Banner> trashed(Long bannerId);

    Mono<Banner> restore(Long bannerId);

    Mono<Boolean> deletePermanent(Long bannerId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();
}