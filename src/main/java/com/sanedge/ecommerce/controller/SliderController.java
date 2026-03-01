package com.sanedge.ecommerce.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sanedge.ecommerce.domain.requests.slider.CreateSliderRequest;
import com.sanedge.ecommerce.domain.requests.slider.FindAllSliderRequest;
import com.sanedge.ecommerce.domain.requests.slider.UpdateSliderRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.slider.SliderResponse;
import com.sanedge.ecommerce.domain.responses.slider.SliderResponseDeleteAt;
import com.sanedge.ecommerce.service.slider.SliderCommandService;
import com.sanedge.ecommerce.service.slider.SliderQueryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/slider")
public class SliderController {
    private final SliderQueryService sliderQueryService;
    private final SliderCommandService sliderCommandService;

    @GetMapping("")
    public Mono<ResponseEntity<ApiResponsePagination<List<SliderResponse>>>> findAll(
            @Valid FindAllSliderRequest req) {
        return sliderQueryService.findAll(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/active")
    public Mono<ResponseEntity<ApiResponsePagination<List<SliderResponseDeleteAt>>>> findByActive(
            @Valid FindAllSliderRequest req) {
        return sliderQueryService.findByActive(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/trashed")
    public Mono<ResponseEntity<ApiResponsePagination<List<SliderResponseDeleteAt>>>> findByTrashed(
            @Valid FindAllSliderRequest req) {
        return sliderQueryService.findByTrashed(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<ApiResponse<SliderResponse>>> create(
            @Valid @ModelAttribute CreateSliderRequest req) {
        return sliderCommandService.createSlider(req)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @PostMapping(value = "/update/{sliderId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<ApiResponse<SliderResponse>>> update(
            @PathVariable Integer sliderId,
            @Valid @ModelAttribute UpdateSliderRequest req) {
        req.setId(sliderId);
        return sliderCommandService.updateSlider(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trashed/{sliderId}")
    public Mono<ResponseEntity<ApiResponse<SliderResponseDeleteAt>>> trash(@PathVariable Integer sliderId) {
        return sliderCommandService.trashedSlider(sliderId)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/{sliderId}")
    public Mono<ResponseEntity<ApiResponse<SliderResponseDeleteAt>>> restore(@PathVariable Integer sliderId) {
        return sliderCommandService.restoreSlider(sliderId)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/permanent/{sliderId}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deletePermanent(@PathVariable Integer sliderId) {
        return sliderCommandService.deleteSliderPermanent(sliderId)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAll() {
        return sliderCommandService.restoreAllSliders()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/permanent/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAllPermanent() {
        return sliderCommandService.deleteAllSlidersPermanent()
                .map(ResponseEntity::ok);
    }
}