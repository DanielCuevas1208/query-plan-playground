package com.example.queryplayground.service;

import com.example.queryplayground.domain.PlanFixture;
import com.example.queryplayground.domain.PlanNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PostgresqlPlanImporterTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final PostgresqlPlanImporter importer = new PostgresqlPlanImporter();

    @Test
    void importsStandardPostgresqlPlanFieldsAndChildren() throws Exception {
        PlanFixture fixture = importer.importDocument(objectMapper.readTree("""
                [
                  {
                    "Plan": {
                      "Node Type": "Nested Loop",
                      "Join Type": "Inner",
                      "Startup Cost": 0.42,
                      "Total Cost": 12.77,
                      "Plan Rows": 5,
                      "Actual Rows": 5,
                      "Actual Total Time": 0.214,
                      "Actual Loops": 1,
                      "Plans": [
                        {
                          "Node Type": "Index Scan",
                          "Relation Name": "customers",
                          "Index Name": "customers_pkey",
                          "Startup Cost": 0.28,
                          "Total Cost": 8.29,
                          "Plan Rows": 1,
                          "Actual Rows": 1,
                          "Actual Total Time": 0.031,
                          "Actual Loops": 1,
                          "Index Cond": "(id = 42)"
                        }
                      ]
                    },
                    "Planning Time": 0.123,
                    "Execution Time": 0.456
                  }
                ]
                """));

        PlanNode root = fixture.root();
        PlanNode child = root.children().getFirst();

        assertEquals("imported-plan", fixture.id());
        assertEquals("Imported PostgreSQL plan", fixture.name());
        assertNull(fixture.sql());
        assertEquals("Nested Loop", root.nodeType());
        assertEquals("Inner", root.joinType());
        assertEquals(12.77, root.totalCost());
        assertEquals(5L, root.actualRows());
        assertEquals("customers", child.relation());
        assertEquals("customers_pkey", child.indexName());
        assertEquals(0.031, child.actualTotalTimeMs());
    }

    @Test
    void keepsAnalyzeFieldsAbsentWhenTheInputOnlyHasPlannerEstimates() throws Exception {
        PlanFixture fixture = importer.importDocument(objectMapper.readTree("""
                [{
                  "Plan": {
                    "Node Type": "Seq Scan",
                    "Relation Name": "orders",
                    "Startup Cost": 0.00,
                    "Total Cost": 52.10,
                    "Plan Rows": 2400
                  }
                }]
                """));

        assertNull(fixture.root().actualRows());
        assertNull(fixture.root().actualTotalTimeMs());
        assertEquals(2_400L, fixture.root().planRows());
        assertEquals("orders", fixture.root().relation());
    }

    @Test
    void rejectsDocumentsThatAreNotOneStandardStatementResult() throws Exception {
        assertThrows(IllegalArgumentException.class, () ->
                importer.importDocument(objectMapper.readTree("{}")));
        assertThrows(IllegalArgumentException.class, () ->
                importer.importDocument(objectMapper.readTree("[{\"Plan\":{\"Node Type\":\"Seq Scan\"}},{\"Plan\":{\"Node Type\":\"Sort\"}}]")));
        assertThrows(IllegalArgumentException.class, () ->
                importer.importDocument(objectMapper.readTree("[{\"Plan\":{\"Node Type\":\"Seq Scan\",\"Plans\":{}}}]")));
    }
}
