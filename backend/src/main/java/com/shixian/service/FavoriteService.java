package com.shixian.service;

import com.shixian.common.BizException;
import com.shixian.dto.RecipeDtos.RecipeSummary;
import com.shixian.mapper.FavoriteMapper;
import com.shixian.mapper.RecipeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final RecipeMapper recipeMapper;
    private final RecipeService recipeService;

    public FavoriteService(FavoriteMapper favoriteMapper, RecipeMapper recipeMapper, RecipeService recipeService) {
        this.favoriteMapper = favoriteMapper;
        this.recipeMapper = recipeMapper;
        this.recipeService = recipeService;
    }

    public List<RecipeSummary> list(Long userId) {
        return favoriteMapper.findRecipesByUser(userId).stream().map(recipeService::toSummary).toList();
    }

    @Transactional
    public void add(Long userId, Long recipeId) {
        if (recipeMapper.findById(recipeId) == null) {
            throw BizException.notFound("菜谱不存在");
        }
        if (favoriteMapper.count(userId, recipeId) > 0) {
            throw BizException.conflict("已经收藏过这道菜了");
        }
        favoriteMapper.insert(userId, recipeId);
    }

    @Transactional
    public void remove(Long userId, Long recipeId) {
        if (recipeMapper.findById(recipeId) == null) {
            throw BizException.notFound("菜谱不存在");
        }
        favoriteMapper.delete(userId, recipeId);
    }
}
