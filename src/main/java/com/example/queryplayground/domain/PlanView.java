package com.example.queryplayground.domain;

import java.util.List;

public record PlanView(PlanFixture plan, List<PlanExplanation> explanations) {
    public PlanView {
        explanations = List.copyOf(explanations);
    }
}