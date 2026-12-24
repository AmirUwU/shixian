package com.shixian.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public final class ShoppingDtos {

    private ShoppingDtos() {
    }

    public record AddRequest(
            @NotNull(message = "请选择食材")
            Long ingredientId,
            @NotNull(message = "请输入数量")
            @DecimalMin(value = "0.01", message = "数量必须大于 0")
            @Digits(integer = 8, fraction = 2, message = "数量最多保留两位小数")
            BigDecimal quantity
    ) {
    }

    public record QuantityRequest(
            @NotNull(message = "请输入数量")
            @DecimalMin(value = "0.01", message = "数量必须大于 0")
            @Digits(integer = 8, fraction = 2, message = "数量最多保留两位小数")
            BigDecimal quantity
    ) {
    }

    public record CheckedRequest(@NotNull(message = "请选择是否已买") Boolean checked) {
    }

    public record ShoppingItemVO(
            Long id,
            Long ingredientId,
            String ingredientName,
            BigDecimal quantity,
            String unit,
            boolean checked
    ) {
    }

    public record FromRecipeResult(int addedCount, List<ShoppingItemVO> items, String message) {
    }

    public record RestockResult(int restockedCount, String message) {
    }
}
