package com.example.kceno.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.kceno.entity.MealType;

@Repository
public interface MealTypeRepository extends JpaRepository<MealType, Short> {
}
