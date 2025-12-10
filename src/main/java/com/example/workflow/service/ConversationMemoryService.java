package com.example.workflow.service;

import com.example.workflow.entity.ConversationMemory;
import com.example.workflow.repository.ConversationMemoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationMemoryService {
    private final ConversationMemoryRepository conversationMemoryRepository;
    
    public String createSession() {
        return UUID.randomUUID().toString();
    }
    
    @Transactional
    public ConversationMemory addMessage(String sessionId, String message, String role) {
        ConversationMemory memory = new ConversationMemory();
        memory.setSessionId(sessionId);
        memory.setMessage(message);
        memory.setRole(role);
        return conversationMemoryRepository.save(memory);
    }
    
    public List<ConversationMemory> getConversationHistory(String sessionId) {
        return conversationMemoryRepository.findBySessionIdOrderByCreatedAtAsc(sessionId);
    }
    
    public String getContextString(String sessionId) {
        List<ConversationMemory> history = getConversationHistory(sessionId);
        StringBuilder context = new StringBuilder();
        
        for (ConversationMemory memory : history) {
            context.append(memory.getRole()).append(": ")
                   .append(memory.getMessage()).append("\n");
        }
        
        return context.toString();
    }
}
