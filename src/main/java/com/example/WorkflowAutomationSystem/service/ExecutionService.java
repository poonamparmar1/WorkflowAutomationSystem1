package com.example.WorkflowAutomationSystem.service;

import com.example.WorkflowAutomationSystem.entity.Workflow;
import com.example.WorkflowAutomationSystem.entity.WorkflowNode;
import com.example.WorkflowAutomationSystem.entity.WorkflowNodeType;
import com.example.WorkflowAutomationSystem.repository.KnowledgeChunkRepository;
import com.example.WorkflowAutomationSystem.repository.WorkflowNodeRepository;
import com.example.WorkflowAutomationSystem.repository.WorkflowRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ExecutionService {
    private final WorkflowRepository workflowRepository;
    private final WorkflowNodeRepository nodeRepository;
    private final KnowledgeChunkRepository knowledgeRepo;
    private final ChunkingService chunkingService;
    private final RagService ragService;
    private final MemoryService memoryService;

    @Data
    public static class ExecutionResult {
        private final Map<Long, String> nodeOutputs = new HashMap<>();
        private String finalOutput;
        private int progress; // percent
        private String status;
    }

    @Transactional
    public ExecutionResult execute(Long workflowId, String initialInput) {
        Workflow wf = workflowRepository.findById(workflowId).orElseThrow();
        List<WorkflowNode> nodes = nodeRepository.findByWorkflow_IdOrderByPositionAsc(workflowId);
        ExecutionResult result = new ExecutionResult();
        String current = initialInput;
        int n = Math.max(nodes.size(), 1);
        int i = 0;
        for (WorkflowNode node : nodes) {
            switch (node.getType()) {
                case INPUT -> {
                    // INPUT: optionally override with provided config default
                    String def = node.getConfig().getOrDefault("defaultText", "");
                    if (current == null || current.isBlank()) current = def;
                    result.getNodeOutputs().put(node.getId(), current);
                }
                case STORE -> {
                    // STORE: chunk and persist
                    int maxLen = Integer.parseInt(node.getConfig().getOrDefault("maxLen", "400"));
                    String source = node.getConfig().getOrDefault("source", "manual");
                    for (String chunk : chunkingService.chunkText(current, maxLen)) {
                        var kc = com.example.WorkflowAutomationSystem.entity.KnowledgeChunk.builder()
                                .content(chunk)
                                .source(source)
                                .keywords(extractKeywords(chunk))
                                .build();
                        knowledgeRepo.save(kc);
                    }
                    result.getNodeOutputs().put(node.getId(), "Stored to knowledge base.");
                }
                case RAG -> {
                    int topK = Integer.parseInt(node.getConfig().getOrDefault("topK", "5"));
                    String answer = ragService.retrieveAndGenerate(current, topK);
                    current = answer;
                    result.getNodeOutputs().put(node.getId(), answer);
                }
                case MEMORY -> {
                    Long wfId = wf.getId();
                    String mem = memoryService.appendToMemory(wfId, node.getConfig().getOrDefault("user", current), current);
                    result.getNodeOutputs().put(node.getId(), mem);
                }
                case OUTPUT -> {
                    result.getNodeOutputs().put(node.getId(), current);
                    result.setFinalOutput(current);
                }
            }
            i++;
            result.setProgress((int) ((i * 100.0) / n));
        }
        result.setStatus("COMPLETED");
        return result;
    }

    private String extractKeywords(String text) {
        // naive keyword extraction: top unique tokens
        return java.util.Arrays.stream(text.toLowerCase().split("[^a-z0-9]+"))
                .filter(s -> s.length() > 3)
                .distinct()
                .limit(20)
                .reduce((a, b) -> a + "," + b)
                .orElse("");
    }
}
