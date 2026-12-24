package com.shixian.dto;

import java.math.BigDecimal;
import java.util.List;

public final class RecipeDtos {

    private RecipeDtos() {
    }

    public record RecipeSummary(
            Long id,
            String name,
            String category,
            List<String> tasteTags,
            String difficulty,
            Integer cookTimeMinutes,
            Integer servings,
            String description
    ) {
    }

    public record IngredientUseVO(
            Long ingredientId,
            String name,
            BigDecimal amount,
            String unit,
            boolean main
    ) {
    }

    public record StepVO(Integer stepNo, String content) {
    }

    public record RecipeDetail(
            Long id,
            String name,
            String category,
            List<String> tasteTags,
            String difficulty,
            Integer cookTimeMinutes,
            Integer servings,
            String description,
            String tips,
            List<IngredientUseVO> ingredients,
            List<StepVO> steps,
            boolean favorite
    ) {
    }
}
