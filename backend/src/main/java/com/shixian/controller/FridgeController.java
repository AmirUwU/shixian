package com.shixian.controller;

import com.shixian.common.ApiResponse;
import com.shixian.config.AuthInterceptor;
import com.shixian.dto.FridgeDtos.CreateRequest;
import com.shixian.dto.FridgeDtos.FridgeItemVO;
import com.shixian.dto.FridgeDtos.UpdateRequest;
import com.shixian.service.FridgeService;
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
@RequestMapping("/api/fridge/items")
public class FridgeController {

    private final FridgeService fridgeService;

    public FridgeController(FridgeService fridgeService) {
        this.fridgeService = fridgeService;
    }

    @GetMapping
    public ApiResponse<List<FridgeItemVO>> list(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) String category,
                                                @RequestParam(required = false) String status) {
        return ApiResponse.ok(fridgeService.list(userId, keyword, category, status));
    }

    @PostMapping
    public ApiResponse<FridgeItemVO> create(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                            @Valid @RequestBody CreateRequest request) {
        return ApiResponse.ok(fridgeService.create(userId, request));
    }

    @PutMapping("/{id}")
    public ApiResponse<FridgeItemVO> update(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                            @PathVariable Long id,
                                            @Valid @RequestBody UpdateRequest request) {
        return ApiResponse.ok(fridgeService.update(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) Long userId,
                                    @PathVariable Long id) {
        fridgeService.delete(userId, id);
        return ApiResponse.ok();
    }
}
