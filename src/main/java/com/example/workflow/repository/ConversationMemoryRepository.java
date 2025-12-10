package com.example.workflow.repository;

import com.example.workflow.entity.ConversationMemory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ConversationMemoryRepository extends JpaRepository<ConversationMemory, Long> {
    List<ConversationMemory> findBySessionIdOrderByCreatedAtAsc(String sessionId);
}
