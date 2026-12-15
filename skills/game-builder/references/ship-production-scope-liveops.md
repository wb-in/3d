# Ship: Production Planning, Scope Control, Updates & Live Ops

Prototype → vertical slice → production with exit gates, scope fences and sustainable post-launch support.

> **How to read this file.** The sections below are complementary expert lenses on the same domain, merged from several independent skill sets. When two sections give different numbers, prefer (1) the project's declared budgets and platform rules, then (2) the stricter guidance. Where a section lists quality gates or checks, use them as acceptance criteria, not decoration.

---

## Prototype, Vertical Slice & Production
*Production · Use when: Planning any build from a game jam to a multi-release commercial production.*

**Core instruction:** Work in playable milestones: prove the riskiest mechanic, complete an end-to-end thin slice, then deepen content and polish. Keep scope-cut options ready and require real build and play verification at every exit gate.

**Procedure**
1. Rank technical, design, content, and market risks; prototype the largest uncertainty first.
2. Define a thin end-to-end playable before a polished vertical slice; avoid content production before loop proof.
3. Give each milestone playable exit gates, time for stabilization, and explicit cuts if capacity is exceeded.
4. Maintain a decision log and keep one source of truth for priorities, owners, dependencies, and build status.

**Deliverables**
- Risk-ranked roadmap
- Milestone exit gates
- Scope-cut ladder and decision log

**Quality gates**
- [ ] Every milestone is playable
- [ ] Polish follows proof
- [ ] Cuts protect the core fantasy

---

## Updates, Live Ops & Community
*Production · Use when: Games with post-launch updates, seasonal content, online services, communities, or ongoing balance.*

**Core instruction:** Treat live configuration as untrusted versioned data with validation and cached defaults. Use staged rollout and rollback, handle offline and old clients, communicate event rules clearly, and never fabricate player counts, online status, or server success.

**Procedure**
1. Version remote configuration and content separately, with validation, staged rollout, expiry, and safe cached defaults.
2. Schedule events using server time where available and communicate start, end, eligibility, and rewards clearly.
3. Provide moderation, support, known-issue, and incident-response paths with minimal personal data.
4. Test offline behavior, old clients, missed events, rollback, save compatibility, and event overlap.

**Deliverables**
- Versioned live-config schema
- Event and rollout runbook
- Moderation and incident checklist

**Quality gates**
- [ ] Core game works with stale or absent config
- [ ] No fake online/event status
- [ ] Changes are reversible

---

## Production Planning & Scope Control
*Production · Prove the risky fun first and protect the finish line.*

Sequences prototypes, vertical slice, content production and polish around measurable exit criteria.

**Procedure**
1. Prototype the highest-risk assumption first: fun, input, technology or content throughput.
2. Estimate content by measured production rate and revision cost, not optimistic item counts.
3. Define milestone exit criteria as playable evidence and quality bars, not percentage-complete opinions.
4. Maintain a pre-agreed cut order that protects the core loop and delays optional breadth.

**Outputs**
- Risk-ranked backlog
- Milestone exit criteria
- Content budget
- Cut list

**Checks**
- [ ] Every task maps to a pillar, risk or shipping requirement.
- [ ] The vertical slice includes final-quality representative art, audio and UX.
- [ ] At least 20% of the schedule remains for integration, fixes and certification.

**Useful tools / techniques:** Risk matrix, Kanban, Velocity tracking
