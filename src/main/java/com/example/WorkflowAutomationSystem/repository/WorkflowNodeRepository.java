package com.example.WorkflowAutomationSystem.repository;

import com.example.WorkflowAutomationSystem.entity.WorkflowNode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkflowNodeRepository extends JpaRepository<WorkflowNode, Long> {
    List<WorkflowNode> findByWorkflow_IdOrderByPositionAsc(Long workflowId);
}
