const state = {
    plans: [],
    current: null,
    explanations: new Map()
};

const byId = (id) => document.getElementById(id);

async function fetchJson(url) {
    const response = await fetch(url);
    if (!response.ok) {
        throw new Error(`Request failed with status ${response.status}`);
    }
    return response.json();
}

function formatNumber(value) {
    return value === null || value === undefined ? "—" : new Intl.NumberFormat().format(value);
}

function formatDecimal(value) {
    return value === null || value === undefined ? "—" : Number(value).toFixed(2);
}

function renderPlanList() {
    const list = byId("plan-list");
    list.replaceChildren();
    byId("plan-count").textContent = `${state.plans.length} plan${state.plans.length === 1 ? "" : "s"}`;

    state.plans.forEach((plan) => {
        const button = document.createElement("button");
        button.className = "plan-option";
        button.type = "button";
        button.dataset.planId = plan.id;
        button.innerHTML = `<strong></strong><span></span>`;
        button.querySelector("strong").textContent = plan.name;
        button.querySelector("span").textContent = plan.summary;
        button.addEventListener("click", () => loadPlan(plan.id));
        list.append(button);
    });
}

function renderMetrics(root) {
    byId("metric-cost").textContent = formatDecimal(root.totalCost);
    byId("metric-estimated").textContent = formatNumber(root.planRows);
    byId("metric-actual").textContent = formatNumber(root.actualRows);
    byId("metric-time").textContent = root.actualTotalTimeMs === null || root.actualTotalTimeMs === undefined
        ? "—"
        : `${Number(root.actualTotalTimeMs).toFixed(3)} ms`;
}

function nodeMeta(node) {
    const relation = node.relation ? ` · ${node.relation}` : "";
    return `cost ${formatDecimal(node.totalCost)} · ${formatNumber(node.planRows)} rows${relation}`;
}

function createTreeNode(node, path) {
    const li = document.createElement("li");
    li.className = "tree-branch";

    const button = document.createElement("button");
    button.className = "tree-node";
    button.type = "button";
    button.dataset.path = path;
    button.innerHTML = `<span class="node-kind"></span><span class="node-copy"><span class="node-title"></span><span class="node-meta"></span></span>`;
    button.querySelector(".node-kind").textContent = node.nodeType.replaceAll(" ", "\n");
    button.querySelector(".node-title").textContent = node.nodeType;
    button.querySelector(".node-meta").textContent = nodeMeta(node);
    button.addEventListener("click", () => selectNode(path));
    li.append(button);

    if (node.children && node.children.length > 0) {
        const children = document.createElement("ul");
        node.children.forEach((child, index) => children.append(createTreeNode(child, `${path}.${index}`)));
        li.append(children);
    }
    return li;
}

function renderTree(root) {
    const tree = document.createElement("ul");
    tree.className = "tree";
    tree.append(createTreeNode(root, "0"));
    byId("tree").replaceChildren(tree);
}

function renderExplanation(explanation) {
    const container = byId("explanation");
    container.replaceChildren();
    const category = document.createElement("div");
    category.className = "explanation-category";
    category.textContent = explanation.category;
    const title = document.createElement("h3");
    title.textContent = explanation.title;
    const detail = document.createElement("p");
    detail.textContent = explanation.detail;
    const evidence = document.createElement("div");
    evidence.className = "evidence";
    evidence.textContent = explanation.evidence;
    container.append(category, title, detail, evidence);
}

function selectNode(path) {
    document.querySelectorAll(".tree-node").forEach((node) => {
        node.classList.toggle("active", node.dataset.path === path);
    });
    const explanation = state.explanations.get(path);
    if (explanation) {
        renderExplanation(explanation);
    }
}

function renderPlan(view) {
    state.current = view.plan;
    state.explanations = new Map(view.explanations.map((item) => [item.path, item]));
    byId("plan-name").textContent = view.plan.name;
    byId("plan-summary").textContent = view.plan.summary;
    byId("plan-sql").textContent = view.plan.sql;
    renderMetrics(view.plan.root);
    renderTree(view.plan.root);
    selectNode("0");
    document.querySelectorAll(".plan-option").forEach((button) => {
        button.classList.toggle("active", button.dataset.planId === view.plan.id);
    });
}

async function loadPlan(id) {
    try {
        const view = await fetchJson(`/api/plans/${encodeURIComponent(id)}`);
        renderPlan(view);
        byId("error").hidden = true;
    } catch (error) {
        showError(error.message);
    }
}

function showError(message) {
    byId("loading").hidden = true;
    byId("plan-view").hidden = true;
    byId("error").hidden = false;
    byId("error").textContent = `Could not load the plan library. ${message}`;
}

async function start() {
    try {
        state.plans = await fetchJson("/api/plans");
        renderPlanList();
        byId("loading").hidden = true;
        byId("plan-view").hidden = false;
        if (state.plans.length > 0) {
            await loadPlan(state.plans[0].id);
        }
    } catch (error) {
        showError(error.message);
    }
}

start();