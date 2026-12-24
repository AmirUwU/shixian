package com.shixian.service;

import com.shixian.dto.RecommendationDtos.IngredientState;
import com.shixian.dto.RecommendationDtos.RecommendationItem;
import com.shixian.entity.FridgeItem;
import com.shixian.entity.Ingredient;
import com.shixian.entity.Recipe;
import com.shixian.entity.RecipeIngredient;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecommendationEngineTest {

    private final RecommendationEngine engine = new RecommendationEngine();
    private final LocalDate today = LocalDate.of(2026, 12, 19);

    @Test
    void allIngredientsEnough_noTastePreferenceGivesFullTasteBase() {
        Recipe recipe = recipe(1);
        List<RecipeIngredient> uses = List.of(
                use(1, 2, "2", true, 1),
                use(1, 21, "4", true, 2));
        List<FridgeItem> stock = List.of(
                stock(1, 2, "2", today.plusDays(10)),
                stock(2, 21, "4", today.plusDays(10)));

        List<RecommendationItem> result = recommend(List.of(recipe), Map.of(1L, uses), stock,
                Map.of(1L, List.of("酸甜", "咸鲜")), List.of(), Set.of(), 6);

        assertEquals(1, result.size());
        RecommendationItem item = result.get(0);
        assertEquals(new BigDecimal("60.0"), item.scoreDetail().ingredient());
        assertEquals(new BigDecimal("0.0"), item.scoreDetail().expiring());
        assertEquals(new BigDecimal("20.0"), item.scoreDetail().taste());
        assertEquals(new BigDecimal("80.0"), item.totalScore());
        assertTrue(item.reasons().contains("所需食材都已备齐，可以直接开做。"));
        assertTrue(item.reasons().stream().anyMatch(reason -> reason.contains("尚未设置口味偏好")));
    }

    @Test
    void partialQuantityUsesWeightedCoverageAndReportsShortage() {
        Recipe recipe = recipe(1);
        List<RecipeIngredient> uses = List.of(
                use(1, 17, "200", true, 1),
                use(1, 3, "3", false, 2));
        List<FridgeItem> stock = List.of(
                stock(1, 17, "150", today.plusDays(10)),
                stock(2, 3, "3", today.plusDays(10)));

        RecommendationItem item = recommend(List.of(recipe), Map.of(1L, uses), stock,
                Map.of(1L, List.of("咸鲜", "酱香")), List.of(), Set.of(), 6).get(0);

        // 主料 150/200 满足 75%，权重 3；辅料全满足，权重 1：60 × (3×0.75 + 1) ÷ 4 = 48.75 → 48.8
        assertEquals(new BigDecimal("48.8"), item.scoreDetail().ingredient());
        assertEquals(new BigDecimal("20.0"), item.scoreDetail().taste());
        assertEquals(new BigDecimal("68.8"), item.totalScore());
        IngredientState main = item.ingredients().get(0);
        assertEquals(0, new BigDecimal("150").compareTo(main.availableAmount()));
        assertEquals(0, new BigDecimal("50").compareTo(main.shortageAmount()));
        assertTrue(main.main());
        assertTrue(item.reasons().contains("主料猪里脊已有 150 克，还差 50 克。"));
    }

    @Test
    void expiringBonusCapsAtTwentyAndTasteScoreIsProportional() {
        Recipe recipe = recipe(1);
        List<RecipeIngredient> uses = List.of(
                use(1, 2, "1", true, 1),
                use(1, 21, "2", true, 2),
                use(1, 6, "1", true, 3));
        List<FridgeItem> stock = List.of(
                stock(1, 2, "1", today),                 // 今天到期，临期 +10
                stock(2, 21, "4", today.plusDays(2)),    // 还有 2 天，临期 +10
                stock(3, 6, "1", today.plusDays(3)),     // 还有 3 天，临期 +10，但总分最多 +20
                stock(4, 21, "6", today.plusDays(20)));  // 同一食材的新鲜批次不额外加分

        RecommendationItem item = recommend(List.of(recipe), Map.of(1L, uses), stock,
                Map.of(1L, List.of("清淡", "酸甜")), List.of("清淡", "酸甜", "香辣"), Set.of(), 6).get(0);

        assertEquals(new BigDecimal("60.0"), item.scoreDetail().ingredient());
        assertEquals(new BigDecimal("20.0"), item.scoreDetail().expiring());
        assertEquals(new BigDecimal("13.3"), item.scoreDetail().taste()); // 20 × 2/3 = 13.33 → 13.3
        assertEquals(new BigDecimal("93.3"), item.totalScore());
        assertTrue(item.reasons().stream().anyMatch(reason -> reason.contains("今天到期")));
        assertTrue(item.reasons().stream().anyMatch(reason -> reason.contains("临期项得 20 分")));
        assertTrue(item.reasons().stream().anyMatch(reason -> reason.contains("合你偏好的清淡、酸甜口味")));
    }

    @Test
    void expiredStockIsNeverCountedAsAvailable() {
        Recipe recipe = recipe(1);
        List<RecipeIngredient> uses = List.of(use(1, 2, "2", true, 1));
        List<FridgeItem> stock = List.of(stock(1, 2, "2", today.minusDays(1)));

        RecommendationItem item = recommend(List.of(recipe), Map.of(1L, uses), stock,
                Map.of(1L, List.of("酸甜")), List.of(), Set.of(), 6).get(0);

        assertEquals(new BigDecimal("0.0"), item.scoreDetail().ingredient());
        assertEquals(new BigDecimal("0.0"), item.scoreDetail().expiring());
        assertEquals(new BigDecimal("20.0"), item.scoreDetail().taste());
        assertEquals(0, new BigDecimal("2").compareTo(item.ingredients().get(0).shortageAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(item.ingredients().get(0).availableAmount()));
    }

    @Test
    void tabooIngredientIsHardFilteredBeforeScoring() {
        Recipe tomatoEgg = recipe(1);
        Recipe scallionEgg = recipe(2);
        List<RecipeIngredient> tomatoUses = List.of(use(1, 2, "2", true, 1), use(1, 21, "2", true, 2));
        List<RecipeIngredient> scallionUses = List.of(use(2, 21, "2", true, 1), use(2, 3, "1", false, 2));
        Map<Long, List<RecipeIngredient>> uses = Map.of(1L, tomatoUses, 2L, scallionUses);
        List<FridgeItem> stock = List.of(
                stock(1, 2, "3", today.plusDays(5)),
                stock(2, 21, "3", today.plusDays(5)),
                stock(3, 3, "1", today.plusDays(5)));

        List<RecommendationItem> result = recommend(List.of(tomatoEgg, scallionEgg), uses, stock,
                Map.of(1L, List.of("酸甜"), 2L, List.of("酸甜")), List.of(), Set.of(2L), 6);

        assertEquals(1, result.size());
        assertEquals(2L, result.get(0).recipeId());
    }

    @Test
    void tiesBreakByIngredientScoreThenExpiringThenRecipeIdAndLimitIsApplied() {
        // A: 食材 40 分 + 临期 10 分 + 口味 20 分 = 70
        Recipe a = recipe(1);
        List<RecipeIngredient> aUses = List.of(use(1, 2, "3", true, 1));
        List<FridgeItem> aStock = List.of(stock(1, 2, "2", today.plusDays(1)));

        // B: 食材 50 分 + 临期 0 分 + 口味 20 分 = 70，但食材分更高，应排在 A 前
        Recipe b = recipe(2);
        List<RecipeIngredient> bUses = List.of(use(2, 21, "6", true, 1));
        List<FridgeItem> bStock = List.of(stock(2, 21, "5", today.plusDays(20)));

        Map<Long, List<RecipeIngredient>> uses = new HashMap<>();
        uses.put(1L, aUses);
        uses.put(2L, bUses);
        List<FridgeItem> stock = new ArrayList<>(aStock);
        stock.addAll(bStock);
        Map<Long, List<String>> tags = Map.of(1L, List.of("酸甜"), 2L, List.of("酸甜"));

        List<RecommendationItem> result = recommend(List.of(a, b), uses, stock, tags, List.of(), Set.of(), 6);

        assertEquals(2, result.size());
        assertEquals(new BigDecimal("70.0"), result.get(0).totalScore());
        assertEquals(2L, result.get(0).recipeId());
        assertEquals(new BigDecimal("50.0"), result.get(0).scoreDetail().ingredient());
        assertEquals(1L, result.get(1).recipeId());

        List<RecommendationItem> limited = recommend(List.of(a, b), uses, stock, tags, List.of(), Set.of(), 1);
        assertEquals(1, limited.size());
        assertEquals(2L, limited.get(0).recipeId());
    }

    private List<RecommendationItem> recommend(List<Recipe> recipes,
                                               Map<Long, List<RecipeIngredient>> uses,
                                               List<FridgeItem> stock,
                                               Map<Long, List<String>> tags,
                                               List<String> preferences,
                                               Set<Long> avoid,
                                               int limit) {
        Map<Long, Ingredient> ingredients = new HashMap<>();
        ingredients.put(2L, ingredient(2, "番茄", "个"));
        ingredients.put(3L, ingredient(3, "青椒", "个"));
        ingredients.put(6L, ingredient(6, "西兰花", "颗"));
        ingredients.put(17L, ingredient(17, "猪里脊", "克"));
        ingredients.put(21L, ingredient(21, "鸡蛋", "个"));
        return engine.recommend(recipes, uses, ingredients, tags, stock, preferences, avoid, today, limit);
    }

    private Recipe recipe(long id) {
        Recipe recipe = new Recipe();
        recipe.setId(id);
        recipe.setName("测试菜谱" + id);
        recipe.setCategory("家常菜");
        recipe.setDifficulty("简单");
        recipe.setCookTimeMinutes(15);
        recipe.setServings(2);
        recipe.setDescription("用于测试的菜谱");
        return recipe;
    }

    private RecipeIngredient use(long recipeId, long ingredientId, String amount, boolean main, int sort) {
        RecipeIngredient use = new RecipeIngredient();
        use.setRecipeId(recipeId);
        use.setIngredientId(ingredientId);
        use.setAmount(new BigDecimal(amount));
        use.setIsMain(main ? 1 : 0);
        use.setSortOrder(sort);
        return use;
    }

    private Ingredient ingredient(long id, String name, String unit) {
        Ingredient ingredient = new Ingredient();
        ingredient.setId(id);
        ingredient.setName(name);
        ingredient.setDefaultUnit(unit);
        ingredient.setCategory("测试");
        return ingredient;
    }

    private FridgeItem stock(long id, long ingredientId, String quantity, LocalDate expireDate) {
        FridgeItem item = new FridgeItem();
        item.setId(id);
        item.setUserId(1L);
        item.setIngredientId(ingredientId);
        item.setQuantity(new BigDecimal(quantity));
        item.setPurchaseDate(expireDate.minusDays(1));
        item.setExpireDate(expireDate);
        return item;
    }
}
