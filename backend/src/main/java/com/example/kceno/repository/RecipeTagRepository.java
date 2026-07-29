package com.example.kceno.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.kceno.entity.RecipeTag;

@Repository
public interface RecipeTagRepository extends JpaRepository<RecipeTag, Integer> {
    Optional<RecipeTag> findByName(String name);
}
