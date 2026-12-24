package com.shixian.controller;

import com.shixian.common.ApiResponse;
import com.shixian.config.AuthInterceptor;
import com.shixian.dto.ShoppingDtos.AddRequest;
import com.shixian.dto.ShoppingDtos.CheckedRequest;
import com.shixian.dto.ShoppingDtos.FromRecipeResult;
import com.shixian.dto.ShoppingDtos.QuantityRequest;
import com.shixian.dto.ShoppingDtos.RestockResult;
import com.shixian.dto.ShoppingDtos.ShoppingItemVO;
import com.shixian.service.ShoppingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/shopping-list")
public class ShoppingController {

    private final ShoppingService shoppingService;

    public ShoppingController(ShoppingService shoppingService) {
        this.shoppingService = shoppingService;
    }

    @GetMapping
    public ApiResponse<List<ShoppingItemVO>> list(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId) {
        return ApiResponse.ok(shoppingService.list(userId));
    }

    @PostMapping("/items")
    public ApiResponse<ShoppingItemVO> add(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                           @Valid @RequestBody AddRequest request) {
        return ApiResponse.ok(shoppingService.addManual(userId, request));
    }

    @PutMapping("/items/{id}")
    public ApiResponse<ShoppingItemVO> updateQuantity(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                                      @PathVariable Long id,
                                                      @Valid @RequestBody QuantityRequest request) {
        return ApiResponse.ok(shoppingService.updateQuantity(userId, id, request.quantity()));
    }

    @PatchMapping("/items/{id}/checked")
    public ApiResponse<ShoppingItemVO> setChecked(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                                  @PathVariable Long id,
                                                  @Valid @RequestBody CheckedRequest request) {
        return ApiResponse.ok(shoppingService.setChecked(userId, id, request.checked()));
    }

    @DeleteMapping("/items/{id}")
    public ApiResponse<Void> delete(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                    @PathVariable Long id) {
        shoppingService.delete(userId, id);
        return ApiResponse.ok();
    }

    @PostMapping("/from-recipe/{recipeId}")
    public ApiResponse<FromRecipeResult> addFromRecipe(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                                       @PathVariable Long recipeId) {
        return ApiResponse.ok(shoppingService.addFromRecipe(userId, recipeId));
    }

    @PostMapping("/restock")
    public ApiResponse<RestockResult> restock(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId) {
        return ApiResponse.ok(shoppingService.restock(userId));
    }
}
