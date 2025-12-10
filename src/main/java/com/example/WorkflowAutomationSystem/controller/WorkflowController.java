package com.example.WorkflowAutomationSystem.controller;

import com.example.WorkflowAutomationSystem.entity.Workflow;
import com.example.WorkflowAutomationSystem.entity.WorkflowNode;
import com.example.WorkflowAutomationSystem.entity.WorkflowNodeType;
import com.example.WorkflowAutomationSystem.repository.WorkflowNodeRepository;
import com.example.WorkflowAutomationSystem.repository.WorkflowRepository;
import com.example.WorkflowAutomationSystem.service.ExecutionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/workflows")
@RequiredArgsConstructor
public class WorkflowController {
    private final WorkflowRepository workflowRepository;
    private final WorkflowNodeRepository nodeRepository;
    private final ExecutionService executionService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("workflows", workflowRepository.findAll());
        return "workflow/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("workflow", new Workflow());
        return "workflow/editor";
    }

    @PostMapping
    public String create(@ModelAttribute Workflow workflow) {
        workflowRepository.save(workflow);
        return "redirect:/workflows/" + workflow.getId() + "/edit";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        Workflow wf = workflowRepository.findById(id).orElseThrow();
        model.addAttribute("workflow", wf);
        model.addAttribute("nodes", nodeRepository.findByWorkflow_IdOrderByPositionAsc(id));
        model.addAttribute("nodeTypes", WorkflowNodeType.values());
        return "workflow/editor";
    }

    @PostMapping("/{id}/nodes")
    public String addNode(@PathVariable Long id,
                          @RequestParam WorkflowNodeType type,
                          @RequestParam(defaultValue = "0") Integer position,
                          @RequestParam(required = false) String label) {
        Workflow wf = workflowRepository.findById(id).orElseThrow();
        WorkflowNode node = new WorkflowNode();
        node.setWorkflow(wf);
        node.setType(type);
        node.setPosition(position);
        node.setLabel(label == null ? type.name() : label);
        node.setConfig(new HashMap<>());
        nodeRepository.save(node);
        return "redirect:/workflows/" + id + "/edit";
    }

    @PostMapping("/{id}/nodes/{nodeId}/delete")
    public String deleteNode(@PathVariable Long id, @PathVariable Long nodeId) {
        nodeRepository.deleteById(nodeId);
        return "redirect:/workflows/" + id + "/edit";
    }

    @PostMapping("/{id}/nodes/{nodeId}/config")
    public String updateConfig(@PathVariable Long id, @PathVariable Long nodeId,
                               @RequestParam Map<String, String> params) {
        WorkflowNode node = nodeRepository.findById(nodeId).orElseThrow();
        Map<String, String> cfg = new HashMap<>(node.getConfig());
        params.forEach((k, v) -> {
            if (k.startsWith("cfg.")) {
                cfg.put(k.substring(4), v);
            }
        });
        node.setConfig(cfg);
        nodeRepository.save(node);
        return "redirect:/workflows/" + id + "/edit";
    }

    @GetMapping("/{id}/execute")
    public String executeView(@PathVariable Long id, Model model) {
        Workflow wf = workflowRepository.findById(id).orElseThrow();
        model.addAttribute("workflow", wf);
        return "workflow/execute";
    }

    @PostMapping("/{id}/execute")
    public String execute(@PathVariable Long id, @RequestParam(required = false) String input, Model model) {
        var res = executionService.execute(id, input);
        model.addAttribute("result", res);
        model.addAttribute("workflowId", id);
        return "workflow/output";
    }
}
