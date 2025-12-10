package com.example.workflow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NodeConfigDTO {
    private Long nodeId;
    private String nodeType;
    private Integer position;
    private String nodeLabel;
    private String configuration;
}
