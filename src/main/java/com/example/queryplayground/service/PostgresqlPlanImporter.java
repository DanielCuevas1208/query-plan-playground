package com.example.queryplayground.service;

import com.example.queryplayground.domain.PlanFixture;
import com.example.queryplayground.domain.PlanNode;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public final class PostgresqlPlanImporter {

    private static final String IMPORTED_ID = "imported-plan";

    public PlanFixture importDocument(JsonNode document) {
        JsonNode result = singleResult(document);
        JsonNode plan = requiredObject(result, "Plan", "result");

        return new PlanFixture(
                IMPORTED_ID,
                "Imported PostgreSQL plan",
                "Temporary plan imported from PostgreSQL EXPLAIN (FORMAT JSON).",
                null,
                readNode(plan, "Plan")
        );
    }

    private PlanNode readNode(JsonNode node, String context) {
        if (node == null || !node.isObject()) {
            throw invalid(context + " must be a JSON object");
        }
        String nodeType = requiredText(node, "Node Type", context);
        List<PlanNode> children = readChildren(node, context);

        return new PlanNode(
                nodeType,
                optionalText(node, "Relation Name"),
                optionalText(node, "Index Name"),
                optionalText(node, "Join Type"),
                optionalDouble(node, "Startup Cost", context),
                optionalDouble(node, "Total Cost", context),
                optionalLong(node, "Plan Rows", context),
                optionalLong(node, "Actual Rows", context),
                optionalDouble(node, "Actual Total Time", context),
                optionalLong(node, "Actual Loops", context),
                optionalText(node, "Filter"),
                children
        );
    }

    private List<PlanNode> readChildren(JsonNode node, String context) {
        JsonNode plans = node.get("Plans");
        if (plans == null || plans.isNull()) {
            return List.of();
        }
        if (!plans.isArray()) {
            throw invalid(context + " field 'Plans' must be an array");
        }

        List<PlanNode> children = new ArrayList<>();
        for (int index = 0; index < plans.size(); index++) {
            children.add(readNode(plans.get(index), context + ".Plans[" + index + "]"));
        }
        return List.copyOf(children);
    }

    private JsonNode singleResult(JsonNode document) {
        if (document == null || !document.isArray()) {
            throw invalid("the document must be a JSON array");
        }
        if (document.size() != 1) {
            throw invalid("the document must contain one statement result");
        }
        JsonNode result = document.get(0);
        if (result == null || !result.isObject()) {
            throw invalid("the statement result must be a JSON object");
        }
        return result;
    }

    private JsonNode requiredObject(JsonNode parent, String field, String context) {
        JsonNode value = parent.get(field);
        if (value == null || !value.isObject()) {
            throw invalid(context + " must contain an object field named '" + field + "'");
        }
        return value;
    }

    private String requiredText(JsonNode parent, String field, String context) {
        String value = optionalText(parent, field);
        if (value == null || value.isBlank()) {
            throw invalid(context + " must contain a non-blank text field named '" + field + "'");
        }
        return value;
    }

    private String optionalText(JsonNode parent, String field) {
        JsonNode value = parent.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        if (!value.isTextual()) {
            throw invalid("field '" + field + "' must be text");
        }
        return value.textValue();
    }

    private Double optionalDouble(JsonNode parent, String field, String context) {
        JsonNode value = parent.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        if (!value.isNumber()) {
            throw invalid(context + " field '" + field + "' must be a number");
        }
        return value.doubleValue();
    }

    private Long optionalLong(JsonNode parent, String field, String context) {
        JsonNode value = parent.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        if (!value.isIntegralNumber()) {
            throw invalid(context + " field '" + field + "' must be an integer");
        }
        return value.longValue();
    }

    private static IllegalArgumentException invalid(String message) {
        return new IllegalArgumentException("Invalid PostgreSQL EXPLAIN JSON: " + message);
    }
}
