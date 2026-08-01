package com.example.queryplayground.service;

import com.example.queryplayground.domain.PlanFixture;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public final class PlanCatalog {
    private final Map<String, PlanFixture> plans;

    public PlanCatalog(
            ObjectMapper objectMapper,
            @Value("classpath:plans/postgresql-plans.json") Resource planResource
    ) {
        this.plans = load(objectMapper, planResource);
    }

    public List<PlanFixture> findAll() {
        return List.copyOf(plans.values());
    }

    public Optional<PlanFixture> findById(String id) {
        return Optional.ofNullable(plans.get(id));
    }

    private static Map<String, PlanFixture> load(ObjectMapper objectMapper, Resource resource) {
        try (InputStream input = resource.getInputStream()) {
            PlanFixture[] fixtures = objectMapper.readValue(input, PlanFixture[].class);
            Map<String, PlanFixture> loaded = new LinkedHashMap<>();
            for (PlanFixture fixture : fixtures) {
                if (fixture.id() == null || fixture.id().isBlank() || fixture.root() == null) {
                    throw new IllegalStateException("Every plan fixture needs an id and root node");
                }
                if (loaded.put(fixture.id(), fixture) != null) {
                    throw new IllegalStateException("Duplicate plan fixture id: " + fixture.id());
                }
            }
            return Collections.unmodifiableMap(loaded);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load bundled PostgreSQL plan fixtures", exception);
        }
    }
}