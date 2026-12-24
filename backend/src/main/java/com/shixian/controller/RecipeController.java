package com.shixian.controller;

import com.shixian.common.ApiResponse;
import com.shixian.common.PageResult;
import com.shixian.config.AuthInterceptor;
import com.shixian.dto.RecipeDtos.RecipeDetail;
import com.shixian.dto.RecipeDtos.RecipeSummary;
import com.shixian.service.RecipeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping
    public ApiResponse<PageResult<RecipeSummary>> list(@RequestParam(required = false) String keyword,
                                                       @RequestParam(required = false) String category,
                                                       @RequestParam(required = false) String taste,
                                                       @RequestParam(defaultValue = "1") int page,
                                                       @RequestParam(defaultValue = "9") int size) {
        return ApiResponse.ok(recipeService.list(keyword, category, taste, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<RecipeDetail> detail(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                            @PathVariable Long id) {
        return ApiResponse.ok(recipeService.detail(userId, id));
    }
}
