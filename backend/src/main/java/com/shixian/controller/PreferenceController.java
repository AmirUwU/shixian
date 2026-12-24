package com.shixian.controller;

import com.shixian.common.ApiResponse;
import com.shixian.config.AuthInterceptor;
import com.shixian.dto.PreferenceDtos.PreferenceRequest;
import com.shixian.dto.PreferenceDtos.PreferenceVO;
import com.shixian.service.PreferenceService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/preferences")
public class PreferenceController {

    private final PreferenceService preferenceService;

    public PreferenceController(PreferenceService preferenceService) {
        this.preferenceService = preferenceService;
    }

    @GetMapping
    public ApiResponse<PreferenceVO> get(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId) {
        return ApiResponse.ok(preferenceService.get(userId));
    }

    @PutMapping
    public ApiResponse<PreferenceVO> save(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                         @Valid @RequestBody PreferenceRequest request) {
        return ApiResponse.ok(preferenceService.save(userId, request));
    }
}
