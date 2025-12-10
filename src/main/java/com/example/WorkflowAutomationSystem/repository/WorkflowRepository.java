package com.example.WorkflowAutomationSystem.repository;

import com.example.WorkflowAutomationSystem.entity.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkflowRepository extends JpaRepository<Workflow, Long> {
}
