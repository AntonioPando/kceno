package com.example.kceno.dto;

import java.math.BigDecimal;

public class RecipeIngredientDto {
    private Long recipeId;
    private Long productId;
    private BigDecimal quantity;
    private Integer unitId;
    private Boolean optional;

    public Long getRecipeId() { return recipeId; }
    public void setRecipeId(Long recipeId) { this.recipeId = recipeId; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public Integer getUnitId() { return unitId; }
    public void setUnitId(Integer unitId) { this.unitId = unitId; }

    public Boolean getOptional() { return optional; }
    public void setOptional(Boolean optional) { this.optional = optional; }
}
