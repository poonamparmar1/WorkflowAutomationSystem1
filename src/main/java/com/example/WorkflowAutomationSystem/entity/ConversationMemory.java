package com.example.WorkflowAutomationSystem.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationMemory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long workflowId;

    @Column(length = 8192)
    private String history; // JSON or plain text transcript for demo

    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    public void onSave() {
        updatedAt = Instant.now();
    }
}
