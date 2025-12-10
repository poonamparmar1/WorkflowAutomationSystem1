package com.example.workflow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowExecutionRequest {
    private Long workflowId;
    private String inputData;
    private String sessionId;
}
