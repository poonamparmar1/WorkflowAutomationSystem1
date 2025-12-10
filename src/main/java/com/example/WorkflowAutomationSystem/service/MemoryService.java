package com.example.WorkflowAutomationSystem.service;

import com.example.WorkflowAutomationSystem.entity.ConversationMemory;
import com.example.WorkflowAutomationSystem.repository.ConversationMemoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemoryService {
    private final ConversationMemoryRepository memoryRepository;

    public String appendToMemory(Long workflowId, String userInput, String systemOutput) {
        ConversationMemory memory = memoryRepository.findByWorkflowId(workflowId)
                .orElseGet(() -> {
                    ConversationMemory m = new ConversationMemory();
                    m.setWorkflowId(workflowId);
                    m.setHistory("");
                    return m;
                });
        StringBuilder sb = new StringBuilder(memory.getHistory() == null ? "" : memory.getHistory());
        if (userInput != null && !userInput.isBlank()) {
            sb.append("User: ").append(userInput).append("\n");
        }
        if (systemOutput != null && !systemOutput.isBlank()) {
            sb.append("System: ").append(systemOutput).append("\n");
        }
        memory.setHistory(sb.toString());
        memoryRepository.save(memory);
        return memory.getHistory();
    }

    public String getMemory(Long workflowId) {
        return memoryRepository.findByWorkflowId(workflowId).map(ConversationMemory::getHistory).orElse("");
    }
}
