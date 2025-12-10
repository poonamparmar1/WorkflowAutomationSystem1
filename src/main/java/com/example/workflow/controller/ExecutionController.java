package com.example.workflow.controller;

import com.example.workflow.dto.WorkflowExecutionRequest;
import com.example.workflow.entity.WorkflowExecution;
import com.example.workflow.service.WorkflowExecutionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/executions")
@RequiredArgsConstructor
public class ExecutionController {
    private final WorkflowExecutionService executionService;
    
    @GetMapping("/{workflowId}/run")
    public String showExecutionPage(@PathVariable Long workflowId, Model model) {
        model.addAttribute("workflowId", workflowId);
        return "execution-page";
    }
    
    @PostMapping("/run")
    @ResponseBody
    public WorkflowExecution executeWorkflow(@RequestBody WorkflowExecutionRequest request) {
        return executionService.executeWorkflow(
            request.getWorkflowId(), 
            request.getInputData(), 
            request.getSessionId()
        );
    }
    
    @GetMapping("/{executionId}")
    public String viewExecution(@PathVariable Long executionId, Model model) {
        WorkflowExecution execution = executionService.getExecution(executionId);
        model.addAttribute("execution", execution);
        return "execution-result";
    }
    
    @GetMapping("/workflow/{workflowId}/history")
    public String executionHistory(@PathVariable Long workflowId, Model model) {
        model.addAttribute("executions", executionService.getExecutionHistory(workflowId));
        model.addAttribute("workflowId", workflowId);
        return "execution-history";
    }
}
