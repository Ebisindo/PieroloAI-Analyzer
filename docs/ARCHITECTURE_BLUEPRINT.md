# PieroloAI Analyzer — Architecture Blueprint v1.0

> Status: architectural specification. This document describes current foundations and planned target modules separately. A directory or component listed as planned is not implemented merely because it appears here.

## 1. Architecture objectives

- Preserve the existing Next.js / React / TypeScript web foundation and Python / FastAPI analysis API.
- Establish clear domain ownership, dependency direction, data flow and security boundaries.
- Keep analysis deterministic where calculations and policy decisions are involved.
- Treat AI outputs as candidate observations with provenance and uncertainty, never as authoritative prices or executable commands.
- Deliver the product incrementally as a modular monolith. Extract services only when scale, isolation or operational reliability justifies it.
- Keep all trading integrations in analysis-only or demo states until their independent authorization and release gates are satisfied.

## 2. Capability status vocabulary

| Status | Meaning |
| --- | --- |
| Existing | Source code is present in the current foundation. |
| Partial | A scaffold or limited implementation exists; production capability is not implied. |
| Planned | Defined as a target capability; implementation and tests are still required. |
| Gated | Must remain disabled until explicit security, operational, legal/compliance and user-authorization gates pass. |

Current foundation includes the web scaffold, FastAPI analysis service, deterministic Premium / Equilibrium / Discount range arithmetic, deterministic risk/reward geometry, initial tests and CI configuration. Chart ingestion, AI vision, multi-timeframe recognition, durable SaaS persistence, broker connectivity, bots and order execution remain planned or gated.

## 3. System context and high-level architecture

```mermaid
flowchart TB
  U[Client / Analyst] --> WEB[Next.js Web Application]
  WEB --> API[API Boundary]
  API --> IAM[Identity / Tenant / Entitlement]
  IAM --> ORCH[Analysis Orchestrator]
  ORCH --> ING[Chart Ingestion]
  ORCH --> OBS[AI Observation Adapter]
  ORCH --> MTF[Multi-Timeframe Analysis]
  MTF --> STRUCT[Market Structure]
  MTF --> LIQ[Liquidity and POI]
  MTF --> RANGE[Deterministic Range Engine]
  STRUCT --> DEC[Decision and Evidence Engine]
  LIQ --> DEC
  RANGE --> DEC
  DEC --> RISK[Deterministic Risk Manager]
  RISK --> OUT[BUY / SELL / WAIT / NO TRADE]
  ORCH --> DATA[(PostgreSQL / Private Object Storage)]
  DEC --> AUDIT[Audit and Observability]
  RISK --> AUDIT
  OUT --> WEB
  RISK -. separately gated .-> GATE[Execution Authorization]
  GATE -. disabled until approved .-> BROKER[Broker Adapter / Order Gateway]
```

The dotted execution path is a future, separately gated capability. The analysis system must operate correctly without a broker adapter or order gateway.

## 4. Target mechanism directory

The following is the intended logical ownership map. It is not a claim that every directory currently exists.

```text
PieroloAI-Analyzer/
├── apps/                              # Partial: web application scaffold exists
│   └── web/
│       ├── app/                       # Routes, layouts and server boundaries
│       ├── components/                # Accessible reusable UI
│       ├── features/
│       │   ├── analyzer/              # Chart analysis workspace
│       │   ├── dashboard/             # User overview
│       │   ├── accounts/              # Account connection views (planned)
│       │   ├── bots/                  # Bot catalogue and deployment views (planned)
│       │   ├── billing/               # Subscription and billing views (planned)
│       │   └── administration/        # Tenant/platform admin views (planned)
│       ├── hooks/
│       └── lib/                       # Typed API client and UI utilities
├── services/                          # Partial: analysis-api exists
│   └── analysis-api/
│       ├── app/
│       │   ├── api/                   # HTTP routes and request contracts
│       │   ├── domain/                # Pure analysis and calculation rules
│       │   ├── application/           # Use cases / orchestration
│       │   ├── infrastructure/        # Persistence and external adapters
│       │   └── main.py
│       └── tests/
├── packages/                          # Planned shared contracts and libraries
│   ├── api-contracts/
│   ├── shared-types/
│   ├── validation/
│   ├── calculation-kernel/
│   └── observability/
├── intelligence/                      # Planned evidence extraction modules
│   ├── chart-ingestion/
│   ├── image-processing/
│   ├── vision-observations/
│   ├── swing-detection/
│   ├── market-structure/
│   ├── liquidity-poi/
│   ├── multi-timeframe/
│   └── decision-engine/
├── governance/                        # Planned policy and control-plane modules
│   ├── identity-and-access/
│   ├── tenant-isolation/
│   ├── subscription-entitlements/
│   ├── risk-policies/
│   ├── execution-authorization/
│   └── audit-compliance/
├── infrastructure/                    # Planned deployment and data operations
│   ├── database/
│   ├── migrations/
│   ├── object-storage/
│   ├── queues/
│   ├── cache/
│   ├── deployment/
│   └── monitoring/
├── tests/                             # Cross-domain quality gates (planned)
│   ├── integration/
│   ├── contract/
│   ├── security/
│   ├── concurrency/
│   ├── end-to-end/
│   └── performance/
└── docs/
    ├── ARCHITECTURE.md
    ├── ARCHITECTURE_BLUEPRINT.md
    ├── PRODUCT_SPEC.md
    ├── ROADMAP.md
    ├── SECURITY.md
    ├── BROKER_IB_SUPERADMIN.md
    └── diagrams/                      # Optional exported diagram assets
```

### Directory ownership rules

- `apps/web` owns presentation and user interaction. It must not contain authoritative risk, entitlement or privilege decisions.
- `services/analysis-api` owns API contracts and coordinates analysis use cases. Keep domain rules independent of HTTP.
- `packages` contains reusable contracts and deterministic libraries; it must not import application-specific UI or infrastructure.
- `intelligence` extracts and evaluates market evidence. Model output is untrusted input and must include provenance, timeframe and uncertainty.
- `governance` owns server-side authorization and policy evaluation. UI visibility is never an authorization control.
- `infrastructure` owns persistence, queues, deployment and operational adapters; domain logic must not depend directly on vendor-specific implementations.
- `tests` contains cross-cutting tests. Domain-level unit tests should remain close to the module they protect where that improves maintainability.
- `docs` is the canonical home for architecture decisions, data contracts, runbooks and capability status.

## 5. Four-timeframe analysis mechanism

The primary coordinated analysis set is **D1, H4, H1 and M15**. H1 is a required first-class timeframe in the target analysis contract, making four total primary timeframes.

| Timeframe | Primary responsibility | Expected contribution |
| --- | --- | --- |
| D1 | Higher-level directional context | Major dealing range, broad structure, external liquidity and key context |
| H4 | Intermediate structure | Validated swing range, Premium / Discount location, structural alignment and significant POIs |
| H1 | Intraday structure and transition | Intermediate swing confirmation, liquidity interaction, displacement and refinement of H4 context |
| M15 | Lower-timeframe confirmation | Entry-context structure, confirmation / rejection, local POI and invalidation evidence |

### Timeframe processing rules

1. Each timeframe is a distinct evidence stream with its own symbol, timestamp, source artifact, range, observations and validation state.
2. Never copy a swing point, dealing range, liquidity event or POI from one timeframe into another as if it were independently observed there.
3. Higher-timeframe context constrains interpretation; it does not force a lower-timeframe signal.
4. H1 must be processed and reported even when its evidence conflicts with D1 or H4. Record the conflict rather than silently dropping H1.
5. M15 may refine an eligible setup but cannot overrule missing higher-timeframe evidence or bypass risk controls.
6. If one timeframe is unavailable, stale, unreadable or symbol-mismatched, mark it explicitly as unavailable and reduce the completeness of the analysis. Do not fabricate a substitute.
7. The final result is BUY SETUP, SELL SETUP, WAIT or NO TRADE. Conflicts, weak evidence or missing critical inputs should prefer WAIT / NO TRADE.
8. Store timeframe labels as a controlled enum, not arbitrary client strings. Validate chart labels and user selection together.

### Timeframe flow

```mermaid
flowchart TD
  D1[D1: Macro context] --> H4[H4: Intermediate structure]
  H4 --> H1[H1: Intraday transition and confirmation]
  H1 --> M15[M15: Lower-timeframe confirmation]
  D1 --> JOIN[Evidence and confluence evaluation]
  H4 --> JOIN
  H1 --> JOIN
  M15 --> JOIN
  JOIN --> DEC{Evidence coherent and sufficient?}
  DEC -->|Yes| PLAN[Candidate setup and invalidation]
  DEC -->|No / conflict / missing| WAIT[WAIT or NO TRADE]
  PLAN --> RM[Independent deterministic Risk Manager]
  RM -->|Pass| RESULT[Analysis result]
  RM -->|Fail| WAIT
```

This sequence describes analytical dependency, not a requirement that every market must form a neat directional cascade. A disagreement is valid information.

## 6. Analysis data flow and trust boundaries

```mermaid
sequenceDiagram
  participant User
  participant Web
  participant API
  participant Ingest as Ingestion
  participant AI as Observation Adapter
  participant Engine as Deterministic Analysis
  participant Risk as Risk Manager
  participant Store as Persistence / Audit
  User->>Web: Submit D1, H4, H1, M15 chart set
  Web->>API: Authenticated analysis request
  API->>Ingest: Validate files, labels, symbol and timestamps
  Ingest->>Store: Store private artifacts and provenance
  Ingest->>AI: Provide validated artifacts
  AI-->>Engine: Candidate observations with confidence and source regions
  Engine->>Engine: Validate structure, ranges, liquidity and timeframe confluence
  Engine->>Risk: Submit candidate plan (if any)
  Risk-->>Engine: Deterministic risk state / rejection reason
  Engine->>Store: Persist analysis version and audit record
  Engine-->>API: BUY / SELL / WAIT / NO TRADE with evidence
  API-->>Web: Typed analysis response
  Web-->>User: Explain evidence, uncertainty and invalidation
```

Trust rules:
- Uploaded files are untrusted. Validate signature, MIME, dimensions, size, decoding and storage path.
- AI output is a candidate observation, not a fact. Preserve source image, region, timeframe, extraction version, confidence and uncertainty.
- Deterministic calculations validate numeric geometry and policy constraints.
- The decision engine must retain evidence lineage and explain why a setup was accepted, withheld or rejected.
- Risk Manager is independent from AI and is not replaceable by a model confidence score.
- Persisted artifacts and analysis records are tenant-scoped and access-checked on every server request.

## 7. Core module registry

| Module | Owns | Must not own |
| --- | --- | --- |
| Chart ingestion | Upload validation, metadata, private artifact lifecycle | Market conclusions |
| Vision observation adapter | Candidate visual observations and provenance | Final decisions or orders |
| Swing / structure engine | Swing candidates, HH/HL/LH/LL, BOS, CHoCH/MSS | Risk approval |
| Liquidity / POI engine | BSL/SSL, liquidity events, FVG/OB and POI evidence | Broker execution |
| Multi-timeframe coordinator | D1/H4/H1/M15 alignment, conflict and completeness | Fabricating missing evidence |
| Range calculation kernel | Range high/low, equilibrium, position and zone arithmetic | Choosing preferred swings to force a trade |
| Decision engine | Versioned strategy rules and BUY/SELL/WAIT/NO TRADE | Privilege, entitlement or broker credentials |
| Risk Manager | Account limits, sizing, exposure and risk decision | AI interpretation |
| Execution gateway | Separately authorized idempotent order submission (future) | Strategy generation or risk-policy bypass |
| Governance | Identity, tenant, entitlement, platform role and authorization | Client-side-only checks |
| Audit / observability | Correlation, immutable/append-oriented event history and metrics | Secret or credential storage |

## 8. Decision lifecycle

```mermaid
stateDiagram-v2
  [*] --> RECEIVED
  RECEIVED --> VALIDATING
  VALIDATING --> OBSERVING: Valid inputs
  VALIDATING --> REJECTED: Invalid / unsafe input
  OBSERVING --> ALIGNING: Evidence extracted
  ALIGNING --> EVALUATING: Four-timeframe evidence assessed
  ALIGNING --> WAIT: Conflict / incomplete evidence
  EVALUATING --> CANDIDATE: Rules satisfied
  EVALUATING --> WAIT: Rules not satisfied
  CANDIDATE --> RISK_REVIEW
  RISK_REVIEW --> ANALYSIS_READY: Analysis-only result
  RISK_REVIEW --> RISK_REJECTED: Risk checks fail
  ANALYSIS_READY --> [*]
  RISK_REJECTED --> [*]
  WAIT --> [*]
  REJECTED --> [*]
```

A future execution lifecycle must be separately specified and authorized. An analysis-ready candidate is not an order authorization.

## 9. Security and execution boundaries

- Deny by default. Resolve user, tenant membership, role, entitlement and platform privilege on the server.
- Tenant-scoped repository methods and database constraints must prevent cross-tenant reads and writes.
- Keep platform Super Admin separate from tenant administration; broker / IB configuration remains in its protected platform control plane.
- Keep API keys, broker credentials, signing keys and webhook secrets out of source control, browser bundles, prompts and logs.
- Require MFA and recent step-up authentication for sensitive privileged actions.
- New broker accounts default to ANALYSIS_ONLY. Demo and live account types must be independently verified.
- No AI component, bot or UI route may submit an order directly.
- Future order submission must require explicit user opt-in, broker/account compatibility, fresh deterministic Risk Manager approval, scoped unexpired authorization, idempotency and reconciliation.
- Keep live execution disabled until security review, operational readiness and jurisdiction-specific legal/compliance approval are recorded.

## 10. Data and event contracts

Minimum analysis record fields:
- `analysis_id`, `tenant_id`, `user_id`, `instrument_id`, `status`, `created_at`, `analysis_version`.
- Per-timeframe artifact reference, canonical timeframe enum, symbol, observed timestamp, source provenance and validation state.
- Observation type, value/region, timeframe, extraction version, confidence, uncertainty and evidence reference.
- Range high/low, equilibrium, position percentage, classification and calculation version.
- Decision state, rationale codes, evidence references, conflict list and invalidation conditions.
- Risk evaluation reference and status when a candidate plan is evaluated.
- Correlation ID and append-oriented audit events for material transitions.

Use explicit decimal semantics for prices, ranges, volume and risk calculations. Define timestamp/timezone behavior and reject ambiguous or stale market context. Do not store raw secrets in analysis records.

## 11. Testing and acceptance matrix

| Area | Required proof |
| --- | --- |
| Timeframe contract | D1, H4, H1 and M15 accepted; unsupported labels rejected; H1 is never silently optional |
| Completeness | Missing, stale, unreadable and symbol-mismatched timeframe cases are represented accurately |
| Alignment | Conflicting D1/H4/H1/M15 evidence produces an explicit conflict and safe WAIT / NO TRADE behavior |
| Deterministic math | Range, equilibrium, percentage, boundaries and out-of-range behavior are unit-tested |
| Observation provenance | Every AI-derived candidate observation points to its source artifact, region/timeframe and model version |
| Authorization | Tenant isolation, entitlement enforcement, privilege escalation and direct API bypass tests |
| Risk | Missing metadata, stale prices, limit breaches and revoked authorization fail closed |
| Persistence | Tenant ownership, migrations, audit integrity and concurrency behavior |
| Execution boundary | No order path exists in analysis-only mode; future path requires fresh authorization and idempotency |
| Accessibility / UX | Keyboard navigation, semantic controls, responsive chart workspace and clear error states |

## 12. Implementation sequence and pull-request boundaries

1. **Architecture documentation:** publish this blueprint, align existing README / product / architecture references, and agree the canonical four-timeframe contract.
2. **Foundation verification:** inventory actual routes, services, tests, dependencies and CI; mark each registry item Existing / Partial / Planned.
3. **Analysis contracts:** define timeframe enum, chart-set request schema, per-timeframe result schema and validation tests.
4. **Evidence pipeline:** chart ingestion, private artifact storage, observation provenance and deterministic range/structure modules.
5. **Confluence and decisions:** D1/H4/H1/M15 coordinator, conflict handling, explainable decisions and regression fixtures.
6. **Governance and persistence:** tenant-safe persistence, entitlements, audit and security tests.
7. **Controlled integrations:** read-only broker adapters first; demo execution only after risk and authorization gates; live execution requires separate approval.

Every implementation PR must state changed modules, migrations, threat implications, tests run, exact commit CI evidence, capability status changes and rollback considerations. Documentation-only work must not claim runtime capabilities.

## 13. Architecture decision records to maintain

Record material decisions in short ADRs, including:
- Modular monolith before service extraction.
- Canonical four-timeframe set: D1 / H4 / H1 / M15.
- Evidence provenance and AI output trust model.
- Decimal and market timestamp semantics.
- Tenant isolation and platform Super Admin separation.
- Analysis-only default and separate execution authorization.
- Data retention, privacy, export and deletion.
- Broker adapter capability negotiation and idempotent reconciliation.

## 14. Completion criteria for this blueprint

- Current and target capabilities are visibly distinguished.
- Existing architecture and product documents link to this blueprint.
- D1, H4, H1 and M15 are consistently specified as the four primary timeframes.
- Logical directory ownership and dependency boundaries are documented.
- Architecture, timeframe, data-flow and lifecycle diagrams are included.
- Security, testing, delivery and execution gates are explicit.
- No unimplemented capability is represented as production-ready.
