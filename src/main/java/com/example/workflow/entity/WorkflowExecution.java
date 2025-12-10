package com.example.workflow.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "workflow_executions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowExecution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private Workflow workflow;
    
    @Column(nullable = false)
    private String status; // RUNNING, COMPLETED, FAILED
    
    @Column(name = "current_node")
    private String currentNode;
    
    @Column(name = "input_data", length = 5000)
    private String inputData;
    
    @Column(name = "output_data", length = 5000)
    private String outputData;
    
    @Column(name = "error_message", length = 2000)
    private String errorMessage;
    
    @Column(name = "session_id")
    private String sessionId;
    
    @Column(name = "started_at")
    private LocalDateTime startedAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @PrePersist
    protected void onCreate() {
        startedAt = LocalDateTime.now();
    }
}
