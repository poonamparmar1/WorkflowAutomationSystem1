package com.example.workflow.service;

import com.example.workflow.entity.KnowledgeChunk;
import com.example.workflow.repository.KnowledgeChunkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class KnowledgeBaseService {
    private final KnowledgeChunkRepository knowledgeChunkRepository;
    private static final int CHUNK_SIZE = 500; // characters per chunk
    
    @Transactional
    public List<KnowledgeChunk> storeContent(String content, String sourceFile) {
        List<KnowledgeChunk> chunks = new ArrayList<>();
        List<String> textChunks = chunkText(content);
        
        for (int i = 0; i < textChunks.size(); i++) {
            KnowledgeChunk chunk = new KnowledgeChunk();
            chunk.setContent(textChunks.get(i));
            chunk.setSourceFile(sourceFile);
            chunk.setChunkIndex(i);
            chunks.add(knowledgeChunkRepository.save(chunk));
        }
        
        return chunks;
    }
    
    private List<String> chunkText(String text) {
        List<String> chunks = new ArrayList<>();
        int length = text.length();
        
        for (int i = 0; i < length; i += CHUNK_SIZE) {
            int end = Math.min(i + CHUNK_SIZE, length);
            chunks.add(text.substring(i, end));
        }
        
        return chunks;
    }
    
    public List<KnowledgeChunk> searchKnowledge(String query) {
        return knowledgeChunkRepository.searchByKeyword(query);
    }
    
    public List<KnowledgeChunk> getAllChunks() {
        return knowledgeChunkRepository.findAll();
    }
}
