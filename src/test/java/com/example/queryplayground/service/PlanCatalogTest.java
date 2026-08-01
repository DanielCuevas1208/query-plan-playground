package com.example.queryplayground.service;

import com.example.queryplayground.domain.PlanFixture;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanCatalogTest {

    @Test
    void loadsBundledPostgresqlFixtures() {
        PlanCatalog catalog = new PlanCatalog(
                new ObjectMapper(),
                new ClassPathResource("plans/postgresql-plans.json")
        );

        List<PlanFixture> plans = catalog.findAll();

        assertEquals(2, plans.size());
        assertEquals("customer-orders", plans.getFirst().id());
        assertTrue(catalog.findById("daily-sales-summary").isPresent());
        assertTrue(catalog.findById("missing").isEmpty());
    }
}