package com.example.queryplayground.service;

import com.example.queryplayground.domain.PlanExplanation;
import com.example.queryplayground.domain.PlanFixture;
import com.example.queryplayground.domain.PlanNode;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public final class PlanExplainer {

    public List<PlanExplanation> explain(PlanFixture fixture) {
        List<PlanExplanation> explanations = new ArrayList<>();
        visit(fixture.root(), "0", explanations);
        return List.copyOf(explanations);
    }

    private void visit(PlanNode node, String path, List<PlanExplanation> explanations) {
        explanations.add(explainNode(node, path));
        for (int index = 0; index < node.children().size(); index++) {
            visit(node.children().get(index), path + "." + index, explanations);
        }
    }

    private PlanExplanation explainNode(PlanNode node, String path) {
        String nodeType = node.nodeType() == null ? "Plan node" : node.nodeType();
        String relation = node.relation() == null ? "the relation" : node.relation();
        String category = "PLAN";
        String title = nodeType;
        String detail;

        switch (nodeType) {
            case "Seq Scan" -> {
                category = "SCAN";
                title = "Sequential scan";
                detail = "PostgreSQL checks rows in " + relation
                        + " one by one. This can suit small tables or queries that match many rows.";
            }
            case "Index Scan", "Index Only Scan" -> {
                category = "SCAN";
                title = "Index access";
                String index = node.indexName() == null ? "an index" : node.indexName();
                detail = "PostgreSQL uses " + index
                        + " to find matching rows before returning data. This can avoid unrelated table reads.";
            }
            case "Bitmap Heap Scan" -> {
                category = "SCAN";
                title = "Bitmap heap scan";
                detail = "PostgreSQL collects matching row locations, then reads table pages in batches."
                        + " This balances index filtering with efficient page access.";
            }
            case "Nested Loop" -> {
                category = "JOIN";
                title = "Nested loop join";
                detail = "PostgreSQL reads the outer input and probes the inner input for each outer row."
                        + " An index can make repeated inner lookups efficient.";
            }
            case "Hash Join" -> {
                category = "JOIN";
                title = "Hash join";
                detail = "PostgreSQL builds a hash table from one input and probes it with the other."
                        + " This suits equality joins when the hash table fits the available memory.";
            }
            case "Merge Join" -> {
                category = "JOIN";
                title = "Merge join";
                detail = "PostgreSQL walks two ordered inputs together. The plan must provide or create compatible ordering.";
            }
            case "Sort" -> {
                category = "SORT";
                title = "Sort step";
                detail = "PostgreSQL orders rows for a consumer that needs sorted input."
                        + " The cost includes work for the estimated row count.";
            }
            case "Hash" -> {
                category = "JOIN SUPPORT";
                title = "Hash build";
                detail = "PostgreSQL prepares a hash table for a hash join input."
                        + " Its size follows the rows produced by the child node.";
            }
            case "Aggregate" -> {
                category = "AGGREGATE";
                title = "Aggregate step";
                detail = "PostgreSQL combines input rows into grouped or summary results."
                        + " The parent query determines the required grouping work.";
            }
            default -> detail = "This node contributes to the result with an estimated cost of "
                    + format(node.totalCost()) + " and " + formatRows(node.planRows()) + " estimated rows.";
        }

        return new PlanExplanation(path, nodeType, category, title, detail, evidence(node));
    }

    private String evidence(PlanNode node) {
        return String.format(
                Locale.ROOT,
                "Cost %s..%s | estimated rows %s | actual rows %s | actual time %s ms",
                format(node.startupCost()),
                format(node.totalCost()),
                formatRows(node.planRows()),
                formatRows(node.actualRows()),
                format(node.actualTotalTimeMs())
        );
    }

    private String format(Double value) {
        return value == null ? "n/a" : String.format(Locale.ROOT, "%.2f", value);
    }

    private String formatRows(Long value) {
        return value == null ? "n/a" : String.format(Locale.ROOT, "%,d", value);
    }
}