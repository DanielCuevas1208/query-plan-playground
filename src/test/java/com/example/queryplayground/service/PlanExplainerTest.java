package com.example.queryplayground.service;

import com.example.queryplayground.domain.PlanFixture;
import com.example.queryplayground.domain.PlanNode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanExplainerTest {

    private final PlanExplainer explainer = new PlanExplainer();

    @Test
    void explainsNodesInTreeOrderWithScanAndJoinRules() {
        PlanNode root = node("Nested Loop", null, 0.42, 12.77, 5L, 5L,
                List.of(
                        node("Index Scan", "customers", 0.28, 8.29, 1L, 1L, List.of()),
                        node("Seq Scan", "orders", 0.00, 52.10, 2_400L, 2_400L, List.of())
                ));
        PlanFixture fixture = new PlanFixture("tree", "Tree", "A tree", "SELECT 1", root);

        var explanations = explainer.explain(fixture);

        assertEquals(List.of("0", "0.0", "0.1"), explanations.stream().map(item -> item.path()).toList());
        assertEquals("JOIN", explanations.getFirst().category());
        assertTrue(explanations.getFirst().detail().contains("repeated inner lookups"));
        assertEquals("Index access", explanations.get(1).title());
        assertEquals("Sequential scan", explanations.get(2).title());
    }

    @Test
    void explainsSequentialScanAsAContextualChoice() {
        PlanFixture fixture = new PlanFixture(
                "scan",
                "Scan",
                "A scan",
                "SELECT 1",
                node("Seq Scan", "orders", 0.00, 52.10, 2_400L, 2_400L, List.of())
        );

        var explanation = explainer.explain(fixture).getFirst();

        assertEquals("SCAN", explanation.category());
        assertEquals("Sequential scan", explanation.title());
        assertTrue(explanation.detail().contains("small tables"));
        assertTrue(explanation.evidence().contains("estimated rows 2,400"));
    }

    private static PlanNode node(
            String type,
            String relation,
            double startupCost,
            double totalCost,
            long planRows,
            long actualRows,
            List<PlanNode> children
    ) {
        return new PlanNode(
                type,
                relation,
                type.contains("Index") ? "sample_index" : null,
                type.contains("Join") || type.equals("Nested Loop") ? "Inner" : null,
                startupCost,
                totalCost,
                planRows,
                actualRows,
                0.2,
                1L,
                null,
                children
        );
    }
}