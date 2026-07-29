package com.example.kceno.dto;

import java.time.LocalDateTime;

public class ProductDto {
    private Long id;
    private String name;
    private String description;
    private String category;
    private Integer defaultUnitId;
    private String barcode;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Integer getDefaultUnitId() { return defaultUnitId; }
    public void setDefaultUnitId(Integer defaultUnitId) { this.defaultUnitId = defaultUnitId; }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
