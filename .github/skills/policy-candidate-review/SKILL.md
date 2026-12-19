---
name: policy-candidate-review
description: "Evaluate a Schafkopf bot or genome candidate using scenario, role, and independent holdout evidence before any default-policy decision"
disable-model-invocation: true
argument-hint: "Name the candidate, baseline, contract/role scope, and available validation report"
---

# Review a Policy Candidate

## Procedure

1. Read `AGENTS.md`, `POLICY_EVOLUTION.md`, `POLICY_VALIDATION.md`, and the relevant plan section. Inspect the candidate and baseline configuration without modifying either.
2. Identify exactly what is being evaluated: bidding or card play, game type/contract, player role, seat rotation, tariff, opponent pool, and policy/genome versions.
3. Verify that training and validation deals are disjoint, and that direct comparisons use the same deals, seats, start players, and opponent setup. Treat the independent deal as the statistical unit when computing uncertainty; do not count seat rotations as independent deals.
4. Examine overall net return alongside role/contract results, sample counts, confidence intervals, downside/tail metrics, and weak or under-sampled roles. Separate descriptive splits from paired causal comparisons.
5. Check scenario tests for the final chosen action, legality, and the user's stated strategic expectations. Intermediate feature values or aggregate fitness alone are insufficient.
6. Distinguish evidence for a fixed-contract card policy from evidence for bidding quality or a generally stronger policy. State what the evaluation does not establish.
7. Recommend `promote`, `keep experimental`, or `reject` only when the evidence supports that scope. Promotion is a recommendation, never an automatic configuration change; activation requires explicit user approval.

## Constraints

- Review/validation only unless the user explicitly requests a simulation run; never train, overwrite, or activate a candidate by default.
- Do not edit genome files, policy defaults, strategy code, or validation reports in this skill.
- Preserve seeds, commands, candidate IDs, baseline IDs, and actual outputs when reporting results; never invent missing metrics.
- Do not infer that a single loss proves a bad decision or that a positive aggregate result proves every role is good.
- Keep hard game rules deterministic and separate from strategic preferences.

## Output

Report the candidate and baseline, validation method, overall and role-specific evidence, uncertainty and risks, recommendation, and any next validation needed. Clearly label unverified claims and under-sampled roles.