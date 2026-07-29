package com.example.kceno.dto;

import java.time.LocalDateTime;
import java.util.Set;

public class RecipeDto {
    private Long id;
    private String name;
    private String instructions;
    private Integer servings;
    private Integer prepMinutes;
    private Integer cookMinutes;
    private Short mealTypeId;
    private Short difficulty;
    private Boolean isPublic;
    private Long createdById;
    private LocalDateTime createdAt;
    private Set<Integer> tagIds;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public Integer getServings() { return servings; }
    public void setServings(Integer servings) { this.servings = servings; }

    public Integer getPrepMinutes() { return prepMinutes; }
    public void setPrepMinutes(Integer prepMinutes) { this.prepMinutes = prepMinutes; }

    public Integer getCookMinutes() { return cookMinutes; }
    public void setCookMinutes(Integer cookMinutes) { this.cookMinutes = cookMinutes; }

    public Short getMealTypeId() { return mealTypeId; }
    public void setMealTypeId(Short mealTypeId) { this.mealTypeId = mealTypeId; }

    public Short getDifficulty() { return difficulty; }
    public void setDifficulty(Short difficulty) { this.difficulty = difficulty; }

    public Boolean getIsPublic() { return isPublic; }
    public void setIsPublic(Boolean isPublic) { this.isPublic = isPublic; }

    public Long getCreatedById() { return createdById; }
    public void setCreatedById(Long createdById) { this.createdById = createdById; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Set<Integer> getTagIds() { return tagIds; }
    public void setTagIds(Set<Integer> tagIds) { this.tagIds = tagIds; }
}
