package com.example.queryplayground.web;

import com.example.queryplayground.domain.PlanFixture;
import com.example.queryplayground.domain.PlanSummary;
import com.example.queryplayground.domain.PlanView;
import com.example.queryplayground.service.PlanCatalog;
import com.example.queryplayground.service.PlanExplainer;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
public final class PlanController {
    private final PlanCatalog catalog;
    private final PlanExplainer explainer;

    public PlanController(PlanCatalog catalog, PlanExplainer explainer) {
        this.catalog = catalog;
        this.explainer = explainer;
    }

    @GetMapping
    public List<PlanSummary> list() {
        return catalog.findAll().stream().map(PlanSummary::from).toList();
    }

    @GetMapping("/{id}")
    public PlanView get(@PathVariable String id) {
        PlanFixture plan = catalog.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plan fixture not found"));
        return new PlanView(plan, explainer.explain(plan));
    }
}