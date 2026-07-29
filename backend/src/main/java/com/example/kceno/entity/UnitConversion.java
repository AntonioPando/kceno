package com.example.kceno.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "unit_conversions", uniqueConstraints = @UniqueConstraint(columnNames = {"from_unit_id","to_unit_id"}))
public class UnitConversion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_unit_id")
    private Unit fromUnit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_unit_id")
    private Unit toUnit;

    @Column(precision = 24, scale = 12, nullable = false)
    private BigDecimal factor;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Unit getFromUnit() { return fromUnit; }
    public void setFromUnit(Unit fromUnit) { this.fromUnit = fromUnit; }

    public Unit getToUnit() { return toUnit; }
    public void setToUnit(Unit toUnit) { this.toUnit = toUnit; }

    public BigDecimal getFactor() { return factor; }
    public void setFactor(BigDecimal factor) { this.factor = factor; }
}
