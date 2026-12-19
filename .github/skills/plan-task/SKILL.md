---
name: plan-task
description: "Scope a Schafkopf product or strategy request to the reviewed backlog, clarify its contract, and prepare one bounded implementation step"
disable-model-invocation: true
argument-hint: "Describe the requested change or name a work package in doc/plan/plan.md"
---

# Scope One Schafkopf Task

## Procedure

1. Read `AGENTS.md` and `doc/plan/plan.md`. For strategy or training work, also read the relevant sections of `POLICY_EVOLUTION.md` and `POLICY_VALIDATION.md`.
2. Inspect `git status --short` before proposing edits. Preserve all modified and untracked files. If existing changes overlap the request and their intent is unclear, identify the conflict and ask before proceeding.
3. Map the request to one existing work package or one clearly bounded change. Do not create a second source of truth or a separate plan file; `doc/plan/plan.md` is the reviewed backlog.
4. State the requested behavior, in-scope areas, exclusions, acceptance evidence, and narrowest relevant checks. Keep implementation work separate from investigation unless the user explicitly asks for investigation.
5. Resolve ambiguity before implementation. Ask focused questions for game rules, legal actions, ranking, tariff, seat/phase behavior, persistence, visual-asset rights, strategy expectations, and acceptance criteria. Do not fill gaps with assumptions.
6. If the request is not represented in the backlog, propose the smallest necessary addition or amendment to `doc/plan/plan.md`. Edit that plan only when the user requests planning or approves the proposed scope; do not edit runtime code in this skill.
7. For AI strategy work, make clear whether the goal concerns bidding, card play, a particular contract/role, or a candidate evaluation. Require scenario expectations, role-level evidence, independent holdout criteria, and uncertainty before recommending activation.

## Constraints

- Planning only: do not edit Java/Kotlin code, tests, build files, policy genomes, or application data.
- Do not create branches, worktrees, commits, tickets, PRs, or usage logs.
- Do not introduce game variants, online services, dependencies, permissions, or data collection.
- Do not claim a lost game proves a policy decision was wrong; separate expected value from realized outcome.
- If a plan amendment is approved, record only confirmed decisions and evidence in `doc/plan/plan.md`.

## Output

Report the target work package, bounded scope, constraints, acceptance checks, and any questions/blockers. When ready, name `/plan-review` for a plan review or `/plan-execute` for a sufficiently specified implementation slice.