package com.shixian.controller;

import com.shixian.common.ApiResponse;
import com.shixian.common.MetaConstants;
import com.shixian.dto.CommonDtos.MetaVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/meta")
public class MetaController {

    @GetMapping
    public ApiResponse<MetaVO> meta() {
        return ApiResponse.ok(new MetaVO(MetaConstants.TASTE_TAGS, MetaConstants.INGREDIENT_CATEGORIES,
                MetaConstants.UNITS, MetaConstants.RECIPE_CATEGORIES, MetaConstants.DIFFICULTIES));
    }
}
