package com.sanedge.ecommerce.repository.slider;

import com.sanedge.ecommerce.models.Slider;

import reactor.core.publisher.Mono;

public interface SliderCommandRepositoryCustom {
    Mono<Slider> trashed(Long sliderId);

    Mono<Slider> restore(Long sliderId);

    Mono<Boolean> deletePermanent(Long sliderId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();
}
