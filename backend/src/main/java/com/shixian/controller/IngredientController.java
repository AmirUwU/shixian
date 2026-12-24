package com.shixian.controller;

import com.shixian.common.ApiResponse;
import com.shixian.config.AuthInterceptor;
import com.shixian.dto.IngredientDtos.IngredientRequest;
import com.shixian.dto.IngredientDtos.IngredientVO;
import com.shixian.service.IngredientService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ingredients")
public class IngredientController {

    private final IngredientService ingredientService;

    public IngredientController(IngredientService ingredientService) {
        this.ingredientService = ingredientService;
    }

    @GetMapping
    public ApiResponse<List<IngredientVO>> list(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) String category) {
        return ApiResponse.ok(ingredientService.list(userId, keyword, category));
    }

    @PostMapping
    public ApiResponse<IngredientVO> create(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                            @Valid @RequestBody IngredientRequest request) {
        return ApiResponse.ok(ingredientService.create(userId, request));
    }

    @PutMapping("/{id}")
    public ApiResponse<IngredientVO> update(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                            @PathVariable Long id,
                                            @Valid @RequestBody IngredientRequest request) {
        return ApiResponse.ok(ingredientService.update(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                    @PathVariable Long id) {
        ingredientService.delete(userId, id);
        return ApiResponse.ok();
    }
}
