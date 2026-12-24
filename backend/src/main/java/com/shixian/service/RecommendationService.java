package com.shixian.service;

import com.shixian.common.BizException;
import com.shixian.common.JsonUtil;
import com.shixian.dto.RecommendationDtos.RecommendationItem;
import com.shixian.dto.RecommendationDtos.RecommendationResponse;
import com.shixian.entity.FridgeItem;
import com.shixian.entity.Ingredient;
import com.shixian.entity.Recipe;
import com.shixian.entity.RecipeIngredient;
import com.shixian.mapper.FridgeMapper;
import com.shixian.mapper.IngredientMapper;
import com.shixian.mapper.PreferenceMapper;
import com.shixian.mapper.RecipeMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class RecommendationService {

    private final RecipeMapper recipeMapper;
    private final IngredientMapper ingredientMapper;
    private final FridgeMapper fridgeMapper;
    private final PreferenceMapper preferenceMapper;
    private final RecipeService recipeService;
    private final RecommendationEngine engine;
    private final JsonUtil jsonUtil;

    public RecommendationService(RecipeMapper recipeMapper, IngredientMapper ingredientMapper,
                                 FridgeMapper fridgeMapper, PreferenceMapper preferenceMapper,
                                 RecipeService recipeService, RecommendationEngine engine, JsonUtil jsonUtil) {
        this.recipeMapper = recipeMapper;
        this.ingredientMapper = ingredientMapper;
        this.fridgeMapper = fridgeMapper;
        this.preferenceMapper = preferenceMapper;
        this.recipeService = recipeService;
        this.engine = engine;
        this.jsonUtil = jsonUtil;
    }

    public RecommendationResponse recommend(Long userId, int limit) {
        if (limit < 1 || limit > 20) {
            throw BizException.badRequest("推荐数量需在 1-20 之间");
        }
        LocalDate today = LocalDate.now();
        List<FridgeItem> fridgeItems = fridgeMapper.findByUser(userId);
        boolean hasUsable = fridgeItems.stream().anyMatch(item -> item.getExpireDate() != null
                && !item.getExpireDate().isBefore(today) && item.getQuantity() != null
                && item.getQuantity().signum() > 0);
        if (!hasUsable) {
            String message = fridgeItems.isEmpty()
                    ? "冰箱里还没有可用食材，先去录入食材吧。"
                    : "冰箱里只有已过期或不可用的食材，请先清理并补充新鲜食材。";
            return new RecommendationResponse(List.of(), message);
        }

        List<Recipe> recipes = recipeMapper.findAll();
        Map<Long, Ingredient> ingredientById = new HashMap<>();
        for (Ingredient ingredient : ingredientMapper.findAll(null, null)) {
            ingredientById.put(ingredient.getId(), ingredient);
        }
        Map<Long, List<RecipeIngredient>> recipeIngredients = new HashMap<>();
        for (RecipeIngredient use : recipeMapper.findAllIngredients()) {
            recipeIngredients.computeIfAbsent(use.getRecipeId(), key -> new java.util.ArrayList<>()).add(use);
        }
        Map<Long, List<String>> recipeTasteTags = new HashMap<>();
        for (Recipe recipe : recipes) {
            recipeTasteTags.put(recipe.getId(), recipeService.tagsOf(recipe));
        }

        List<String> preferredTastes = recipeServiceTags(userId);
        Set<Long> avoidIds = new HashSet<>(preferenceMapper.findAvoidIngredientIds(userId));
        List<RecommendationItem> items = engine.recommend(recipes, recipeIngredients, ingredientById, recipeTasteTags,
                fridgeItems, preferredTastes, avoidIds, today, limit);
        if (items.isEmpty()) {
            String message = avoidIds.isEmpty()
                    ? "暂时没有可推荐的菜谱。"
                    : "按你的忌口条件过滤后，暂时没有可推荐的菜谱。";
            return new RecommendationResponse(List.of(), message);
        }
        return new RecommendationResponse(items, "已为你推荐 " + items.size() + " 道菜。");
    }

    private List<String> recipeServiceTags(Long userId) {
        return jsonUtil.readStringList(preferenceMapper.findTasteTags(userId));
    }
}
