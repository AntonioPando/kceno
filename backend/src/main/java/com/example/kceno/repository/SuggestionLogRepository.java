package com.example.kceno.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.kceno.entity.SuggestionLog;

@Repository
public interface SuggestionLogRepository extends JpaRepository<SuggestionLog, Long> {
    List<SuggestionLog> findByUserId(Long userId);
}
