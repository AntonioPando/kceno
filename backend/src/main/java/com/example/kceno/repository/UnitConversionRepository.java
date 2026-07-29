package com.example.kceno.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.kceno.entity.UnitConversion;

@Repository
public interface UnitConversionRepository extends JpaRepository<UnitConversion, Integer> {
    Optional<UnitConversion> findByFromUnitIdAndToUnitId(Integer fromId, Integer toId);
}
