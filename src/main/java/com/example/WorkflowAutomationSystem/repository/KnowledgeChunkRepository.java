package com.example.WorkflowAutomationSystem.repository;

import com.example.WorkflowAutomationSystem.entity.KnowledgeChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface KnowledgeChunkRepository extends JpaRepository<KnowledgeChunk, Long> {

    @Query("SELECT k FROM KnowledgeChunk k WHERE LOWER(k.content) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(k.keywords) LIKE LOWER(CONCAT('%', :q, '%'))")
    List<KnowledgeChunk> search(@Param("q") String query);
}
