package com.example.queryplayground.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PlanNode(
        String nodeType,
        String relation,
        String indexName,
        String joinType,
        Double startupCost,
        Double totalCost,
        Long planRows,
        Long actualRows,
        Double actualTotalTimeMs,
        Long actualLoops,
        String filter,
        List<PlanNode> children
) {
    public PlanNode {
        children = children == null ? List.of() : List.copyOf(children);
    }
}