package com.shixian.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class IngredientDtos {

    private IngredientDtos() {
    }

    public record IngredientRequest(
            @NotBlank(message = "请输入食材名称")
            @Size(max = 50, message = "食材名称最多 50 个字")
            String name,
            @NotBlank(message = "请选择食材分类")
            String category,
            @NotBlank(message = "请选择默认单位")
            String defaultUnit,
            @NotNull(message = "请输入默认保质期天数")
            @Min(value = 1, message = "默认保质期至少 1 天")
            @Max(value = 3650, message = "默认保质期最多 3650 天")
            Integer defaultShelfLifeDays
    ) {
    }

    public record IngredientVO(
            Long id,
            String name,
            String category,
            String defaultUnit,
            Integer defaultShelfLifeDays,
            boolean system,
            boolean mine
    ) {
    }
}
