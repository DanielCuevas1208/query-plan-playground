# Query Plan Playground development plan

Teach readers to spot where a planner estimate first went wrong using saved PostgreSQL plans.

**Design reference** · [PEV2](https://github.com/dalibo/pev2)

These are proposed milestones. Each stage includes a check that demonstrates the result.

## Next · Estimate trail

Highlight estimated versus actual rows, loops and the first large mismatch on a selected path.

**Acceptance check** · Test zero rows, missing actuals and multiple loops. Show the arithmetic behind each ratio.

## Then · Paired plan view

Compare two saved plans across a join change with synchronized selection and unmatched nodes.

**Acceptance check** · Replay a sequential-to-index scan example. Explain structural changes separately from measured runtime changes.

[Back to the README](README.md)
