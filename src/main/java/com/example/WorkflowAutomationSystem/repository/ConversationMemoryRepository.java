package com.example.WorkflowAutomationSystem.repository;

import com.example.WorkflowAutomationSystem.entity.ConversationMemory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConversationMemoryRepository extends JpaRepository<ConversationMemory, Long> {
    Optional<ConversationMemory> findByWorkflowId(Long workflowId);
}
