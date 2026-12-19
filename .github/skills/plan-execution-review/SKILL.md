---
name: plan-execution-review
description: "Review one completed Schafkopf implementation slice against its approved work package, source changes, tests, and recorded evidence"
disable-model-invocation: true
argument-hint: "Name the completed work package or point to the changed files"
---

# Review One Implemented Slice

## Procedure

1. Read `AGENTS.md`, `doc/plan/plan.md`, and the named work package's acceptance criteria.
2. Inspect `git status --short` and the relevant diff. Separate the slice under review from pre-existing user changes; if attribution is unclear, report the limitation and do not infer ownership.
3. Read the changed code and nearby tests to verify behavior at the owning abstraction, including the final user-visible or bot-selected action where applicable.
4. Check that deterministic legality/scoring, contract-specific Ober/Unter ranking, seat and phase behavior, persistence, and configured tariff remain consistent with the accepted requirements.
5. Review the recorded validation evidence against the plan. When useful, run a narrow, non-destructive test; do not launch/install to a connected device or alter saved game state without explicit authorization.
6. For strategy changes, check scenario coverage, role/contract splits, holdout independence, sample sizes, and uncertainty. Aggregate scores do not establish that every role is sound.
7. Report findings first, ordered by severity, with file and line references and concrete fixes. If there are no findings, state that explicitly and list material evidence gaps.

## Constraints

- Review only. Do not edit code, tests, genomes, or `doc/plan/plan.md`; do not commit, stage, reset, or restore files.
- Do not convert an unrun device check, SonarQube check, or incomplete coverage gate into a pass.
- Do not request Jira, PR, branch, worktree, or team-review activity.
- Stop after reviewing this slice; do not expand into adjacent work packages.

## Output

Use the sections `Findings`, `Evidence`, `Open Questions`, and `Your next steps`. Put concrete defects before summary. Include the checks actually run and any required checks that remain unverified.