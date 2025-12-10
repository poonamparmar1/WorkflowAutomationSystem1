package com.example.workflow.service;

import com.example.workflow.entity.*;
import com.example.workflow.repository.WorkflowExecutionRepository;
import com.example.workflow.repository.WorkflowRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowExecutionService {
    private final WorkflowRepository workflowRepository;
    private final WorkflowExecutionRepository executionRepository;
    private final KnowledgeBaseService knowledgeBaseService;
    private final ConversationMemoryService conversationMemoryService;
    
    @Transactional
    public WorkflowExecution executeWorkflow(Long workflowId, String inputData, String sessionId) {
        Workflow workflow = workflowRepository.findById(workflowId)
            .orElseThrow(() -> new RuntimeException("Workflow not found"));
        
        WorkflowExecution execution = new WorkflowExecution();
        execution.setWorkflow(workflow);
        execution.setInputData(inputData);
        execution.setSessionId(sessionId != null ? sessionId : conversationMemoryService.createSession());
        execution.setStatus("RUNNING");
        execution = executionRepository.save(execution);
        
        try {
            String result = executeNodes(workflow, inputData, execution.getSessionId(), execution);
            execution.setOutputData(result);
            execution.setStatus("COMPLETED");
            execution.setCompletedAt(LocalDateTime.now());
        } catch (Exception e) {
            log.error("Workflow execution failed", e);
            execution.setStatus("FAILED");
            execution.setErrorMessage(e.getMessage());
            execution.setCompletedAt(LocalDateTime.now());
        }
        
        return executionRepository.save(execution);
    }
    
    private String executeNodes(Workflow workflow, String inputData, String sessionId, WorkflowExecution execution) throws Exception {
        List<WorkflowNode> nodes = workflow.getNodes();
        String currentData = inputData;
        
        for (WorkflowNode node : nodes) {
            execution.setCurrentNode(node.getNodeType() + " (Position: " + node.getPosition() + ")");
            executionRepository.save(execution);
            
            currentData = executeNode(node, currentData, sessionId);
        }
        
        return currentData;
    }
    
    private String executeNode(WorkflowNode node, String inputData, String sessionId) throws Exception {
        log.info("Executing node: {} at position {}", node.getNodeType(), node.getPosition());
        
        switch (node.getNodeType().toUpperCase()) {
            case "INPUT":
                return executeInputNode(node, inputData);
            case "STORE":
                return executeStoreNode(node, inputData);
            case "RAG":
                return executeRAGNode(node, inputData, sessionId);
            case "MEMORY":
                return executeMemoryNode(node, inputData, sessionId);
            case "OUTPUT":
                return executeOutputNode(node, inputData);
            default:
                throw new RuntimeException("Unknown node type: " + node.getNodeType());
        }
    }
    
    private String executeInputNode(WorkflowNode node, String inputData) {
        log.info("INPUT Node: Received data");
        return inputData;
    }
    
    private String executeStoreNode(WorkflowNode node, String inputData) {
        log.info("STORE Node: Storing content in knowledge base");
        List<KnowledgeChunk> chunks = knowledgeBaseService.storeContent(inputData, "workflow-input");
        return "Stored " + chunks.size() + " chunks in knowledge base. Original content: " + inputData;
    }
    
    private String executeRAGNode(WorkflowNode node, String inputData, String sessionId) {
        log.info("RAG Node: Retrieving and generating answer");
        
        // Extract query from input
        String query = inputData;
        
        // Retrieve relevant chunks
        List<KnowledgeChunk> relevantChunks = knowledgeBaseService.searchKnowledge(query);
        
        // Build context from chunks
        StringBuilder context = new StringBuilder();
        for (KnowledgeChunk chunk : relevantChunks) {
            context.append(chunk.getContent()).append("\n");
        }
        
        // Get conversation history
        String conversationContext = conversationMemoryService.getContextString(sessionId);
        
        // Generate answer (simplified - in production, use LLM API)
        String answer = generateAnswer(query, context.toString(), conversationContext);
        
        return answer;
    }
    
    private String executeMemoryNode(WorkflowNode node, String inputData, String sessionId) {
        log.info("MEMORY Node: Storing conversation");
        conversationMemoryService.addMessage(sessionId, inputData, "user");
        return inputData;
    }
    
    private String executeOutputNode(WorkflowNode node, String inputData) {
        log.info("OUTPUT Node: Returning result");
        return inputData;
    }
    
    private String generateAnswer(String query, String context, String conversationHistory) {
        // Simplified answer generation - in production, integrate with OpenAI/Anthropic API
        if (context.isEmpty()) {
            return "I don't have enough information to answer: " + query;
        }
        
        return "Based on the knowledge base, here's what I found:\n\n" + 
               context.substring(0, Math.min(500, context.length())) + 
               "\n\n[Answer generated from " + context.length() + " characters of context]";
    }
    
    public List<WorkflowExecution> getExecutionHistory(Long workflowId) {
        return executionRepository.findByWorkflowIdOrderByStartedAtDesc(workflowId);
    }
    
    public WorkflowExecution getExecution(Long executionId) {
        return executionRepository.findById(executionId)
            .orElseThrow(() -> new RuntimeException("Execution not found"));
    }
}
