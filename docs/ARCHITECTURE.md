# PieroloAI Analyzer — Target Architecture and Capability Boundaries

## 1. Current foundation versus target state

This document describes the target architecture. A component marked planned is not considered implemented until source code, tests and operational evidence demonstrate it.

Current repository foundation:
- `apps/web`: Next.js / React / TypeScript dashboard scaffold.
- `services/analysis-api`: Python / FastAPI service.
- Deterministic dealing-range Premium / Equilibrium / Discount calculation.
- Deterministic directional risk/reward geometry calculation.
- Initial CI workflow and development documentation.

Not yet established by the foundation alone: production authentication, multi-tenancy, persistent SaaS data model, billing, AI vision/chart ingestion, live prices, broker catalogue, IB conversion attribution, MT4/MT5 connections, bot runtime, risk authorization control plane, order gateway or live execution.

## 2. Target logical architecture

Client browser
→ Next.js authenticated application
→ server-side identity / tenant / entitlement boundary
→ domain APIs
→ analysis, broker/account, instrument, risk, bot, billing and audit modules
→ durable PostgreSQL / private object storage / optional queue and cache
→ controlled broker adapter and execution boundary.

Start as a modular monolith with strict domain interfaces. Extract independently deployed services only where scale, security isolation or reliability justifies it.

## 3. Domain boundaries and authority

### Identity, tenant and platform privilege boundary
Owns authentication, sessions, MFA capability, user, tenant, membership, tenant roles and separate platform roles. Tenant roles never imply platform Super Admin. The `isSuperAdmin` capability is resolved and enforced server-side from protected authorization records; never trust client state, editable profile fields or unsigned claims. Super Admin sessions require MFA, short privileged session duration and re-authentication for sensitive changes. All user-owned data access is tenant-scoped and server-authorized.

### Subscription / entitlement
Owns plans, subscriptions, payment state, feature entitlements, usage ledger, trials, grace periods, expiry and downgrade behavior. Enforce at backend boundaries, not just in UI.

### Broker directory / IB — platform Super Admin control plane
Owns broker disclosures, supported jurisdiction/platform metadata, administrator-managed referral URLs, partnership evidence and confirmed attribution events. Broker and IB configuration is platform-scoped and mutated only through the protected Super Admin Dashboard by a server-verified `isSuperAdmin` principal. Tenant administrators and clients have no write access. Public broker discovery is a separate read-only, allowlisted projection containing only approved, active, jurisdiction-eligible records. Keep partner secrets outside ordinary tables, use encrypted secret references, verify partner webhooks and audit every privileged change. Referral click must not be confused with successful account opening. See [Broker and IB Super Admin Control Plane](BROKER_IB_SUPERADMIN.md).

### Account connection / broker adapters
Owns connection lifecycle, permissions, account metadata and normalized capabilities. Each adapter declares supported operations. The absence of capability is an explicit result, not a simulated success.

### Instrument registry
Owns broker/account-specific symbol IDs and verified symbol specifications. Never assume symbol aliases imply matching contracts.

### AI / observation adapter
Extracts candidate evidence from chart artifacts. Store provenance, timeframe, source region, confidence and uncertainty. Treat model output as untrusted candidate observations.

### Deterministic analysis domain
Owns range arithmetic, equilibrium, zone, risk geometry, lot sizing inputs and validation. Use decimal-safe calculations and broker-supplied metadata. Pure functions are unit-tested.

### Decision / strategy domain
Applies explicit, versioned rules to validated observations and calculations. Return BUY, SELL, WAIT or NO TRADE with machine-readable rationale. Missing/conflicting evidence is not converted to a signal.

### Risk Manager — final trading control plane
Independent of AI. Validates account profile, risk limits, broker specs, prices, exposure, margin, authorization and system health. Only APPROVED evaluations can proceed. Decision must be bound to a specific user, account, bot/version, instrument, proposal and expiry.

### Bot registry / orchestration
Owns strategy definitions, versions, subscription entitlements, approvals, deployment, health and pause state. Bots produce proposals, not direct broker commands.

### Order execution gateway
The only component allowed to submit broker orders. It validates authorization and fresh Risk Manager approval, performs idempotent submission, records broker response and reconciles uncertain outcomes. No client or model receives unrestricted broker access.

### Monitoring / audit
Tracks account, bot, broker, order, risk, subscription and system state with correlation IDs and append-oriented audit records. Avoid logging passwords, tokens, raw sensitive images or other secrets.

## 4. Super Admin governance invariants

1. Broker/IB partnership configuration is platform-scoped and available primarily through a dedicated protected Super Admin Dashboard.
2. Only a server-verified `isSuperAdmin` principal may create, edit, approve, activate, suspend or archive platform broker/IB records and canonical referral destinations.
3. Tenant owners/admins, support agents and clients cannot grant themselves Super Admin or mutate platform partnerships.
4. Public broker discovery reads only approved, active and jurisdiction-eligible allowlisted records.
5. Partner secrets are encrypted and referenced, never returned to the browser or written to logs.
6. High-impact changes are reasoned, audited and, where configured, require a second reviewer.
7. Super Admin privileges do not bypass client account risk controls or authorize live trading.

## 5. Execution invariants

1. New accounts start in ANALYSIS_ONLY mode.
2. Live execution requires explicit user opt-in and account authorization.
3. Every proposed order passes entitlement, broker/instrument eligibility, deterministic Risk Manager and execution authorization.
4. AI models cannot submit orders or change risk, subscription or permission state.
5. No unverified instrument metadata, stale quotes or disconnected broker may produce an approved new entry.
6. Subscription expiry cannot disable necessary monitoring or authorized protective/reducing actions.
7. An uncertain order submission is reconciled before retry; never blindly retry.
8. Duplicate orders are prevented with idempotency keys and broker-side reconciliation.
9. All trade state transitions are auditable.
10. No software can promise risk-free trades or eliminate market/execution risks.

## 6. Candidate persistence model

User, Tenant, Membership, Role, SubscriptionPlan, Subscription, Entitlement, UsageLedger, Payment, Invoice, Broker, BrokerPartnership, IBReferral, BrokerAccount, CredentialReference, AccountSnapshot, Instrument, InstrumentSpecification, Analysis, ChartArtifact, Observation, DealingRange, Decision, TradePlan, Strategy, Bot, BotVersion, BotDeployment, RiskProfile, RiskEvaluation, TradeProposal, ExecutionAuthorization, Order, Position, TradeEvent, PerformanceSnapshot, Notification and AuditEvent.

Use migrations, ownership constraints and tenant-scoped repository methods. Keep secrets in encrypted references rather than general business tables.

## 7. Delivery sequence

0. Capability inventory, repository assessment, CI and threat model.
1. Identity, tenant boundaries, subscription plans, entitlements, usage and admin foundation.
2. Billing adapters, broker directory, IB referral management.
3. Broker adapter contract, MT4/MT5 read-only connection and instrument discovery.
4. Risk Manager, limits, authorization, audit and kill switches.
5. Chart ingestion and evidence-led analysis pipeline.
6. Bot registry, tiered marketplace, approval lifecycle and demo orchestration.
7. Demo order gateway, reconciliation and monitoring; live pilot only after separate safety, legal and operational approval.
8. Security, load, disaster recovery, compliance and production readiness.

## 8. Non-functional requirements

- Strong tenant isolation.
- Least privilege and secret rotation.
- TLS and encryption at rest.
- Idempotent webhook and execution processing.
- Rate limits and abuse protection.
- Structured logs and metrics.
- Database backups and tested restore.
- Retry limits, circuit breakers and degraded states.
- Data retention and user export/deletion workflows.
- API contract and migration compatibility.
- Accessibility, responsive design and SEO for public pages.
- CI evidence tied to the exact commit/release candidate.

## 9. Engineering discipline

For each phase, state what exists, what is planned, what changes, migrations, endpoints, test coverage, risks and acceptance criteria. Implement incrementally in reviewable PRs. Do not represent mock data, static UI, fake broker connections, untested bots or placeholder payments as production functionality. Never enable real-money execution by default.


## 10. Canonical four-timeframe analysis contract

The target analysis workflow uses exactly four primary timeframes: **D1, H4, H1 and M15**. H1 is a first-class timeframe, not an optional future configuration. Each timeframe owns independent source artifacts, timestamps, swing observations, dealing ranges, liquidity evidence and validation status. The coordinator must explicitly report missing, stale, unreadable, mismatched or conflicting timeframe evidence; it must not silently substitute or infer missing data. Higher-timeframe context informs lower-timeframe interpretation without forcing a trade. Conflicting or incomplete evidence prefers WAIT / NO TRADE. The detailed responsibilities, diagrams, schemas and acceptance tests are defined in [Architecture Blueprint](ARCHITECTURE_BLUEPRINT.md).

## 11. Architecture mechanism directory

The canonical logical module and directory ownership map, trust boundaries, data-flow diagrams, decision lifecycle and phased implementation sequence are maintained in [Architecture Blueprint](ARCHITECTURE_BLUEPRINT.md). Keep this document as the concise target architecture and avoid duplicating the full module registry here.
