package com.shixian.controller;

import com.shixian.common.ApiResponse;
import com.shixian.config.AuthInterceptor;
import com.shixian.dto.RecommendationDtos.RecommendationResponse;
import com.shixian.service.RecommendationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping
    public ApiResponse<RecommendationResponse> recommend(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                                         @RequestParam(defaultValue = "6") int limit) {
        return ApiResponse.ok(recommendationService.recommend(userId, limit));
    }
}
