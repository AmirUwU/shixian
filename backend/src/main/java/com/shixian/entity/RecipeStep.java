package com.shixian.entity;

public class RecipeStep {
    private Long id;
    private Long recipeId;
    private Integer stepNo;
    private String content;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRecipeId() { return recipeId; }
    public void setRecipeId(Long recipeId) { this.recipeId = recipeId; }
    public Integer getStepNo() { return stepNo; }
    public void setStepNo(Integer stepNo) { this.stepNo = stepNo; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
