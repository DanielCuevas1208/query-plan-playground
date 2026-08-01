package com.example.queryplayground.domain;

public record PlanFixture(
        String id,
        String name,
        String summary,
        String sql,
        PlanNode root
) {
}