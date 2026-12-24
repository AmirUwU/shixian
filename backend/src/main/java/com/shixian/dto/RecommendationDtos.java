package com.shixian.dto;

import java.math.BigDecimal;
import java.util.List;

public final class RecommendationDtos {

    private RecommendationDtos() {
    }

    public record ScoreDetail(BigDecimal ingredient, BigDecimal expiring, BigDecimal taste) {
    }

    public record IngredientState(
            Long ingredientId,
            String name,
            String unit,
            BigDecimal requiredAmount,
            BigDecimal availableAmount,
            BigDecimal shortageAmount,
            boolean main
    ) {
    }

    public record RecommendationItem(
            long recipeId,
            String name,
            String category,
            List<String> tasteTags,
            String difficulty,
            int cookTimeMinutes,
            int servings,
            String description,
            BigDecimal totalScore,
            ScoreDetail scoreDetail,
            List<IngredientState> ingredients,
            List<String> reasons
    ) {
    }

    public record RecommendationResponse(List<RecommendationItem> items, String message) {
    }
}
