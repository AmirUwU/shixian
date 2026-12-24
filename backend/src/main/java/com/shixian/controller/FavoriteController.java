package com.shixian.controller;

import com.shixian.common.ApiResponse;
import com.shixian.config.AuthInterceptor;
import com.shixian.dto.RecipeDtos.RecipeSummary;
import com.shixian.service.FavoriteService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public ApiResponse<List<RecipeSummary>> list(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId) {
        return ApiResponse.ok(favoriteService.list(userId));
    }

    @PostMapping("/{recipeId}")
    public ApiResponse<Void> add(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                 @PathVariable Long recipeId) {
        favoriteService.add(userId, recipeId);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{recipeId}")
    public ApiResponse<Void> remove(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                    @PathVariable Long recipeId) {
        favoriteService.remove(userId, recipeId);
        return ApiResponse.ok();
    }
}
