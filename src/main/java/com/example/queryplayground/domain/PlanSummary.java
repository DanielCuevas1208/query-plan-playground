package com.example.queryplayground.domain;

public record PlanSummary(String id, String name, String summary) {
    public static PlanSummary from(PlanFixture fixture) {
        return new PlanSummary(fixture.id(), fixture.name(), fixture.summary());
    }
}