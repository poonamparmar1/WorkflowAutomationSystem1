package com.example.WorkflowAutomationSystem.service;

import com.example.WorkflowAutomationSystem.entity.KnowledgeChunk;
import com.example.WorkflowAutomationSystem.repository.KnowledgeChunkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RagService {
    private final KnowledgeChunkRepository knowledgeRepo;

    // Simple keyword retrieval + extractive answer for demo
    public String retrieveAndGenerate(String query, int topK) {
        List<KnowledgeChunk> hits = knowledgeRepo.search(query);
        List<KnowledgeChunk> top = hits.stream()
                .sorted(Comparator.comparingInt(k -> -score(k, query)))
                .limit(topK)
                .collect(Collectors.toList());
        StringBuilder context = new StringBuilder();
        for (KnowledgeChunk k : top) {
            context.append("[" + k.getSource() + "] ").append(k.getContent()).append("\n");
        }
        if (context.length() == 0) return "No relevant information found.";
        // naive generation: return concatenation and a brief sentence
        return "Context:\n" + context + "\nAnswer (heuristic): Based on the retrieved context, key points related to '" + query + "' are summarized above.";
    }

    private int score(KnowledgeChunk k, String q) {
        String lc = (k.getContent() + " " + k.getKeywords()).toLowerCase();
        String[] toks = q.toLowerCase().split("\\s+");
        int s = 0;
        for (String t : toks) if (lc.contains(t)) s++;
        return s;
    }
}
