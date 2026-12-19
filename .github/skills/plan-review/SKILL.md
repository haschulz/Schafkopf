---
name: plan-review
description: "Use when asked to review doc/plan/plan.md before implementation, especially for ambiguous rules, missing acceptance criteria, sequencing, risks, and validation gaps. Review only; ask before assumptions are turned into implementation."
disable-model-invocation: true
argument-hint: "Optionally name a work package or review the next proposed step"
---

# Review the Schafkopf Plan

## Procedure

1. Read `AGENTS.md` and `doc/plan/plan.md`.
2. Read `git status --short`. Do not modify or overwrite existing work; if it overlaps the proposed slice and ownership or intent is unclear, stop and ask.
3. Check the requested work package against the user's recorded requirements and current implementation only where needed. Keep rule legality/scoring separate from strategy preferences.
4. Identify concrete blockers: ambiguous rules or ranking, an unapproved game variant or tariff, missing asset/rights decision, unclear expected behavior, unsafe session/persistence changes, or missing tests/evidence.
5. For bot or policy work, require tests of final selected actions and role-specific scenarios; aggregate fitness alone is not evidence of correctness or release readiness.
6. If an interpretation is ambiguous, ask focused clarifying questions and stop. Do not silently choose a meaning.
7. Otherwise report whether the named slice is ready, its exact scope, relevant checks, and residual risks. Distinguish tests that can run locally from required connected-device checks.

## Constraints

- Review only. Do not edit code or the plan, run mutating commands, or create commits.
- Do not require Jira, team review, PRs, worktrees, or usage tracking.
- Treat aggregate policy metrics as insufficient without scenario and role-level validation.
- Do not infer game rules from old comments when they conflict with the reviewed plan or recorded user decisions.