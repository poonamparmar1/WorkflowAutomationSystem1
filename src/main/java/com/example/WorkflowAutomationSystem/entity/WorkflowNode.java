package com.example.WorkflowAutomationSystem.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashMap;
import java.util.Map;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowNode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id")
    private Workflow workflow;

    private Integer position; // sequential order

    @Enumerated(EnumType.STRING)
    private WorkflowNodeType type;

    @Column(length = 4096)
    private String label;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "workflow_node_config", joinColumns = @JoinColumn(name = "node_id"))
    @MapKeyColumn(name = "config_key")
    @Column(name = "config_value", length = 8192)
    private Map<String, String> config = new HashMap<>();
}
