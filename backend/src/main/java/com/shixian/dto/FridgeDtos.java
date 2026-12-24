package com.shixian.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class FridgeDtos {

    private FridgeDtos() {
    }

    public record CreateRequest(
            @NotNull(message = "请选择食材")
            Long ingredientId,
            @NotNull(message = "请输入数量")
            @DecimalMin(value = "0.01", message = "数量必须大于 0")
            @Digits(integer = 8, fraction = 2, message = "数量最多保留两位小数")
            BigDecimal quantity,
            @NotNull(message = "请选择购买日期")
            LocalDate purchaseDate,
            @NotNull(message = "请选择到期日")
            LocalDate expireDate
    ) {
    }

    public record UpdateRequest(
            @NotNull(message = "请输入数量")
            @DecimalMin(value = "0.01", message = "数量必须大于 0")
            @Digits(integer = 8, fraction = 2, message = "数量最多保留两位小数")
            BigDecimal quantity,
            @NotNull(message = "请选择购买日期")
            LocalDate purchaseDate,
            @NotNull(message = "请选择到期日")
            LocalDate expireDate
    ) {
    }

    public record FridgeItemVO(
            Long id,
            Long ingredientId,
            String ingredientName,
            String category,
            BigDecimal quantity,
            String unit,
            LocalDate purchaseDate,
            LocalDate expireDate,
            long daysLeft,
            String status
    ) {
    }
}
