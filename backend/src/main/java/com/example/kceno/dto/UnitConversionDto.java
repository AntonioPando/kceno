package com.example.kceno.dto;

import java.math.BigDecimal;

public class UnitConversionDto {
    private Integer id;
    private Integer fromUnitId;
    private Integer toUnitId;
    private BigDecimal factor;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getFromUnitId() { return fromUnitId; }
    public void setFromUnitId(Integer fromUnitId) { this.fromUnitId = fromUnitId; }

    public Integer getToUnitId() { return toUnitId; }
    public void setToUnitId(Integer toUnitId) { this.toUnitId = toUnitId; }

    public BigDecimal getFactor() { return factor; }
    public void setFactor(BigDecimal factor) { this.factor = factor; }
}
