package com.example.queryplayground.domain;

public record PlanExplanation(
        String path,
        String nodeType,
        String category,
        String title,
        String detail,
        String evidence
) {
}