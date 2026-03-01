package com.sanedge.ecommerce.service.slider;

import com.sanedge.ecommerce.domain.requests.slider.CreateSliderRequest;
import com.sanedge.ecommerce.domain.requests.slider.UpdateSliderRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.slider.SliderResponse;
import com.sanedge.ecommerce.domain.responses.slider.SliderResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface SliderCommandService {
    Mono<ApiResponse<SliderResponse>> createSlider(CreateSliderRequest req);

    Mono<ApiResponse<SliderResponse>> updateSlider(UpdateSliderRequest req);

    Mono<ApiResponse<SliderResponseDeleteAt>> trashedSlider(Integer sliderId);

    Mono<ApiResponse<SliderResponseDeleteAt>> restoreSlider(Integer sliderId);

    Mono<ApiResponse<Boolean>> deleteSliderPermanent(Integer sliderId);

    Mono<ApiResponse<Boolean>> restoreAllSliders();

    Mono<ApiResponse<Boolean>> deleteAllSlidersPermanent();
}