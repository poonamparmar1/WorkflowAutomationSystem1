package com.example.WorkflowAutomationSystem.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeChunk {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 8192)
    private String content;

    private String source;

    @Column(length = 512)
    private String keywords; // comma separated simple keyword index for demo
}
