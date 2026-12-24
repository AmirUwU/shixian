package com.shixian.dto;

import java.util.List;

public final class CommonDtos {

    private CommonDtos() {
    }

    public record MetaVO(
            List<String> tasteTags,
            List<String> ingredientCategories,
            List<String> units,
            List<String> recipeCategories,
            List<String> difficulties
    ) {
    }

    public record DashboardVO(
            int availableKinds,
            int expiringBatchCount,
            int expiredBatchCount,
            int favoriteCount,
            int pendingShoppingCount,
            List<FridgeDtos.FridgeItemVO> expiringItems,
            List<RecommendationDtos.RecommendationItem> recommendations,
            String recommendationMessage
    ) {
    }
}
