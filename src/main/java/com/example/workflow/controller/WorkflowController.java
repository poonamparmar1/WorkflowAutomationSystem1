package com.example.workflow.controller;

import com.example.workflow.entity.Workflow;
import com.example.workflow.entity.WorkflowNode;
import com.example.workflow.service.WorkflowService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/workflows")
@RequiredArgsConstructor
public class WorkflowController {
    private final WorkflowService workflowService;
    
    @GetMapping
    public String listWorkflows(Model model) {
        model.addAttribute("workflows", workflowService.getAllWorkflows());
        return "workflow-list";
    }
    
    @GetMapping("/new")
    public String newWorkflowForm(Model model) {
        model.addAttribute("workflow", new Workflow());
        return "workflow-form";
    }
    
    @PostMapping
    @ResponseBody
    public Workflow createWorkflowJson(@RequestBody Workflow workflow) {
        return workflowService.createWorkflow(workflow);
    }
    
    @PostMapping("/form")
    public String createWorkflowForm(@ModelAttribute Workflow workflow, RedirectAttributes redirectAttributes) {
        Workflow saved = workflowService.createWorkflow(workflow);
        redirectAttributes.addFlashAttribute("message", "Workflow created successfully!");
        return "redirect:/workflows/" + saved.getId() + "/editor";
    }
    
    @GetMapping("/{id}/editor")
    public String workflowEditor(@PathVariable Long id, Model model) {
        Workflow workflow = workflowService.getWorkflowById(id)
            .orElseThrow(() -> new RuntimeException("Workflow not found"));
        model.addAttribute("workflow", workflow);
        model.addAttribute("nodes", workflowService.getWorkflowNodes(id));
        return "workflow-editor";
    }
    
    @GetMapping("/{id}/edit")
    public String editWorkflowForm(@PathVariable Long id, Model model) {
        Workflow workflow = workflowService.getWorkflowById(id)
            .orElseThrow(() -> new RuntimeException("Workflow not found"));
        model.addAttribute("workflow", workflow);
        return "workflow-form";
    }
    
    @PostMapping("/{id}")
    public String updateWorkflow(@PathVariable Long id, @ModelAttribute Workflow workflow, 
                                RedirectAttributes redirectAttributes) {
        workflowService.updateWorkflow(id, workflow);
        redirectAttributes.addFlashAttribute("message", "Workflow updated successfully!");
        return "redirect:/workflows/" + id + "/editor";
    }
    
    @PostMapping("/{id}/delete")
    public String deleteWorkflow(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        workflowService.deleteWorkflow(id);
        redirectAttributes.addFlashAttribute("message", "Workflow deleted successfully!");
        return "redirect:/workflows";
    }
    
    @PostMapping("/{workflowId}/nodes")
    @ResponseBody
    public WorkflowNode addNode(@PathVariable Long workflowId, @RequestBody WorkflowNode node) {
        return workflowService.addNode(workflowId, node);
    }
    
    @DeleteMapping("/nodes/{nodeId}")
    @ResponseBody
    public void deleteNode(@PathVariable Long nodeId) {
        workflowService.deleteNode(nodeId);
    }
}
