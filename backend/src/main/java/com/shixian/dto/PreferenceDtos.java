package com.shixian.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public final class PreferenceDtos {

    private PreferenceDtos() {
    }

    public record PreferenceRequest(
            @NotNull(message = "口味偏好列表不能为空")
            List<String> tasteTags,
            @NotNull(message = "忌口食材列表不能为空")
            List<Long> avoidIngredientIds
    ) {
    }

    public record PreferenceVO(
            List<String> tasteTags,
            List<Long> avoidIngredientIds,
            List<String> tasteOptions
    ) {
    }
}
