package com.shixian.entity;

import java.math.BigDecimal;

public class RecipeIngredient {
    private Long id;
    private Long recipeId;
    private Long ingredientId;
    private BigDecimal amount;
    private Integer isMain;
    private Integer sortOrder;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRecipeId() { return recipeId; }
    public void setRecipeId(Long recipeId) { this.recipeId = recipeId; }
    public Long getIngredientId() { return ingredientId; }
    public void setIngredientId(Long ingredientId) { this.ingredientId = ingredientId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Integer getIsMain() { return isMain; }
    public void setIsMain(Integer isMain) { this.isMain = isMain; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}
