package com.sanedge.ecommerce.repository.slider;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.Slider;

@Repository
public interface SliderCommandRepository extends R2dbcRepository<Slider, Long>, SliderCommandRepositoryCustom {
}
