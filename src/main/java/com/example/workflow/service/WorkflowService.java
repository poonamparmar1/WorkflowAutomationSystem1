package com.example.workflow.service;

import com.example.workflow.entity.Workflow;
import com.example.workflow.entity.WorkflowNode;
import com.example.workflow.repository.WorkflowRepository;
import com.example.workflow.repository.WorkflowNodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WorkflowService {
    private final WorkflowRepository workflowRepository;
    private final WorkflowNodeRepository workflowNodeRepository;
    
    public List<Workflow> getAllWorkflows() {
        return workflowRepository.findAll();
    }
    
    public Optional<Workflow> getWorkflowById(Long id) {
        return workflowRepository.findById(id);
    }
    
    @Transactional
    public Workflow createWorkflow(Workflow workflow) {
        return workflowRepository.save(workflow);
    }
    
    @Transactional
    public Workflow updateWorkflow(Long id, Workflow workflowDetails) {
        Workflow workflow = workflowRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Workflow not found"));
        workflow.setName(workflowDetails.getName());
        workflow.setDescription(workflowDetails.getDescription());
        workflow.setWorkflowType(workflowDetails.getWorkflowType());
        return workflowRepository.save(workflow);
    }
    
    @Transactional
    public void deleteWorkflow(Long id) {
        workflowRepository.deleteById(id);
    }
    
    public List<WorkflowNode> getWorkflowNodes(Long workflowId) {
        return workflowNodeRepository.findByWorkflowIdOrderByPositionAsc(workflowId);
    }
    
    @Transactional
    public WorkflowNode addNode(Long workflowId, WorkflowNode node) {
        Workflow workflow = workflowRepository.findById(workflowId)
            .orElseThrow(() -> new RuntimeException("Workflow not found"));
        node.setWorkflow(workflow);
        return workflowNodeRepository.save(node);
    }
    
    @Transactional
    public void deleteNode(Long nodeId) {
        workflowNodeRepository.deleteById(nodeId);
    }
}
