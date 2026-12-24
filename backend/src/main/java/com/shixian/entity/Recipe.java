package com.shixian.entity;

import java.time.LocalDateTime;

public class Recipe {
    private Long id;
    private String name;
    private String category;
    private String tasteTags;
    private String difficulty;
    private Integer cookTimeMinutes;
    private Integer servings;
    private String description;
    private String tips;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getTasteTags() { return tasteTags; }
    public void setTasteTags(String tasteTags) { this.tasteTags = tasteTags; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public Integer getCookTimeMinutes() { return cookTimeMinutes; }
    public void setCookTimeMinutes(Integer cookTimeMinutes) { this.cookTimeMinutes = cookTimeMinutes; }
    public Integer getServings() { return servings; }
    public void setServings(Integer servings) { this.servings = servings; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getTips() { return tips; }
    public void setTips(String tips) { this.tips = tips; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
