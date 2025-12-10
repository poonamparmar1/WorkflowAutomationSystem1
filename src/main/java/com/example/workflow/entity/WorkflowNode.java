package com.example.workflow.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "workflow_nodes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowNode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private Workflow workflow;
    
    @Column(name = "node_type", nullable = false)
    private String nodeType; // INPUT, STORE, RAG, MEMORY, OUTPUT
    
    @Column(nullable = false)
    private Integer position;
    
    @Column(length = 2000)
    private String configuration; // JSON string for node-specific config
    
    @Column(name = "node_label")
    private String nodeLabel;
}
