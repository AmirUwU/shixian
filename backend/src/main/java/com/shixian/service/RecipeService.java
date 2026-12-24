package com.shixian.service;

import com.shixian.common.BizException;
import com.shixian.common.JsonUtil;
import com.shixian.common.PageResult;
import com.shixian.dto.RecipeDtos.IngredientUseVO;
import com.shixian.dto.RecipeDtos.RecipeDetail;
import com.shixian.dto.RecipeDtos.RecipeSummary;
import com.shixian.dto.RecipeDtos.StepVO;
import com.shixian.entity.Ingredient;
import com.shixian.entity.Recipe;
import com.shixian.entity.RecipeIngredient;
import com.shixian.mapper.FavoriteMapper;
import com.shixian.mapper.IngredientMapper;
import com.shixian.mapper.RecipeMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecipeService {

    private final RecipeMapper recipeMapper;
    private final IngredientMapper ingredientMapper;
    private final FavoriteMapper favoriteMapper;
    private final JsonUtil jsonUtil;

    public RecipeService(RecipeMapper recipeMapper, IngredientMapper ingredientMapper,
                         FavoriteMapper favoriteMapper, JsonUtil jsonUtil) {
        this.recipeMapper = recipeMapper;
        this.ingredientMapper = ingredientMapper;
        this.favoriteMapper = favoriteMapper;
        this.jsonUtil = jsonUtil;
    }

    public PageResult<RecipeSummary> list(String keyword, String category, String taste, int page, int size) {
        if (page < 1) {
            throw BizException.badRequest("页码必须从 1 开始");
        }
        if (size < 1 || size > 50) {
            throw BizException.badRequest("每页数量需在 1-50 之间");
        }
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        String cat = category == null ? "" : category.trim();
        String tasteTag = taste == null ? "" : taste.trim();
        List<RecipeSummary> filtered = recipeMapper.findAll().stream()
                .filter(r -> kw.isEmpty() || r.getName().toLowerCase().contains(kw))
                .filter(r -> cat.isEmpty() || r.getCategory().equals(cat))
                .filter(r -> tasteTag.isEmpty() || tagsOf(r).contains(tasteTag))
                .map(this::toSummary)
                .toList();
        return PageResult.of(filtered, page, size);
    }

    public RecipeDetail detail(Long userId, Long id) {
        Recipe recipe = requireRecipe(id);
        Map<Long, Ingredient> ingredientMap = new HashMap<>();
        for (Ingredient ingredient : ingredientMapper.findAll(null, null)) {
            ingredientMap.put(ingredient.getId(), ingredient);
        }
        List<IngredientUseVO> uses = recipeMapper.findIngredientsByRecipeId(id).stream()
                .map(ri -> {
                    Ingredient ingredient = ingredientMap.get(ri.getIngredientId());
                    if (ingredient == null) {
                        throw BizException.notFound("菜谱关联的食材不存在");
                    }
                    return new IngredientUseVO(ri.getIngredientId(), ingredient.getName(), ri.getAmount(),
                            ingredient.getDefaultUnit(), ri.getIsMain() != null && ri.getIsMain() == 1);
                })
                .toList();
        List<StepVO> steps = recipeMapper.findStepsByRecipeId(id).stream()
                .map(s -> new StepVO(s.getStepNo(), s.getContent()))
                .toList();
        return new RecipeDetail(recipe.getId(), recipe.getName(), recipe.getCategory(), tagsOf(recipe),
                recipe.getDifficulty(), recipe.getCookTimeMinutes(), recipe.getServings(), recipe.getDescription(),
                recipe.getTips(), uses, steps, favoriteMapper.count(userId, id) > 0);
    }

    public Recipe requireRecipe(Long id) {
        Recipe recipe = recipeMapper.findById(id);
        if (recipe == null) {
            throw BizException.notFound("菜谱不存在");
        }
        return recipe;
    }

    public RecipeSummary toSummary(Recipe recipe) {
        return new RecipeSummary(recipe.getId(), recipe.getName(), recipe.getCategory(), tagsOf(recipe),
                recipe.getDifficulty(), recipe.getCookTimeMinutes(), recipe.getServings(), recipe.getDescription());
    }

    public List<String> tagsOf(Recipe recipe) {
        return jsonUtil.readStringList(recipe.getTasteTags());
    }
}
